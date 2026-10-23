# Tarea 27: Portafolio de trabajos (maqueta visual)

## Objetivo
Crear la pantalla del Portafolio de Trabajos (módulo 12, `UI_Portafolio`) como maqueta de la etapa de diseño, con el mismo patrón de las tareas de lista anteriores: layout listo para DataBinding, filas de ejemplo con `tools:` y sin lógica. Según la referencia, el portafolio "organiza visualmente las fotografías antes/después agrupadas por jardín y tipo de servicio" y el administrador "puede destacar trabajos". La pantalla tiene dos filtros (jardín y tipo de servicio, solo visuales) y la lista de trabajos. Cada fila muestra las fotos antes y después lado a lado, el jardín, el servicio, la fecha y la marca "Destacado". Se llega desde el Dashboard con un botón temporal. Requiere que la tarea 26 esté terminada.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/portafolio/PortafolioViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/portafolio/PortafolioFragment.kt
- app/src/main/res/layout/fragment_portafolio.xml
- app/src/main/res/layout/item_portafolio.xml

## Archivos a modificar
- app/src/main/res/layout/fragment_dashboard.xml (solo el botón temporal)
- app/src/main/java/com/example/triplejardines7/ui/dashboard/DashboardFragment.kt (solo el listener temporal)
- app/src/main/res/navigation/nav_graph.xml (solo el destino nuevo y la acción temporal)
- app/src/main/res/values/strings.xml (solo strings nuevos)
- app/src/main/CLAUDE.md (pendientes de borrado, estado de los módulos y la línea "La app cubre los módulos...")
- app/src/main/tareas/estados.md (reemplazar con la verificación de esta tarea)

## Archivos que NO se tocan
- Módulos 1 a 11, `DashboardViewModel.kt`, formularios, repositorios, `domain/`, `AppModule.kt`, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml, drawables, Proyecto_Jardineria_Referencia.md.

## Requisitos

### res/layout/fragment_portafolio.xml
- `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.portafolio.PortafolioViewModel`.
- Raíz `LinearLayout` vertical, `match_parent`, fondo `?attr/colorSurface`, padding 24dp, `tools:context=".ui.portafolio.PortafolioFragment"`.
- `tvTitulo` con `@string/portafolio_titulo` y `HeadlineSmall`.
- Filtros lado a lado en un `LinearLayout` horizontal (`marginTop="16dp"`), cada uno `0dp` con `layout_weight="1"` y 16dp de separación: `tilJardin` / `etJardin` (hint `@string/portafolio_filtro_jardin`) y `tilServicio` / `etServicio` (hint `@string/portafolio_filtro_servicio`), los dos con `OutlinedBox.ExposedDropdownMenu` y `MaterialAutoCompleteTextView` (`inputType="none"`). Comentario: `<!-- Jardines y tipos de servicio: se cargan en la etapa lógica. -->`.
- `RecyclerView` `rvTrabajos` (`0dp` de alto, `layout_weight="1"`, `marginTop="16dp"`) con `tools:listitem="@layout/item_portafolio"` y `tools:itemCount="3"`.
- Sin `@{...}` a propiedades.

### res/layout/item_portafolio.xml
- `MaterialCardView` `Widget.Material3.CardView.Filled`, `marginBottom="8dp"`, con `LinearLayout` vertical (sin padding, para que las fotos lleguen al borde).
- Fotos: `LinearLayout` horizontal con dos columnas (`0dp`, `layout_weight="1"`), cada una `LinearLayout` vertical con:
  - `ivAntes` / `ivDespues`: `match_parent` x `120dp`, `scaleType="centerCrop"`, fondo `?attr/colorSurfaceVariant`, `contentDescription` con `@string/portafolio_foto_antes_descripcion` / `@string/portafolio_foto_despues_descripcion`. La de "antes" con `marginEnd="2dp"`.
  - `tvAntes` / `tvDespues`: `LabelMedium`, `colorOnSurfaceVariant`, centrado, `paddingTop="4dp"`, con `@string/portafolio_antes` / `@string/portafolio_despues`.
  - Comentario: `<!-- Fotos del registro de visita: se cargan en la etapa lógica. -->`.
- Datos: `LinearLayout` vertical con padding 16dp:
  - Fila (`LinearLayout` horizontal, `gravity="center_vertical"`): `tvJardin` (`0dp`, `layout_weight="1"`, `TitleMedium`, `tools:text="Nombre del jardín"`) y `tvDestacado` (`LabelLarge`, `?attr/colorPrimary`, `@string/portafolio_destacado`). Comentario: `<!-- Visibilidad de "Destacado": se enlaza en la etapa lógica. -->`. En la maqueta siempre visible, como `tvStockBajo` de la tarea 18.
  - `tvServicio`: `BodyMedium`, `colorOnSurfaceVariant`, `tools:text="Tipo de servicio"`.
  - `tvFecha`: `BodyMedium`, `colorOnSurfaceVariant`, `tools:text="20 oct 2026"`.

### ui/portafolio/PortafolioViewModel.kt
- `class PortafolioViewModel : ViewModel()`, sin constructor, propiedades ni funciones. Sin imports de android.*.
- Comentario: `// Maqueta de diseño: el estado, la carga de trabajos, los filtros y los destacados llegan en la etapa lógica.`

### ui/portafolio/PortafolioFragment.kt
- Mismo patrón que `ContratoFragment`: `FragmentPortafolioBinding.inflate`, `binding.viewModel`, `binding.lifecycleOwner = viewLifecycleOwner`, `by viewModels()` y `_binding = null` en `onDestroyView`.
- Sin adaptador, carga de imágenes, navegación ni lógica.

### Acceso temporal desde el Dashboard
- `fragment_dashboard.xml`: agregar justo después de `btnDevRanking` un `MaterialButton` `btnDevPortafolio` (`Widget.Material3.Button`, `marginTop="16dp"`, `textAllCaps="false"`) con `@string/dev_btn_portafolio` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- `DashboardFragment.kt`: listener directo `findNavController().navigate(R.id.action_dev_dashboard_to_portafolio)` con comentario `// TEMPORAL-DISEÑO: borrar en etapa lógica`.
- No tocar los botones ni listeners existentes.

### res/navigation/nav_graph.xml
- Destino `portafolioFragment` (`ui.portafolio.PortafolioFragment`, label `@string/portafolio_titulo`, `tools:layout="@layout/fragment_portafolio"`) al final del archivo.
- En `dashboardFragment`, acción `action_dev_dashboard_to_portafolio` con destino `portafolioFragment` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- No cambiar IDs, acciones ni argumentos existentes.

### res/values/strings.xml
- Agregar: `portafolio_titulo` ("Portafolio de trabajos"), `portafolio_filtro_jardin` ("Jardín"), `portafolio_filtro_servicio` ("Tipo de servicio"), `portafolio_antes` ("Antes"), `portafolio_despues` ("Después"), `portafolio_foto_antes_descripcion` ("Foto antes del servicio"), `portafolio_foto_despues_descripcion` ("Foto después del servicio"), `portafolio_destacado` ("Destacado") y `dev_btn_portafolio` ("Portafolio", con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`).
- No modificar existentes.

### CLAUDE.md
- En "Pendientes de borrado": Dashboard a Portafolio: `action_dev_dashboard_to_portafolio`, `btnDevPortafolio`, `dev_btn_portafolio` y su listener en `DashboardFragment`.
- Fila nueva del módulo 12: "Maqueta del portafolio en diseño (tarea 27): fotos antes/después por trabajo, filtros por jardín y servicio y marca Destacado, solo visuales. Sin lógica ni vista del cliente."
- Cambiar "los módulos 5 a 11 están en maqueta de diseño" por "los módulos 5 a 12 están en maqueta de diseño".

## Restricciones
- Solo la lista. No crear el detalle del trabajo, la acción de destacar ni la vista del portafolio desde el perfil del cliente (mejora aprobada, otra tarea).
- No crear BindingAdapter, drawables ni agregar librerías (sin librerías de carga de imágenes).
- No inventar propiedades en el ViewModel.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`).
- Desde el Dashboard, el botón "Portafolio" abre la pantalla con el título y los dos filtros.
- `grep TEMPORAL-DISEÑO` (sin contar los `.md`) pasa de 52 a 56 marcas.
- Los layouts nuevos no tienen textos fijos ni `@{...}`.
- Al terminar, lista archivos creados, modificados y eliminados, y las desviaciones.
