/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package acceso_datos;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import modelo.Anteproyecto;
import modelo.AsignacionDocente;

/**
 *
 * @author Equipo SITRE
 */
@Stateless
public class AnteproyectoFacade extends AbstractFacade<Anteproyecto> {

    @PersistenceContext(unitName = "SitreApp-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public AnteproyectoFacade() {
        super(Anteproyecto.class);
    }

    public long contarPorAsignacion(AsignacionDocente asignacion) {
        return (long) em.createQuery(
            "SELECT COUNT(a) FROM Anteproyecto a WHERE a.idAsignacion = :asig")
            .setParameter("asig", asignacion)
            .getSingleResult();
    }
}
