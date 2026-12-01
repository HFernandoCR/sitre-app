/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSF/JSFManagedBean.java to edit this template
 */

package admon;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import logica_negocio.Proyectos;
import modelo.Proyecto;

@Named("admProyectos")
@ViewScoped
public class AdmProyectos implements Serializable {

    private static final int MAX_DESCRIPCION_TABLA = 80;

    @EJB
    private Proyectos lnProyectos;
    private Proyecto proyecto;
    private List<Proyecto> proyectos = new ArrayList<>();
    private List<Proyecto> proyectosFiltrados;

    @PostConstruct
    public void init() {
        proyectos = lnProyectos.getProyectosVigentes();
    }

    public void seleccionar(Proyecto p) {
        this.proyecto = p;
    }

    public String resumirDescripcion(String descripcion) {
        if (descripcion == null) {
            return "";
        }
        return descripcion.length() <= MAX_DESCRIPCION_TABLA
            ? descripcion
            : descripcion.substring(0, MAX_DESCRIPCION_TABLA) + "...";
    }

    public boolean filtrarGlobal(Object valor, Object filtro, Locale locale) {
        String texto = filtro == null ? "" : filtro.toString().trim();
        if (texto.isEmpty()) {
            return true;
        }
        if (!(valor instanceof Proyecto)) {
            return false;
        }
        Proyecto p = (Proyecto) valor;
        Locale loc = locale != null ? locale : Locale.getDefault();
        String q = texto.toLowerCase(loc);
        return contiene(p.getTitulo(), q, loc)
            || (p.getIdOrganizacion() != null && contiene(p.getIdOrganizacion().getNombre(), q, loc))
            || contiene(p.getArea(), q, loc)
            || contiene(p.getPerfilRequerido(), q, loc)
            || contiene(p.getDescripcion(), q, loc);
    }

    private boolean contiene(String campo, String q, Locale loc) {
        return campo != null && campo.toLowerCase(loc).contains(q);
    }

    public Proyecto getProyecto() { return proyecto; }
    public void setProyecto(Proyecto proyecto) { this.proyecto = proyecto; }
    public Proyecto getProyectoSeleccionado() { return proyecto; }
    public List<Proyecto> getProyectos() { return proyectos; }
    public void setProyectos(List<Proyecto> proyectos) { this.proyectos = proyectos; }
    public List<Proyecto> getProyectosFiltrados() { return proyectosFiltrados; }
    public void setProyectosFiltrados(List<Proyecto> proyectosFiltrados) { this.proyectosFiltrados = proyectosFiltrados; }
}
