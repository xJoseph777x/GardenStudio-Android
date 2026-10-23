# Tarea 29: Calificar visita (maqueta visual)

## Objetivo
Crear la pantalla para calificar una visita (módulo 11, Valoración de Jardineros) como maqueta de la etapa de diseño. Según la referencia, "al concluir cada visita el cliente recibe una notificación para calificar el servicio (1 a 5 con comentario opcional)". La pantalla muestra la visita calificada, una calificación de 1 a 5 estrellas, un comentario opcional y el botón Enviar. Solo diseño: layout listo para DataBinding, valores de ejemplo con `tools:` y sin lógica. Se llega desde el Ranking de jardineros con un botón temporal (la notificación es lógica). Requiere que la tarea 26 esté terminada.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/calificacion/CalificarVisitaViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/calificacion/CalificarVisitaFragment.kt
- app/src/main/res/layout/fragment_calificar_visita.xml

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/ui/calificacion/CalificacionFragment.kt (solo el listener temporal y sus imports)
- app/src/main/res/layout/fragment_calificacion.xml (solo el botón temporal)
- app/src/main/res/navigation/nav_graph.xml (solo el destino nuevo y la acción temporal)
- app/src/main/res/values/strings.xml (solo strings nuevos)
- app/src/main/CLAUDE.md (pendientes de borrado, estado del módulo 11 y prefijo `ratingX`)
- app/src/main/tareas/estados.md (reemplazar con la verificación de esta tarea)

## Archivos que NO se tocan
- Módulos 1 a 10, 12 y 13, `CalificacionViewModel.kt`, `item_calificacion_jardinero.xml`, Dashboard, repositorios, `domain/`, `AppModule.kt`, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml, Proyecto_Jardineria_Referencia.md.

## Requisitos

### res/layout/fragment_calificar_visita.xml
- `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.calificacion.CalificarVisitaViewModel`.
- Raíz `androidx.core.widget.NestedScrollView` (`fillViewport="true"`, `match_parent`, fondo `?attr/colorSurface`, `tools:context=".ui.calificacion.CalificarVisitaFragment"`) con `LinearLayout` vertical y padding 24dp.
- `tvTitulo` con `@string/calificar_visita_titulo` y `HeadlineSmall`.
- Resumen de la visita: `MaterialCardView` `cardVisita` (`Widget.Material3.CardView.Filled`, `marginTop="16dp"`) con `tvFechaHora` (`LabelLarge`, `colorPrimary`, `tools:text="Lun 20 oct · 09:00"`), `tvJardin` (`TitleMedium`, `marginTop="4dp"`, `tools:text="Nombre del jardín"`) y `tvJardinero` (`BodyMedium`, `colorOnSurfaceVariant`, `tools:text="Jardinero asignado"`), como en el registro de visita. Comentario: `<!-- Datos de la visita concluida: se enlazan en la etapa lógica. -->`.
- `tvPregunta` (`TitleMedium`, `marginTop="24dp"`, `gravity="center"`) con `@string/calificar_visita_pregunta`.
- `RatingBar` `ratingCalificacion` (`wrap_content`, `layout_gravity="center_horizontal"`, `marginTop="8dp"`, `numStars="5"`, `stepSize="1"`, `rating="0"`). Comentario: `<!-- Calificación de 1 a 5: se enlaza en la etapa lógica. -->`.
- `tilComentario` / `etComentario` (`OutlinedBox`, `marginTop="24dp"`, hint `@string/calificar_visita_comentario`, `inputType="textMultiLine|textCapSentences"`, `minLines="3"`, `gravity="top|start"`).
- `btnEnviar` (`Widget.Material3.Button`, `match_parent`, `marginTop="24dp"`, `textAllCaps="false"`) con `@string/calificar_visita_enviar`. Sin `onClick` ni listener.
- Sin textos fijos ni `@{...}` a propiedades.

### ui/calificacion/CalificarVisitaViewModel.kt
- `class CalificarVisitaViewModel : ViewModel()`, sin constructor, propiedades ni funciones. Sin imports de android.*.
- Comentario: `// Maqueta de diseño: el estado, la visita, la calificación y el envío llegan en la etapa lógica.`

### ui/calificacion/CalificarVisitaFragment.kt
- Mismo patrón que `CalificacionFragment`: `FragmentCalificarVisitaBinding.inflate`, `binding.viewModel`, `binding.lifecycleOwner = viewLifecycleOwner`, `by viewModels()` y `_binding = null` en `onDestroyView`.
- Sin navegación ni lógica.

### Acceso temporal desde el Ranking
- `fragment_calificacion.xml`: agregar después de `rvJardineros` un `MaterialButton` `btnDevCalificarVisita` (`Widget.Material3.Button`, `marginTop="16dp"`, `textAllCaps="false"`) con `@string/dev_btn_calificar_visita` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- `CalificacionFragment.kt`: listener directo `findNavController().navigate(R.id.action_dev_calificacion_to_calificar_visita)` con comentario `// TEMPORAL-DISEÑO: borrar en etapa lógica`. Agregar los imports que falten (`R`, `findNavController`).

### res/navigation/nav_graph.xml
- Destino `calificarVisitaFragment` (`ui.calificacion.CalificarVisitaFragment`, label `@string/calificar_visita_titulo`, `tools:layout="@layout/fragment_calificar_visita"`) al final del archivo.
- Convertir `calificacionFragment` en elemento con hijos y agregarle la acción `action_dev_calificacion_to_calificar_visita` con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.

### res/values/strings.xml
- Agregar: `calificar_visita_titulo` ("Calificar servicio"), `calificar_visita_pregunta` ("¿Cómo calificas el servicio?"), `calificar_visita_comentario` ("Comentario (opcional)"), `calificar_visita_enviar` ("Enviar calificación") y `dev_btn_calificar_visita` ("Calificar visita", con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`).

### CLAUDE.md
- En "Pendientes de borrado": Ranking a Calificar visita: `action_dev_calificacion_to_calificar_visita`, `btnDevCalificarVisita`, `dev_btn_calificar_visita` y su listener en `CalificacionFragment`.
- Fila del módulo 11: tareas "26, 29" y estado "Maqueta del ranking de jardineros (tarea 26) y de calificar visita (tarea 29): estrellas 1 a 5 y comentario opcional, solo visuales. Sin lógica, notificación ni historial."
- En "Patrón de código", agregar `ratingX` a la lista de prefijos de IDs (RatingBar).

## Restricciones
- Solo la pantalla de calificar. No crear la notificación ni el historial del jardinero.
- No crear BindingAdapter ni agregar librerías.
- No inventar propiedades en el ViewModel.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`).
- Desde el Ranking, el botón "Calificar visita" abre la pantalla con la visita, las estrellas, el comentario y el botón Enviar (que no hace nada).
- `grep TEMPORAL-DISEÑO` (sin contar los `.md`) pasa de 60 a 64 marcas.
- El layout nuevo no tiene textos fijos ni `@{...}`.
- Al terminar, lista archivos creados, modificados y eliminados, y las desviaciones.
