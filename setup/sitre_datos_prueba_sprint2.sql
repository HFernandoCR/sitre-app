-- =====================================================================
-- SITRE - Datos de prueba del Sprint 2 (HU-06 a HU-10)
-- Ejecutar DESPUÉS de sitre_esquema_postgresql16.sql,
-- sitre_datos_prueba.sql (o sitre_datos_prueba_ampliados.sql) y
-- sitre_datos_prueba_c4.sql.
-- Se puede ejecutar varias veces sin duplicar registros ni fallar.
-- =====================================================================
SET client_encoding = 'UTF8';

BEGIN;

-- 1. Asegurar al menos dos docentes con contraseña conocida (docente123)
INSERT INTO usuario (correo, contrasena_hash, rol) VALUES
  ('docente1@sitre.test', 'docente123', 'DOCENTE'),
  ('docente2@sitre.test', 'docente123', 'DOCENTE')
ON CONFLICT (correo) DO NOTHING;

UPDATE usuario
SET contrasena_hash = 'docente123'
WHERE rol = 'DOCENTE'
  AND contrasena_hash <> 'docente123';

INSERT INTO docente (id_usuario, nombre)
SELECT u.id_usuario, v.nombre
FROM usuario u
JOIN (VALUES
  ('docente1@sitre.test', 'Docente de Prueba Uno'),
  ('docente2@sitre.test', 'Docente de Prueba Dos')
) AS v(correo, nombre) ON v.correo = u.correo
ON CONFLICT (id_usuario) DO NOTHING;

-- 2. Estudiantes nuevos del Sprint 2 (contraseña est123, números 22160021..22160023
--    para no colisionar con estudiante1..3 básicos ni estudiante4..20 ampliados):
--    - estudiante2@sitre.test (ya existente): PENDIENTE con 82.50 % (> 80 %) para HU-06 (CP-19)
--    - estudiante21@sitre.test: PENDIENTE con 75.00 % (< 80 %) para HU-06 (CP-20)
--    - estudiante22@sitre.test: APROBADO con 88.00 %, reserva CONFIRMADA con revisor (HU-09/HU-10)
--    - estudiante23@sitre.test: APROBADO con 90.00 %, reserva CONFIRMADA sin revisor (HU-08/CP-31)
INSERT INTO usuario (correo, contrasena_hash, rol) VALUES
  ('estudiante21@sitre.test', 'est123', 'ESTUDIANTE'),
  ('estudiante22@sitre.test', 'est123', 'ESTUDIANTE'),
  ('estudiante23@sitre.test', 'est123', 'ESTUDIANTE')
ON CONFLICT (correo) DO NOTHING;

UPDATE usuario
SET contrasena_hash = 'est123'
WHERE rol = 'ESTUDIANTE'
  AND contrasena_hash <> 'est123';

INSERT INTO estudiante (id_usuario, numero_control, nombre, porcentaje_creditos, estatus_elegibilidad)
SELECT u.id_usuario, v.nc, v.nombre, v.pct, v.est::estatus_elegibilidad
FROM usuario u
JOIN (VALUES
  ('estudiante21@sitre.test', '22160021', 'Estudiante de Prueba 21', 75.00, 'PENDIENTE'),
  ('estudiante22@sitre.test', '22160022', 'Estudiante de Prueba 22', 88.00, 'APROBADO'),
  ('estudiante23@sitre.test', '22160023', 'Estudiante de Prueba 23', 90.00, 'APROBADO')
) AS v(correo, nc, nombre, pct, est) ON v.correo = u.correo
WHERE NOT EXISTS (
    SELECT 1 FROM estudiante e WHERE e.numero_control = v.nc
)
ON CONFLICT (id_usuario) DO NOTHING;

-- 3. Segundo periodo NO vigente para probar HU-07 (respeta uq_periodo_vigente)
INSERT INTO periodo_residencia (ciclo_escolar, fecha_inicio_oficial, fecha_fin_oficial, vigente)
VALUES ('Ago-Dic 2027', DATE '2027-08-16', DATE '2027-12-17', FALSE)
ON CONFLICT (ciclo_escolar) DO NOTHING;

-- 4. Proyectos en estado TOMADO (cupos_disponibles = 0, coherente con CHECK de proyecto)
INSERT INTO proyecto (
    id_organizacion, titulo, descripcion, objetivos, perfil_requerido, area,
    asesor_externo, correo_asesor_externo, cupos_totales, cupos_disponibles, estado
)
SELECT u.id_usuario, v.titulo, v.descr, v.obj, v.perfil, v.area,
       v.asesor, v.correo_ase, v.total, v.disp, v.estado::estado_proyecto
FROM usuario u
JOIN (VALUES
  ('empresa1@sitre.test',
   'Sistema de seguimiento de egresados',
   'Plataforma web para encuestas y trazabilidad laboral de egresados.',
   'Desarrollar el módulo de seguimiento y reportes estadísticos de egresados.',
   'Desarrollo web', 'Desarrollo web',
   'Asesor Uno', 'asesor1@empresa1.test',
   1::smallint, 0::smallint, 'TOMADO'),
  ('empresa2@sitre.test',
   'Automatización de respaldos institucionales',
   'Servicio programado de respaldos y verificación de integridad.',
   'Implementar y documentar rutinas automatizadas de respaldo en servidores.',
   'Redes y sistemas', 'Redes',
   'Asesor Dos', 'asesor2@empresa2.test',
   1::smallint, 0::smallint, 'TOMADO')
) AS v(correo, titulo, descr, obj, perfil, area, asesor, correo_ase, total, disp, estado)
  ON v.correo = u.correo
WHERE NOT EXISTS (
    SELECT 1 FROM proyecto p WHERE p.titulo = v.titulo
);

-- Versión 1 de cada proyecto que aún no la tenga
INSERT INTO version_proyecto (id_proyecto, numero_version, titulo, alcance)
SELECT p.id_proyecto, 1, p.titulo, p.descripcion
FROM proyecto p
ON CONFLICT (id_proyecto, numero_version) DO NOTHING;

-- 5. Reservas CONFIRMADAS de estudiantes APROBADOS en el periodo vigente
--    fecha_autorizacion, fecha_inicio_residencia y fecha_fin_residencia quedan NULL (Decisión P2).
INSERT INTO reserva (id_estudiante, id_proyecto, id_periodo, fecha_vencimiento, estatus)
SELECT u.id_usuario, p.id_proyecto, pe.id_periodo, now() + interval '3 days', 'CONFIRMADA'
FROM usuario u
JOIN estudiante e ON e.id_usuario = u.id_usuario
JOIN (VALUES
  ('estudiante22@sitre.test', 'Sistema de seguimiento de egresados'),
  ('estudiante23@sitre.test', 'Automatización de respaldos institucionales')
) AS v(correo, titulo) ON v.correo = u.correo
JOIN proyecto p ON p.titulo = v.titulo
JOIN periodo_residencia pe ON pe.vigente
WHERE e.estatus_elegibilidad = 'APROBADO'
  AND NOT EXISTS (
      SELECT 1 FROM reserva r
      WHERE r.id_estudiante = u.id_usuario
        AND r.id_periodo = pe.id_periodo
        AND r.estatus IN ('ACTIVA', 'CONFIRMADA')
  );

-- 6. Corregir la asignación REVISOR_PRELIMINAR previa de sitre_datos_prueba.sql:
--    Tenía plazo_sla = 5 (contradice Constantes.PLAZO_SLA_DIAS = 10) y estaba asociada a
--    'Monitoreo de redes internas', cuya única reserva es ACTIVA (contradice HU-08 y CP-29).
DELETE FROM asignacion_docente a
USING proyecto p
WHERE a.id_proyecto = p.id_proyecto
  AND p.titulo = 'Monitoreo de redes internas'
  AND a.tipo = 'REVISOR_PRELIMINAR'
  AND NOT EXISTS (
      SELECT 1 FROM reserva r
      WHERE r.id_proyecto = p.id_proyecto
        AND r.estatus = 'CONFIRMADA'
  )
  AND NOT EXISTS (
      SELECT 1 FROM anteproyecto ap
      WHERE ap.id_asignacion = a.id_asignacion
  );

-- 7. Asignación REVISOR_PRELIMINAR válida (plazo_sla = 10) sobre proyecto con reserva CONFIRMADA
--    Permite probar HU-09 y HU-10 con estudiante22@sitre.test y docente1@sitre.test sin esperar a HU-08,
--    mientras 'Automatización de respaldos institucionales' (estudiante23) queda sin revisor para HU-08.
INSERT INTO asignacion_docente (id_docente, id_periodo, tipo, id_proyecto, plazo_sla)
SELECT d.id_usuario, pe.id_periodo, 'REVISOR_PRELIMINAR', p.id_proyecto, 10
FROM usuario d
JOIN proyecto p ON p.titulo = 'Sistema de seguimiento de egresados'
JOIN periodo_residencia pe ON pe.vigente
WHERE d.correo = 'docente1@sitre.test'
  AND EXISTS (
      SELECT 1 FROM reserva r
      WHERE r.id_proyecto = p.id_proyecto
        AND r.id_periodo = pe.id_periodo
        AND r.estatus = 'CONFIRMADA'
  )
  AND NOT EXISTS (
      SELECT 1 FROM asignacion_docente a
      WHERE a.id_proyecto = p.id_proyecto
        AND a.id_periodo = pe.id_periodo
        AND a.tipo = 'REVISOR_PRELIMINAR'
        AND a.activa
  );

COMMIT;
