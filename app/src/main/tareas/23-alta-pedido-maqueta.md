# Tarea 23: Alta de pedido (maqueta visual)

## Objetivo
Crear la pantalla para registrar un pedido (módulo 9) como maqueta de la etapa de diseño, con el mismo patrón que los altas anteriores (tareas 13, 14 y 20): formulario Material3 con scroll, layout listo para DataBinding y sin lógica de guardado. Según la referencia, el pedido "pertenece a un cliente" y "registra qué plantas piden, en qué cantidad" (`DetallePedido`, con plantas del Catálogo). El formulario tiene: cliente, lista de plantas con su cantidad, botón para agregar planta y el total. Se llega desde la lista de Pedidos con un botón temporal. Requiere que la tarea 22 esté terminada.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/pedido/PedidoFormViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/pedido/PedidoFormFragment.kt
- app/src/main/res/layout/fragment_pedido_form.xml
- app/src/main/res/layout/item_detalle_pedido.xml

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/ui/pedido/PedidoFragment.kt (solo el listener temporal y sus imports)
- app/src/main/res/layout/fragment_pedido.xml (solo el botón temporal)
- app/src/main/res/navigation/nav_graph.xml (solo el destino nuevo y la acción temporal)
- app/src/main/res/values/strings.xml (solo strings nuevos)
- app/src/main/CLAUDE.md (pendientes de borrado y estado del módulo 9)
- app/src/main/tareas/estados.md (reemplazar con la verificación de esta tarea)

## Archivos que NO se tocan
- Módulos 1 a 8, `PedidoViewModel.kt`, `item_pedido.xml`, Dashboard, repositorios, `domain/`, `AppModule.kt`, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml, Proyecto_Jardineria_Referencia.md.

## Requisitos

### res/layout/fragment_pedido_form.xml
- `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.pedido.PedidoFormViewModel`.
- Raíz `androidx.core.widget.NestedScrollView` (`fillViewport="true"`, `match_parent`, fondo `?attr/colorSurface`, `tools:context=".ui.pedido.PedidoFormFragment"`) con un `LinearLayout` vertical y padding 24dp.
- `tvTitulo` con `@string/pedido_form_titulo` y `HeadlineSmall`.
- Encabezados de sección (`TitleSmall`, `colorOnSurfaceVariant`, `marginTop="24dp"`), como en los formularios:
  - `tvSeccionCliente` (`@string/pedido_form_seccion_cliente`): `tilCliente` / `etCliente`, menú desplegable (`ExposedDropdownMenu` + `MaterialAutoCompleteTextView`, `inputType="none"`), hint `@string/pedido_form_cliente`, `marginTop="16dp"`. Comentario: `<!-- Clientes: se cargan en la etapa lógica. -->`.
  - `tvSeccionPlantas` (`@string/pedido_form_seccion_plantas`): `RecyclerView` `rvDetalle` (`wrap_content`, `nestedScrollingEnabled="false"`, `marginTop="8dp"`, `tools:listitem="@layout/item_detalle_pedido"`, `tools:itemCount="3"`) y `btnAgregarPlanta` (`Widget.Material3.Button.OutlinedButton`, `wrap_content`, `marginTop="8dp"`, `textAllCaps="false"`, `@string/pedido_form_agregar_planta`). Comentario: `<!-- Detalle del pedido (plantas del catálogo): se carga en la etapa lógica. -->`.
- Total: `MaterialCardView` `cardTotal` (`Widget.Material3.CardView.Filled`, `marginTop="24dp"`) con un `LinearLayout` horizontal (padding 16dp, `gravity="center_vertical"`): `tvTotalEtiqueta` (`0dp`, `layout_weight="1"`, `TitleMedium`, `@string/pedido_form_total`) y `tvTotal` (`TitleLarge`, `colorOnSurface`, `tools:text="$0.00"`). Comentario: `<!-- Total del pedido: lo calcula el ViewModel en la etapa lógica. -->`.
- `btnGuardar` (`Widget.Material3.Button`, `match_parent`, `marginTop="24dp"`, `textAllCaps="false"`) con `@string/pedido_form_guardar`. Sin `onClick` ni listener.
- Sin textos fijos ni `@{...}` a propiedades.

### res/layout/item_detalle_pedido.xml
- `LinearLayout` horizontal (`match_parent`, `wrap_content`, `gravity="center_vertical"`, `paddingVertical="8dp"`), como `item_insumo_utilizado.xml`:
  - `LinearLayout` vertical (`0dp`, `layout_weight="1"`) con `tvNombre` (`BodyLarge`, `colorOnSurface`, `tools:text="Nombre de la planta"`) y `tvCantidad` (`BodyMedium`, `colorOnSurfaceVariant`, `tools:text="Cantidad: 0 · $0.00 c/u"`).
  - `tvSubtotal` (`TitleSmall`, `colorOnSurface`, `marginStart="16dp"`, `tools:text="$0.00"`).

### ui/pedido/PedidoFormViewModel.kt
- `class PedidoFormViewModel : ViewModel()`, sin constructor, propiedades ni funciones. Sin imports de android.*.
- Comentario: `// Maqueta de diseño: el estado, el detalle, el total y la lógica de guardado llegan en la etapa lógica.`

### ui/pedido/PedidoFormFragment.kt
- Mismo patrón que `VisitaFormFragment`: `FragmentPedidoFormBinding.inflate`, `binding.viewModel`, `binding.lifecycleOwner = viewLifecycleOwner`, `by viewModels()` y `_binding = null` en `onDestroyView`.
- Sin adaptadores, navegación ni lógica.

### Acceso temporal desde Pedidos
- `fragment_pedido.xml`: agregar después de `rvPedidos` un `MaterialButton` `btnDevNuevoPedido` (`Widget.Material3.Button`, `marginTop="16dp"`, `textAllCaps="false"`) con `@string/dev_btn_nuevo_pedido` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- `PedidoFragment.kt`: listener directo `findNavController().navigate(R.id.action_dev_pedido_to_pedido_form)` con comentario `// TEMPORAL-DISEÑO: borrar en etapa lógica`. Agregar los imports que falten (`R`, `findNavController`).

### res/navigation/nav_graph.xml
- Destino `pedidoFormFragment` (`ui.pedido.PedidoFormFragment`, label `@string/pedido_form_titulo`, `tools:layout="@layout/fragment_pedido_form"`) al final del archivo.
- Convertir `pedidoFragment` en elemento con hijos y agregarle la acción `action_dev_pedido_to_pedido_form` con destino `pedidoFormFragment` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- No cambiar IDs, acciones ni argumentos existentes.

### res/values/strings.xml
- Agregar: `pedido_form_titulo` ("Nuevo pedido"), `pedido_form_seccion_cliente` ("Cliente"), `pedido_form_cliente` ("Cliente"), `pedido_form_seccion_plantas` ("Plantas"), `pedido_form_agregar_planta` ("Agregar planta"), `pedido_form_total` ("Total"), `pedido_form_guardar` ("Guardar") y `dev_btn_nuevo_pedido` ("Nuevo pedido", con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`).
- No modificar existentes.

### CLAUDE.md
- En "Pendientes de borrado": Pedidos a Alta de pedido: `action_dev_pedido_to_pedido_form`, `btnDevNuevoPedido`, `dev_btn_nuevo_pedido` y su listener en `PedidoFragment`.
- Fila del módulo 9: tareas "22, 23" y estado "Maqueta de lista (tarea 22), con filtro por estado solo visual, y de alta de pedido (tarea 23). Sin lógica ni detalle del pedido."

## Restricciones
- Solo el formulario. No crear la selección de planta ni el detalle del pedido.
- No crear BindingAdapter ni agregar librerías.
- No inventar propiedades en el ViewModel. No calcular el total en el XML.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`).
- Desde Pedidos, el botón "Nuevo pedido" abre el formulario con cliente, plantas, total y el botón Guardar (que no hace nada).
- `grep TEMPORAL-DISEÑO` (sin contar los `.md`) pasa de 36 a 40 marcas.
- Los layouts nuevos no tienen textos fijos ni `@{...}`.
- Al terminar, lista archivos creados, modificados y eliminados, y las desviaciones.
