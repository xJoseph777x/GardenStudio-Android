# Tarea 36: Estado de cuenta (maqueta visual)

## Objetivo
Crear la pantalla del estado de cuenta de un cliente (módulo 10, Pagos y Contratos) como maqueta de la etapa de diseño. La referencia la pide en dos lugares: el módulo 3 administra el "estado de cuenta" de cada cliente y la mejora aprobada del Dashboard dice "si hay pago vencido, botón directo al estado de cuenta de ese cliente". El módulo 10 "controla adeudos". La pantalla muestra el cliente con su contrato, un resumen (total cargado, pagado y adeudo), la lista de cargos y pagos, y un botón para registrar un pago (solo visual; el alta de pago será la tarea 37). Solo diseño: layout listo para DataBinding, valores de ejemplo con `tools:` y sin lógica. Se llega desde la lista de Pagos con un botón temporal; los accesos definitivos (detalle del cliente y Dashboard) son lógica.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/pago/EstadoCuentaViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/pago/EstadoCuentaFragment.kt
- app/src/main/res/layout/fragment_estado_cuenta.xml
- app/src/main/res/layout/item_estado_cuenta.xml

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/ui/pago/PagoFragment.kt (solo el listener temporal)
- app/src/main/res/layout/fragment_pago.xml (solo el botón temporal)
- app/src/main/res/navigation/nav_graph.xml (solo el destino nuevo y la acción temporal)
- app/src/main/res/values/strings.xml (solo strings nuevos)
- app/src/main/CLAUDE.md (pendientes de borrado y estado del módulo 10)
- app/src/main/tareas/estados.md (reemplazar con la verificación de esta tarea)

## Archivos que NO se tocan
- `PagoViewModel.kt`, `item_pago.xml`, contratos, `fragment_cliente_detalle.xml` (su botón se conecta en la etapa lógica), Dashboard, otros módulos, repositorios, `domain/`, `AppModule.kt`, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml, Proyecto_Jardineria_Referencia.md.

## Requisitos

### res/layout/fragment_estado_cuenta.xml
- `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.pago.EstadoCuentaViewModel`.
- Raíz `androidx.core.widget.NestedScrollView` (`fillViewport="true"`, `match_parent`, fondo `?attr/colorSurface`, `tools:context=".ui.pago.EstadoCuentaFragment"`) con `LinearLayout` vertical y padding 24dp.
- `tvTitulo` con `@string/estado_cuenta_titulo` y `HeadlineSmall`.
- Cliente: `MaterialCardView` `cardCliente` (`Widget.Material3.CardView.Filled`, `marginTop="16dp"`) con `LinearLayout` vertical (padding 16dp): `tvCliente` (`TitleMedium`, `tools:text="Nombre del cliente"`) y `tvContrato` (`BodyMedium`, `colorOnSurfaceVariant`, `tools:text="Servicio contratado"`). Comentario: `<!-- Cliente y contrato: se enlazan en la etapa lógica. -->`.
- Resumen: `MaterialCardView` `cardResumen` (`Widget.Material3.CardView.Elevated`, `marginTop="16dp"`) con `LinearLayout` horizontal (padding 16dp) y tres columnas (`0dp`, peso 1, `LinearLayout` vertical, centradas):
  - `tvCargadoEtiqueta` (`LabelMedium`, `colorOnSurfaceVariant`, `@string/estado_cuenta_cargado`) y `tvCargado` (`TitleMedium`, `colorOnSurface`, `tools:text="$0.00"`).
  - `tvPagadoEtiqueta` (`@string/estado_cuenta_pagado`) y `tvPagado` (`tools:text="$0.00"`).
  - `tvAdeudoEtiqueta` (`@string/estado_cuenta_adeudo`) y `tvAdeudo` (`TitleMedium`, `?attr/colorError`, `tools:text="$0.00"`).
  - Comentario: `<!-- Totales del estado de cuenta: los calcula el ViewModel en la etapa lógica. -->`.
- `tvSeccionMovimientos` (`TitleSmall`, `colorOnSurfaceVariant`, `marginTop="24dp"`, `@string/estado_cuenta_seccion_movimientos`) y `RecyclerView` `rvMovimientos` (`wrap_content`, `nestedScrollingEnabled="false"`, `marginTop="8dp"`, `tools:listitem="@layout/item_estado_cuenta"`, `tools:itemCount="4"`).
- `btnRegistrarPago` (`Widget.Material3.Button`, `match_parent`, `marginTop="24dp"`, `textAllCaps="false"`) con `@string/estado_cuenta_registrar_pago`. Comentario: `<!-- Navegación al alta de pago (tarea 37): se enlaza en la etapa lógica. -->`. Sin listener.
- Sin textos fijos ni `@{...}` a propiedades.

### res/layout/item_estado_cuenta.xml
- Fila sin tarjeta, para leerse como un listado de cuenta: `LinearLayout` vertical (`match_parent`, `wrap_content`, `paddingVertical="8dp"`):
  - Fila horizontal (`gravity="center_vertical"`): `tvConcepto` (`0dp`, peso 1, `BodyLarge`, `colorOnSurface`, `tools:text="Concepto"`) y `tvMonto` (`TitleSmall`, `colorOnSurface`, `tools:text="$0.00"`).
  - Fila horizontal (`gravity="center_vertical"`): `tvFecha` (`0dp`, peso 1, `BodySmall`, `colorOnSurfaceVariant`, `tools:text="20 oct 2026"`) y `tvEstado` (`LabelMedium`, `?attr/colorPrimary`, `tools:text="Pagado"`). Comentario: `<!-- Estado del cargo (pagado, pendiente, vencido): se enlaza en la etapa lógica. -->`.
- No repite el cliente (ya está arriba), a diferencia de `item_pago.xml`.

### ui/pago/EstadoCuentaViewModel.kt
- `class EstadoCuentaViewModel : ViewModel()`, sin constructor, propiedades ni funciones. Sin imports de android.*.
- Comentario: `// Maqueta de diseño: el estado, el cliente, los totales y los movimientos llegan en la etapa lógica.`

### ui/pago/EstadoCuentaFragment.kt
- Mismo patrón que `ClienteDetalleFragment`: `FragmentEstadoCuentaBinding.inflate`, `binding.viewModel`, `binding.lifecycleOwner = viewLifecycleOwner`, `by viewModels()` y `_binding = null` en `onDestroyView`.

### Acceso temporal desde Pagos
- `fragment_pago.xml`: agregar después de `btnDevContratos` un `MaterialButton` `btnDevEstadoCuenta` (`Widget.Material3.Button`, `marginTop="16dp"`, `textAllCaps="false"`) con `@string/dev_btn_estado_cuenta` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- `PagoFragment.kt`: listener directo `findNavController().navigate(R.id.action_dev_pago_to_estado_cuenta)` con comentario `// TEMPORAL-DISEÑO: borrar en etapa lógica`.

### res/navigation/nav_graph.xml
- Destino `estadoCuentaFragment` (`ui.pago.EstadoCuentaFragment`, label `@string/estado_cuenta_titulo`, `tools:layout="@layout/fragment_estado_cuenta"`) al final del archivo.
- En `pagoFragment`, acción `action_dev_pago_to_estado_cuenta` con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.

### res/values/strings.xml
- Agregar: `estado_cuenta_titulo` ("Estado de cuenta"), `estado_cuenta_cargado` ("Cargado"), `estado_cuenta_pagado` ("Pagado"), `estado_cuenta_adeudo` ("Adeudo"), `estado_cuenta_seccion_movimientos` ("Cargos y pagos"), `estado_cuenta_registrar_pago` ("Registrar pago") y `dev_btn_estado_cuenta` ("Estado de cuenta", con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`).

### CLAUDE.md
- En "Pendientes de borrado": Pagos a Estado de cuenta: `action_dev_pago_to_estado_cuenta`, `btnDevEstadoCuenta`, `dev_btn_estado_cuenta` y su listener en `PagoFragment`.
- Fila del módulo 10: agregar la tarea 36 y "estado de cuenta (tarea 36)".
- En "Pendientes y decisiones abiertas": **Accesos al estado de cuenta:** en la etapa lógica, `btnVerEstadoCuenta` del detalle del cliente y la tarjeta "Pagos vencidos" del Dashboard deben abrir esta pantalla con el id del cliente.

## Restricciones
- Solo el estado de cuenta. No crear el alta de pago (tarea 37) ni conectar los accesos definitivos.
- No crear BindingAdapter ni agregar librerías. No inventar propiedades en el ViewModel. No calcular totales en el XML.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`).
- Desde Pagos, el botón "Estado de cuenta" abre la pantalla con el cliente, el resumen, los movimientos y el botón Registrar pago (que no hace nada).
- `grep TEMPORAL-DISEÑO` (sin contar los `.md`) pasa de 88 a 92 marcas.
- Los layouts nuevos no tienen textos fijos ni `@{...}`.
