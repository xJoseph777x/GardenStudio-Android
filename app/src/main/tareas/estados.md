# Estados de verificación

## Tarea 17: Catálogo de Plantas (maqueta visual)

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| `PlantaViewModel : ViewModel()`, sin constructor, propiedades ni funciones | OK | `ui/planta/PlantaViewModel.kt:6` |
| Comentario de maqueta en el ViewModel | OK | `ui/planta/PlantaViewModel.kt:5` |
| `PlantaViewModel` sin imports de `android.*` | OK | `ui/planta/PlantaViewModel.kt:3` |
| `PlantaFragment`: `FragmentPlantaBinding.inflate` | OK | `ui/planta/PlantaFragment.kt:23` |
| Asigna `binding.viewModel` y `binding.lifecycleOwner = viewLifecycleOwner` | OK | `ui/planta/PlantaFragment.kt:29-30` |
| `by viewModels()` sin `Factory` | OK | `ui/planta/PlantaFragment.kt:16` |
| `onDestroyView` libera `_binding` | OK | `ui/planta/PlantaFragment.kt:33-36` |
| Sin adaptador, `LinearLayoutManager`, navegación ni lógica | OK | `ui/planta/PlantaFragment.kt:1-37` |
| `fragment_planta.xml`: `<layout>` con `<data>` y `viewModel` de tipo `PlantaViewModel` | OK | `res/layout/fragment_planta.xml:2-11` |
| Raíz `LinearLayout` vertical, `?attr/colorSurface`, padding 24dp, `tools:context` | OK | `res/layout/fragment_planta.xml:13-19` |
| `tvTitulo` con `planta_titulo` y `HeadlineSmall` | OK | `res/layout/fragment_planta.xml:21-27` |
| `rvPlantas` (`0dp`, `weight=1`, `marginTop=16dp`, `tools:listitem`, `tools:itemCount="4"`) | OK | `res/layout/fragment_planta.xml:29-36` |
| `item_planta.xml`: `MaterialCardView` `Filled`, `LinearLayout` horizontal con padding 16dp | OK | `res/layout/item_planta.xml:2-14` |
| `ivFoto` 64dp con `@mipmap/ic_launcher` y `planta_foto_descripcion` | OK | `res/layout/item_planta.xml:16-21` |
| `tvNombre` (`TitleMedium`), `tvPrecio` y `tvDisponibilidad` (`BodyMedium`) con `tools:text` | OK | `res/layout/item_planta.xml:30-52` |
| Layouts nuevos sin textos fijos ni `@{...}` | OK | `grep` en `fragment_planta.xml` e `item_planta.xml`: sin resultados |
| `btnDevCatalogo` justo después de `btnDevClientes`, con comentario TEMPORAL-DISEÑO | OK | `res/layout/fragment_dashboard.xml:266-274` |
| Listener temporal en `DashboardFragment` con comentario TEMPORAL-DISEÑO | OK | `ui/dashboard/DashboardFragment.kt:42-45` |
| `btnDevClientes` y su listener intactos | OK | `git diff`: solo inserciones en `DashboardFragment.kt` y `fragment_dashboard.xml` |
| Destino `plantaFragment` al final de `nav_graph.xml` | OK | `res/navigation/nav_graph.xml:85-89` |
| Acción `action_dev_dashboard_to_planta` en `dashboardFragment` con comentario TEMPORAL-DISEÑO | OK | `res/navigation/nav_graph.xml:32-35` |
| IDs, acciones y argumentos existentes intactos | OK | `git diff` de `nav_graph.xml`: 11 inserciones, 0 borrados |
| Strings nuevos (`planta_titulo`, `planta_foto_descripcion`, `planta_disponible`, `planta_agotada`, `dev_btn_catalogo`) | OK | `res/values/strings.xml:57-62` |
| Strings existentes sin modificar | OK | `git diff` de `strings.xml`: 6 inserciones, 0 borrados |
| `grep TEMPORAL-DISEÑO`: 4 puntos más (de 12 a 16) | OK | `DashboardFragment.kt:42`, `fragment_dashboard.xml:266`, `nav_graph.xml:32`, `strings.xml:61` |
| `grep dev_`: 3 elementos temporales nuevos | OK | `btnDevCatalogo`, `action_dev_dashboard_to_planta`, `dev_btn_catalogo` |
| Pendiente de borrado agregado a `CLAUDE.md` | OK | `CLAUDE.md:71` |
| Fila del módulo 5 en la tabla de estado | OK | `CLAUDE.md:81` |
| Archivos no listados sin tocar | OK | `git status`: solo los archivos de la tarea |
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug --rerun-tasks`: BUILD SUCCESSFUL, sin warnings |

### Archivos creados
- `app/src/main/java/com/example/triplejardines7/ui/planta/PlantaViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/planta/PlantaFragment.kt`
- `app/src/main/res/layout/fragment_planta.xml`
- `app/src/main/res/layout/item_planta.xml`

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
- **`planta_agotada` sin uso:** la tarea lo pedía, pero solo cabe un `tools:text` por vista y se usó `planta_disponible`. Queda reservado para la etapa lógica (disponible o agotada según el stock).
- **Alineación de la fila:** `item_planta.xml` lleva `gravity="center_vertical"` y la columna de texto usa `0dp` con `weight=1` y `marginStart="16dp"`. La tarea no lo detallaba; sirve para que la foto y el texto queden alineados.
- **`CLAUDE.md:59` dice "La app cubre hoy los módulos 1 a 4":** no se cambió porque la tarea solo autorizaba tocar "Pendientes de borrado" y la tabla de estado. Conviene actualizarlo en una tarea próxima.
- **Pendiente de revisión manual:** que el botón "Catálogo" abra la lista. La pantalla se verá vacía en el dispositivo, porque las filas de ejemplo (`tools:`) solo aparecen en la vista previa del editor.
- No se hizo commit.
