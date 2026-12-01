/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package acceso_datos;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import modelo.VersionProyecto;

/**
 *
 * @author Equipo SITRE
 */
@Stateless
public class VersionProyectoFacade extends AbstractFacade<VersionProyecto> {

    @PersistenceContext(unitName = "SitreApp-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public VersionProyectoFacade() {
        super(VersionProyecto.class);
    }

    public short siguienteNumeroVersion(Long idProyecto) {
        Number max = (Number) em.createQuery(
            "SELECT MAX(v.versionProyectoPK.numeroVersion) FROM VersionProyecto v"
            + " WHERE v.versionProyectoPK.idProyecto = :id")
            .setParameter("id", idProyecto)
            .getSingleResult();
        return (short) (max == null ? 1 : max.intValue() + 1);
    }
    
}
