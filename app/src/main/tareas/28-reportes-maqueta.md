# Tarea 28: Reportes (maqueta visual)

## Objetivo
Crear la pantalla de Reportes (módulo 13, `UI_Reportes`) como maqueta de la etapa de diseño: layout listo para DataBinding, valores de ejemplo con `tools:` y sin lógica. Según la referencia, el módulo "genera consultas consolidadas sobre la operación: jardines atendidos, visitas realizadas, ingresos, inventario, actividad de jardineros y servicios pendientes" y "no genera datos propios". La pantalla tiene un filtro de periodo (solo visual) y seis tarjetas de indicadores, una por cada consulta, en dos columnas, con el estilo de las tarjetas del Dashboard. Se llega desde el Dashboard con un botón temporal. Requiere que la tarea 27 esté terminada.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/reporte/ReporteViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/reporte/ReporteFragment.kt
- app/src/main/res/layout/fragment_reporte.xml

## Archivos a modificar
- app/src/main/res/layout/fragment_dashboard.xml (solo el botón temporal)
- app/src/main/java/com/example/triplejardines7/ui/dashboard/DashboardFragment.kt (solo el listener temporal)
- app/src/main/res/navigation/nav_graph.xml (solo el destino nuevo y la acción temporal)
- app/src/main/res/values/strings.xml (solo strings nuevos)
- app/src/main/CLAUDE.md (pendientes de borrado, estado de los módulos y la línea "La app cubre los módulos...")
- app/src/main/tareas/estados.md (reemplazar con la verificación de esta tarea)

## Archivos que NO se tocan
- Módulos 1 a 12, `DashboardViewModel.kt`, repositorios, `domain/`, `AppModule.kt`, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml, Proyecto_Jardineria_Referencia.md.

## Requisitos

### res/layout/fragment_reporte.xml
- `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.reporte.ReporteViewModel`.
- Raíz `androidx.core.widget.NestedScrollView` (`fillViewport="true"`, `match_parent`, fondo `?attr/colorSurface`, `tools:context=".ui.reporte.ReporteFragment"`) con `LinearLayout` vertical y padding 24dp.
- `tvTitulo` con `@string/reporte_titulo` y `HeadlineSmall`.
- Filtro de periodo: `tilPeriodo` / `etPeriodo` (`OutlinedBox.ExposedDropdownMenu`, `MaterialAutoCompleteTextView` con `inputType="none"`, `marginTop="16dp"`, hint `@string/reporte_filtro_periodo`). Comentario: `<!-- Periodos del reporte: se cargan en la etapa lógica. -->`.
- Tres filas (`LinearLayout` horizontal, `marginTop="16dp"`), cada una con dos `MaterialCardView` `Widget.Material3.CardView.Elevated` (`0dp`, `layout_weight="1"`, 16dp de separación entre ellas). Cada tarjeta tiene un `LinearLayout` vertical (padding 16dp) con su etiqueta (`TitleSmall`, `colorOnSurfaceVariant`) y su valor (`HeadlineSmall`, `colorOnSurface`, `marginTop="8dp"`, `tools:text`):
  - `cardJardinesAtendidos`: `tvJardinesAtendidosEtiqueta` (`@string/reporte_jardines_atendidos`) y `tvJardinesAtendidosValor` (`tools:text="0"`).
  - `cardVisitasRealizadas`: `tvVisitasRealizadasEtiqueta` (`@string/reporte_visitas_realizadas`) y `tvVisitasRealizadasValor` (`tools:text="0"`).
  - `cardIngresos`: `tvIngresosEtiqueta` (`@string/reporte_ingresos`) y `tvIngresosValor` (`tools:text="$0.00"`).
  - `cardInventario`: `tvInventarioEtiqueta` (`@string/reporte_inventario`) y `tvInventarioValor` (`tools:text="0"`).
  - `cardActividadJardineros`: `tvActividadJardinerosEtiqueta` (`@string/reporte_actividad_jardineros`) y `tvActividadJardinerosValor` (`tools:text="0"`).
  - `cardServiciosPendientes`: `tvServiciosPendientesEtiqueta` (`@string/reporte_servicios_pendientes`) y `tvServiciosPendientesValor` (`tools:text="0"`).
- Comentario antes de las tarjetas: `<!-- Indicadores consolidados: los calcula el ViewModel en la etapa lógica. -->`.
- Sin textos fijos ni `@{...}` a propiedades.

### ui/reporte/ReporteViewModel.kt
- `class ReporteViewModel : ViewModel()`, sin constructor, propiedades ni funciones. Sin imports de android.*.
- Comentario: `// Maqueta de diseño: el estado, el periodo y los indicadores llegan en la etapa lógica.`

### ui/reporte/ReporteFragment.kt
- Mismo patrón que `PortafolioFragment`: `FragmentReporteBinding.inflate`, `binding.viewModel`, `binding.lifecycleOwner = viewLifecycleOwner`, `by viewModels()` y `_binding = null` en `onDestroyView`.
- Sin navegación ni lógica.

### Acceso temporal desde el Dashboard
- `fragment_dashboard.xml`: agregar justo después de `btnDevPortafolio` un `MaterialButton` `btnDevReportes` (`Widget.Material3.Button`, `marginTop="16dp"`, `textAllCaps="false"`) con `@string/dev_btn_reportes` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- `DashboardFragment.kt`: listener directo `findNavController().navigate(R.id.action_dev_dashboard_to_reporte)` con comentario `// TEMPORAL-DISEÑO: borrar en etapa lógica`.

### res/navigation/nav_graph.xml
- Destino `reporteFragment` (`ui.reporte.ReporteFragment`, label `@string/reporte_titulo`, `tools:layout="@layout/fragment_reporte"`) al final del archivo.
- En `dashboardFragment`, acción `action_dev_dashboard_to_reporte` con destino `reporteFragment` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.

### res/values/strings.xml
- Agregar: `reporte_titulo` ("Reportes"), `reporte_filtro_periodo` ("Periodo"), `reporte_jardines_atendidos` ("Jardines atendidos"), `reporte_visitas_realizadas` ("Visitas realizadas"), `reporte_ingresos` ("Ingresos"), `reporte_inventario` ("Insumos consumidos"), `reporte_actividad_jardineros` ("Jardineros activos"), `reporte_servicios_pendientes` ("Servicios pendientes") y `dev_btn_reportes` ("Reportes", con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`).
- No modificar existentes.

### CLAUDE.md
- En "Pendientes de borrado": Dashboard a Reportes: `action_dev_dashboard_to_reporte`, `btnDevReportes`, `dev_btn_reportes` y su listener en `DashboardFragment`.
- Fila nueva del módulo 13: "Maqueta de reportes en diseño (tarea 28): filtro de periodo y seis indicadores, solo visuales. Sin lógica ni detalle por reporte."
- Cambiar "los módulos 5 a 12 están en maqueta de diseño" por "los módulos 5 a 13 están en maqueta de diseño".

## Restricciones
- Solo la pantalla de resumen. No crear gráficas, detalle por reporte ni exportación.
- No crear BindingAdapter ni agregar librerías (sin librerías de gráficas).
- No inventar propiedades en el ViewModel. No calcular indicadores en el XML.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`).
- Desde el Dashboard, el botón "Reportes" abre la pantalla con el filtro y las seis tarjetas.
- `grep TEMPORAL-DISEÑO` (sin contar los `.md`) pasa de 56 a 60 marcas.
- El layout nuevo no tiene textos fijos ni `@{...}`.
- Al terminar, lista archivos creados, modificados y eliminados, y las desviaciones.
