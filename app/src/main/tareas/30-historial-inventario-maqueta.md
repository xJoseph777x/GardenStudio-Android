# Tarea 30: Historial de movimientos de inventario (maqueta visual)

## Objetivo
Crear la pantalla del historial de movimientos de inventario (módulo 6) como maqueta de la etapa de diseño. Es la mejora aprobada de la referencia: "historial de movimientos de inventario. No solo el stock actual, sino quién consumió qué, cuándo y en qué visita. Útil para detectar mermas o usos excesivos". La pantalla tiene un filtro por tipo de movimiento (solo visual) y la lista. Cada fila muestra el insumo, la cantidad (entrada o salida), el tipo, quién lo hizo, la visita relacionada y la fecha. Solo diseño: layout listo para DataBinding, filas de ejemplo con `tools:` y sin lógica. Se llega desde el Inventario con un botón temporal. Requiere que la tarea 18 esté terminada.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/insumo/HistorialInsumoViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/insumo/HistorialInsumoFragment.kt
- app/src/main/res/layout/fragment_historial_insumo.xml
- app/src/main/res/layout/item_movimiento_insumo.xml

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/ui/insumo/InsumoFragment.kt (solo el listener temporal y sus imports)
- app/src/main/res/layout/fragment_insumo.xml (solo el botón temporal)
- app/src/main/res/navigation/nav_graph.xml (solo el destino nuevo y la acción temporal)
- app/src/main/res/values/strings.xml (solo strings nuevos)
- app/src/main/CLAUDE.md (pendientes de borrado y estado del módulo 6)
- app/src/main/tareas/estados.md (reemplazar con la verificación de esta tarea)

## Archivos que NO se tocan
- Módulos 1 a 5 y 7 a 13, `InsumoViewModel.kt`, `item_insumo.xml`, Dashboard, repositorios, `domain/`, `AppModule.kt`, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml, Proyecto_Jardineria_Referencia.md.

## Requisitos

### res/layout/fragment_historial_insumo.xml
- `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.insumo.HistorialInsumoViewModel`.
- Raíz `LinearLayout` vertical, `match_parent`, fondo `?attr/colorSurface`, padding 24dp, `tools:context=".ui.insumo.HistorialInsumoFragment"`.
- `tvTitulo` con `@string/historial_insumo_titulo` y `HeadlineSmall`.
- Filtro: `tilTipo` / `etTipo` (`OutlinedBox.ExposedDropdownMenu`, `MaterialAutoCompleteTextView` con `inputType="none"`, `marginTop="16dp"`, hint `@string/historial_insumo_filtro_tipo`). Comentario: `<!-- Tipos de movimiento (entrada, consumo, ajuste): se cargan en la etapa lógica. -->`.
- `RecyclerView` `rvMovimientos` (`0dp` de alto, `layout_weight="1"`, `marginTop="16dp"`, `tools:listitem="@layout/item_movimiento_insumo"`, `tools:itemCount="5"`).
- Sin `@{...}` a propiedades.

### res/layout/item_movimiento_insumo.xml
- `MaterialCardView` `Widget.Material3.CardView.Filled`, `marginBottom="8dp"`, con `LinearLayout` vertical y padding 16dp.
- Fila superior (`LinearLayout` horizontal, `gravity="center_vertical"`): `tvInsumo` (`0dp`, `layout_weight="1"`, `TitleMedium`, `tools:text="Nombre del insumo"`) y `tvCantidad` (`TitleMedium`, `?attr/colorError`, `tools:text="-2"`). Comentario: `<!-- Signo y color de la cantidad (entrada o salida): se enlazan en la etapa lógica. -->`.
- `tvTipo`: `BodyMedium`, `colorOnSurfaceVariant`, `marginTop="4dp"`, `tools:text="Consumo"`.
- `tvUsuario`: `BodyMedium`, `colorOnSurfaceVariant`, `tools:text="Jardinero"`.
- `tvVisita`: `BodyMedium`, `colorOnSurfaceVariant`, `tools:text="Visita: Nombre del jardín"`.
- `tvFecha`: `BodySmall`, `colorOnSurfaceVariant`, `marginTop="4dp"`, `tools:text="20 oct 2026 · 09:30"`.

### ui/insumo/HistorialInsumoViewModel.kt
- `class HistorialInsumoViewModel : ViewModel()`, sin constructor, propiedades ni funciones. Sin imports de android.*.
- Comentario: `// Maqueta de diseño: el estado, la carga de movimientos y el filtro por tipo llegan en la etapa lógica.`

### ui/insumo/HistorialInsumoFragment.kt
- Mismo patrón que `InsumoFragment`: `FragmentHistorialInsumoBinding.inflate`, `binding.viewModel`, `binding.lifecycleOwner = viewLifecycleOwner`, `by viewModels()` y `_binding = null` en `onDestroyView`.

### Acceso temporal desde Inventario
- `fragment_insumo.xml`: agregar después de `rvInsumos` un `MaterialButton` `btnDevHistorial` (`Widget.Material3.Button`, `marginTop="16dp"`, `textAllCaps="false"`) con `@string/dev_btn_historial_insumo` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- `InsumoFragment.kt`: listener directo `findNavController().navigate(R.id.action_dev_insumo_to_historial_insumo)` con comentario `// TEMPORAL-DISEÑO: borrar en etapa lógica`. Agregar imports (`R`, `findNavController`).

### res/navigation/nav_graph.xml
- Destino `historialInsumoFragment` (`ui.insumo.HistorialInsumoFragment`, label `@string/historial_insumo_titulo`, `tools:layout="@layout/fragment_historial_insumo"`) al final del archivo.
- Convertir `insumoFragment` en elemento con hijos y agregarle la acción `action_dev_insumo_to_historial_insumo` con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.

### res/values/strings.xml
- Agregar: `historial_insumo_titulo` ("Movimientos de inventario"), `historial_insumo_filtro_tipo` ("Tipo de movimiento") y `dev_btn_historial_insumo` ("Ver movimientos", con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`).

### CLAUDE.md
- En "Pendientes de borrado": Inventario a Historial: `action_dev_insumo_to_historial_insumo`, `btnDevHistorial`, `dev_btn_historial_insumo` y su listener en `InsumoFragment`.
- Fila del módulo 6: tareas "18, 30" y estado "Maqueta de lista (tarea 18) y de historial de movimientos (tarea 30), con filtro por tipo solo visual. Sin lógica."

## Restricciones
- Solo la lista de movimientos. No crear el registro manual de entradas ni ajustes.
- No crear BindingAdapter ni agregar librerías. No inventar propiedades en el ViewModel.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`).
- Desde Inventario, el botón "Ver movimientos" abre la pantalla con el título y el filtro.
- `grep TEMPORAL-DISEÑO` (sin contar los `.md`) pasa de 64 a 68 marcas.
- Los layouts nuevos no tienen textos fijos ni `@{...}`.
