package logica_negocio;

import acceso_datos.EstudianteFacade;
import acceso_datos.PeriodoResidenciaFacade;
import acceso_datos.ReservaFacade;
import java.math.BigDecimal;
import java.util.List;
import javax.ejb.EJB;
import javax.ejb.LocalBean;
import javax.ejb.Stateless;
import modelo.Estudiante;
import modelo.PeriodoResidencia;
import modelo.Reserva;
import modelo.Usuario;

@Stateless
@LocalBean
public class Estudiantes {

    @EJB private EstudianteFacade estudianteF;
    @EJB private PeriodoResidenciaFacade periodoF;
    @EJB private ValidadorEstatusAcademico validador;
    @EJB private Notificaciones lnNotificaciones;
    @EJB private ReservaFacade reservaF;
    @EJB private Reservas lnReservas;

    // Devuelve el estatus resultante.
    public String validarElegibilidad(Long idEstudiante, Usuario solicitante)
            throws ReglaNegocioException {
        verificarCoordinador(solicitante);
        PeriodoResidencia periodo = periodoVigente();
        return evaluar(buscar(idEstudiante), periodo);
    }

    // Misma regla que validarElegibilidad; notifica solo si el estatus cambió.
    public String revalidar(Long idEstudiante, Usuario solicitante)
            throws ReglaNegocioException {
        verificarCoordinador(solicitante);
        PeriodoResidencia periodo = periodoVigente();
        return evaluar(buscar(idEstudiante), periodo);
    }

    // Devuelve {aprobados, noElegibles} entre los que estaban PENDIENTE.
    public int[] validarPendientes(Usuario solicitante) throws ReglaNegocioException {
        verificarCoordinador(solicitante);
        PeriodoResidencia periodo = periodoVigente();
        int aprobados = 0;
        int noElegibles = 0;
        for (Estudiante e : estudianteF.buscarPorEstatus(Constantes.ELEGIBILIDAD_PENDIENTE)) {
            String resultado = evaluar(e, periodo);
            if (Constantes.ELEGIBILIDAD_APROBADO.equals(resultado)) {
                aprobados++;
            } else if (Constantes.ELEGIBILIDAD_NO_ELEGIBLE.equals(resultado)) {
                noElegibles++;
            }
        }
        return new int[] {aprobados, noElegibles};
    }

    public List<Estudiante> getEstudiantes(String filtroEstatus) {
        return estudianteF.buscarPorEstatus(filtroEstatus);
    }

    // Null si no hay periodo vigente.
    public BigDecimal getPorcentajeMinimoVigente() {
        PeriodoResidencia periodo = periodoF.buscarVigente();
        return periodo == null ? null : periodo.getPorcentajeCreditosMinimo();
    }

    private String evaluar(Estudiante estudiante, PeriodoResidencia periodo)
            throws ReglaNegocioException {
        BigDecimal porcentaje = validador.obtenerPorcentajeCreditos(estudiante);
        if (porcentaje == null) {
            throw new ReglaNegocioException(
                "No se pudo consultar el porcentaje de créditos de "
                + estudiante.getNumeroControl() + ".");
        }
        BigDecimal minimo = periodo.getPorcentajeCreditosMinimo();
        String nuevo = Reglas.esElegible(porcentaje, minimo)
            ? Constantes.ELEGIBILIDAD_APROBADO
            : Constantes.ELEGIBILIDAD_NO_ELEGIBLE;
        String anterior = estudiante.getEstatusElegibilidad();

        if (nuevo.equals(anterior)) {
            return nuevo;
        }

        estudiante.setEstatusElegibilidad(nuevo);
        estudianteF.edit(estudiante);

        String detalle = porcentaje.toPlainString() + " % de créditos (mínimo "
            + minimo.toPlainString() + " %)";
        if (Constantes.ELEGIBILIDAD_APROBADO.equals(nuevo)) {
            lnNotificaciones.notificar(estudiante.getUsuario(),
                "Tu elegibilidad fue aprobada: " + detalle + ". Ya puedes reservar un proyecto.");
            String aviso = "El estudiante " + estudiante.getNombre() + " ("
                + estudiante.getNumeroControl() + ") quedó APROBADO: " + detalle + ".";
            lnNotificaciones.notificarRol(Constantes.ROL_COORDINADOR, aviso);
            lnNotificaciones.notificarRol(Constantes.ROL_ADMINISTRADOR, aviso);
        } else {
            lnNotificaciones.notificar(estudiante.getUsuario(),
                "No eres elegible para residencias: " + detalle + ".");
            String aviso = "El estudiante " + estudiante.getNombre() + " ("
                + estudiante.getNumeroControl() + ") quedó NO ELEGIBLE: " + detalle + ".";
            lnNotificaciones.notificarRol(Constantes.ROL_COORDINADOR, aviso);
            lnNotificaciones.notificarRol(Constantes.ROL_ADMINISTRADOR, aviso);
            manejarReservaVigente(estudiante);
        }
        return nuevo;
    }

    // Decisión C9: la ACTIVA se cancela; la CONFIRMADA se conserva y se avisa al administrador.
    private void manejarReservaVigente(Estudiante estudiante) throws ReglaNegocioException {
        Reserva vigente = reservaF.buscarActivaOConfirmada(estudiante);
        String accion = Reglas.accionReservaPorNoElegible(
            vigente == null ? null : vigente.getEstatus());
        if (Constantes.ACCION_RESERVA_CANCELAR.equals(accion)) {
            lnReservas.cancelarPorPerdidaElegibilidad(vigente);
        } else if (Constantes.ACCION_RESERVA_ALERTAR.equals(accion)) {
            lnNotificaciones.notificarRol(Constantes.ROL_ADMINISTRADOR,
                "El estudiante " + estudiante.getNombre() + " ("
                + estudiante.getNumeroControl() + ") perdió la elegibilidad y tiene una reserva"
                + " CONFIRMADA en \"" + vigente.getIdProyecto().getTitulo() + "\". Puedes"
                + " liberarla o reasignarla desde el panel de control.");
        }
    }

    private Estudiante buscar(Long idEstudiante) throws ReglaNegocioException {
        Estudiante e = idEstudiante == null ? null : estudianteF.find(idEstudiante);
        if (e == null) {
            throw new ReglaNegocioException("El estudiante no existe.");
        }
        return e;
    }

    private PeriodoResidencia periodoVigente() throws ReglaNegocioException {
        PeriodoResidencia periodo = periodoF.buscarVigente();
        if (periodo == null) {
            throw new ReglaNegocioException(
                "No hay un periodo de residencias vigente. No se puede validar la elegibilidad.");
        }
        return periodo;
    }

    private void verificarCoordinador(Usuario u) throws ReglaNegocioException {
        if (u == null || !Constantes.ROL_COORDINADOR.equals(u.getRol())) {
            throw new ReglaNegocioException("Acción reservada para la coordinación.");
        }
    }
}
