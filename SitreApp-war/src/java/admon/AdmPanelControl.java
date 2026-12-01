package admon;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.ejb.EJBException;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;
import logica_negocio.Proyectos;
import logica_negocio.ReglaNegocioException;
import logica_negocio.Reservas;
import modelo.Proyecto;
import modelo.Reserva;
import modelo.Usuario;

@Named("admPanelControl")
@javax.faces.view.ViewScoped
public class AdmPanelControl implements Serializable {

    private static final Logger LOG = Logger.getLogger(AdmPanelControl.class.getName());

    @EJB private Reservas lnReservas;
    @EJB private Proyectos lnProyectos;
    @Inject private AdmSesion admSesion;

    private long totalDisponibles;
    private long totalReservados;
    private long totalSinCupo;
    private long totalRetirados;

    private List<Proyecto> proyectos;
    private List<Reserva> reservas;
    private List<Proyecto> proyectosParaReasignar;

    // idProyecto → cantidad de postulantes (ACTIVA + CONFIRMADA).
    private Map<Long, Long> postulantes;

    private Reserva reservaSeleccionada;
    private Long idProyectoDestino;
    private Proyecto proyectoARetirar;

    // CONFIRMADAS que quedan tras retirar; null = sin aviso pendiente.
    private String avisoRetiro;

    @PostConstruct
    public void init() {
        cargar();
    }

    public void cargar() {
        totalDisponibles     = lnProyectos.contarDisponibles();
        totalReservados      = lnProyectos.contarReservados();
        totalSinCupo         = lnProyectos.contarSinCupo();
        totalRetirados       = lnProyectos.contarRetirados();
        proyectos            = lnProyectos.getTodos();
        reservas             = lnReservas.getReservasPanel();
        proyectosParaReasignar = lnProyectos.getProyectosParaReasignar();
        avisoRetiro          = null;

        postulantes = new HashMap<>();
        for (Proyecto p : proyectos) {
            postulantes.put(p.getIdProyecto(), lnReservas.getPostulantesPorProyecto(p));
        }
    }

    public void prepararCancelar(Reserva r) {
        reservaSeleccionada = r;
    }

    public void prepararLiberar(Reserva r) {
        reservaSeleccionada = r;
    }

    public void prepararReasignar(Reserva r) {
        reservaSeleccionada = r;
        idProyectoDestino = null;
    }

    public void prepararRetirar(Proyecto p) {
        proyectoARetirar = p;
    }

    public void cancelarAdmin() {
        if (reservaSeleccionada == null) return;
        try {
            lnReservas.cancelarComoAdmin(
                reservaSeleccionada.getIdReserva(), getUsuarioAdmin());
            cargar();
            addInfo("Reserva cancelada correctamente.");
        } catch (ReglaNegocioException e) {
            addError(e.getMessage());
        } catch (EJBException e) {
            LOG.log(Level.SEVERE, "Error de EJB al cancelar reserva como administrador", e);
            addError("Ocurrió un error al cancelar la reserva. Intenta de nuevo.");
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error inesperado al cancelar reserva como administrador", e);
            addError("Error inesperado al cancelar la reserva.");
        }
    }

    public void liberar() {
        if (reservaSeleccionada == null) return;
        try {
            lnReservas.liberar(
                reservaSeleccionada.getIdReserva(), getUsuarioAdmin());
            cargar();
            addInfo("Reserva liberada correctamente.");
        } catch (ReglaNegocioException e) {
            addError(e.getMessage());
        } catch (EJBException e) {
            LOG.log(Level.SEVERE, "Error de EJB al liberar reserva confirmada", e);
            addError("Ocurrió un error al liberar la reserva. Intenta de nuevo.");
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error inesperado al liberar reserva confirmada", e);
            addError("Error inesperado al liberar la reserva.");
        }
    }

    public void reasignar() {
        if (reservaSeleccionada == null || idProyectoDestino == null) return;
        try {
            lnReservas.reasignar(
                reservaSeleccionada.getIdReserva(), idProyectoDestino, getUsuarioAdmin());
            cargar();
            addInfo("Reserva reasignada correctamente.");
        } catch (ReglaNegocioException e) {
            FacesContext.getCurrentInstance().validationFailed();
            addError(e.getMessage());
        } catch (EJBException e) {
            LOG.log(Level.SEVERE, "Error de EJB al reasignar reserva", e);
            FacesContext.getCurrentInstance().validationFailed();
            addError("Ocurrió un error al reasignar la reserva. Intenta de nuevo.");
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error inesperado al reasignar reserva", e);
            FacesContext.getCurrentInstance().validationFailed();
            addError("Error inesperado al reasignar la reserva.");
        }
    }

    public void retirar() {
        if (proyectoARetirar == null) return;
        try {
            int confirmadas = lnReservas.retirarProyecto(
                proyectoARetirar.getIdProyecto(), getUsuarioAdmin());
            cargar();
            if (confirmadas > 0) {
                avisoRetiro = "El proyecto fue retirado. Quedan " + confirmadas
                    + " reserva(s) CONFIRMADA(s) pendientes. Puedes liberarlas desde la tabla de reservas.";
            } else {
                addInfo("Proyecto retirado correctamente.");
            }
        } catch (ReglaNegocioException e) {
            addError(e.getMessage());
        } catch (EJBException e) {
            LOG.log(Level.SEVERE, "Error de EJB al retirar proyecto", e);
            addError("Ocurrió un error al retirar el proyecto. Intenta de nuevo.");
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error inesperado al retirar proyecto", e);
            addError("Error inesperado al retirar el proyecto.");
        }
    }

    private Usuario getUsuarioAdmin() {
        return admSesion.getUsuario();
    }

    private void addInfo(String msg) {
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_INFO, msg, null));
    }

    private void addError(String msg) {
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_ERROR, msg, null));
    }

    public long getTotalDisponibles()   { return totalDisponibles; }
    public long getTotalReservados()    { return totalReservados; }
    public long getTotalSinCupo()       { return totalSinCupo; }
    public long getTotalRetirados()     { return totalRetirados; }

    public List<Proyecto> getProyectos()          { return proyectos; }
    public List<Reserva>  getReservas()           { return reservas; }
    public List<Proyecto> getProyectosParaReasignar() { return proyectosParaReasignar; }
    public Map<Long, Long> getPostulantes()        { return postulantes; }

    public Reserva  getReservaSeleccionada()       { return reservaSeleccionada; }
    public Proyecto getProyectoARetirar()          { return proyectoARetirar; }
    public String   getAvisoRetiro()               { return avisoRetiro; }

    public Long  getIdProyectoDestino()            { return idProyectoDestino; }
    public void  setIdProyectoDestino(Long id)     { this.idProyectoDestino = id; }
}
