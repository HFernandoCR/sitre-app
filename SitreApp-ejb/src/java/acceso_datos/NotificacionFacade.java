/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package acceso_datos;

import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import modelo.Notificacion;
import modelo.Usuario;

@Stateless
public class NotificacionFacade extends AbstractFacade<Notificacion> {

    @PersistenceContext(unitName = "SitreApp-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public NotificacionFacade() {
        super(Notificacion.class);
    }

    public List<Notificacion> buscarPorUsuario(Usuario usuario, Boolean soloNoLeidas) {
        String jpql = "SELECT n FROM Notificacion n WHERE n.idUsuario = :usuario"
                    + (Boolean.TRUE.equals(soloNoLeidas) ? " AND n.leida = false" : "")
                    + " ORDER BY n.fechaEnvio DESC";
        return em.createQuery(jpql, Notificacion.class)
                 .setParameter("usuario", usuario)
                 .getResultList();
    }

    public long contarNoLeidas(Usuario usuario) {
        return (long) em.createQuery(
            "SELECT COUNT(n) FROM Notificacion n WHERE n.idUsuario = :usuario AND n.leida = false")
            .setParameter("usuario", usuario)
            .getSingleResult();
    }
}
