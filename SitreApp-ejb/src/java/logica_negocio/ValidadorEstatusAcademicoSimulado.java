package logica_negocio;

import acceso_datos.EstudianteFacade;
import java.math.BigDecimal;
import javax.ejb.EJB;
import javax.ejb.Stateless;
import modelo.Estudiante;

/**
 * Simula la consulta a control escolar leyendo estudiante.porcentaje_creditos.
 * Se lee de la base (no del objeto recibido) para ver los cambios hechos por SQL.
 */
@Stateless
public class ValidadorEstatusAcademicoSimulado implements ValidadorEstatusAcademico {

    @EJB private EstudianteFacade estudianteF;

    @Override
    public BigDecimal obtenerPorcentajeCreditos(Estudiante estudiante) {
        if (estudiante == null || estudiante.getIdUsuario() == null) {
            return null;
        }
        Estudiante actual = estudianteF.find(estudiante.getIdUsuario());
        return actual == null ? null : actual.getPorcentajeCreditos();
    }
}
