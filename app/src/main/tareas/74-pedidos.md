# Tarea 74: Reescribir Pedidos (módulo 9, rama `ligero`)

## Objetivo
Reescribir el módulo 9 con el "Patrón de pantalla" de `CLAUDE.md`. Las 3 pantallas (lista de pedidos, alta de pedido y detalle con seguimiento) hacen lo mismo que antes y los XML no cambian.

## Qué cambia
| Archivo | Cambio |
|---|---|
| `modelo/pedido/PedidoRepository.kt` | Pasa a ser una clase. Pedidos en `LiveData`; `buscarPedido`, `agregarPedido`, `avanzarEstado` y `cancelarPedido` normales (lanzan excepciones). Mismas reglas: precio congelado con el del catálogo al crear; Pendiente → Despachado → Entregado; solo se cancela un pendiente; al despachar se descuentan las plantas del inventario (`InsumoRepository.venderPlantas`, todo o nada, `PlantaInsuficienteException`) y se crea el cargo de la compra a 7 días. Mismos datos de ejemplo |
| `modelo/pedido/InMemoryPedidoRepository.kt` | Se elimina |
| `modelo/pago/PagoRepository.kt`, `InMemoryPagoRepository.kt` | Cambio mínimo: una función normal `crearCargos(cargos)` (todo o nada) de la que `agregarCargos` (`suspend`) pasa a ser un envoltorio. Es la que tendrá el módulo reescrito |
| `modelo/insumo/InsumoRepository.kt` | Función normal `existenciaDePlanta(plantaId)`, para el aviso del alta |
| `modelo/AppModule.kt` | Crea `PedidoRepository(...)` |
| `vistamodelo/pedido/` | `PedidoViewModel`, `PedidoFormViewModel` y `PedidoDetalleViewModel` reescritos, sin `UiState`, `Factory` ni constructor. `numeroPedido` pasa de `vista/pedido/PedidoTexto.kt` a `vistamodelo/pedido/PedidoNumero.kt`, porque los ViewModels lo usan y no deben depender de la vista |
| `vista/pedido/` | `PedidoFragment`, `PedidoFormFragment` y `PedidoDetalleFragment` sin `Factory`; llaman `mostrarPedidos(clienteId)` y `mostrarPedido(id)` |
| `vista/insumo/HistorialInsumoFragment.kt` | Solo el import de `numeroPedido` |

## Lo que se queda temporal
`PedidoRepository` conserva `observarPedidos()` (con `Flow`) para el Dashboard, con la marca `// TEMPORAL-REESCRITURA`. Los ViewModels de Pedidos no necesitan ninguna corrutina.

## Comportamiento que no cambia
- Lista por fecha (más reciente primero) con cliente, estado en color, número de plantas y total; filtro por estado; vacío; botón "Nuevo pedido". Con id de cliente ("Mis pedidos" del perfil) solo los de ese cliente, con otro título y sin botón de alta.
- Alta: cliente, plantas del catálogo con precio y existencia, cantidad, quitar líneas, total, aviso si la cantidad supera la existencia (no bloquea), errores de cliente y plantas.
- Detalle: número, cliente, fecha, total y líneas; botón de siguiente paso con confirmación; cancelar con confirmación solo si está pendiente; avisos de éxito, de error y de planta sin existencia con su nombre.

## Cambios pequeños (sin efecto visible)
Los mismos de la tarea 68. El botón de seguimiento ya no puede verse "guardando": el cambio es inmediato.

## Archivos a modificar
- `modelo/pedido/PedidoRepository.kt`, `modelo/AppModule.kt`, `modelo/pago/PagoRepository.kt`, `modelo/pago/InMemoryPagoRepository.kt`, `modelo/insumo/InsumoRepository.kt`
- `vistamodelo/pedido/PedidoViewModel.kt`, `PedidoFormViewModel.kt`, `PedidoDetalleViewModel.kt`
- `vista/pedido/PedidoFragment.kt`, `PedidoFormFragment.kt`, `PedidoDetalleFragment.kt`, `PedidoTexto.kt`, `vista/insumo/HistorialInsumoFragment.kt`
- `tareas/estados.md`

## Archivos a crear
- `tareas/74-pedidos.md`
- `vistamodelo/pedido/PedidoNumero.kt`

## Archivos a eliminar
- `modelo/pedido/InMemoryPedidoRepository.kt`

## Restricciones
- No tocar XML, `Pedido.kt` ni `ValidacionPedido.kt`.
- No reescribir otros módulos: solo lo necesario para que compilen.
- Sin pruebas ni librerías nuevas. No hacer commits.

## Criterio de terminado
- `./gradlew clean :app:assembleDebug` compila.
- `grep -rnE "InMemoryPedidoRepository|\b(PedidoUiState|PedidoFormUiState|PedidoDetalleUiState|PedidoNavegacion)\b" app/src/main/java app/src/main/res` no encuentra nada.
- `Factory`, `llamadaSegura`, `Mutex` y `viewModelScope` no aparecen en `vista/pedido`, `vistamodelo/pedido` ni `modelo/pedido`; `suspend` tampoco.
- Ningún archivo de `vistamodelo/` ni de `modelo/` importa `numeroPedido` desde `vista/`.
- Se reporta en `tareas/estados.md`.
