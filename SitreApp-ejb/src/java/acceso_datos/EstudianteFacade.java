/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package acceso_datos;

import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import modelo.Estudiante;

/**
 *
 * @author Equipo SITRE
 */
@Stateless
public class EstudianteFacade extends AbstractFacade<Estudiante> {

    @PersistenceContext(unitName = "SitreApp-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public EstudianteFacade() {
        super(Estudiante.class);
    }

    // Estudiantes con el estatus indicado, ordenados por número de control.
    // Con estatus nulo o vacío devuelve todos.
    public List<Estudiante> buscarPorEstatus(String estatus) {
        if (estatus == null || estatus.isEmpty()) {
            return em.createQuery(
                "SELECT e FROM Estudiante e ORDER BY e.numeroControl",
                Estudiante.class).getResultList();
        }
        return em.createQuery(
            "SELECT e FROM Estudiante e WHERE e.estatusElegibilidad = :estatus "
            + "ORDER BY e.numeroControl", Estudiante.class)
            .setParameter("estatus", estatus)
            .getResultList();
    }

}
