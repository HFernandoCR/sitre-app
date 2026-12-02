# SITRE - Sistema de Trámites de Residencias

SITRE digitaliza el trámite de residencias profesionales de la Oficina de Vinculación del TecNM Campus Oaxaca. Es un proyecto de la materia Desarrollo Web con Enfoque Ágil.

Estado: historias de usuario HU-01 a HU-05 implementadas; HU-06 a HU-10 en desarrollo.

## Requisitos

- JDK 11
- Payara Server 5.2022.5
- PostgreSQL 16 (local o con Docker y `docker compose`)
- NetBeans con soporte para Java EE 8 (paquetes `javax.*`, no `jakarta.*`), o bien Apache Ant para compilar desde la terminal

## Despliegue

Los pasos van en este orden.

1. **Preparar PostgreSQL y cargar los datos.** Elige una de las dos opciones.

   **Opción A: Docker Compose.** Desde la raíz del repositorio:

   ```
   docker compose up -d
   ```

   Levanta PostgreSQL 16 en el puerto 5432 con el usuario `sitre_app`, la contraseña `admin12` y la base `sitre`, y carga en orden `setup/sitre_esquema_postgresql16.sql`, `setup/sitre_datos_prueba.sql`, `setup/sitre_datos_prueba_c4.sql` y `setup/sitre_datos_prueba_sprint2.sql`. Los datos persisten en el volumen `sitre_pgdata`.

   Los scripts de `docker-entrypoint-initdb.d` solo se ejecutan la primera vez, cuando el volumen está vacío. Para borrar los datos y volver a cargarlos desde cero:

   ```
   docker compose down -v
   docker compose up -d
   ```

   **Opción B: PostgreSQL local.** Crea el usuario y la base con un superusuario de PostgreSQL:

   ```
   psql -U postgres -c "CREATE USER sitre_app WITH PASSWORD 'admin12';"
   psql -U postgres -c "CREATE DATABASE sitre OWNER sitre_app;"
   ```

   Después carga el esquema y los datos con codificación UTF-8. El orden importa: `sitre_datos_prueba_c4.sql` solo actualiza contraseñas y estatus de usuarios que ya existen (usa los `id_usuario` 5, 6 y 7), así que sobre una base sin datos no hace nada.

   1. `setup/sitre_esquema_postgresql16.sql`: tablas, tipos enumerados e índices.
   2. Datos de prueba, a elegir uno: `setup/sitre_datos_prueba.sql` (básicos) o `setup/sitre_datos_prueba_ampliados.sql` (incluye los básicos y agrega más registros).
   3. `setup/sitre_datos_prueba_c4.sql`: deja contraseñas conocidas para iniciar sesión.
   4. `setup/sitre_datos_prueba_sprint2.sql`: agrega los datos de prueba del Sprint 2 (HU-06 a HU-10).

   PowerShell:

   ```
   $env:PGCLIENTENCODING = "UTF8"
   psql -U sitre_app -d sitre -f setup/sitre_esquema_postgresql16.sql
   psql -U sitre_app -d sitre -f setup/sitre_datos_prueba.sql
   psql -U sitre_app -d sitre -f setup/sitre_datos_prueba_c4.sql
   psql -U sitre_app -d sitre -f setup/sitre_datos_prueba_sprint2.sql
   ```

   Bash:

   ```
   export PGCLIENTENCODING=UTF8
   psql -U sitre_app -d sitre -f setup/sitre_esquema_postgresql16.sql
   psql -U sitre_app -d sitre -f setup/sitre_datos_prueba.sql
   psql -U sitre_app -d sitre -f setup/sitre_datos_prueba_c4.sql
   psql -U sitre_app -d sitre -f setup/sitre_datos_prueba_sprint2.sql
   ```

   Los scripts de datos se pueden ejecutar más de una vez sin duplicar registros.

2. **Iniciar Payara** (con JDK 11) si todavía no está corriendo:

   ```
   asadmin start-domain
   ```

3. **Copiar el driver de PostgreSQL** (`postgresql-42.x.jar`) a `<PAYARA_HOME>/glassfish/domains/domain1/lib` y reiniciar el dominio:

   ```
   asadmin restart-domain domain1
   ```

4. **Crear el pool y el recurso JDBC** con el dominio iniciado. En Windows usa `setup\payara-config.bat` y en Linux o macOS `setup/payara-config.sh`. Ambos aceptan la contraseña de la base como primer argumento opcional; si no se pasa, usan la de pruebas.

5. **Compilar y ejecutar.** Elige una vía.

   **Vía NetBeans.** Registra Payara (Tools, Servers, Add Server, Payara Server) y abre el proyecto `SitreApp`. La carpeta `nbproject/private` no se versiona, por lo que NetBeans pedirá resolver el servidor del proyecto: elige el Payara registrado. Después haz **Clean and Build** y luego **Run** sobre el proyecto `SitreApp`.

   **Vía headless (Linux o macOS).** Compila sin abrir el IDE con Ant y un JDK 11; el script necesita el JAR `copylibstask` que incluye NetBeans:

   ```
   PAYARA_HOME=/ruta/a/payara5 setup/build-headless.sh
   ```

   Genera `dist/SitreApp.ear`. Con `--deploy` también lo despliega con `asadmin deploy --force=true`:

   ```
   PAYARA_HOME=/ruta/a/payara5 setup/build-headless.sh --deploy
   ```

   Variables opcionales: `JAVA_HOME` (por defecto `/usr/lib/jvm/java-11-openjdk`), `COPYLIBS_JAR` (ruta de `org-netbeans-modules-java-j2seproject-copylibstask.jar`) y `NETBEANS_HOME` (donde buscarlo si `COPYLIBS_JAR` no está definida; también se busca en `/usr/lib/netbeans`). Para compilar no hace falta que Payara esté corriendo; solo se usan sus bibliotecas.

6. Abrir `http://localhost:8080/SitreApp-war/`.

   El puerto HTTP por defecto de Payara es 8080. Si está ocupado por otro programa, cambia el puerto del listener `http-listener-1` con el dominio iniciado y usa el nuevo puerto en la URL:

   ```
   asadmin set configs.config.server-config.network-config.network-listeners.network-listener.http-listener-1.port=<puerto>
   asadmin restart-domain domain1
   ```

## Pruebas

Las pruebas unitarias son de JUnit 4 y están en `SitreApp-ejb/test`. Los JAR de JUnit y Hamcrest se versionan en `lib/test`. Hay dos formas de correrlas.

**Desde la terminal.** Con `PAYARA_HOME` definida (solo se usan sus bibliotecas; no hace falta que Payara esté corriendo):

```
PAYARA_HOME=/ruta/a/payara5 setup/build-headless.sh --test
```

Ejecuta solo las pruebas de `SitreApp-ejb`, sin `clean dist` ni despliegue.

**Desde NetBeans.** Clic derecho en el proyecto `SitreApp-ejb` y luego **Test** (Alt+F6).

El reporte queda en `SitreApp-ejb/build/test/results`. Los casos de prueba manuales de la entrega C4 están en `setup/casos_de_prueba.md`.

## Propiedad opcional: carpeta de anteproyectos

Los archivos de anteproyecto se guardan en la carpeta indicada por la propiedad del sistema `sitre.anteproyectos.dir`. Si no se define, se usa `~/sitre/anteproyectos`. Para cambiarla en Payara:

```
asadmin create-jvm-options "-Dsitre.anteproyectos.dir=/ruta/a/la/carpeta"
asadmin restart-domain domain1
```

Si la carpeta no existe, la aplicación la crea automáticamente al subir el primer archivo.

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
├── docker-compose.yml         PostgreSQL 16 con esquema y datos de prueba
└── setup/                     Recurso JDBC, scripts de Payara, build headless y datos de prueba
```

## Advertencia

Los archivos auxiliares que estén fuera del repositorio no forman parte del proyecto.

No abras ni versiones `nbproject/private`: contiene rutas y configuración de tu máquina y NetBeans la regenera por su cuenta.
