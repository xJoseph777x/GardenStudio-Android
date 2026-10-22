# Tarea 26: Ranking de jardineros (maqueta visual)

## Objetivo
Crear la pantalla de ranking de jardineros (módulo 11, `UI_Calificacion`) como maqueta de la etapa de diseño, con el mismo patrón de las tareas 22, 24 y 25: layout listo para DataBinding, filas de ejemplo con `tools:` y sin lógica. Según la referencia, "el administrador consulta el ranking y el historial de cada jardinero". Esta tarea cubre solo el ranking: título y lista ordenada de jardineros. Cada fila muestra posición, nombre del jardinero, promedio de estrellas y número de calificaciones. Se llega desde el Dashboard con un botón temporal.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/calificacion/CalificacionViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/calificacion/CalificacionFragment.kt
- app/src/main/res/layout/fragment_calificacion.xml
- app/src/main/res/layout/item_calificacion_jardinero.xml

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/ui/dashboard/DashboardFragment.kt (solo el listener temporal)
- app/src/main/res/layout/fragment_dashboard.xml (solo el botón temporal)
- app/src/main/res/navigation/nav_graph.xml (solo el destino nuevo y la acción temporal)
- app/src/main/res/values/strings.xml (solo strings nuevos)
- app/src/main/CLAUDE.md (pendientes de borrado y estado del módulo 11)
- app/src/main/tareas/estados.md (reemplazar con la verificación de esta tarea)

## Archivos que NO se tocan
- Módulos 1 a 10, `DashboardViewModel.kt`, repositorios, `domain/`, `AppModule.kt`, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml, Proyecto_Jardineria_Referencia.md.

## Requisitos

### res/layout/fragment_calificacion.xml
- `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.calificacion.CalificacionViewModel`.
- Raíz `LinearLayout` vertical, `match_parent`, fondo `?attr/colorSurface`, padding 24dp, `tools:context=".ui.calificacion.CalificacionFragment"`.
- `tvTitulo` con `@string/calificacion_titulo` y `HeadlineSmall`.
- `RecyclerView` `rvJardineros` (`0dp` de alto, `layout_weight="1"`, `marginTop="16dp"`) con `tools:listitem="@layout/item_calificacion_jardinero"` y `tools:itemCount="4"`.
- Sin `@{...}` a propiedades.

### res/layout/item_calificacion_jardinero.xml
- `MaterialCardView` `Widget.Material3.CardView.Filled`, como `item_pedido.xml`, con `marginBottom="8dp"` y `LinearLayout` horizontal, `gravity="center_vertical"`, padding 16dp.
- `tvPosicion`: `wrap_content`, `HeadlineSmall`, `?attr/colorPrimary`, `minWidth="40dp"`, `tools:text="1"`. Comentario XML: `<!-- Posición en el ranking: se enlaza en la etapa lógica. -->`.
- Columna central (`LinearLayout` vertical, `0dp`, `layout_weight="1"`):
  - `tvJardinero`: `TitleMedium`, `colorOnSurface`, `tools:text="Jardinero"`.
  - `tvCantidad`: `BodyMedium`, `colorOnSurfaceVariant`, `tools:text="0 calificaciones"`.
- Columna derecha (`LinearLayout` vertical, `gravity="end"`):
  - `tvPromedio`: `TitleMedium`, `colorOnSurface`, `tools:text="0.0"`.
  - `rbPromedio`: `RatingBar` con `style="?android:attr/ratingBarStyleSmall"`, `isIndicator="true"`, `numStars="5"`, `stepSize="0.1"`, `tools:rating="4.5"`.

### ui/calificacion/CalificacionViewModel.kt
- `class CalificacionViewModel : ViewModel()`, sin constructor, propiedades ni funciones. Sin imports de android.*.
- Comentario: `// Maqueta de diseño: el estado y la carga del ranking llegan en la etapa lógica.`

### ui/calificacion/CalificacionFragment.kt
- Mismo patrón que `PagoFragment`: `FragmentCalificacionBinding.inflate`, `binding.viewModel`, `binding.lifecycleOwner = viewLifecycleOwner`, `by viewModels()` y `_binding = null` en `onDestroyView`.
- Sin adaptador, navegación ni lógica.

### Acceso temporal desde el Dashboard
- `fragment_dashboard.xml`: agregar después de `btnDevPagos` un `MaterialButton` `btnDevRanking` (`Widget.Material3.Button`, `marginTop="16dp"`, `textAllCaps="false"`) con `@string/dev_btn_ranking` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- `DashboardFragment.kt`: listener directo `findNavController().navigate(R.id.action_dev_dashboard_to_calificacion)` con comentario `// TEMPORAL-DISEÑO: borrar en etapa lógica`. Los imports ya existen.

### res/navigation/nav_graph.xml
- Destino `calificacionFragment` (`ui.calificacion.CalificacionFragment`, label `@string/calificacion_titulo`, `tools:layout="@layout/fragment_calificacion"`) al final del archivo.
- Agregar a `dashboardFragment` la acción `action_dev_dashboard_to_calificacion` con destino `calificacionFragment` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- No cambiar IDs, acciones ni argumentos existentes.

### res/values/strings.xml
- Agregar: `calificacion_titulo` ("Ranking de jardineros") y `dev_btn_ranking` ("Ranking de jardineros", con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`).
- No modificar existentes.

### CLAUDE.md
- En "Pendientes de borrado": Dashboard a Ranking: `action_dev_dashboard_to_calificacion`, `btnDevRanking`, `dev_btn_ranking` y su listener en `DashboardFragment`.
- Referencia del dominio: los módulos 5 a 11 están en maqueta de diseño.
- Fila nueva del módulo 11: tarea "26" y estado "Maqueta del ranking de jardineros en diseño (tarea 26). Sin lógica, calificar visita ni historial."

## Restricciones
- Solo el ranking. No crear la pantalla de calificar ni el historial del jardinero (tareas 27 y 28).
- No crear BindingAdapter ni agregar librerías.
- No inventar propiedades en el ViewModel.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`).
- Desde el Dashboard, el botón "Ranking de jardineros" abre la pantalla con el título; la lista se verá vacía en el dispositivo (las filas de ejemplo solo aparecen en la vista previa del editor).
- `grep TEMPORAL-DISEÑO` (sin contar los `.md`) pasa de 48 a 52 marcas.
- Los layouts nuevos no tienen textos fijos ni `@{...}`.
- Al terminar, lista archivos creados, modificados y eliminados, y las desviaciones.
