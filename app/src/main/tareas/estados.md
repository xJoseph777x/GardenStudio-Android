# Estados de verificación

## Tarea 24: Pagos (maqueta visual)

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| `PagoViewModel : ViewModel()`, sin constructor, propiedades ni funciones | OK | `ui/pago/PagoViewModel.kt:6` |
| Comentario de maqueta en el ViewModel | OK | `ui/pago/PagoViewModel.kt:5` |
| `PagoViewModel` sin imports de `android.*` | OK | `ui/pago/PagoViewModel.kt:3` |
| `PagoFragment`: `FragmentPagoBinding.inflate` | OK | `ui/pago/PagoFragment.kt:23` |
| Asigna `binding.viewModel` y `binding.lifecycleOwner = viewLifecycleOwner` | OK | `ui/pago/PagoFragment.kt:29-30` |
| `by viewModels()` sin `Factory` | OK | `ui/pago/PagoFragment.kt:16` |
| `onDestroyView` libera `_binding` | OK | `ui/pago/PagoFragment.kt:33-36` |
| Sin adaptador, navegación ni lógica | OK | `ui/pago/PagoFragment.kt:1-37` |
| `fragment_pago.xml`: `<layout>` con `<data>` y `viewModel` de tipo `PagoViewModel` | OK | `res/layout/fragment_pago.xml:2-11` |
| Raíz `LinearLayout` vertical, `?attr/colorSurface`, padding 24dp, `tools:context` | OK | `res/layout/fragment_pago.xml:13-19` |
| `tvTitulo` con `pago_titulo` y `HeadlineSmall` | OK | `res/layout/fragment_pago.xml:21-27` |
| `cardAdeudo` (`Elevated`) con `tvAdeudoEtiqueta` y `tvAdeudoValor` (`colorError`, `tools:text`) y comentario | OK | `res/layout/fragment_pago.xml:29-62` |
| `tilTipo` (`ExposedDropdownMenu`, hint `pago_filtro_tipo`) con `etTipo` (`inputType="none"`) y comentario | OK | `res/layout/fragment_pago.xml:64-79` |
| `rvPagos` (`0dp`, `weight=1`, `marginTop=16dp`, `tools:listitem`, `tools:itemCount="4"`) | OK | `res/layout/fragment_pago.xml:81-88` |
| `item_pago.xml`: `MaterialCardView` `Filled`, `LinearLayout` vertical con padding 16dp | OK | `res/layout/item_pago.xml:2-13` |
| Fila superior: `tvConcepto` (peso 1) y `tvEstado` (`LabelLarge`, `colorPrimary`) con comentario | OK | `res/layout/item_pago.xml:15-38` |
| `tvCliente` y `tvTipo` (`BodyMedium`, `colorOnSurfaceVariant`) con `tools:text` | OK | `res/layout/item_pago.xml:40-56` |
| Fila inferior: `tvFecha` (peso 1) y `tvMonto` (`TitleSmall`) con `tools:text` | OK | `res/layout/item_pago.xml:58-82` |
| Layouts nuevos sin textos fijos ni `@{...}` | OK | `grep` en `fragment_pago.xml` e `item_pago.xml`: sin resultados |
| Adeudo no se calcula en el XML | OK | `tvAdeudoValor` solo tiene `tools:text`: `res/layout/fragment_pago.xml:51-58` |
| `btnDevPagos` justo después de `btnDevPedidos`, con comentario TEMPORAL-DISEÑO | OK | `res/layout/fragment_dashboard.xml:306-314` |
| Listener temporal en `DashboardFragment` con comentario TEMPORAL-DISEÑO | OK | `ui/dashboard/DashboardFragment.kt:62-65` |
| Botones, tarjetas y listeners existentes intactos (`cardPagos` sin listener) | OK | `git diff`: solo inserciones en `DashboardFragment.kt` (5) y `fragment_dashboard.xml` (10) |
| Destino `pagoFragment` al final de `nav_graph.xml` | OK | `res/navigation/nav_graph.xml:166-170` |
| Acción `action_dev_dashboard_to_pago` en `dashboardFragment` con comentario TEMPORAL-DISEÑO | OK | `res/navigation/nav_graph.xml:52-55` |
| IDs, acciones y argumentos existentes intactos | OK | `git diff` de `nav_graph.xml`: 11 inserciones, 0 borrados |
| Strings nuevos (`pago_titulo`, `pago_adeudo_total`, `pago_filtro_tipo`, `dev_btn_pagos`) | OK | `res/values/strings.xml:113-117` |
| Strings existentes sin modificar | OK | `git diff` de `strings.xml`: 5 inserciones, 0 borrados |
| `grep TEMPORAL-DISEÑO` (sin `.md`): de 40 a 44 marcas | OK | `DashboardFragment.kt:62`, `fragment_dashboard.xml:306`, `nav_graph.xml:52`, `strings.xml:116` |
| `grep dev_`: 3 elementos temporales nuevos | OK | `btnDevPagos`, `action_dev_dashboard_to_pago`, `dev_btn_pagos` |
| Línea "La app cubre..." actualizada | OK | `CLAUDE.md:59` |
| Pendiente de borrado agregado a `CLAUDE.md` | OK | `CLAUDE.md:78` |
| Fila del módulo 10 en la tabla de estado | OK | `CLAUDE.md:93` |
| Archivos no listados sin tocar | OK | `git status`: solo los archivos de la tarea |
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug`: BUILD SUCCESSFUL, sin warnings |

### Archivos creados
- `app/src/main/java/com/example/triplejardines7/ui/pago/PagoViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/pago/PagoFragment.kt`
- `app/src/main/res/layout/fragment_pago.xml`
- `app/src/main/res/layout/item_pago.xml`
- `app/src/main/tareas/24-pagos-maqueta.md`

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
- **Solo `UI_Pago`:** la referencia define dos pantallas para el módulo 10 (`UI_Contrato` y `UI_Pago`). Esta tarea cubre los pagos; los contratos quedan para la siguiente.
- **Tarjeta "Pagos vencidos" del Dashboard sin conectar:** el shortcut aprobado (de la alerta al estado de cuenta) es lógica y se hará en esa etapa. Mientras tanto se usa el botón temporal.
- **Estado como texto:** `tvEstado` usa `colorPrimary` para todos los estados. En la etapa lógica, "vencido" debería usar `colorError`, como el adeudo.
- **Pendiente de revisión manual:** el botón "Pagos" abre la pantalla con el título, el adeudo (sin valor en el dispositivo) y el filtro; la lista se verá vacía. Las filas de ejemplo solo aparecen en la vista previa del editor.
- No se hizo commit.
