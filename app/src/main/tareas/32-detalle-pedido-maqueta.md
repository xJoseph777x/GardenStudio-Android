# Tarea 32: Detalle de pedido (maqueta visual)

## Objetivo
Crear la pantalla de detalle de un pedido (módulo 9) como maqueta de la etapa de diseño. Según la referencia, el módulo "registra qué plantas piden, en qué cantidad y hace seguimiento del estado del pedido". La pantalla muestra los datos del pedido (número, estado, cliente, fecha), las plantas pedidas con su cantidad y subtotal (reutiliza `item_detalle_pedido.xml` de la tarea 23), el total y un botón para cambiar el estado (solo visual). Solo diseño: layout listo para DataBinding, valores de ejemplo con `tools:` y sin lógica. Se llega desde la lista de Pedidos con un botón temporal. Requiere que la tarea 23 esté terminada.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/pedido/PedidoDetalleViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/pedido/PedidoDetalleFragment.kt
- app/src/main/res/layout/fragment_pedido_detalle.xml

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/ui/pedido/PedidoFragment.kt (solo el listener temporal)
- app/src/main/res/layout/fragment_pedido.xml (solo el botón temporal)
- app/src/main/res/navigation/nav_graph.xml (solo el destino nuevo y la acción temporal)
- app/src/main/res/values/strings.xml (solo strings nuevos)
- app/src/main/CLAUDE.md (pendientes de borrado y estado del módulo 9)
- app/src/main/tareas/estados.md (reemplazar con la verificación de esta tarea)

## Archivos que NO se tocan
- `PedidoViewModel.kt`, `PedidoFormFragment.kt`, `PedidoFormViewModel.kt`, `fragment_pedido_form.xml`, `item_pedido.xml`, `item_detalle_pedido.xml` (solo se reutiliza), otros módulos, repositorios, `domain/`, `AppModule.kt`, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml, Proyecto_Jardineria_Referencia.md.

## Requisitos

### res/layout/fragment_pedido_detalle.xml
- `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.pedido.PedidoDetalleViewModel`.
- Raíz `androidx.core.widget.NestedScrollView` (`fillViewport="true"`, `match_parent`, fondo `?attr/colorSurface`, `tools:context=".ui.pedido.PedidoDetalleFragment"`) con `LinearLayout` vertical y padding 24dp.
- `tvTitulo` con `@string/pedido_detalle_titulo` y `HeadlineSmall`.
- Datos del pedido: `MaterialCardView` `cardPedido` (`Widget.Material3.CardView.Filled`, `marginTop="16dp"`) con `LinearLayout` vertical (padding 16dp): fila horizontal con `tvNumero` (`0dp`, peso 1, `TitleMedium`, `tools:text="Pedido #0001"`) y `tvEstado` (`LabelLarge`, `colorPrimary`, `tools:text="Pendiente"`); después `tvCliente` (`BodyMedium`, `colorOnSurfaceVariant`, `marginTop="4dp"`, `tools:text="Cliente"`) y `tvFecha` (`BodyMedium`, `colorOnSurfaceVariant`, `tools:text="20 oct 2026"`). Comentario: `<!-- Datos del pedido: se enlazan en la etapa lógica. -->`.
- `tvSeccionPlantas` (`TitleSmall`, `colorOnSurfaceVariant`, `marginTop="24dp"`, `@string/pedido_detalle_seccion_plantas`) y `RecyclerView` `rvDetalle` (`wrap_content`, `nestedScrollingEnabled="false"`, `marginTop="8dp"`, `tools:listitem="@layout/item_detalle_pedido"`, `tools:itemCount="3"`).
- Total: `MaterialCardView` `cardTotal` (`Filled`, `marginTop="16dp"`), como en el alta de pedido: `tvTotalEtiqueta` (peso 1, `TitleMedium`, `@string/pedido_detalle_total`) y `tvTotal` (`TitleLarge`, `tools:text="$0.00"`). Comentario: `<!-- Total del pedido: lo calcula el ViewModel en la etapa lógica. -->`.
- `btnCambiarEstado` (`Widget.Material3.Button.OutlinedButton`, `match_parent`, `marginTop="24dp"`, `textAllCaps="false"`) con `@string/pedido_detalle_cambiar_estado`. Comentario: `<!-- Seguimiento del estado: la acción se enlaza en la etapa lógica. -->`. Sin listener.
- Sin textos fijos ni `@{...}` a propiedades.

### ui/pedido/PedidoDetalleViewModel.kt
- `class PedidoDetalleViewModel : ViewModel()`, sin constructor, propiedades ni funciones. Sin imports de android.*.
- Comentario: `// Maqueta de diseño: el estado, el pedido, su detalle y el cambio de estado llegan en la etapa lógica.`

### ui/pedido/PedidoDetalleFragment.kt
- Mismo patrón que `PedidoFormFragment`: `FragmentPedidoDetalleBinding.inflate`, `binding.viewModel`, `binding.lifecycleOwner = viewLifecycleOwner`, `by viewModels()` y `_binding = null` en `onDestroyView`.

### Acceso temporal desde Pedidos
- `fragment_pedido.xml`: agregar después de `btnDevNuevoPedido` un `MaterialButton` `btnDevDetallePedido` (`Widget.Material3.Button`, `marginTop="16dp"`, `textAllCaps="false"`) con `@string/dev_btn_detalle_pedido` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- `PedidoFragment.kt`: listener directo `findNavController().navigate(R.id.action_dev_pedido_to_pedido_detalle)` con comentario `// TEMPORAL-DISEÑO: borrar en etapa lógica`.

### res/navigation/nav_graph.xml
- Destino `pedidoDetalleFragment` (`ui.pedido.PedidoDetalleFragment`, label `@string/pedido_detalle_titulo`, `tools:layout="@layout/fragment_pedido_detalle"`) al final del archivo.
- En `pedidoFragment`, acción `action_dev_pedido_to_pedido_detalle` con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.

### res/values/strings.xml
- Agregar: `pedido_detalle_titulo` ("Detalle del pedido"), `pedido_detalle_seccion_plantas` ("Plantas"), `pedido_detalle_total` ("Total"), `pedido_detalle_cambiar_estado` ("Cambiar estado") y `dev_btn_detalle_pedido` ("Ver detalle", con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`).

### CLAUDE.md
- En "Pendientes de borrado": Pedidos a Detalle de pedido: `action_dev_pedido_to_pedido_detalle`, `btnDevDetallePedido`, `dev_btn_detalle_pedido` y su listener en `PedidoFragment`.
- Fila del módulo 9: tareas "22, 23, 32" y estado "Maqueta de lista (tarea 22), con filtro por estado solo visual, alta de pedido (tarea 23) y detalle del pedido (tarea 32), con botón Cambiar estado solo visual. Sin lógica."

## Restricciones
- Solo el detalle. No crear el diálogo de cambio de estado.
- No crear BindingAdapter ni agregar librerías. No inventar propiedades en el ViewModel. No calcular el total en el XML.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`).
- Desde Pedidos, el botón "Ver detalle" abre la pantalla con los datos, las plantas, el total y el botón Cambiar estado (que no hace nada).
- `grep TEMPORAL-DISEÑO` (sin contar los `.md`) pasa de 72 a 76 marcas.
- El layout nuevo no tiene textos fijos ni `@{...}`.
