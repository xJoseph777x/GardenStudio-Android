# Tarea 42: Historial de un jardinero (maqueta visual)

## Objetivo
Crear la pantalla del historial de un jardinero (módulo 11, Valoración de Jardineros) como maqueta de la etapa de diseño. Según la referencia, "el administrador consulta el ranking y el historial de cada jardinero", y cada calificación es de "1 a 5 con comentario opcional" y "está vinculada a una visita específica". La pantalla muestra un resumen del jardinero (promedio con estrellas, número de calificaciones y de visitas) y la lista de calificaciones recibidas, cada una con su fecha, jardín, estrellas y comentario. Solo diseño: layout listo para DataBinding, valores de ejemplo con `tools:` y sin lógica. Se llega desde el Ranking con un botón temporal.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/calificacion/HistorialJardineroViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/calificacion/HistorialJardineroFragment.kt
- app/src/main/res/layout/fragment_historial_jardinero.xml
- app/src/main/res/layout/item_calificacion_visita.xml

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/ui/calificacion/CalificacionFragment.kt (solo el listener temporal)
- app/src/main/res/layout/fragment_calificacion.xml (solo el botón temporal)
- app/src/main/res/navigation/nav_graph.xml (solo el destino nuevo y la acción temporal)
- app/src/main/res/values/strings.xml (solo strings nuevos)
- app/src/main/CLAUDE.md (pendientes de borrado, estado del módulo 11 y nota del prefijo `rbPromedio`)
- app/src/main/tareas/estados.md (agregar la verificación de esta tarea)

## Archivos que NO se tocan
- `CalificacionViewModel.kt`, `item_calificacion_jardinero.xml` (tarea 26, incluido su ID `rbPromedio`), la pantalla de calificar visita, otros módulos, repositorios, `domain/`, `AppModule.kt`, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml, Proyecto_Jardineria_Referencia.md.

## Requisitos

### res/layout/fragment_historial_jardinero.xml
- `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.calificacion.HistorialJardineroViewModel`.
- Raíz `androidx.core.widget.NestedScrollView` (`fillViewport="true"`, `match_parent`, fondo `?attr/colorSurface`, `tools:context=".ui.calificacion.HistorialJardineroFragment"`) con `LinearLayout` vertical y padding 24dp.
- `tvTitulo` con `@string/historial_jardinero_titulo` y `HeadlineSmall`.
- Resumen: `MaterialCardView` `cardResumen` (`Widget.Material3.CardView.Elevated`, `marginTop="16dp"`) con `LinearLayout` vertical (padding 16dp):
  - `tvJardinero` (`TitleLarge`, `tools:text="Jardinero"`).
  - Fila (`LinearLayout` horizontal, `gravity="center_vertical"`, `marginTop="8dp"`): `tvPromedio` (`HeadlineSmall`, `colorOnSurface`, `tools:text="0.0"`) y `ratingPromedio` (`RatingBar`, `?android:attr/ratingBarStyleSmall`, `marginStart="8dp"`, `isIndicator="true"`, `numStars="5"`, `stepSize="0.1"`, `tools:rating="4.5"`), como el ranking.
  - `tvCantidad` (`BodyMedium`, `colorOnSurfaceVariant`, `marginTop="4dp"`, `tools:text="0 calificaciones"`) y `tvVisitas` (`BodyMedium`, `colorOnSurfaceVariant`, `tools:text="0 visitas realizadas"`).
  - Comentario: `<!-- Resumen del jardinero: lo calcula el ViewModel en la etapa lógica. -->`.
- `tvSeccionCalificaciones` (`TitleSmall`, `colorOnSurfaceVariant`, `marginTop="24dp"`, `@string/historial_jardinero_seccion_calificaciones`) y `RecyclerView` `rvCalificaciones` (`wrap_content`, `nestedScrollingEnabled="false"`, `marginTop="8dp"`, `tools:listitem="@layout/item_calificacion_visita"`, `tools:itemCount="3"`).
- Sin textos fijos ni `@{...}` a propiedades.

### res/layout/item_calificacion_visita.xml
- `MaterialCardView` `Widget.Material3.CardView.Filled`, `marginBottom="8dp"`, con `LinearLayout` vertical y padding 16dp:
  - Fila (`LinearLayout` horizontal, `gravity="center_vertical"`): `tvFecha` (`0dp`, peso 1, `LabelLarge`, `?attr/colorPrimary`, `tools:text="20 oct 2026"`) y `ratingCalificacion` (`RatingBar`, `?android:attr/ratingBarStyleSmall`, `isIndicator="true"`, `numStars="5"`, `stepSize="1"`, `tools:rating="5"`).
  - `tvJardin` (`TitleSmall`, `colorOnSurface`, `marginTop="4dp"`, `tools:text="Nombre del jardín"`).
  - `tvComentario` (`BodyMedium`, `colorOnSurfaceVariant`, `marginTop="4dp"`, `maxLines="3"`, `ellipsize="end"`, `tools:text="Comentario del cliente"`). Comentario: `<!-- Comentario opcional: se oculta si viene vacío en la etapa lógica. -->`.

### ui/calificacion/HistorialJardineroViewModel.kt
- `class HistorialJardineroViewModel : ViewModel()`, sin constructor, propiedades ni funciones. Sin imports de android.*.
- Comentario: `// Maqueta de diseño: el estado, el resumen y las calificaciones del jardinero llegan en la etapa lógica.`

### ui/calificacion/HistorialJardineroFragment.kt
- Mismo patrón que `CalificarVisitaFragment`: `FragmentHistorialJardineroBinding.inflate`, `binding.viewModel`, `binding.lifecycleOwner = viewLifecycleOwner`, `by viewModels()` y `_binding = null` en `onDestroyView`.

### Acceso temporal desde el Ranking
- `fragment_calificacion.xml`: agregar después de `btnDevCalificarVisita` un `MaterialButton` `btnDevHistorialJardinero` (`Widget.Material3.Button`, `marginTop="16dp"`, `textAllCaps="false"`) con `@string/dev_btn_historial_jardinero` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- `CalificacionFragment.kt`: listener directo `findNavController().navigate(R.id.action_dev_calificacion_to_historial_jardinero)` con comentario `// TEMPORAL-DISEÑO: borrar en etapa lógica`.

### res/navigation/nav_graph.xml
- Destino `historialJardineroFragment` (`ui.calificacion.HistorialJardineroFragment`, label `@string/historial_jardinero_titulo`, `tools:layout="@layout/fragment_historial_jardinero"`) al final del archivo.
- En `calificacionFragment`, acción `action_dev_calificacion_to_historial_jardinero` con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.

### res/values/strings.xml
- Agregar: `historial_jardinero_titulo` ("Historial del jardinero"), `historial_jardinero_seccion_calificaciones` ("Calificaciones recibidas") y `dev_btn_historial_jardinero` ("Historial de un jardinero", con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`).

### CLAUDE.md
- En "Pendientes de borrado": Ranking a Historial del jardinero: `action_dev_calificacion_to_historial_jardinero`, `btnDevHistorialJardinero`, `dev_btn_historial_jardinero` y su listener en `CalificacionFragment`.
- Fila del módulo 11: tareas "26, 29, 42" y estado "Maqueta del ranking de jardineros (tarea 26), calificar visita (tarea 29) e historial del jardinero (tarea 42). Solo visuales. Sin lógica ni notificación."
- En "Pendientes y decisiones abiertas": **Prefijo de `rbPromedio`:** en `item_calificacion_jardinero.xml` (tarea 26) la RatingBar usa `rb`, que es el prefijo de RadioButton. Desde la tarea 29 las RatingBar usan `ratingX`. Renombrar a `ratingPromedio` cuando se toque esa fila.

## Restricciones
- Solo el historial. No conectar el clic de una fila del ranking (es lógica).
- No renombrar `rbPromedio` (solo se reporta).
- No crear BindingAdapter ni agregar librerías. No inventar propiedades en el ViewModel. No calcular el promedio en el XML.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`).
- Desde el Ranking, el botón "Historial de un jardinero" abre la pantalla con el resumen y la lista de calificaciones.
- `grep TEMPORAL-DISEÑO` (sin contar los `.md`) pasa de 112 a 116 marcas.
- Los layouts nuevos no tienen textos fijos ni `@{...}`.
