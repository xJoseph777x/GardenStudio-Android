# Tarea 88: Firebase en Agenda, Registro de visitas, Pedidos, Pagos y Contratos (rama `ligero`)

## Objetivo
Tercera fase de la persistencia: visitas, registros de visita, pedidos, pagos (cargos) y contratos se guardan en Cloud Firestore con el patrón de las tareas 86 y 87. Las operaciones que tocan varios módulos se guardan juntas, todo o nada, en un solo `WriteBatch`. Las pantallas, los XML y las reglas de negocio no cambian.

## Qué cambia
| Repositorio | Colección | Datos de ejemplo (una sola vez) |
|---|---|---|
| `VisitaRepository` | `visitas` | 6 visitas (ids 1 a 6) |
| `RegistroVisitaRepository` | `registros` | 1 registro (id 1, de la visita 5) |
| `PedidoRepository` | `pedidos` | 3 pedidos (ids 1 a 3) |
| `PagoRepository` | `pagos` | Mensualidades de los contratos de ejemplo, la compra del pedido 1 y un servicio adicional |
| `ContratoRepository` | `contratos` | 3 contratos (ids 1 a 3) |

**Operaciones de varios módulos en un solo lote (`WriteBatch`):**
| Operación | Qué se guarda junto |
|---|---|
| Finalizar el registro de una visita | Consumos de insumos (existencias y movimientos), la visita como Realizada y el registro |
| Despachar un pedido | Venta de plantas (existencias y movimientos), el cargo "Compra de plantas" y el pedido como Despachado |
| Crear un contrato | Sus mensualidades y el contrato |

Para eso, las funciones que otro repositorio llama reciben el lote: `InsumoRepository.gastarInsumos(..., lote)` y `venderPlantas(..., lote)`, `VisitaRepository.marcarComoRealizada(..., lote)` y `PagoRepository.crearCargos(..., lote)`. Quien empieza la operación crea el lote y lo guarda (`commit`). `crearCargos(cargos)` sin lote se queda para el servicio adicional del formulario de pagos.

- **Fechas y horas como texto:** `LocalDate` (`"2026-11-14"`), `LocalTime` (`"09:00"`) y `LocalDateTime`.
- **Listas internas:** el detalle del pedido, las actividades y los insumos del registro van dentro de su documento.

**ViewModels:**
- Listas (`VisitaViewModel`, `PedidoViewModel`, `PagoViewModel`, `ContratoViewModel`): el estado empieza en `CARGANDO` y pasa a `ERROR` si Firestore no deja leer.
- `PedidoDetalleViewModel` y `EstadoCuentaViewModel`: ya se vuelven a armar solos; ahora esperan a que lleguen sus datos y empiezan en `CARGANDO`.
- `ReasignarVisitaViewModel` y `RegistroVisitaViewModel`: se arman **una sola vez**, cuando ya llegaron sus datos, y el estado sale de ese resultado. Así no muestran el error un instante después de guardar (la visita ya cambió de jardinero o pasó a Realizada).

## Qué no se hace
- Los formularios (`VisitaFormViewModel`, `PedidoFormViewModel`, `PagoFormViewModel`, `ContratoFormViewModel`) no se tocan: sus listas de opciones ya se arman con los `LiveData` de los repositorios. El jardín, el cliente o el cargo con que se abren se buscan una vez, y solo se abren desde pantallas que ya cargaron esos datos.
- No se tocan Valoración, Portafolio, Usuarios ni Login (tareas 89 y 90).
- Sin cambios de XML.

## Archivos a modificar
- `modelo/visita/VisitaRepository.kt`, `modelo/registro/RegistroVisitaRepository.kt`, `modelo/pedido/PedidoRepository.kt`, `modelo/pago/PagoRepository.kt`, `modelo/contrato/ContratoRepository.kt`, `modelo/insumo/InsumoRepository.kt` (lote en `gastarInsumos` y `venderPlantas`)
- `vistamodelo/visita/VisitaViewModel.kt`, `ReasignarVisitaViewModel.kt`, `vistamodelo/registro/RegistroVisitaViewModel.kt`
- `vistamodelo/pedido/PedidoViewModel.kt`, `PedidoDetalleViewModel.kt`
- `vistamodelo/pago/PagoViewModel.kt`, `EstadoCuentaViewModel.kt`, `vistamodelo/contrato/ContratoViewModel.kt`
- `CLAUDE.md` (plan: tarea 88 hecha), `tareas/estados.md`

## Criterio de terminado
- Compila; sin `Long` ni `Double`; Firebase solo en `modelo/`; sin XML tocados.
- Firestore: las cinco colecciones con sus datos de ejemplo.
- En el emulador: Agenda (programar, reasignar, cancelar), registrar una visita con un insumo (baja la existencia, la visita queda Realizada), despachar un pedido (baja el inventario y aparece el cargo), registrar un pago, crear un contrato (aparecen sus mensualidades). Todo sigue después de cerrar la app.
- Se reporta en `tareas/estados.md`.
