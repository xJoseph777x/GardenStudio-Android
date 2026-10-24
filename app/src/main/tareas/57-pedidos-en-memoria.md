# Tarea 57: Módulo 9, Pedidos en memoria

## Objetivo
Fase 2. La lista, el alta y el detalle de pedidos funcionan con datos en memoria. El pedido avanza de estado y, al despacharse, descuenta las plantas del inventario. Patrón de las tareas 51 a 56.

Decisiones de la usuaria (23/10/2026):
- **Estados:** Pendiente → Despachado → Entregado, en ese orden, con "Cambiar estado". Cancelado solo desde Pendiente (así no hay que devolver existencias).
- **Descuento al despachar:** de los insumos ligados a cada planta, en orden, hasta cubrir la cantidad. Si entre todos no alcanza, el pedido no se despacha y no cambia nada.
- **Existencia al pedir:** se puede pedir una planta agotada o más de su existencia; al crear se muestra la existencia como aviso y el bloqueo es al despachar.

Decisiones de esta tarea (recomendación, cambiables):
- **Precio congelado:** cada línea guarda el precio de la planta al crear el pedido; si el catálogo cambia después, el pedido no cambia.
- **Obligatorios:** cliente y al menos una planta. Cantidades enteras mayores que 0. La misma planta agregada dos veces se suma en una línea.
- **Movimiento de inventario:** tipo nuevo "Venta", con el número de pedido, en el historial del inventario.
- **Confirmación:** despachar y cancelar piden confirmación (despachar descuenta el inventario).
- **Pago:** el pedido no genera el pago todavía; se conecta en el módulo 10.

## Archivos a crear
- java/.../domain/Pedido.kt (`Pedido`, `DetallePedido`, `EstadoPedido`, `PlantaInsuficienteException`)
- java/.../domain/ValidacionPedido.kt
- java/.../data/repository/PedidoRepository.kt, InMemoryPedidoRepository.kt
- java/.../ui/pedido/PedidoTexto.kt (número, estado y su color)
- tareas/57-pedidos-en-memoria.md

## Archivos a modificar
- java/.../ui/AppModule.kt
- java/.../ui/pedido/PedidoViewModel.kt, PedidoFragment.kt
- java/.../ui/pedido/PedidoFormViewModel.kt, PedidoFormFragment.kt
- java/.../ui/pedido/PedidoDetalleViewModel.kt, PedidoDetalleFragment.kt
- res/layout/fragment_pedido.xml, item_pedido.xml, fragment_pedido_form.xml, fragment_pedido_detalle.xml, item_detalle_pedido.xml
- Módulo 6: java/.../domain/Insumo.kt (`TipoMovimiento.VENTA`, `pedidoId`); java/.../data/repository/InsumoRepository.kt, InMemoryInsumoRepository.kt (`descontarPlantas`); java/.../ui/insumo/InsumoTexto.kt; java/.../ui/insumo/HistorialInsumoFragment.kt; res/layout/item_movimiento_insumo.xml (solo el comentario)
- res/navigation/nav_graph.xml
- res/values/strings.xml
- CLAUDE.md, tareas/estados.md

## Requisitos

### Dominio
- `DetallePedido(plantaId, cantidad, precioUnitarioCentavos)` con `subtotalCentavos`.
- `Pedido(id, clienteId, fecha: LocalDate, detalle, estado)` con `totalCentavos` y `totalPlantas`.
- `EstadoPedido.siguiente()`: Pendiente → Despachado → Entregado; los demás, ninguno. `sePuedeCancelar`: solo Pendiente.
- `DatosPedido.validar()`: cliente obligatorio; al menos una planta.

### Repositorios
- `InsumoRepository.descontarPlantas(plantas, pedidoId)`: por cada planta, descuenta de sus insumos ligados en orden de id hasta cubrir la cantidad; todo o nada; falla con `PlantaInsuficienteException`. Cada descuento queda como Venta con el pedido.
- `PedidoRepository`: `observarPedidos()`, `obtenerPedido(id)`, `agregarPedido(pedido)`, `avanzarEstado(pedidoId)`, `cancelarPedido(pedidoId)`.
- `InMemoryPedidoRepository`: revisa que existan el cliente y las plantas; pone la fecha de hoy y el precio del catálogo; al pasar a Despachado llama a `descontarPlantas` antes de cambiar el estado. Datos de ejemplo con la marca `DATOS-EJEMPLO` (uno entregado, dos pendientes; uno de ellos de una planta agotada).
- `AppModule`: una sola instancia.

### Lista (`PedidoFragment`)
- Progreso, error y vacío. Filtro por estado ("Todos" y cada estado). Del más reciente al más antiguo.
- Cada fila: número, estado (rojo si está cancelado), cliente, fecha, cantidad de plantas y total. Clic: detalle. Botón definitivo `btnNuevoPedido`. Se borran `btnDevNuevoPedido` y `btnDevDetallePedido`.

### Alta (`PedidoFormFragment`)
- Cliente con menú desplegable. Planta ("Nombre · precio · hay N") con menú, cantidad y "Agregar planta"; líneas con "Quitar" y aviso si la cantidad pasa la existencia.
- Total calculado por el ViewModel. Errores por campo; aviso al guardar y regreso.

### Detalle (`PedidoDetalleFragment`)
- Recibe `pedidoId`. Se actualiza solo al cambiar de estado.
- Número, estado, cliente, fecha, líneas con subtotal y total.
- "Cambiar estado" con el texto del siguiente paso (oculto si no hay); "Cancelar pedido" solo si está Pendiente. Ambos con confirmación. Existencia insuficiente con aviso.

### Inventario (módulo 6)
- Tipo de movimiento Venta (en el filtro del historial); las filas muestran "Pedido #0000".

### Navegación
- `pedidoFragment`: `action_pedido_to_pedido_form` y `action_pedido_to_pedido_detalle`; se borran las dos acciones `dev`.
- `pedidoDetalleFragment`: argumento `pedidoId` (`long`).

## Restricciones
- Sin edición de pedidos (solo alta, avance y cancelación). Sin pago (módulo 10). Sin "Mis pedidos" del perfil del cliente (fase 4).
- Los pedidos de ejemplo ya entregados no tienen movimiento en el inventario.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos.
- Se borran 2 accesos temporales; se tachan en "Pendientes de borrado".
- En el emulador: 3 pedidos de ejemplo. Despachar el de Helecho baja su existencia y deja una Venta en el historial. Despachar el de Crisantemo (agotada) avisa y no cambia nada. Un pedido nuevo con dos plantas muestra su total y aparece arriba como Pendiente.
