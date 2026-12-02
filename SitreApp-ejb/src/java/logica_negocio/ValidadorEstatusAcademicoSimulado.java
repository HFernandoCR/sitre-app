package logica_negocio;

import acceso_datos.EstudianteFacade;
import java.math.BigDecimal;
import javax.ejb.EJB;
import javax.ejb.Stateless;
import modelo.Estudiante;

/**
 * Simula la consulta a control escolar leyendo estudiante.porcentaje_creditos.
 * Usa EstudianteFacade.buscarActualizado, que refresca desde la base, porque
 * la caché compartida de EclipseLink no ve los cambios hechos por SQL o por
 * otro sistema (criterio 4 de la HU-06, CP-21).
 */
@Stateless
public class ValidadorEstatusAcademicoSimulado implements ValidadorEstatusAcademico {

    @EJB private EstudianteFacade estudianteF;

    @Override
    public BigDecimal obtenerPorcentajeCreditos(Estudiante estudiante) {
        if (estudiante == null || estudiante.getIdUsuario() == null) {
            return null;
        }
        Estudiante actual = estudianteF.buscarActualizado(estudiante.getIdUsuario());
        return actual == null ? null : actual.getPorcentajeCreditos();
    }
}
