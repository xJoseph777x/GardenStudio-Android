# Estados de verificación

## Tarea 18: Inventario (maqueta visual)

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| `InsumoViewModel : ViewModel()`, sin constructor, propiedades ni funciones | OK | `ui/insumo/InsumoViewModel.kt:6` |
| Comentario de maqueta en el ViewModel | OK | `ui/insumo/InsumoViewModel.kt:5` |
| `InsumoViewModel` sin imports de `android.*` | OK | `ui/insumo/InsumoViewModel.kt:3` |
| `InsumoFragment`: `FragmentInsumoBinding.inflate` | OK | `ui/insumo/InsumoFragment.kt:23` |
| Asigna `binding.viewModel` y `binding.lifecycleOwner = viewLifecycleOwner` | OK | `ui/insumo/InsumoFragment.kt:29-30` |
| `by viewModels()` sin `Factory` | OK | `ui/insumo/InsumoFragment.kt:16` |
| `onDestroyView` libera `_binding` | OK | `ui/insumo/InsumoFragment.kt:33-36` |
| Sin adaptador, navegación ni lógica | OK | `ui/insumo/InsumoFragment.kt:1-37` |
| `fragment_insumo.xml`: `<layout>` con `<data>` y `viewModel` de tipo `InsumoViewModel` | OK | `res/layout/fragment_insumo.xml:2-11` |
| Raíz `LinearLayout` vertical, `?attr/colorSurface`, padding 24dp, `tools:context` | OK | `res/layout/fragment_insumo.xml:13-19` |
| `tvTitulo` con `insumo_titulo` y `HeadlineSmall` | OK | `res/layout/fragment_insumo.xml:21-27` |
| `rvInsumos` (`0dp`, `weight=1`, `marginTop=16dp`, `tools:listitem`, `tools:itemCount="4"`) | OK | `res/layout/fragment_insumo.xml:29-36` |
| `item_insumo.xml`: `MaterialCardView` `Filled`, `LinearLayout` vertical con padding 16dp | OK | `res/layout/item_insumo.xml:2-15` |
| `tvNombre` (`TitleMedium`), `tvTipo` y `tvExistencia` (`BodyMedium`) con `tools:text` | OK | `res/layout/item_insumo.xml:17-39` |
| `tvStockBajo` con `insumo_stock_bajo`, `colorError` y comentario de la etapa lógica | OK | `res/layout/item_insumo.xml:41-48` |
| Layouts nuevos sin textos fijos ni `@{...}` | OK | `grep` en `fragment_insumo.xml` e `item_insumo.xml`: sin resultados |
| `btnDevInventario` justo después de `btnDevCatalogo`, con comentario TEMPORAL-DISEÑO | OK | `res/layout/fragment_dashboard.xml:277-284` |
| Listener temporal en `DashboardFragment` con comentario TEMPORAL-DISEÑO | OK | `ui/dashboard/DashboardFragment.kt:47-50` |
| Botones y listeners existentes intactos | OK | `git diff`: solo inserciones en `DashboardFragment.kt` y `fragment_dashboard.xml` |
| Destino `insumoFragment` al final de `nav_graph.xml` | OK | `res/navigation/nav_graph.xml:96-100` |
| Acción `action_dev_dashboard_to_insumo` en `dashboardFragment` con comentario TEMPORAL-DISEÑO | OK | `res/navigation/nav_graph.xml:37-40` |
| IDs, acciones y argumentos existentes intactos | OK | `git diff` de `nav_graph.xml`: 11 inserciones, 0 borrados |
| Strings nuevos (`insumo_titulo`, `insumo_stock_bajo`, `dev_btn_inventario`) | OK | `res/values/strings.xml:63-66` |
| Strings existentes sin modificar | OK | `git diff` de `strings.xml`: 4 inserciones, 0 borrados |
| `grep TEMPORAL-DISEÑO`: de 16 a 20 marcas | OK | `DashboardFragment.kt:47`, `fragment_dashboard.xml:277`, `nav_graph.xml:37`, `strings.xml:65` |
| `grep dev_`: 3 elementos temporales nuevos | OK | `btnDevInventario`, `action_dev_dashboard_to_insumo`, `dev_btn_inventario` |
| Pendiente de borrado agregado a `CLAUDE.md` | OK | `CLAUDE.md:72` |
| Fila del módulo 6 en la tabla de estado | OK | `CLAUDE.md:83` |
| Línea "La app cubre..." corregida | OK | `CLAUDE.md:59` |
| Archivos no listados sin tocar | OK | `git status`: solo los archivos de la tarea |
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug --rerun-tasks`: BUILD SUCCESSFUL, sin warnings |

### Archivos creados
- `app/src/main/java/com/example/triplejardines7/ui/insumo/InsumoViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/insumo/InsumoFragment.kt`
- `app/src/main/res/layout/fragment_insumo.xml`
- `app/src/main/res/layout/item_insumo.xml`
- `app/src/main/tareas/18-inventario-maqueta.md`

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
- **Alerta siempre visible:** `tvStockBajo` aparece en todas las filas de la maqueta, a propósito, para ver el diseño. En la etapa lógica se enlaza a la existencia frente al mínimo.
- **Sin historial de movimientos:** queda fuera, como indica la tarea, y es candidato a una tarea aparte.
- **Pendiente de revisión manual:** el botón "Inventario" abre la pantalla con el título, pero la lista se verá vacía en el dispositivo. Las filas de ejemplo solo aparecen en la vista previa del editor.
- No se hizo commit.
