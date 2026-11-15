# Tarea 87: Firebase en Jardines, Catálogo e Inventario (rama `ligero`)

## Objetivo
Segunda fase de la persistencia (tarea 86): los jardines, las plantas del catálogo, los insumos y sus movimientos se guardan en Cloud Firestore con el patrón de `ClienteRepository`. Las pantallas, los XML y las reglas de negocio no cambian.

## Qué cambia
| Repositorio | Colecciones | Cambio |
|---|---|---|
| `JardinRepository` | `jardines` | Escucha la colección; `agregarJardin` escribe el documento; 3 jardines de ejemplo (ids 1 a 3) una sola vez |
| `PlantaRepository` | `plantas` | Igual; 4 plantas de ejemplo (ids 1 a 4) una sola vez |
| `InsumoRepository` | `insumos` y `movimientos` | Escucha las dos colecciones. Cada operación que cambia la existencia guarda el insumo y su movimiento juntos en un `WriteBatch`: alta, entrada, ajuste, consumo de una visita y venta de un pedido. Los 8 insumos de ejemplo y sus movimientos se escriben juntos una sola vez, si `insumos` está vacía en el servidor |

- **Movimientos vacíos:** si el servidor dice que `movimientos` está vacía, la lista queda vacía (no lleva datos de ejemplo propios: los escribe `insumos`).
- **Existencia:** se guarda el valor nuevo completo, calculado con la lista local (sin `FieldValue.increment`, que pide un número de 64 bits).
- **Fechas:** `LocalDateTime` como texto (`"2026-11-14T09:30"`).
- **ViewModels de los tres módulos**, con la carga asíncrona del `CLAUDE.md`:
  - Listas (`JardinViewModel`, `PlantaViewModel`, `InsumoViewModel`, `HistorialInsumoViewModel`): el estado empieza en `CARGANDO` y pasa a `ERROR` si Firestore no deja leer.
  - Detalles (`JardinDetalleViewModel`, `PlantaDetalleViewModel`, `MovimientoInsumoViewModel`): buscan el registro dentro de la lista (`switchMap`). El detalle del jardín también busca así el nombre del cliente (pendiente de la tarea 86).
  - `PlantaViewModel`: no arma la lista hasta que llegan las plantas (si llegan antes los insumos, se vería "vacío" un momento).

## Qué no se hace
- No se tocan los módulos de las tareas 88 a 90. Sus búsquedas de una sola vez (`CalificarVisitaViewModel`, `PedidoFormViewModel`, `RegistroVisitaViewModel`, `ReasignarVisitaViewModel`, `VisitaFormViewModel`) se pasan en su tarea.
- `gastarInsumos` y `venderPlantas` se pasan a Firestore aquí (viven en `InsumoRepository`), pero el "todo o nada" junto con la visita y el pedido se completa en la tarea 88, cuando esos repositorios también estén en Firestore.
- Sin cambios de XML.

## Archivos a modificar
- `modelo/jardin/JardinRepository.kt`, `modelo/planta/PlantaRepository.kt`, `modelo/insumo/InsumoRepository.kt`
- `vistamodelo/jardin/JardinViewModel.kt`, `JardinDetalleViewModel.kt`
- `vistamodelo/planta/PlantaViewModel.kt`, `PlantaDetalleViewModel.kt`
- `vistamodelo/insumo/InsumoViewModel.kt`, `HistorialInsumoViewModel.kt`, `MovimientoInsumoViewModel.kt`
- `CLAUDE.md` (plan: tarea 87 hecha), `tareas/estados.md`

## Criterio de terminado
- Compila; sin `Long` ni `Double`; Firebase solo en `modelo/`; sin XML tocados.
- Firestore: `jardines` (1 a 3), `plantas` (1 a 4), `insumos` (1 a 8) y sus 11 movimientos de ejemplo.
- En el emulador: jardines de María, alta de jardín, detalle del jardín con su cliente; catálogo con disponibilidad, alta de planta y detalle; inventario con stock bajo, entrada, ajuste, alta de insumo e historial. Lo nuevo sigue después de cerrar la app.
- Se reporta en `tareas/estados.md`.
