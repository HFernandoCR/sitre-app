-- =====================================================================
-- SITRE - Datos de prueba
-- Ejecutar DESPUÉS de sitre_esquema_postgresql16.sql.
-- Se puede ejecutar varias veces: no duplica lo que ya existe.
-- Los correos terminan en @sitre.test y los hashes son de relleno:
-- son datos de desarrollo, no usar en producción.
-- =====================================================================
BEGIN;

-- Usuarios (uno por rol, dos docentes, tres estudiantes, dos organizaciones)
INSERT INTO usuario (correo, contrasena_hash, rol) VALUES
  ('admin@sitre.test',       'HASH_DE_PRUEBA', 'ADMINISTRADOR'),
  ('coordinacion@sitre.test','HASH_DE_PRUEBA', 'COORDINADOR'),
  ('docente1@sitre.test',    'HASH_DE_PRUEBA', 'DOCENTE'),
  ('docente2@sitre.test',    'HASH_DE_PRUEBA', 'DOCENTE'),
  ('estudiante1@sitre.test', 'HASH_DE_PRUEBA', 'ESTUDIANTE'),
  ('estudiante2@sitre.test', 'HASH_DE_PRUEBA', 'ESTUDIANTE'),
  ('estudiante3@sitre.test', 'HASH_DE_PRUEBA', 'ESTUDIANTE'),
  ('empresa1@sitre.test',    'HASH_DE_PRUEBA', 'ORGANIZACION'),
  ('empresa2@sitre.test',    'HASH_DE_PRUEBA', 'ORGANIZACION')
ON CONFLICT (correo) DO NOTHING;

-- Subclases de usuario
INSERT INTO docente (id_usuario, nombre)
SELECT id_usuario, v.nombre FROM usuario u
JOIN (VALUES ('docente1@sitre.test','Docente de Prueba Uno'),
             ('docente2@sitre.test','Docente de Prueba Dos')) AS v(correo, nombre) ON v.correo = u.correo
ON CONFLICT (id_usuario) DO NOTHING;

INSERT INTO estudiante (id_usuario, numero_control, nombre, porcentaje_creditos, estatus_elegibilidad)
SELECT u.id_usuario, v.nc, v.nombre, v.pct, v.est::estatus_elegibilidad FROM usuario u
JOIN (VALUES ('estudiante1@sitre.test','20220001','Estudiante de Prueba Uno',  85.00,'APROBADO'),
             ('estudiante2@sitre.test','20220002','Estudiante de Prueba Dos',  82.50,'PENDIENTE'),
             ('estudiante3@sitre.test','20220003','Estudiante de Prueba Tres', 70.00,'NO_ELEGIBLE')) AS v(correo, nc, nombre, pct, est)
  ON v.correo = u.correo
ON CONFLICT (id_usuario) DO NOTHING;

INSERT INTO organizacion (id_usuario, nombre, nombre_contacto, telefono)
SELECT u.id_usuario, v.nombre, v.contacto, v.tel FROM usuario u
JOIN (VALUES ('empresa1@sitre.test','Empresa de Prueba Uno S.A.','Contacto Uno','9511111111'),
             ('empresa2@sitre.test','Empresa de Prueba Dos S.A.','Contacto Dos','9512222222')) AS v(correo, nombre, contacto, tel)
  ON v.correo = u.correo
ON CONFLICT (id_usuario) DO NOTHING;

-- Periodo vigente (solo si todavía no hay uno vigente)
INSERT INTO periodo_residencia (ciclo_escolar, fecha_inicio_oficial, fecha_fin_oficial, vigente)
SELECT 'Ene-Jun 2027', DATE '2027-01-18', DATE '2027-06-30', NOT EXISTS (SELECT 1 FROM periodo_residencia WHERE vigente)
ON CONFLICT (ciclo_escolar) DO NOTHING;

-- Proyectos: dos disponibles y uno reservado (con cupo agotado, como exige el modelo)
INSERT INTO proyecto (id_organizacion, titulo, descripcion, objetivos, perfil_requerido, area,
                      asesor_externo, correo_asesor_externo, cupos_totales, cupos_disponibles, estado)
SELECT u.id_usuario, v.titulo, v.descr, v.obj, v.perfil, v.area, v.asesor, v.correo_ase,
       v.total, v.disp, v.estado::estado_proyecto
FROM usuario u
JOIN (VALUES
  ('empresa1@sitre.test','Sistema de inventario web','Control de inventario para una tienda.','Diseñar y construir un sistema web de inventario.','Desarrollo web','Desarrollo web','Asesor Uno','asesor1@empresa1.test',2::smallint,2::smallint,'DISPONIBLE'),
  ('empresa1@sitre.test','Portal de atención a clientes','Portal para seguimiento de solicitudes.','Implementar un portal con autenticación y reportes.','Bases de datos','Desarrollo web','Asesor Uno','asesor1@empresa1.test',1::smallint,1::smallint,'DISPONIBLE'),
  ('empresa2@sitre.test','Monitoreo de redes internas','Herramienta de monitoreo de red.','Configurar y documentar un esquema de monitoreo.','Redes','Redes','Asesor Dos','asesor2@empresa2.test',1::smallint,0::smallint,'RESERVADO')
) AS v(correo, titulo, descr, obj, perfil, area, asesor, correo_ase, total, disp, estado) ON v.correo = u.correo
WHERE NOT EXISTS (SELECT 1 FROM proyecto p WHERE p.titulo = v.titulo);

-- Versión 1 de cada proyecto
INSERT INTO version_proyecto (id_proyecto, numero_version, titulo, alcance)
SELECT p.id_proyecto, 1, p.titulo, p.descripcion FROM proyecto p
ON CONFLICT (id_proyecto, numero_version) DO NOTHING;

-- Una reserva activa del estudiante 1 sobre el proyecto reservado
INSERT INTO reserva (id_estudiante, id_proyecto, id_periodo, fecha_vencimiento, estatus)
SELECT e.id_usuario, p.id_proyecto, pe.id_periodo, now() + interval '3 days', 'ACTIVA'
FROM usuario e, proyecto p, periodo_residencia pe
WHERE e.correo = 'estudiante1@sitre.test' AND p.titulo = 'Monitoreo de redes internas' AND pe.vigente
  AND NOT EXISTS (SELECT 1 FROM reserva r WHERE r.id_estudiante = e.id_usuario AND r.estatus IN ('ACTIVA','CONFIRMADA'));

-- Un revisor preliminar asignado (para probar la vista de carga docente)
INSERT INTO asignacion_docente (id_docente, id_periodo, tipo, id_proyecto, plazo_sla)
SELECT d.id_usuario, pe.id_periodo, 'REVISOR_PRELIMINAR', p.id_proyecto, 5
FROM usuario d, proyecto p, periodo_residencia pe
WHERE d.correo = 'docente1@sitre.test' AND p.titulo = 'Monitoreo de redes internas' AND pe.vigente
  AND NOT EXISTS (SELECT 1 FROM asignacion_docente a WHERE a.id_proyecto = p.id_proyecto AND a.tipo = 'REVISOR_PRELIMINAR' AND a.activa);

-- Una notificación interna para el estudiante 1
INSERT INTO notificacion (id_usuario, canal, mensaje)
SELECT u.id_usuario, 'INTERNA', 'Tu reserva del proyecto Monitoreo de redes internas está activa.'
FROM usuario u
WHERE u.correo = 'estudiante1@sitre.test'
  AND NOT EXISTS (SELECT 1 FROM notificacion n WHERE n.id_usuario = u.id_usuario);

COMMIT;
