-- =====================================================================
-- SITRE - Sistema de Trámites de Residencias
-- Esquema de base de datos para PostgreSQL 16
-- Derivado del modelo de datos de la sección 3.5.1 (Tablas 40 a 55).
-- Los valores por omisión que el diccionario de datos no especifica
-- están marcados con el comentario "supuesto".
-- =====================================================================

-- ---------------------------------------------------------------------
-- Tipos enumerados (Tabla 41)
-- ---------------------------------------------------------------------
CREATE TYPE rol                  AS ENUM ('ADMINISTRADOR', 'COORDINADOR', 'DOCENTE', 'ESTUDIANTE', 'ORGANIZACION');
CREATE TYPE estatus_elegibilidad AS ENUM ('PENDIENTE', 'APROBADO', 'NO_ELEGIBLE');
CREATE TYPE estado_proyecto      AS ENUM ('DISPONIBLE', 'RESERVADO', 'TOMADO', 'RETIRADO');
CREATE TYPE estatus_reserva      AS ENUM ('ACTIVA', 'CONFIRMADA', 'CANCELADA', 'VENCIDA');
CREATE TYPE estatus_revision     AS ENUM ('ENVIADO', 'EN_REVISION', 'CON_COMENTARIOS', 'APROBADO');
CREATE TYPE tipo_asignacion      AS ENUM ('REVISOR_PRELIMINAR', 'REVISOR', 'ASESOR');
CREATE TYPE tipo_documento       AS ENUM ('OFICIO_REVISION', 'ANEXO_ACEPTACION', 'SOLICITUD', 'OFICIO_ASESOR', 'OFICIO_REVISOR');
CREATE TYPE estatus_documento    AS ENUM ('GENERADO', 'ENVIADO', 'LISTO_PARA_FIRMA', 'FIRMADO_Y_SELLADO', 'ENTREGADO');
CREATE TYPE canal                AS ENUM ('CORREO', 'INTERNA');

-- ---------------------------------------------------------------------
-- Usuario y subclases (Tablas 43 a 46): una tabla por subclase
-- ---------------------------------------------------------------------
CREATE TABLE usuario (
    id_usuario      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    correo          VARCHAR(150) NOT NULL UNIQUE,
    contrasena_hash VARCHAR(255) NOT NULL,
    rol             rol          NOT NULL,
    fecha_registro  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_usuario_id_rol UNIQUE (id_usuario, rol)
);

CREATE TABLE estudiante (
    id_usuario           BIGINT               PRIMARY KEY,
    rol                  rol                  NOT NULL DEFAULT 'ESTUDIANTE' CHECK (rol = 'ESTUDIANTE'),
    numero_control       VARCHAR(10)          NOT NULL UNIQUE,
    nombre               VARCHAR(150)         NOT NULL,
    porcentaje_creditos  NUMERIC(5,2)         NOT NULL CHECK (porcentaje_creditos BETWEEN 0 AND 100),
    estatus_elegibilidad estatus_elegibilidad NOT NULL DEFAULT 'PENDIENTE',
    FOREIGN KEY (id_usuario, rol) REFERENCES usuario (id_usuario, rol) ON DELETE CASCADE
);

CREATE TABLE docente (
    id_usuario BIGINT       PRIMARY KEY,
    rol        rol          NOT NULL DEFAULT 'DOCENTE' CHECK (rol = 'DOCENTE'),
    nombre     VARCHAR(150) NOT NULL,
    FOREIGN KEY (id_usuario, rol) REFERENCES usuario (id_usuario, rol) ON DELETE CASCADE
);

CREATE TABLE organizacion (
    id_usuario      BIGINT       PRIMARY KEY,
    rol             rol          NOT NULL DEFAULT 'ORGANIZACION' CHECK (rol = 'ORGANIZACION'),
    nombre          VARCHAR(200) NOT NULL,
    nombre_contacto VARCHAR(150) NOT NULL,
    telefono        VARCHAR(15)  NOT NULL,
    FOREIGN KEY (id_usuario, rol) REFERENCES usuario (id_usuario, rol) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- Periodo de residencia (Tabla 47)
-- ---------------------------------------------------------------------
CREATE TABLE periodo_residencia (
    id_periodo                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ciclo_escolar              VARCHAR(30)  NOT NULL UNIQUE,
    fecha_inicio_oficial       DATE         NOT NULL,
    fecha_fin_oficial          DATE         NOT NULL,
    duracion_minima_meses      SMALLINT     NOT NULL DEFAULT 4 CHECK (duracion_minima_meses > 0),
    duracion_maxima_meses      SMALLINT     NOT NULL DEFAULT 6,
    porcentaje_creditos_minimo NUMERIC(5,2) NOT NULL DEFAULT 80.00 CHECK (porcentaje_creditos_minimo BETWEEN 0 AND 100),
    vigente                    BOOLEAN      NOT NULL DEFAULT FALSE,   -- supuesto: un periodo nuevo no es vigente hasta marcarlo
    CHECK (fecha_fin_oficial > fecha_inicio_oficial),
    CHECK (duracion_maxima_meses >= duracion_minima_meses)
);
-- Solo un periodo puede ser el vigente
CREATE UNIQUE INDEX uq_periodo_vigente ON periodo_residencia (vigente) WHERE vigente;

-- ---------------------------------------------------------------------
-- Proyecto y sus versiones (Tablas 48 y 49)
-- ---------------------------------------------------------------------
CREATE TABLE proyecto (
    id_proyecto           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_organizacion       BIGINT          NOT NULL REFERENCES organizacion (id_usuario) ON DELETE RESTRICT,
    titulo                VARCHAR(250)    NOT NULL,
    descripcion           TEXT            NOT NULL,
    objetivos             TEXT            NOT NULL,
    perfil_requerido      VARCHAR(200)    NOT NULL,
    area                  VARCHAR(100)    NOT NULL,
    asesor_externo        VARCHAR(150)    NOT NULL,
    correo_asesor_externo VARCHAR(150)    NOT NULL,
    cupos_totales         SMALLINT        NOT NULL CHECK (cupos_totales > 0),
    cupos_disponibles     SMALLINT        NOT NULL,
    estado                estado_proyecto NOT NULL DEFAULT 'DISPONIBLE',
    fecha_registro        TIMESTAMPTZ     NOT NULL DEFAULT now(),
    CHECK (cupos_disponibles BETWEEN 0 AND cupos_totales),
    -- DISPONIBLE exige cupos libres; RESERVADO y TOMADO exigen cero cupos libres
    CHECK (
        (estado = 'DISPONIBLE' AND cupos_disponibles > 0)
        OR (estado IN ('RESERVADO', 'TOMADO') AND cupos_disponibles = 0)
        OR estado = 'RETIRADO'
    )
);

CREATE TABLE version_proyecto (
    id_proyecto    BIGINT      NOT NULL REFERENCES proyecto (id_proyecto) ON DELETE CASCADE,
    numero_version SMALLINT    NOT NULL CHECK (numero_version > 0),
    titulo         VARCHAR(250) NOT NULL,
    alcance        TEXT        NOT NULL,
    fecha_cambio   TIMESTAMPTZ NOT NULL DEFAULT now(),   -- supuesto: el diccionario no indica valor por omisión
    PRIMARY KEY (id_proyecto, numero_version)
);

-- ---------------------------------------------------------------------
-- Reserva (Tabla 50)
-- ---------------------------------------------------------------------
CREATE TABLE reserva (
    id_reserva              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_estudiante           BIGINT          NOT NULL REFERENCES estudiante (id_usuario)         ON DELETE RESTRICT,
    id_proyecto             BIGINT          NOT NULL REFERENCES proyecto (id_proyecto)          ON DELETE RESTRICT,
    id_periodo              BIGINT          NOT NULL REFERENCES periodo_residencia (id_periodo) ON DELETE RESTRICT,
    fecha_reserva           TIMESTAMPTZ     NOT NULL DEFAULT now(),
    fecha_vencimiento       TIMESTAMPTZ     NOT NULL,
    estatus                 estatus_reserva NOT NULL DEFAULT 'ACTIVA',
    fecha_autorizacion      DATE,
    fecha_inicio_residencia DATE,
    fecha_fin_residencia    DATE,
    CHECK (fecha_vencimiento > fecha_reserva),
    CHECK (fecha_inicio_residencia IS NULL OR estatus = 'CONFIRMADA'),
    CHECK (fecha_fin_residencia IS NULL
           OR (fecha_inicio_residencia IS NOT NULL AND fecha_fin_residencia > fecha_inicio_residencia))
);
-- Un estudiante tiene como máximo una reserva ACTIVA o CONFIRMADA por periodo
CREATE UNIQUE INDEX uq_reserva_vigente
    ON reserva (id_estudiante, id_periodo)
    WHERE estatus IN ('ACTIVA', 'CONFIRMADA');

-- ---------------------------------------------------------------------
-- Asignación de docentes (Tabla 51): arco exclusivo proyecto / estudiante
-- ---------------------------------------------------------------------
CREATE TABLE asignacion_docente (
    id_asignacion    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_docente       BIGINT          NOT NULL REFERENCES docente (id_usuario)            ON DELETE RESTRICT,
    id_periodo       BIGINT          NOT NULL REFERENCES periodo_residencia (id_periodo) ON DELETE RESTRICT,
    tipo             tipo_asignacion NOT NULL,
    id_proyecto      BIGINT          REFERENCES proyecto (id_proyecto)                   ON DELETE RESTRICT,
    id_estudiante    BIGINT          REFERENCES estudiante (id_usuario)                  ON DELETE RESTRICT,
    fecha_asignacion DATE            NOT NULL DEFAULT CURRENT_DATE,
    plazo_sla        SMALLINT,
    activa           BOOLEAN         NOT NULL DEFAULT TRUE,   -- supuesto: una asignación nueva cuenta en la carga
    CHECK (
        (tipo IN ('REVISOR_PRELIMINAR', 'REVISOR') AND id_proyecto IS NOT NULL AND id_estudiante IS NULL)
        OR (tipo = 'ASESOR' AND id_estudiante IS NOT NULL AND id_proyecto IS NULL)
    ),
    CHECK (tipo <> 'REVISOR_PRELIMINAR' OR (plazo_sla IS NOT NULL AND plazo_sla > 0))
);

-- ---------------------------------------------------------------------
-- Anteproyecto (Tabla 52)
-- ---------------------------------------------------------------------
CREATE TABLE anteproyecto (
    id_anteproyecto BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_estudiante   BIGINT           NOT NULL REFERENCES estudiante (id_usuario)                ON DELETE RESTRICT,
    id_proyecto     BIGINT           NOT NULL REFERENCES proyecto (id_proyecto)                 ON DELETE RESTRICT,
    id_asignacion   BIGINT           NOT NULL REFERENCES asignacion_docente (id_asignacion)     ON DELETE RESTRICT,
    version         SMALLINT         NOT NULL,
    archivo         VARCHAR(255)     NOT NULL,
    fecha_envio     TIMESTAMPTZ      NOT NULL DEFAULT now(),
    estatus         estatus_revision NOT NULL DEFAULT 'ENVIADO',
    comentarios     TEXT,
    fecha_dictamen  TIMESTAMPTZ,
    CONSTRAINT uq_anteproyecto_version UNIQUE (id_estudiante, id_proyecto, version),
    CHECK (estatus <> 'CON_COMENTARIOS' OR comentarios IS NOT NULL),
    CHECK (
        (estatus IN ('CON_COMENTARIOS', 'APROBADO') AND fecha_dictamen IS NOT NULL)
        OR (estatus IN ('ENVIADO', 'EN_REVISION') AND fecha_dictamen IS NULL)
    )
);

-- ---------------------------------------------------------------------
-- Documento (Tabla 53): arco exclusivo proyecto / estudiante
-- ---------------------------------------------------------------------
CREATE TABLE documento (
    id_documento  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    folio         VARCHAR(30)       NOT NULL,
    tipo          tipo_documento    NOT NULL,
    fecha_emision DATE              NOT NULL DEFAULT CURRENT_DATE,
    estatus       estatus_documento NOT NULL DEFAULT 'GENERADO',
    archivo_pdf   VARCHAR(255)      NOT NULL,
    id_proyecto   BIGINT            REFERENCES proyecto (id_proyecto)    ON DELETE RESTRICT,
    id_estudiante BIGINT            REFERENCES estudiante (id_usuario)   ON DELETE RESTRICT,
    CONSTRAINT uq_documento_folio_tipo UNIQUE (folio, tipo),
    CHECK (
        (tipo IN ('OFICIO_REVISION', 'OFICIO_REVISOR') AND id_proyecto IS NOT NULL AND id_estudiante IS NULL)
        OR (tipo IN ('ANEXO_ACEPTACION', 'SOLICITUD', 'OFICIO_ASESOR') AND id_estudiante IS NOT NULL AND id_proyecto IS NULL)
    )
);

-- ---------------------------------------------------------------------
-- Notificación (Tabla 54)
-- ---------------------------------------------------------------------
CREATE TABLE notificacion (
    id_notificacion BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_usuario      BIGINT      NOT NULL REFERENCES usuario (id_usuario) ON DELETE CASCADE,
    canal           canal       NOT NULL,
    mensaje         TEXT        NOT NULL,
    fecha_envio     TIMESTAMPTZ NOT NULL DEFAULT now(),
    leida           BOOLEAN     NOT NULL DEFAULT FALSE
);

-- ---------------------------------------------------------------------
-- Índices de consulta
-- PostgreSQL indexa automáticamente las llaves primarias y las
-- restricciones UNIQUE, pero no las llaves foráneas. Cada índice
-- siguiente atiende una consulta concreta de los diagramas de secuencia.
-- ---------------------------------------------------------------------
CREATE INDEX ix_proyecto_estado_area     ON proyecto (estado, area);                                   -- ConsultarBancoProyectos
CREATE INDEX ix_proyecto_organizacion    ON proyecto (id_organizacion);                                -- detalle con su organización
CREATE INDEX ix_reserva_proyecto         ON reserva (id_proyecto, estatus);                            -- ElegirProyecto, RetirarProyecto
CREATE INDEX ix_reserva_vencimiento      ON reserva (fecha_vencimiento) WHERE estatus = 'ACTIVA';      -- LiberarReservasVencidas
CREATE INDEX ix_asignacion_proyecto      ON asignacion_docente (id_proyecto, tipo) WHERE activa;       -- AsignarRevisorPreliminar, EnviarAnteproyecto
CREATE INDEX ix_asignacion_docente       ON asignacion_docente (id_docente, id_periodo) WHERE activa;  -- vista v_carga_docente
CREATE INDEX ix_anteproyecto_asignacion  ON anteproyecto (id_asignacion);                              -- AbrirAnteproyecto
CREATE INDEX ix_notificacion_usuario     ON notificacion (id_usuario, fecha_envio DESC);              -- ConsultarNotificaciones

-- ---------------------------------------------------------------------
-- Vista del atributo derivado /cargaActiva de Docente (Tabla 55)
-- Cuenta las asignaciones activas del periodo vigente e incluye con
-- carga cero a los docentes sin asignaciones.
-- ---------------------------------------------------------------------
CREATE VIEW v_carga_docente AS
SELECT d.id_usuario AS id_docente,
       d.nombre,
       COUNT(a.id_asignacion) AS carga_activa
FROM docente d
LEFT JOIN asignacion_docente a
       ON a.id_docente = d.id_usuario
      AND a.activa
      AND a.id_periodo = (SELECT p.id_periodo FROM periodo_residencia p WHERE p.vigente)
GROUP BY d.id_usuario, d.nombre;
