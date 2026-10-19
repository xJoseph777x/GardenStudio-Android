# Tarea 19: Agenda de Visitas (maqueta visual)

## Objetivo
Crear la pantalla de lista de la Agenda de Visitas (módulo 7) como maqueta de la etapa de diseño, con el mismo patrón de las tareas 17 y 18: layout listo para DataBinding, filas de ejemplo con `tools:` y sin lógica. Cada fila muestra una visita programada con fecha y hora, jardín, cliente, jardinero y zona. La pantalla incluye el filtro por zona y cada fila el botón para reasignar, porque la referencia los pide para este módulo ("Permite filtrar por zona y reasignar visitas"); los dos son solo visuales. Se llega desde el Dashboard con un botón temporal. Requiere que la tarea 18 esté terminada.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/visita/VisitaViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/visita/VisitaFragment.kt
- app/src/main/res/layout/fragment_visita.xml
- app/src/main/res/layout/item_visita.xml

## Archivos a modificar
- app/src/main/res/layout/fragment_dashboard.xml (solo el botón temporal)
- app/src/main/java/com/example/triplejardines7/ui/dashboard/DashboardFragment.kt (solo el listener temporal)
- app/src/main/res/navigation/nav_graph.xml (solo el destino nuevo y la acción temporal)
- app/src/main/res/values/strings.xml (solo strings nuevos)
- app/src/main/CLAUDE.md (pendientes de borrado, estado de los módulos y la línea "La app cubre los módulos...")
- app/src/main/tareas/estados.md (reemplazar con la verificación de esta tarea)

## Archivos que NO se tocan
- Módulos 1 a 6, `DashboardViewModel.kt`, formularios, repositorios, `domain/`, `AppModule.kt`, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml, Proyecto_Jardineria_Referencia.md.

## Requisitos

### res/layout/fragment_visita.xml
- `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.visita.VisitaViewModel`.
- Raíz `LinearLayout` vertical, `match_parent`, fondo `?attr/colorSurface`, padding 24dp, `tools:context=".ui.visita.VisitaFragment"`.
- `tvTitulo` con `@string/visita_titulo` y `TextAppearance.Material3.HeadlineSmall`.
- Filtro por zona: `TextInputLayout` `tilZona` (`Widget.Material3.TextInputLayout.OutlinedBox.ExposedDropdownMenu`, `marginTop="16dp"`, hint `@string/visita_filtro_zona`) con un `MaterialAutoCompleteTextView` `etZona` (`inputType="none"`). Comentario XML: `<!-- Opciones de zona: se cargan en la etapa lógica. -->`.
- `RecyclerView` `rvVisitas` (`0dp` de alto, `layout_weight="1"`, `marginTop="16dp"`) con `tools:listitem="@layout/item_visita"` y `tools:itemCount="4"`.
- Sin `@{...}` a propiedades.

### res/layout/item_visita.xml
- `MaterialCardView` `Widget.Material3.CardView.Filled`, como `item_insumo.xml`, con `LinearLayout` vertical y padding 16dp.
- `tvFechaHora`: `LabelLarge`, `?attr/colorPrimary`, `tools:text="Lun 20 oct · 09:00"`.
- `tvJardin`: `TitleMedium`, `marginTop="4dp"`, `tools:text="Nombre del jardín"`.
- `tvCliente`: `BodyMedium`, `colorOnSurfaceVariant`, `tools:text="Cliente"`.
- `tvJardinero`: `BodyMedium`, `colorOnSurfaceVariant`, `tools:text="Jardinero asignado"`.
- `tvZona`: `BodyMedium`, `colorOnSurfaceVariant`, `tools:text="Zona"`.
- `btnReasignar`: `MaterialButton` `Widget.Material3.Button.TextButton`, `layout_gravity="end"`, `textAllCaps="false"`, con `@string/visita_reasignar`. Comentario XML: `<!-- Reasignar jardinero: la acción se enlaza en la etapa lógica. -->`.

### ui/visita/VisitaViewModel.kt
- `class VisitaViewModel : ViewModel()`, sin constructor, propiedades ni funciones. Sin imports de android.*.
- Comentario: `// Maqueta de diseño: el estado, la carga de la agenda y el filtro por zona llegan en la etapa lógica.`

### ui/visita/VisitaFragment.kt
- Mismo patrón que `InsumoFragment`: `FragmentVisitaBinding.inflate`, `binding.viewModel`, `binding.lifecycleOwner = viewLifecycleOwner`, `by viewModels()` y `_binding = null` en `onDestroyView`.
- Sin adaptador, navegación ni lógica.

### Acceso temporal desde el Dashboard
- `fragment_dashboard.xml`: agregar justo después de `btnDevInventario` un `MaterialButton` `btnDevAgenda` (`Widget.Material3.Button`, `marginTop="16dp"`, `textAllCaps="false"`) con `@string/dev_btn_agenda` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- `DashboardFragment.kt`: listener directo `findNavController().navigate(R.id.action_dev_dashboard_to_visita)` con comentario `// TEMPORAL-DISEÑO: borrar en etapa lógica`.
- No tocar los botones ni listeners existentes.

### res/navigation/nav_graph.xml
- Destino `visitaFragment` (`ui.visita.VisitaFragment`, label `@string/visita_titulo`, `tools:layout="@layout/fragment_visita"`) al final del archivo.
- En `dashboardFragment`, acción `action_dev_dashboard_to_visita` con destino `visitaFragment` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- No cambiar IDs, acciones ni argumentos existentes.

### res/values/strings.xml
- Agregar: `visita_titulo` ("Agenda de visitas"), `visita_filtro_zona` ("Zona"), `visita_reasignar` ("Reasignar") y `dev_btn_agenda` ("Agenda", con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`).
- No modificar existentes.

### CLAUDE.md
- En "Pendientes de borrado": Dashboard a Agenda: `action_dev_dashboard_to_visita`, `btnDevAgenda`, `dev_btn_agenda` y su listener en `DashboardFragment`.
- En la tabla de estado, fila nueva del módulo 7: "Maqueta de lista en diseño (tarea 19), con filtro por zona y botón Reasignar solo visuales. Sin lógica ni alta de visita."
- Cambiar "los módulos 5 y 6 están en maqueta de diseño" por "los módulos 5, 6 y 7 están en maqueta de diseño".

## Restricciones
- Solo la lista. No crear alta de visita, detalle ni la pantalla de reasignación (se harán en otras tareas).
- El filtro y el botón Reasignar no llevan listener ni adaptador.
- No crear BindingAdapter ni agregar librerías.
- No inventar propiedades en el ViewModel.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`).
- Desde el Dashboard, el botón "Agenda" abre la pantalla con el título y el filtro de zona.
- `grep TEMPORAL-DISEÑO` (sin contar los `.md`) pasa de 20 a 24 marcas.
- Los layouts nuevos no tienen textos fijos ni `@{...}`.
- Al terminar, lista archivos creados, modificados y eliminados, y las desviaciones.
