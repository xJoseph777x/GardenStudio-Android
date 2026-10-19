# Tarea 18: Inventario (maqueta visual)

## Objetivo
Crear la pantalla de lista del Inventario (módulo 6) como maqueta de la etapa de diseño, con el mismo patrón de la tarea 17: layout listo para DataBinding, filas de ejemplo con `tools:` y sin lógica. Cada fila muestra un insumo con su existencia y una alerta de stock bajo. Se llega desde el Dashboard con un botón temporal. Requiere que la tarea 17 esté terminada.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/insumo/InsumoViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/insumo/InsumoFragment.kt
- app/src/main/res/layout/fragment_insumo.xml
- app/src/main/res/layout/item_insumo.xml

## Archivos a modificar
- app/src/main/res/layout/fragment_dashboard.xml (solo el botón temporal)
- app/src/main/java/com/example/triplejardines7/ui/dashboard/DashboardFragment.kt (solo el listener temporal)
- app/src/main/res/navigation/nav_graph.xml (solo el destino nuevo y la acción temporal)
- app/src/main/res/values/strings.xml (solo strings nuevos)
- app/src/main/CLAUDE.md (pendientes de borrado, estado de los módulos y la línea "La app cubre hoy los módulos...")
- app/src/main/tareas/estados.md (reemplazar con la verificación de esta tarea)

## Archivos que NO se tocan
- Módulos 1 a 5, `DashboardViewModel.kt`, formularios, repositorios, `domain/`, `AppModule.kt`, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml, Proyecto_Jardineria_Referencia.md.

## Requisitos

### res/layout/fragment_insumo.xml
- `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.insumo.InsumoViewModel`.
- Raíz `LinearLayout` vertical, `match_parent`, fondo `?attr/colorSurface`, padding 24dp, `tools:context=".ui.insumo.InsumoFragment"`.
- `tvTitulo` con `@string/insumo_titulo` y `TextAppearance.Material3.HeadlineSmall`.
- `RecyclerView` `rvInsumos` (`0dp` de alto, `layout_weight="1"`, `marginTop="16dp"`) con `tools:listitem="@layout/item_insumo"` y `tools:itemCount="4"`.
- Sin `@{...}` a propiedades.

### res/layout/item_insumo.xml
- `MaterialCardView` `Widget.Material3.CardView.Filled`, como `item_planta.xml`, con `LinearLayout` vertical y padding 16dp.
- `tvNombre`: `TitleMedium`, `tools:text="Nombre del insumo"`.
- `tvTipo`: `BodyMedium`, `colorOnSurfaceVariant`, `tools:text="Tipo de insumo"`.
- `tvExistencia`: `BodyMedium`, `tools:text="Existencia: 0"`.
- `tvStockBajo`: `BodyMedium`, `?attr/colorError`, con `@string/insumo_stock_bajo`. En la maqueta siempre visible, para ver el diseño de la alerta. Comentario XML: `<!-- Visibilidad por stock mínimo: se enlaza en la etapa lógica. -->`.

### ui/insumo/InsumoViewModel.kt
- `class InsumoViewModel : ViewModel()`, sin constructor, propiedades ni funciones. Sin imports de android.*.
- Comentario: `// Maqueta de diseño: el estado y la carga del inventario llegan en la etapa lógica.`

### ui/insumo/InsumoFragment.kt
- Mismo patrón que `PlantaFragment`: `FragmentInsumoBinding.inflate`, `binding.viewModel`, `binding.lifecycleOwner = viewLifecycleOwner`, `by viewModels()` y `_binding = null` en `onDestroyView`.
- Sin adaptador, navegación ni lógica.

### Acceso temporal desde el Dashboard
- `fragment_dashboard.xml`: agregar justo después de `btnDevCatalogo` un `MaterialButton` `btnDevInventario` (`Widget.Material3.Button`, `marginTop="16dp"`, `textAllCaps="false"`) con `@string/dev_btn_inventario` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- `DashboardFragment.kt`: listener directo `findNavController().navigate(R.id.action_dev_dashboard_to_insumo)` con comentario `// TEMPORAL-DISEÑO: borrar en etapa lógica`.
- No tocar los botones ni listeners existentes.

### res/navigation/nav_graph.xml
- Destino `insumoFragment` (`ui.insumo.InsumoFragment`, label `@string/insumo_titulo`, `tools:layout="@layout/fragment_insumo"`) al final del archivo.
- En `dashboardFragment`, acción `action_dev_dashboard_to_insumo` con destino `insumoFragment` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- No cambiar IDs, acciones ni argumentos existentes.

### res/values/strings.xml
- Agregar: `insumo_titulo` ("Inventario"), `insumo_stock_bajo` ("Stock bajo") y `dev_btn_inventario` ("Inventario", con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`).
- No modificar existentes.

### CLAUDE.md
- En "Pendientes de borrado": Dashboard a Inventario: `action_dev_dashboard_to_insumo`, `btnDevInventario`, `dev_btn_inventario` y su listener en `DashboardFragment`.
- En la tabla de estado, fila del módulo 6: "Maqueta de lista en diseño (tarea 18). Sin lógica ni historial."
- Corregir "La app cubre hoy los módulos 1 a 4" por "La app cubre los módulos 1 a 4; los módulos 5 y 6 están en maqueta de diseño".

## Restricciones
- Solo la lista. No crear alta, detalle ni historial de movimientos (se hará en otra tarea).
- No crear BindingAdapter ni agregar librerías.
- No inventar propiedades en el ViewModel.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`).
- Desde el Dashboard, el botón "Inventario" abre la pantalla con el título.
- `grep TEMPORAL-DISEÑO` pasa de 16 a 20 marcas.
- Los layouts nuevos no tienen textos fijos ni `@{...}`.
- Al terminar, lista archivos creados, modificados y eliminados, y las desviaciones.
