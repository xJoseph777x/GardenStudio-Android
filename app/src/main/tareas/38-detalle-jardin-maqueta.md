# Tarea 38: Detalle del jardín con historial de mantenimiento (maqueta visual)

## Objetivo
Crear la pantalla de detalle de un jardín (módulo 4) como maqueta de la etapa de diseño. Según la referencia, el módulo "registra las características físicas de cada jardín y guarda el historial completo de mantenimiento", y "cada visita genera historial en el jardín" (Registro de Visitas). La pantalla muestra los datos del jardín, sus características físicas, el historial de mantenimiento (una fila por visita registrada) y un botón para programar una visita (solo visual). Solo diseño: layout listo para DataBinding, valores de ejemplo con `tools:` y sin lógica. Se llega desde la lista de Jardines con un botón temporal.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/jardin/JardinDetalleViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/jardin/JardinDetalleFragment.kt
- app/src/main/res/layout/fragment_jardin_detalle.xml
- app/src/main/res/layout/item_historial_jardin.xml

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/ui/jardin/JardinFragment.kt (solo el listener temporal)
- app/src/main/res/layout/fragment_jardin.xml (solo el botón temporal)
- app/src/main/res/navigation/nav_graph.xml (solo el destino nuevo y la acción temporal)
- app/src/main/res/values/strings.xml (solo strings nuevos)
- app/src/main/CLAUDE.md (pendientes de borrado, estado del módulo 4 y decisión de características)
- app/src/main/tareas/estados.md (agregar la verificación de esta tarea)

## Archivos que NO se tocan
- `JardinViewModel.kt`, el adaptador, la `Factory` y `ARG_CLIENTE_ID` de `JardinFragment`, el alta de jardín, `domain/Jardin.kt`, otros módulos, repositorios, `AppModule.kt`, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml, Proyecto_Jardineria_Referencia.md.

## Requisitos

### res/layout/fragment_jardin_detalle.xml
- `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.jardin.JardinDetalleViewModel`.
- Raíz `androidx.core.widget.NestedScrollView` (`fillViewport="true"`, `match_parent`, fondo `?attr/colorSurface`, `tools:context=".ui.jardin.JardinDetalleFragment"`) con `LinearLayout` vertical y padding 24dp.
- `tvTitulo` con `@string/jardin_detalle_titulo` y `HeadlineSmall`.
- Datos: `MaterialCardView` `cardDatos` (`Widget.Material3.CardView.Elevated`, `marginTop="16dp"`) con `LinearLayout` vertical (padding 16dp): `tvNombre` (`TitleLarge`, `tools:text="Nombre del jardín"`), `tvDireccion` (`BodyMedium`, `colorOnSurfaceVariant`, `marginTop="4dp"`, `tools:text="Dirección"`) y `tvCliente` (`BodyMedium`, `colorOnSurfaceVariant`, `tools:text="Cliente"`). Comentario: `<!-- Datos del jardín: se enlazan en la etapa lógica. -->`.
- Encabezados de sección (`TitleSmall`, `colorOnSurfaceVariant`, `marginTop="24dp"`):
  - `tvSeccionCaracteristicas` (`@string/jardin_detalle_seccion_caracteristicas`) y `MaterialCardView` `cardCaracteristicas` (`Filled`, `marginTop="8dp"`) con `LinearLayout` vertical (padding 16dp): `tvSuperficie` (`BodyMedium`, `tools:text="Superficie: 0 m²"`), `tvZona` (`BodyMedium`, `tools:text="Zona"`) y `tvDescripcion` (`BodyMedium`, `colorOnSurfaceVariant`, `marginTop="4dp"`, `tools:text="Descripción del terreno, áreas verdes y riego"`). Comentario: `<!-- Características físicas: los campos definitivos se deciden con el modelo Jardin. -->`.
  - `tvSeccionHistorial` (`@string/jardin_detalle_seccion_historial`) y `RecyclerView` `rvHistorial` (`wrap_content`, `nestedScrollingEnabled="false"`, `marginTop="8dp"`, `tools:listitem="@layout/item_historial_jardin"`, `tools:itemCount="3"`). Comentario: `<!-- Historial de mantenimiento (visitas registradas): se carga en la etapa lógica. -->`.
- `btnProgramarVisita` (`Widget.Material3.Button.OutlinedButton`, `match_parent`, `marginTop="24dp"`, `textAllCaps="false"`) con `@string/jardin_detalle_programar_visita`. Comentario: `<!-- Navegación al alta de visita (tarea 20) con este jardín: se enlaza en la etapa lógica. -->`. Sin listener.
- Sin textos fijos ni `@{...}` a propiedades.

### res/layout/item_historial_jardin.xml
- `MaterialCardView` `Widget.Material3.CardView.Filled`, `marginBottom="8dp"`, con `LinearLayout` vertical y padding 16dp:
  - `tvFecha` (`LabelLarge`, `?attr/colorPrimary`, `tools:text="20 oct 2026"`).
  - `tvServicio` (`TitleSmall`, `colorOnSurface`, `marginTop="4dp"`, `tools:text="Tipo de servicio"`).
  - `tvJardinero` (`BodyMedium`, `colorOnSurfaceVariant`, `tools:text="Jardinero"`).
  - `tvObservaciones` (`BodySmall`, `colorOnSurfaceVariant`, `marginTop="4dp"`, `maxLines="2"`, `ellipsize="end"`, `tools:text="Observaciones del registro de visita"`).

### ui/jardin/JardinDetalleViewModel.kt
- `class JardinDetalleViewModel : ViewModel()`, sin constructor, propiedades ni funciones. Sin imports de android.*.
- Comentario: `// Maqueta de diseño: el estado, el jardín, sus características y su historial llegan en la etapa lógica.`

### ui/jardin/JardinDetalleFragment.kt
- Mismo patrón que `JardinFormFragment`: `FragmentJardinDetalleBinding.inflate`, `binding.viewModel`, `binding.lifecycleOwner = viewLifecycleOwner`, `by viewModels()` y `_binding = null` en `onDestroyView`.

### Acceso temporal desde Jardines
- `fragment_jardin.xml`: agregar después de `btnDevNuevoJardin` un `MaterialButton` `btnDevDetalleJardin` (`Widget.Material3.Button`, `marginTop="16dp"`, `textAllCaps="false"`) con `@string/dev_btn_detalle_jardin` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- `JardinFragment.kt`: listener directo `findNavController().navigate(R.id.action_dev_jardin_to_jardin_detalle)` con comentario `// TEMPORAL-DISEÑO: borrar en etapa lógica`, después del listener de `btnDevNuevoJardin`.

### res/navigation/nav_graph.xml
- Destino `jardinDetalleFragment` (`ui.jardin.JardinDetalleFragment`, label `@string/jardin_detalle_titulo`, `tools:layout="@layout/fragment_jardin_detalle"`) al final del archivo.
- En `jardinFragment`, acción `action_dev_jardin_to_jardin_detalle` con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`. No cambiar el argumento `clienteId`.

### res/values/strings.xml
- Agregar: `jardin_detalle_titulo` ("Detalle del jardín"), `jardin_detalle_seccion_caracteristicas` ("Características"), `jardin_detalle_seccion_historial` ("Historial de mantenimiento"), `jardin_detalle_programar_visita` ("Programar visita") y `dev_btn_detalle_jardin` ("Ver detalle", con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`).

### CLAUDE.md
- En "Pendientes de borrado": Jardines a Detalle del jardín: `action_dev_jardin_to_jardin_detalle`, `btnDevDetalleJardin`, `dev_btn_detalle_jardin` y su listener en `JardinFragment`.
- Fila del módulo 4: agregar la tarea 38 y "Tarea 38 (detalle del jardín con características e historial de mantenimiento) en maqueta, sin commitear."
- En "Pendientes y decisiones abiertas": **Características del jardín:** la referencia no las detalla. La maqueta usa superficie, zona y descripción; hay que definirlas con el modelo `Jardin` (hoy solo tiene nombre y dirección) y agregarlas al alta de jardín.

## Restricciones
- Solo el detalle. No cambiar el alta de jardín ni `domain/Jardin.kt`.
- No crear BindingAdapter ni agregar librerías. No inventar propiedades en el ViewModel.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`).
- Desde Jardines, el botón "Ver detalle" abre la pantalla con los datos, las características, el historial y el botón Programar visita (que no hace nada).
- `grep TEMPORAL-DISEÑO` (sin contar los `.md`) pasa de 96 a 100 marcas.
- Los layouts nuevos no tienen textos fijos ni `@{...}`.
