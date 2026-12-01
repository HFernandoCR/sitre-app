# Casos de prueba manuales (entrega C4)

Los pasos y resultados esperados marcados como "pendiente" se completan a partir del PDF de la entrega C4.

| CP | HU | Criterio que comprueba | Usuario | Pasos | Resultado esperado | Resultado obtenido | Captura |
|---|---|---|---|---|---|---|---|
| CP-01 | HU-01 | Registrar un proyecto nuevo | empresa1@sitre.test | Entrar como empresa1 y registrar un proyecto con cupos = 3 | Mensaje de confirmación y el proyecto aparece en su tabla | Aprobado |  |
| CP-02 | HU-01 | Validar cupos fuera del rango permitido | empresa1@sitre.test | Como empresa1, intentar registrar con cupos = 0 o el correo vacío | Rechaza y muestra el motivo | Aprobado |  |
| CP-03 | HU-01 | Modificar un proyecto existente | empresa1@sitre.test | Como empresa1, editar el proyecto nuevo y cambiar el título | Se actualiza | Aprobado |  |
| CP-04 | HU-02 | Consultar el banco con filtros, orden y paginación | estudiante1@sitre.test | Como estudiante1, entrar al banco | Aparece el proyecto nuevo y funcionan filtros, orden y paginación | Aprobado |  |
| CP-05 | HU-02 | Ver el detalle de un proyecto | estudiante1@sitre.test | Como estudiante1, abrir "Ver detalle" | Muestra el detalle completo | Aprobado |  |
| CP-06 | HU-03 | Reservar un proyecto | estudiante1@sitre.test | pendiente: ver PDF de la entrega C4 | pendiente: ver PDF de la entrega C4 | Aprobado |  |
| CP-07 | HU-03 | Rechazar una segunda reserva | estudiante1@sitre.test | pendiente: ver PDF de la entrega C4 | pendiente: ver PDF de la entrega C4 | Aprobado |  |
| CP-08 | HU-03 | Estudiante no elegible sin opción de reservar | estudiante2@sitre.test | pendiente: ver PDF de la entrega C4 | pendiente: ver PDF de la entrega C4 | Aprobado | capturas/CP-08_sin_boton_reservar_pendiente.png |
| CP-09 | HU-03 | Cancelar una reserva y liberar el cupo | estudiante1@sitre.test | pendiente: ver PDF de la entrega C4 | pendiente: ver PDF de la entrega C4 | Aprobado |  |
| CP-10 | HU-03 | Vencimiento automático de una reserva | sistema | pendiente: ver PDF de la entrega C4 | pendiente: ver PDF de la entrega C4 | Captura pendiente |  |
| CP-11 | HU-04 | Confirmar la reserva con verificación | estudiante1@sitre.test | pendiente: ver PDF de la entrega C4 | pendiente: ver PDF de la entrega C4 | Aprobado |  |
| CP-12 | HU-03 | Notificaciones por cambio de estatus | estudiante1, coordinación y organización | pendiente: ver PDF de la entrega C4 | pendiente: ver PDF de la entrega C4 | Aprobado |  |
| CP-13 | HU-05 | Panel de control con estadísticas | administrador | pendiente: ver PDF de la entrega C4 | pendiente: ver PDF de la entrega C4 | Aprobado |  |
| CP-14 | HU-05 | Liberar una reserva confirmada | administrador | pendiente: ver PDF de la entrega C4 | pendiente: ver PDF de la entrega C4 | Aprobado |  |
| CP-15 | HU-04 | Confirmar y pasar el proyecto a TOMADO | estudiante1 y administrador | pendiente: ver PDF de la entrega C4 | pendiente: ver PDF de la entrega C4 | Aprobado | capturas/CP-15a_mi_reserva_activa.png, capturas/CP-15b_confirmar_dialog.png, capturas/CP-15c_reserva_confirmada.png, capturas/CP-15d_panel_proyecto_tomado.png |
| CP-16 | HU-05 | Reasignar una reserva a otro proyecto | administrador | pendiente: ver PDF de la entrega C4 | pendiente: ver PDF de la entrega C4 | Aprobado |  |
| CP-17 | HU-05 | Cancelar una reserva activa | administrador | pendiente: ver PDF de la entrega C4 | pendiente: ver PDF de la entrega C4 | Captura pendiente |  |
| CP-18 | HU-05 | Retirar un proyecto del banco | administrador | pendiente: ver PDF de la entrega C4 | pendiente: ver PDF de la entrega C4 | Aprobado |  |

## Resumen de JUnit

Ejecutadas con `PAYARA_HOME=~/servidores/payara5 setup/build-headless.sh --test`:

| Clase | Ejecutadas | Aprobadas | Fallos | Errores |
|---|---|---|---|---|
| `logica_negocio.ReglasTest` | 4 | 4 | 0 | 0 |
