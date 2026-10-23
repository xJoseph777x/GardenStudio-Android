# Tarea 41: Alta de insumo (maqueta visual)

## Objetivo
Crear la pantalla para registrar un insumo en el inventario (módulo 6) como maqueta de la etapa de diseño, con el mismo patrón que las altas anteriores. Según la referencia, el inventario "controla existencias de todos los insumos: plantas, macetas, tierra, herramientas y fertilizantes" y "genera alertas automáticas cuando un producto baja de su nivel mínimo"; sus clases son `Insumo` y `TipoInsumo`, y se relaciona con el Catálogo ("disponibilidad de planta depende del stock"). El formulario pide nombre, tipo, planta del catálogo (solo para insumos de tipo planta), existencia inicial y nivel mínimo. Solo diseño: layout listo para DataBinding y sin lógica de guardado. Se llega desde el Inventario con un botón temporal.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/insumo/InsumoFormViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/insumo/InsumoFormFragment.kt
- app/src/main/res/layout/fragment_insumo_form.xml

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/ui/insumo/InsumoFragment.kt (solo el listener temporal)
- app/src/main/res/layout/fragment_insumo.xml (solo el botón temporal)
- app/src/main/res/navigation/nav_graph.xml (solo el destino nuevo y la acción temporal)
- app/src/main/res/values/strings.xml (solo strings nuevos)
- app/src/main/CLAUDE.md (pendientes de borrado y estado del módulo 6)
- app/src/main/tareas/estados.md (reemplazar con la verificación de esta tarea)

## Archivos que NO se tocan
- `InsumoViewModel.kt`, `item_insumo.xml`, el historial de movimientos, otros módulos, repositorios, `domain/`, `AppModule.kt`, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml, Proyecto_Jardineria_Referencia.md.

## Requisitos

### res/layout/fragment_insumo_form.xml
- `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.insumo.InsumoFormViewModel`.
- Raíz `androidx.core.widget.NestedScrollView` (`fillViewport="true"`, `match_parent`, fondo `?attr/colorSurface`, `tools:context=".ui.insumo.InsumoFormFragment"`) con `LinearLayout` vertical y padding 24dp.
- `tvTitulo` con `@string/insumo_form_titulo` y `HeadlineSmall`.
- Encabezados de sección (`TitleSmall`, `colorOnSurfaceVariant`, `marginTop="24dp"`):
  - `tvSeccionDatos` (`@string/insumo_form_seccion_datos`):
    - `tilNombre` / `etNombre` (`OutlinedBox`, hint `@string/insumo_form_nombre`, `inputType="textCapSentences"`).
    - `tilTipo` / `etTipo` (menú desplegable, hint `@string/insumo_form_tipo`). Comentario: `<!-- Tipos de insumo (TipoInsumo): se cargan en la etapa lógica. -->`.
    - `tilPlanta` / `etPlanta` (menú desplegable, hint `@string/insumo_form_planta`, `helperText` `@string/insumo_form_planta_ayuda`). Comentario: `<!-- Visibilidad de la planta (solo tipo planta): se enlaza en la etapa lógica. -->`. En la maqueta siempre visible.
  - `tvSeccionExistencias` (`@string/insumo_form_seccion_existencias`): `tilExistencia` / `etExistencia` (hint `@string/insumo_form_existencia`, `inputType="number"`) y `tilMinimo` / `etMinimo` (hint `@string/insumo_form_minimo`, `inputType="number"`), lado a lado en un `LinearLayout` horizontal con `layout_weight="1"` cada uno y 16dp de separación. Debajo, `tvMinimoNota` (`BodySmall`, `colorOnSurfaceVariant`, `marginTop="8dp"`, `@string/insumo_form_nota_minimo`).
- Menús desplegables: `OutlinedBox.ExposedDropdownMenu` + `MaterialAutoCompleteTextView` (`inputType="none"`). Todos los `TextInputLayout` con `marginTop="16dp"`.
- `btnGuardar` (`Widget.Material3.Button`, `match_parent`, `marginTop="24dp"`, `textAllCaps="false"`) con `@string/insumo_form_guardar`. Sin `onClick` ni listener.
- Sin textos fijos ni `@{...}` a propiedades.

### ui/insumo/InsumoFormViewModel.kt
- `class InsumoFormViewModel : ViewModel()`, sin constructor, propiedades ni funciones. Sin imports de android.*.
- Comentario: `// Maqueta de diseño: el estado, las opciones de los menús y la lógica de guardado llegan en la etapa lógica.`

### ui/insumo/InsumoFormFragment.kt
- Mismo patrón que `HistorialInsumoFragment`: `FragmentInsumoFormBinding.inflate`, `binding.viewModel`, `binding.lifecycleOwner = viewLifecycleOwner`, `by viewModels()` y `_binding = null` en `onDestroyView`.

### Acceso temporal desde Inventario
- `fragment_insumo.xml`: agregar después de `btnDevHistorial` un `MaterialButton` `btnDevNuevoInsumo` (`Widget.Material3.Button`, `marginTop="16dp"`, `textAllCaps="false"`) con `@string/dev_btn_nuevo_insumo` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- `InsumoFragment.kt`: listener directo `findNavController().navigate(R.id.action_dev_insumo_to_insumo_form)` con comentario `// TEMPORAL-DISEÑO: borrar en etapa lógica`.

### res/navigation/nav_graph.xml
- Destino `insumoFormFragment` (`ui.insumo.InsumoFormFragment`, label `@string/insumo_form_titulo`, `tools:layout="@layout/fragment_insumo_form"`) al final del archivo.
- En `insumoFragment`, acción `action_dev_insumo_to_insumo_form` con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.

### res/values/strings.xml
- Agregar: `insumo_form_titulo` ("Nuevo insumo"), `insumo_form_seccion_datos` ("Datos"), `insumo_form_nombre` ("Nombre"), `insumo_form_tipo` ("Tipo de insumo"), `insumo_form_planta` ("Planta del catálogo"), `insumo_form_planta_ayuda` ("Solo para insumos de tipo planta"), `insumo_form_seccion_existencias` ("Existencias"), `insumo_form_existencia` ("Existencia inicial"), `insumo_form_minimo` ("Nivel mínimo"), `insumo_form_nota_minimo` ("Se mostrará una alerta cuando la existencia baje del nivel mínimo."), `insumo_form_guardar` ("Guardar") y `dev_btn_nuevo_insumo` ("Nuevo insumo", con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`).

### CLAUDE.md
- En "Pendientes de borrado": Inventario a Alta de insumo: `action_dev_insumo_to_insumo_form`, `btnDevNuevoInsumo`, `dev_btn_nuevo_insumo` y su listener en `InsumoFragment`.
- Fila del módulo 6: tareas "18, 30, 41" y estado "Maqueta de lista (tarea 18), historial de movimientos (tarea 30), con filtro por tipo solo visual, y alta de insumo (tarea 41). Sin lógica."

## Restricciones
- Solo el formulario. No crear el registro de entradas ni ajustes de existencia (el historial ya los muestra).
- No agregar unidad de medida ni precio (la referencia no los pide).
- No crear BindingAdapter ni agregar librerías. No inventar propiedades en el ViewModel.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`).
- Desde Inventario, el botón "Nuevo insumo" abre el formulario con los cinco campos, la nota del nivel mínimo y el botón Guardar (que no hace nada).
- `grep TEMPORAL-DISEÑO` (sin contar los `.md`) pasa de 108 a 112 marcas.
- El layout nuevo no tiene textos fijos ni `@{...}`.
