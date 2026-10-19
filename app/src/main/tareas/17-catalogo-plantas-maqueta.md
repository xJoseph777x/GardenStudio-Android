# Tarea 17: Catálogo de Plantas (maqueta visual)

## Objetivo
Crear la pantalla de lista del Catálogo de Plantas (módulo 5) como maqueta de la etapa de diseño, siguiendo el patrón de las maquetas de las tareas 13 y 14: layout listo para DataBinding, filas de ejemplo con `tools:` y sin lógica. Se llega desde el Dashboard con un botón temporal. Requiere que la tarea 16 esté terminada.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/planta/PlantaViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/planta/PlantaFragment.kt
- app/src/main/res/layout/fragment_planta.xml
- app/src/main/res/layout/item_planta.xml

## Archivos a modificar
- app/src/main/res/layout/fragment_dashboard.xml (solo el botón temporal)
- app/src/main/java/com/example/triplejardines7/ui/dashboard/DashboardFragment.kt (solo el listener temporal)
- app/src/main/res/navigation/nav_graph.xml (solo el destino nuevo y la acción temporal)
- app/src/main/res/values/strings.xml (solo strings nuevos)
- app/src/main/CLAUDE.md (solo pendientes de borrado y estado del módulo 5)
- app/src/main/tareas/estados.md (reemplazar con la verificación de esta tarea)

## Archivos que NO se tocan
- Módulos 1 a 4 (Login, Clientes, Jardines), `LoginViewModel.kt`, `DashboardViewModel.kt`, `ClienteFormViewModel.kt`, `JardinFormViewModel.kt`, repositorios, `domain/`, `AppModule.kt`, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml, Proyecto_Jardineria_Referencia.md.

## Requisitos

### res/layout/fragment_planta.xml
- `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.planta.PlantaViewModel`.
- Raíz `LinearLayout` vertical, `match_parent`, fondo `?attr/colorSurface`, padding 24dp, `tools:context=".ui.planta.PlantaFragment"`.
- `tvTitulo` con `@string/planta_titulo` y `TextAppearance.Material3.HeadlineSmall`.
- `androidx.recyclerview.widget.RecyclerView` `rvPlantas` (`0dp` de alto, `layout_weight="1"`, `marginTop="16dp"`) con `tools:listitem="@layout/item_planta"` y `tools:itemCount="4"`.
- Sin `@{...}` a propiedades (el ViewModel está vacío).

### res/layout/item_planta.xml
- `MaterialCardView` `Widget.Material3.CardView.Filled`, como `item_cliente.xml`, con `LinearLayout` horizontal y padding 16dp.
- `ivFoto`: `ImageView` de 64dp, `android:src="@mipmap/ic_launcher"`, `contentDescription` con `@string/planta_foto_descripcion`.
- Columna vertical con:
  - `tvNombre`: `TitleMedium`, `tools:text="Nombre de la planta"`.
  - `tvPrecio`: `BodyMedium`, `tools:text="$0.00"`.
  - `tvDisponibilidad`: `BodyMedium`, `tools:text="@string/planta_disponible"`.

### ui/planta/PlantaViewModel.kt
- `class PlantaViewModel : ViewModel()`, sin constructor, propiedades ni funciones. Sin imports de android.*.
- Comentario: `// Maqueta de diseño: el estado y la carga del catálogo llegan en la etapa lógica.`

### ui/planta/PlantaFragment.kt
- Mismo patrón que `JardinFormFragment`: `FragmentPlantaBinding.inflate`, `binding.viewModel`, `binding.lifecycleOwner = viewLifecycleOwner`, `by viewModels()` (sin `Factory`) y `_binding = null` en `onDestroyView`.
- Sin adaptador ni `LinearLayoutManager`: la lista no tiene datos todavía.
- Sin navegación ni lógica.

### Acceso temporal desde el Dashboard
- `fragment_dashboard.xml`: agregar justo después de `btnDevClientes` un `MaterialButton` `btnDevCatalogo` (`Widget.Material3.Button`, `marginTop="16dp"`, `textAllCaps="false"`) con `@string/dev_btn_catalogo` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- `DashboardFragment.kt`: listener directo `findNavController().navigate(R.id.action_dev_dashboard_to_planta)` con comentario `// TEMPORAL-DISEÑO: borrar en etapa lógica`.
- No tocar `btnDevClientes` ni su listener.

### res/navigation/nav_graph.xml
- Agregar el destino `plantaFragment` (`ui.planta.PlantaFragment`, label `@string/planta_titulo`, `tools:layout="@layout/fragment_planta"`) al final del archivo.
- En `dashboardFragment`, agregar la acción `action_dev_dashboard_to_planta` con destino `plantaFragment`, con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- No cambiar IDs, acciones ni argumentos existentes.

### res/values/strings.xml
- Agregar: `planta_titulo` ("Catálogo de plantas"), `planta_foto_descripcion` ("Foto de la planta"), `planta_disponible` ("Disponible"), `planta_agotada` ("Agotada").
- Agregar `dev_btn_catalogo` ("Catálogo", con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`).
- No modificar existentes.

### CLAUDE.md
- En "Pendientes de borrado", agregar: Dashboard a Catálogo: `action_dev_dashboard_to_planta`, `btnDevCatalogo`, `dev_btn_catalogo` y su listener en `DashboardFragment`.
- En la tabla de estado, agregar la fila del módulo 5: "Maqueta de lista en diseño (tarea 17). Sin lógica ni detalle."

## Restricciones
- Solo la lista. No crear detalle, alta ni edición de plantas.
- No incluir la temporada: la referencia la deja como decisión pendiente.
- No crear BindingAdapter ni agregar librerías.
- No inventar propiedades en el ViewModel.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`).
- Desde el Dashboard, el botón "Catálogo" abre la lista con el título y las filas de ejemplo.
- `grep TEMPORAL-DISEÑO` encuentra 4 puntos más del acceso temporal (XML del Dashboard, Fragment, `nav_graph.xml`, `strings.xml`).
- `grep dev_` encuentra los 3 elementos temporales nuevos.
- Los layouts nuevos no tienen textos fijos ni `@{...}`.
- Al terminar, lista archivos creados, modificados y eliminados, y las desviaciones.
