/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package acceso_datos;

import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.LockModeType;
import javax.persistence.PersistenceContext;
import modelo.Organizacion;
import modelo.Proyecto;
import modelo.PeriodoResidencia;

@Stateless
public class ProyectoFacade extends AbstractFacade<Proyecto> {

    @PersistenceContext(unitName = "SitreApp-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public ProyectoFacade() {
        super(Proyecto.class);
    }

    public List<Proyecto> buscarPorOrganizacion(Organizacion org) {
        return em.createQuery(
            "SELECT p FROM Proyecto p WHERE p.idOrganizacion = :org ORDER BY p.fechaRegistro DESC",
            Proyecto.class)
            .setParameter("org", org)
            .getResultList();
    }

    public List<Proyecto> buscarVigentes() {
        return em.createQuery(
            "SELECT p FROM Proyecto p WHERE p.estado IN ('DISPONIBLE','RESERVADO') ORDER BY p.fechaRegistro DESC",
            Proyecto.class)
            .getResultList();
    }

    // Usado en HU-03 para evitar condición de carrera al reservar el último cupo.
    public Proyecto buscarParaActualizar(Long id) {
        return em.find(Proyecto.class, id, LockModeType.PESSIMISTIC_WRITE);
    }

    public long contarOcupadas(Proyecto proyecto) {
        return (long) em.createQuery(
            "SELECT COUNT(r) FROM Reserva r WHERE r.idProyecto = :p AND r.estatus IN ('ACTIVA','CONFIRMADA')")
            .setParameter("p", proyecto)
            .getSingleResult();
    }

    public long contarPorEstado(String estado) {
        return (long) em.createQuery(
            "SELECT COUNT(p) FROM Proyecto p WHERE p.estado = :e")
            .setParameter("e", estado)
            .getSingleResult();
    }

    public long contarSinCupo() {
        return (long) em.createQuery(
            "SELECT COUNT(p) FROM Proyecto p WHERE p.cuposDisponibles = 0")
            .getSingleResult();
    }

    public List<Proyecto> buscarConCupos() {
        return em.createQuery(
            "SELECT p FROM Proyecto p WHERE p.estado IN ('DISPONIBLE','RESERVADO')"
            + " AND p.cuposDisponibles > 0 ORDER BY p.titulo",
            Proyecto.class)
            .getResultList();
    }

    // HU-08: proyectos con al menos una reserva CONFIRMADA de un estudiante APROBADO en el periodo.
    public List<Proyecto> buscarConReservaConfirmadaDeAprobado(PeriodoResidencia periodo) {
        return em.createQuery(
            "SELECT p FROM Proyecto p WHERE EXISTS (SELECT r FROM Reserva r"
            + " WHERE r.idProyecto = p AND r.idPeriodo = :per AND r.estatus = 'CONFIRMADA'"
            + " AND r.idEstudiante.estatusElegibilidad = 'APROBADO') ORDER BY p.titulo, p.idProyecto",
            Proyecto.class)
            .setParameter("per", periodo)
            .getResultList();
    }
}
