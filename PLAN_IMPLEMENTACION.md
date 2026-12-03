# Plan maestro de implementación SITRE (HU-01 a HU-21)

Versión 2, 27 de noviembre de 2026. Sustituye al plan anterior (HU-01 a HU-10).

Este archivo es la especificación que siguen el equipo y los agentes de código. Todo lo que dice aquí sale de tres fuentes, en este orden de prioridad:

1. El documento maestro `PROYECTO_SITRE` (Google Drive): historias de usuario (Tablas 1 a 21), fichas CRC (sección 3.5), arquitectura (3.6), modelo de datos (3.7.1), secuencias (3.7.2 y 3.8.4), interfaz (3.8) y matriz de trazabilidad (Tablas 61 y 62).
2. Las reglas de negocio de la entrevista con la Jefa de Proyectos de Vinculación (R1 a R5, sección 1.2 de este plan).
3. Las decisiones del equipo registradas en la sección 2.

Si el código, este plan y el documento no coinciden, se corrige el que esté mal y se anota en la sección 2. No se inventan reglas: si un criterio no está claro, se registra como decisión pendiente.

---

## 0. Cómo se trabaja con este plan

### Reglas fijas (para personas y agentes)

- Java EE 8 con `javax` (no `jakarta`), Payara 5.2022.5, JDK 11, NetBeans con Ant, PostgreSQL 16, PrimeFaces 15.0.17.
- Cadena obligatoria por capas, igual que en los videos del profesor:
  `Vista/*.xhtml` -> bean CDI en `admon` (`Adm*`, normalmente `@ViewScoped`) -> EJB `@Stateless` en `logica_negocio` -> fachada en `acceso_datos` -> PostgreSQL.
- Las reglas de negocio viven en el EJB. La vista puede validar formato (campos obligatorios, rangos) para dar mensajes rápidos, pero **toda regla se vuelve a validar en el EJB**. Un EJB nunca confía en la vista.
- El EJB lanza `ReglaNegocioException` con un mensaje claro en español; el bean la muestra con `FacesMessage`.
- No se modifican las entidades de `modelo` ni el esquema de la base salvo que este plan lo diga.
- Cada página nueva: `ui:define name="metadata"` con `f:viewAction action="#{admSesion.verificarRol(...)}"`, entrada en el menú de la plantilla solo para su rol, y su enlace en `index.xhtml`.
- Cada cambio de estatus que el criterio pida notificar usa `Notificaciones.notificar(usuario, mensaje)` o `notificarRol(rol, mensaje)`.
- Los archivos de agentes (`CLAUDE.md`, `GEMINI.md`, `.claude/`, `.gemini/`) son privados y no se suben.

### Flujo de trabajo en equipo

- Una rama por HU: `hu-06-elegibilidad`, `hu-09-envio-anteproyecto`, etc. Se integra a `main` con pull request revisado por Fernando.
- Antes de empezar una HU: `git pull`, cargar los datos de prueba más recientes de `setup/` y comprobar que el proyecto compila.
- Al terminar una HU: Clean and Build, Run, ejecutar sus casos de prueba (sección 3) y sus pruebas JUnit, tomar las capturas y abrir el pull request.
- Un agente que ejecute este plan se detiene al terminar cada HU para que una persona compile, despliegue y pruebe.

### Prompt base para un agente

```
Háblame de tú, en español, sin emojis. Lee PLAN_IMPLEMENTACION.md completo y
ejecuta solo la sección <número y nombre>. Respeta la sección 0. Antes de escribir
código, muéstrame en una tabla las reglas de negocio que vas a aplicar y en qué
método. Al terminar: commit en español sin líneas de coautoría, sin push, y la
lista de casos de prueba de esa HU con usuario, pasos y resultado esperado.
Detente.
```

---

## 1. Estado actual y reglas de origen

### 1.1 Lo que ya existe

| Parte | Estado |
|---|---|
| HU-01 a HU-05 (Sprint 1) | Implementadas, probadas (CP-01 a CP-18) y presentadas al profesor el 26 nov 2026. Etiqueta `c4-entrega`. |
| JUnit y pruebas | JUnit 4 configurado en SitreApp-ejb, Reglas.estadoProyecto y ReglasTest (PR #9); ejecución con build-headless.sh --test y setup/casos_de_prueba.md (PR #10 y #11). ReglasTest con 9 pruebas tras el PR #17. |
| Correcciones de la auditoría | Bloques A (PR #12), B, C y D (PR #13 a #16) integrados en main, incluidas las constantes y los datos del Sprint 2. Cierre del Sprint 1 con la decisión P2 y casos CP-06 a CP-18 con capturas (PR #17); redespliegue y botón Reservar (PR #18). main protegida en GitHub (cambios solo por pull request). |
| Sprint 2 | Hito "Sprint 2 (HU-06 a HU-10)" con las issues #1 a #8 (sección 4.1). Issue #3 cerrada por el PR #17. |
| Base de datos | 12 tablas, 9 enumerados y la vista `v_carga_docente`. Ya soporta todas las HU hasta la 21; no hace falta cambiar el esquema. |
| Entidades y fachadas | Las 13 entidades y sus fachadas existen. Faltan consultas específicas por HU (se indican en cada una). |

Tabla actualizada el 2 de diciembre de 2026.

### 1.2 Reglas de negocio de la entrevista (fuente primaria)

| Regla | Contenido | HU que la aplican |
|---|---|---|
| R1 | El oficio de revisión se emite **por proyecto** (agrupa a sus estudiantes); el anexo de aceptación se emite **por estudiante**. | HU-14, HU-15 |
| R2 | En la asignación definitiva se invierte: el oficio de **asesor** es por estudiante y el oficio de **revisor** es por proyecto. | HU-20, HU-21 |
| R3 | Fecha de inicio de la residencia = la **mayor** entre la fecha de inicio oficial del periodo y la fecha de autorización (Anexo 2). Ejemplo: el periodo inicia el 17 de agosto y el proyecto se autoriza el 24; el inicio es el 24. | HU-16, HU-17 |
| R4 | La asignación definitiva de asesor y revisor se reparte de forma equitativa entre los docentes, **sin importar** cuántos anteproyectos revisó cada uno antes. | HU-19 |
| R5 | Si el estudiante no confirma su reserva en el plazo, el cupo se libera automáticamente. | HU-03 (hecha) |

Normativa citada en las HU: TecNM (2015), numeral 12.4.4.5 (80 % de créditos, HU-06) y numeral 12.4.1.2 (duración de 4 a 6 meses, HU-07 y HU-16).

---

## 2. Decisiones

### 2.1 Cerradas

| # | Decisión |
|---|---|
| C1 | La regla de cupo: la reserva aparta, la confirmación consume y la cancelación o el vencimiento liberan. Una sola reserva vigente por estudiante. |
| C2 | Las notificaciones son internas (canal `INTERNA`). El correo electrónico queda fuera del prototipo; el enumerado `CORREO` existe para el futuro. |
| C3 | La validación de créditos usa datos ficticios a través de la interfaz `ValidadorEstatusAcademico` (capa anticorrupción, sección 3.6 del documento). |
| C4 | Los PDF se generan con **OpenPDF 1.3.43** (rama compatible con Java 8 y superiores; licencia LGPL/MPL). Paquete `com.lowagie.text`. |
| C5 | Los archivos (anteproyectos y documentos PDF) se guardan en disco fuera del proyecto; la base solo guarda el nombre del archivo. Carpetas configurables por propiedad del sistema; la aplicación las crea si no existen. |
| C6 | El actor "Organización" se mantiene. El propio Tecnológico puede registrarse como organización si ofrece proyectos. |
| C7 | Versionado de proyectos desde la HU-01 (ya hecho en el bloque A); la HU-13 lo consume. |
| C8 | HU-06: el cambio de estatus de elegibilidad se notifica en cualquier sentido (también a APROBADO). Limitación: solo se valida el 80 % de créditos, uno de los cuatro requisitos del numeral 12.4.4.5; los otros tres no se validan en el prototipo. |
| C9 | HU-06: cuando un estudiante pasa a NO_ELEGIBLE y tiene una reserva vigente: la ACTIVA se cancela automáticamente (libera el cupo, recalcula el estado del proyecto y notifica al estudiante, a la coordinación, a la organización del proyecto y a ADMINISTRADOR); la CONFIRMADA no se toca y se notifica a ADMINISTRADOR para que la libere o reasigne desde el panel (HU-05). Si el estudiante vuelve a APROBADO, la reserva cancelada no se restaura. Casos CP-22a y CP-22b. |
| C10 | HU-07: los límites para elegir las fechas se derivan del texto de `periodo_residencia.ciclo_escolar` (formato "Mmm-Mmm AAAA", por ejemplo "Ago-Dic 2027"): del primer día del primer mes al último día del segundo. Abreviaturas Ene, Feb, Mar, Abr, May, Jun, Jul, Ago, Sep, Oct, Nov, Dic, sin distinguir mayúsculas y con espacios alrededor. Si el formato es desconocido o el segundo mes es anterior al primero, se rechaza con `ReglaNegocioException`. La columna `ciclo_escolar` guarda el periodo semestral (Ene-Jun, Ago-Dic) y el esquema no se renombra; en la pantalla la etiqueta dice "Periodo (semestre)". La HU-07 actualiza un periodo existente elegido de una lista (no crea); al guardar, ese periodo queda como el único vigente (si ya lo era, solo cambian sus fechas) y solo se editan las dos fechas. Los límites también se aplican en la vista (`minDate` y `maxDate` de `p:datePicker`, que PrimeFaces valida en el servidor) y el CP-26 lo comprueba ahí; el EJB vuelve a validarlos. |
| C11 | HU-07: cambiar la vigencia está permitido; las reservas y asignaciones del periodo anterior se quedan en él. La notificación a ADMINISTRADOR (única destinataria) indica el periodo, las fechas y, si cambió la vigencia, cuántas reservas ACTIVA o CONFIRMADA quedan en el periodo anterior. |
| C12 | HU-07 y HU-16: los meses completos se cuentan con fin inclusivo: `ChronoUnit.MONTHS.between(inicio, fin.plusDays(1))`. Del 16/08 al 15/12 son 4 meses; del 16/08 al 14/12, 3. No hay restricciones extra sobre fechas pasadas. |
| C13 | HU-08: la lista muestra todos los proyectos con al menos una reserva `CONFIRMADA` de un estudiante `APROBADO` en el periodo vigente, con su revisor actual ("Sin revisor" si no tiene). Acción "Asignar" si no tiene revisor y "Reasignar" si ya tiene. Cualquier docente se puede elegir; el selector muestra junto a su nombre cuántas asignaciones `REVISOR_PRELIMINAR` activas tiene en el periodo vigente. Sin periodo vigente, `ReglaNegocioException`; solo `ADMINISTRADOR`. Al asignar se notifica al docente y a cada estudiante con reserva `CONFIRMADA` en el proyecto (basta con que uno sea `APROBADO` para que el proyecto aparezca). |
| C14 | HU-08: reasignar desactiva la asignación actual (`activa = false`) y crea una nueva con fecha de hoy y `plazoSla = PLAZO_SLA_DIAS`. Solo si no hay ninguna fila de `anteproyecto` ligada a esa asignación (sin importar el estatus) y si el docente nuevo es distinto al actual (`Reglas.validarReasignacion`). |
| C15 | HU-08: al reasignar se notifica al docente nuevo, al docente anterior y a cada estudiante con reserva `CONFIRMADA` en el proyecto. |

### 2.2 Pendientes: se aplica la propuesta mientras el equipo no diga otra cosa

| # | Tema | Propuesta aplicada en este plan | Quién decide |
|---|---|---|---|
| P1 | Ventanas de tolerancia cuando un proyecto se autoriza después del inicio oficial (HU-07 y HU-16). | No se implementan ventanas. Se aplica solo R3. Queda documentado como pendiente, igual que en la sección 3.8.3 del documento. | Coordinadora |
| P2 | Qué es la "fecha de autorización real" (HU-16, columna `reserva.fecha_autorizacion`). | Es la fecha en que la Jefa de Proyectos **recibe y acepta el anexo de aceptación** (HU-15). Por eso la HU-04 debe **dejar de** llenar `fecha_autorizacion` al confirmar (hoy lo hace en `Reservas.confirmar` y `Reservas.reasignar`). Se corrige en la Fase 5. | Equipo |
| P3 | Umbrales del semáforo del SLA (HU-11). | Plazo de 10 días hábiles (`PLAZO_SLA_DIAS`). Verde: hasta 50 % del plazo (0 a 5 días). Amarillo: de 51 % al 100 % (6 a 10 días). Rojo: plazo excedido (11 días o más). Días hábiles = lunes a viernes; los días festivos no se descuentan en el prototipo. | Jefa de Proyectos |
| P4 | "Reporte preliminar" que recibe el asesor (HU-12). | Es la última versión **aprobada** del anteproyecto (la ficha CRC de Anteproyecto dice "ponerse a disposición del asesor como reporte preliminar"). Como el asesor se asigna en la HU-19, la HU-12 se prueba con una asignación `ASESOR` de los datos de prueba y se conecta con la HU-19 cuando exista. | Equipo |
| P5 | Carga docente para el balanceo (HU-19). | Solo cuentan las asignaciones definitivas activas (`ASESOR` y `REVISOR`) del periodo vigente. Las de `REVISOR_PRELIMINAR` no cuentan, por R4. | Equipo |
| P6 | Reparto de HU-11 a HU-21 (en el documento dicen "Por definir en el Sprint Planning"). | Sección 4. | Equipo |
| P7 | Sección 3.6 del documento describe SPA con API REST; el sistema real es JSF con EJB. | Actualizar 3.6 en el documento y explicar en la sección 3.8.6 que los mensajes HTTP de las secuencias corresponden a acciones JSF. Ver Fase 10. | Equipo |
| P8 | Competencia 5 (instrumentación didáctica): pruebas unitarias y de integración con reporte, y despliegue en la nube. | Pruebas como en la sección 3. Confirmar con el profesor si sigue pidiendo el despliegue en la nube. | Profesor |
| P9 | Caché compartida de JPA: los cambios hechos directamente por SQL no se ven en la aplicación sin un refresh (afecta a las preparaciones y restauraciones de los casos de prueba). | Agregar `shared-cache-mode` con valor `NONE` en `persistence.xml`. No se aplica todavía; mientras tanto, redesplegar o reiniciar el dominio tras modificar datos por SQL. | Equipo |
| P10 | HU-09: elegibilidad al enviar el anteproyecto. Un estudiante con reserva `CONFIRMADA` que pasa a `NO_ELEGIBLE` conserva la reserva (decisión C9) y hoy puede seguir enviando su anteproyecto, porque `Anteproyectos.enviar` solo exige reserva `CONFIRMADA` en el periodo vigente y revisor preliminar activo. | No se exige `APROBADO` al enviar. Si se decide cerrarlo, se agrega en `Anteproyectos.enviar` una comprobación de `estatus_elegibilidad` con el mensaje "Tu estatus de elegibilidad ya no es APROBADO. No puedes enviar tu anteproyecto." y un caso de prueba. | Coordinadora |

---

## 3. Validaciones y pruebas

Las dos cosas son necesarias y no se sustituyen: **las validaciones hacen que el sistema cumpla los criterios de aceptación; las pruebas demuestran que los cumple**. El profesor evalúa la implementación y además "revisión y pruebas del proyecto" (30 % de la competencia 5, que pide pruebas unitarias y de integración con su reporte).

### 3.1 Niveles

| Nivel | Qué es | Dónde vive | Quién lo hace |
|---|---|---|---|
| Validación en la vista | Campos obligatorios, rangos y formatos (`required`, `f:validateLongRange`, `f:validateRegex`, `allowTypes`). Solo da mensajes rápidos. | `Vista/*.xhtml` | Cada HU |
| Validación de negocio | Cada criterio de aceptación convertido en una comprobación que lanza `ReglaNegocioException`. Es la que cuenta. | EJB en `logica_negocio` | Cada HU |
| Prueba unitaria (JUnit) | Prueba automática de las reglas puras (cálculos sin base de datos). | `SitreApp-ejb/test/logica_negocio/ReglasTest.java` | Cada HU agrega sus pruebas |
| Prueba de integración (caso de prueba CP) | Recorrido real en el navegador con un usuario de prueba, con resultado esperado y captura. | `setup/casos_de_prueba.md` y carpeta `capturas/` | Cada HU |

### 3.2 La clase `Reglas` (reglas puras y comprobables)

Para poder probar sin servidor, los cálculos se escriben como métodos estáticos en `logica_negocio/Reglas.java` (clase `final`, sin estado, sin acceso a datos). Los EJB los llaman. Así una misma regla se usa en el sistema y se prueba con JUnit.

| Método | Regla | HU |
|---|---|---|
| `String estadoProyecto(int cuposDisponibles, long reservasActivas, boolean retirado)` | DISPONIBLE si hay cupo; si no, RESERVADO con reservas activas o TOMADO sin ellas; RETIRADO se conserva. | HU-01, 03, 04, 05 |
| `boolean esElegible(BigDecimal porcentaje, BigDecimal minimo)` | Elegible si `porcentaje.compareTo(minimo) >= 0` (no usar `equals`). | HU-06 |
| `long mesesCompletos(LocalDate inicio, LocalDate fin)` | `ChronoUnit.MONTHS.between`; un mes incompleto no cuenta. | HU-07, 16 |
| `void validarRangoPeriodo(LocalDate inicio, LocalDate fin, LocalDate ventanaInicio, LocalDate ventanaFin, int minMeses, int maxMeses)` | Fin posterior a inicio, ambas dentro de la ventana del ciclo, duración entre mínimo y máximo. Lanza `ReglaNegocioException` con el motivo exacto. | HU-07 |
| `void validarArchivoAnteproyecto(String nombre, long bytes)` | Solo `.pdf`, `.doc`, `.docx`; máximo 10 MB; sin rutas en el nombre. | HU-09 |
| `int diasHabiles(LocalDate desde, LocalDate hasta)` | Cuenta de lunes a viernes, sin contar el día `desde`. | HU-11 |
| `String semaforo(int diasHabiles, int plazo)` | `VERDE`, `AMARILLO` o `ROJO` según P3. | HU-11 |
| `LocalDate[] fechasResidencia(LocalDate inicioOficial, LocalDate finOficial, LocalDate autorizacion, int minMeses)` | R3: inicio = mayor(inicioOficial, autorizacion); fin = mayor(finOficial, inicio + minMeses). | HU-16 |
| `String folio(String prefijo, int anio, int consecutivo)` | Formato `PREFIJO-AAAA-NNNN` (por ejemplo `OR-2027-0003`). | HU-14, 15, 17, 20, 21 |
| `Long docenteMenorCarga(Map<Long, Integer> cargas)` | R4: el de menor carga; en empate, el de menor id. | HU-19 |

### 3.3 Configurar JUnit en el módulo EJB (una sola vez, Fase 5)

El módulo `SitreApp-ejb` ya tiene configurada la carpeta de pruebas `test` (`test.src.dir=test` en `nbproject/project.properties`).

1. Copiar `junit-4.13.2.jar` y `hamcrest-core-1.3.jar` (Maven Central) a `lib/test/` en la raíz del repositorio y subirlos, igual que el JAR de PrimeFaces, para que todo el equipo use los mismos.
2. NetBeans: clic derecho en `SitreApp-ejb` > Properties > Libraries > pestaña **Compile Tests** > Add JAR/Folder > los dos JAR, con ruta relativa.
3. Crear `SitreApp-ejb/test/logica_negocio/ReglasTest.java` (JUnit 4: `org.junit.Test`, `org.junit.Assert.*`).
4. Ejecutar con clic derecho en el proyecto > **Test** (o Alt+F6). El reporte queda en `build/test/results`.

### 3.4 Reporte de pruebas (para la competencia 5)

`setup/casos_de_prueba.md` reúne todos los casos: número (CP-xx), HU, criterio que comprueba, usuario, pasos, resultado esperado, resultado obtenido y nombre de la captura. Al final, el resumen de JUnit (pruebas ejecutadas y aprobadas). Los casos CP-01 a CP-18 son del Sprint 1; a partir del CP-19 se numeran como indica cada HU.

---

## 4. Reparto propuesto y dependencias

### 4.1 Hasta la HU-10 (issues del hito "Sprint 2 (HU-06 a HU-10)")

| Issue | Responsable | Depende de |
|---|---|---|
| Base: integrar correcciones de la auditoría y preparar el Sprint 2 (Fase 5, puntos 1, 7 y 8) | Fernando | Nada; bloquea a todas |
| Pruebas: JUnit, clase `Reglas` y validaciones de HU-01 y HU-02 (Fase 5, puntos 2 y 9) | Rodrigo | Base |
| Pruebas: validaciones de HU-03 a HU-05 y decisión P2 (Fase 5, puntos 3 y 4) | Manuel | Base y la issue de Rodrigo |
| HU-06, HU-07 y HU-08 | Fernando | Base |
| HU-09 y HU-10 | Eric | Base (con datos de prueba); integración real con la HU-08 |

Cada responsable agrega a `Reglas.java` y `ReglasTest.java` los métodos de su HU (sección 3.2). El motor de PDF (Fase 5, puntos 5 y 6) se hace al empezar el Sprint 3.

### 4.2 Reparto completo hasta la HU-21

Propuesta para equilibrar la carga (1 punto = 4 horas). El Sprint 1 y las HU-06 a HU-10 conservan al responsable del documento.

| Integrante | HU | Puntos totales |
|---|---|---|
| Fernando | HU-06, HU-07, HU-08 (documento), HU-16 (sigue a la HU-07), HU-19 (sigue a la HU-08); además la Fase 5 y las revisiones | 21 |
| Eric | HU-09, HU-10 (documento), HU-11 y HU-12 (mismo módulo de anteproyectos), HU-15 (sigue a la aprobación de la HU-10), HU-17 | 18 |
| Rodrigo | HU-01, HU-02 (hechas), HU-13 (sigue al versionado de la HU-01), HU-14, HU-20 y HU-21 (motor de oficios) | 20 |
| Manuel | HU-03, HU-04, HU-05 (hechas), HU-18 (sigue al panel del administrador) | 22 |

Dependencias (no se puede probar la de la derecha sin la de la izquierda):

```
Fase 5 (base común) -> todas
HU-06 -> HU-08 -> HU-09 -> HU-10 -> HU-11
                           HU-10 -> HU-15 -> HU-16 -> HU-17 -> HU-18
HU-07 -> HU-08, HU-16
HU-13 -> HU-14, HU-20, HU-21
HU-08 -> HU-14
HU-19 -> HU-12, HU-20, HU-21
```

Orden sugerido: Fase 5, Sprint 2 completo (HU-06 a HU-12), después Sprint 3, 4 y 5. Mientras una HU espera a otra, se prueba con datos insertados por SQL en el script de datos de su fase.

---

## 5. Fase 5. Base común

Objetivo: que cada integrante trabaje su HU sin tocar los mismos archivos que otro. El reparto de estos puntos está en la sección 4.1.

1. **Constantes** nuevas en `Constantes.java`: tipos de documento (`DOC_OFICIO_REVISION`, `DOC_ANEXO_ACEPTACION`, `DOC_SOLICITUD`, `DOC_OFICIO_ASESOR`, `DOC_OFICIO_REVISOR`), estatus de documento (`DOCUMENTO_GENERADO`, `_ENVIADO`, `_LISTO_PARA_FIRMA`, `_FIRMADO_Y_SELLADO`, `_ENTREGADO`), prefijos de folio (`OR`, `AA`, `SR`, `OA`, `OV`), `SEMAFORO_VERDE/AMARILLO/ROJO`, `SLA_PORCENTAJE_AMARILLO = 50`, `TAMANO_MAXIMO_ARCHIVO = 10 MB` y `RUTA_DOCUMENTOS` (propiedad `sitre.documentos.dir`, por defecto `~/sitre/documentos`). Corregir el comentario de `RUTA_ANTEPROYECTOS` (la aplicación sí crea la carpeta).
2. **`Reglas.java`** con todos los métodos de la sección 3.2 y **`ReglasTest.java`** con al menos dos pruebas por método (un caso válido y uno inválido o límite). JUnit configurado como en 3.3.
3. **Decisión P2:** quitar `setFechaAutorizacion` de `Reservas.confirmar` y de `Reservas.reasignar`. Actualizar el mensaje y la vista de la HU-04 si mostraban esa fecha.
4. **`Reservas`** y **`Proyectos`** usan `Reglas.estadoProyecto` en lugar de su lógica propia (sin cambiar el comportamiento; las pruebas CP-01 a CP-18 deben seguir pasando).
5. **Generación de PDF:** agregar `openpdf-1.3.43.jar` a las Libraries de `SitreApp-ejb` (y comprobar que queda dentro de `dist/SitreApp.ear`). Crear el EJB `Documentos` con:
   - `String siguienteFolio(String tipo, int anio)`: consulta el mayor consecutivo de ese tipo y año en `documento` y devuelve `Reglas.folio(...)`. El índice único `(folio, tipo)` protege de duplicados; si el `INSERT` falla por duplicado, reintenta una vez.
   - `Documento registrar(String tipo, Proyecto p, Estudiante e, byte[] pdf)`: guarda el archivo en `RUTA_DOCUMENTOS` como `<folio>.pdf` y crea el registro con estatus `GENERADO`. Respeta el arco exclusivo del `CHECK` (por proyecto: oficio de revisión y oficio de revisor; por estudiante: anexo, solicitud y oficio de asesor).
   - `byte[] leerArchivo(Documento d)` y `void cambiarEstatus(Long idDocumento, String nuevo, Usuario quien)` con validación de transiciones: GENERADO -> ENVIADO -> LISTO_PARA_FIRMA -> FIRMADO_Y_SELLADO -> ENTREGADO.
   - Clase de apoyo `PlantillaOficio` (en `logica_negocio`) con el encabezado institucional (TecNM, Instituto Tecnológico de Oaxaca, Oficina de Vinculación), lugar y fecha, folio, cuerpo, tabla y firma. Cada HU de documentos solo arma el cuerpo.
6. **`DocumentoFacade`**: `maxConsecutivo(String tipo, int anio)`, `buscarPorProyecto(Proyecto, String tipo)`, `buscarPorEstudiante(Estudiante, String tipo)`, `buscarPorEstatus(String tipo, String estatus)`.
7. **Plantilla y menú:** dejar en `plantilla.xhtml` todas las entradas del menú por rol, cada una con `rendered` en falso y el comentario de su HU, para que cada integrante solo cambie su línea.
8. **Datos:** `setup/sitre_datos_prueba_sprint2.sql` del bloque D es la base. Cada fase agrega su script (`_sprint3.sql`, etc.) idempotente.
9. **`setup/casos_de_prueba.md`** con los CP-01 a CP-18 existentes y el formato de la sección 3.4.

Pruebas: `ReglasTest` pasa completo; CP-01 a CP-18 siguen pasando; un PDF de prueba se genera con `Documentos` desde un servlet temporal o una página de prueba que se borra al terminar.

---

## 6. Fase 6. Sprint 2: validación académica y revisión preliminar

### HU-06 Validar elegibilidad (Coordinador), Fernando, 3 pts

Documento: Tabla 6, Figuras 28 y 71 (secuencias) y 44 (layout).

| Criterio | Implementación | Prueba |
|---|---|---|
| 1. Consultar el estatus de créditos con datos ficticios; mientras no se valide, "Pendiente". | Interfaz `ValidadorEstatusAcademico` (`BigDecimal obtenerPorcentajeCreditos(Estudiante)`) y `ValidadorEstatusAcademicoSimulado`, que lee `estudiante.porcentaje_creditos`. El estatus inicial es `PENDIENTE` (ya en la base). | CP-19 |
| 2. Menos de 80 %: "No elegible" y alerta al coordinador, al estudiante y a la Jefa. | EJB `Estudiantes.validarElegibilidad(idEstudiante)`: mínimo del periodo vigente (`porcentajeCreditosMinimo`), `Reglas.esElegible`. Si cambió el estatus, notifica al estudiante, a `COORDINADOR` y a `ADMINISTRADOR`. | CP-20, JUnit `esElegible` |
| 3. Si cumple, "Aprobado" y habilita la revisión preliminar. | Mismo método; el estudiante `APROBADO` aparece como elegible en la HU-08. | CP-19 |
| 4. Un cambio posterior en los créditos dispara otra validación y notificación si el estatus cambia. | `Estudiantes.revalidar(idEstudiante)` y acción "Revalidar" por fila. Notifica solo si el estatus cambió. | CP-21 |

- Otros métodos: `getEstudiantes(String filtroEstatus)`, `validarPendientes()` (devuelve cuántos quedaron aprobados y cuántos no). Sin periodo vigente: `ReglaNegocioException`.
- `EstudianteFacade.buscarPorEstatus(String)` ordenado por número de control.
- Bean `AdmElegibilidad` (`@ViewScoped`), rol COORDINADOR. Vista `Vista/elegibilidad.xhtml`: tabla (número de control, nombre, porcentaje, mínimo, estatus con color), filtro por estatus, "Validar" o "Revalidar" por fila y "Validar pendientes".
- Casos: CP-19 estudiante con 85 % pasa a APROBADO; CP-20 estudiante con 70 % pasa a NO_ELEGIBLE y llegan tres notificaciones; CP-21 se cambia su porcentaje por SQL a 82 %, "Revalidar" lo pasa a APROBADO y notifica; CP-22 sin periodo vigente, rechazo.
- **Para explicarlo:** "El coordinador valida a los estudiantes pendientes. Como todavía no hay conexión con control escolar, una capa anticorrupción simula la consulta de créditos; cuando exista la API, solo se cambia esa clase. La regla del 80 % está en el EJB y viene del numeral 12.4.4.5 del TecNM."

### HU-07 Asignar fechas del periodo (Coordinador), Fernando, 3 pts

Documento: Tabla 7, Figuras 29 y 72 (secuencias) y 45 (layout).

| Criterio | Implementación | Prueba |
|---|---|---|
| 1. Mostrar los rangos del ciclo escolar vigente para elegir entre ellos, sin captura libre. | El coordinador elige un ciclo escolar (`periodo_residencia.ciclo_escolar`); los `p:datePicker` quedan limitados con `minDate` y `maxDate` a la ventana del ciclo. | CP-23 |
| 2. Fin estrictamente posterior al inicio; duración de 4 a 6 meses. | `Periodos.asignarFechas` llama a `Reglas.validarRangoPeriodo` con `duracionMinimaMeses` y `duracionMaximaMeses`. | CP-24, CP-25, JUnit |
| 3. Las fechas se reflejan como parámetros globales del periodo activo. | El periodo queda como el único vigente; documentos (HU-14 a HU-21) y la HU-16 leen sus fechas de `Periodos.getVigente()`. Notifica a `ADMINISTRADOR`. | CP-23 |
| 4. Si no cumple la duración, rechaza y muestra el motivo. | Mensaje exacto de `Reglas.validarRangoPeriodo`. | CP-24 |

- Índice único parcial `uq_periodo_vigente`: primero `vigente = false` en el periodo anterior y `flush()`; después marcar el nuevo.
- Convertir `java.sql.Date` a `LocalDate` con `toLocalDate()` (no con `toInstant()`).
- Bean `AdmPeriodos`, rol COORDINADOR. Vista `Vista/periodo.xhtml`: selector de ciclo, dos fechas, duración calculada en vivo, "Guardar".
- Fuera de alcance: ventanas de tolerancia (P1).
- Casos: CP-23 rango de 5 meses dentro del ciclo (éxito, queda vigente y notifica); CP-24 rango de 3 meses (rechazo con motivo); CP-25 fin antes que inicio (rechazo); CP-26 fecha fuera de la ventana del ciclo (rechazo).
- **Para explicarlo:** "El coordinador no escribe fechas libres: elige el ciclo y el sistema solo deja escoger fechas dentro de él. La duración de 4 a 6 meses del numeral 12.4.1.2 se valida en el EJB. El periodo guardado queda como vigente y de ahí lo toman los documentos y el recálculo de la HU-16."

### HU-08 Asignar revisor preliminar (Administrador), Fernando, 3 pts

Documento: Tabla 8, Figuras 30 y 73 (secuencias) y 46 (layout).

| Criterio | Implementación | Prueba |
|---|---|---|
| 1. Elegir manualmente un docente para cada proyecto cuyos estudiantes estén "Aprobado". | `Asignaciones.getProyectosParaRevision()`: proyectos con al menos una reserva `CONFIRMADA` de un estudiante `APROBADO`. `asignarRevisorPreliminar(idProyecto, idDocente)`. | CP-27 |
| 2. Notificar al revisor y al estudiante. | Notifica al docente y a cada estudiante confirmado del proyecto. | CP-27 |
| 3. Registrar la fecha de asignación; el SLA empieza con el envío (HU-09). | `fechaAsignacion = hoy`, `plazoSla = PLAZO_SLA_DIAS`, `activa = true`, `idEstudiante = null` (asignación por proyecto). | CP-27 |

- Reglas extra: el proyecto no puede tener ya una asignación `REVISOR_PRELIMINAR` activa en el periodo vigente (bloquear la fila del proyecto con `PESSIMISTIC_WRITE`, porque el índice no es único). `reasignar(idAsignacion, idDocenteNuevo)` solo si no hay anteproyectos enviados.
- `AsignacionDocenteFacade`: `buscarActivaPorProyecto(Proyecto, String tipo, PeriodoResidencia)`, `buscarPorDocente(Docente, boolean soloActivas)`, `contarActivasPorDocente`.
- Bean `AdmAsignaciones`, rol ADMINISTRADOR. Vista `Vista/asignarRevisor.xhtml`.
- Casos: CP-27 éxito y notificaciones; CP-28 proyecto que ya tiene revisor (rechazo); CP-29 proyecto sin reservas confirmadas (no aparece).
- **Para explicarlo:** "El revisor preliminar se asigna por proyecto, no por estudiante, porque así se emite el oficio de revisión (regla R1). Asignarlo no arranca el plazo: el SLA empieza cuando el estudiante envía su anteproyecto."

### HU-09 Enviar anteproyecto (Estudiante), Eric, 3 pts

Documento: Tabla 9, Figuras 31 y 66 (secuencias) y 41 (layout).

| Criterio | Implementación | Prueba |
|---|---|---|
| 1. Adjuntar y enviar PDF o Word desde su panel, solo con revisor asignado. | `Anteproyectos.enviar(Estudiante, nombre, byte[])`: exige reserva `CONFIRMADA` y asignación `REVISOR_PRELIMINAR` activa de su proyecto; `Reglas.validarArchivoAnteproyecto`. | CP-30, CP-31 |
| 2. Registrar fecha y hora de entrega y notificar al revisor. | `fechaEnvio = ahora` (inicio del SLA); notifica al revisor. | CP-30 |
| 3. Consultar el estatus del envío en todo momento. | `getHistorial(Estudiante)`; la vista muestra el estatus con color. | CP-30 |
| 4. Reenviar una versión corregida si se pidieron cambios, conservando el historial; cada versión reinicia el SLA. | Solo si la última versión está `CON_COMENTARIOS`; versión consecutiva; nueva `fechaEnvio`. Con una `ENVIADO` o `EN_REVISION` debe esperar; con una `APROBADO` ya no puede enviar. | CP-32, CP-33 |

- Archivo en `RUTA_ANTEPROYECTOS` (crear la carpeta si no existe) con nombre `<numeroControl>_v<version>.<ext>`; en la base solo el nombre. Si falla el `INSERT`, borrar el archivo escrito (para no dejar huérfanos).
- `AnteproyectoFacade`: `buscarUltimaVersion(Estudiante, Proyecto)`, `buscarHistorial(Estudiante)`.
- `web.xml`: límites en `<multipart-config>` (`max-file-size` 10 MB).
- Bean `AdmAnteproyectos`. Vista `Vista/miAnteproyecto.xhtml` con `p:fileUpload` (`allowTypes`, `sizeLimit`). Activar el enlace desde `miReserva.xhtml` cuando la reserva está confirmada (esto cumple el criterio 3 de la HU-04: "habilitar la siguiente etapa").
- Casos: CP-30 envío correcto; CP-31 estudiante sin revisor (formulario deshabilitado con explicación); CP-32 archivo `.exe` o de más de 10 MB (rechazo); CP-33 reenvío tras comentarios crea la versión 2.
- **Para explicarlo:** "Cada envío es una versión nueva y la fecha de envío es la que arranca el reloj del SLA. Si el revisor pide cambios, el estudiante sube otra versión y el reloj vuelve a empezar, como pide el criterio 4."

### HU-10 Revisar anteproyecto (Revisor preliminar), Eric, 3 pts

Documento: Tabla 10, Figuras 32, 67 y 68 (secuencias) y 42 (layout).

| Criterio | Implementación | Prueba |
|---|---|---|
| 1. Abrir o descargar el documento. | `Anteproyectos.abrir(idAnteproyecto, Docente)`: solo si la asignación es suya; si estaba `ENVIADO`, pasa a `EN_REVISION`; devuelve el archivo (`p:fileDownload`). | CP-34, CP-35 |
| 2. Campo de comentarios visible para el estudiante. | `comentarios` en `anteproyecto`; la HU-09 los muestra en el historial. | CP-36 |
| 3. "Aprobado" o "Requiere cambios"; con cambios pasa a "Con comentarios" y notifica. | `dictaminar(id, Docente, resultado, comentarios)`: con `CON_COMENTARIOS` los comentarios son obligatorios (también lo exige el `CHECK`); `fechaDictamen = ahora`; notifica al estudiante. No se puede dictaminar dos veces la misma versión. | CP-36 |
| 4. "Aprobado" detiene el SLA y habilita la siguiente etapa (oficio de revisión y anexo). | El SLA se mide hasta `fechaDictamen`. Al aprobar, notifica al `ADMINISTRADOR` que ya puede generar el oficio (HU-14) y habilita al revisor el botón del anexo (HU-15). | CP-37 |

- `AnteproyectoFacade.buscarPendientesDeRevisor(Docente)`: última versión por estudiante de sus asignaciones activas.
- Bean `AdmRevision`, rol DOCENTE. Vista `Vista/revisionAnteproyectos.xhtml` con días transcurridos y semáforo (usa `Reglas.semaforo`).
- Casos: CP-34 abrir cambia a EN_REVISION; CP-35 otro docente no puede abrirlo; CP-36 "Requiere cambios" sin comentarios (rechazo) y con comentarios (éxito y notificación); CP-37 "Aprobado" detiene el SLA y notifica.
- **Para explicarlo:** "Solo el revisor asignado puede abrir el anteproyecto; al abrirlo pasa a 'En revisión'. El dictamen detiene el reloj del SLA. Si aprueba, se habilitan los documentos del Sprint 3."

### HU-11 Semáforo del SLA (Administrador), Eric, 5 pts

Documento: Tabla 11; servicio `SlaMonitorService` (sección 3.6 del documento: "planificador, ejecución periódica en días hábiles"). No tiene secuencia en el documento todavía (Fase 10).

| Criterio | Implementación | Prueba |
|---|---|---|
| 1. Contar días hábiles desde el envío al revisor. | `Reglas.diasHabiles(fechaEnvio, hoy o fechaDictamen)`. | JUnit, CP-38 |
| 2. Semáforo verde, amarillo y rojo en el panel del administrador según el SLA. | EJB `Sla.getTablero()`: por cada anteproyecto `ENVIADO` o `EN_REVISION` (última versión), estudiante, proyecto, revisor, días hábiles, plazo y color (`Reglas.semaforo`). Se muestra en `panelControl.xhtml` como una pestaña o tabla nueva. | CP-38 |
| 3. Si se excede el plazo, alerta visual prioritaria en el dashboard. | Banda roja arriba del panel con el número de revisiones vencidas. Además, `Sla.revisarVencimientos()` con `@Schedule(dayOfWeek = "Mon-Fri", hour = "8")` notifica al administrador y al revisor el primer día en que se excede (cuando `diasHabiles == plazo + 1`), para no repetir avisos. | CP-39 |

- Casos: CP-38 tres anteproyectos con `fecha_envio` ajustada por SQL a 2, 8 y 13 días hábiles muestran verde, amarillo y rojo; CP-39 aparece la banda roja; CP-40 un anteproyecto aprobado ya no aparece.
- **Para explicarlo:** "El problema real era que los estudiantes esperaban hasta un mes. El sistema cuenta días hábiles desde el envío y pinta el semáforo; si se pasa del plazo, el administrador lo ve en rojo en su panel y recibe un aviso."

### HU-12 Bandeja del asesor (Asesor), Eric, 1 pt

Documento: Tabla 12; decisión P4.

| Criterio | Implementación | Prueba |
|---|---|---|
| 1. Bandeja con los reportes preliminares de sus estudiantes asignados como asesor (HU-19). | `Anteproyectos.getReportesDeAsesor(Docente)`: última versión `APROBADO` de cada estudiante con asignación `ASESOR` activa del docente. | CP-41 |
| 2. Visualizar y descargar el archivo. | Mismo mecanismo de descarga de la HU-10. | CP-41 |
| 3. Notificación interna al asesor cuando recibe uno nuevo. | La notifica la HU-19 al asignar al asesor (si el estudiante ya tiene versión aprobada) y la HU-10 al aprobar (si ya tenía asesor). | CP-42 |

- Vista `Vista/bandejaAsesor.xhtml`, rol DOCENTE. Los datos del Sprint 2 incluyen una asignación `ASESOR` para probarla antes de la HU-19.
- **Para explicarlo:** "El asesor ya no recibe el reporte en papel: le aparece en su bandeja con aviso. Es la versión aprobada del anteproyecto."

---

## 7. Fase 7. Sprint 3: trazabilidad y documentos preliminares

### HU-13 Control de versiones del proyecto (Administrador), Rodrigo, 3 pts

| Criterio | Implementación | Prueba |
|---|---|---|
| 1. Historial de cualquier cambio de nombre o alcance. | Ya se guarda desde la HU-01 (bloque A). `Proyectos.getHistorial(idProyecto)`. | CP-43 |
| 2. Propagar el cambio a todos los módulos y plantillas. | Todos los documentos toman el título de `proyecto.titulo` al generarse, nunca de una copia. Un documento emitido antes del último cambio de versión se marca "desactualizado" (comparando su `fechaEmision` con la `fechaCambio` de la última versión) y se ofrece "Regenerar". | CP-44 |
| 3. Consultar en detalle si el nombre actual difiere del original. | En el detalle del proyecto (banco, mis proyectos y panel): "Título original" cuando la versión 1 es distinta del actual, y un diálogo con el historial. | CP-43 |

- **Para explicarlo:** "Antes se emitían oficios con nombres viejos. Ahora cada cambio de título queda como versión y los documentos siempre leen el título vigente; si un oficio se emitió antes del cambio, el sistema avisa que hay que regenerarlo."

### HU-14 Oficio de revisión por proyecto (Administrador), Rodrigo, 5 pts

Regla R1.

| Criterio | Implementación | Prueba |
|---|---|---|
| 1. Extraer el nombre del proyecto y los datos del revisor asignado. | EJB `Oficios.generarOficioRevision(idProyecto)`: exige asignación `REVISOR_PRELIMINAR` activa (HU-08). | CP-45, CP-46 |
| 2. Enlistar a todos los estudiantes del proyecto en un mismo formato. | Tabla con número de control y nombre de cada estudiante con reserva `CONFIRMADA`. | CP-45 |
| 3. Folio consecutivo. | `Documentos.siguienteFolio(DOC_OFICIO_REVISION, año)`; `documento` con `id_proyecto`. | CP-45, JUnit `folio` |

- Vista: página `Vista/documentos.xhtml` (rol ADMINISTRADOR) con la lista de proyectos listos, botón "Generar" y descarga. La comparten la HU-14, la HU-18, la HU-20 y la HU-21 (una pestaña por HU, para no chocar).
- Casos: CP-45 oficio con dos estudiantes y folio `OR-AAAA-0001`, el segundo sale `0002`; CP-46 proyecto sin revisor (rechazo).
- **Para explicarlo:** "Por la regla R1, el oficio de revisión es uno por proyecto y lista a todos sus integrantes. El folio es consecutivo por tipo de documento y año."

### HU-15 Anexo de aceptación por estudiante (Revisor preliminar), Eric, 3 pts

Regla R1. Decisión P2.

| Criterio | Implementación | Prueba |
|---|---|---|
| 1. Un PDF individual por estudiante aunque compartan proyecto. | `Oficios.generarAnexo(idEstudiante, Docente)`: exige que la última versión de su anteproyecto esté `APROBADO` y que el docente sea su revisor preliminar. Documento con `id_estudiante`. | CP-47 |
| 2. Rellenar datos del estudiante y del revisor que aprueba. | Plantilla con nombre, número de control, proyecto, revisor y fecha de aprobación. | CP-47 |
| 3. Enviar el anexo a la bandeja de la Jefa de Proyectos. | `enviarAnexo(idDocumento)`: estatus `ENVIADO` y notificación al `ADMINISTRADOR`. La Jefa lo ve en su bandeja y lo **acepta** (`aceptarAnexo`): estatus `LISTO_PARA_FIRMA` y `reserva.fecha_autorizacion = hoy`. Esa fecha dispara la HU-16. | CP-48 |

- Casos: CP-47 dos estudiantes del mismo proyecto generan dos anexos; CP-48 la Jefa acepta y la reserva queda con fecha de autorización; CP-49 anexo de un estudiante sin aprobación (rechazo).
- **Para explicarlo:** "El anexo es individual (regla R1). Cuando la Jefa lo acepta, esa es la fecha real de autorización que usa el recálculo de la HU-16."

---

## 8. Fase 8. Sprint 4: fechas, solicitud y firmas

### HU-16 Recálculo de fechas (Coordinador), Fernando, 5 pts

Regla R3. Decisiones P1 y P2.

| Criterio | Implementación | Prueba |
|---|---|---|
| 1. Comparar la fecha oficial de inicio con la de aprobación. | `Periodos.calcularFechasResidencia(Reserva)` con `Reglas.fechasResidencia(inicioOficial, finOficial, fechaAutorizacion, duracionMinimaMeses)`. Se ejecuta al aceptar el anexo (HU-15). | JUnit, CP-50 |
| 2. Si la aprobación es posterior, esa fecha es el nuevo inicio. | Regla R3. | CP-50 |
| 3. Reflejar el cambio en los reportes de la coordinación. | Vista `Vista/fechasResidencia.xhtml` (rol COORDINADOR): estudiantes con inicio, fin y una marca "Recalculada". | CP-50 |
| 4. Ajustar el fin para conservar 4 meses y guardar ambas en la reserva confirmada. | `fecha_inicio_residencia` y `fecha_fin_residencia` en la reserva `CONFIRMADA` (el `CHECK` solo lo permite en confirmadas). | CP-51 |

- Casos: CP-50 periodo que inicia el 17 de agosto y autorización el 24: inicio 24 de agosto; CP-51 el fin oficial deja menos de 4 meses y se ajusta; CP-52 autorización anterior al inicio oficial: se conserva el inicio oficial.
- **Para explicarlo:** "Es la regla R3 de la entrevista: si el proyecto se autoriza tarde, el estudiante no puede empezar antes de esa fecha, y el fin se recorre para cumplir los cuatro meses del numeral 12.4.1.2."

### HU-17 Solicitud final (Estudiante), Eric, 3 pts

| Criterio | Implementación | Prueba |
|---|---|---|
| 1. El PDF imprime las fechas validadas en la HU-16. | `Oficios.generarSolicitud(Estudiante)`: exige `fecha_inicio_residencia` registrada. Documento `SOLICITUD` con `id_estudiante`. | CP-53 |
| 2. Botón "Enviar a Jefa de Proyectos", estatus "Enviado". | `enviarSolicitud(idDocumento)`: `ENVIADO` y notificación al `ADMINISTRADOR`. | CP-54 |
| 3. Bloqueada para edición tras el envío. | Con estatus distinto de `GENERADO`, no se puede regenerar ni reenviar (rechazo en el EJB, botón oculto en la vista). | CP-55 |

- Vista `Vista/miSolicitud.xhtml` (rol ESTUDIANTE), con enlace desde `miAnteproyecto.xhtml`.
- **Para explicarlo:** "La solicitud ya no se llena a mano: sale con las fechas recalculadas y, una vez enviada, el estudiante no puede cambiarla."

### HU-18 Firmas y entrega (Administrador), Manuel, 5 pts

| Criterio | Implementación | Prueba |
|---|---|---|
| 1. Marcar varias solicitudes como "Firmadas y selladas". | Tabla con selección múltiple (`selectionMode="multiple"`) de solicitudes `LISTO_PARA_FIRMA` o `ENVIADO`; `Documentos.marcarFirmadas(List<Long>)`. | CP-56 |
| 2. Avisar al estudiante que puede recoger el documento. | Notificación a cada estudiante. | CP-56 |
| 3. Listado de documentos pendientes de recoger. | Lista de `FIRMADO_Y_SELLADO`; botón "Entregado" (`ENTREGADO`). | CP-57 |

- Vista: pestaña "Firmas" en `Vista/documentos.xhtml`.
- Corregir en el documento la Tabla 18, que dice "Número: HU-10".
- **Para explicarlo:** "Así se evitan las filas: el estudiante recibe el aviso cuando su solicitud está firmada y sellada, y la oficina lleva el control de qué falta entregar."

---

## 9. Fase 9. Sprint 5: balanceo y oficios definitivos

### HU-19 Balanceo de carga docente (Administrador), Fernando, 7 pts

Regla R4. Decisión P5. Clase `BalanceadorCarga` del documento («control», «service», «transient»).

| Criterio | Implementación | Prueba |
|---|---|---|
| 1. Contabilizar la carga activa de cada docente en el periodo actual. | `AsignacionDocenteFacade.cargasDefinitivas(PeriodoResidencia)`: conteo de asignaciones activas `ASESOR` y `REVISOR` por docente (incluye a los docentes con cero). | CP-58 |
| 2. Proponer priorizando a los de menor carga. | EJB `BalanceadorCarga.proponer()`: para cada estudiante confirmado sin asesor propone un docente con `Reglas.docenteMenorCarga`, sumando la carga de lo ya propuesto en la misma corrida; igual para cada proyecto sin revisor. | JUnit, CP-58 |
| 3. El administrador puede cambiar la propuesta antes de confirmar. | Vista `Vista/balanceo.xhtml` con la propuesta editable (`p:selectOneMenu` por fila) y "Confirmar"; `confirmar(List<Propuesta>)` crea las asignaciones y notifica a docentes y estudiantes (y al asesor, su bandeja de la HU-12). | CP-59 |

- Respetar el arco exclusivo: `ASESOR` por estudiante (`id_proyecto` nulo); `REVISOR` por proyecto (`id_estudiante` nulo, sin plazo SLA).
- Casos: CP-58 con cargas 0, 1 y 2 propone al de 0 y reparte en orden; CP-59 cambiar una propuesta y confirmar.
- **Para explicarlo:** "La Jefa reparte uno a uno sin importar quién revisó antes (R4). El sistema propone al docente con menos carga y el administrador puede cambiarlo antes de confirmar."

### HU-20 Oficios de asesor por estudiante (Administrador), Rodrigo, 3 pts

Regla R2.

| Criterio | Implementación | Prueba |
|---|---|---|
| 1. Un oficio por estudiante aunque compartan proyecto. | `Oficios.generarOficiosAsesor()`: uno por cada asignación `ASESOR` activa sin oficio vigente. | CP-60 |
| 2. Nombre del docente, del alumno y título oficial validado. | Título desde `proyecto.titulo` (HU-13). | CP-60 |
| 3. Descargar o imprimir por lotes. | Un solo PDF que une todos los oficios seleccionados (`PdfCopy` de OpenPDF). | CP-61 |

### HU-21 Oficio de revisor por proyecto (Administrador), Rodrigo, 3 pts

Regla R2.

| Criterio | Implementación | Prueba |
|---|---|---|
| 1. Agrupar a todos los números de control del proyecto en un documento. | `Oficios.generarOficioRevisor(idProyecto)`: exige asignación `REVISOR` activa. | CP-62 |
| 2. Lista clara de los integrantes bajo el revisor. | Tabla de número de control y nombre. | CP-62 |
| 3. Formato para Control Escolar. | Plantilla con los campos que pida Control Escolar (confirmar el formato con la Jefa; mientras tanto, el de la `PlantillaOficio`). | CP-62 |

- **Para explicarlo (HU-20 y HU-21):** "En la asignación definitiva la regla R2 invierte la del Sprint 3: el oficio de asesor es individual y el de revisor agrupa al proyecto."

---

## 10. Fase 10. Cierre

1. **Pruebas completas:** `ReglasTest` y todos los CP en una base recién cargada; completar `setup/casos_de_prueba.md` con resultados y capturas (reporte de la competencia 5).
2. **Documento `PROYECTO_SITRE`:**
   - Secuencias, layouts y nodos del diagrama de integración para las HU-11 a HU-21 (hoy solo existen hasta la HU-10).
   - Sección 3.6 y nota en 3.8.6 según la decisión P7.
   - Programadores responsables en las Tablas 11 a 21 según la sección 4.
   - Tabla 62 (correspondencia diseño e implementación) con las páginas, beans y EJB nuevos.
   - Tabla 18 ("Número: HU-10" debe decir HU-18).
3. **Despliegue** en un servidor accesible (decisión P8), con el README actualizado.
4. Etiqueta en git por entrega (`c5-entrega`).

---

## 11. Resumen de trazabilidad

| HU | Sprint | Responsable | Regla | EJB principal | Página | Casos |
|---|---|---|---|---|---|---|
| HU-01 | 1 | Rodrigo | C7 | `Proyectos` | `misProyectos.xhtml` | CP-01 a CP-03 |
| HU-02 | 1 | Rodrigo | | `Proyectos` | `proyectos.xhtml` | CP-04, CP-05 |
| HU-03 | 1 | Manuel | R5, C1 | `Reservas` | `proyectos.xhtml`, `miReserva.xhtml` | CP-06 a CP-10, CP-12 |
| HU-04 | 1 | Manuel | C1 | `Reservas` | `miReserva.xhtml` | CP-11, CP-15 |
| HU-05 | 1 | Manuel | | `Reservas`, `Proyectos` | `panelControl.xhtml` | CP-13, CP-14, CP-16 a CP-18 |
| HU-06 | 2 | Fernando | 12.4.4.5 | `Estudiantes` | `elegibilidad.xhtml` | CP-19 a CP-22 |
| HU-07 | 2 | Fernando | 12.4.1.2 | `Periodos` | `periodo.xhtml` | CP-23 a CP-26 |
| HU-08 | 2 | Fernando | R1 | `Asignaciones` | `asignarRevisor.xhtml` | CP-27 a CP-29 |
| HU-09 | 2 | Eric | | `Anteproyectos` | `miAnteproyecto.xhtml` | CP-30 a CP-33 |
| HU-10 | 2 | Eric | | `Anteproyectos` | `revisionAnteproyectos.xhtml` | CP-34 a CP-37 |
| HU-11 | 2 | Eric | P3 | `Sla` | `panelControl.xhtml` | CP-38 a CP-40 |
| HU-12 | 2 | Eric | P4 | `Anteproyectos` | `bandejaAsesor.xhtml` | CP-41, CP-42 |
| HU-13 | 3 | Rodrigo | | `Proyectos` | detalle del proyecto | CP-43, CP-44 |
| HU-14 | 3 | Rodrigo | R1 | `Oficios`, `Documentos` | `documentos.xhtml` | CP-45, CP-46 |
| HU-15 | 3 | Eric | R1, P2 | `Oficios`, `Documentos` | `revisionAnteproyectos.xhtml`, bandeja de la Jefa | CP-47 a CP-49 |
| HU-16 | 4 | Fernando | R3 | `Periodos` | `fechasResidencia.xhtml` | CP-50 a CP-52 |
| HU-17 | 4 | Eric | R3 | `Oficios`, `Documentos` | `miSolicitud.xhtml` | CP-53 a CP-55 |
| HU-18 | 4 | Manuel | | `Documentos` | `documentos.xhtml` | CP-56, CP-57 |
| HU-19 | 5 | Fernando | R4, P5 | `BalanceadorCarga` | `balanceo.xhtml` | CP-58, CP-59 |
| HU-20 | 5 | Rodrigo | R2 | `Oficios` | `documentos.xhtml` | CP-60, CP-61 |
| HU-21 | 5 | Rodrigo | R2 | `Oficios` | `documentos.xhtml` | CP-62 |
