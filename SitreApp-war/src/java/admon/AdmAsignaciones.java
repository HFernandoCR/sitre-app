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
import logica_negocio.Asignaciones;
import logica_negocio.DocenteCarga;
import logica_negocio.FilaRevision;
import logica_negocio.ReglaNegocioException;

/** HU-08: asignar o reasignar el revisor preliminar de un proyecto (rol ADMINISTRADOR). */
@Named("admAsignaciones")
@ViewScoped
public class AdmAsignaciones implements Serializable {

    private static final Logger LOG = Logger.getLogger(AdmAsignaciones.class.getName());

    @EJB private Asignaciones lnAsignaciones;
    @Inject private AdmSesion admSesion;

    private List<Fila> filas = new ArrayList<>();
    private List<DocenteCarga> docentes = new ArrayList<>();

    /** Fila de la tabla: los datos del EJB más el docente elegido en el selector. */
    public static class Fila implements Serializable {
        private static final long serialVersionUID = 1L;
        private final FilaRevision datos;
        private Long idDocente;

        public Fila(FilaRevision datos) { this.datos = datos; }

        public FilaRevision getDatos() { return datos; }
        public Long getIdDocente() { return idDocente; }
        public void setIdDocente(Long idDocente) { this.idDocente = idDocente; }
    }

    @PostConstruct
    public void init() {
        cargar();
    }

    private void cargar() {
        try {
            List<Fila> nuevas = new ArrayList<>();
            for (FilaRevision f : lnAsignaciones.getProyectosParaRevision()) {
                nuevas.add(new Fila(f));
            }
            filas = nuevas;
            docentes = lnAsignaciones.getDocentes();
        } catch (ReglaNegocioException e) {
            filas = new ArrayList<>();
            docentes = new ArrayList<>();
            addError(e.getMessage());
        } catch (EJBException e) {
            LOG.log(Level.SEVERE, "Error de EJB al cargar los proyectos para revisión", e);
            addError("Ocurrió un error al cargar los proyectos. Intenta de nuevo.");
        }
    }

    public void asignar(Fila fila) {
        try {
            lnAsignaciones.asignarRevisorPreliminar(fila.getDatos().getProyecto().getIdProyecto(),
                fila.getIdDocente(), admSesion.getUsuario());
            cargar();
            addInfo("Revisor preliminar asignado al proyecto \""
                + fila.getDatos().getProyecto().getTitulo() + "\".");
        } catch (ReglaNegocioException e) {
            cargar();
            addError(e.getMessage());
        } catch (EJBException e) {
            LOG.log(Level.SEVERE, "Error de EJB al asignar el revisor preliminar", e);
            addError("Ocurrió un error al asignar el revisor. Intenta de nuevo.");
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error inesperado al asignar el revisor preliminar", e);
            addError("Error inesperado al asignar el revisor.");
        }
    }

    public void reasignar(Fila fila) {
        try {
            lnAsignaciones.reasignar(fila.getDatos().getAsignacionActual().getIdAsignacion(),
                fila.getIdDocente(), admSesion.getUsuario());
            cargar();
            addInfo("Revisor preliminar reasignado en el proyecto \""
                + fila.getDatos().getProyecto().getTitulo() + "\".");
        } catch (ReglaNegocioException e) {
            cargar();
            addError(e.getMessage());
        } catch (EJBException e) {
            LOG.log(Level.SEVERE, "Error de EJB al reasignar el revisor preliminar", e);
            addError("Ocurrió un error al reasignar el revisor. Intenta de nuevo.");
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error inesperado al reasignar el revisor preliminar", e);
            addError("Error inesperado al reasignar el revisor.");
        }
    }

    private void addInfo(String msg) {
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_INFO, msg, msg));
    }

    private void addError(String msg) {
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_ERROR, msg, msg));
    }

    public List<Fila> getFilas() { return filas; }
    public List<DocenteCarga> getDocentes() { return docentes; }
}
