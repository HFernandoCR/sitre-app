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

    // ---- HU-07: ventanaCiclo, mesesCompletos y validarRangoPeriodo ----

    private static java.time.LocalDate d(int anio, int mes, int dia) {
        return java.time.LocalDate.of(anio, mes, dia);
    }

    private static void assertRechazo(String esperado, java.time.LocalDate inicio, java.time.LocalDate fin)
            throws Exception {
        try {
            Reglas.validarRangoPeriodo(inicio, fin, d(2027, 8, 1), d(2027, 12, 31), 4, 6);
            org.junit.Assert.fail("Debía rechazar: " + esperado);
        } catch (ReglaNegocioException e) {
            assertEquals(esperado, e.getMessage());
        }
    }

    @Test
    public void ventanaDeEneJun2027() throws Exception {
        java.time.LocalDate[] v = Reglas.ventanaCiclo("Ene-Jun 2027");
        assertEquals(d(2027, 1, 1), v[0]);
        assertEquals(d(2027, 6, 30), v[1]);
    }

    @Test
    public void ventanaDeAgoDic2027() throws Exception {
        java.time.LocalDate[] v = Reglas.ventanaCiclo("Ago-Dic 2027");
        assertEquals(d(2027, 8, 1), v[0]);
        assertEquals(d(2027, 12, 31), v[1]);
    }

    @Test
    public void ventanaIgnoraMayusculasYEspacios() throws Exception {
        java.time.LocalDate[] v = Reglas.ventanaCiclo("  ago-DIC 2027 ");
        assertEquals(d(2027, 8, 1), v[0]);
        assertEquals(d(2027, 12, 31), v[1]);
    }

    @Test
    public void ventanaConFebreroDeAnioBisiesto() throws Exception {
        assertEquals(d(2028, 2, 29), Reglas.ventanaCiclo("Ene-Feb 2028")[1]);
    }

    @Test
    public void ventanaRechazaFormatosDesconocidos() {
        String[] invalidos = {"Agosto-Dic 2027", "Xyz-Dic 2027", "Ago-Dic", "Ago Dic 2027", "Ago-Dic 27"};
        for (String ciclo : invalidos) {
            try {
                Reglas.ventanaCiclo(ciclo);
                org.junit.Assert.fail("Debía rechazar el formato: " + ciclo);
            } catch (ReglaNegocioException e) {
                assertEquals("Formato de periodo desconocido: \"" + ciclo
                    + "\". Se espera Mmm-Mmm AAAA, por ejemplo Ago-Dic 2027.", e.getMessage());
            }
        }
    }

    @Test
    public void ventanaRechazaSegundoMesAnteriorAlPrimero() {
        try {
            Reglas.ventanaCiclo("Dic-Ago 2027");
            org.junit.Assert.fail("Debía rechazar el orden de los meses");
        } catch (ReglaNegocioException e) {
            assertEquals("El periodo \"Dic-Ago 2027\" no es válido: el segundo mes es anterior al primero.",
                e.getMessage());
        }
    }

    @Test
    public void ventanaRechazaNuloOVacio() {
        for (String ciclo : new String[] {null, "", "   "}) {
            try {
                Reglas.ventanaCiclo(ciclo);
                org.junit.Assert.fail("Debía rechazar el periodo vacío");
            } catch (ReglaNegocioException e) {
                assertEquals("El periodo (semestre) es obligatorio.", e.getMessage());
            }
        }
    }

    @Test
    public void dieciseisDeAgostoAQuinceDeDiciembreSonCuatroMeses() {
        assertEquals(4, Reglas.mesesCompletos(d(2027, 8, 16), d(2027, 12, 15)));
    }

    @Test
    public void dieciseisDeAgostoACatorceDeDiciembreSonTresMeses() {
        assertEquals(3, Reglas.mesesCompletos(d(2027, 8, 16), d(2027, 12, 14)));
    }

    @Test
    public void primeroDeEneroATreintaDeJunioSonSeisMeses() {
        assertEquals(6, Reglas.mesesCompletos(d(2027, 1, 1), d(2027, 6, 30)));
    }

    @Test
    public void primeroDeAgostoATreintaYUnoDeDiciembreSonCincoMeses() {
        assertEquals(5, Reglas.mesesCompletos(d(2027, 8, 1), d(2027, 12, 31)));
    }

    @Test(expected = IllegalArgumentException.class)
    public void mesesCompletosRechazaFechaNula() {
        Reglas.mesesCompletos(null, d(2027, 12, 31));
    }

    @Test
    public void rangoDeCincoMesesDentroDeLaVentanaEsValido() throws Exception {
        Reglas.validarRangoPeriodo(d(2027, 8, 1), d(2027, 12, 31), d(2027, 8, 1), d(2027, 12, 31), 4, 6);
    }

    @Test
    public void rangoDeExactamenteElMinimoEsValido() throws Exception {
        Reglas.validarRangoPeriodo(d(2027, 8, 16), d(2027, 12, 15), d(2027, 8, 1), d(2027, 12, 31), 4, 6);
    }

    @Test
    public void rangoDeExactamenteElMaximoEsValido() throws Exception {
        Reglas.validarRangoPeriodo(d(2027, 1, 1), d(2027, 6, 30), d(2027, 1, 1), d(2027, 6, 30), 4, 6);
    }

    @Test
    public void rangoRechazaFechasNulas() throws Exception {
        assertRechazo("Las fechas de inicio y fin son obligatorias.", null, d(2027, 12, 31));
        assertRechazo("Las fechas de inicio y fin son obligatorias.", d(2027, 8, 1), null);
    }

    @Test
    public void rangoRechazaFinNoPosteriorAlInicio() throws Exception {
        assertRechazo("La fecha de fin debe ser posterior a la fecha de inicio.",
            d(2027, 12, 1), d(2027, 9, 1));
        assertRechazo("La fecha de fin debe ser posterior a la fecha de inicio.",
            d(2027, 9, 1), d(2027, 9, 1));
    }

    @Test
    public void rangoRechazaFechasFueraDeLaVentana() throws Exception {
        String esperado = "Las fechas deben estar dentro del periodo: del 01/08/2027 al 31/12/2027.";
        assertRechazo(esperado, d(2027, 7, 15), d(2027, 12, 15));
        assertRechazo(esperado, d(2027, 8, 16), d(2028, 1, 15));
    }

    @Test
    public void rangoRechazaDuracionFueraDeRango() throws Exception {
        assertRechazo("La duración es de 3 meses; debe estar entre 4 y 6 meses (numeral 12.4.1.2).",
            d(2027, 8, 16), d(2027, 11, 15));
    }

    @Test
    public void rangoRechazaDuracionMayorAlMaximo() throws Exception {
        try {
            Reglas.validarRangoPeriodo(d(2027, 1, 1), d(2027, 8, 31), d(2027, 1, 1), d(2027, 12, 31), 4, 6);
            org.junit.Assert.fail("Debía rechazar la duración de 8 meses");
        } catch (ReglaNegocioException e) {
            assertEquals("La duración es de 8 meses; debe estar entre 4 y 6 meses (numeral 12.4.1.2).",
                e.getMessage());
        }
    }

    @Test
    public void reasignacionPermitidaSinAnteproyectosYConOtroDocente() throws Exception {
        Reglas.validarReasignacion(0, 3L, 4L);
    }

    @Test
    public void reasignacionRechazaSiHayAnteproyectos() {
        try {
            Reglas.validarReasignacion(1, 3L, 4L);
            org.junit.Assert.fail("Debía rechazar por anteproyecto enviado");
        } catch (ReglaNegocioException e) {
            assertEquals("No se puede reasignar: el estudiante ya envió su anteproyecto.", e.getMessage());
        }
    }

    @Test
    public void reasignacionRechazaAlMismoDocente() {
        try {
            Reglas.validarReasignacion(0, 3L, 3L);
            org.junit.Assert.fail("Debía rechazar al mismo docente");
        } catch (ReglaNegocioException e) {
            assertEquals("El docente elegido ya es el revisor preliminar de este proyecto.", e.getMessage());
        }
    }

    @Test
    public void reasignacionConAnteproyectosYMismoDocenteReportaPrimeroElAnteproyecto() {
        try {
            Reglas.validarReasignacion(2, 3L, 3L);
            org.junit.Assert.fail("Debía rechazar");
        } catch (ReglaNegocioException e) {
            assertEquals("No se puede reasignar: el estudiante ya envió su anteproyecto.", e.getMessage());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void reasignacionRechazaDocenteActualNulo() throws Exception {
        Reglas.validarReasignacion(0, null, 4L);
    }

    @Test(expected = IllegalArgumentException.class)
    public void reasignacionRechazaDocenteNuevoNulo() throws Exception {
        Reglas.validarReasignacion(0, 3L, null);
    }

    private static void assertArchivoRechazado(String nombre, long bytes, String mensaje) {
        try {
            Reglas.validarArchivoAnteproyecto(nombre, bytes);
            org.junit.Assert.fail("Debía rechazar el archivo " + nombre);
        } catch (ReglaNegocioException e) {
            assertEquals(mensaje, e.getMessage());
        }
    }

    @Test
    public void archivoAnteproyectoAceptaPdfDocYDocx() throws Exception {
        Reglas.validarArchivoAnteproyecto("anteproyecto.pdf", 1024);
        Reglas.validarArchivoAnteproyecto("anteproyecto.doc", 1024);
        Reglas.validarArchivoAnteproyecto("anteproyecto.docx", 1024);
    }

    @Test
    public void archivoAnteproyectoNoDistingueMayusculas() throws Exception {
        Reglas.validarArchivoAnteproyecto("ANTEPROYECTO.PDF", 1024);
        Reglas.validarArchivoAnteproyecto("Anteproyecto.DocX", 1024);
    }

    @Test
    public void archivoAnteproyectoAceptaExactamenteElLimite() throws Exception {
        Reglas.validarArchivoAnteproyecto("anteproyecto.pdf", Constantes.TAMANO_MAXIMO_ARCHIVO);
    }

    @Test
    public void archivoAnteproyectoRechazaUnByteSobreElLimite() {
        assertArchivoRechazado("anteproyecto.pdf", Constantes.TAMANO_MAXIMO_ARCHIVO + 1,
            "El archivo excede el tamaño máximo de 10 MB.");
    }

    @Test
    public void archivoAnteproyectoRechazaExtensionNoPermitida() {
        String mensaje = "Solo se permiten archivos .pdf, .doc o .docx.";
        assertArchivoRechazado("instalador.exe", 1024, mensaje);
        assertArchivoRechazado("sin_extension", 1024, mensaje);
        assertArchivoRechazado("anteproyecto.pdf.exe", 1024, mensaje);
        assertArchivoRechazado("anteproyecto.txt", 1024, mensaje);
    }

    @Test
    public void archivoAnteproyectoRechazaRutasEnElNombre() {
        String mensaje = "El nombre del archivo no puede incluir rutas.";
        assertArchivoRechazado("../anteproyecto.pdf", 1024, mensaje);
        assertArchivoRechazado("carpeta/anteproyecto.pdf", 1024, mensaje);
        assertArchivoRechazado("C:\\Users\\anteproyecto.pdf", 1024, mensaje);
    }

    @Test
    public void archivoAnteproyectoRechazaNombreAusenteOVacio() {
        assertArchivoRechazado(null, 1024, "Debes seleccionar un archivo.");
        assertArchivoRechazado("", 1024, "Debes seleccionar un archivo.");
        assertArchivoRechazado("   ", 1024, "Debes seleccionar un archivo.");
    }

    @Test
    public void archivoAnteproyectoRechazaArchivoVacio() {
        assertArchivoRechazado("anteproyecto.pdf", 0, "El archivo está vacío.");
    }

    @Test
    public void archivoAnteproyectoReportaPrimeroLaRutaQueLaExtension() {
        assertArchivoRechazado("../malo.exe", 1024,
            "El nombre del archivo no puede incluir rutas.");
    }

    @Test
    public void archivoAnteproyectoReportaPrimeroLaExtensionQueElTamano() {
        assertArchivoRechazado("pesado.exe", Constantes.TAMANO_MAXIMO_ARCHIVO + 1,
            "Solo se permiten archivos .pdf, .doc o .docx.");
    }

    // 2026-12-07 es lunes.
    private static java.time.LocalDate dia(int diaDelMes) {
        return java.time.LocalDate.of(2026, 12, diaDelMes);
    }

    @Test
    public void diasHabilesDeLunesAViernesSonCuatro() {
        assertEquals(4, Reglas.diasHabiles(dia(7), dia(11)));
    }

    @Test
    public void diasHabilesNoCuentanElDiaDeInicio() {
        assertEquals(0, Reglas.diasHabiles(dia(7), dia(7)));
        assertEquals(1, Reglas.diasHabiles(dia(7), dia(8)));
    }

    @Test
    public void diasHabilesSaltanElFinDeSemana() {
        // viernes 11 a lunes 14: solo cuenta el lunes
        assertEquals(1, Reglas.diasHabiles(dia(11), dia(14)));
        // sábado 12 a domingo 13: ninguno
        assertEquals(0, Reglas.diasHabiles(dia(12), dia(13)));
        // sábado 12 a lunes 14: cuenta el lunes
        assertEquals(1, Reglas.diasHabiles(dia(12), dia(14)));
    }

    @Test
    public void diasHabilesDeDosSemanasSonDiez() {
        // lunes 7 a lunes 21: martes a viernes (4) + lunes a viernes (5) + lunes (1)
        assertEquals(10, Reglas.diasHabiles(dia(7), dia(21)));
    }

    @Test
    public void diasHabilesConHastaAnteriorADesdeSonCero() {
        assertEquals(0, Reglas.diasHabiles(dia(14), dia(7)));
    }

    @Test(expected = IllegalArgumentException.class)
    public void diasHabilesRechazaDesdeNulo() {
        Reglas.diasHabiles(null, dia(7));
    }

    @Test(expected = IllegalArgumentException.class)
    public void diasHabilesRechazaHastaNulo() {
        Reglas.diasHabiles(dia(7), null);
    }

    @Test
    public void semaforoVerdeHastaLaMitadDelPlazo() {
        assertEquals(Constantes.SEMAFORO_VERDE, Reglas.semaforo(0, 10));
        assertEquals(Constantes.SEMAFORO_VERDE, Reglas.semaforo(5, 10));
    }

    @Test
    public void semaforoAmarilloDespuesDeLaMitadYHastaElPlazo() {
        assertEquals(Constantes.SEMAFORO_AMARILLO, Reglas.semaforo(6, 10));
        assertEquals(Constantes.SEMAFORO_AMARILLO, Reglas.semaforo(10, 10));
    }

    @Test
    public void semaforoRojoCuandoSeExcedeElPlazo() {
        assertEquals(Constantes.SEMAFORO_ROJO, Reglas.semaforo(11, 10));
        assertEquals(Constantes.SEMAFORO_ROJO, Reglas.semaforo(30, 10));
    }

    @Test
    public void semaforoConPlazoImparUsaElLimiteExactoDelCincuentaPorCiento() {
        // plazo 5: la mitad es 2.5, así que 2 días es verde y 3 amarillo
        assertEquals(Constantes.SEMAFORO_VERDE, Reglas.semaforo(2, 5));
        assertEquals(Constantes.SEMAFORO_AMARILLO, Reglas.semaforo(3, 5));
    }

    @Test(expected = IllegalArgumentException.class)
    public void semaforoRechazaPlazoCero() {
        Reglas.semaforo(1, 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void semaforoRechazaDiasNegativos() {
        Reglas.semaforo(-1, 10);
    }

    @Test
    public void correoValidoSeAcepta() {
        assertTrue(Reglas.esCorreoValido("asesor@empresa.com"));
    }

    @Test
    public void correoSinArrobaSeRechaza() {
        assertFalse(Reglas.esCorreoValido("asesor.empresa.com"));
    }

    @Test
    public void correoSinPuntoEnDominioSeRechaza() {
        assertFalse(Reglas.esCorreoValido("asesor@empresa"));
    }

    @Test
    public void correoConEspaciosInternosSeRechaza() {
        assertFalse(Reglas.esCorreoValido("ase sor@empresa.com"));
    }

    @Test
    public void correoConEspaciosAlrededorSeAcepta() {
        assertTrue(Reglas.esCorreoValido("  asesor@empresa.com  "));
    }

    @Test
    public void correoNuloSeRechaza() {
        assertFalse(Reglas.esCorreoValido(null));
    }

    private static void assertCuposRechazados(Integer cupos) {
        try {
            Reglas.validarCupos(cupos);
            org.junit.Assert.fail("Debió rechazar los cupos " + cupos);
        } catch (ReglaNegocioException e) {
            assertEquals("Los cupos totales deben estar entre 1 y 99.", e.getMessage());
        }
    }

    @Test
    public void cuposCeroSeRechazan() {
        assertCuposRechazados(0);
    }

    @Test
    public void cuposCienSeRechazan() {
        assertCuposRechazados(100);
    }

    @Test
    public void cuposNuloSeRechaza() {
        assertCuposRechazados(null);
    }

    @Test
    public void cuposEnLosLimitesSeAceptan() throws ReglaNegocioException {
        Reglas.validarCupos(1);
        Reglas.validarCupos(99);
    }
}
