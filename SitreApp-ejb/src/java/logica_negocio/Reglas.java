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

    private static final java.time.format.DateTimeFormatter FORMATO_FECHA =
        java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final java.util.regex.Pattern PATRON_CICLO =
        java.util.regex.Pattern.compile("^([a-z]{3})-([a-z]{3})\\s+(\\d{4})$");

    private static final String[] MESES_ABREVIADOS = {
        "ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic"
    };

    private static int numeroDeMes(String abreviatura) {
        for (int i = 0; i < MESES_ABREVIADOS.length; i++) {
            if (MESES_ABREVIADOS[i].equals(abreviatura)) {
                return i + 1;
            }
        }
        return -1;
    }

    /**
     * HU-07 (decisión C10): límites para elegir fechas, derivados del texto de
     * ciclo_escolar con formato "Mmm-Mmm AAAA" (por ejemplo "Ago-Dic 2027"):
     * del primer día del primer mes al último día del segundo. Acepta
     * mayúsculas o minúsculas y espacios alrededor.
     *
     * @param ciclo texto del ciclo escolar (periodo semestral)
     * @return arreglo {ventanaInicio, ventanaFin}
     * @throws ReglaNegocioException si el formato es desconocido o el segundo
     *         mes es anterior al primero
     */
    public static java.time.LocalDate[] ventanaCiclo(String ciclo) throws ReglaNegocioException {
        if (ciclo == null || ciclo.trim().isEmpty()) {
            throw new ReglaNegocioException("El periodo (semestre) es obligatorio.");
        }
        java.util.regex.Matcher m = PATRON_CICLO.matcher(ciclo.trim().toLowerCase());
        int primero = -1;
        int segundo = -1;
        if (m.matches()) {
            primero = numeroDeMes(m.group(1));
            segundo = numeroDeMes(m.group(2));
        }
        if (primero < 0 || segundo < 0) {
            throw new ReglaNegocioException("Formato de periodo desconocido: \"" + ciclo.trim()
                + "\". Se espera Mmm-Mmm AAAA, por ejemplo Ago-Dic 2027.");
        }
        if (segundo < primero) {
            throw new ReglaNegocioException("El periodo \"" + ciclo.trim()
                + "\" no es válido: el segundo mes es anterior al primero.");
        }
        int anio = Integer.parseInt(m.group(3));
        java.time.LocalDate inicio = java.time.LocalDate.of(anio, primero, 1);
        java.time.LocalDate fin = java.time.LocalDate.of(anio, segundo, 1)
            .with(java.time.temporal.TemporalAdjusters.lastDayOfMonth());
        return new java.time.LocalDate[] {inicio, fin};
    }

    /**
     * HU-07 y HU-16 (decisión C12): meses completos con fin inclusivo. Un mes
     * incompleto no cuenta. Por ejemplo, del 16/08 al 15/12 son 4 meses y del
     * 16/08 al 14/12 son 3.
     *
     * @param inicio primer día de la residencia
     * @param fin    último día de la residencia (se cuenta)
     * @return meses completos entre inicio y fin + 1 día
     */
    public static long mesesCompletos(java.time.LocalDate inicio, java.time.LocalDate fin) {
        if (inicio == null || fin == null) {
            throw new IllegalArgumentException("Las fechas de inicio y fin son obligatorias.");
        }
        return java.time.temporal.ChronoUnit.MONTHS.between(inicio, fin.plusDays(1));
    }

    /**
     * HU-07 (numeral 12.4.1.2 del TecNM): valida el rango de fechas de un
     * periodo. Los motivos se revisan en este orden: fechas nulas, fin no
     * posterior al inicio, fecha fuera de la ventana y duración fuera de rango.
     *
     * @param inicio        fecha de inicio elegida
     * @param fin           fecha de fin elegida
     * @param ventanaInicio primer día permitido (de {@link #ventanaCiclo})
     * @param ventanaFin    último día permitido (de {@link #ventanaCiclo})
     * @param minMeses      duración mínima en meses
     * @param maxMeses      duración máxima en meses
     * @throws ReglaNegocioException con el motivo exacto del rechazo
     */
    public static void validarRangoPeriodo(java.time.LocalDate inicio, java.time.LocalDate fin,
            java.time.LocalDate ventanaInicio, java.time.LocalDate ventanaFin,
            int minMeses, int maxMeses) throws ReglaNegocioException {
        if (ventanaInicio == null || ventanaFin == null || minMeses > maxMeses) {
            throw new IllegalArgumentException("La ventana y la duración del periodo no son válidas.");
        }
        if (inicio == null || fin == null) {
            throw new ReglaNegocioException("Las fechas de inicio y fin son obligatorias.");
        }
        if (!fin.isAfter(inicio)) {
            throw new ReglaNegocioException("La fecha de fin debe ser posterior a la fecha de inicio.");
        }
        if (inicio.isBefore(ventanaInicio) || fin.isAfter(ventanaFin)) {
            throw new ReglaNegocioException("Las fechas deben estar dentro del periodo: del "
                + ventanaInicio.format(FORMATO_FECHA) + " al " + ventanaFin.format(FORMATO_FECHA) + ".");
        }
        long meses = mesesCompletos(inicio, fin);
        if (meses < minMeses || meses > maxMeses) {
            throw new ReglaNegocioException("La duración es de " + meses
                + " meses; debe estar entre " + minMeses + " y " + maxMeses
                + " meses (numeral 12.4.1.2).");
        }
    }

    /**
     * HU-08, decision C14: un revisor preliminar solo se reasigna si ninguna
     * fila de anteproyecto esta ligada a la asignacion actual (sin importar su
     * estatus) y si el docente nuevo es distinto del actual.
     */
    public static void validarReasignacion(long anteproyectos, Long idDocenteActual, Long idDocenteNuevo)
            throws ReglaNegocioException {
        if (idDocenteActual == null || idDocenteNuevo == null) {
            throw new IllegalArgumentException("Los docentes actual y nuevo son obligatorios.");
        }
        if (anteproyectos > 0) {
            throw new ReglaNegocioException(
                "No se puede reasignar: el estudiante ya envió su anteproyecto.");
        }
        if (idDocenteActual.equals(idDocenteNuevo)) {
            throw new ReglaNegocioException(
                "El docente elegido ya es el revisor preliminar de este proyecto.");
        }
    }

    /**
     * HU-09: valida el archivo de un anteproyecto. Solo se aceptan .pdf, .doc y
     * .docx (sin distinguir mayúsculas), de hasta 10 MB y con un nombre sin rutas.
     * Se reporta el primer problema encontrado, en este orden: archivo ausente,
     * archivo vacío, rutas en el nombre, extensión y tamaño.
     *
     * @param nombre nombre del archivo tal como lo envió el navegador
     * @param bytes  tamaño del archivo en bytes
     */
    public static void validarArchivoAnteproyecto(String nombre, long bytes)
            throws ReglaNegocioException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ReglaNegocioException("Debes seleccionar un archivo.");
        }
        if (bytes <= 0) {
            throw new ReglaNegocioException("El archivo está vacío.");
        }
        if (nombre.indexOf('/') >= 0 || nombre.indexOf('\\') >= 0) {
            throw new ReglaNegocioException("El nombre del archivo no puede incluir rutas.");
        }
        String minusculas = nombre.trim().toLowerCase(java.util.Locale.ROOT);
        if (!minusculas.endsWith(".pdf") && !minusculas.endsWith(".doc")
                && !minusculas.endsWith(".docx")) {
            throw new ReglaNegocioException("Solo se permiten archivos .pdf, .doc o .docx.");
        }
        if (bytes > Constantes.TAMANO_MAXIMO_ARCHIVO) {
            throw new ReglaNegocioException("El archivo excede el tamaño máximo de 10 MB.");
        }
    }

    /**
     * HU-10 (decisión P3): días hábiles transcurridos entre dos fechas. Cuenta de
     * lunes a viernes los días posteriores a {@code desde} hasta {@code hasta}
     * inclusive; el día {@code desde} no cuenta y los festivos no se descuentan.
     * Si {@code hasta} no es posterior a {@code desde}, el resultado es 0.
     */
    public static int diasHabiles(java.time.LocalDate desde, java.time.LocalDate hasta) {
        if (desde == null || hasta == null) {
            throw new IllegalArgumentException("Las fechas desde y hasta son obligatorias.");
        }
        int dias = 0;
        for (java.time.LocalDate dia = desde.plusDays(1); !dia.isAfter(hasta); dia = dia.plusDays(1)) {
            java.time.DayOfWeek d = dia.getDayOfWeek();
            if (d != java.time.DayOfWeek.SATURDAY && d != java.time.DayOfWeek.SUNDAY) {
                dias++;
            }
        }
        return dias;
    }

    /**
     * HU-10 y HU-11 (decisión P3): color del semáforo del SLA. VERDE hasta el
     * {@link Constantes#SLA_PORCENTAJE_AMARILLO} % del plazo, AMARILLO hasta el
     * plazo completo y ROJO cuando se excede. Con plazo 10: verde de 0 a 5 días,
     * amarillo de 6 a 10 y rojo de 11 en adelante.
     */
    public static String semaforo(int diasHabiles, int plazo) {
        if (plazo <= 0) {
            throw new IllegalArgumentException("El plazo debe ser mayor que cero.");
        }
        if (diasHabiles < 0) {
            throw new IllegalArgumentException("Los días hábiles no pueden ser negativos.");
        }
        if ((long) diasHabiles * 100 <= (long) plazo * Constantes.SLA_PORCENTAJE_AMARILLO) {
            return Constantes.SEMAFORO_VERDE;
        }
        if (diasHabiles <= plazo) {
            return Constantes.SEMAFORO_AMARILLO;
        }
        return Constantes.SEMAFORO_ROJO;
    }

    private static final java.util.regex.Pattern PATRON_CORREO =
        java.util.regex.Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    /**
     * Indica si el texto tiene forma de correo: algo@dominio.ext, sin espacios
     * internos. Se evalúa sobre el valor recortado; un valor nulo no es válido.
     */
    public static boolean esCorreoValido(String correo) {
        return correo != null && PATRON_CORREO.matcher(correo.trim()).matches();
    }

    /**
     * Valida el rango de cupos totales de un proyecto.
     *
     * @throws ReglaNegocioException si es nulo o queda fuera de 1 a 99
     */
    public static void validarCupos(Integer cupos) throws ReglaNegocioException {
        if (cupos == null || cupos < Constantes.CUPOS_MINIMOS || cupos > Constantes.CUPOS_MAXIMOS) {
            throw new ReglaNegocioException("Los cupos totales deben estar entre "
                + Constantes.CUPOS_MINIMOS + " y " + Constantes.CUPOS_MAXIMOS + ".");
        }
    }
}
