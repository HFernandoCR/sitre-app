package logica_negocio;

import acceso_datos.AnteproyectoFacade;
import acceso_datos.AsignacionDocenteFacade;
import acceso_datos.DocenteFacade;
import acceso_datos.EstudianteFacade;
import acceso_datos.PeriodoResidenciaFacade;
import acceso_datos.ReservaFacade;
import java.io.IOException;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.ejb.EJB;
import javax.ejb.LocalBean;
import javax.ejb.Stateless;
import modelo.Anteproyecto;
import modelo.AsignacionDocente;
import modelo.Docente;
import modelo.Estudiante;
import modelo.PeriodoResidencia;
import modelo.Reserva;

/**
 * HU-09: el estudiante envía su anteproyecto al revisor preliminar de su proyecto.
 * Cada envío es una versión nueva; la fecha de envío es la que arranca el SLA.
 * HU-10: el revisor preliminar abre el documento y lo dictamina; el dictamen detiene el SLA.
 */
@Stateless
@LocalBean
public class Anteproyectos {

    private static final Logger LOG = Logger.getLogger(Anteproyectos.class.getName());

    // Misma zona que usan las vistas; los días hábiles se cuentan con fechas locales.
    private static final ZoneId ZONA = ZoneId.of("America/Mexico_City");

    @EJB private AnteproyectoFacade anteproyectoF;
    @EJB private AsignacionDocenteFacade asignacionF;
    @EJB private DocenteFacade docenteF;
    @EJB private EstudianteFacade estudianteF;
    @EJB private PeriodoResidenciaFacade periodoF;
    @EJB private ReservaFacade reservaF;
    @EJB private Notificaciones lnNotificaciones;

    /**
     * Situación del estudiante frente al envío. Si no puede enviar, {@code motivo}
     * explica por qué (es el mismo mensaje que lanza {@link #enviar}).
     */
    public static class EstadoEnvio implements Serializable {
        private static final long serialVersionUID = 1L;
        private final Reserva reserva;
        private final AsignacionDocente revisor;
        private final Anteproyecto ultimaVersion;
        private final String motivo;

        EstadoEnvio(Reserva reserva, AsignacionDocente revisor, Anteproyecto ultimaVersion,
                String motivo) {
            this.reserva = reserva;
            this.revisor = revisor;
            this.ultimaVersion = ultimaVersion;
            this.motivo = motivo;
        }

        public Reserva getReserva() { return reserva; }
        public AsignacionDocente getRevisor() { return revisor; }
        public Anteproyecto getUltimaVersion() { return ultimaVersion; }
        public String getMotivo() { return motivo; }
        public boolean isPuedeEnviar() { return motivo == null; }
        public int getSiguienteVersion() {
            return ultimaVersion == null ? 1 : ultimaVersion.getVersion() + 1;
        }
    }

    // Revisor preliminar activo del proyecto del estudiante (null si no tiene reserva
    // confirmada en el periodo vigente o si el proyecto aún no tiene revisor).
    public AsignacionDocente getRevisorAsignado(Estudiante estudiante) throws ReglaNegocioException {
        return evaluar(estudianteActual(estudiante)).getRevisor();
    }

    // Situación actual del estudiante: reserva, revisor, última versión y si puede enviar.
    public EstadoEnvio getEstado(Estudiante estudiante) throws ReglaNegocioException {
        return evaluar(estudianteActual(estudiante));
    }

    // Todas las versiones que el estudiante ha enviado, la más reciente primero.
    public List<Anteproyecto> getHistorial(Estudiante estudiante) throws ReglaNegocioException {
        return anteproyectoF.buscarHistorial(estudianteActual(estudiante));
    }

    public Anteproyecto enviar(Estudiante estudiante, String nombre, byte[] contenido)
            throws ReglaNegocioException {
        Estudiante actual = estudianteActual(estudiante);

        // Se bloquea la reserva del estudiante para que dos envíos simultáneos suyos no
        // calculen la misma versión ni escriban el mismo archivo.
        Reserva vigente = reservaF.buscarActivaOConfirmada(actual);
        if (vigente != null) {
            reservaF.buscarParaActualizar(vigente.getIdReserva());
        }

        EstadoEnvio estado = evaluar(actual);
        if (!estado.isPuedeEnviar()) {
            throw new ReglaNegocioException(estado.getMotivo());
        }
        Reglas.validarArchivoAnteproyecto(nombre, contenido == null ? 0 : contenido.length);

        int version = estado.getSiguienteVersion();
        String archivo = nombreArchivo(actual, version, nombre);
        Path destino = guardar(archivo, contenido);

        try {
            Anteproyecto a = new Anteproyecto();
            a.setIdEstudiante(actual);
            a.setIdProyecto(estado.getReserva().getIdProyecto());
            a.setIdAsignacion(estado.getRevisor());
            a.setVersion((short) version);
            a.setArchivo(archivo);
            a.setFechaEnvio(new Date());
            a.setEstatus(Constantes.REVISION_ENVIADO);
            anteproyectoF.create(a);

            lnNotificaciones.notificar(estado.getRevisor().getIdDocente().getUsuario(),
                "El estudiante " + actual.getNombre() + " (" + actual.getNumeroControl()
                + ") envió la versión " + version + " del anteproyecto del proyecto \""
                + estado.getReserva().getIdProyecto().getTitulo() + "\".");

            // Se fuerza aquí el INSERT para poder borrar el archivo si falla.
            anteproyectoF.flush();
            return a;
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "No se pudo registrar el anteproyecto; se borra el archivo", e);
            borrar(destino);
            throw new ReglaNegocioException("No se pudo registrar el envío. Intenta de nuevo.");
        }
    }

    /**
     * HU-10: fila de la lista del revisor. Los días hábiles se cuentan desde la fecha de
     * envío hasta hoy, o hasta la fecha de dictamen si la versión ya se dictaminó.
     */
    public static class FilaRevisor implements Serializable {
        private static final long serialVersionUID = 1L;
        private final Anteproyecto anteproyecto;
        private final int diasHabiles;
        private final int plazo;
        private final String semaforo;

        FilaRevisor(Anteproyecto anteproyecto, int diasHabiles, int plazo, String semaforo) {
            this.anteproyecto = anteproyecto;
            this.diasHabiles = diasHabiles;
            this.plazo = plazo;
            this.semaforo = semaforo;
        }

        public Anteproyecto getAnteproyecto() { return anteproyecto; }
        public int getDiasHabiles() { return diasHabiles; }
        public int getPlazo() { return plazo; }
        public String getSemaforo() { return semaforo; }
        public String getNombreEstudiante() { return anteproyecto.getIdEstudiante().getNombre(); }
        public String getNumeroControl() { return anteproyecto.getIdEstudiante().getNumeroControl(); }
        public String getTituloProyecto() { return anteproyecto.getIdProyecto().getTitulo(); }
        // Solo se dictamina una versión que aún no tiene dictamen.
        public boolean isPuedeDictaminar() {
            return Constantes.REVISION_ENVIADO.equals(anteproyecto.getEstatus())
                || Constantes.REVISION_EN_REVISION.equals(anteproyecto.getEstatus());
        }
    }

    // HU-10: ultima version de cada estudiante en las asignaciones activas del docente.
    public List<FilaRevisor> getPendientesDeRevisor(Docente docente) throws ReglaNegocioException {
        Docente actual = docenteActual(docente);
        LocalDate hoy = LocalDate.now(ZONA);
        List<FilaRevisor> filas = new ArrayList<>();
        for (Anteproyecto a : anteproyectoF.buscarPendientesDeRevisor(actual)) {
            // El SLA corre hasta el dictamen; si aún no hay, hasta hoy.
            LocalDate hasta = a.getFechaDictamen() == null ? hoy : fechaLocal(a.getFechaDictamen());
            int dias = Reglas.diasHabiles(fechaLocal(a.getFechaEnvio()), hasta);
            Short plazoAsignado = a.getIdAsignacion().getPlazoSla();
            int plazo = plazoAsignado == null ? Constantes.PLAZO_SLA_DIAS : plazoAsignado;
            filas.add(new FilaRevisor(a, dias, plazo, Reglas.semaforo(dias, plazo)));
        }
        return filas;
    }

    /**
     * HU-10: el revisor abre el documento. Solo puede hacerlo el revisor de la asignación
     * del anteproyecto; una versión ENVIADO pasa a EN_REVISION. Devuelve el archivo.
     */
    public byte[] abrir(Long idAnteproyecto, Docente docente) throws ReglaNegocioException {
        Docente actual = docenteActual(docente);
        Anteproyecto a = anteproyectoDelRevisor(idAnteproyecto, actual);

        byte[] contenido = leer(a.getArchivo());
        if (Constantes.REVISION_ENVIADO.equals(a.getEstatus())) {
            a.setEstatus(Constantes.REVISION_EN_REVISION);
            anteproyectoF.edit(a);
        }
        return contenido;
    }

    /**
     * HU-10: el revisor dictamina la versión: APROBADO o CON_COMENTARIOS. Con cambios los
     * comentarios son obligatorios y se notifica al estudiante; al aprobar se notifica al
     * administrador. La fecha de dictamen detiene el SLA y una versión no se dictamina dos veces.
     */
    public void dictaminar(Long idAnteproyecto, Docente docente, String resultado, String comentarios)
            throws ReglaNegocioException {
        Docente actual = docenteActual(docente);
        Anteproyecto a = anteproyectoDelRevisor(idAnteproyecto, actual);

        boolean aprobado = Constantes.REVISION_APROBADO.equals(resultado);
        boolean conCambios = Constantes.REVISION_CON_COMENTARIOS.equals(resultado);
        if (!aprobado && !conCambios) {
            throw new ReglaNegocioException("Debes elegir Aprobado o Requiere cambios.");
        }
        if (!Constantes.REVISION_ENVIADO.equals(a.getEstatus())
                && !Constantes.REVISION_EN_REVISION.equals(a.getEstatus())) {
            throw new ReglaNegocioException("Esta versión ya fue dictaminada.");
        }
        String texto = comentarios == null ? "" : comentarios.trim();
        if (conCambios && texto.isEmpty()) {
            throw new ReglaNegocioException(
                "Debes escribir comentarios cuando el anteproyecto requiere cambios.");
        }

        a.setEstatus(resultado);
        a.setComentarios(texto.isEmpty() ? null : texto);
        a.setFechaDictamen(new Date());
        anteproyectoF.edit(a);

        String titulo = a.getIdProyecto().getTitulo();
        if (conCambios) {
            lnNotificaciones.notificar(a.getIdEstudiante().getUsuario(),
                "Tu anteproyecto del proyecto \"" + titulo + "\" (versión " + a.getVersion()
                + ") tiene comentarios del revisor. Revísalos y envía una versión corregida.");
        } else {
            lnNotificaciones.notificarRol(Constantes.ROL_ADMINISTRADOR,
                "El anteproyecto de " + a.getIdEstudiante().getNombre() + " ("
                + a.getIdEstudiante().getNumeroControl() + ") del proyecto \"" + titulo
                + "\" fue aprobado por " + actual.getNombre()
                + ". Ya se puede generar el oficio de revisión.");
        }
    }

    private Docente docenteActual(Docente docente) throws ReglaNegocioException {
        if (docente == null || docente.getIdUsuario() == null) {
            throw new ReglaNegocioException("Acción reservada para docentes.");
        }
        Docente actual = docenteF.find(docente.getIdUsuario());
        if (actual == null) {
            throw new ReglaNegocioException("Acción reservada para docentes.");
        }
        return actual;
    }

    // El anteproyecto debe existir y su asignación debe ser del docente.
    private Anteproyecto anteproyectoDelRevisor(Long idAnteproyecto, Docente docente)
            throws ReglaNegocioException {
        Anteproyecto a = idAnteproyecto == null ? null : anteproyectoF.find(idAnteproyecto);
        if (a == null) {
            throw new ReglaNegocioException("El anteproyecto no existe.");
        }
        if (!a.getIdAsignacion().getIdDocente().getIdUsuario().equals(docente.getIdUsuario())) {
            throw new ReglaNegocioException("No eres el revisor preliminar de este anteproyecto.");
        }
        return a;
    }

    // Lee el archivo de RUTA_ANTEPROYECTOS; el nombre guardado no puede salirse de esa carpeta.
    private byte[] leer(String archivo) throws ReglaNegocioException {
        try {
            Path carpeta = Paths.get(Constantes.RUTA_ANTEPROYECTOS).toAbsolutePath().normalize();
            Path origen = carpeta.resolve(archivo).normalize();
            if (!carpeta.equals(origen.getParent()) || !Files.isRegularFile(origen)) {
                throw new ReglaNegocioException(
                    "No se encontró el archivo del anteproyecto en el servidor.");
            }
            return Files.readAllBytes(origen);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, "No se pudo leer el archivo del anteproyecto", e);
            throw new ReglaNegocioException(
                "No se encontró el archivo del anteproyecto en el servidor.");
        }
    }

    // Fecha local de México de un instante (válido también para java.sql.Timestamp).
    private static LocalDate fechaLocal(Date fecha) {
        return Instant.ofEpochMilli(fecha.getTime()).atZone(ZONA).toLocalDate();
    }

    private EstadoEnvio evaluar(Estudiante estudiante) {
        PeriodoResidencia periodo = periodoF.buscarVigente();
        if (periodo == null) {
            return new EstadoEnvio(null, null, null,
                "No hay un periodo de residencias vigente. No se puede enviar el anteproyecto.");
        }
        Reserva reserva = reservaF.buscarActivaOConfirmada(estudiante);
        if (reserva == null || !Constantes.RESERVA_CONFIRMADA.equals(reserva.getEstatus())
                || !periodo.getIdPeriodo().equals(reserva.getIdPeriodo().getIdPeriodo())) {
            return new EstadoEnvio(null, null, null,
                "Necesitas una reserva confirmada en el periodo vigente para enviar tu anteproyecto.");
        }
        AsignacionDocente revisor = asignacionF.buscarActivaPorProyecto(reserva.getIdProyecto(),
            Constantes.ASIGNACION_REVISOR_PRELIMINAR, periodo);
        if (revisor == null) {
            return new EstadoEnvio(reserva, null, null,
                "Tu proyecto aún no tiene revisor preliminar asignado."
                + " No puedes enviar tu anteproyecto hasta que se asigne.");
        }
        Anteproyecto ultima = anteproyectoF.buscarUltimaVersion(estudiante, reserva.getIdProyecto());
        String motivo = null;
        if (ultima != null) {
            String estatus = ultima.getEstatus();
            if (Constantes.REVISION_ENVIADO.equals(estatus)
                    || Constantes.REVISION_EN_REVISION.equals(estatus)) {
                motivo = "Tu anteproyecto está en revisión."
                    + " Espera el dictamen del revisor antes de enviar otra versión.";
            } else if (Constantes.REVISION_APROBADO.equals(estatus)) {
                motivo = "Tu anteproyecto ya fue aprobado. No puedes enviar otra versión.";
            }
        }
        return new EstadoEnvio(reserva, revisor, ultima, motivo);
    }

    private Estudiante estudianteActual(Estudiante estudiante) throws ReglaNegocioException {
        if (estudiante == null || estudiante.getIdUsuario() == null) {
            throw new ReglaNegocioException("Acción reservada para estudiantes.");
        }
        Estudiante actual = estudianteF.find(estudiante.getIdUsuario());
        if (actual == null) {
            throw new ReglaNegocioException("Acción reservada para estudiantes.");
        }
        return actual;
    }

    // <numeroControl>_v<version>.<ext>; la extensión ya la validó Reglas.
    private String nombreArchivo(Estudiante estudiante, int version, String nombreOriginal) {
        String ext = nombreOriginal.trim().substring(nombreOriginal.trim().lastIndexOf('.'))
            .toLowerCase(Locale.ROOT);
        String control = estudiante.getNumeroControl().replaceAll("[^A-Za-z0-9_-]", "_");
        return control + "_v" + version + ext;
    }

    // Escribe el archivo en RUTA_ANTEPROYECTOS (creando la carpeta si no existe).
    private Path guardar(String archivo, byte[] contenido) throws ReglaNegocioException {
        try {
            Path carpeta = Paths.get(Constantes.RUTA_ANTEPROYECTOS).toAbsolutePath().normalize();
            Files.createDirectories(carpeta);
            Path destino = carpeta.resolve(archivo).normalize();
            if (!carpeta.equals(destino.getParent())) {
                throw new ReglaNegocioException("El nombre del archivo no puede incluir rutas.");
            }
            Files.write(destino, contenido);
            return destino;
        } catch (IOException e) {
            LOG.log(Level.SEVERE, "No se pudo guardar el archivo del anteproyecto", e);
            throw new ReglaNegocioException("No se pudo guardar el archivo. Intenta de nuevo.");
        }
    }

    private void borrar(Path archivo) {
        try {
            Files.deleteIfExists(archivo);
        } catch (IOException e) {
            LOG.log(Level.WARNING, "No se pudo borrar el archivo huérfano " + archivo, e);
        }
    }
}
