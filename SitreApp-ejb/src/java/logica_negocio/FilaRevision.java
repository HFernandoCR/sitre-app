package logica_negocio;

import java.io.Serializable;
import java.util.List;
import modelo.AsignacionDocente;
import modelo.Proyecto;

/** HU-08: una fila de la tabla de asignación de revisor preliminar (no es entidad). */
public class FilaRevision implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Proyecto proyecto;
    private final String organizacion;
    private final List<String> estudiantes;
    private final AsignacionDocente asignacionActual; // null si no tiene revisor

    public FilaRevision(Proyecto proyecto, String organizacion, List<String> estudiantes,
            AsignacionDocente asignacionActual) {
        this.proyecto = proyecto;
        this.organizacion = organizacion;
        this.estudiantes = estudiantes;
        this.asignacionActual = asignacionActual;
    }

    public Proyecto getProyecto() { return proyecto; }
    public String getOrganizacion() { return organizacion; }
    public List<String> getEstudiantes() { return estudiantes; }
    public AsignacionDocente getAsignacionActual() { return asignacionActual; }

    public boolean isTieneRevisor() { return asignacionActual != null; }

    public String getNombreRevisor() {
        return asignacionActual == null ? "Sin revisor" : asignacionActual.getIdDocente().getNombre();
    }
}
