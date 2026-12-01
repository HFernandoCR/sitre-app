package logica_negocio;

import acceso_datos.NotificacionFacade;
import acceso_datos.UsuarioFacade;
import java.util.Date;
import java.util.List;
import javax.ejb.EJB;
import javax.ejb.LocalBean;
import javax.ejb.Stateless;
import modelo.Notificacion;
import modelo.Usuario;

@Stateless
@LocalBean
public class Notificaciones {

    @EJB private NotificacionFacade notificacionF;
    @EJB private UsuarioFacade usuarioF;

    public void notificar(Usuario destino, String mensaje) {
        Notificacion n = new Notificacion();
        n.setIdUsuario(destino);
        n.setCanal(Constantes.CANAL_INTERNO);
        n.setMensaje(mensaje);
        n.setFechaEnvio(new Date());
        n.setLeida(false);
        notificacionF.create(n);
    }

    public void notificarRol(String rol, String mensaje) {
        List<Usuario> destinatarios = usuarioF.buscarPorRol(rol);
        for (Usuario u : destinatarios) {
            notificar(u, mensaje);
        }
    }

    public List<Notificacion> getNoLeidas(Usuario usuario) {
        return notificacionF.buscarPorUsuario(usuario, true);
    }

    public List<Notificacion> getTodas(Usuario usuario) {
        return notificacionF.buscarPorUsuario(usuario, false);
    }

    public void marcarLeida(Long idNotificacion, Usuario solicitante) throws ReglaNegocioException {
        if (solicitante == null) {
            throw new ReglaNegocioException("Debes iniciar sesión.");
        }
        Notificacion n = notificacionF.find(idNotificacion);
        if (n == null) {
            throw new ReglaNegocioException("La notificación no existe.");
        }
        if (!solicitante.equals(n.getIdUsuario())) {
            throw new ReglaNegocioException("No tienes permiso para modificar esta notificación.");
        }
        n.setLeida(true);
        notificacionF.edit(n);
    }
}
