package logica_negocio;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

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

    @Test
    public void reservarUltimoCupoCambiaDeDisponibleAReservado() {
        // Proyecto con 2 cupos: primera reserva deja 1 cupo -> sigue DISPONIBLE
        assertEquals(Constantes.ESTADO_DISPONIBLE, Reglas.estadoProyecto(1, 1, false));
        // Segunda reserva agota cupos con 2 activas -> pasa a RESERVADO
        assertEquals(Constantes.ESTADO_RESERVADO, Reglas.estadoProyecto(0, 2, false));
    }

    @Test
    public void confirmarUnicaReservaCambiaDeReservadoATomado() {
        // Sin cupos libres y la reserva activa pasa a CONFIRMADA (0 activas) -> TOMADO
        assertEquals(Constantes.ESTADO_TOMADO, Reglas.estadoProyecto(0, 0, false));
    }

    @Test
    public void confirmarUnaDeDosReservasMantieneReservado() {
        // Dos cupos agotados: uno confirma, pero sigue 1 reserva activa pendiente -> RESERVADO
        assertEquals(Constantes.ESTADO_RESERVADO, Reglas.estadoProyecto(0, 1, false));
    }

    @Test
    public void cancelarReservaLiberaCupoYRegresaADisponible() {
        // Estaba RESERVADO (0 cupos, 1 activa); al cancelar recupera 1 cupo y 0 activas -> DISPONIBLE
        assertEquals(Constantes.ESTADO_DISPONIBLE, Reglas.estadoProyecto(1, 0, false));
    }

    @Test
    public void vencerUnaDeDosReservasConCupoAgotadoRegresaADisponible() {
        // Estaba RESERVADO (0 cupos, 2 activas); vence una: 1 cupo y 1 activa -> DISPONIBLE
        assertEquals(Constantes.ESTADO_DISPONIBLE, Reglas.estadoProyecto(1, 1, false));
    }

    @Test
    public void exactamenteElMinimoEsElegible() {
        // Caso límite: 80.00 contra 80 (equals daría false; compareTo da 0)
        assertTrue(Reglas.esElegible(new java.math.BigDecimal("80.00"), new java.math.BigDecimal("80")));
    }

    @Test
    public void justoDebajoDelMinimoNoEsElegible() {
        assertFalse(Reglas.esElegible(new java.math.BigDecimal("79.99"), new java.math.BigDecimal("80.00")));
    }

    @Test
    public void arribaDelMinimoEsElegible() {
        assertTrue(Reglas.esElegible(new java.math.BigDecimal("82.50"), new java.math.BigDecimal("80.00")));
    }

    @Test(expected = IllegalArgumentException.class)
    public void esElegibleRechazaPorcentajeNulo() {
        Reglas.esElegible(null, new java.math.BigDecimal("80.00"));
    }

    @Test
    public void reservaActivaDeNoElegibleSeCancela() {
        assertEquals(Constantes.ACCION_RESERVA_CANCELAR,
            Reglas.accionReservaPorNoElegible(Constantes.RESERVA_ACTIVA));
    }

    @Test
    public void reservaConfirmadaDeNoElegibleSoloAlerta() {
        assertEquals(Constantes.ACCION_RESERVA_ALERTAR,
            Reglas.accionReservaPorNoElegible(Constantes.RESERVA_CONFIRMADA));
    }

    @Test
    public void sinReservaNoHayAccion() {
        assertEquals(Constantes.ACCION_RESERVA_NINGUNA, Reglas.accionReservaPorNoElegible(null));
    }

    @Test
    public void reservaCanceladaOVencidaNoTieneAccion() {
        assertEquals(Constantes.ACCION_RESERVA_NINGUNA,
            Reglas.accionReservaPorNoElegible(Constantes.RESERVA_CANCELADA));
        assertEquals(Constantes.ACCION_RESERVA_NINGUNA,
            Reglas.accionReservaPorNoElegible(Constantes.RESERVA_VENCIDA));
    }
}
