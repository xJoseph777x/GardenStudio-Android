# Tarea 20: Alta de visita (maqueta visual)

## Objetivo
Crear la pantalla para programar una visita (módulo 7) como maqueta de la etapa de diseño, con el mismo patrón que el alta de cliente y el alta de jardín (tareas 13 y 14): formulario Material3 con scroll, layout listo para DataBinding y sin lógica de guardado. Según la referencia, la agenda asigna "jardinero, jardín, fecha, hora y zona"; esos son los cinco campos. Jardín, zona y jardinero se eligen de una lista (menú desplegable vacío en la maqueta). Se llega desde la Agenda con un botón temporal. Requiere que la tarea 19 esté terminada.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/visita/VisitaFormViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/visita/VisitaFormFragment.kt
- app/src/main/res/layout/fragment_visita_form.xml

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/ui/visita/VisitaFragment.kt (solo el listener temporal y sus imports)
- app/src/main/res/layout/fragment_visita.xml (solo el botón temporal)
- app/src/main/res/navigation/nav_graph.xml (solo el destino nuevo y la acción temporal)
- app/src/main/res/values/strings.xml (solo strings nuevos)
- app/src/main/CLAUDE.md (pendientes de borrado y estado del módulo 7)
- app/src/main/tareas/estados.md (reemplazar con la verificación de esta tarea)

## Archivos que NO se tocan
- Módulos 1 a 6, `VisitaViewModel.kt`, `item_visita.xml`, Dashboard, repositorios, `domain/`, `AppModule.kt`, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml, Proyecto_Jardineria_Referencia.md.

## Requisitos

### res/layout/fragment_visita_form.xml
- `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.visita.VisitaFormViewModel`.
- Raíz `androidx.core.widget.NestedScrollView` (`fillViewport="true"`, `match_parent`, fondo `?attr/colorSurface`, `tools:context=".ui.visita.VisitaFormFragment"`) con un `LinearLayout` vertical y padding 24dp, como `fragment_cliente_form.xml`.
- `tvTitulo` con `@string/visita_form_titulo` y `TextAppearance.Material3.HeadlineSmall`.
- Encabezados de sección (`TitleSmall`, `colorOnSurfaceVariant`, `marginTop="24dp"`), como en el alta de cliente:
  - `tvSeccionLugar` (`@string/visita_form_seccion_lugar`): `tilJardin` / `etJardin` (hint `@string/visita_form_jardin`) y `tilZona` / `etZona` (hint `@string/visita_form_zona`).
  - `tvSeccionHorario` (`@string/visita_form_seccion_horario`): `tilFecha` / `etFecha` (hint `@string/visita_form_fecha`, `inputType="date"`) y `tilHora` / `etHora` (hint `@string/visita_form_hora`, `inputType="time"`), lado a lado en un `LinearLayout` horizontal con `layout_weight="1"` cada uno y 16dp de separación.
  - `tvSeccionAsignacion` (`@string/visita_form_seccion_asignacion`): `tilJardinero` / `etJardinero` (hint `@string/visita_form_jardinero`).
- Jardín, zona y jardinero: `TextInputLayout` con estilo `Widget.Material3.TextInputLayout.OutlinedBox.ExposedDropdownMenu` y `MaterialAutoCompleteTextView` (`inputType="none"`), como el filtro de la tarea 19. Comentario XML antes de cada uno: `<!-- Opciones: se cargan en la etapa lógica. -->`.
- Fecha y hora: `TextInputLayout` `OutlinedBox` con `TextInputEditText`, como la fecha de nacimiento del alta de cliente.
- Todos los `TextInputLayout` con `marginTop="16dp"`.
- `btnGuardar` (`Widget.Material3.Button`, `marginTop="24dp"`, `textAllCaps="false"`) con `@string/visita_form_guardar`. Sin `onClick` ni listener.
- Sin textos fijos ni `@{...}` a propiedades.

### ui/visita/VisitaFormViewModel.kt
- `class VisitaFormViewModel : ViewModel()`, sin constructor, propiedades ni funciones. Sin imports de android.*.
- Comentario: `// Maqueta de diseño: el estado, las opciones de los menús y la lógica de guardado llegan en la etapa lógica.`

### ui/visita/VisitaFormFragment.kt
- Mismo patrón que `JardinFormFragment`: `FragmentVisitaFormBinding.inflate`, `binding.viewModel`, `binding.lifecycleOwner = viewLifecycleOwner`, `by viewModels()` y `_binding = null` en `onDestroyView`.
- Sin adaptadores, selectores de fecha u hora, navegación ni lógica.

### Acceso temporal desde la Agenda
- `fragment_visita.xml`: agregar después de `rvVisitas` un `MaterialButton` `btnDevNuevaVisita` (`Widget.Material3.Button`, `marginTop="16dp"`, `textAllCaps="false"`) con `@string/dev_btn_nueva_visita` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`, como en `fragment_jardin.xml`.
- `VisitaFragment.kt`: listener directo `findNavController().navigate(R.id.action_dev_visita_to_visita_form)` con comentario `// TEMPORAL-DISEÑO: borrar en etapa lógica`. Agregar los imports que falten (`R`, `findNavController`).

### res/navigation/nav_graph.xml
- Destino `visitaFormFragment` (`ui.visita.VisitaFormFragment`, label `@string/visita_form_titulo`, `tools:layout="@layout/fragment_visita_form"`) al final del archivo.
- Convertir `visitaFragment` en elemento con hijos y agregarle la acción `action_dev_visita_to_visita_form` con destino `visitaFormFragment` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- No cambiar IDs, acciones ni argumentos existentes.

### res/values/strings.xml
- Agregar: `visita_form_titulo` ("Nueva visita"), `visita_form_seccion_lugar` ("Lugar"), `visita_form_jardin` ("Jardín"), `visita_form_zona` ("Zona"), `visita_form_seccion_horario` ("Fecha y hora"), `visita_form_fecha` ("Fecha"), `visita_form_hora` ("Hora"), `visita_form_seccion_asignacion` ("Asignación"), `visita_form_jardinero` ("Jardinero"), `visita_form_guardar` ("Guardar") y `dev_btn_nueva_visita` ("Nueva visita", con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`).
- No modificar existentes.

### CLAUDE.md
- En "Pendientes de borrado": Agenda a Alta de visita: `action_dev_visita_to_visita_form`, `btnDevNuevaVisita`, `dev_btn_nueva_visita` y su listener en `VisitaFragment`.
- Fila del módulo 7: tareas "19, 20" y estado "Maqueta de lista (tarea 19), con filtro por zona y botón Reasignar solo visuales, y de alta de visita (tarea 20). Sin lógica ni pantalla de reasignación."

## Restricciones
- Solo el formulario. No crear la pantalla de reasignación ni el detalle de la visita.
- No crear BindingAdapter, `DatePicker`/`TimePicker` ni agregar librerías.
- No inventar propiedades en el ViewModel.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`).
- Desde la Agenda, el botón "Nueva visita" abre el formulario con los cinco campos y el botón Guardar (que no hace nada).
- `grep TEMPORAL-DISEÑO` (sin contar los `.md`) pasa de 24 a 28 marcas.
- Los layouts nuevos no tienen textos fijos ni `@{...}`.
- Al terminar, lista archivos creados, modificados y eliminados, y las desviaciones.
