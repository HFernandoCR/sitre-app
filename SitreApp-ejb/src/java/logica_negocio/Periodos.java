package logica_negocio;

import acceso_datos.PeriodoResidenciaFacade;
import acceso_datos.ReservaFacade;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import javax.ejb.EJB;
import javax.ejb.LocalBean;
import javax.ejb.Stateless;
import modelo.PeriodoResidencia;
import modelo.Usuario;

/**
 * HU-07: el coordinador asigna las fechas de un periodo existente. El periodo
 * guardado queda como el único vigente (decisiones C10, C11 y C12).
 */
@Stateless
@LocalBean
public class Periodos {

    private static final ZoneId ZONA = ZoneId.of("America/Mexico_City");
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @EJB private PeriodoResidenciaFacade periodoF;
    @EJB private ReservaFacade reservaF;
    @EJB private Notificaciones lnNotificaciones;

    public List<PeriodoResidencia> getPeriodos() {
        return periodoF.buscarTodos();
    }

    // Null si no hay periodo vigente.
    public PeriodoResidencia getVigente() {
        return periodoF.buscarVigente();
    }

    // Devuelve {ventanaInicio, ventanaFin} derivadas del texto de ciclo_escolar (C10).
    public LocalDate[] getVentana(Long idPeriodo) throws ReglaNegocioException {
        PeriodoResidencia periodo = idPeriodo == null ? null : periodoF.find(idPeriodo);
        if (periodo == null) {
            throw new ReglaNegocioException("El periodo no existe.");
        }
        return Reglas.ventanaCiclo(periodo.getCicloEscolar());
    }

    // Actualiza las dos fechas del periodo elegido y lo deja como el único vigente.
    public void asignarFechas(Long idPeriodo, Date inicio, Date fin, Usuario solicitante)
            throws ReglaNegocioException {
        verificarCoordinador(solicitante);
        PeriodoResidencia periodo = idPeriodo == null ? null : periodoF.buscarParaActualizar(idPeriodo);
        if (periodo == null) {
            throw new ReglaNegocioException("El periodo no existe.");
        }

        LocalDate fechaInicio = aLocalDate(inicio);
        LocalDate fechaFin = aLocalDate(fin);
        LocalDate[] ventana = Reglas.ventanaCiclo(periodo.getCicloEscolar());
        Reglas.validarRangoPeriodo(fechaInicio, fechaFin, ventana[0], ventana[1],
            periodo.getDuracionMinimaMeses(), periodo.getDuracionMaximaMeses());

        // uq_periodo_vigente: primero se apaga el vigente anterior y se hace flush.
        PeriodoResidencia anterior = periodoF.buscarVigente();
        boolean cambioVigencia = anterior != null && !anterior.equals(periodo);
        long reservasEnAnterior = 0;
        if (cambioVigencia) {
            reservasEnAnterior = reservaF.contarActivasOConfirmadasPorPeriodo(anterior);
            anterior.setVigente(false);
            periodoF.edit(anterior);
            periodoF.flush();
        }

        periodo.setFechaInicioOficial(java.sql.Date.valueOf(fechaInicio));
        periodo.setFechaFinOficial(java.sql.Date.valueOf(fechaFin));
        periodo.setVigente(true);
        periodoF.edit(periodo);

        String rango = "del " + fechaInicio.format(FORMATO_FECHA) + " al " + fechaFin.format(FORMATO_FECHA)
            + " (" + Reglas.mesesCompletos(fechaInicio, fechaFin) + " meses)";
        String mensaje;
        if (cambioVigencia) {
            mensaje = "El periodo " + periodo.getCicloEscolar() + " queda vigente con fechas " + rango
                + ". El periodo anterior " + anterior.getCicloEscolar() + " deja de ser vigente; en él quedan "
                + reservasEnAnterior + " reservas ACTIVA o CONFIRMADA.";
        } else {
            mensaje = "Se actualizaron las fechas del periodo vigente " + periodo.getCicloEscolar()
                + ": " + rango + ".";
        }
        lnNotificaciones.notificarRol(Constantes.ROL_ADMINISTRADOR, mensaje);
    }

    // java.sql.Date usa toLocalDate(); cualquier otro Date pasa por toInstant() en la zona del Tecnológico.
    private LocalDate aLocalDate(Date fecha) {
        if (fecha == null) {
            return null;
        }
        if (fecha instanceof java.sql.Date) {
            return ((java.sql.Date) fecha).toLocalDate();
        }
        return fecha.toInstant().atZone(ZONA).toLocalDate();
    }

    private void verificarCoordinador(Usuario u) throws ReglaNegocioException {
        if (u == null || !Constantes.ROL_COORDINADOR.equals(u.getRol())) {
            throw new ReglaNegocioException("Acción reservada para la coordinación.");
        }
    }
}
