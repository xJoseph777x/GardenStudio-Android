# Tarea 25: Contratos (maqueta visual)

## Objetivo
Crear la pantalla de lista de Contratos (módulo 10, `UI_Contrato`) como maqueta de la etapa de diseño, con el mismo patrón de las tareas 22 y 24: layout listo para DataBinding, filas de ejemplo con `tools:` y sin lógica. Según la referencia, el módulo "administra los contratos de servicio mensual de cada cliente". La pantalla tiene un filtro por estado del contrato (solo visual) y la lista. Cada fila muestra cliente, estado, servicio contratado, vigencia y mensualidad. Como contratos y pagos son del mismo módulo, se llega desde la lista de Pagos con un botón temporal. Requiere que la tarea 24 esté terminada.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/contrato/ContratoViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/contrato/ContratoFragment.kt
- app/src/main/res/layout/fragment_contrato.xml
- app/src/main/res/layout/item_contrato.xml

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/ui/pago/PagoFragment.kt (solo el listener temporal y sus imports)
- app/src/main/res/layout/fragment_pago.xml (solo el botón temporal)
- app/src/main/res/navigation/nav_graph.xml (solo el destino nuevo y la acción temporal)
- app/src/main/res/values/strings.xml (solo strings nuevos)
- app/src/main/CLAUDE.md (pendientes de borrado y estado del módulo 10)
- app/src/main/tareas/estados.md (reemplazar con la verificación de esta tarea)

## Archivos que NO se tocan
- Módulos 1 a 9, `PagoViewModel.kt`, `item_pago.xml`, Dashboard, repositorios, `domain/`, `AppModule.kt`, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml, Proyecto_Jardineria_Referencia.md.

## Requisitos

### res/layout/fragment_contrato.xml
- `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.contrato.ContratoViewModel`.
- Raíz `LinearLayout` vertical, `match_parent`, fondo `?attr/colorSurface`, padding 24dp, `tools:context=".ui.contrato.ContratoFragment"`.
- `tvTitulo` con `@string/contrato_titulo` y `HeadlineSmall`.
- Filtro por estado: `tilEstado` (`OutlinedBox.ExposedDropdownMenu`, `marginTop="16dp"`, hint `@string/contrato_filtro_estado`) con `MaterialAutoCompleteTextView` `etEstado` (`inputType="none"`). Comentario: `<!-- Estados del contrato: se cargan en la etapa lógica. -->`.
- `RecyclerView` `rvContratos` (`0dp` de alto, `layout_weight="1"`, `marginTop="16dp"`) con `tools:listitem="@layout/item_contrato"` y `tools:itemCount="4"`.
- Sin `@{...}` a propiedades.

### res/layout/item_contrato.xml
- `MaterialCardView` `Widget.Material3.CardView.Filled`, como `item_pago.xml`, con `LinearLayout` vertical y padding 16dp.
- Fila superior (`LinearLayout` horizontal, `gravity="center_vertical"`):
  - `tvCliente`: `0dp`, `layout_weight="1"`, `TitleMedium`, `tools:text="Cliente"`.
  - `tvEstado`: `LabelLarge`, `?attr/colorPrimary`, `tools:text="Vigente"`. Comentario XML: `<!-- Estado del contrato (vigente, por vencer, vencido): se enlaza en la etapa lógica. -->`.
- `tvServicio`: `BodyMedium`, `colorOnSurfaceVariant`, `marginTop="4dp"`, `tools:text="Servicio contratado"`.
- `tvVigencia`: `BodyMedium`, `colorOnSurfaceVariant`, `tools:text="01 ene 2026 al 31 dic 2026"`.
- Fila inferior (`LinearLayout` horizontal, `marginTop="8dp"`, `gravity="center_vertical"`):
  - `tvMensualidadEtiqueta`: `0dp`, `layout_weight="1"`, `BodyMedium`, `colorOnSurfaceVariant`, con `@string/contrato_mensualidad`.
  - `tvMensualidad`: `TitleSmall`, `colorOnSurface`, `tools:text="$0.00"`.

### ui/contrato/ContratoViewModel.kt
- `class ContratoViewModel : ViewModel()`, sin constructor, propiedades ni funciones. Sin imports de android.*.
- Comentario: `// Maqueta de diseño: el estado, la carga de contratos y el filtro por estado llegan en la etapa lógica.`

### ui/contrato/ContratoFragment.kt
- Mismo patrón que `PagoFragment`: `FragmentContratoBinding.inflate`, `binding.viewModel`, `binding.lifecycleOwner = viewLifecycleOwner`, `by viewModels()` y `_binding = null` en `onDestroyView`.
- Sin adaptador, navegación ni lógica.

### Acceso temporal desde Pagos
- `fragment_pago.xml`: agregar después de `rvPagos` un `MaterialButton` `btnDevContratos` (`Widget.Material3.Button`, `marginTop="16dp"`, `textAllCaps="false"`) con `@string/dev_btn_contratos` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- `PagoFragment.kt`: listener directo `findNavController().navigate(R.id.action_dev_pago_to_contrato)` con comentario `// TEMPORAL-DISEÑO: borrar en etapa lógica`. Agregar los imports que falten (`R`, `findNavController`).

### res/navigation/nav_graph.xml
- Destino `contratoFragment` (`ui.contrato.ContratoFragment`, label `@string/contrato_titulo`, `tools:layout="@layout/fragment_contrato"`) al final del archivo.
- Convertir `pagoFragment` en elemento con hijos y agregarle la acción `action_dev_pago_to_contrato` con destino `contratoFragment` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- No cambiar IDs, acciones ni argumentos existentes.

### res/values/strings.xml
- Agregar: `contrato_titulo` ("Contratos"), `contrato_filtro_estado` ("Estado"), `contrato_mensualidad` ("Mensualidad") y `dev_btn_contratos` ("Contratos", con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`).
- No modificar existentes.

### CLAUDE.md
- En "Pendientes de borrado": Pagos a Contratos: `action_dev_pago_to_contrato`, `btnDevContratos`, `dev_btn_contratos` y su listener en `PagoFragment`.
- Fila del módulo 10: tareas "24, 25" y estado "Maqueta de lista de pagos (tarea 24), con adeudo total y filtro por tipo, y de lista de contratos (tarea 25), con filtro por estado; filtros solo visuales. Sin lógica ni altas."

## Restricciones
- Solo la lista. No crear alta ni detalle de contrato, ni estado de cuenta (se harán en otras tareas).
- No crear BindingAdapter ni agregar librerías.
- No inventar propiedades en el ViewModel.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`).
- Desde Pagos, el botón "Contratos" abre la pantalla con el título y el filtro de estado.
- `grep TEMPORAL-DISEÑO` (sin contar los `.md`) pasa de 44 a 48 marcas.
- Los layouts nuevos no tienen textos fijos ni `@{...}`.
- Al terminar, lista archivos creados, modificados y eliminados, y las desviaciones.
