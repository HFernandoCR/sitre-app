package admon;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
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
import logica_negocio.Constantes;
import logica_negocio.Estudiantes;
import logica_negocio.ReglaNegocioException;
import modelo.Estudiante;

@Named("admElegibilidad")
@ViewScoped
public class AdmElegibilidad implements Serializable {

    private static final Logger LOG = Logger.getLogger(AdmElegibilidad.class.getName());

    @EJB private Estudiantes lnEstudiantes;
    @Inject private AdmSesion admSesion;

    private String filtroEstatus;
    private List<Estudiante> estudiantes;
    private BigDecimal minimo;

    @PostConstruct
    public void init() {
        cargar();
    }

    private void cargar() {
        estudiantes = lnEstudiantes.getEstudiantes(filtroEstatus);
        minimo = lnEstudiantes.getPorcentajeMinimoVigente();
    }

    public void filtrar() {
        cargar();
    }

    public void validar(Long idEstudiante) {
        try {
            String estatus = lnEstudiantes.validarElegibilidad(idEstudiante, admSesion.getUsuario());
            cargar();
            addInfo("Validación terminada: el estudiante quedó " + estatus + ".");
        } catch (ReglaNegocioException e) {
            cargar();
            addError(e.getMessage());
        } catch (EJBException e) {
            LOG.log(Level.SEVERE, "Error de EJB al validar la elegibilidad", e);
            addError("Ocurrió un error al validar la elegibilidad. Intenta de nuevo.");
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error inesperado al validar la elegibilidad", e);
            addError("Error inesperado al validar la elegibilidad.");
        }
    }

    public void revalidar(Long idEstudiante) {
        try {
            String estatus = lnEstudiantes.revalidar(idEstudiante, admSesion.getUsuario());
            cargar();
            addInfo("Revalidación terminada: el estudiante está " + estatus + ".");
        } catch (ReglaNegocioException e) {
            cargar();
            addError(e.getMessage());
        } catch (EJBException e) {
            LOG.log(Level.SEVERE, "Error de EJB al revalidar la elegibilidad", e);
            addError("Ocurrió un error al revalidar la elegibilidad. Intenta de nuevo.");
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error inesperado al revalidar la elegibilidad", e);
            addError("Error inesperado al revalidar la elegibilidad.");
        }
    }

    public void validarPendientes() {
        try {
            int[] r = lnEstudiantes.validarPendientes(admSesion.getUsuario());
            cargar();
            addInfo("Validación terminada: " + r[0] + " aprobados y " + r[1] + " no elegibles.");
        } catch (ReglaNegocioException e) {
            cargar();
            addError(e.getMessage());
        } catch (EJBException e) {
            LOG.log(Level.SEVERE, "Error de EJB al validar pendientes", e);
            addError("Ocurrió un error al validar los pendientes. Intenta de nuevo.");
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error inesperado al validar pendientes", e);
            addError("Error inesperado al validar los pendientes.");
        }
    }

    public boolean esPendiente(Estudiante e) {
        return Constantes.ELEGIBILIDAD_PENDIENTE.equals(e.getEstatusElegibilidad());
    }

    // Estilo en línea para el estatus (verde, rojo o gris).
    public String getEstiloEstatus(String estatus) {
        if (Constantes.ELEGIBILIDAD_APROBADO.equals(estatus)) {
            return "color:#3c763d;font-weight:bold";
        }
        if (Constantes.ELEGIBILIDAD_NO_ELEGIBLE.equals(estatus)) {
            return "color:#a94442;font-weight:bold";
        }
        return "color:#8a6d3b;font-weight:bold";
    }

    private void addInfo(String msg) {
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_INFO, msg, msg));
    }

    private void addError(String msg) {
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_ERROR, msg, msg));
    }

    public String getFiltroEstatus() { return filtroEstatus; }
    public void setFiltroEstatus(String filtroEstatus) { this.filtroEstatus = filtroEstatus; }
    public List<Estudiante> getEstudiantes() { return estudiantes; }
    public BigDecimal getMinimo() { return minimo; }
}
