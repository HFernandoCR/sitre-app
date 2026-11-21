package logica_negocio;

import acceso_datos.PeriodoResidenciaFacade;
import acceso_datos.ProyectoFacade;
import acceso_datos.ReservaFacade;
import acceso_datos.UsuarioFacade;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.ejb.EJB;
import javax.ejb.LocalBean;
import javax.ejb.Schedule;
import javax.ejb.Stateless;
import modelo.Estudiante;
import modelo.PeriodoResidencia;
import modelo.Proyecto;
import modelo.Reserva;
import modelo.Usuario;

@Stateless
@LocalBean
public class Reservas {

    @EJB private ReservaFacade reservaF;
    @EJB private ProyectoFacade proyectoF;
    @EJB private PeriodoResidenciaFacade periodoF;
    @EJB private Notificaciones lnNotificaciones;
    @EJB private UsuarioFacade usuarioF;

    public void reservar(Estudiante estudiante, Long idProyecto) throws ReglaNegocioException {
        if (!Constantes.ELEGIBILIDAD_APROBADO.equals(estudiante.getEstatusElegibilidad())) {
            throw new ReglaNegocioException(
                "No tienes elegibilidad aprobada para reservar un proyecto.");
        }
        if (reservaF.buscarActivaOConfirmada(estudiante) != null) {
            throw new ReglaNegocioException(
                "Ya tienes una reserva activa o confirmada. No puedes reservar otro proyecto.");
        }

        Proyecto proyecto = proyectoF.buscarParaActualizar(idProyecto);
        if (proyecto == null) {
            throw new ReglaNegocioException("El proyecto no existe.");
        }
        if (Constantes.ESTADO_RETIRADO.equals(proyecto.getEstado())
                || Constantes.ESTADO_TOMADO.equals(proyecto.getEstado())) {
            throw new ReglaNegocioException(
                "El proyecto no está disponible (estado: " + proyecto.getEstado() + ").");
        }
        if (proyecto.getCuposDisponibles() <= 0) {
            throw new ReglaNegocioException("El proyecto no tiene cupos disponibles.");
        }

        PeriodoResidencia periodo = periodoF.buscarVigente();
        if (periodo == null) {
            throw new ReglaNegocioException(
                "No hay un periodo de residencias vigente. Contacta a coordinación.");
        }

        Date ahora = new Date();
        Calendar cal = Calendar.getInstance();
        cal.setTime(ahora);
        cal.add(Calendar.DAY_OF_MONTH, Constantes.DIAS_VIGENCIA_RESERVA);

        Reserva reserva = new Reserva();
        reserva.setIdEstudiante(estudiante);
        reserva.setIdProyecto(proyecto);
        reserva.setIdPeriodo(periodo);
        reserva.setFechaReserva(ahora);
        reserva.setFechaVencimiento(cal.getTime());
        reserva.setEstatus(Constantes.RESERVA_ACTIVA);
        reservaF.create(reserva);

        proyecto.setCuposDisponibles((short) (proyecto.getCuposDisponibles() - 1));
        // Sin consulta a la BD: evita flush prematuro que viola proyecto_check1.
        // reservar() siempre crea ACTIVA, por eso cupos=0 implica RESERVADO.
        if (!Constantes.ESTADO_RETIRADO.equals(proyecto.getEstado())) {
            proyecto.setEstado(proyecto.getCuposDisponibles() > 0
                ? Constantes.ESTADO_DISPONIBLE : Constantes.ESTADO_RESERVADO);
        }
        proyectoF.edit(proyecto);

        lnNotificaciones.notificar(estudiante.getUsuario(),
            "Reserva creada para \"" + proyecto.getTitulo() + "\". "
            + "Tienes " + Constantes.DIAS_VIGENCIA_RESERVA + " días para confirmarla.");
        lnNotificaciones.notificarRol(Constantes.ROL_COORDINADOR,
            "El estudiante " + estudiante.getNombre()
            + " reservó el proyecto \"" + proyecto.getTitulo() + "\".");
        lnNotificaciones.notificar(
            usuarioF.find(proyecto.getIdOrganizacion().getIdUsuario()),
            "El proyecto \"" + proyecto.getTitulo() + "\" recibió una nueva reserva.");
    }

    public void cancelar(Long idReserva, Estudiante solicitante) throws ReglaNegocioException {
        Reserva reserva = reservaF.buscarParaActualizar(idReserva);
        if (reserva == null) {
            throw new ReglaNegocioException("La reserva no existe.");
        }
        if (!reserva.getIdEstudiante().equals(solicitante)) {
            throw new ReglaNegocioException("No tienes permiso para cancelar esta reserva.");
        }
        if (!Constantes.RESERVA_ACTIVA.equals(reserva.getEstatus())) {
            throw new ReglaNegocioException(
                "Solo se puede cancelar una reserva ACTIVA (estatus actual: "
                + reserva.getEstatus() + ").");
        }

        reserva.setEstatus(Constantes.RESERVA_CANCELADA);
        reservaF.edit(reserva);

        Proyecto pLock = proyectoF.buscarParaActualizar(
            reserva.getIdProyecto().getIdProyecto());
        pLock.setCuposDisponibles((short) (pLock.getCuposDisponibles() + 1));
        recalcularEstado(pLock);
        proyectoF.edit(pLock);

        lnNotificaciones.notificar(reserva.getIdEstudiante().getUsuario(),
            "Tu reserva para \"" + pLock.getTitulo() + "\" fue cancelada.");
        lnNotificaciones.notificarRol(Constantes.ROL_COORDINADOR,
            "El estudiante " + reserva.getIdEstudiante().getNombre()
            + " canceló su reserva del proyecto \"" + pLock.getTitulo() + "\".");
        lnNotificaciones.notificar(
            usuarioF.find(pLock.getIdOrganizacion().getIdUsuario()),
            "Una reserva del proyecto \"" + pLock.getTitulo() + "\" fue cancelada.");
    }

    public void confirmar(Long idReserva, Estudiante estudiante) throws ReglaNegocioException {
        Reserva reserva = reservaF.buscarParaActualizar(idReserva);
        if (reserva == null) {
            throw new ReglaNegocioException("La reserva no existe.");
        }
        if (!reserva.getIdEstudiante().equals(estudiante)) {
            throw new ReglaNegocioException("No puedes confirmar una reserva que no es tuya.");
        }
        if (!Constantes.RESERVA_ACTIVA.equals(reserva.getEstatus())) {
            throw new ReglaNegocioException(
                "Solo se puede confirmar una reserva ACTIVA (estatus actual: "
                + reserva.getEstatus() + ").");
        }

        reserva.setEstatus(Constantes.RESERVA_CONFIRMADA);
        reserva.setFechaAutorizacion(new Date());
        reservaF.edit(reserva);

        Proyecto proyecto = reserva.getIdProyecto();
        Proyecto pLock = proyectoF.buscarParaActualizar(proyecto.getIdProyecto());
        recalcularEstado(pLock);
        proyectoF.edit(pLock);

        lnNotificaciones.notificar(estudiante.getUsuario(),
            "Confirmaste tu participación en el proyecto \""
            + pLock.getTitulo() + "\".");
        lnNotificaciones.notificarRol(Constantes.ROL_COORDINADOR,
            "El estudiante " + estudiante.getNombre()
            + " confirmó su reserva del proyecto \"" + pLock.getTitulo() + "\".");
        lnNotificaciones.notificar(
            usuarioF.find(pLock.getIdOrganizacion().getIdUsuario()),
            "El estudiante " + estudiante.getNombre()
            + " confirmó su reserva en \"" + pLock.getTitulo() + "\".");
    }

    public void cancelarComoAdmin(Long idReserva, Usuario solicitante)
            throws ReglaNegocioException {
        verificarAdmin(solicitante);

        Reserva reserva = reservaF.buscarParaActualizar(idReserva);
        if (reserva == null) {
            throw new ReglaNegocioException("La reserva no existe.");
        }
        if (!Constantes.RESERVA_ACTIVA.equals(reserva.getEstatus())) {
            throw new ReglaNegocioException(
                "Solo se pueden cancelar reservas ACTIVAS (estatus actual: "
                + reserva.getEstatus() + "). Para liberar una CONFIRMADA usa la acción 'Liberar'.");
        }

        reserva.setEstatus(Constantes.RESERVA_CANCELADA);
        reservaF.edit(reserva);

        Proyecto pLock = proyectoF.buscarParaActualizar(
            reserva.getIdProyecto().getIdProyecto());
        pLock.setCuposDisponibles((short) (pLock.getCuposDisponibles() + 1));
        recalcularEstado(pLock);
        proyectoF.edit(pLock);

        lnNotificaciones.notificar(reserva.getIdEstudiante().getUsuario(),
            "Tu reserva para \"" + pLock.getTitulo()
            + "\" fue cancelada por el administrador.");
        lnNotificaciones.notificarRol(Constantes.ROL_COORDINADOR,
            "Administrador canceló la reserva de "
            + reserva.getIdEstudiante().getNombre()
            + " en \"" + pLock.getTitulo() + "\".");
        lnNotificaciones.notificar(
            usuarioF.find(pLock.getIdOrganizacion().getIdUsuario()),
            "Una reserva del proyecto \"" + pLock.getTitulo()
            + "\" fue cancelada por el administrador.");
    }

    public void liberar(Long idReserva, Usuario solicitante) throws ReglaNegocioException {
        verificarAdmin(solicitante);

        Reserva reserva = reservaF.buscarParaActualizar(idReserva);
        if (reserva == null) {
            throw new ReglaNegocioException("La reserva no existe.");
        }
        if (!Constantes.RESERVA_CONFIRMADA.equals(reserva.getEstatus())) {
            throw new ReglaNegocioException(
                "Solo se pueden liberar reservas CONFIRMADAS (estatus actual: "
                + reserva.getEstatus() + ").");
        }

        reserva.setEstatus(Constantes.RESERVA_CANCELADA);
        reservaF.edit(reserva);

        Proyecto pLock = proyectoF.buscarParaActualizar(
            reserva.getIdProyecto().getIdProyecto());
        pLock.setCuposDisponibles((short) (pLock.getCuposDisponibles() + 1));
        recalcularEstado(pLock);
        proyectoF.edit(pLock);

        lnNotificaciones.notificar(reserva.getIdEstudiante().getUsuario(),
            "Tu confirmación de participación en \""
            + pLock.getTitulo()
            + "\" fue liberada por el administrador. Puedes volver a reservar un proyecto.");
        lnNotificaciones.notificarRol(Constantes.ROL_COORDINADOR,
            "Administrador liberó la reserva confirmada de "
            + reserva.getIdEstudiante().getNombre()
            + " en \"" + pLock.getTitulo() + "\".");
        lnNotificaciones.notificar(
            usuarioF.find(pLock.getIdOrganizacion().getIdUsuario()),
            "Una reserva confirmada del proyecto \""
            + pLock.getTitulo() + "\" fue liberada por el administrador.");
    }

    public void reasignar(Long idReserva, Long idProyectoDestino, Usuario solicitante)
            throws ReglaNegocioException {
        verificarAdmin(solicitante);

        Reserva origen = reservaF.buscarParaActualizar(idReserva);
        if (origen == null) {
            throw new ReglaNegocioException("La reserva no existe.");
        }
        if (!Constantes.RESERVA_ACTIVA.equals(origen.getEstatus())
                && !Constantes.RESERVA_CONFIRMADA.equals(origen.getEstatus())) {
            throw new ReglaNegocioException(
                "Solo se pueden reasignar reservas ACTIVA o CONFIRMADA.");
        }
        if (origen.getIdProyecto().getIdProyecto().equals(idProyectoDestino)) {
            throw new ReglaNegocioException(
                "El proyecto destino es el mismo que el actual.");
        }

        Proyecto destino = proyectoF.buscarParaActualizar(idProyectoDestino);
        if (destino == null) {
            throw new ReglaNegocioException("El proyecto destino no existe.");
        }
        if (Constantes.ESTADO_RETIRADO.equals(destino.getEstado())
                || Constantes.ESTADO_TOMADO.equals(destino.getEstado())) {
            throw new ReglaNegocioException(
                "El proyecto destino no está disponible (estado: "
                + destino.getEstado() + ").");
        }
        if (destino.getCuposDisponibles() <= 0) {
            throw new ReglaNegocioException(
                "El proyecto destino no tiene cupos disponibles.");
        }

        String estatusOrigen   = origen.getEstatus();
        Estudiante estudiante  = origen.getIdEstudiante();
        PeriodoResidencia prd  = origen.getIdPeriodo();

        origen.setEstatus(Constantes.RESERVA_CANCELADA);
        reservaF.edit(origen);

        Proyecto pOrigen = proyectoF.buscarParaActualizar(
            origen.getIdProyecto().getIdProyecto());
        pOrigen.setCuposDisponibles((short) (pOrigen.getCuposDisponibles() + 1));
        recalcularEstado(pOrigen);
        proyectoF.edit(pOrigen);

        Date ahora = new Date();
        Reserva nueva = new Reserva();
        nueva.setIdEstudiante(estudiante);
        nueva.setIdProyecto(destino);
        nueva.setIdPeriodo(prd);
        nueva.setFechaReserva(ahora);
        nueva.setEstatus(estatusOrigen);

        if (Constantes.RESERVA_ACTIVA.equals(estatusOrigen)) {
            Calendar cal = Calendar.getInstance();
            cal.setTime(ahora);
            cal.add(Calendar.DAY_OF_MONTH, Constantes.DIAS_VIGENCIA_RESERVA);
            nueva.setFechaVencimiento(cal.getTime());
        } else {
            // CONFIRMADA: vencimiento heredado del origen, autorización = hoy.
            nueva.setFechaVencimiento(origen.getFechaVencimiento());
            nueva.setFechaAutorizacion(ahora);
        }
        reservaF.create(nueva);

        // 3. Consumir cupo en proyecto destino (sin JPQL para evitar flush prematuro).
        destino.setCuposDisponibles((short) (destino.getCuposDisponibles() - 1));
        if (!Constantes.ESTADO_RETIRADO.equals(destino.getEstado())) {
            if (destino.getCuposDisponibles() > 0) {
                destino.setEstado(Constantes.ESTADO_DISPONIBLE);
            } else {
                destino.setEstado(Constantes.RESERVA_ACTIVA.equals(estatusOrigen)
                    ? Constantes.ESTADO_RESERVADO : Constantes.ESTADO_TOMADO);
            }
        }
        proyectoF.edit(destino);

        lnNotificaciones.notificar(estudiante.getUsuario(),
            "Tu reserva fue reasignada al proyecto \""
            + destino.getTitulo() + "\".");
        lnNotificaciones.notificarRol(Constantes.ROL_COORDINADOR,
            "Administrador reasignó la reserva de " + estudiante.getNombre()
            + " al proyecto \"" + destino.getTitulo() + "\".");
        lnNotificaciones.notificar(
            usuarioF.find(pOrigen.getIdOrganizacion().getIdUsuario()),
            "Una reserva del proyecto \"" + pOrigen.getTitulo()
            + "\" fue reasignada a otro proyecto.");
        lnNotificaciones.notificar(
            usuarioF.find(destino.getIdOrganizacion().getIdUsuario()),
            "El proyecto \"" + destino.getTitulo()
            + "\" recibió una reserva reasignada por el administrador.");
    }

    // Devuelve la cantidad de CONFIRMADAS que quedan (para el aviso en la vista).
    public int retirarProyecto(Long idProyecto, Usuario solicitante)
            throws ReglaNegocioException {
        verificarAdmin(solicitante);

        Proyecto p = proyectoF.buscarParaActualizar(idProyecto);
        if (p == null) {
            throw new ReglaNegocioException("El proyecto no existe.");
        }
        if (Constantes.ESTADO_RETIRADO.equals(p.getEstado())) {
            throw new ReglaNegocioException("El proyecto ya está retirado.");
        }
        if (Constantes.ESTADO_TOMADO.equals(p.getEstado())) {
            throw new ReglaNegocioException(
                "No se puede retirar un proyecto TOMADO. "
                + "Libera primero las reservas confirmadas.");
        }

        List<Reserva> activas = reservaF.buscarActivasPorProyecto(p);
        for (Reserva r : activas) {
            r.setEstatus(Constantes.RESERVA_CANCELADA);
            reservaF.edit(r);
            lnNotificaciones.notificar(r.getIdEstudiante().getUsuario(),
                "Tu reserva para \"" + p.getTitulo()
                + "\" fue cancelada porque el proyecto fue retirado del sistema.");
        }

        // Ajustar cupos por las ACTIVAS canceladas (coherencia de datos).
        p.setCuposDisponibles(
            (short) (p.getCuposDisponibles() + activas.size()));

        long confirmadas = reservaF.contarConfirmadasPorProyecto(p);

        p.setEstado(Constantes.ESTADO_RETIRADO);
        proyectoF.edit(p);

        String msgConfirmadas = confirmadas > 0
            ? " Quedan " + confirmadas + " reserva(s) confirmada(s)."
            : "";
        lnNotificaciones.notificarRol(Constantes.ROL_COORDINADOR,
            "El proyecto \"" + p.getTitulo() + "\" fue retirado."
            + msgConfirmadas);
        lnNotificaciones.notificar(
            usuarioF.find(p.getIdOrganizacion().getIdUsuario()),
            "Tu proyecto \"" + p.getTitulo()
            + "\" fue retirado del sistema por el administrador.");

        return (int) confirmadas;
    }

    public Reserva getReservaActual(Estudiante estudiante) {
        return reservaF.buscarActivaOConfirmada(estudiante);
    }

    public List<Reserva> getReservasPanel() {
        return reservaF.buscarActivasYConfirmadas();
    }

    public long getPostulantesPorProyecto(Proyecto proyecto) {
        return proyectoF.contarOcupadas(proyecto);
    }

    @Schedule(hour = "*", minute = "*/15", second = "0", persistent = false)
    public void vencerReservas() {
        List<Reserva> vencidas = reservaF.buscarActivasVencidas();
        for (Reserva r : vencidas) {
            try {
                vencerUna(r.getIdReserva());
            } catch (Exception e) {
                // Si falla una, se continúa con las demás.
            }
        }
    }

    private void vencerUna(Long idReserva) {
        Reserva r = reservaF.buscarParaActualizar(idReserva);
        if (r == null || !Constantes.RESERVA_ACTIVA.equals(r.getEstatus())) return;

        r.setEstatus(Constantes.RESERVA_VENCIDA);
        reservaF.edit(r);

        Proyecto pLock = proyectoF.buscarParaActualizar(r.getIdProyecto().getIdProyecto());
        pLock.setCuposDisponibles((short) (pLock.getCuposDisponibles() + 1));
        recalcularEstado(pLock);
        proyectoF.edit(pLock);

        lnNotificaciones.notificar(r.getIdEstudiante().getUsuario(),
            "Tu reserva para \"" + pLock.getTitulo()
            + "\" venció sin ser confirmada.");
        lnNotificaciones.notificarRol(Constantes.ROL_COORDINADOR,
            "La reserva de " + r.getIdEstudiante().getNombre()
            + " para \"" + pLock.getTitulo() + "\" venció.");
        lnNotificaciones.notificar(
            usuarioF.find(pLock.getIdOrganizacion().getIdUsuario()),
            "Una reserva del proyecto \"" + pLock.getTitulo() + "\" venció.");
    }

    // No llama a proyectoF.edit; el caller lo hace.
    private void recalcularEstado(Proyecto p) {
        if (Constantes.ESTADO_RETIRADO.equals(p.getEstado())) return;
        if (p.getCuposDisponibles() > 0) {
            p.setEstado(Constantes.ESTADO_DISPONIBLE);
        } else if (reservaF.contarActivasPorProyecto(p) > 0) {
            p.setEstado(Constantes.ESTADO_RESERVADO);
        } else {
            p.setEstado(Constantes.ESTADO_TOMADO);
        }
    }

    private void verificarAdmin(Usuario u) throws ReglaNegocioException {
        if (u == null || !Constantes.ROL_ADMINISTRADOR.equals(u.getRol())) {
            throw new ReglaNegocioException("Acción reservada para administradores.");
        }
    }
}
