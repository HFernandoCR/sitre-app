/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSF/JSFManagedBean.java to edit this template
 */

package admon;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import logica_negocio.Proyectos;
import modelo.Proyecto;

@Named("admProyectos")
@ViewScoped
public class AdmProyectos implements Serializable {

    @EJB
    private Proyectos lnProyectos;
    private Proyecto proyecto;
    private List<Proyecto> proyectos = new ArrayList<>();

    @PostConstruct
    public void init() {
        proyectos = lnProyectos.getProyectosVigentes();
    }

    public void seleccionar(Proyecto p) {
        this.proyecto = p;
    }

    public Proyecto getProyecto() { return proyecto; }
    public void setProyecto(Proyecto proyecto) { this.proyecto = proyecto; }
    public Proyecto getProyectoSeleccionado() { return proyecto; }
    public List<Proyecto> getProyectos() { return proyectos; }
    public void setProyectos(List<Proyecto> proyectos) { this.proyectos = proyectos; }
}
