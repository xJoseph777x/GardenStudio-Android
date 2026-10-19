# Tarea 22: Pedidos (maqueta visual)

## Objetivo
Crear la pantalla de lista de Pedidos (módulo 9) como maqueta de la etapa de diseño, con el mismo patrón de las tareas 17, 18 y 19: layout listo para DataBinding, filas de ejemplo con `tools:` y sin lógica. Según la referencia, el módulo "registra qué plantas piden, en qué cantidad y hace seguimiento del estado del pedido". Cada fila muestra un pedido con su número, estado, cliente, fecha, cantidad de plantas y total. La pantalla incluye un filtro por estado, solo visual, para el seguimiento. Se llega desde el Dashboard con un botón temporal. Requiere que la tarea 21 esté terminada.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/pedido/PedidoViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/pedido/PedidoFragment.kt
- app/src/main/res/layout/fragment_pedido.xml
- app/src/main/res/layout/item_pedido.xml

## Archivos a modificar
- app/src/main/res/layout/fragment_dashboard.xml (solo el botón temporal)
- app/src/main/java/com/example/triplejardines7/ui/dashboard/DashboardFragment.kt (solo el listener temporal)
- app/src/main/res/navigation/nav_graph.xml (solo el destino nuevo y la acción temporal)
- app/src/main/res/values/strings.xml (solo strings nuevos)
- app/src/main/CLAUDE.md (pendientes de borrado, estado de los módulos y la línea "La app cubre los módulos...")
- app/src/main/tareas/estados.md (reemplazar con la verificación de esta tarea)

## Archivos que NO se tocan
- Módulos 1 a 8, `DashboardViewModel.kt`, formularios, repositorios, `domain/`, `AppModule.kt`, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml, Proyecto_Jardineria_Referencia.md.

## Requisitos

### res/layout/fragment_pedido.xml
- `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.pedido.PedidoViewModel`.
- Raíz `LinearLayout` vertical, `match_parent`, fondo `?attr/colorSurface`, padding 24dp, `tools:context=".ui.pedido.PedidoFragment"`.
- `tvTitulo` con `@string/pedido_titulo` y `HeadlineSmall`.
- Filtro por estado: `tilEstado` (`OutlinedBox.ExposedDropdownMenu`, `marginTop="16dp"`, hint `@string/pedido_filtro_estado`) con `MaterialAutoCompleteTextView` `etEstado` (`inputType="none"`), como el filtro de zona de la tarea 19. Comentario XML: `<!-- Estados del pedido: se cargan en la etapa lógica. -->`.
- `RecyclerView` `rvPedidos` (`0dp` de alto, `layout_weight="1"`, `marginTop="16dp"`) con `tools:listitem="@layout/item_pedido"` y `tools:itemCount="4"`.
- Sin `@{...}` a propiedades.

### res/layout/item_pedido.xml
- `MaterialCardView` `Widget.Material3.CardView.Filled`, como `item_visita.xml`, con `LinearLayout` vertical y padding 16dp.
- Fila superior (`LinearLayout` horizontal, `gravity="center_vertical"`):
  - `tvNumero`: `0dp`, `layout_weight="1"`, `TitleMedium`, `tools:text="Pedido #0001"`.
  - `tvEstado`: `LabelLarge`, `?attr/colorPrimary`, `tools:text="Pendiente"`. Comentario XML: `<!-- Estado del pedido: se enlaza en la etapa lógica. -->`.
- `tvCliente`: `BodyMedium`, `colorOnSurfaceVariant`, `marginTop="4dp"`, `tools:text="Cliente"`.
- `tvFecha`: `BodyMedium`, `colorOnSurfaceVariant`, `tools:text="20 oct 2026"`.
- Fila inferior (`LinearLayout` horizontal, `marginTop="8dp"`, `gravity="center_vertical"`):
  - `tvPlantas`: `0dp`, `layout_weight="1"`, `BodyMedium`, `colorOnSurfaceVariant`, `tools:text="0 plantas"`.
  - `tvTotal`: `TitleSmall`, `colorOnSurface`, `tools:text="$0.00"`.

### ui/pedido/PedidoViewModel.kt
- `class PedidoViewModel : ViewModel()`, sin constructor, propiedades ni funciones. Sin imports de android.*.
- Comentario: `// Maqueta de diseño: el estado, la carga de pedidos y el filtro por estado llegan en la etapa lógica.`

### ui/pedido/PedidoFragment.kt
- Mismo patrón que `InsumoFragment`: `FragmentPedidoBinding.inflate`, `binding.viewModel`, `binding.lifecycleOwner = viewLifecycleOwner`, `by viewModels()` y `_binding = null` en `onDestroyView`.
- Sin adaptador, navegación ni lógica.

### Acceso temporal desde el Dashboard
- `fragment_dashboard.xml`: agregar justo después de `btnDevAgenda` un `MaterialButton` `btnDevPedidos` (`Widget.Material3.Button`, `marginTop="16dp"`, `textAllCaps="false"`) con `@string/dev_btn_pedidos` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- `DashboardFragment.kt`: listener directo `findNavController().navigate(R.id.action_dev_dashboard_to_pedido)` con comentario `// TEMPORAL-DISEÑO: borrar en etapa lógica`.
- No tocar los botones ni listeners existentes.

### res/navigation/nav_graph.xml
- Destino `pedidoFragment` (`ui.pedido.PedidoFragment`, label `@string/pedido_titulo`, `tools:layout="@layout/fragment_pedido"`) al final del archivo.
- En `dashboardFragment`, acción `action_dev_dashboard_to_pedido` con destino `pedidoFragment` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- No cambiar IDs, acciones ni argumentos existentes.

### res/values/strings.xml
- Agregar: `pedido_titulo` ("Pedidos"), `pedido_filtro_estado` ("Estado") y `dev_btn_pedidos` ("Pedidos", con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`).
- No modificar existentes.

### CLAUDE.md
- En "Pendientes de borrado": Dashboard a Pedidos: `action_dev_dashboard_to_pedido`, `btnDevPedidos`, `dev_btn_pedidos` y su listener en `DashboardFragment`.
- Fila nueva del módulo 9: "Maqueta de lista en diseño (tarea 22), con filtro por estado solo visual. Sin lógica ni alta de pedido."
- Cambiar "los módulos 5 a 8 están en maqueta de diseño" por "los módulos 5 a 9 están en maqueta de diseño".

## Restricciones
- Solo la lista. No crear alta ni detalle del pedido (se harán en otra tarea).
- No crear BindingAdapter ni agregar librerías.
- No inventar propiedades en el ViewModel.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`).
- Desde el Dashboard, el botón "Pedidos" abre la pantalla con el título y el filtro de estado.
- `grep TEMPORAL-DISEÑO` (sin contar los `.md`) pasa de 32 a 36 marcas.
- Los layouts nuevos no tienen textos fijos ni `@{...}`.
- Al terminar, lista archivos creados, modificados y eliminados, y las desviaciones.
