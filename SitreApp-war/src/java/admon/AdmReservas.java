package admon;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.ejb.EJBException;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;
import logica_negocio.ReglaNegocioException;
import logica_negocio.Reservas;
import modelo.Reserva;

@Named("admReservas")
@ViewScoped
public class AdmReservas implements Serializable {

    private static final Logger LOG = Logger.getLogger(AdmReservas.class.getName());

    @EJB private Reservas lnReservas;
    @Inject private AdmSesion admSesion;

    private Reserva reservaActual;

    @PostConstruct
    public void init() {
        cargarReserva();
    }

    private void cargarReserva() {
        if (admSesion.getEstudiante() != null) {
            reservaActual = lnReservas.getReservaActual(admSesion.getEstudiante());
        }
    }

    public String reservar(Long idProyecto) {
        try {
            lnReservas.reservar(admSesion.getEstudiante(), idProyecto);
            cargarReserva();
            return "/Vista/miReserva?faces-redirect=true";
        } catch (ReglaNegocioException e) {
            cargarReserva();
            addError(e.getMessage());
            return null;
        } catch (EJBException e) {
            LOG.log(Level.SEVERE, "Error de EJB al crear la reserva", e);
            addError("Ocurrió un error al crear la reserva. Intenta de nuevo.");
            return null;
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error inesperado al crear la reserva", e);
            addError("Error inesperado al crear la reserva.");
            return null;
        }
    }

    public void cancelar() {
        if (reservaActual == null) return;
        try {
            lnReservas.cancelar(reservaActual.getIdReserva(), admSesion.getEstudiante());
            cargarReserva();
            addInfo("Tu reserva fue cancelada.");
        } catch (ReglaNegocioException e) {
            cargarReserva();
            addError(e.getMessage());
        } catch (EJBException e) {
            LOG.log(Level.SEVERE, "Error de EJB al cancelar la reserva", e);
            addError("Ocurrió un error al cancelar la reserva. Intenta de nuevo.");
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error inesperado al cancelar la reserva", e);
            addError("Error inesperado al cancelar la reserva.");
        }
    }

    public void confirmar() {
        if (reservaActual == null) return;
        try {
            lnReservas.confirmar(reservaActual.getIdReserva(), admSesion.getEstudiante());
            cargarReserva();
            addInfo("Reserva confirmada. Ya no puedes cancelarla.");
        } catch (ReglaNegocioException e) {
            cargarReserva();
            addError(e.getMessage());
        } catch (EJBException e) {
            LOG.log(Level.SEVERE, "Error de EJB al confirmar la reserva", e);
            addError("Ocurrió un error al confirmar la reserva. Intenta de nuevo.");
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error inesperado al confirmar la reserva", e);
            addError("Error inesperado al confirmar la reserva.");
        }
    }

    // Folio legible: RES-aaaammdd-nnnn (derivado del id de BD, sin modificar la entidad).
    public String getFolio() {
        if (reservaActual == null) return null;
        String fecha = new SimpleDateFormat("yyyyMMdd")
            .format(reservaActual.getFechaReserva());
        return String.format("RES-%s-%04d", fecha, reservaActual.getIdReserva());
    }

    private void addInfo(String msg) {
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_INFO, msg, msg));
    }

    private void addError(String msg) {
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_ERROR, msg, msg));
    }

    public Reserva getReservaActual() { return reservaActual; }
}
