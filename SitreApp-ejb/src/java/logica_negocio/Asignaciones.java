package logica_negocio;

import acceso_datos.AnteproyectoFacade;
import acceso_datos.AsignacionDocenteFacade;
import acceso_datos.DocenteFacade;
import acceso_datos.PeriodoResidenciaFacade;
import acceso_datos.ProyectoFacade;
import acceso_datos.ReservaFacade;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import javax.ejb.EJB;
import javax.ejb.LocalBean;
import javax.ejb.Stateless;
import modelo.AsignacionDocente;
import modelo.Docente;
import modelo.PeriodoResidencia;
import modelo.Proyecto;
import modelo.Reserva;
import modelo.Usuario;

/**
 * HU-08: el administrador asigna (o reasigna) el revisor preliminar de un proyecto
 * (regla R1: la asignación es por proyecto). Decisiones C13, C14 y C15.
 */
@Stateless
@LocalBean
public class Asignaciones {

    @EJB private AsignacionDocenteFacade asignacionF;
    @EJB private AnteproyectoFacade anteproyectoF;
    @EJB private DocenteFacade docenteF;
    @EJB private ProyectoFacade proyectoF;
    @EJB private ReservaFacade reservaF;
    @EJB private PeriodoResidenciaFacade periodoF;
    @EJB private Notificaciones lnNotificaciones;

    // C13: proyectos con reserva CONFIRMADA de un estudiante APROBADO en el periodo vigente.
    public List<FilaRevision> getProyectosParaRevision() throws ReglaNegocioException {
        PeriodoResidencia periodo = periodoVigente();
        List<FilaRevision> filas = new ArrayList<>();
        for (Proyecto p : proyectoF.buscarConReservaConfirmadaDeAprobado(periodo)) {
            List<String> estudiantes = new ArrayList<>();
            for (Reserva r : reservaF.buscarConfirmadasPorProyecto(p, periodo)) {
                estudiantes.add(r.getIdEstudiante().getNumeroControl() + " - "
                    + r.getIdEstudiante().getNombre());
            }
            filas.add(new FilaRevision(p, p.getIdOrganizacion().getNombre(), estudiantes,
                revisorActual(p, periodo)));
        }
        return filas;
    }

    // Revisor preliminar activo del proyecto en el periodo (null si no tiene).
    public AsignacionDocente getRevisorActual(Proyecto proyecto, PeriodoResidencia periodo) {
        return revisorActual(proyecto, periodo);
    }

    // Todos los docentes, por nombre, con sus REVISOR_PRELIMINAR activos del periodo vigente.
    public List<DocenteCarga> getDocentes() throws ReglaNegocioException {
        PeriodoResidencia periodo = periodoVigente();
        Map<Long, Long> cargas = asignacionF.contarActivasPorDocente(
            Constantes.ASIGNACION_REVISOR_PRELIMINAR, periodo);
        List<DocenteCarga> lista = new ArrayList<>();
        for (Docente d : docenteF.buscarTodos()) {
            Long n = cargas.get(d.getIdUsuario());
            lista.add(new DocenteCarga(d.getIdUsuario(), d.getNombre(), n == null ? 0 : n));
        }
        return lista;
    }

    public long getCarga(Long idDocente) throws ReglaNegocioException {
        Docente d = idDocente == null ? null : docenteF.find(idDocente);
        if (d == null) {
            throw new ReglaNegocioException("El docente no existe.");
        }
        return asignacionF.contarActivasPorDocente(d, Constantes.ASIGNACION_REVISOR_PRELIMINAR,
            periodoVigente());
    }

    public void asignarRevisorPreliminar(Long idProyecto, Long idDocente, Usuario solicitante)
            throws ReglaNegocioException {
        verificarAdmin(solicitante);
        PeriodoResidencia periodo = periodoVigente();
        if (idProyecto == null) {
            throw new ReglaNegocioException("Debes seleccionar un proyecto.");
        }
        Docente docente = buscarDocente(idDocente);

        Proyecto proyecto = proyectoF.buscarParaActualizar(idProyecto);
        if (proyecto == null) {
            throw new ReglaNegocioException("El proyecto no existe.");
        }
        List<Reserva> confirmadas = confirmadasParaRevision(proyecto, periodo);
        if (asignacionF.buscarActivaPorProyecto(proyecto,
                Constantes.ASIGNACION_REVISOR_PRELIMINAR, periodo) != null) {
            throw new ReglaNegocioException("El proyecto ya tiene un revisor preliminar asignado.");
        }

        crear(proyecto, docente, periodo);

        String titulo = proyecto.getTitulo();
        lnNotificaciones.notificar(docente.getUsuario(),
            "Se te asignó como revisor preliminar del proyecto \"" + titulo + "\".");
        notificarEstudiantes(confirmadas,
            "Se asignó a " + docente.getNombre() + " como revisor preliminar de tu proyecto \""
            + titulo + "\". Ya puedes enviar tu anteproyecto.");
    }

    public void reasignar(Long idAsignacion, Long idDocenteNuevo, Usuario solicitante)
            throws ReglaNegocioException {
        verificarAdmin(solicitante);
        PeriodoResidencia periodo = periodoVigente();
        AsignacionDocente actual = idAsignacion == null ? null : asignacionF.find(idAsignacion);
        if (actual == null || !Constantes.ASIGNACION_REVISOR_PRELIMINAR.equals(actual.getTipo())
                || actual.getIdProyecto() == null) {
            throw new ReglaNegocioException("La asignación no existe o no es de revisor preliminar.");
        }
        Docente nuevo = buscarDocente(idDocenteNuevo);

        Proyecto proyecto = proyectoF.buscarParaActualizar(actual.getIdProyecto().getIdProyecto());
        // Tras el bloqueo se consulta la base (find devolvería la copia ya cargada): si otra
        // sesión ya reasignó el proyecto, la asignación recibida ya no es la activa.
        AsignacionDocente vigente = revisorActual(proyecto, periodo);
        if (vigente == null || !vigente.getIdAsignacion().equals(idAsignacion)) {
            throw new ReglaNegocioException(
                "La asignación ya no está activa en el periodo vigente.");
        }
        List<Reserva> confirmadas = confirmadasParaRevision(proyecto, periodo);

        Docente anterior = actual.getIdDocente();
        Reglas.validarReasignacion(anteproyectoF.contarPorAsignacion(actual),
            anterior.getIdUsuario(), nuevo.getIdUsuario());

        actual.setActiva(false);
        asignacionF.edit(actual);
        asignacionF.flush();
        crear(proyecto, nuevo, periodo);

        String titulo = proyecto.getTitulo();
        lnNotificaciones.notificar(nuevo.getUsuario(),
            "Se te asignó como revisor preliminar del proyecto \"" + titulo + "\".");
        lnNotificaciones.notificar(anterior.getUsuario(),
            "Ya no eres el revisor preliminar del proyecto \"" + titulo + "\"; se reasignó a "
            + nuevo.getNombre() + ".");
        notificarEstudiantes(confirmadas,
            "El revisor preliminar de tu proyecto \"" + titulo + "\" cambió: ahora es "
            + nuevo.getNombre() + ".");
    }

    private void crear(Proyecto proyecto, Docente docente, PeriodoResidencia periodo) {
        AsignacionDocente a = new AsignacionDocente();
        a.setIdDocente(docente);
        a.setIdPeriodo(periodo);
        a.setTipo(Constantes.ASIGNACION_REVISOR_PRELIMINAR);
        a.setIdProyecto(proyecto);
        a.setIdEstudiante(null);
        a.setFechaAsignacion(new Date());
        a.setPlazoSla((short) Constantes.PLAZO_SLA_DIAS);
        a.setActiva(true);
        asignacionF.create(a);
    }

    // C13 también en el EJB: debe haber una reserva CONFIRMADA de un estudiante APROBADO.
    private List<Reserva> confirmadasParaRevision(Proyecto proyecto, PeriodoResidencia periodo)
            throws ReglaNegocioException {
        List<Reserva> confirmadas = reservaF.buscarConfirmadasPorProyecto(proyecto, periodo);
        boolean hayAprobado = false;
        for (Reserva r : confirmadas) {
            if (Constantes.ELEGIBILIDAD_APROBADO.equals(r.getIdEstudiante().getEstatusElegibilidad())) {
                hayAprobado = true;
                break;
            }
        }
        if (!hayAprobado) {
            throw new ReglaNegocioException("El proyecto no tiene reservas confirmadas de"
                + " estudiantes aprobados en el periodo vigente.");
        }
        return confirmadas;
    }

    private void notificarEstudiantes(List<Reserva> confirmadas, String mensaje) {
        for (Reserva r : confirmadas) {
            lnNotificaciones.notificar(r.getIdEstudiante().getUsuario(), mensaje);
        }
    }

    private AsignacionDocente revisorActual(Proyecto p, PeriodoResidencia periodo) {
        return asignacionF.buscarActivaPorProyecto(p, Constantes.ASIGNACION_REVISOR_PRELIMINAR, periodo);
    }

    private Docente buscarDocente(Long idDocente) throws ReglaNegocioException {
        if (idDocente == null) {
            throw new ReglaNegocioException("Debes seleccionar un docente.");
        }
        Docente d = docenteF.find(idDocente);
        if (d == null) {
            throw new ReglaNegocioException("El docente no existe.");
        }
        return d;
    }

    private PeriodoResidencia periodoVigente() throws ReglaNegocioException {
        PeriodoResidencia periodo = periodoF.buscarVigente();
        if (periodo == null) {
            throw new ReglaNegocioException(
                "No hay un periodo de residencias vigente. No se puede asignar revisor preliminar.");
        }
        return periodo;
    }

    private void verificarAdmin(Usuario u) throws ReglaNegocioException {
        if (u == null || !Constantes.ROL_ADMINISTRADOR.equals(u.getRol())) {
            throw new ReglaNegocioException("Acción reservada para administradores.");
        }
    }
}
