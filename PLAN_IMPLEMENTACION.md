# Plan de implementación SITRE: HU-01 a HU-10

Lee primero `CLAUDE.md`. Este plan se ejecuta por fases y en orden. Al terminar cada HU, detente y pide al usuario que haga Clean and Build, Deploy y pruebe en el navegador antes de continuar.

---

## Fase 0. Preparación y verificación (sin escribir funcionalidad)

1. Si el proyecto no tiene git, propón `git init` y un primer commit "Estado inicial: HU-02 funcionando" para poder revertir cambios.
2. Consulta en PostgreSQL (comandos en `CLAUDE.md`):
   - Los valores reales de todos los enumerados.
   - Cómo están guardadas las contraseñas en `usuario.contrasena_hash` (texto plano, SHA-256 en hexadecimal, otro).
   - Qué datos de prueba existen: usuarios por rol, periodo vigente, proyectos, estudiantes y sus créditos.
3. Reporta al usuario lo encontrado en una tabla y **espera su confirmación** antes de seguir.
4. Crea `logica_negocio/Constantes.java` (clase `final` con constantes `String` públicas) con los valores confirmados de los enumerados y estas reglas:
   - `DIAS_VIGENCIA_RESERVA = 3` (días que dura una reserva activa antes de vencer).
   - `PLAZO_SLA_DIAS = 10` (días hábiles del revisor preliminar; se guarda en `plazo_sla`).
   - `CANAL_INTERNO` = el valor del enumerado Canal que corresponda a alerta interna.
5. Crea `logica_negocio/ReglaNegocioException.java` (`extends Exception`, anotada con `@javax.ejb.ApplicationException(rollback = true)`). Los EJB la lanzan cuando una regla no se cumple y el bean CDI muestra su mensaje.

### Defectos encontrados en el código actual (corregir en la Fase 1)

| Archivo | Problema | Corrección |
|---|---|---|
| `Plantillas/plantilla.xhtml` | Al final del `h:body` hay un `h:form` con el botón "Banco de proyectos" que aparece en todas las páginas | Quitarlo; el menú va en la zona `top` |
| `Vista/login.xhtml` | Define `ui:define name="content"`, pero la plantilla inserta `contenido`, así que el formulario nunca se muestra; además dice "SISTEMA DE TUTORIAS" y los campos no están ligados a ningún bean | Rehacerlo en la Fase 1 |
| `Vista/proyectos.xhtml` | No usa la plantilla | Convertirlo a `ui:composition` sobre la plantilla |
| `Vista/banco.xhtml` | Datos fijos de ejemplo | Eliminarlo; el banco real es `proyectos.xhtml` |
| `index.xhtml` | Botón duplicado y texto genérico | Convertirlo en inicio por rol |
| `admon/AdmProyectos.java` | `@SessionScoped` con carga en `@PostConstruct`: después de registrar un proyecto (HU-01) la lista no se actualiza | Cambiar a `@ViewScoped` |
| `admon/ProbarConexionServlet.java` | Servlet temporal de prueba | Eliminarlo al final de la Fase 1, cuando el login funcione |

---

## Fase 1. Sesión, roles, plantilla y notificaciones (base para todas las HU)

### EJB (`logica_negocio`)
- `Usuarios`: `autenticar(String correo, String contrasena)` devuelve el `Usuario` o lanza `ReglaNegocioException("Correo o contraseña incorrectos")`. Compara la contraseña con el mismo formato que encontraste en la Fase 0 (si es SHA-256, usa `java.security.MessageDigest`; sin librerías externas). También: `getEstudiante(Long)`, `getDocente(Long)`, `getOrganizacion(Long)`, `getUsuariosPorRol(String)`.
- `Notificaciones`: `notificar(Usuario destino, String mensaje)` crea una `Notificacion` con canal interno, `leida = false` y la fecha actual; `notificarRol(String rol, String mensaje)`; `getNoLeidas(Usuario)`, `getTodas(Usuario)`, `marcarLeida(Long id)`. Los demás EJB la inyectan con `@EJB` para avisar cambios de estatus.

### Fachadas (`acceso_datos`): métodos nuevos
- `UsuarioFacade.buscarPorCorreo(String)`, `UsuarioFacade.buscarPorRol(String)`.
- `NotificacionFacade.buscarPorUsuario(Usuario, Boolean soloNoLeidas)` ordenado por fecha descendente.

### Beans CDI (`admon`)
- `AdmSesion` (`@Named("admSesion") @SessionScoped`): `correo`, `contrasena`, `usuario`, `rol`; métodos `iniciarSesion()` (redirige a `/index?faces-redirect=true`), `cerrarSesion()` (invalida la sesión y redirige al login), `esRol(String)`, `getNombreMostrado()`, `verificarRol(String... roles)` para usar en `f:viewAction` y redirigir al inicio si no corresponde.
- `AdmNotificaciones` (`@ViewScoped`): lista de notificaciones del usuario en sesión y acción para marcarlas como leídas.

### Seguridad
- `admon/FiltroAcceso.java` (`@WebFilter("/faces/*")`): si no hay usuario en `AdmSesion`, redirige a `/faces/Vista/login.xhtml`; deja pasar el login y los recursos (`/javax.faces.resource/`).
- Cada página de una HU declara su rol con `<f:metadata><f:viewAction action="#{admSesion.verificarRol('ESTUDIANTE')}"/></f:metadata>`.

### Vistas
- `Plantillas/plantilla.xhtml`: zona `top` con el logo, el menú según el rol (`rendered="#{admSesion.esRol('...')}"`), el nombre del usuario, un enlace a notificaciones con el número de no leídas y "Cerrar sesión". Agrega `<p:growl id="mensajes" showDetail="true"/>` dentro de la zona de contenido para los mensajes.
- `Vista/login.xhtml`: formulario con `p:inputText`, `p:password` y `p:commandButton` ligados a `admSesion`; título "SITRE - Iniciar sesión".
- `index.xhtml`: inicio con tarjetas de acceso rápido según el rol.
- `Vista/notificaciones.xhtml`: tabla de notificaciones del usuario.
- `web.xml`: el archivo de bienvenida sigue siendo `faces/Vista/login.xhtml`. Agrega `<multipart-config/>` al `Faces Servlet` (lo necesita `p:fileUpload` en la HU-09).

### Menú por rol

| Rol | Opciones |
|---|---|
| ORGANIZACION | Mis proyectos (HU-01) |
| ESTUDIANTE | Banco de proyectos (HU-02), Mi reserva (HU-03, HU-04), Mi anteproyecto (HU-09) |
| ADMINISTRADOR | Panel de control (HU-05), Asignar revisor preliminar (HU-08) |
| COORDINADOR | Validar elegibilidad (HU-06), Periodo de residencia (HU-07) |
| DOCENTE | Revisión de anteproyectos (HU-10) |

### Datos de prueba
Crea `setup/sitre_datos_prueba_c4.sql` (sin borrar el script original) que agregue, solo si no existen, un usuario por rol con contraseña conocida (en el formato de la Fase 0), al menos tres estudiantes (uno con créditos suficientes, otro sin ellos, otro pendiente), dos docentes y un periodo vigente. Muestra al usuario las credenciales de prueba al final.

---

## Fase 2. Sprint 1

### HU-01 Registrar y modificar proyecto (Organización) - Rodrigo
- EJB `Proyectos`: `getProyectosDeOrganizacion(Organizacion)`, `registrar(Proyecto, Organizacion)`, `modificar(Proyecto)`.
- Reglas: título, descripción, objetivos, perfil, área, asesor externo y correo obligatorios; `cuposTotales > 0`. Al registrar: `cuposDisponibles = cuposTotales`, `estado = DISPONIBLE`, `fechaRegistro = ahora`. Al modificar los cupos totales, recalcula los disponibles restando los ocupados (reservas activas y confirmadas); si quedarían negativos, lanza `ReglaNegocioException`. Una organización solo modifica sus propios proyectos.
- Bean: `AdmMisProyectos` (`@ViewScoped`).
- Vista: `Vista/misProyectos.xhtml` con tabla de sus proyectos, botón "Nuevo proyecto" y edición en un `p:dialog` con validaciones (`required`, `f:validateLongRange minimum="1"` en cupos, `f:validateRegex` en el correo). Mensaje de confirmación al guardar.

### HU-02 Consultar banco de proyectos (Estudiante) - Rodrigo (ya funciona; ajustar)
- EJB `Proyectos.getProyectosVigentes()`: solo proyectos `DISPONIBLE` y `RESERVADO` (no `TOMADO` ni `RETIRADO`), con consulta en `ProyectoFacade`.
- `AdmProyectos` pasa a `@ViewScoped` y carga los vigentes.
- `Vista/proyectos.xhtml`: sobre la plantilla; columnas resumidas (título, organización, área, perfil, cupos disponibles, estado) con filtros por título, organización y área, orden y paginación; botón "Ver detalle" que abre un `p:dialog` con todos los datos. Desde el detalle, si el estudiante puede reservar, botón "Reservar" que llama a `admReservas.reservar(proyecto)` (HU-03).

### HU-03 Reservar o cancelar proyecto (Estudiante) - Manuel
- EJB `Reservas`:
  - `reservar(Estudiante, Long idProyecto)`. Reglas: el estudiante debe tener elegibilidad aprobada (valor confirmado en la Fase 0); sin otra reserva `ACTIVA` o `CONFIRMADA`; debe existir un periodo vigente; el proyecto debe tener `cuposDisponibles > 0` y no estar `RETIRADO`. Efecto: crea la `Reserva` (`ACTIVA`, `fechaReserva = ahora`, `fechaVencimiento = ahora + DIAS_VIGENCIA_RESERVA`, periodo vigente), resta un cupo disponible y, si llega a 0, pone el proyecto en `RESERVADO`. Lee el proyecto con bloqueo (`ProyectoFacade.buscarParaActualizar(id)` con `LockModeType.PESSIMISTIC_WRITE`) para que dos estudiantes no tomen el último cupo a la vez.
  - `cancelar(Long idReserva, Usuario quien)`: solo reservas `ACTIVA`; pasa a `CANCELADA`, devuelve el cupo y, si el proyecto estaba `RESERVADO`, vuelve a `DISPONIBLE`.
  - `vencerReservas()` con `@Schedule(hour = "*", minute = "*/15", persistent = false)`: las `ACTIVA` con `fechaVencimiento` pasada pasan a `VENCIDA` y liberan su cupo. Llámalo también al cargar "Mi reserva".
  - `getReservaVigente(Estudiante)`: la `ACTIVA` o `CONFIRMADA` del estudiante.
  - En cada cambio de estatus, notifica al estudiante, a los usuarios COORDINADOR y a la organización dueña del proyecto.
- Fachada `ReservaFacade`: `buscarVigentePorEstudiante`, `buscarActivasVencidas`, `buscarPorProyecto`, `contarOcupadas(Proyecto)`.
- Bean: `AdmReservas` (`@ViewScoped`).
- Vista: `Vista/miReserva.xhtml`: datos de la reserva vigente, días restantes, botón "Cancelar reserva" con `p:confirmDialog`; si no hay reserva, enlace al banco.

### HU-04 Confirmar elección definitiva (Estudiante) - Manuel
- EJB `Reservas.confirmar(Long idReserva, Estudiante)`: solo la reserva `ACTIVA` y no vencida del propio estudiante; pasa a `CONFIRMADA` con `fechaAutorizacion = ahora`. El cupo ya estaba apartado, así que no se resta otra vez. Si el proyecto ya no tiene cupos disponibles ni otras reservas `ACTIVA`, pasa a `TOMADO`. Después de confirmar, `reservar` y `cancelar` quedan bloqueados para ese estudiante. Notifica a los mismos interesados que la HU-03.
- Vista: en `Vista/miReserva.xhtml`, botón "Confirmar elección" con `p:confirmDialog` que advierte que la decisión es definitiva.

### HU-05 Panel de control (Administrador) - Manuel
- EJB `Proyectos`: `getTodos()` con el conteo de reservas por estatus, `retirar(Long idProyecto)` (pasa a `RETIRADO`, cancela sus reservas `ACTIVA` y notifica a los estudiantes afectados).
- EJB `Reservas`: `getPorProyecto(Proyecto)`, `cancelarPorAdministrador(Long idReserva)`, `liberarConfirmada(Long idReserva)` (una `CONFIRMADA` pasa a `CANCELADA`, devuelve el cupo y el proyecto vuelve a `DISPONIBLE`).
- Bean: `AdmPanelControl` (`@ViewScoped`).
- Vista: `Vista/panelControl.xhtml`: indicadores (proyectos por estado, reservas activas, confirmadas y vencidas), tabla de proyectos con `p:rowExpansion` que muestra sus reservas, y acciones "Retirar proyecto", "Cancelar reserva" y "Liberar cupo", todas con confirmación.

---

## Fase 3. Sprint 2

### HU-06 Validar elegibilidad (Coordinador) - Fernando
- EJB `Estudiantes`:
  - `getEstudiantes(String filtroEstatus)`.
  - `validarElegibilidad(Long idEstudiante)`: compara `porcentajeCreditos` con `porcentajeCreditosMinimo` del periodo vigente; asigna el estatus de aprobado o no elegible (valores de la Fase 0). Si no cumple, notifica al estudiante y a los usuarios ADMINISTRADOR (Jefa de Proyectos de Vinculación). Si no hay periodo vigente, lanza `ReglaNegocioException`.
  - `validarTodos()`: aplica la validación a todos los pendientes y devuelve cuántos quedaron aprobados y cuántos no.
- Capa anticorrupción: los créditos se leen de la tabla local `estudiante`. Deja una interfaz `logica_negocio.FuenteCreditos` con la implementación `FuenteCreditosLocal`, para sustituirla por la API de control escolar en el futuro, y documéntalo en un comentario.
- Bean: `AdmElegibilidad` (`@ViewScoped`).
- Vista: `Vista/elegibilidad.xhtml`: tabla de estudiantes (número de control, nombre, porcentaje de créditos, mínimo requerido, estatus con color), filtro por estatus, botón "Validar" por fila y "Validar pendientes".

### HU-07 Asignar fechas del periodo (Coordinador) - Fernando
- EJB `Periodos`:
  - `getPeriodos()`, `getVigente()`.
  - `asignarFechas(Long idPeriodo, Date inicio, Date fin)`. Reglas: `fin` estrictamente posterior a `inicio`; la duración en meses entre `duracionMinimaMeses` y `duracionMaximaMeses` del periodo (4 a 6, TecNM numeral 12.4.1.2), calculada con `java.time` (`ChronoUnit.MONTHS` sobre `LocalDate`, contando un mes incompleto como no cumplido). Si no cumple, lanza `ReglaNegocioException` con el motivo exacto. Si cumple, guarda las fechas oficiales, marca ese periodo como `vigente` (y los demás como no vigentes) y notifica a los usuarios ADMINISTRADOR.
- Bean: `AdmPeriodos` (`@ViewScoped`).
- Vista: `Vista/periodo.xhtml`: selección del ciclo escolar en `p:selectOneMenu`, dos `p:datePicker` (inicio y fin), duración calculada en vivo, botón "Guardar" y mensaje con el motivo cuando se rechaza.
- Fuera de alcance: las ventanas de tolerancia (regla pendiente de definir con la coordinadora; se verá en la HU-16).

### HU-08 Asignar revisor preliminar (Administrador) - Fernando
- EJB `Asignaciones`:
  - `getProyectosParaRevision()`: proyectos con al menos una reserva `CONFIRMADA` cuyo estudiante tiene elegibilidad aprobada, indicando si ya tienen revisor preliminar activo.
  - `getDocentes()`, con su número de asignaciones activas en el periodo vigente (dato para el futuro balanceo).
  - `asignarRevisorPreliminar(Long idProyecto, Long idDocente)`. Reglas: el proyecto debe cumplir la condición anterior y no tener ya una asignación `REVISOR_PRELIMINAR` activa en el periodo vigente. Crea la `AsignacionDocente` (`tipo = REVISOR_PRELIMINAR`, `fechaAsignacion = hoy`, `plazoSla = PLAZO_SLA_DIAS`, `activa = true`, periodo vigente, `idEstudiante = null` porque es por proyecto) y notifica al docente y a cada estudiante confirmado en el proyecto. El conteo del SLA no empieza aquí, sino cuando el estudiante envía su anteproyecto (HU-09).
  - `reasignar(Long idAsignacion, Long idDocenteNuevo)`: desactiva la anterior y crea una nueva, solo si aún no hay anteproyectos enviados.
- Fachada `AsignacionDocenteFacade`: `buscarActivaPorProyecto(Proyecto, String tipo, PeriodoResidencia)`, `buscarPorDocente(Docente, boolean soloActivas)`, `contarActivasPorDocente`.
- Bean: `AdmAsignaciones` (`@ViewScoped`).
- Vista: `Vista/asignarRevisor.xhtml`: tabla de proyectos con sus estudiantes confirmados y el revisor actual; `p:selectOneMenu` de docentes (mostrando su carga) y botón "Asignar".

### HU-09 Enviar anteproyecto (Estudiante) - Eric
- EJB `Anteproyectos`:
  - `getRevisorAsignado(Estudiante)`: a partir de su reserva `CONFIRMADA`, la asignación `REVISOR_PRELIMINAR` activa de su proyecto.
  - `enviar(Estudiante, String nombreArchivo, byte[] contenido)`. Reglas: debe tener revisor asignado; solo PDF o Word (`.pdf`, `.doc`, `.docx`) y máximo 10 MB; si ya tiene una versión `APROBADO`, no puede reenviar; si tiene una `ENVIADO` o `EN_REVISION`, debe esperar el dictamen; solo puede reenviar después de `CON_COMENTARIOS`. Guarda el archivo en la carpeta indicada por la propiedad `sitre.anteproyectos.dir` (valor por defecto `~/sitre/anteproyectos`; créala si no existe; ruta en `Constantes`) con nombre `<numeroControl>_v<version>.<ext>` y crea el `Anteproyecto` con `version` consecutiva, `estatus = ENVIADO`, `fechaEnvio = ahora` (inicio del SLA). Notifica al revisor.
  - `getHistorial(Estudiante)`: versiones con estatus, comentarios y fechas.
- Bean: `AdmAnteproyectos` (`@ViewScoped`).
- Vista: `Vista/miAnteproyecto.xhtml`: revisor asignado, estatus actual con color, `p:fileUpload` (modo `simple` o `advanced`, `allowTypes` y `sizeLimit`), tabla del historial con los comentarios del revisor. Si no hay revisor, mensaje que lo explica y el formulario deshabilitado.

### HU-10 Revisar anteproyecto (Revisor preliminar) - Eric
- EJB `Anteproyectos`:
  - `getPendientesDeRevisor(Docente)`: anteproyectos de sus asignaciones `REVISOR_PRELIMINAR` activas, la versión más reciente por estudiante.
  - `abrir(Long idAnteproyecto, Docente)`: solo si la asignación es suya; si estaba `ENVIADO`, pasa a `EN_REVISION`; devuelve el contenido del archivo.
  - `dictaminar(Long idAnteproyecto, Docente, String dictamen, String comentarios)`: `dictamen` es `APROBADO` o `CON_COMENTARIOS`; si es `CON_COMENTARIOS`, los comentarios son obligatorios. Guarda `fechaDictamen = ahora` y notifica al estudiante.
- Bean: `AdmRevision` (`@ViewScoped`).
- Vista: `Vista/revisionAnteproyectos.xhtml`: tabla con estudiante, proyecto, versión, fecha de envío, días transcurridos y estatus; botón "Descargar" (`p:fileDownload` con `DefaultStreamedContent.builder()`) y un `p:dialog` para el dictamen con `p:selectOneRadio` y `p:inputTextarea`.

---

## Fase 4. Cierre para la entrega C4

1. Elimina `ProbarConexionServlet.java` y `Vista/banco.xhtml`.
2. Revisa que ninguna página llame a un EJB directamente y que ningún bean contenga reglas de negocio.
3. Genera el script de la BD para la entrega:
   ```powershell
   pg_dump -U sitre_app -d sitre --schema-only --no-owner -f setup\DWEA-B-C4_SITRE_esquema.sql
   pg_dump -U sitre_app -d sitre --data-only --no-owner --inserts -f setup\DWEA-B-C4_SITRE_datos.sql
   ```
4. Entrega al usuario una lista de casos de prueba para las capturas del punto 5 del C4: por cada HU, al menos un caso exitoso y uno rechazado por regla de negocio, con el usuario de prueba que debe iniciar sesión y los pasos. Ejemplos: HU-03 con un estudiante no elegible (rechazo) y con uno elegible (éxito); HU-07 con un rango de 3 meses (rechazo) y uno de 5 meses (éxito); HU-09 sin revisor asignado (rechazo).
5. Resume en una tabla final: HU, archivos creados o modificados por capa y estado (probada o pendiente).
