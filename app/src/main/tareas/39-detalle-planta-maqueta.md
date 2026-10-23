# Tarea 39: Detalle de planta (maqueta visual)

## Objetivo
Crear la pantalla de detalle de una planta del catálogo (módulo 5) como maqueta de la etapa de diseño. Según la referencia, el catálogo guarda de cada especie "nombre, foto, precio, disponibilidad, cuidados, riego, poda y fertilización". La lista de la tarea 17 solo muestra nombre, precio y disponibilidad; esta pantalla muestra la foto grande y la información de cuidado completa. La temporada no se incluye porque la referencia la deja como "mejora pendiente de decisión". Solo diseño: layout listo para DataBinding, valores de ejemplo con `tools:` y sin lógica. Se llega desde el Catálogo con un botón temporal.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/planta/PlantaDetalleViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/planta/PlantaDetalleFragment.kt
- app/src/main/res/layout/fragment_planta_detalle.xml

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/ui/planta/PlantaFragment.kt (solo el listener temporal y sus imports)
- app/src/main/res/layout/fragment_planta.xml (solo el botón temporal)
- app/src/main/res/navigation/nav_graph.xml (solo el destino nuevo y la acción temporal)
- app/src/main/res/values/strings.xml (solo strings nuevos)
- app/src/main/CLAUDE.md (pendientes de borrado y estado del módulo 5)
- app/src/main/tareas/estados.md (agregar la verificación de esta tarea)

## Archivos que NO se tocan
- `PlantaViewModel.kt`, `item_planta.xml`, otros módulos, repositorios, `domain/`, `AppModule.kt`, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml, drawables, Proyecto_Jardineria_Referencia.md.

## Requisitos

### res/layout/fragment_planta_detalle.xml
- `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.planta.PlantaDetalleViewModel`.
- Raíz `androidx.core.widget.NestedScrollView` (`fillViewport="true"`, `match_parent`, fondo `?attr/colorSurface`, `tools:context=".ui.planta.PlantaDetalleFragment"`) con `LinearLayout` vertical y padding 24dp.
- `tvTitulo` con `@string/planta_detalle_titulo` y `HeadlineSmall`.
- Foto: `MaterialCardView` `cardFoto` (`Widget.Material3.CardView.Filled`, `marginTop="16dp"`) con `ImageView` `ivFoto` (`match_parent` x `200dp`, `scaleType="centerCrop"`, fondo `?attr/colorSurfaceVariant`, `contentDescription="@string/planta_foto_descripcion"`, el string existente). Comentario: `<!-- Foto de la planta: se carga en la etapa lógica. -->`.
- `tvNombre` (`TitleLarge`, `colorOnSurface`, `marginTop="16dp"`, `tools:text="Nombre de la planta"`).
- Fila (`LinearLayout` horizontal, `gravity="center_vertical"`, `marginTop="4dp"`): `tvPrecio` (`0dp`, peso 1, `TitleMedium`, `?attr/colorPrimary`, `tools:text="$0.00"`) y `tvDisponibilidad` (`LabelLarge`, `colorOnSurfaceVariant`, `tools:text="@string/planta_disponible"`, como `item_planta.xml`). Comentario: `<!-- Disponibilidad según el inventario: se enlaza en la etapa lógica. -->`.
- `tvSeccionCuidados` (`TitleSmall`, `colorOnSurfaceVariant`, `marginTop="24dp"`, `@string/planta_detalle_seccion_cuidados`).
- `MaterialCardView` `cardCuidados` (`Filled`, `marginTop="8dp"`) con `LinearLayout` vertical (padding 16dp) y cuatro bloques. Cada bloque: etiqueta (`LabelLarge`, `colorOnSurfaceVariant`) y valor (`BodyMedium`, `colorOnSurface`, `tools:text`). Entre bloques, `marginTop="12dp"` en la etiqueta:
  - `tvCuidadosEtiqueta` (`@string/planta_detalle_cuidados`) y `tvCuidados` (`tools:text="Luz, temperatura y suelo recomendados"`).
  - `tvRiegoEtiqueta` (`@string/planta_detalle_riego`) y `tvRiego` (`tools:text="Frecuencia y cantidad de riego"`).
  - `tvPodaEtiqueta` (`@string/planta_detalle_poda`) y `tvPoda` (`tools:text="Época y tipo de poda"`).
  - `tvFertilizacionEtiqueta` (`@string/planta_detalle_fertilizacion`) y `tvFertilizacion` (`tools:text="Tipo de fertilizante y frecuencia"`).
- Sin textos fijos ni `@{...}` a propiedades.

### ui/planta/PlantaDetalleViewModel.kt
- `class PlantaDetalleViewModel : ViewModel()`, sin constructor, propiedades ni funciones. Sin imports de android.*.
- Comentario: `// Maqueta de diseño: el estado, la planta, su foto y sus cuidados llegan en la etapa lógica.`

### ui/planta/PlantaDetalleFragment.kt
- Mismo patrón que `PlantaFragment`: `FragmentPlantaDetalleBinding.inflate`, `binding.viewModel`, `binding.lifecycleOwner = viewLifecycleOwner`, `by viewModels()` y `_binding = null` en `onDestroyView`.

### Acceso temporal desde el Catálogo
- `fragment_planta.xml`: agregar después de `rvPlantas` un `MaterialButton` `btnDevDetallePlanta` (`Widget.Material3.Button`, `marginTop="16dp"`, `textAllCaps="false"`) con `@string/dev_btn_detalle_planta` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- `PlantaFragment.kt`: listener directo `findNavController().navigate(R.id.action_dev_planta_to_planta_detalle)` con comentario `// TEMPORAL-DISEÑO: borrar en etapa lógica`. Agregar imports (`R`, `findNavController`).

### res/navigation/nav_graph.xml
- Destino `plantaDetalleFragment` (`ui.planta.PlantaDetalleFragment`, label `@string/planta_detalle_titulo`, `tools:layout="@layout/fragment_planta_detalle"`) al final del archivo.
- Convertir `plantaFragment` en elemento con hijos y agregarle la acción `action_dev_planta_to_planta_detalle` con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.

### res/values/strings.xml
- Agregar: `planta_detalle_titulo` ("Detalle de la planta"), `planta_detalle_seccion_cuidados` ("Guía de cuidado"), `planta_detalle_cuidados` ("Cuidados"), `planta_detalle_riego` ("Riego"), `planta_detalle_poda` ("Poda"), `planta_detalle_fertilizacion` ("Fertilización") y `dev_btn_detalle_planta` ("Ver detalle", con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`).

### CLAUDE.md
- En "Pendientes de borrado": Catálogo a Detalle de planta: `action_dev_planta_to_planta_detalle`, `btnDevDetallePlanta`, `dev_btn_detalle_planta` y su listener en `PlantaFragment`.
- Fila del módulo 5: tareas "17, 39" y estado "Maqueta de lista (tarea 17) y de detalle con foto y guía de cuidado (tarea 39). Sin lógica ni temporada (pendiente de decisión)."

## Restricciones
- Solo el detalle. No agregar temporada (decisión pendiente en la referencia) ni el alta de planta (otra tarea).
- No crear drawables, BindingAdapter ni agregar librerías. No inventar propiedades en el ViewModel.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`).
- Desde el Catálogo, el botón "Ver detalle" abre la pantalla con la foto, nombre, precio, disponibilidad y la guía de cuidado.
- `grep TEMPORAL-DISEÑO` (sin contar los `.md`) pasa de 100 a 104 marcas.
- El layout nuevo no tiene textos fijos ni `@{...}`.
