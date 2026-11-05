# Tarea 75: Reescribir Pagos (módulo 10, primera parte, rama `ligero`)

## Objetivo
El módulo 10 (Pagos y Contratos) es el más grande, así que se parte en dos tareas: esta reescribe **Pagos** y la siguiente, **Contratos**. Se usa el "Patrón de pantalla" de `CLAUDE.md`. Las 3 pantallas de Pagos (lista de cargos, estado de cuenta y registrar pago) hacen lo mismo que antes y los XML no cambian.

## Qué cambia
| Archivo | Cambio |
|---|---|
| `modelo/pago/PagoRepository.kt` | Pasa a ser una clase (antes interfaz). Cargos en `LiveData`; `buscarPago`, `crearCargos` (todo o nada) y `registrarPago` normales (lanzan excepciones). Mismas reglas: monto mayor que 0, el cliente debe existir, no se paga dos veces un cargo, la fecha de pago no puede ser futura. Mismos datos de ejemplo (mensualidades de los contratos de ejemplo, la compra del pedido 1 y un servicio adicional vencido) |
| `modelo/pago/InMemoryPagoRepository.kt` | Se elimina |
| `modelo/AppModule.kt`, `modelo/contrato/InMemoryContratoRepository.kt` | Crear `PagoRepository(clienteRepository)`; quitar el nombre viejo |
| `vistamodelo/pago/` | `PagoViewModel`, `EstadoCuentaViewModel` y `PagoFormViewModel` reescritos, sin `UiState`, `Factory` ni constructor. `FilaPago` y `ContratoActivo` se quedan. El formulario ya no importa nada de `vista/` (quitaba `fechaPago` sin usarla) |
| `vista/pago/` | `PagoFragment`, `EstadoCuentaFragment` y `PagoFormFragment` sin `Factory`; llaman `mostrarEstadoCuenta(id)` y `prepararPago(clienteId, pagoId)`. `PagoTexto.kt` no cambia |

## Lo que se queda temporal
- `PagoRepository` conserva `observarPagos()` (`Flow`; Dashboard, Reportes y el detalle del cliente) y `agregarCargos(...)` (`suspend`, devuelve `Result`; Contratos), con la marca `// TEMPORAL-REESCRITURA`.
- `EstadoCuentaViewModel` lee los contratos activos del cliente con una corrutina marcada (Contratos aún usa `Flow`; se quita en la tarea 76).

## Comportamiento que no cambia
- Lista de cargos exigibles (hasta fin de mes para mensualidades; compras y servicios siempre) con cliente, concepto, tipo, estado en color, fecha y monto; adeudo total que no depende del filtro; filtro por tipo; tocar un cargo abre el estado de cuenta de su cliente; botón "Nuevo pago".
- Estado de cuenta: cliente, contratos activos (o aviso de que no tiene), cargado, pagado y adeudo, cargos del cliente; tocar un cargo sin pagar abre el registro de pago con ese cargo; botón "Registrar pago" con el cliente.
- Registrar pago: cliente, tipo, cargo sin pagar del cliente y tipo elegidos (por vencimiento), o concepto y monto si es servicio adicional (queda como cargo ya pagado); fecha de pago (hoy por defecto, nunca futura); mismos mensajes de error.

## Cambios pequeños (sin efecto visible)
Los mismos de la tarea 68.

## Archivos a modificar
- `modelo/pago/PagoRepository.kt`, `modelo/AppModule.kt`, `modelo/contrato/InMemoryContratoRepository.kt`
- `vistamodelo/pago/PagoViewModel.kt`, `EstadoCuentaViewModel.kt`, `PagoFormViewModel.kt`
- `vista/pago/PagoFragment.kt`, `EstadoCuentaFragment.kt`, `PagoFormFragment.kt`
- `tareas/estados.md`

## Archivos a crear
- `tareas/75-pagos.md`

## Archivos a eliminar
- `modelo/pago/InMemoryPagoRepository.kt`

## Restricciones
- No tocar XML, `Pago.kt`, `ValidacionPago.kt` ni `PagoTexto.kt`.
- No reescribir otros módulos: solo lo necesario para que compilen.
- Sin pruebas ni librerías nuevas. No hacer commits.

## Criterio de terminado
- `./gradlew clean :app:assembleDebug` compila.
- `grep -rnE "InMemoryPagoRepository|\b(PagoUiState|PagoFormUiState|EstadoCuentaUiState|PagoNavegacion|EstadoCuentaNavegacion)\b" app/src/main/java app/src/main/res` no encuentra nada.
- `Factory`, `llamadaSegura` y `Mutex` no aparecen en `vista/pago`, `vistamodelo/pago` ni `modelo/pago`; `viewModelScope` y `suspend` solo en lo temporal.
- Ningún archivo de `vistamodelo/` ni de `modelo/` importa nada de `vista/`.
- Se reporta en `tareas/estados.md`.
