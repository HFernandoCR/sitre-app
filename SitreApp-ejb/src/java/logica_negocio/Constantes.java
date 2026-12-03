package logica_negocio;

import java.nio.file.Paths;

public final class Constantes {

    private Constantes() {}

    // Roles
    public static final String ROL_ADMINISTRADOR = "ADMINISTRADOR";
    public static final String ROL_COORDINADOR   = "COORDINADOR";
    public static final String ROL_DOCENTE        = "DOCENTE";
    public static final String ROL_ESTUDIANTE     = "ESTUDIANTE";
    public static final String ROL_ORGANIZACION   = "ORGANIZACION";

    // Estado del proyecto
    public static final String ESTADO_DISPONIBLE = "DISPONIBLE";
    public static final String ESTADO_RESERVADO  = "RESERVADO";
    public static final String ESTADO_TOMADO     = "TOMADO";
    public static final String ESTADO_RETIRADO   = "RETIRADO";

    // Estatus de reserva
    public static final String RESERVA_ACTIVA     = "ACTIVA";
    public static final String RESERVA_CONFIRMADA = "CONFIRMADA";
    public static final String RESERVA_CANCELADA  = "CANCELADA";
    public static final String RESERVA_VENCIDA    = "VENCIDA";

    // Acción sobre la reserva de quien pasa a NO_ELEGIBLE (HU-06, decisión C9)
    public static final String ACCION_RESERVA_CANCELAR = "CANCELAR";
    public static final String ACCION_RESERVA_ALERTAR  = "ALERTAR";
    public static final String ACCION_RESERVA_NINGUNA  = "NINGUNA";

    // Estatus de elegibilidad
    public static final String ELEGIBILIDAD_PENDIENTE    = "PENDIENTE";
    public static final String ELEGIBILIDAD_APROBADO     = "APROBADO";
    public static final String ELEGIBILIDAD_NO_ELEGIBLE  = "NO_ELEGIBLE";

    // Estatus de revision (anteproyecto)
    public static final String REVISION_ENVIADO          = "ENVIADO";
    public static final String REVISION_EN_REVISION      = "EN_REVISION";
    public static final String REVISION_CON_COMENTARIOS  = "CON_COMENTARIOS";
    public static final String REVISION_APROBADO         = "APROBADO";

    // Tipo de asignacion docente
    public static final String ASIGNACION_REVISOR_PRELIMINAR = "REVISOR_PRELIMINAR";
    public static final String ASIGNACION_REVISOR            = "REVISOR";
    public static final String ASIGNACION_ASESOR             = "ASESOR";

    // Canal de notificacion
    public static final String CANAL_INTERNO = "INTERNA";
    public static final String CANAL_CORREO  = "CORREO";

    // Tipo de documento
    public static final String DOC_OFICIO_REVISION  = "OFICIO_REVISION";
    public static final String DOC_ANEXO_ACEPTACION = "ANEXO_ACEPTACION";
    public static final String DOC_SOLICITUD        = "SOLICITUD";
    public static final String DOC_OFICIO_ASESOR    = "OFICIO_ASESOR";
    public static final String DOC_OFICIO_REVISOR   = "OFICIO_REVISOR";

    // Estatus de documento
    public static final String DOCUMENTO_GENERADO          = "GENERADO";
    public static final String DOCUMENTO_ENVIADO           = "ENVIADO";
    public static final String DOCUMENTO_LISTO_PARA_FIRMA  = "LISTO_PARA_FIRMA";
    public static final String DOCUMENTO_FIRMADO_Y_SELLADO = "FIRMADO_Y_SELLADO";
    public static final String DOCUMENTO_ENTREGADO         = "ENTREGADO";

    // Prefijos de folio
    public static final String FOLIO_OFICIO_REVISION  = "OR";
    public static final String FOLIO_ANEXO_ACEPTACION = "AA";
    public static final String FOLIO_SOLICITUD        = "SR";
    public static final String FOLIO_OFICIO_ASESOR    = "OA";
    public static final String FOLIO_OFICIO_REVISOR   = "OV";

    // Semaforo del SLA
    public static final String SEMAFORO_VERDE          = "VERDE";
    public static final String SEMAFORO_AMARILLO       = "AMARILLO";
    public static final String SEMAFORO_ROJO           = "ROJO";
    public static final int    SLA_PORCENTAJE_AMARILLO = 50;

    // Reglas de negocio
    public static final int DIAS_VIGENCIA_RESERVA = 3;
    public static final int PLAZO_SLA_DIAS        = 10;

    // Rango permitido de cupos totales por proyecto
    public static final int CUPOS_MINIMOS = 1;
    public static final int CUPOS_MAXIMOS = 99;

    // Tamano maximo permitido por archivo (10 MB en bytes)
    public static final long TAMANO_MAXIMO_ARCHIVO = 10L * 1024 * 1024;

    // Carpeta para los archivos de anteproyecto. Se puede cambiar con la propiedad
    // del sistema -Dsitre.anteproyectos.dir=<ruta>; por defecto es ~/sitre/anteproyectos.
    // La aplicacion la crea al guardar el primer archivo (lo implementa la HU-09).
    public static final String RUTA_ANTEPROYECTOS = System.getProperty(
            "sitre.anteproyectos.dir",
            Paths.get(System.getProperty("user.home"), "sitre", "anteproyectos").toString());

    // Carpeta para los documentos generados. Se puede cambiar con la propiedad
    // del sistema -Dsitre.documentos.dir=<ruta>; por defecto es ~/sitre/documentos.
    // La aplicacion la crea al guardar el primer archivo.
    public static final String RUTA_DOCUMENTOS = System.getProperty(
            "sitre.documentos.dir",
            Paths.get(System.getProperty("user.home"), "sitre", "documentos").toString());
}
