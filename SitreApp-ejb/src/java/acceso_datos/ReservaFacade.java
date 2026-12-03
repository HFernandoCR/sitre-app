/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package acceso_datos;

import java.util.Date;
import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.LockModeType;
import javax.persistence.PersistenceContext;
import modelo.Estudiante;
import modelo.PeriodoResidencia;
import modelo.Proyecto;
import modelo.Reserva;

/**
 *
 * @author Equipo SITRE
 */
@Stateless
public class ReservaFacade extends AbstractFacade<Reserva> {

    @PersistenceContext(unitName = "SitreApp-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public ReservaFacade() {
        super(Reserva.class);
    }

    public Reserva buscarActivaOConfirmada(Estudiante estudiante) {
        List<Reserva> lista = em.createQuery(
            "SELECT r FROM Reserva r WHERE r.idEstudiante = :e"
            + " AND r.estatus IN ('ACTIVA','CONFIRMADA')",
            Reserva.class)
            .setParameter("e", estudiante)
            .setMaxResults(1)
            .getResultList();
        return lista.isEmpty() ? null : lista.get(0);
    }

    public List<Reserva> buscarActivasVencidas() {
        return em.createQuery(
            "SELECT r FROM Reserva r WHERE r.estatus = 'ACTIVA'"
            + " AND r.fechaVencimiento < :ahora",
            Reserva.class)
            .setParameter("ahora", new Date())
            .getResultList();
    }

    public long contarActivasPorProyecto(Proyecto proyecto) {
        return (long) em.createQuery(
            "SELECT COUNT(r) FROM Reserva r WHERE r.idProyecto = :p AND r.estatus = 'ACTIVA'")
            .setParameter("p", proyecto)
            .getSingleResult();
    }

    // Devuelve la reserva con bloqueo PESSIMISTIC_WRITE para operaciones de cancelación/confirmación.
    public Reserva buscarParaActualizar(Long id) {
        return em.find(Reserva.class, id, LockModeType.PESSIMISTIC_WRITE);
    }

    public List<Reserva> buscarActivasYConfirmadas() {
        return em.createQuery(
            "SELECT r FROM Reserva r JOIN r.idProyecto p"
            + " WHERE r.estatus IN ('ACTIVA','CONFIRMADA')"
            + " ORDER BY p.titulo, r.estatus",
            Reserva.class)
            .getResultList();
    }

    public List<Reserva> buscarActivasPorProyecto(Proyecto proyecto) {
        return em.createQuery(
            "SELECT r FROM Reserva r WHERE r.idProyecto = :p AND r.estatus = 'ACTIVA'",
            Reserva.class)
            .setParameter("p", proyecto)
            .getResultList();
    }

    public long contarConfirmadasPorProyecto(Proyecto proyecto) {
        return (long) em.createQuery(
            "SELECT COUNT(r) FROM Reserva r WHERE r.idProyecto = :p AND r.estatus = 'CONFIRMADA'")
            .setParameter("p", proyecto)
            .getSingleResult();
    }

    public long contarActivasOConfirmadasPorPeriodo(PeriodoResidencia periodo) {
        return (long) em.createQuery(
            "SELECT COUNT(r) FROM Reserva r WHERE r.idPeriodo = :per"
            + " AND r.estatus IN ('ACTIVA','CONFIRMADA')")
            .setParameter("per", periodo)
            .getSingleResult();
    }

    // Reservas CONFIRMADAS de un proyecto en un periodo, ordenadas por numero de control.
    public List<Reserva> buscarConfirmadasPorProyecto(Proyecto proyecto, PeriodoResidencia periodo) {
        return em.createQuery(
            "SELECT r FROM Reserva r WHERE r.idProyecto = :p AND r.idPeriodo = :per"
            + " AND r.estatus = 'CONFIRMADA' ORDER BY r.idEstudiante.numeroControl",
            Reserva.class)
            .setParameter("p", proyecto)
            .setParameter("per", periodo)
            .getResultList();
    }
}
