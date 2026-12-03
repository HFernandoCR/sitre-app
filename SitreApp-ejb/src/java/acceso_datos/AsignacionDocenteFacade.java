/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package acceso_datos;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import modelo.AsignacionDocente;
import java.util.List;
import modelo.Docente;
import modelo.PeriodoResidencia;
import modelo.Proyecto;

/**
 *
 * @author Equipo SITRE
 */
@Stateless
public class AsignacionDocenteFacade extends AbstractFacade<AsignacionDocente> {

    @PersistenceContext(unitName = "SitreApp-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public AsignacionDocenteFacade() {
        super(AsignacionDocente.class);
    }

    public AsignacionDocente buscarActivaPorProyecto(Proyecto proyecto, String tipo, PeriodoResidencia periodo) {
        List<AsignacionDocente> lista = em.createQuery(
            "SELECT a FROM AsignacionDocente a WHERE a.idProyecto = :p AND a.tipo = :t"
            + " AND a.idPeriodo = :per AND a.activa = true ORDER BY a.idAsignacion DESC",
            AsignacionDocente.class)
            .setParameter("p", proyecto)
            .setParameter("t", tipo)
            .setParameter("per", periodo)
            .setMaxResults(1)
            .getResultList();
        return lista.isEmpty() ? null : lista.get(0);
    }

    public List<AsignacionDocente> buscarPorDocente(Docente docente, boolean soloActivas) {
        String jpql = "SELECT a FROM AsignacionDocente a WHERE a.idDocente = :d"
            + (soloActivas ? " AND a.activa = true" : "")
            + " ORDER BY a.idAsignacion";
        return em.createQuery(jpql, AsignacionDocente.class)
            .setParameter("d", docente)
            .getResultList();
    }

    public long contarActivasPorDocente(Docente docente, String tipo, PeriodoResidencia periodo) {
        return (long) em.createQuery(
            "SELECT COUNT(a) FROM AsignacionDocente a WHERE a.idDocente = :d AND a.tipo = :t"
            + " AND a.idPeriodo = :per AND a.activa = true")
            .setParameter("d", docente)
            .setParameter("t", tipo)
            .setParameter("per", periodo)
            .getSingleResult();
    }

    // Carga de todos los docentes (una sola consulta): id del docente -> activas de ese tipo.
    public java.util.Map<Long, Long> contarActivasPorDocente(String tipo, PeriodoResidencia periodo) {
        java.util.Map<Long, Long> mapa = new java.util.HashMap<>();
        List<Object[]> filas = em.createQuery(
            "SELECT a.idDocente.idUsuario, COUNT(a) FROM AsignacionDocente a"
            + " WHERE a.tipo = :t AND a.idPeriodo = :per AND a.activa = true"
            + " GROUP BY a.idDocente.idUsuario", Object[].class)
            .setParameter("t", tipo)
            .setParameter("per", periodo)
            .getResultList();
        for (Object[] f : filas) {
            mapa.put((Long) f[0], (Long) f[1]);
        }
        return mapa;
    }
}
