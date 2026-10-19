# Tarea 24: Pagos (maqueta visual)

## Objetivo
Crear la pantalla de lista de Pagos (módulo 10, `UI_Pago`) como maqueta de la etapa de diseño, con el mismo patrón de las tareas 19 y 22: layout listo para DataBinding, filas de ejemplo con `tools:` y sin lógica. Según la referencia, el módulo registra "todos los pagos: mensualidades, servicios adicionales y compras de plantas" y "controla adeudos". La pantalla muestra arriba una tarjeta con el adeudo total, un filtro por tipo de pago (solo visual) y la lista de pagos. Cada fila muestra concepto, estado, cliente, tipo, fecha y monto. Los contratos (`UI_Contrato`) quedan para otra tarea. Se llega desde el Dashboard con un botón temporal. Requiere que la tarea 23 esté terminada.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/pago/PagoViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/pago/PagoFragment.kt
- app/src/main/res/layout/fragment_pago.xml
- app/src/main/res/layout/item_pago.xml

## Archivos a modificar
- app/src/main/res/layout/fragment_dashboard.xml (solo el botón temporal)
- app/src/main/java/com/example/triplejardines7/ui/dashboard/DashboardFragment.kt (solo el listener temporal)
- app/src/main/res/navigation/nav_graph.xml (solo el destino nuevo y la acción temporal)
- app/src/main/res/values/strings.xml (solo strings nuevos)
- app/src/main/CLAUDE.md (pendientes de borrado, estado de los módulos y la línea "La app cubre los módulos...")
- app/src/main/tareas/estados.md (reemplazar con la verificación de esta tarea)

## Archivos que NO se tocan
- Módulos 1 a 9, `DashboardViewModel.kt`, formularios, repositorios, `domain/`, `AppModule.kt`, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml, Proyecto_Jardineria_Referencia.md.

## Requisitos

### res/layout/fragment_pago.xml
- `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.pago.PagoViewModel`.
- Raíz `LinearLayout` vertical, `match_parent`, fondo `?attr/colorSurface`, padding 24dp, `tools:context=".ui.pago.PagoFragment"`.
- `tvTitulo` con `@string/pago_titulo` y `HeadlineSmall`.
- Adeudo: `MaterialCardView` `cardAdeudo` (`Widget.Material3.CardView.Elevated`, `marginTop="16dp"`), como las tarjetas del Dashboard, con `LinearLayout` vertical y padding 16dp: `tvAdeudoEtiqueta` (`TitleMedium`, `colorOnSurfaceVariant`, `@string/pago_adeudo_total`) y `tvAdeudoValor` (`HeadlineMedium`, `?attr/colorError`, `marginTop="8dp"`, `tools:text="$0.00"`). Comentario: `<!-- Adeudo total: lo calcula el ViewModel en la etapa lógica. -->`.
- Filtro por tipo: `tilTipo` (`OutlinedBox.ExposedDropdownMenu`, `marginTop="16dp"`, hint `@string/pago_filtro_tipo`) con `MaterialAutoCompleteTextView` `etTipo` (`inputType="none"`). Comentario: `<!-- Tipos de pago: se cargan en la etapa lógica. -->`.
- `RecyclerView` `rvPagos` (`0dp` de alto, `layout_weight="1"`, `marginTop="16dp"`) con `tools:listitem="@layout/item_pago"` y `tools:itemCount="4"`.
- Sin `@{...}` a propiedades.

### res/layout/item_pago.xml
- `MaterialCardView` `Widget.Material3.CardView.Filled`, como `item_pedido.xml`, con `LinearLayout` vertical y padding 16dp.
- Fila superior (`LinearLayout` horizontal, `gravity="center_vertical"`):
  - `tvConcepto`: `0dp`, `layout_weight="1"`, `TitleMedium`, `tools:text="Concepto del pago"`.
  - `tvEstado`: `LabelLarge`, `?attr/colorPrimary`, `tools:text="Pagado"`. Comentario XML: `<!-- Estado del pago (pagado, pendiente, vencido): se enlaza en la etapa lógica. -->`.
- `tvCliente`: `BodyMedium`, `colorOnSurfaceVariant`, `marginTop="4dp"`, `tools:text="Cliente"`.
- `tvTipo`: `BodyMedium`, `colorOnSurfaceVariant`, `tools:text="Mensualidad"`.
- Fila inferior (`LinearLayout` horizontal, `marginTop="8dp"`, `gravity="center_vertical"`):
  - `tvFecha`: `0dp`, `layout_weight="1"`, `BodyMedium`, `colorOnSurfaceVariant`, `tools:text="20 oct 2026"`.
  - `tvMonto`: `TitleSmall`, `colorOnSurface`, `tools:text="$0.00"`.

### ui/pago/PagoViewModel.kt
- `class PagoViewModel : ViewModel()`, sin constructor, propiedades ni funciones. Sin imports de android.*.
- Comentario: `// Maqueta de diseño: el estado, la carga de pagos, el adeudo y el filtro por tipo llegan en la etapa lógica.`

### ui/pago/PagoFragment.kt
- Mismo patrón que `PedidoFragment` antes de su acceso temporal: `FragmentPagoBinding.inflate`, `binding.viewModel`, `binding.lifecycleOwner = viewLifecycleOwner`, `by viewModels()` y `_binding = null` en `onDestroyView`.
- Sin adaptador, navegación ni lógica.

### Acceso temporal desde el Dashboard
- `fragment_dashboard.xml`: agregar justo después de `btnDevPedidos` un `MaterialButton` `btnDevPagos` (`Widget.Material3.Button`, `marginTop="16dp"`, `textAllCaps="false"`) con `@string/dev_btn_pagos` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- `DashboardFragment.kt`: listener directo `findNavController().navigate(R.id.action_dev_dashboard_to_pago)` con comentario `// TEMPORAL-DISEÑO: borrar en etapa lógica`.
- No tocar los botones, tarjetas ni listeners existentes (la tarjeta "Pagos vencidos" sigue sin listener).

### res/navigation/nav_graph.xml
- Destino `pagoFragment` (`ui.pago.PagoFragment`, label `@string/pago_titulo`, `tools:layout="@layout/fragment_pago"`) al final del archivo.
- En `dashboardFragment`, acción `action_dev_dashboard_to_pago` con destino `pagoFragment` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- No cambiar IDs, acciones ni argumentos existentes.

### res/values/strings.xml
- Agregar: `pago_titulo` ("Pagos"), `pago_adeudo_total` ("Adeudo total"), `pago_filtro_tipo` ("Tipo de pago") y `dev_btn_pagos` ("Pagos", con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`).
- No modificar existentes.

### CLAUDE.md
- En "Pendientes de borrado": Dashboard a Pagos: `action_dev_dashboard_to_pago`, `btnDevPagos`, `dev_btn_pagos` y su listener en `DashboardFragment`.
- Fila nueva del módulo 10: "Maqueta de lista de pagos en diseño (tarea 24), con adeudo total y filtro por tipo solo visuales. Sin lógica, alta de pago ni contratos."
- Cambiar "los módulos 5 a 9 están en maqueta de diseño" por "los módulos 5 a 10 están en maqueta de diseño".

## Restricciones
- Solo la lista de pagos. No crear alta de pago, contratos ni estado de cuenta (se harán en otras tareas).
- No conectar la tarjeta "Pagos vencidos" del Dashboard (es lógica: shortcut aprobado para la etapa lógica).
- No crear BindingAdapter ni agregar librerías.
- No inventar propiedades en el ViewModel. No calcular el adeudo en el XML.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`).
- Desde el Dashboard, el botón "Pagos" abre la pantalla con el título, la tarjeta de adeudo y el filtro.
- `grep TEMPORAL-DISEÑO` (sin contar los `.md`) pasa de 40 a 44 marcas.
- Los layouts nuevos no tienen textos fijos ni `@{...}`.
- Al terminar, lista archivos creados, modificados y eliminados, y las desviaciones.
