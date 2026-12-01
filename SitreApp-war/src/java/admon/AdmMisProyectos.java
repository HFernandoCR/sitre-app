package admon;

import java.io.Serializable;
import java.util.ArrayList;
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
import logica_negocio.Proyectos;
import logica_negocio.ReglaNegocioException;
import modelo.Proyecto;

@Named("admMisProyectos")
@ViewScoped
public class AdmMisProyectos implements Serializable {

    private static final Logger LOG = Logger.getLogger(AdmMisProyectos.class.getName());

    @EJB  private Proyectos lnProyectos;
    @Inject private AdmSesion admSesion;

    private List<Proyecto> proyectos = new ArrayList<>();
    private Proyecto proyectoSeleccionado;
    private boolean modoEdicion;

    @PostConstruct
    public void init() {
        cargarProyectos();
    }

    private void cargarProyectos() {
        if (admSesion.getOrganizacion() != null) {
            proyectos = lnProyectos.getProyectosDeOrganizacion(admSesion.getOrganizacion());
        }
    }

    public void prepararNuevo() {
        proyectoSeleccionado = new Proyecto();
        modoEdicion = false;
    }

    public void prepararEdicion(Proyecto p) {
        // Copia superficial para que el dialog edite una copia y no afecte la tabla
        proyectoSeleccionado = new Proyecto();
        proyectoSeleccionado.setIdProyecto(p.getIdProyecto());
        proyectoSeleccionado.setTitulo(p.getTitulo());
        proyectoSeleccionado.setDescripcion(p.getDescripcion());
        proyectoSeleccionado.setObjetivos(p.getObjetivos());
        proyectoSeleccionado.setPerfilRequerido(p.getPerfilRequerido());
        proyectoSeleccionado.setArea(p.getArea());
        proyectoSeleccionado.setAsesorExterno(p.getAsesorExterno());
        proyectoSeleccionado.setCorreoAsesorExterno(p.getCorreoAsesorExterno());
        proyectoSeleccionado.setCuposTotales(p.getCuposTotales());
        modoEdicion = true;
    }

    public void guardar() {
        try {
            if (modoEdicion) {
                lnProyectos.modificar(proyectoSeleccionado, admSesion.getOrganizacion());
                FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage("Proyecto actualizado.", null));
            } else {
                lnProyectos.registrar(proyectoSeleccionado, admSesion.getOrganizacion());
                FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage("Proyecto registrado.", null));
            }
            cargarProyectos();
        } catch (ReglaNegocioException e) {
            FacesContext fc = FacesContext.getCurrentInstance();
            fc.validationFailed();
            fc.addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "No se pudo guardar el proyecto.", e.getMessage()));
        } catch (EJBException e) {
            LOG.log(Level.SEVERE, "Error de EJB al guardar proyecto", e);
            FacesContext fc = FacesContext.getCurrentInstance();
            fc.validationFailed();
            fc.addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Ocurrió un error al guardar el proyecto. Intenta de nuevo.", null));
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error inesperado al guardar proyecto", e);
            FacesContext fc = FacesContext.getCurrentInstance();
            fc.validationFailed();
            fc.addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Ocurrió un error inesperado al guardar el proyecto.", null));
        }
    }

    public List<Proyecto> getProyectos() { return proyectos; }
    public Proyecto getProyectoSeleccionado() { return proyectoSeleccionado; }
    public void setProyectoSeleccionado(Proyecto p) { this.proyectoSeleccionado = p; }
    public boolean isModoEdicion() { return modoEdicion; }
}
