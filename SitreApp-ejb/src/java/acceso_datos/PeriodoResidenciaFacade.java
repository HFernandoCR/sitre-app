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
import modelo.PeriodoResidencia;

/**
 *
 * @author Equipo SITRE
 */
@Stateless
public class PeriodoResidenciaFacade extends AbstractFacade<PeriodoResidencia> {

    @PersistenceContext(unitName = "SitreApp-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public PeriodoResidenciaFacade() {
        super(PeriodoResidencia.class);
    }

    public PeriodoResidencia buscarVigente() {
        List<PeriodoResidencia> lista = em.createQuery(
            "SELECT p FROM PeriodoResidencia p WHERE p.vigente = true",
            PeriodoResidencia.class)
            .setMaxResults(1)
            .getResultList();
        return lista.isEmpty() ? null : lista.get(0);
    }

    public List<PeriodoResidencia> buscarTodos() {
        return em.createQuery(
            "SELECT p FROM PeriodoResidencia p ORDER BY p.fechaInicioOficial",
            PeriodoResidencia.class)
            .getResultList();
    }

    // Devuelve el periodo con bloqueo PESSIMISTIC_WRITE para cambiar fechas y vigencia.
    public PeriodoResidencia buscarParaActualizar(Long id) {
        return em.find(PeriodoResidencia.class, id, LockModeType.PESSIMISTIC_WRITE);
    }
}
