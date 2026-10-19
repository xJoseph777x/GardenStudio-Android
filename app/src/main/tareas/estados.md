# Estados de verificación

## Tarea 22: Pedidos (maqueta visual)

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| `PedidoViewModel : ViewModel()`, sin constructor, propiedades ni funciones | OK | `ui/pedido/PedidoViewModel.kt:6` |
| Comentario de maqueta en el ViewModel | OK | `ui/pedido/PedidoViewModel.kt:5` |
| `PedidoViewModel` sin imports de `android.*` | OK | `ui/pedido/PedidoViewModel.kt:3` |
| `PedidoFragment`: `FragmentPedidoBinding.inflate` | OK | `ui/pedido/PedidoFragment.kt:23` |
| Asigna `binding.viewModel` y `binding.lifecycleOwner = viewLifecycleOwner` | OK | `ui/pedido/PedidoFragment.kt:29-30` |
| `by viewModels()` sin `Factory` | OK | `ui/pedido/PedidoFragment.kt:16` |
| `onDestroyView` libera `_binding` | OK | `ui/pedido/PedidoFragment.kt:33-36` |
| Sin adaptador, navegación ni lógica | OK | `ui/pedido/PedidoFragment.kt:1-37` |
| `fragment_pedido.xml`: `<layout>` con `<data>` y `viewModel` de tipo `PedidoViewModel` | OK | `res/layout/fragment_pedido.xml:2-11` |
| Raíz `LinearLayout` vertical, `?attr/colorSurface`, padding 24dp, `tools:context` | OK | `res/layout/fragment_pedido.xml:13-19` |
| `tvTitulo` con `pedido_titulo` y `HeadlineSmall` | OK | `res/layout/fragment_pedido.xml:21-27` |
| `tilEstado` (`ExposedDropdownMenu`, hint `pedido_filtro_estado`) con `etEstado` (`inputType="none"`) y comentario | OK | `res/layout/fragment_pedido.xml:29-44` |
| `rvPedidos` (`0dp`, `weight=1`, `marginTop=16dp`, `tools:listitem`, `tools:itemCount="4"`) | OK | `res/layout/fragment_pedido.xml:46-53` |
| `item_pedido.xml`: `MaterialCardView` `Filled`, `LinearLayout` vertical con padding 16dp | OK | `res/layout/item_pedido.xml:2-13` |
| Fila superior: `tvNumero` (peso 1, `TitleMedium`) y `tvEstado` (`LabelLarge`, `colorPrimary`) con comentario | OK | `res/layout/item_pedido.xml:15-38` |
| `tvCliente` y `tvFecha` (`BodyMedium`, `colorOnSurfaceVariant`) con `tools:text` | OK | `res/layout/item_pedido.xml:40-55` |
| Fila inferior: `tvPlantas` (peso 1) y `tvTotal` (`TitleSmall`) con `tools:text` | OK | `res/layout/item_pedido.xml:57-81` |
| Layouts nuevos sin textos fijos ni `@{...}` | OK | `grep` en `fragment_pedido.xml` e `item_pedido.xml`: sin resultados |
| `btnDevPedidos` justo después de `btnDevAgenda`, con comentario TEMPORAL-DISEÑO | OK | `res/layout/fragment_dashboard.xml:296-304` |
| Listener temporal en `DashboardFragment` con comentario TEMPORAL-DISEÑO | OK | `ui/dashboard/DashboardFragment.kt:57-60` |
| Botones y listeners existentes intactos | OK | `git diff`: solo inserciones en `DashboardFragment.kt` (5) y `fragment_dashboard.xml` (10) |
| Destino `pedidoFragment` al final de `nav_graph.xml` | OK | `res/navigation/nav_graph.xml:142-146` |
| Acción `action_dev_dashboard_to_pedido` en `dashboardFragment` con comentario TEMPORAL-DISEÑO | OK | `res/navigation/nav_graph.xml:47-50` |
| IDs, acciones y argumentos existentes intactos | OK | `git diff` de `nav_graph.xml`: 11 inserciones, 0 borrados |
| Strings nuevos (`pedido_titulo`, `pedido_filtro_estado`, `dev_btn_pedidos`) | OK | `res/values/strings.xml:100-103` |
| Strings existentes sin modificar | OK | `git diff` de `strings.xml`: 4 inserciones, 0 borrados |
| `grep TEMPORAL-DISEÑO` (sin `.md`): de 32 a 36 marcas | OK | `DashboardFragment.kt:57`, `fragment_dashboard.xml:296`, `nav_graph.xml:47`, `strings.xml:102` |
| `grep dev_`: 3 elementos temporales nuevos | OK | `btnDevPedidos`, `action_dev_dashboard_to_pedido`, `dev_btn_pedidos` |
| Línea "La app cubre..." actualizada | OK | `CLAUDE.md:59` |
| Pendiente de borrado agregado a `CLAUDE.md` | OK | `CLAUDE.md:76` |
| Fila del módulo 9 en la tabla de estado | OK | `CLAUDE.md:90` |
| Archivos no listados sin tocar | OK | `git status`: solo los archivos de la tarea |
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug`: BUILD SUCCESSFUL, sin warnings |

### Archivos creados
- `app/src/main/java/com/example/triplejardines7/ui/pedido/PedidoViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/pedido/PedidoFragment.kt`
- `app/src/main/res/layout/fragment_pedido.xml`
- `app/src/main/res/layout/item_pedido.xml`
- `app/src/main/tareas/22-pedidos-maqueta.md`

### Archivos modificados
- `app/src/main/res/layout/fragment_dashboard.xml`
- `app/src/main/java/com/example/triplejardines7/ui/dashboard/DashboardFragment.kt`
- `app/src/main/res/navigation/nav_graph.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/CLAUDE.md`
- `app/src/main/tareas/estados.md`

### Archivos eliminados
- Ninguno.

### Desviaciones / notas
- **Estado como texto:** `tvEstado` usa `colorPrimary` para todos los estados. En la etapa lógica conviene definir los estados del pedido (por ejemplo pendiente, en preparación, despachado, cancelado) y, si se aprueba, un color por estado.
- **Cantidad de plantas en la fila:** `tvPlantas` resume el detalle del pedido (`DetallePedido`). El detalle completo, con cada planta y su cantidad, queda para la tarea del alta o detalle del pedido.
- **Pendiente de revisión manual:** el botón "Pedidos" abre la pantalla con el título y el filtro, pero la lista se verá vacía en el dispositivo. Las filas de ejemplo solo aparecen en la vista previa del editor.
- No se hizo commit.
