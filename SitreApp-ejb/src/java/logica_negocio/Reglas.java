package logica_negocio;

/**
 * Reglas de negocio puras: sin estado y sin acceso a datos.
 * Se pueden probar sin servidor ni base de datos.
 */
public final class Reglas {

    private Reglas() {}

    /**
     * Calcula el estado de un proyecto a partir de sus cupos y reservas.
     *
     * @param cuposDisponibles cupos que aun quedan libres
     * @param reservasActivas  reservas vigentes sobre el proyecto
     * @param retirado         true si el proyecto fue retirado
     * @return uno de los valores ESTADO_* de {@link Constantes}
     */
    public static String estadoProyecto(int cuposDisponibles, long reservasActivas, boolean retirado) {
        // Un proyecto retirado prevalece sobre cualquier otra condicion
        if (retirado) {
            return Constantes.ESTADO_RETIRADO;
        }
        // Mientras haya cupo, el proyecto sigue disponible
        if (cuposDisponibles > 0) {
            return Constantes.ESTADO_DISPONIBLE;
        }
        // Sin cupo pero con reservas vigentes: esta reservado
        if (reservasActivas > 0) {
            return Constantes.ESTADO_RESERVADO;
        }
        // Sin cupo y sin reservas: ya fue tomado
        return Constantes.ESTADO_TOMADO;
    }

    /**
     * HU-06 (numeral 12.4.4.5 del TecNM): es elegible quien tiene al menos el
     * porcentaje mínimo de créditos. Se compara con compareTo, no con equals,
     * porque 80.00 y 80 son iguales para compareTo pero no para equals.
     *
     * @param porcentaje porcentaje de créditos del estudiante
     * @param minimo     porcentaje mínimo del periodo vigente
     * @return true si porcentaje >= minimo
     */
    public static boolean esElegible(java.math.BigDecimal porcentaje, java.math.BigDecimal minimo) {
        if (porcentaje == null || minimo == null) {
            throw new IllegalArgumentException("El porcentaje y el mínimo son obligatorios.");
        }
        return porcentaje.compareTo(minimo) >= 0;
    }

    /**
     * HU-06 (decisión C9): qué se hace con la reserva vigente de un estudiante
     * que pasa a NO_ELEGIBLE. La ACTIVA se cancela, la CONFIRMADA solo se avisa
     * al administrador y cualquier otro caso no requiere acción.
     *
     * @param estatusReserva estatus de la reserva vigente, o null si no tiene
     * @return uno de los valores ACCION_RESERVA_* de {@link Constantes}
     */
    public static String accionReservaPorNoElegible(String estatusReserva) {
        if (Constantes.RESERVA_ACTIVA.equals(estatusReserva)) {
            return Constantes.ACCION_RESERVA_CANCELAR;
        }
        if (Constantes.RESERVA_CONFIRMADA.equals(estatusReserva)) {
            return Constantes.ACCION_RESERVA_ALERTAR;
        }
        return Constantes.ACCION_RESERVA_NINGUNA;
    }
}
