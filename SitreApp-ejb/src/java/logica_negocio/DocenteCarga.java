package logica_negocio;

import java.io.Serializable;

/** HU-08: docente elegible con sus asignaciones REVISOR_PRELIMINAR activas en el periodo vigente. */
public class DocenteCarga implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long idDocente;
    private final String nombre;
    private final long asignados;

    public DocenteCarga(Long idDocente, String nombre, long asignados) {
        this.idDocente = idDocente;
        this.nombre = nombre;
        this.asignados = asignados;
    }

    public Long getIdDocente() { return idDocente; }
    public String getNombre() { return nombre; }
    public long getAsignados() { return asignados; }

    public String getEtiqueta() {
        return nombre + " (" + asignados + (asignados == 1 ? " asignado)" : " asignados)");
    }
}
