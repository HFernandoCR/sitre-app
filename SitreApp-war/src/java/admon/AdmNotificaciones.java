package admon;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.ejb.EJB;
import javax.ejb.EJBException;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;
import logica_negocio.Notificaciones;
import logica_negocio.ReglaNegocioException;
import modelo.Notificacion;

@Named("admNotificaciones")
@ViewScoped
public class AdmNotificaciones implements Serializable {

    private static final Logger LOG = Logger.getLogger(AdmNotificaciones.class.getName());

    @EJB private Notificaciones lnNotificaciones;
    @Inject private AdmSesion admSesion;

    private List<Notificacion> notificaciones;

    public void marcarLeida(Long idNotificacion) {
        try {
            lnNotificaciones.marcarLeida(idNotificacion, admSesion.getUsuario());
            notificaciones = lnNotificaciones.getTodas(admSesion.getUsuario());
        } catch (ReglaNegocioException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), e.getMessage()));
        } catch (EJBException e) {
            LOG.log(Level.SEVERE, "Error de EJB al marcar notificación como leída", e);
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Ocurrió un error al actualizar la notificación.", null));
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error inesperado al marcar notificación como leída", e);
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Ocurrió un error inesperado al actualizar la notificación.", null));
        }
    }

    public long getConteoNoLeidas() {
        if (admSesion.getUsuario() == null) {
            return 0;
        }
        return lnNotificaciones.contarNoLeidas(admSesion.getUsuario());
    }

    public List<Notificacion> getNotificaciones() {
        if (notificaciones == null) {
            notificaciones = admSesion.getUsuario() != null
                ? lnNotificaciones.getTodas(admSesion.getUsuario())
                : new ArrayList<>();
        }
        return notificaciones;
    }
}
