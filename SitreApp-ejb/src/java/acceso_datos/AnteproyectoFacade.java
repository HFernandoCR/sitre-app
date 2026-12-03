/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package acceso_datos;

import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import modelo.Anteproyecto;
import modelo.AsignacionDocente;
import modelo.Docente;
import modelo.Estudiante;
import modelo.Proyecto;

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

    // HU-09: version mas alta que el estudiante ha enviado para el proyecto (null si no hay).
    public Anteproyecto buscarUltimaVersion(Estudiante estudiante, Proyecto proyecto) {
        List<Anteproyecto> lista = em.createQuery(
            "SELECT a FROM Anteproyecto a WHERE a.idEstudiante = :e AND a.idProyecto = :p"
            + " ORDER BY a.version DESC", Anteproyecto.class)
            .setParameter("e", estudiante)
            .setParameter("p", proyecto)
            .setMaxResults(1)
            .getResultList();
        return lista.isEmpty() ? null : lista.get(0);
    }

    // HU-09: todas las versiones enviadas por el estudiante, de la mas reciente a la mas antigua.
    public List<Anteproyecto> buscarHistorial(Estudiante estudiante) {
        return em.createQuery(
            "SELECT a FROM Anteproyecto a WHERE a.idEstudiante = :e"
            + " ORDER BY a.fechaEnvio DESC, a.version DESC", Anteproyecto.class)
            .setParameter("e", estudiante)
            .getResultList();
    }

    // HU-10: ultima version de cada estudiante en las asignaciones activas del docente,
    // la enviada hace mas tiempo primero.
    public List<Anteproyecto> buscarPendientesDeRevisor(Docente docente) {
        return em.createQuery(
            "SELECT a FROM Anteproyecto a WHERE a.idAsignacion.idDocente = :d"
            + " AND a.idAsignacion.activa = true"
            + " AND a.version = (SELECT MAX(b.version) FROM Anteproyecto b"
            + " WHERE b.idEstudiante = a.idEstudiante AND b.idProyecto = a.idProyecto)"
            + " ORDER BY a.fechaEnvio, a.idAnteproyecto", Anteproyecto.class)
            .setParameter("d", docente)
            .getResultList();
    }
}
