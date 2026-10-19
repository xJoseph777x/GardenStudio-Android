# Estados de verificación

## Tarea 19: Agenda de Visitas (maqueta visual)

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| `VisitaViewModel : ViewModel()`, sin constructor, propiedades ni funciones | OK | `ui/visita/VisitaViewModel.kt:6` |
| Comentario de maqueta en el ViewModel | OK | `ui/visita/VisitaViewModel.kt:5` |
| `VisitaViewModel` sin imports de `android.*` | OK | `ui/visita/VisitaViewModel.kt:3` |
| `VisitaFragment`: `FragmentVisitaBinding.inflate` | OK | `ui/visita/VisitaFragment.kt:23` |
| Asigna `binding.viewModel` y `binding.lifecycleOwner = viewLifecycleOwner` | OK | `ui/visita/VisitaFragment.kt:29-30` |
| `by viewModels()` sin `Factory` | OK | `ui/visita/VisitaFragment.kt:16` |
| `onDestroyView` libera `_binding` | OK | `ui/visita/VisitaFragment.kt:33-36` |
| Sin adaptador, navegación ni lógica | OK | `ui/visita/VisitaFragment.kt:1-37` |
| `fragment_visita.xml`: `<layout>` con `<data>` y `viewModel` de tipo `VisitaViewModel` | OK | `res/layout/fragment_visita.xml:2-11` |
| Raíz `LinearLayout` vertical, `?attr/colorSurface`, padding 24dp, `tools:context` | OK | `res/layout/fragment_visita.xml:13-19` |
| `tvTitulo` con `visita_titulo` y `HeadlineSmall` | OK | `res/layout/fragment_visita.xml:21-27` |
| `tilZona` (`ExposedDropdownMenu`, hint `visita_filtro_zona`) con `etZona` (`inputType="none"`) y comentario | OK | `res/layout/fragment_visita.xml:29-44` |
| `rvVisitas` (`0dp`, `weight=1`, `marginTop=16dp`, `tools:listitem`, `tools:itemCount="4"`) | OK | `res/layout/fragment_visita.xml:46-53` |
| `item_visita.xml`: `MaterialCardView` `Filled`, `LinearLayout` vertical con padding 16dp | OK | `res/layout/item_visita.xml:2-13` |
| `tvFechaHora` (`LabelLarge`, `colorPrimary`) con `tools:text` | OK | `res/layout/item_visita.xml:15-21` |
| `tvJardin` (`TitleMedium`, `marginTop=4dp`) con `tools:text` | OK | `res/layout/item_visita.xml:23-30` |
| `tvCliente`, `tvJardinero` y `tvZona` (`BodyMedium`, `colorOnSurfaceVariant`) con `tools:text` | OK | `res/layout/item_visita.xml:32-54` |
| `btnReasignar` (`TextButton`, `gravity=end`) con `visita_reasignar` y comentario de la etapa lógica | OK | `res/layout/item_visita.xml:56-64` |
| Layouts nuevos sin textos fijos ni `@{...}` | OK | `grep` en `fragment_visita.xml` e `item_visita.xml`: sin resultados |
| `btnDevAgenda` justo después de `btnDevInventario`, con comentario TEMPORAL-DISEÑO | OK | `res/layout/fragment_dashboard.xml:286-294` |
| Listener temporal en `DashboardFragment` con comentario TEMPORAL-DISEÑO | OK | `ui/dashboard/DashboardFragment.kt:52-55` |
| Botones y listeners existentes intactos | OK | `git diff`: solo inserciones en `DashboardFragment.kt` (5) y `fragment_dashboard.xml` (10) |
| Destino `visitaFragment` al final de `nav_graph.xml` | OK | `res/navigation/nav_graph.xml:107-111` |
| Acción `action_dev_dashboard_to_visita` en `dashboardFragment` con comentario TEMPORAL-DISEÑO | OK | `res/navigation/nav_graph.xml:42-45` |
| IDs, acciones y argumentos existentes intactos | OK | `git diff` de `nav_graph.xml`: 11 inserciones, 0 borrados |
| Strings nuevos (`visita_titulo`, `visita_filtro_zona`, `visita_reasignar`, `dev_btn_agenda`) | OK | `res/values/strings.xml:67-71` |
| Strings existentes sin modificar | OK | `git diff` de `strings.xml`: 5 inserciones, 0 borrados |
| `grep TEMPORAL-DISEÑO` (sin `.md`): de 20 a 24 marcas | OK | `DashboardFragment.kt:52`, `fragment_dashboard.xml:286`, `nav_graph.xml:42`, `strings.xml:70` |
| `grep dev_`: 3 elementos temporales nuevos | OK | `btnDevAgenda`, `action_dev_dashboard_to_visita`, `dev_btn_agenda` |
| Pendiente de borrado agregado a `CLAUDE.md` | OK | `CLAUDE.md:73` |
| Fila del módulo 7 en la tabla de estado | OK | `CLAUDE.md:85` |
| Línea "La app cubre..." actualizada | OK | `CLAUDE.md:59` |
| Archivos no listados sin tocar | OK | `git status`: solo los archivos de la tarea |
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug`: BUILD SUCCESSFUL, sin warnings |

### Archivos creados
- `app/src/main/java/com/example/triplejardines7/ui/visita/VisitaViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/visita/VisitaFragment.kt`
- `app/src/main/res/layout/fragment_visita.xml`
- `app/src/main/res/layout/item_visita.xml`
- `app/src/main/tareas/19-agenda-visitas-maqueta.md`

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
- **Filtro y Reasignar solo visuales:** se incluyeron porque la referencia los pide para el módulo 7. No llevan listener ni adaptador; el menú de zonas se abre vacío.
- **Prefijo `et` en `etZona`:** el campo es un `MaterialAutoCompleteTextView`, no un `EditText`. Se usó `et` porque la lista de prefijos de `CLAUDE.md` no tiene uno para este tipo de vista.
- **Pendiente de revisión manual:** el botón "Agenda" abre la pantalla con el título y el filtro, pero la lista se verá vacía en el dispositivo. Las filas de ejemplo solo aparecen en la vista previa del editor.
- No se hizo commit.
