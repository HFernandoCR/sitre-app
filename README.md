# SITRE - Sistema de Trámites de Residencias

SITRE digitaliza el trámite de residencias profesionales de la Oficina de Vinculación del TecNM Campus Oaxaca. Es un proyecto de la materia Desarrollo Web con Enfoque Ágil.

Estado: historias de usuario HU-01 a HU-05 implementadas; HU-06 a HU-10 en desarrollo.

## Requisitos

- JDK 11
- Payara Server 5.2022.5
- PostgreSQL 16
- NetBeans con soporte para Java EE 8 (paquetes `javax.*`, no `jakarta.*`)

## Despliegue

Los pasos van en este orden.

1. **Crear el usuario y la base de datos** (con un superusuario de PostgreSQL):

   ```
   psql -U postgres -c "CREATE USER sitre_app WITH PASSWORD 'admin12';"
   psql -U postgres -c "CREATE DATABASE sitre OWNER sitre_app;"
   ```

2. **Cargar el esquema y los datos de prueba** con codificación UTF-8. El orden importa: `sitre_datos_prueba_c4.sql` solo actualiza contraseñas y estatus de usuarios que ya existen (usa los `id_usuario` 5, 6 y 7), así que sobre una base sin datos no hace nada.

   1. `setup/sitre_esquema_postgresql16.sql`: tablas, tipos enumerados e índices.
   2. Datos de prueba, a elegir uno: `setup/sitre_datos_prueba.sql` (básicos) o `setup/sitre_datos_prueba_ampliados.sql` (incluye los básicos y agrega más registros).
   3. `setup/sitre_datos_prueba_c4.sql`: deja contraseñas conocidas para iniciar sesión.

   PowerShell:

   ```
   $env:PGCLIENTENCODING = "UTF8"
   psql -U sitre_app -d sitre -f setup/sitre_esquema_postgresql16.sql
   psql -U sitre_app -d sitre -f setup/sitre_datos_prueba.sql
   psql -U sitre_app -d sitre -f setup/sitre_datos_prueba_c4.sql
   ```

   Bash:

   ```
   export PGCLIENTENCODING=UTF8
   psql -U sitre_app -d sitre -f setup/sitre_esquema_postgresql16.sql
   psql -U sitre_app -d sitre -f setup/sitre_datos_prueba.sql
   psql -U sitre_app -d sitre -f setup/sitre_datos_prueba_c4.sql
   ```

   Los scripts de datos se pueden ejecutar más de una vez sin duplicar registros.

3. **Copiar el driver de PostgreSQL** (`postgresql-42.x.jar`) a `<PAYARA_HOME>/glassfish/domains/domain1/lib` y reiniciar el dominio:

   ```
   asadmin restart-domain domain1
   ```

4. **Crear el pool y el recurso JDBC** con el dominio iniciado. En Windows usa `setup\payara-config.bat` y en Linux o macOS `setup/payara-config.sh`. Ambos aceptan la contraseña de la base como primer argumento opcional; si no se pasa, usan la de pruebas.

5. **Registrar Payara en NetBeans** (Tools, Servers, Add Server, Payara Server) y abrir el proyecto `SitreApp`. La carpeta `nbproject/private` no se versiona, por lo que NetBeans pedirá resolver el servidor del proyecto: elige el Payara registrado.

6. **Clean and Build** y luego **Run** sobre el proyecto `SitreApp`.

7. Abrir `http://localhost:8080/SitreApp-war/`.

## Propiedad opcional: carpeta de anteproyectos

Los archivos de anteproyecto se guardan en la carpeta indicada por la propiedad del sistema `sitre.anteproyectos.dir`. Si no se define, se usa `~/sitre/anteproyectos`. Para cambiarla en Payara:

```
asadmin create-jvm-options "-Dsitre.anteproyectos.dir=/ruta/a/la/carpeta"
asadmin restart-domain domain1
```

La aplicación no crea la carpeta: debe existir antes de subir archivos.

## Credenciales de prueba

Solo para pruebas locales. No las uses en un entorno real.

| Correo | Rol | Contraseña |
|---|---|---|
| admin@sitre.test | ADMINISTRADOR | admin123 |
| coordinacion@sitre.test | COORDINADOR | coord123 |
| docente1@sitre.test | DOCENTE | docente123 |
| estudiante1@sitre.test | ESTUDIANTE | est123 |
| empresa1@sitre.test | ORGANIZACION | empresa123 |

Todos los docentes, estudiantes y organizaciones comparten la contraseña de su rol. Contraseña de pruebas de la base de datos (usuario `sitre_app`): `admin12`.

## Estructura

```
SitreApp/                      Aplicación empresarial (EAR)
├── SitreApp-ejb/src/java/
│   ├── modelo/                Entidades JPA
│   ├── acceso_datos/          Fachadas de acceso a datos
│   └── logica_negocio/        EJB con las reglas de negocio
├── SitreApp-war/
│   ├── src/java/admon/        Beans CDI (uno por pantalla)
│   ├── lib/                   PrimeFaces 15.0.17 (versionado)
│   └── web/
│       ├── Plantillas/        Plantilla de la interfaz
│       └── Vista/             Páginas de cada historia de usuario
└── setup/                     Recurso JDBC, scripts de Payara y datos de prueba
```

## Advertencia

No abras ni versiones `nbproject/private`: contiene rutas y configuración de tu máquina y NetBeans la regenera por su cuenta.
