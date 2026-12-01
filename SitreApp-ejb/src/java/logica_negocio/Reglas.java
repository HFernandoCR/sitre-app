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
}
