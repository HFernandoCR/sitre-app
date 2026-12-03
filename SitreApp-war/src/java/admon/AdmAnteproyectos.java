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
import logica_negocio.Anteproyectos;
import logica_negocio.Constantes;
import logica_negocio.ReglaNegocioException;
import modelo.Anteproyecto;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.file.UploadedFile;

/** HU-09: el estudiante envía su anteproyecto y consulta el estatus de sus versiones. */
@Named("admAnteproyectos")
@ViewScoped
public class AdmAnteproyectos implements Serializable {

    private static final Logger LOG = Logger.getLogger(AdmAnteproyectos.class.getName());

    @EJB private Anteproyectos lnAnteproyectos;
    @Inject private AdmSesion admSesion;

    private Anteproyectos.EstadoEnvio estado;
    private List<Anteproyecto> historial = new ArrayList<>();

    @PostConstruct
    public void init() {
        cargar();
    }

    private void cargar() {
        try {
            estado = lnAnteproyectos.getEstado(admSesion.getEstudiante());
            historial = lnAnteproyectos.getHistorial(admSesion.getEstudiante());
        } catch (ReglaNegocioException e) {
            estado = null;
            historial = new ArrayList<>();
            addError(e.getMessage());
        } catch (EJBException e) {
            LOG.log(Level.SEVERE, "Error de EJB al cargar el anteproyecto", e);
            estado = null;
            historial = new ArrayList<>();
            addError("Ocurrió un error al cargar tu anteproyecto. Intenta de nuevo.");
        }
    }

    /** Listener de p:fileUpload: recibe el archivo y lo manda al EJB. */
    public void subir(FileUploadEvent event) {
        UploadedFile archivo = event.getFile();
        try {
            Anteproyecto enviado = lnAnteproyectos.enviar(admSesion.getEstudiante(),
                archivo.getFileName(), archivo.getContent());
            cargar();
            addInfo("Tu anteproyecto se envió como versión " + enviado.getVersion()
                + ". Se notificó al revisor preliminar.");
        } catch (ReglaNegocioException e) {
            cargar();
            addError(e.getMessage());
        } catch (EJBException e) {
            LOG.log(Level.SEVERE, "Error de EJB al enviar el anteproyecto", e);
            addError("Ocurrió un error al enviar el anteproyecto. Intenta de nuevo.");
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error inesperado al enviar el anteproyecto", e);
            addError("Error inesperado al enviar el anteproyecto.");
        }
    }

    /** Color de fondo del estatus de una versión (misma gama que el resto de las vistas). */
    public String estiloEstatus(String estatus) {
        String color;
        if (Constantes.REVISION_APROBADO.equals(estatus)) {
            color = "#dff0d8;color:#3c763d";
        } else if (Constantes.REVISION_CON_COMENTARIOS.equals(estatus)) {
            color = "#fcf8e3;color:#8a6d3b";
        } else {
            color = "#d9edf7;color:#31708f";
        }
        return "background:" + color + ";padding:2px 8px;border-radius:4px;font-weight:bold";
    }

    private void addInfo(String msg) {
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_INFO, msg, msg));
    }

    private void addError(String msg) {
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_ERROR, msg, msg));
    }

    public Anteproyectos.EstadoEnvio getEstado() { return estado; }
    public List<Anteproyecto> getHistorial() { return historial; }
}
