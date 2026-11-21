-- =====================================================================
-- SITRE - Datos de prueba ampliados
-- Ejecutar DESPUÉS de sitre_esquema_postgresql16.sql.
-- Incluye los datos de sitre_datos_prueba.sql y agrega más registros en
-- todas las tablas. Se puede ejecutar varias veces: no duplica lo que ya
-- existe, así que también sirve sobre una base que ya tenga los datos
-- de prueba básicos.
-- Correos @sitre.test y hashes de relleno: solo para desarrollo.
-- =====================================================================
SET client_encoding = 'UTF8';   -- evita que los acentos se guarden mal desde la consola de Windows

BEGIN;

-- ---------------------------------------------------------------------
-- 1. Datos básicos (los mismos de sitre_datos_prueba.sql)
-- ---------------------------------------------------------------------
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

-- ---------------------------------------------------------------------
-- 2. Usuarios adicionales
-- ---------------------------------------------------------------------
INSERT INTO usuario (correo, contrasena_hash, rol) VALUES
  ('docente3@sitre.test', 'HASH_DE_PRUEBA', 'DOCENTE'),
  ('docente4@sitre.test', 'HASH_DE_PRUEBA', 'DOCENTE'),
  ('docente5@sitre.test', 'HASH_DE_PRUEBA', 'DOCENTE'),
  ('docente6@sitre.test', 'HASH_DE_PRUEBA', 'DOCENTE'),
  ('docente7@sitre.test', 'HASH_DE_PRUEBA', 'DOCENTE'),
  ('docente8@sitre.test', 'HASH_DE_PRUEBA', 'DOCENTE'),
  ('empresa3@sitre.test', 'HASH_DE_PRUEBA', 'ORGANIZACION'),
  ('empresa4@sitre.test', 'HASH_DE_PRUEBA', 'ORGANIZACION'),
  ('empresa5@sitre.test', 'HASH_DE_PRUEBA', 'ORGANIZACION'),
  ('empresa6@sitre.test', 'HASH_DE_PRUEBA', 'ORGANIZACION'),
  ('empresa7@sitre.test', 'HASH_DE_PRUEBA', 'ORGANIZACION'),
  ('empresa8@sitre.test', 'HASH_DE_PRUEBA', 'ORGANIZACION'),
  ('estudiante4@sitre.test', 'HASH_DE_PRUEBA', 'ESTUDIANTE'),
  ('estudiante5@sitre.test', 'HASH_DE_PRUEBA', 'ESTUDIANTE'),
  ('estudiante6@sitre.test', 'HASH_DE_PRUEBA', 'ESTUDIANTE'),
  ('estudiante7@sitre.test', 'HASH_DE_PRUEBA', 'ESTUDIANTE'),
  ('estudiante8@sitre.test', 'HASH_DE_PRUEBA', 'ESTUDIANTE'),
  ('estudiante9@sitre.test', 'HASH_DE_PRUEBA', 'ESTUDIANTE'),
  ('estudiante10@sitre.test', 'HASH_DE_PRUEBA', 'ESTUDIANTE'),
  ('estudiante11@sitre.test', 'HASH_DE_PRUEBA', 'ESTUDIANTE'),
  ('estudiante12@sitre.test', 'HASH_DE_PRUEBA', 'ESTUDIANTE'),
  ('estudiante13@sitre.test', 'HASH_DE_PRUEBA', 'ESTUDIANTE'),
  ('estudiante14@sitre.test', 'HASH_DE_PRUEBA', 'ESTUDIANTE'),
  ('estudiante15@sitre.test', 'HASH_DE_PRUEBA', 'ESTUDIANTE'),
  ('estudiante16@sitre.test', 'HASH_DE_PRUEBA', 'ESTUDIANTE'),
  ('estudiante17@sitre.test', 'HASH_DE_PRUEBA', 'ESTUDIANTE'),
  ('estudiante18@sitre.test', 'HASH_DE_PRUEBA', 'ESTUDIANTE'),
  ('estudiante19@sitre.test', 'HASH_DE_PRUEBA', 'ESTUDIANTE'),
  ('estudiante20@sitre.test', 'HASH_DE_PRUEBA', 'ESTUDIANTE')
ON CONFLICT (correo) DO NOTHING;

INSERT INTO docente (id_usuario, nombre)
SELECT u.id_usuario, v.nombre FROM usuario u
JOIN (VALUES
  ('docente3@sitre.test', 'Laura Méndez Ríos'),
  ('docente4@sitre.test', 'Jorge Ramírez Cruz'),
  ('docente5@sitre.test', 'Patricia Santiago López'),
  ('docente6@sitre.test', 'Miguel Ángel Ortiz Vásquez'),
  ('docente7@sitre.test', 'Rosa María Jiménez Pérez'),
  ('docente8@sitre.test', 'Alberto Hernández Luna')
) AS v(correo, nombre) ON v.correo = u.correo
ON CONFLICT (id_usuario) DO NOTHING;

INSERT INTO organizacion (id_usuario, nombre, nombre_contacto, telefono)
SELECT u.id_usuario, v.nombre, v.contacto, v.tel FROM usuario u
JOIN (VALUES
  ('empresa3@sitre.test', 'Soluciones Digitales del Valle S.A. de C.V.', 'Daniel Torres', '9513333333'),
  ('empresa4@sitre.test', 'Agroindustrias Mixtecas S.C.', 'Elena Martínez', '9514444444'),
  ('empresa5@sitre.test', 'Clínica Médica Santa Lucía', 'Dra. Carmen Ruiz', '9515555555'),
  ('empresa6@sitre.test', 'Dirección de Innovación Municipal', 'Ing. Raúl Vázquez', '9516666666'),
  ('empresa7@sitre.test', 'Cooperativa Textil Oaxaqueña', 'Sofía García', '9517777777'),
  ('empresa8@sitre.test', 'Centro de Cómputo del ITO', 'Ing. Tomás Aquino', '9518888888')
) AS v(correo, nombre, contacto, tel) ON v.correo = u.correo
ON CONFLICT (id_usuario) DO NOTHING;

INSERT INTO estudiante (id_usuario, numero_control, nombre, porcentaje_creditos, estatus_elegibilidad)
SELECT u.id_usuario, v.nc, v.nombre, v.pct, v.est::estatus_elegibilidad FROM usuario u
JOIN (VALUES
  ('estudiante4@sitre.test', '22160004', 'Ana Karen López Martínez', 92.50, 'APROBADO'),
  ('estudiante5@sitre.test', '22160005', 'Luis Fernando Gómez Pérez', 95.00, 'APROBADO'),
  ('estudiante6@sitre.test', '22160006', 'María José Sánchez Ruiz', 88.75, 'APROBADO'),
  ('estudiante7@sitre.test', '22160007', 'Carlos Eduardo Díaz Hernández', 86.00, 'APROBADO'),
  ('estudiante8@sitre.test', '22160008', 'Valeria Cruz Santiago', 90.25, 'APROBADO'),
  ('estudiante9@sitre.test', '22160009', 'José Antonio Morales Vásquez', 84.50, 'APROBADO'),
  ('estudiante10@sitre.test', '22160010', 'Daniela Reyes Castillo', 97.00, 'APROBADO'),
  ('estudiante11@sitre.test', '22160011', 'Ricardo Jiménez Ortiz', 89.00, 'APROBADO'),
  ('estudiante12@sitre.test', '22160012', 'Fernanda Aguilar Mendoza', 83.25, 'APROBADO'),
  ('estudiante13@sitre.test', '22160013', 'Diego Alejandro Luna Toledo', 91.50, 'APROBADO'),
  ('estudiante14@sitre.test', '22160014', 'Paola Ramírez García', 87.00, 'APROBADO'),
  ('estudiante15@sitre.test', '22160015', 'Héctor Manuel Torres Cruz', 85.75, 'APROBADO'),
  ('estudiante16@sitre.test', '22160016', 'Andrea Guadalupe Silva Ramos', 82.00, 'APROBADO'),
  ('estudiante17@sitre.test', '22160017', 'Jesús Alberto Pérez León', 81.50, 'PENDIENTE'),
  ('estudiante18@sitre.test', '22160018', 'Itzel Martínez Bautista', 79.00, 'NO_ELEGIBLE'),
  ('estudiante19@sitre.test', '22160019', 'Óscar Daniel Vargas Soto', 80.50, 'PENDIENTE'),
  ('estudiante20@sitre.test', '22160020', 'Mariana Castro Velasco', 74.25, 'NO_ELEGIBLE')
) AS v(correo, nc, nombre, pct, est) ON v.correo = u.correo
ON CONFLICT (id_usuario) DO NOTHING;

-- ---------------------------------------------------------------------
-- 3. Periodos adicionales (no vigentes): uno pasado y uno futuro
-- ---------------------------------------------------------------------
INSERT INTO periodo_residencia (ciclo_escolar, fecha_inicio_oficial, fecha_fin_oficial, vigente) VALUES
  ('Ago-Dic 2026', DATE '2026-08-24', DATE '2026-12-11', FALSE),
  ('Ago-Dic 2027', DATE '2027-08-23', DATE '2027-12-10', FALSE)
ON CONFLICT (ciclo_escolar) DO NOTHING;

-- ---------------------------------------------------------------------
-- 4. Proyectos adicionales (estados y cupos coherentes con las reservas)
-- ---------------------------------------------------------------------
INSERT INTO proyecto (id_organizacion, titulo, descripcion, objetivos, perfil_requerido, area,
                      asesor_externo, correo_asesor_externo, cupos_totales, cupos_disponibles, estado)
SELECT u.id_usuario, v.titulo, v.descr, v.obj, v.perfil, v.area, v.asesor, v.correo_ase,
       v.total, v.disp, v.estado::estado_proyecto
FROM usuario u
JOIN (VALUES
  ('empresa5@sitre.test', 'App móvil de citas médicas', 'Aplicación para agendar y confirmar citas en la clínica.', 'Desarrollar una app Android con recordatorios de citas.', 'Desarrollo móvil', 'Desarrollo móvil', 'Dra. Carmen Ruiz', 'cruiz@clinica.test', 2::smallint, 1::smallint, 'DISPONIBLE'),
  ('empresa4@sitre.test', 'Plataforma de trazabilidad de cosechas', 'Registro del origen y el traslado de cada lote de cosecha.', 'Construir una plataforma web con reportes por lote.', 'Desarrollo web', 'Desarrollo web', 'Elena Martínez', 'emartinez@agro.test', 1::smallint, 0::smallint, 'TOMADO'),
  ('empresa6@sitre.test', 'Tablero de indicadores municipales', 'Tablero con indicadores de servicios públicos del municipio.', 'Integrar fuentes de datos y publicar un tablero interactivo.', 'Ciencia de datos', 'Ciencia de datos', 'Ing. Raúl Vázquez', 'rvazquez@municipio.test', 2::smallint, 0::smallint, 'TOMADO'),
  ('empresa7@sitre.test', 'Sistema de inventario de telas', 'Control de entradas y salidas de telas e hilos.', 'Desarrollar un sistema web de inventario con alertas de existencias.', 'Desarrollo web', 'Desarrollo web', 'Sofía García', 'sgarcia@textil.test', 1::smallint, 0::smallint, 'RESERVADO'),
  ('empresa8@sitre.test', 'Mesa de ayuda del Centro de Cómputo', 'Registro y seguimiento de solicitudes de soporte técnico.', 'Implementar una mesa de ayuda con tickets y tiempos de atención.', 'Soporte técnico', 'Soporte y redes', 'Ing. Tomás Aquino', 'taquino@ito.test', 3::smallint, 2::smallint, 'DISPONIBLE'),
  ('empresa3@sitre.test', 'Migración de servidores a la nube', 'Traslado de servicios locales a una nube pública.', 'Planear y ejecutar la migración con respaldo y monitoreo.', 'Infraestructura', 'Infraestructura', 'Daniel Torres', 'dtorres@soluciones.test', 1::smallint, 0::smallint, 'TOMADO'),
  ('empresa3@sitre.test', 'Chatbot de atención a clientes', 'Asistente conversacional para preguntas frecuentes.', 'Diseñar e integrar un chatbot en el sitio web de la empresa.', 'Inteligencia artificial', 'Inteligencia artificial', 'Daniel Torres', 'dtorres@soluciones.test', 2::smallint, 2::smallint, 'DISPONIBLE'),
  ('empresa5@sitre.test', 'Expediente clínico electrónico', 'Digitalización del expediente de cada paciente.', 'Desarrollar un expediente electrónico con control de acceso por rol.', 'Desarrollo web', 'Desarrollo web', 'Dra. Carmen Ruiz', 'cruiz@clinica.test', 1::smallint, 0::smallint, 'TOMADO'),
  ('empresa7@sitre.test', 'Tienda en línea de artesanías', 'Venta en línea de productos de la cooperativa.', 'Construir una tienda en línea con catálogo y pedidos.', 'Comercio electrónico', 'Desarrollo web', 'Sofía García', 'sgarcia@textil.test', 2::smallint, 1::smallint, 'DISPONIBLE'),
  ('empresa8@sitre.test', 'Control de asistencia con códigos QR', 'Registro de asistencia a laboratorios con códigos QR.', 'Desarrollar una aplicación web que lea códigos QR y genere reportes.', 'Desarrollo web', 'Desarrollo web', 'Ing. Tomás Aquino', 'taquino@ito.test', 2::smallint, 2::smallint, 'DISPONIBLE'),
  ('empresa4@sitre.test', 'Sistema de gestión de riego', 'Monitoreo de humedad y programación de riego.', 'Prototipo IoT con sensores y panel web.', 'IoT', 'Sistemas embebidos', 'Elena Martínez', 'emartinez@agro.test', 1::smallint, 1::smallint, 'RETIRADO'),
  ('empresa6@sitre.test', 'Portal de trámites ciudadanos', 'Portal para iniciar y consultar trámites municipales.', 'Desarrollar un portal con seguimiento de trámites en línea.', 'Desarrollo web', 'Desarrollo web', 'Ing. Raúl Vázquez', 'rvazquez@municipio.test', 2::smallint, 1::smallint, 'DISPONIBLE'),
  ('empresa3@sitre.test', 'Análisis de ventas con Power BI', 'Reportes de ventas para la toma de decisiones.', 'Modelar los datos de ventas y publicar reportes.', 'Ciencia de datos', 'Ciencia de datos', 'Daniel Torres', 'dtorres@soluciones.test', 1::smallint, 1::smallint, 'DISPONIBLE'),
  ('empresa4@sitre.test', 'Red inalámbrica para planta de producción', 'Cobertura inalámbrica en la planta empacadora.', 'Diseñar e instalar la red inalámbrica con segmentación.', 'Redes', 'Redes', 'Elena Martínez', 'emartinez@agro.test', 1::smallint, 0::smallint, 'RESERVADO'),
  ('empresa8@sitre.test', 'App de inventario para laboratorio', 'Control del equipo de cómputo de los laboratorios.', 'Desarrollar una app móvil para inventario con códigos de barras.', 'Desarrollo móvil', 'Desarrollo móvil', 'Ing. Tomás Aquino', 'taquino@ito.test', 2::smallint, 2::smallint, 'DISPONIBLE')
) AS v(correo, titulo, descr, obj, perfil, area, asesor, correo_ase, total, disp, estado) ON v.correo = u.correo
WHERE NOT EXISTS (SELECT 1 FROM proyecto p WHERE p.titulo = v.titulo);

-- Versión 1 de cada proyecto que aún no la tenga
INSERT INTO version_proyecto (id_proyecto, numero_version, titulo, alcance)
SELECT p.id_proyecto, 1, p.titulo, p.descripcion FROM proyecto p
ON CONFLICT (id_proyecto, numero_version) DO NOTHING;

-- Versión 2 de dos proyectos modificados por su organización
INSERT INTO version_proyecto (id_proyecto, numero_version, titulo, alcance)
SELECT p.id_proyecto, 2, p.titulo, v.alcance
FROM proyecto p
JOIN (VALUES
  ('Plataforma de trazabilidad de cosechas', 'Se agrega la consulta pública del origen del lote mediante código QR.'),
  ('Mesa de ayuda del Centro de Cómputo', 'Se agregan encuestas de satisfacción al cerrar cada ticket.')
) AS v(titulo, alcance) ON v.titulo = p.titulo
ON CONFLICT (id_proyecto, numero_version) DO NOTHING;

-- ---------------------------------------------------------------------
-- 5. Reservas del periodo vigente
--    ACTIVA: apartada, vence en 3 días. CONFIRMADA: elección definitiva,
--    con fechas de residencia. Una vigente por estudiante y periodo.
-- ---------------------------------------------------------------------
INSERT INTO reserva (id_estudiante, id_proyecto, id_periodo, fecha_vencimiento, estatus)
SELECT e.id_usuario, p.id_proyecto, pe.id_periodo, now() + interval '3 days', 'ACTIVA'
FROM (VALUES
  ('estudiante4@sitre.test', 'App móvil de citas médicas'),
  ('estudiante8@sitre.test', 'Sistema de inventario de telas'),
  ('estudiante12@sitre.test', 'Tienda en línea de artesanías'),
  ('estudiante14@sitre.test', 'Red inalámbrica para planta de producción')
) AS v(correo, titulo)
JOIN usuario e ON e.correo = v.correo
JOIN proyecto p ON p.titulo = v.titulo
JOIN periodo_residencia pe ON pe.vigente
WHERE NOT EXISTS (SELECT 1 FROM reserva r WHERE r.id_estudiante = e.id_usuario AND r.id_periodo = pe.id_periodo AND r.estatus IN ('ACTIVA', 'CONFIRMADA'));

INSERT INTO reserva (id_estudiante, id_proyecto, id_periodo, fecha_reserva, fecha_vencimiento, estatus,
                     fecha_autorizacion, fecha_inicio_residencia, fecha_fin_residencia)
SELECT e.id_usuario, p.id_proyecto, pe.id_periodo, now() - interval '20 days', now() - interval '17 days', 'CONFIRMADA',
       CURRENT_DATE - 15, pe.fecha_inicio_oficial, pe.fecha_fin_oficial - 5
FROM (VALUES
  ('estudiante5@sitre.test', 'Plataforma de trazabilidad de cosechas'),
  ('estudiante6@sitre.test', 'Tablero de indicadores municipales'),
  ('estudiante7@sitre.test', 'Tablero de indicadores municipales'),
  ('estudiante9@sitre.test', 'Mesa de ayuda del Centro de Cómputo'),
  ('estudiante10@sitre.test', 'Migración de servidores a la nube'),
  ('estudiante11@sitre.test', 'Expediente clínico electrónico'),
  ('estudiante13@sitre.test', 'Portal de trámites ciudadanos')
) AS v(correo, titulo)
JOIN usuario e ON e.correo = v.correo
JOIN proyecto p ON p.titulo = v.titulo
JOIN periodo_residencia pe ON pe.vigente
WHERE NOT EXISTS (SELECT 1 FROM reserva r WHERE r.id_estudiante = e.id_usuario AND r.id_periodo = pe.id_periodo AND r.estatus IN ('ACTIVA', 'CONFIRMADA'));

-- Historial: una reserva cancelada, una vencida y una del periodo anterior
INSERT INTO reserva (id_estudiante, id_proyecto, id_periodo, fecha_reserva, fecha_vencimiento, estatus)
SELECT e.id_usuario, p.id_proyecto, pe.id_periodo, v.fr, v.fv, v.est::estatus_reserva
FROM (VALUES
  ('estudiante15@sitre.test', 'Chatbot de atención a clientes', 'Ene-Jun 2027', now() - interval '6 days', now() - interval '3 days', 'CANCELADA'),
  ('estudiante16@sitre.test', 'Control de asistencia con códigos QR', 'Ene-Jun 2027', now() - interval '10 days', now() - interval '7 days', 'VENCIDA'),
  ('estudiante15@sitre.test', 'Sistema de inventario web', 'Ago-Dic 2026', TIMESTAMPTZ '2026-08-10 10:00', TIMESTAMPTZ '2026-08-13 10:00', 'CANCELADA')
) AS v(correo, titulo, ciclo, fr, fv, est)
JOIN usuario e ON e.correo = v.correo
JOIN proyecto p ON p.titulo = v.titulo
JOIN periodo_residencia pe ON pe.ciclo_escolar = v.ciclo
WHERE NOT EXISTS (SELECT 1 FROM reserva r WHERE r.id_estudiante = e.id_usuario AND r.id_proyecto = p.id_proyecto AND r.estatus = v.est::estatus_reserva);

-- ---------------------------------------------------------------------
-- 6. Asignaciones de docentes en el periodo vigente
--    REVISOR_PRELIMINAR y REVISOR van ligados a un proyecto (el preliminar
--    exige plazo SLA); ASESOR va ligado a un estudiante.
-- ---------------------------------------------------------------------
INSERT INTO asignacion_docente (id_docente, id_periodo, tipo, id_proyecto, plazo_sla, activa)
SELECT d.id_usuario, pe.id_periodo, v.tipo::tipo_asignacion, p.id_proyecto, v.sla, v.activa
FROM (VALUES
  ('docente3@sitre.test', 'REVISOR_PRELIMINAR', 'Plataforma de trazabilidad de cosechas', 5, TRUE),
  ('docente2@sitre.test', 'REVISOR_PRELIMINAR', 'Tablero de indicadores municipales', 5, FALSE),
  ('docente4@sitre.test', 'REVISOR_PRELIMINAR', 'Tablero de indicadores municipales', 5, TRUE),
  ('docente5@sitre.test', 'REVISOR_PRELIMINAR', 'Mesa de ayuda del Centro de Cómputo', 7, TRUE),
  ('docente3@sitre.test', 'REVISOR_PRELIMINAR', 'Migración de servidores a la nube', 5, TRUE),
  ('docente6@sitre.test', 'REVISOR_PRELIMINAR', 'Expediente clínico electrónico', 3, TRUE),
  ('docente7@sitre.test', 'REVISOR_PRELIMINAR', 'Portal de trámites ciudadanos', 5, TRUE),
  ('docente8@sitre.test', 'REVISOR', 'Plataforma de trazabilidad de cosechas', NULL, TRUE),
  ('docente4@sitre.test', 'REVISOR', 'Expediente clínico electrónico', NULL, TRUE)
) AS v(correo, tipo, titulo, sla, activa)
JOIN usuario d ON d.correo = v.correo
JOIN proyecto p ON p.titulo = v.titulo
JOIN periodo_residencia pe ON pe.vigente
WHERE NOT EXISTS (SELECT 1 FROM asignacion_docente a WHERE a.id_docente = d.id_usuario AND a.id_proyecto = p.id_proyecto AND a.tipo = v.tipo::tipo_asignacion);

INSERT INTO asignacion_docente (id_docente, id_periodo, tipo, id_estudiante)
SELECT d.id_usuario, pe.id_periodo, 'ASESOR', e.id_usuario
FROM (VALUES
  ('docente2@sitre.test', 'estudiante5@sitre.test'),
  ('docente5@sitre.test', 'estudiante6@sitre.test'),
  ('docente5@sitre.test', 'estudiante7@sitre.test'),
  ('docente6@sitre.test', 'estudiante9@sitre.test'),
  ('docente7@sitre.test', 'estudiante10@sitre.test'),
  ('docente8@sitre.test', 'estudiante11@sitre.test'),
  ('docente3@sitre.test', 'estudiante13@sitre.test')
) AS v(docente, estudiante)
JOIN usuario d ON d.correo = v.docente
JOIN usuario e ON e.correo = v.estudiante
JOIN periodo_residencia pe ON pe.vigente
WHERE NOT EXISTS (SELECT 1 FROM asignacion_docente a WHERE a.tipo = 'ASESOR' AND a.id_estudiante = e.id_usuario);

-- ---------------------------------------------------------------------
-- 7. Anteproyectos (cada uno revisado por el revisor preliminar activo
--    de su proyecto)
-- ---------------------------------------------------------------------
INSERT INTO anteproyecto (id_estudiante, id_proyecto, id_asignacion, version, archivo, fecha_envio, estatus, comentarios, fecha_dictamen)
SELECT e.id_usuario, p.id_proyecto, a.id_asignacion, v.ver, v.archivo, v.envio, v.est::estatus_revision, v.coment, v.dictamen
FROM (VALUES
  ('estudiante5@sitre.test', 'Plataforma de trazabilidad de cosechas', 1, 'anteproyectos/22160005_v1.pdf', now() - interval '14 days', 'CON_COMENTARIOS', 'Delimitar el alcance del módulo de reportes y corregir el cronograma.', now() - interval '11 days'),
  ('estudiante5@sitre.test', 'Plataforma de trazabilidad de cosechas', 2, 'anteproyectos/22160005_v2.pdf', now() - interval '8 days', 'APROBADO', NULL, now() - interval '5 days'),
  ('estudiante6@sitre.test', 'Tablero de indicadores municipales', 1, 'anteproyectos/22160006_v1.pdf', now() - interval '3 days', 'EN_REVISION', NULL, NULL),
  ('estudiante7@sitre.test', 'Tablero de indicadores municipales', 1, 'anteproyectos/22160007_v1.pdf', now() - interval '1 day', 'ENVIADO', NULL, NULL),
  ('estudiante9@sitre.test', 'Mesa de ayuda del Centro de Cómputo', 1, 'anteproyectos/22160009_v1.pdf', now() - interval '12 days', 'APROBADO', NULL, now() - interval '6 days'),
  ('estudiante10@sitre.test', 'Migración de servidores a la nube', 1, 'anteproyectos/22160010_v1.pdf', now() - interval '9 days', 'CON_COMENTARIOS', 'Falta el plan de respaldo y la justificación del proveedor de nube.', now() - interval '4 days'),
  ('estudiante11@sitre.test', 'Expediente clínico electrónico', 1, 'anteproyectos/22160011_v1.pdf', now() - interval '10 days', 'APROBADO', NULL, now() - interval '8 days'),
  ('estudiante13@sitre.test', 'Portal de trámites ciudadanos', 1, 'anteproyectos/22160013_v1.pdf', now() - interval '2 days', 'ENVIADO', NULL, NULL)
) AS v(correo, titulo, ver, archivo, envio, est, coment, dictamen)
JOIN usuario e ON e.correo = v.correo
JOIN proyecto p ON p.titulo = v.titulo
JOIN asignacion_docente a ON a.id_proyecto = p.id_proyecto AND a.tipo = 'REVISOR_PRELIMINAR' AND a.activa
ON CONFLICT (id_estudiante, id_proyecto, version) DO NOTHING;

-- ---------------------------------------------------------------------
-- 8. Documentos (los oficios de revisión van ligados al proyecto; la
--    solicitud, el anexo y el oficio de asesor, al estudiante)
-- ---------------------------------------------------------------------
INSERT INTO documento (folio, tipo, fecha_emision, estatus, archivo_pdf, id_proyecto)
SELECT v.folio, v.tipo::tipo_documento, v.fecha, v.est::estatus_documento, v.pdf, p.id_proyecto
FROM (VALUES
  ('OR-2027-001', 'OFICIO_REVISION', CURRENT_DATE - 14, 'FIRMADO_Y_SELLADO', 'documentos/OR-2027-001.pdf', 'Plataforma de trazabilidad de cosechas'),
  ('OR-2027-002', 'OFICIO_REVISION', CURRENT_DATE - 12, 'ENVIADO', 'documentos/OR-2027-002.pdf', 'Mesa de ayuda del Centro de Cómputo'),
  ('ORV-2027-001', 'OFICIO_REVISOR', CURRENT_DATE - 9, 'GENERADO', 'documentos/ORV-2027-001.pdf', 'Expediente clínico electrónico')
) AS v(folio, tipo, fecha, est, pdf, titulo)
JOIN proyecto p ON p.titulo = v.titulo
ON CONFLICT (folio, tipo) DO NOTHING;

INSERT INTO documento (folio, tipo, fecha_emision, estatus, archivo_pdf, id_estudiante)
SELECT v.folio, v.tipo::tipo_documento, v.fecha, v.est::estatus_documento, v.pdf, e.id_usuario
FROM (VALUES
  ('SOL-2027-001', 'SOLICITUD', CURRENT_DATE - 20, 'ENTREGADO', 'documentos/SOL-2027-001.pdf', 'estudiante5@sitre.test'),
  ('SOL-2027-002', 'SOLICITUD', CURRENT_DATE - 18, 'LISTO_PARA_FIRMA', 'documentos/SOL-2027-002.pdf', 'estudiante9@sitre.test'),
  ('ANX-2027-001', 'ANEXO_ACEPTACION', CURRENT_DATE - 6, 'FIRMADO_Y_SELLADO', 'documentos/ANX-2027-001.pdf', 'estudiante5@sitre.test'),
  ('ANX-2027-002', 'ANEXO_ACEPTACION', CURRENT_DATE - 7, 'ENVIADO', 'documentos/ANX-2027-002.pdf', 'estudiante11@sitre.test'),
  ('OA-2027-001', 'OFICIO_ASESOR', CURRENT_DATE - 5, 'ENTREGADO', 'documentos/OA-2027-001.pdf', 'estudiante5@sitre.test'),
  ('OA-2027-002', 'OFICIO_ASESOR', CURRENT_DATE - 4, 'GENERADO', 'documentos/OA-2027-002.pdf', 'estudiante11@sitre.test')
) AS v(folio, tipo, fecha, est, pdf, correo)
JOIN usuario e ON e.correo = v.correo
ON CONFLICT (folio, tipo) DO NOTHING;

-- ---------------------------------------------------------------------
-- 9. Notificaciones
-- ---------------------------------------------------------------------
INSERT INTO notificacion (id_usuario, canal, mensaje, leida)
SELECT u.id_usuario, v.canal::canal, v.mensaje, v.leida
FROM (VALUES
  ('estudiante4@sitre.test', 'INTERNA', 'Tu reserva del proyecto App móvil de citas médicas está activa. Vence en 3 días.', FALSE),
  ('estudiante5@sitre.test', 'CORREO', 'Tu anteproyecto recibió comentarios del revisor preliminar.', TRUE),
  ('estudiante5@sitre.test', 'INTERNA', 'Tu anteproyecto (versión 2) fue aprobado.', FALSE),
  ('estudiante6@sitre.test', 'INTERNA', 'Tu anteproyecto está en revisión.', FALSE),
  ('estudiante9@sitre.test', 'CORREO', 'Tu anteproyecto fue aprobado.', TRUE),
  ('estudiante10@sitre.test', 'INTERNA', 'Tu anteproyecto recibió comentarios: falta el plan de respaldo.', FALSE),
  ('estudiante15@sitre.test', 'INTERNA', 'Cancelaste tu reserva del proyecto Chatbot de atención a clientes.', TRUE),
  ('estudiante16@sitre.test', 'CORREO', 'Tu reserva venció sin confirmarse y el cupo se liberó.', FALSE),
  ('estudiante18@sitre.test', 'INTERNA', 'No cumples el porcentaje mínimo de créditos para el periodo vigente.', FALSE),
  ('docente3@sitre.test', 'INTERNA', 'Se te asignó como revisor preliminar de Migración de servidores a la nube (plazo: 5 días).', TRUE),
  ('docente4@sitre.test', 'INTERNA', 'Tienes un anteproyecto pendiente de dictamen.', FALSE),
  ('docente7@sitre.test', 'CORREO', 'Se te asignó como revisor preliminar de Portal de trámites ciudadanos.', FALSE),
  ('empresa3@sitre.test', 'CORREO', 'Tu proyecto Migración de servidores a la nube fue elegido por un estudiante.', TRUE),
  ('empresa7@sitre.test', 'INTERNA', 'Tu proyecto Sistema de inventario de telas tiene una reserva activa.', FALSE),
  ('coordinacion@sitre.test', 'INTERNA', 'Hay 2 anteproyectos nuevos esperando revisión.', FALSE),
  ('admin@sitre.test', 'INTERNA', 'Una reserva venció y su cupo se liberó automáticamente.', TRUE)
) AS v(correo, canal, mensaje, leida)
JOIN usuario u ON u.correo = v.correo
WHERE NOT EXISTS (SELECT 1 FROM notificacion n WHERE n.id_usuario = u.id_usuario AND n.mensaje = v.mensaje);

COMMIT;

-- ---------------------------------------------------------------------
-- Comprobación rápida: cuántos registros quedaron en cada tabla
-- ---------------------------------------------------------------------
SELECT 'usuario' AS tabla, count(*) AS registros FROM usuario
UNION ALL SELECT 'estudiante', count(*) FROM estudiante
UNION ALL SELECT 'docente', count(*) FROM docente
UNION ALL SELECT 'organizacion', count(*) FROM organizacion
UNION ALL SELECT 'periodo_residencia', count(*) FROM periodo_residencia
UNION ALL SELECT 'proyecto', count(*) FROM proyecto
UNION ALL SELECT 'version_proyecto', count(*) FROM version_proyecto
UNION ALL SELECT 'reserva', count(*) FROM reserva
UNION ALL SELECT 'asignacion_docente', count(*) FROM asignacion_docente
UNION ALL SELECT 'anteproyecto', count(*) FROM anteproyecto
UNION ALL SELECT 'documento', count(*) FROM documento
UNION ALL SELECT 'notificacion', count(*) FROM notificacion;
