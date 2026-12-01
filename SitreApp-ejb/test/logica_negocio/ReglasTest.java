package logica_negocio;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class ReglasTest {

    @Test
    public void conCupoEstaDisponible() {
        assertEquals(Constantes.ESTADO_DISPONIBLE, Reglas.estadoProyecto(2, 0, false));
    }

    @Test
    public void sinCupoYConReservasEstaReservado() {
        assertEquals(Constantes.ESTADO_RESERVADO, Reglas.estadoProyecto(0, 1, false));
    }

    @Test
    public void sinCupoYSinReservasEstaTomado() {
        assertEquals(Constantes.ESTADO_TOMADO, Reglas.estadoProyecto(0, 0, false));
    }

    @Test
    public void retiradoPrevaleceSobreCupoYReservas() {
        assertEquals(Constantes.ESTADO_RETIRADO, Reglas.estadoProyecto(3, 2, true));
    }
}
