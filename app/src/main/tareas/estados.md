# Estados de verificación

## Tarea 23: Alta de pedido (maqueta visual)

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| `PedidoFormViewModel : ViewModel()`, sin constructor, propiedades ni funciones | OK | `ui/pedido/PedidoFormViewModel.kt:6` |
| Comentario de maqueta en el ViewModel | OK | `ui/pedido/PedidoFormViewModel.kt:5` |
| `PedidoFormViewModel` sin imports de `android.*` | OK | `ui/pedido/PedidoFormViewModel.kt:3` |
| `PedidoFormFragment`: `FragmentPedidoFormBinding.inflate` | OK | `ui/pedido/PedidoFormFragment.kt:23` |
| Asigna `binding.viewModel` y `binding.lifecycleOwner = viewLifecycleOwner` | OK | `ui/pedido/PedidoFormFragment.kt:29-30` |
| `by viewModels()` sin `Factory` | OK | `ui/pedido/PedidoFormFragment.kt:16` |
| `onDestroyView` libera `_binding` | OK | `ui/pedido/PedidoFormFragment.kt:33-36` |
| Sin adaptadores, navegación ni lógica | OK | `ui/pedido/PedidoFormFragment.kt:1-37` |
| `fragment_pedido_form.xml`: `<layout>` con `<data>` y `viewModel` de tipo `PedidoFormViewModel` | OK | `res/layout/fragment_pedido_form.xml:6-11` |
| Raíz `NestedScrollView` (`fillViewport`, `colorSurface`, `tools:context`) con `LinearLayout` y padding 24dp | OK | `res/layout/fragment_pedido_form.xml:13-24` |
| `tvTitulo` con `pedido_form_titulo` y `HeadlineSmall` | OK | `res/layout/fragment_pedido_form.xml:26-32` |
| Sección Cliente: `tilCliente`/`etCliente` como menú desplegable con comentario | OK | `res/layout/fragment_pedido_form.xml:34-59` |
| Sección Plantas: `rvDetalle` (`wrap_content`, sin scroll anidado, `item_detalle_pedido`, 3 filas) con comentario | OK | `res/layout/fragment_pedido_form.xml:61-79` |
| `btnAgregarPlanta` (`OutlinedButton`) con `pedido_form_agregar_planta` | OK | `res/layout/fragment_pedido_form.xml:81-88` |
| `cardTotal` con `tvTotalEtiqueta` (peso 1) y `tvTotal` (`TitleLarge`, `tools:text`) y comentario | OK | `res/layout/fragment_pedido_form.xml:90-124` |
| `btnGuardar` con `pedido_form_guardar`, sin `onClick` ni listener | OK | `res/layout/fragment_pedido_form.xml:126-133` |
| `item_detalle_pedido.xml`: `tvNombre` y `tvCantidad` (peso 1) y `tvSubtotal` con `tools:text` | OK | `res/layout/item_detalle_pedido.xml:2-42` |
| Layouts nuevos sin textos fijos ni `@{...}` | OK | `grep` en `fragment_pedido_form.xml` e `item_detalle_pedido.xml`: sin resultados |
| Total no se calcula en el XML | OK | `tvTotal` solo tiene `tools:text`: `res/layout/fragment_pedido_form.xml:115-121` |
| `btnDevNuevoPedido` después de `rvPedidos`, con comentario TEMPORAL-DISEÑO | OK | `res/layout/fragment_pedido.xml:55-63` |
| Listener temporal en `PedidoFragment` con comentario TEMPORAL-DISEÑO e imports | OK | `ui/pedido/PedidoFragment.kt:9-10`, `ui/pedido/PedidoFragment.kt:34-37` |
| Destino `pedidoFormFragment` al final de `nav_graph.xml` | OK | `res/navigation/nav_graph.xml:155-159` |
| Acción `action_dev_pedido_to_pedido_form` en `pedidoFragment` con comentario TEMPORAL-DISEÑO | OK | `res/navigation/nav_graph.xml:148-151` |
| IDs, acciones y argumentos existentes intactos | OK | `git diff` de `nav_graph.xml`: 15 inserciones, 1 cambio (cierre de `pedidoFragment` para alojar la acción) |
| Strings nuevos (`pedido_form_*` y `dev_btn_nuevo_pedido`) | OK | `res/values/strings.xml:104-112` |
| Strings existentes sin modificar | OK | `git diff` de `strings.xml`: 9 inserciones, 0 borrados |
| `grep TEMPORAL-DISEÑO` (sin `.md`): de 36 a 40 marcas | OK | `PedidoFragment.kt:34`, `fragment_pedido.xml:55`, `nav_graph.xml:148`, `strings.xml:111` |
| `grep dev_`: 3 elementos temporales nuevos | OK | `btnDevNuevoPedido`, `action_dev_pedido_to_pedido_form`, `dev_btn_nuevo_pedido` |
| Pendiente de borrado agregado a `CLAUDE.md` | OK | `CLAUDE.md:77` |
| Fila del módulo 9 actualizada | OK | `CLAUDE.md:91` |
| Archivos no listados sin tocar | OK | `git status`: solo los archivos de la tarea |
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug`: BUILD SUCCESSFUL, sin warnings |

### Archivos creados
- `app/src/main/java/com/example/triplejardines7/ui/pedido/PedidoFormViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/pedido/PedidoFormFragment.kt`
- `app/src/main/res/layout/fragment_pedido_form.xml`
- `app/src/main/res/layout/item_detalle_pedido.xml`
- `app/src/main/tareas/23-alta-pedido-maqueta.md`

### Archivos modificados
- `app/src/main/java/com/example/triplejardines7/ui/pedido/PedidoFragment.kt`
- `app/src/main/res/layout/fragment_pedido.xml`
- `app/src/main/res/navigation/nav_graph.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/CLAUDE.md`
- `app/src/main/tareas/estados.md`

### Archivos eliminados
- Ninguno.

### Desviaciones / notas
- **Sin estado ni fecha en el formulario:** el pedido nuevo nace en el estado inicial y con la fecha del día; los dos los pondrá la lógica, no el usuario.
- **Strings repetidos a propósito:** `pedido_form_seccion_cliente` y `pedido_form_cliente` dicen "Cliente". Se separan porque uno es encabezado y otro es hint, como en el alta de cliente (`cliente_form_seccion_nombre` y `cliente_form_nombre`).
- **Pendiente de revisión manual:** el botón "Nuevo pedido" abre el formulario; el menú de clientes se abre vacío y la lista de plantas no tiene filas en el dispositivo. Las filas de ejemplo solo aparecen en la vista previa del editor.
- No se hizo commit.
