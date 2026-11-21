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

    // Reglas de negocio
    public static final int DIAS_VIGENCIA_RESERVA = 3;
    public static final int PLAZO_SLA_DIAS        = 10;

    // Carpeta para los archivos de anteproyecto. Se puede cambiar con la propiedad
    // del sistema -Dsitre.anteproyectos.dir=<ruta>; por defecto es ~/sitre/anteproyectos.
    // La carpeta no se crea aqui: quien la use (HU-09) debe crearla.
    public static final String RUTA_ANTEPROYECTOS = System.getProperty(
            "sitre.anteproyectos.dir",
            Paths.get(System.getProperty("user.home"), "sitre", "anteproyectos").toString());
}
