# Tarea 37: Alta de pago (maqueta visual)

## Objetivo
Crear la pantalla para registrar un pago (módulo 10, `UI_Pago`) como maqueta de la etapa de diseño, con el mismo patrón que las altas anteriores (tareas 23 y 31). Según la referencia, el módulo lleva "el registro de todos los pagos: mensualidades, servicios adicionales y compras de plantas" y "un pedido genera un pago". El formulario pide el cliente, el tipo de pago, el concepto, el pedido relacionado (solo para compras de plantas), el monto y la fecha. Solo diseño: layout listo para DataBinding y sin lógica de guardado. Se llega desde la lista de Pagos con un botón temporal; el acceso definitivo es `btnRegistrarPago` del estado de cuenta (tarea 36), que se conecta en la etapa lógica.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/pago/PagoFormViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/pago/PagoFormFragment.kt
- app/src/main/res/layout/fragment_pago_form.xml

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/ui/pago/PagoFragment.kt (solo el listener temporal)
- app/src/main/res/layout/fragment_pago.xml (solo el botón temporal)
- app/src/main/res/navigation/nav_graph.xml (solo el destino nuevo y la acción temporal)
- app/src/main/res/values/strings.xml (solo strings nuevos)
- app/src/main/CLAUDE.md (pendientes de borrado, estado del módulo 10 y decisión de accesos)
- app/src/main/tareas/estados.md (agregar la verificación de esta tarea)

## Archivos que NO se tocan
- `PagoViewModel.kt`, `item_pago.xml`, `fragment_estado_cuenta.xml` (su botón se conecta en la etapa lógica), contratos, otros módulos, repositorios, `domain/`, `AppModule.kt`, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml, Proyecto_Jardineria_Referencia.md.

## Requisitos

### res/layout/fragment_pago_form.xml
- `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.pago.PagoFormViewModel`.
- Raíz `androidx.core.widget.NestedScrollView` (`fillViewport="true"`, `match_parent`, fondo `?attr/colorSurface`, `tools:context=".ui.pago.PagoFormFragment"`) con `LinearLayout` vertical y padding 24dp.
- `tvTitulo` con `@string/pago_form_titulo` y `HeadlineSmall`.
- Encabezados de sección (`TitleSmall`, `colorOnSurfaceVariant`, `marginTop="24dp"`):
  - `tvSeccionCliente` (`@string/pago_form_seccion_cliente`): `tilCliente` / `etCliente` (menú desplegable, hint `@string/pago_form_cliente`).
  - `tvSeccionPago` (`@string/pago_form_seccion_pago`):
    - `tilTipo` / `etTipo` (menú desplegable, hint `@string/pago_form_tipo`). Comentario: `<!-- Tipos: mensualidad, servicio adicional, compra de plantas. Se cargan en la etapa lógica. -->`.
    - `tilConcepto` / `etConcepto` (`OutlinedBox`, hint `@string/pago_form_concepto`, `inputType="textCapSentences"`).
    - `tilPedido` / `etPedido` (menú desplegable, hint `@string/pago_form_pedido`, `helperText` `@string/pago_form_pedido_ayuda`). Comentario: `<!-- Visibilidad del pedido (solo compras de plantas): se enlaza en la etapa lógica. -->`. En la maqueta siempre visible.
  - `tvSeccionMonto` (`@string/pago_form_seccion_monto`): `tilMonto` / `etMonto` (hint `@string/pago_form_monto`, `inputType="numberDecimal"`, `prefixText` `@string/pago_form_prefijo_moneda`) y `tilFecha` / `etFecha` (hint `@string/pago_form_fecha`, `inputType="date"`), lado a lado en un `LinearLayout` horizontal con `layout_weight="1"` cada uno y 16dp de separación.
- Menús desplegables: `OutlinedBox.ExposedDropdownMenu` + `MaterialAutoCompleteTextView` (`inputType="none"`). Campos de texto: `OutlinedBox` + `TextInputEditText`. Todos los `TextInputLayout` con `marginTop="16dp"`.
- `btnGuardar` (`Widget.Material3.Button`, `match_parent`, `marginTop="24dp"`, `textAllCaps="false"`) con `@string/pago_form_guardar`. Sin `onClick` ni listener.
- Sin textos fijos ni `@{...}` a propiedades.

### ui/pago/PagoFormViewModel.kt
- `class PagoFormViewModel : ViewModel()`, sin constructor, propiedades ni funciones. Sin imports de android.*.
- Comentario: `// Maqueta de diseño: el estado, las opciones de los menús y la lógica de guardado llegan en la etapa lógica.`

### ui/pago/PagoFormFragment.kt
- Mismo patrón que `ContratoFormFragment`: `FragmentPagoFormBinding.inflate`, `binding.viewModel`, `binding.lifecycleOwner = viewLifecycleOwner`, `by viewModels()` y `_binding = null` en `onDestroyView`.

### Acceso temporal desde Pagos
- `fragment_pago.xml`: agregar después de `btnDevEstadoCuenta` un `MaterialButton` `btnDevNuevoPago` (`Widget.Material3.Button`, `marginTop="16dp"`, `textAllCaps="false"`) con `@string/dev_btn_nuevo_pago` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- `PagoFragment.kt`: listener directo `findNavController().navigate(R.id.action_dev_pago_to_pago_form)` con comentario `// TEMPORAL-DISEÑO: borrar en etapa lógica`.

### res/navigation/nav_graph.xml
- Destino `pagoFormFragment` (`ui.pago.PagoFormFragment`, label `@string/pago_form_titulo`, `tools:layout="@layout/fragment_pago_form"`) al final del archivo.
- En `pagoFragment`, acción `action_dev_pago_to_pago_form` con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.

### res/values/strings.xml
- Agregar: `pago_form_titulo` ("Registrar pago"), `pago_form_seccion_cliente` ("Cliente"), `pago_form_cliente` ("Cliente"), `pago_form_seccion_pago` ("Pago"), `pago_form_tipo` ("Tipo de pago"), `pago_form_concepto` ("Concepto"), `pago_form_pedido` ("Pedido relacionado"), `pago_form_pedido_ayuda` ("Solo para compras de plantas"), `pago_form_seccion_monto` ("Monto y fecha"), `pago_form_monto` ("Monto"), `pago_form_prefijo_moneda` ("$"), `pago_form_fecha` ("Fecha"), `pago_form_guardar` ("Guardar") y `dev_btn_nuevo_pago` ("Nuevo pago", con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`).

### CLAUDE.md
- En "Pendientes de borrado": Pagos a Alta de pago: `action_dev_pago_to_pago_form`, `btnDevNuevoPago`, `dev_btn_nuevo_pago` y su listener en `PagoFragment`.
- Fila del módulo 10: agregar la tarea 37 y "alta de pago (tarea 37)"; quitar "ni alta de pago".
- En la decisión "Accesos al estado de cuenta", agregar que `btnRegistrarPago` del estado de cuenta abre el alta de pago (tarea 37) con el cliente ya elegido.

## Restricciones
- Solo el formulario. No crear selección de método de pago ni comprobantes (no están en la referencia).
- No crear BindingAdapter, `DatePicker` ni agregar librerías. No inventar propiedades en el ViewModel.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`).
- Desde Pagos, el botón "Nuevo pago" abre el formulario con los seis campos y el botón Guardar (que no hace nada).
- `grep TEMPORAL-DISEÑO` (sin contar los `.md`) pasa de 92 a 96 marcas.
- El layout nuevo no tiene textos fijos ni `@{...}`.
