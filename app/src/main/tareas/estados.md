# Estados de verificación

## Tarea 26: Ranking de jardineros (maqueta visual)

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| `CalificacionViewModel : ViewModel()`, sin constructor, propiedades ni funciones, con comentario de maqueta | OK | `ui/calificacion/CalificacionViewModel.kt:5-6` |
| `CalificacionViewModel` sin imports de `android.*` | OK | `ui/calificacion/CalificacionViewModel.kt:3` |
| `CalificacionFragment`: `FragmentCalificacionBinding.inflate` | OK | `ui/calificacion/CalificacionFragment.kt:23` |
| Asigna `binding.viewModel` y `binding.lifecycleOwner = viewLifecycleOwner` | OK | `ui/calificacion/CalificacionFragment.kt:29-30` |
| `by viewModels()` sin `Factory` | OK | `ui/calificacion/CalificacionFragment.kt:16` |
| `onDestroyView` libera `_binding` | OK | `ui/calificacion/CalificacionFragment.kt:33-36` |
| Sin adaptador, navegación ni lógica | OK | `ui/calificacion/CalificacionFragment.kt:1-37` |
| `fragment_calificacion.xml`: `<layout>` con `<data>` y `viewModel` de tipo `CalificacionViewModel` | OK | `res/layout/fragment_calificacion.xml:1-10` |
| Raíz `LinearLayout` vertical, `?attr/colorSurface`, padding 24dp, `tools:context` | OK | `res/layout/fragment_calificacion.xml:12-18` |
| `tvTitulo` con `calificacion_titulo` y `HeadlineSmall` | OK | `res/layout/fragment_calificacion.xml:20-26` |
| `rvJardineros` (`0dp`, `weight=1`, `marginTop=16dp`, `tools:listitem`, `tools:itemCount="4"`) | OK | `res/layout/fragment_calificacion.xml:28-34` |
| `item_calificacion_jardinero.xml`: `MaterialCardView` `Filled`, `LinearLayout` horizontal, padding 16dp | OK | `res/layout/item_calificacion_jardinero.xml:2-16` |
| `tvPosicion` (`HeadlineSmall`, `colorPrimary`, `minWidth=40dp`) con comentario | OK | `res/layout/item_calificacion_jardinero.xml:18-26` |
| Columna central: `tvJardinero` (`TitleMedium`) y `tvCantidad` (`BodyMedium`) | OK | `res/layout/item_calificacion_jardinero.xml:28-47` |
| Columna derecha: `tvPromedio` y `rbPromedio` (`RatingBar` pequeño, `isIndicator`, 5 estrellas, `stepSize=0.1`) | OK | `res/layout/item_calificacion_jardinero.xml:49-72` |
| Layouts nuevos sin textos fijos ni `@{...}` | OK | solo hay `tools:text`/`tools:rating` y el comentario XML de `tvPosicion` |
| `btnDevRanking` después de `btnDevPagos`, con comentario TEMPORAL-DISEÑO | OK | `res/layout/fragment_dashboard.xml:316-325` |
| Listener temporal en `DashboardFragment` con comentario TEMPORAL-DISEÑO (imports ya existían) | OK | `ui/dashboard/DashboardFragment.kt:67-70` |
| Acción `action_dev_dashboard_to_calificacion` en `dashboardFragment` con comentario | OK | `res/navigation/nav_graph.xml:57-60` |
| Destino `calificacionFragment` al final de `nav_graph.xml` | OK | `res/navigation/nav_graph.xml:189-193` |
| IDs, acciones y argumentos existentes intactos | OK | solo se insertaron líneas en `nav_graph.xml` |
| Strings nuevos (`calificacion_titulo`, `dev_btn_ranking`) | OK | `res/values/strings.xml:123-125` |
| `grep TEMPORAL-DISEÑO` (sin `.md`): de 48 a 52 marcas | OK | `fragment_dashboard.xml`, `DashboardFragment.kt`, `nav_graph.xml`, `strings.xml` |
| Pendiente de borrado agregado a `CLAUDE.md` | OK | `CLAUDE.md:80` |
| Módulos 5 a 11 en maqueta y fila del módulo 11 en `CLAUDE.md` | OK | `CLAUDE.md:59`, `CLAUDE.md:96` |
| Archivos no listados sin tocar | OK | `git status`: solo los archivos de la tarea |
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug`: BUILD SUCCESSFUL, sin `w:`/`e:` |

### Archivos creados
- `app/src/main/java/com/example/triplejardines7/ui/calificacion/CalificacionViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/calificacion/CalificacionFragment.kt`
- `app/src/main/res/layout/fragment_calificacion.xml`
- `app/src/main/res/layout/item_calificacion_jardinero.xml`
- `app/src/main/tareas/26-ranking-jardineros-maqueta.md`

### Archivos modificados
- `app/src/main/java/com/example/triplejardines7/ui/dashboard/DashboardFragment.kt`
- `app/src/main/res/layout/fragment_dashboard.xml`
- `app/src/main/res/navigation/nav_graph.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/CLAUDE.md`
- `app/src/main/tareas/estados.md`

### Archivos eliminados
- Ninguno.

### Desviaciones / notas
- **Estrellas:** se usa el `RatingBar` estándar de Android (indicador, sin librerías nuevas) junto al promedio en texto.
- **Paquete `ui/calificacion`:** sigue `UI_Calificacion` de la referencia; las tareas 27 (calificar visita) y 28 (historial) lo reutilizarán.
- **Pendiente de revisión manual:** el botón "Ranking de jardineros" abre la pantalla con el título; la lista se verá vacía en el dispositivo. Las filas de ejemplo solo aparecen en la vista previa del editor.
- No se hizo commit.
