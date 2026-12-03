package admon;

import java.io.ByteArrayInputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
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
import org.primefaces.PrimeFaces;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;

/** HU-10: el revisor preliminar abre los anteproyectos de su proyecto y los dictamina (rol DOCENTE). */
@Named("admRevision")
@ViewScoped
public class AdmRevision implements Serializable {

    private static final Logger LOG = Logger.getLogger(AdmRevision.class.getName());

    @EJB private Anteproyectos lnAnteproyectos;
    @Inject private AdmSesion admSesion;

    private List<Anteproyectos.FilaRevisor> filas = new ArrayList<>();
    private Anteproyectos.FilaRevisor filaActual;
    private String resultado;
    private String comentarios;
    // Solo vive durante la petición de descarga; no se serializa con el bean.
    private transient StreamedContent archivo;

    @PostConstruct
    public void init() {
        cargar();
    }

    private void cargar() {
        try {
            filas = lnAnteproyectos.getPendientesDeRevisor(admSesion.getDocente());
        } catch (ReglaNegocioException e) {
            filas = new ArrayList<>();
            addError(e.getMessage());
        } catch (EJBException e) {
            LOG.log(Level.SEVERE, "Error de EJB al cargar los anteproyectos del revisor", e);
            filas = new ArrayList<>();
            addError("Ocurrió un error al cargar los anteproyectos. Intenta de nuevo.");
        }
    }

    /** Refresca la tabla; la vista la llama cuando termina la descarga. */
    public void recargar() {
        cargar();
    }

    /**
     * Listener del botón Abrir: el EJB valida al revisor, pasa ENVIADO a EN_REVISION y devuelve
     * el archivo, que p:fileDownload entrega al navegador. Si falla, no se descarga nada.
     */
    public void abrir(Anteproyectos.FilaRevisor fila) {
        archivo = null;
        try {
            byte[] contenido = lnAnteproyectos.abrir(fila.getAnteproyecto().getIdAnteproyecto(),
                admSesion.getDocente());
            String nombre = fila.getAnteproyecto().getArchivo();
            archivo = DefaultStreamedContent.builder()
                .name(nombre)
                .contentType(tipoContenido(nombre))
                .stream(() -> new ByteArrayInputStream(contenido))
                .build();
        } catch (ReglaNegocioException e) {
            cargar();
            addError(e.getMessage());
        } catch (EJBException e) {
            LOG.log(Level.SEVERE, "Error de EJB al abrir el anteproyecto", e);
            addError("Ocurrió un error al abrir el anteproyecto. Intenta de nuevo.");
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error inesperado al abrir el anteproyecto", e);
            addError("Error inesperado al abrir el anteproyecto.");
        }
    }

    /** Deja listo el diálogo de dictamen para la fila elegida. */
    public void prepararDictamen(Anteproyectos.FilaRevisor fila) {
        filaActual = fila;
        resultado = null;
        comentarios = null;
    }

    public void guardarDictamen() {
        if (filaActual == null) {
            addError("Elige el anteproyecto que vas a dictaminar.");
            return;
        }
        try {
            lnAnteproyectos.dictaminar(filaActual.getAnteproyecto().getIdAnteproyecto(),
                admSesion.getDocente(), resultado, comentarios);
            boolean aprobado = Constantes.REVISION_APROBADO.equals(resultado);
            cargar();
            addInfo(aprobado
                ? "El anteproyecto quedó aprobado. Se avisó al administrador."
                : "Se enviaron tus comentarios. El estudiante ya puede reenviar una versión corregida.");
            PrimeFaces.current().ajax().addCallbackParam("guardado", true);
        } catch (ReglaNegocioException e) {
            cargar();
            addError(e.getMessage());
        } catch (EJBException e) {
            LOG.log(Level.SEVERE, "Error de EJB al dictaminar el anteproyecto", e);
            addError("Ocurrió un error al guardar el dictamen. Intenta de nuevo.");
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error inesperado al dictaminar el anteproyecto", e);
            addError("Error inesperado al guardar el dictamen.");
        }
    }

    private static String tipoContenido(String nombre) {
        String n = nombre.toLowerCase(Locale.ROOT);
        if (n.endsWith(".pdf")) {
            return "application/pdf";
        }
        if (n.endsWith(".docx")) {
            return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        }
        if (n.endsWith(".doc")) {
            return "application/msword";
        }
        return "application/octet-stream";
    }

    /** Estilo del semáforo del SLA (verde, amarillo o rojo). */
    public String estiloSemaforo(String semaforo) {
        String color;
        if (Constantes.SEMAFORO_ROJO.equals(semaforo)) {
            color = "#f2dede;color:#a94442";
        } else if (Constantes.SEMAFORO_AMARILLO.equals(semaforo)) {
            color = "#fcf8e3;color:#8a6d3b";
        } else {
            color = "#dff0d8;color:#3c763d";
        }
        return "background:" + color + ";padding:2px 8px;border-radius:4px;font-weight:bold";
    }

    /** Color de fondo del estatus de una versión (igual que en Mi anteproyecto). */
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

    public List<Anteproyectos.FilaRevisor> getFilas() { return filas; }
    public Anteproyectos.FilaRevisor getFilaActual() { return filaActual; }
    public String getResultado() { return resultado; }
    public void setResultado(String resultado) { this.resultado = resultado; }
    public String getComentarios() { return comentarios; }
    public void setComentarios(String comentarios) { this.comentarios = comentarios; }
    public StreamedContent getArchivo() { return archivo; }
}
