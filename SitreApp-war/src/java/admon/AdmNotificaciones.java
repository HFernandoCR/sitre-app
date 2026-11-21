package admon;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import logica_negocio.Notificaciones;
import modelo.Notificacion;

@Named("admNotificaciones")
@ViewScoped
public class AdmNotificaciones implements Serializable {

    @EJB private Notificaciones lnNotificaciones;
    @javax.inject.Inject private AdmSesion admSesion;

    private List<Notificacion> notificaciones = new ArrayList<>();

    @PostConstruct
    public void init() {
        if (admSesion.getUsuario() != null) {
            notificaciones = lnNotificaciones.getTodas(admSesion.getUsuario());
        }
    }

    public void marcarLeida(Long idNotificacion) {
        lnNotificaciones.marcarLeida(idNotificacion);
        notificaciones = lnNotificaciones.getTodas(admSesion.getUsuario());
    }

    public long getConteoNoLeidas() {
        return notificaciones.stream().filter(n -> !n.getLeida()).count();
    }

    public List<Notificacion> getNotificaciones() { return notificaciones; }
}
