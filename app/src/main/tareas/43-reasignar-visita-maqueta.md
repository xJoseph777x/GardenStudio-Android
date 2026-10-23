# Tarea 43: Reasignar visita (maqueta visual)

## Objetivo
Crear la pantalla para reasignar una visita a otro jardinero (módulo 7, Agenda de Visitas) como maqueta de la etapa de diseño. Según la referencia, la agenda "organiza y programa las visitas de mantenimiento asignando jardinero, jardín, fecha, hora y zona" y "permite filtrar por zona y reasignar visitas". Es el destino del botón "Reasignar" que ya tiene cada visita de la lista (tarea 19). La pantalla muestra la visita con su jardinero actual y un menú para elegir el nuevo jardinero, con la nota de que se ofrecen los de la misma zona. Solo diseño: layout listo para DataBinding, valores de ejemplo con `tools:` y sin lógica. Se llega desde la Agenda con un botón temporal; el acceso definitivo (`btnReasignar` de cada fila) es lógica.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/visita/ReasignarVisitaViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/visita/ReasignarVisitaFragment.kt
- app/src/main/res/layout/fragment_reasignar_visita.xml

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/ui/visita/VisitaFragment.kt (solo el listener temporal)
- app/src/main/res/layout/fragment_visita.xml (solo el botón temporal)
- app/src/main/res/navigation/nav_graph.xml (solo el destino nuevo y la acción temporal)
- app/src/main/res/values/strings.xml (solo strings nuevos)
- app/src/main/CLAUDE.md (pendientes de borrado, estado del módulo 7 y nota del botón Reasignar)
- app/src/main/tareas/estados.md (agregar la verificación de esta tarea)

## Archivos que NO se tocan
- `VisitaViewModel.kt`, `item_visita.xml` (su `btnReasignar` se conecta en la etapa lógica), el alta de visita, el registro de visita, otros módulos, repositorios, `domain/`, `AppModule.kt`, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml, Proyecto_Jardineria_Referencia.md.

## Requisitos

### res/layout/fragment_reasignar_visita.xml
- `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.visita.ReasignarVisitaViewModel`.
- Raíz `androidx.core.widget.NestedScrollView` (`fillViewport="true"`, `match_parent`, fondo `?attr/colorSurface`, `tools:context=".ui.visita.ReasignarVisitaFragment"`) con `LinearLayout` vertical y padding 24dp.
- `tvTitulo` con `@string/reasignar_visita_titulo` y `HeadlineSmall`.
- Visita: `MaterialCardView` `cardVisita` (`Widget.Material3.CardView.Filled`, `marginTop="16dp"`) con `LinearLayout` vertical (padding 16dp), como `item_visita.xml`: `tvFechaHora` (`LabelLarge`, `colorPrimary`, `tools:text="Lun 20 oct · 09:00"`), `tvJardin` (`TitleMedium`, `marginTop="4dp"`, `tools:text="Nombre del jardín"`), `tvZona` (`BodyMedium`, `colorOnSurfaceVariant`, `tools:text="Zona"`). Comentario: `<!-- Datos de la visita: se enlazan en la etapa lógica. -->`.
- `tvSeccionActual` (`TitleSmall`, `colorOnSurfaceVariant`, `marginTop="24dp"`, `@string/reasignar_visita_seccion_actual`) y `tvJardineroActual` (`BodyLarge`, `colorOnSurface`, `marginTop="8dp"`, `tools:text="Jardinero asignado"`).
- `tvSeccionNuevo` (`TitleSmall`, `colorOnSurfaceVariant`, `marginTop="24dp"`, `@string/reasignar_visita_seccion_nuevo`) y `tilJardinero` / `etJardinero` (`OutlinedBox.ExposedDropdownMenu`, `MaterialAutoCompleteTextView` con `inputType="none"`, `marginTop="16dp"`, hint `@string/reasignar_visita_jardinero`, `helperText` `@string/reasignar_visita_jardinero_ayuda`). Comentario: `<!-- Jardineros disponibles en la zona de la visita: se cargan en la etapa lógica. -->`.
- `btnConfirmar` (`Widget.Material3.Button`, `match_parent`, `marginTop="24dp"`, `textAllCaps="false"`) con `@string/reasignar_visita_confirmar`. Sin `onClick` ni listener.
- Sin textos fijos ni `@{...}` a propiedades.

### ui/visita/ReasignarVisitaViewModel.kt
- `class ReasignarVisitaViewModel : ViewModel()`, sin constructor, propiedades ni funciones. Sin imports de android.*.
- Comentario: `// Maqueta de diseño: el estado, la visita, los jardineros disponibles y la reasignación llegan en la etapa lógica.`

### ui/visita/ReasignarVisitaFragment.kt
- Mismo patrón que `VisitaFormFragment`: `FragmentReasignarVisitaBinding.inflate`, `binding.viewModel`, `binding.lifecycleOwner = viewLifecycleOwner`, `by viewModels()` y `_binding = null` en `onDestroyView`.

### Acceso temporal desde la Agenda
- `fragment_visita.xml`: agregar después de `btnDevRegistrarVisita` un `MaterialButton` `btnDevReasignarVisita` (`Widget.Material3.Button`, `marginTop="16dp"`, `textAllCaps="false"`) con `@string/dev_btn_reasignar_visita` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- `VisitaFragment.kt`: listener directo `findNavController().navigate(R.id.action_dev_visita_to_reasignar_visita)` con comentario `// TEMPORAL-DISEÑO: borrar en etapa lógica`.

### res/navigation/nav_graph.xml
- Destino `reasignarVisitaFragment` (`ui.visita.ReasignarVisitaFragment`, label `@string/reasignar_visita_titulo`, `tools:layout="@layout/fragment_reasignar_visita"`) al final del archivo.
- En `visitaFragment`, acción `action_dev_visita_to_reasignar_visita` con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.

### res/values/strings.xml
- Agregar: `reasignar_visita_titulo` ("Reasignar visita"), `reasignar_visita_seccion_actual` ("Jardinero actual"), `reasignar_visita_seccion_nuevo` ("Nuevo jardinero"), `reasignar_visita_jardinero` ("Jardinero"), `reasignar_visita_jardinero_ayuda` ("Se muestran los jardineros de la zona de la visita"), `reasignar_visita_confirmar` ("Confirmar reasignación") y `dev_btn_reasignar_visita` ("Reasignar visita", con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`).

### CLAUDE.md
- En "Pendientes de borrado": Agenda a Reasignar visita: `action_dev_visita_to_reasignar_visita`, `btnDevReasignarVisita`, `dev_btn_reasignar_visita` y su listener en `VisitaFragment`.
- Fila del módulo 7: tareas "19, 20, 43" y estado "Maqueta de lista (tarea 19), con filtro por zona y botón Reasignar solo visuales, alta de visita (tarea 20) y reasignar visita (tarea 43). Sin lógica."
- En "Pendientes y decisiones abiertas": **Botón Reasignar:** en la etapa lógica, `btnReasignar` de cada fila de la Agenda (`item_visita.xml`) abre esta pantalla con el id de la visita.

## Restricciones
- Solo la reasignación de jardinero. No cambiar fecha, hora ni jardín (eso sería editar la visita, otra pantalla).
- No crear BindingAdapter ni agregar librerías. No inventar propiedades en el ViewModel.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`).
- Desde la Agenda, el botón "Reasignar visita" abre la pantalla con la visita, el jardinero actual, el menú del nuevo jardinero y el botón Confirmar (que no hace nada).
- `grep TEMPORAL-DISEÑO` (sin contar los `.md`) pasa de 116 a 120 marcas.
- El layout nuevo no tiene textos fijos ni `@{...}`.
