# Casos de prueba manuales (entrega C4)

Los pasos y resultados esperados reflejan las validaciones de negocio del Sprint 1 y la Decisión P2 (la reserva confirmada en HU-04 no registra `fecha_autorizacion` hasta la aceptación del anexo en HU-15).

| CP | HU | Criterio que comprueba | Usuario | Pasos | Resultado esperado | Resultado obtenido | Captura |
|---|---|---|---|---|---|---|---|
| CP-01 | HU-01 | Registrar un proyecto nuevo | empresa1@sitre.test | Entrar como empresa1 y registrar un proyecto con cupos = 3 | Mensaje de confirmación y el proyecto aparece en su tabla | Aprobado | capturas/CP-01_registrar_proyecto.png |
| CP-02 | HU-01 | Validar cupos fuera del rango permitido | empresa1@sitre.test | Como empresa1, intentar registrar con cupos = 0 o el correo vacío | Rechaza y muestra el motivo | Aprobado | capturas/CP-02_rechazo_cupos_cero.png |
| CP-03 | HU-01 | Modificar un proyecto existente | empresa1@sitre.test | Como empresa1, editar el proyecto nuevo y cambiar el título | Se actualiza | Aprobado | capturas/CP-03_modificar_proyecto.png |
| CP-04 | HU-02 | Consultar el banco con filtros, orden y paginación | estudiante1@sitre.test | Como estudiante1, entrar al banco | Aparece el proyecto nuevo y funcionan filtros, orden y paginación | Aprobado | capturas/CP-04_banco_filtros.png |
| CP-05 | HU-02 | Ver el detalle de un proyecto | estudiante1@sitre.test | Como estudiante1, abrir "Ver detalle" | Muestra el detalle completo | Aprobado | capturas/CP-05_detalle_proyecto.png |
| CP-06 | HU-03 | Reservar un proyecto | estudiante1@sitre.test | Entrar al banco de proyectos, seleccionar un proyecto disponible y hacer clic en "Reservar" | Reserva en estatus ACTIVA, con folio, fecha de reserva y vencimiento a 3 días | Aprobado | capturas/CP-06_reserva_activa.png |
| CP-07 | HU-03 | Rechazar una segunda reserva | estudiante1@sitre.test | Con una reserva ACTIVA o CONFIRMADA vigente, abrir el detalle de otro proyecto con cupo en el banco | El detalle no muestra el botón Reservar. Si la petición se fuerza, el EJB la rechaza con el mensaje "Ya tienes una reserva activa o confirmada. No puedes reservar otro proyecto." | Aprobado | capturas/CP-07a_rechazo_ejb.png, capturas/CP-07b_detalle_sin_boton.png |
| CP-08 | HU-03 | Estudiante no elegible sin opción de reservar | estudiante2@sitre.test | Entrar al banco de proyectos con un estudiante en estatus PENDIENTE | Un estudiante con elegibilidad PENDIENTE no tiene la opción de reservar | Aprobado | capturas/CP-08_sin_boton_reservar_pendiente.png |
| CP-09 | HU-03 | Cancelar una reserva y liberar el cupo | estudiante1@sitre.test | En "Mi reserva", hacer clic en "Cancelar reserva" y confirmar el aviso | Mensaje de reserva cancelada y pantalla sin reserva vigente; el cupo regresa al proyecto | Aprobado | capturas/CP-09_reserva_cancelada.png |
| CP-10 | HU-03 | Vencimiento automático de una reserva | sistema | Una reserva ACTIVA cuya fecha de vencimiento ya pasó | Es marcada como VENCIDA por el temporizador del sistema (cada 15 minutos), que libera el cupo y notifica a los interesados | Aprobado | capturas/CP-10_reserva_vencida.png |
| CP-11 | HU-04 | Confirmar la reserva sin fecha de autorización (Decisión P2) | estudiante1@sitre.test | En "Mi reserva", hacer clic en "Confirmar reserva" y aceptar en el diálogo de verificación | Reserva CONFIRMADA: sin vencimiento, sin botones para cancelar ni confirmar y sin `fecha_autorizacion` (`NULL` en BD hasta HU-15) | Aprobado | capturas/CP-11a_reserva_confirmada_p2.png, capturas/CP-11b_bd_sin_fecha_autorizacion.png |
| CP-12 | HU-03 | Notificaciones por cambio de estatus | estudiante1 y coordinación | Abrir la sección "Notificaciones" con estudiante1 y con coordinacion@sitre.test tras reservar, cancelar y confirmar | Notificaciones internas del estudiante y de la coordinación por cada cambio de estatus de reserva | Aprobado | capturas/CP-12a_notificaciones_estudiante.png, capturas/CP-12b_notificaciones_coordinacion.png |
| CP-13 | HU-05 | Panel de control con estadísticas | admin@sitre.test | Entrar como administrador a "Panel de control" | Panel de control con contadores de proyectos disponibles, reservados, sin cupo y retirados, y las tablas de proyectos y reservas | Aprobado | capturas/CP-13_panel_control_estadisticas.png |
| CP-14 | HU-05 | Liberar una reserva confirmada | admin@sitre.test | En "Panel de control", hacer clic en "Liberar" sobre una reserva CONFIRMADA y confirmar en el diálogo | Mensaje de reserva liberada correctamente y el cupo regresa al proyecto | Aprobado | capturas/CP-14_liberar_reserva_confirmada.png |
| CP-15 | HU-04 | Confirmar y pasar el proyecto a TOMADO | estudiante1 y admin@sitre.test | Reservar un proyecto con 1 solo cupo disponible, confirmar la reserva y revisar el panel de control | En el panel de control, al confirmarse la reserva del único cupo, el proyecto pasa a TOMADO con 0 cupos disponibles | Aprobado | capturas/CP-15a_mi_reserva_activa.png, capturas/CP-15b_confirmar_dialog.png, capturas/CP-15c_reserva_confirmada.png, capturas/CP-15d_panel_proyecto_tomado.png |
| CP-16 | HU-05 | Reasignar una reserva a otro proyecto | admin@sitre.test | En "Panel de control", hacer clic en "Reasignar", seleccionar un proyecto destino con cupo y confirmar | Mensaje de reserva reasignada correctamente (conservando `fecha_autorizacion` en `NULL`); se generan las notificaciones asociadas | Aprobado | capturas/CP-16_reasignar_reserva.png |
| CP-17 | HU-05 | Cancelar una reserva activa | admin@sitre.test | En "Panel de control", hacer clic en "Cancelar" sobre una reserva en estatus ACTIVA y confirmar | El cupo se libera y se notifica al estudiante, a la coordinación y a la organización | Aprobado | capturas/CP-17_cancelar_reserva_admin.png |
| CP-18 | HU-05 | Retirar un proyecto del banco | admin@sitre.test | En "Panel de control", hacer clic en "Retirar" sobre un proyecto y confirmar el diálogo | Las reservas activas se cancelan y las confirmadas se conservan; mensaje de proyecto retirado correctamente y contadores del panel actualizados | Aprobado | capturas/CP-18_retirar_proyecto.png |

## Resumen de JUnit

Ejecutadas en NetBeans (`SitreApp-ejb > Test`) y mediante `setup/build-headless.sh --test`:

| Clase | Ejecutadas | Aprobadas | Fallos | Errores |
|---|---|---|---|---|
| `logica_negocio.ReglasTest` | 9 | 9 | 0 | 0 |
