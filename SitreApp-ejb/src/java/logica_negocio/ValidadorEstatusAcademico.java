package logica_negocio;

import java.math.BigDecimal;
import javax.ejb.Local;
import modelo.Estudiante;

/**
 * Capa anticorrupción hacia control escolar (decisión C3). Mientras no exista
 * la API real, la implementa ValidadorEstatusAcademicoSimulado.
 */
@Local
public interface ValidadorEstatusAcademico {

    BigDecimal obtenerPorcentajeCreditos(Estudiante estudiante);
}
