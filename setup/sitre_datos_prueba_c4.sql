-- Datos de prueba C4 — SITRE
-- Actualiza contrasena_hash a valores conocidos para poder probar el login.
-- Formato: texto plano (el sistema compara directamente en esta etapa de desarrollo).
-- Ejecutar: psql -U sitre_app -d sitre -f setup/sitre_datos_prueba_c4.sql

-- Contrasenas de prueba por rol
-- admin@sitre.test          -> admin123
-- coordinacion@sitre.test   -> coord123
-- docente1@sitre.test       -> docente123  (aplica a todos los docentes)
-- estudiante1@sitre.test    -> est123      (aplica a todos los estudiantes)
-- empresa1@sitre.test       -> empresa123  (aplica a todas las organizaciones)

UPDATE usuario SET contrasena_hash = 'admin123'   WHERE correo = 'admin@sitre.test';
UPDATE usuario SET contrasena_hash = 'coord123'   WHERE correo = 'coordinacion@sitre.test';
UPDATE usuario SET contrasena_hash = 'docente123' WHERE rol = 'DOCENTE';
UPDATE usuario SET contrasena_hash = 'est123'     WHERE rol = 'ESTUDIANTE';
UPDATE usuario SET contrasena_hash = 'empresa123' WHERE rol = 'ORGANIZACION';

-- Asegurar que haya al menos un estudiante en cada estado de elegibilidad
-- (ya existen en la BD: estudiante1=APROBADO, estudiante2=PENDIENTE, estudiante3=NO_ELEGIBLE)
-- Solo ajusta si el estatus cambio accidentalmente.
UPDATE estudiante SET estatus_elegibilidad = 'APROBADO'    WHERE id_usuario = 5;
UPDATE estudiante SET estatus_elegibilidad = 'PENDIENTE'   WHERE id_usuario = 6;
UPDATE estudiante SET estatus_elegibilidad = 'NO_ELEGIBLE' WHERE id_usuario = 7;

-- Resumen de credenciales de prueba
-- +---------------------------------+---------------+------------+-------------------------------------+
-- | Correo                          | Rol           | Contrasena | Notas                               |
-- +---------------------------------+---------------+------------+-------------------------------------+
-- | admin@sitre.test                | ADMINISTRADOR | admin123   |                                     |
-- | coordinacion@sitre.test         | COORDINADOR   | coord123   |                                     |
-- | docente1@sitre.test             | DOCENTE       | docente123 |                                     |
-- | estudiante1@sitre.test (20220001)| ESTUDIANTE   | est123     | 85% creditos, APROBADO              |
-- | estudiante2@sitre.test (20220002)| ESTUDIANTE   | est123     | 82.5% creditos, PENDIENTE           |
-- | estudiante3@sitre.test (20220003)| ESTUDIANTE   | est123     | 70% creditos, NO_ELEGIBLE           |
-- | empresa1@sitre.test             | ORGANIZACION  | empresa123 |                                     |
-- +---------------------------------+---------------+------------+-------------------------------------+
