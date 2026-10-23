# Tarea 40: Alta de planta (maqueta visual)

## Objetivo
Crear la pantalla para registrar una planta en el catálogo (módulo 5) como maqueta de la etapa de diseño, con el mismo patrón que las altas anteriores. Según la referencia, el catálogo guarda "nombre, foto, precio, disponibilidad, cuidados, riego, poda y fertilización". El formulario pide la foto, el nombre, el precio y los cuatro textos de cuidado, que son los mismos bloques del detalle (tarea 39). La disponibilidad no se captura, porque "depende del stock" del Inventario; la temporada tampoco, porque está pendiente de decisión. Solo diseño: layout listo para DataBinding y sin lógica de guardado. Se llega desde el Catálogo con un botón temporal.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/planta/PlantaFormViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/planta/PlantaFormFragment.kt
- app/src/main/res/layout/fragment_planta_form.xml

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/ui/planta/PlantaFragment.kt (solo el listener temporal)
- app/src/main/res/layout/fragment_planta.xml (solo el botón temporal)
- app/src/main/res/navigation/nav_graph.xml (solo el destino nuevo y la acción temporal)
- app/src/main/res/values/strings.xml (solo strings nuevos)
- app/src/main/CLAUDE.md (pendientes de borrado y estado del módulo 5)
- app/src/main/tareas/estados.md (agregar la verificación de esta tarea)

## Archivos que NO se tocan
- `PlantaViewModel.kt`, `item_planta.xml`, el detalle de planta, otros módulos, repositorios, `domain/`, `AppModule.kt`, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml, drawables, Proyecto_Jardineria_Referencia.md.

## Requisitos

### res/layout/fragment_planta_form.xml
- `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.planta.PlantaFormViewModel`.
- Raíz `androidx.core.widget.NestedScrollView` (`fillViewport="true"`, `match_parent`, fondo `?attr/colorSurface`, `tools:context=".ui.planta.PlantaFormFragment"`) con `LinearLayout` vertical y padding 24dp.
- `tvTitulo` con `@string/planta_form_titulo` y `HeadlineSmall`.
- Foto: `MaterialCardView` `cardFoto` (`Widget.Material3.CardView.Outlined`, `marginTop="16dp"`, `clickable`/`focusable`) con `LinearLayout` vertical: `ivFoto` (`match_parent` x `160dp`, `scaleType="centerCrop"`, fondo `?attr/colorSurfaceVariant`, `contentDescription="@string/planta_foto_descripcion"`) y `tvAgregarFoto` (`LabelLarge`, `colorPrimary`, centrado, padding 8dp, `@string/planta_form_agregar_foto`). Comentario: `<!-- Selección de foto: se enlaza en la etapa lógica. -->`.
- Encabezados de sección (`TitleSmall`, `colorOnSurfaceVariant`, `marginTop="24dp"`):
  - `tvSeccionDatos` (`@string/planta_form_seccion_datos`): `tilNombre` / `etNombre` (hint `@string/planta_form_nombre`, `inputType="textCapWords"`) y `tilPrecio` / `etPrecio` (hint `@string/planta_form_precio`, `inputType="numberDecimal"`, `prefixText` `@string/planta_form_prefijo_moneda`).
  - `tvSeccionCuidados` (`@string/planta_form_seccion_cuidados`): `tilCuidados` / `etCuidados` (hint `@string/planta_detalle_cuidados`), `tilRiego` / `etRiego` (hint `@string/planta_detalle_riego`), `tilPoda` / `etPoda` (hint `@string/planta_detalle_poda`) y `tilFertilizacion` / `etFertilizacion` (hint `@string/planta_detalle_fertilizacion`). Los cuatro con `inputType="textMultiLine|textCapSentences"`, `minLines="2"` y `gravity="top|start"`. Reutilizan los strings del detalle (tarea 39).
- Todos los `TextInputLayout` con `OutlinedBox` y `marginTop="16dp"`.
- `tvDisponibilidadNota` (`BodySmall`, `colorOnSurfaceVariant`, `marginTop="16dp"`, `@string/planta_form_nota_disponibilidad`).
- `btnGuardar` (`Widget.Material3.Button`, `match_parent`, `marginTop="24dp"`, `textAllCaps="false"`) con `@string/planta_form_guardar`. Sin `onClick` ni listener.
- Sin textos fijos ni `@{...}` a propiedades.

### ui/planta/PlantaFormViewModel.kt
- `class PlantaFormViewModel : ViewModel()`, sin constructor, propiedades ni funciones. Sin imports de android.*.
- Comentario: `// Maqueta de diseño: el estado, la foto y la lógica de guardado llegan en la etapa lógica.`

### ui/planta/PlantaFormFragment.kt
- Mismo patrón que `PlantaDetalleFragment`: `FragmentPlantaFormBinding.inflate`, `binding.viewModel`, `binding.lifecycleOwner = viewLifecycleOwner`, `by viewModels()` y `_binding = null` en `onDestroyView`.

### Acceso temporal desde el Catálogo
- `fragment_planta.xml`: agregar después de `btnDevDetallePlanta` un `MaterialButton` `btnDevNuevaPlanta` (`Widget.Material3.Button`, `marginTop="16dp"`, `textAllCaps="false"`) con `@string/dev_btn_nueva_planta` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- `PlantaFragment.kt`: listener directo `findNavController().navigate(R.id.action_dev_planta_to_planta_form)` con comentario `// TEMPORAL-DISEÑO: borrar en etapa lógica`.

### res/navigation/nav_graph.xml
- Destino `plantaFormFragment` (`ui.planta.PlantaFormFragment`, label `@string/planta_form_titulo`, `tools:layout="@layout/fragment_planta_form"`) al final del archivo.
- En `plantaFragment`, acción `action_dev_planta_to_planta_form` con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.

### res/values/strings.xml
- Agregar: `planta_form_titulo` ("Nueva planta"), `planta_form_agregar_foto` ("Agregar foto"), `planta_form_seccion_datos` ("Datos"), `planta_form_nombre` ("Nombre"), `planta_form_precio` ("Precio"), `planta_form_prefijo_moneda` ("$"), `planta_form_seccion_cuidados` ("Guía de cuidado"), `planta_form_nota_disponibilidad` ("La disponibilidad se calcula con el inventario."), `planta_form_guardar` ("Guardar") y `dev_btn_nueva_planta` ("Nueva planta", con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`).

### CLAUDE.md
- En "Pendientes de borrado": Catálogo a Alta de planta: `action_dev_planta_to_planta_form`, `btnDevNuevaPlanta`, `dev_btn_nueva_planta` y su listener en `PlantaFragment`.
- Fila del módulo 5: tareas "17, 39, 40" y estado "Maqueta de lista (tarea 17), detalle con foto y guía de cuidado (tarea 39) y alta de planta (tarea 40). Sin lógica ni temporada (pendiente de decisión)."

## Restricciones
- Solo el formulario. No capturar disponibilidad ni temporada.
- No crear drawables, selector de imágenes, BindingAdapter ni agregar librerías. No inventar propiedades en el ViewModel.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`).
- Desde el Catálogo, el botón "Nueva planta" abre el formulario con la foto, los datos, la guía de cuidado, la nota y el botón Guardar (que no hace nada).
- `grep TEMPORAL-DISEÑO` (sin contar los `.md`) pasa de 104 a 108 marcas.
- El layout nuevo no tiene textos fijos ni `@{...}`.
