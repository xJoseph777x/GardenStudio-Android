# Tarea 31: Alta de contrato (maqueta visual)

## Objetivo
Crear la pantalla para registrar un contrato de servicio mensual (módulo 10, `UI_Contrato`) como maqueta de la etapa de diseño, con el mismo patrón que los altas anteriores (tareas 20 y 23): formulario Material3 con scroll, layout listo para DataBinding y sin lógica de guardado. Los campos salen de la lista de contratos (tarea 25): cliente, servicio contratado, vigencia (fecha de inicio y de fin) y mensualidad. Se llega desde la lista de Contratos con un botón temporal. Requiere que la tarea 25 esté terminada.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/contrato/ContratoFormViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/contrato/ContratoFormFragment.kt
- app/src/main/res/layout/fragment_contrato_form.xml

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/ui/contrato/ContratoFragment.kt (solo el listener temporal y sus imports)
- app/src/main/res/layout/fragment_contrato.xml (solo el botón temporal)
- app/src/main/res/navigation/nav_graph.xml (solo el destino nuevo y la acción temporal)
- app/src/main/res/values/strings.xml (solo strings nuevos)
- app/src/main/CLAUDE.md (pendientes de borrado y estado del módulo 10)
- app/src/main/tareas/estados.md (reemplazar con la verificación de esta tarea)

## Archivos que NO se tocan
- Módulos 1 a 9 y 11 a 13, `ContratoViewModel.kt`, `item_contrato.xml`, pagos, Dashboard, repositorios, `domain/`, `AppModule.kt`, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml, Proyecto_Jardineria_Referencia.md.

## Requisitos

### res/layout/fragment_contrato_form.xml
- `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.contrato.ContratoFormViewModel`.
- Raíz `androidx.core.widget.NestedScrollView` (`fillViewport="true"`, `match_parent`, fondo `?attr/colorSurface`, `tools:context=".ui.contrato.ContratoFormFragment"`) con `LinearLayout` vertical y padding 24dp.
- `tvTitulo` con `@string/contrato_form_titulo` y `HeadlineSmall`.
- Encabezados de sección (`TitleSmall`, `colorOnSurfaceVariant`, `marginTop="24dp"`):
  - `tvSeccionCliente` (`@string/contrato_form_seccion_cliente`): `tilCliente` / `etCliente` (menú desplegable, hint `@string/contrato_form_cliente`).
  - `tvSeccionServicio` (`@string/contrato_form_seccion_servicio`): `tilServicio` / `etServicio` (menú desplegable, hint `@string/contrato_form_servicio`).
  - `tvSeccionVigencia` (`@string/contrato_form_seccion_vigencia`): `tilFechaInicio` / `etFechaInicio` (hint `@string/contrato_form_fecha_inicio`, `inputType="date"`) y `tilFechaFin` / `etFechaFin` (hint `@string/contrato_form_fecha_fin`, `inputType="date"`), lado a lado en un `LinearLayout` horizontal con `layout_weight="1"` cada uno y 16dp de separación, como fecha y hora en la tarea 20.
  - `tvSeccionPago` (`@string/contrato_form_seccion_pago`): `tilMensualidad` / `etMensualidad` (hint `@string/contrato_form_mensualidad`, `inputType="numberDecimal"`, `prefixText` `@string/contrato_form_prefijo_moneda`).
- Menús desplegables: `OutlinedBox.ExposedDropdownMenu` + `MaterialAutoCompleteTextView` (`inputType="none"`), con comentario `<!-- Opciones: se cargan en la etapa lógica. -->`. Campos de texto: `OutlinedBox` + `TextInputEditText`. Todos los `TextInputLayout` con `marginTop="16dp"`.
- `btnGuardar` (`Widget.Material3.Button`, `match_parent`, `marginTop="24dp"`, `textAllCaps="false"`) con `@string/contrato_form_guardar`. Sin `onClick` ni listener.
- Sin textos fijos ni `@{...}` a propiedades.

### ui/contrato/ContratoFormViewModel.kt
- `class ContratoFormViewModel : ViewModel()`, sin constructor, propiedades ni funciones. Sin imports de android.*.
- Comentario: `// Maqueta de diseño: el estado, las opciones de los menús y la lógica de guardado llegan en la etapa lógica.`

### ui/contrato/ContratoFormFragment.kt
- Mismo patrón que `PedidoFormFragment`: `FragmentContratoFormBinding.inflate`, `binding.viewModel`, `binding.lifecycleOwner = viewLifecycleOwner`, `by viewModels()` y `_binding = null` en `onDestroyView`.

### Acceso temporal desde Contratos
- `fragment_contrato.xml`: agregar después de `rvContratos` un `MaterialButton` `btnDevNuevoContrato` (`Widget.Material3.Button`, `marginTop="16dp"`, `textAllCaps="false"`) con `@string/dev_btn_nuevo_contrato` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- `ContratoFragment.kt`: listener directo `findNavController().navigate(R.id.action_dev_contrato_to_contrato_form)` con comentario `// TEMPORAL-DISEÑO: borrar en etapa lógica`. Agregar imports (`R`, `findNavController`).

### res/navigation/nav_graph.xml
- Destino `contratoFormFragment` (`ui.contrato.ContratoFormFragment`, label `@string/contrato_form_titulo`, `tools:layout="@layout/fragment_contrato_form"`) al final del archivo.
- Convertir `contratoFragment` en elemento con hijos y agregarle la acción `action_dev_contrato_to_contrato_form` con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.

### res/values/strings.xml
- Agregar: `contrato_form_titulo` ("Nuevo contrato"), `contrato_form_seccion_cliente` ("Cliente"), `contrato_form_cliente` ("Cliente"), `contrato_form_seccion_servicio` ("Servicio"), `contrato_form_servicio` ("Servicio contratado"), `contrato_form_seccion_vigencia` ("Vigencia"), `contrato_form_fecha_inicio` ("Inicio"), `contrato_form_fecha_fin` ("Fin"), `contrato_form_seccion_pago` ("Pago"), `contrato_form_mensualidad` ("Mensualidad"), `contrato_form_prefijo_moneda` ("$"), `contrato_form_guardar` ("Guardar") y `dev_btn_nuevo_contrato` ("Nuevo contrato", con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`).

### CLAUDE.md
- En "Pendientes de borrado": Contratos a Alta de contrato: `action_dev_contrato_to_contrato_form`, `btnDevNuevoContrato`, `dev_btn_nuevo_contrato` y su listener en `ContratoFragment`.
- Fila del módulo 10: tareas "24, 25, 31" y estado "Maqueta de lista de pagos (tarea 24), con adeudo total y filtro por tipo, lista de contratos (tarea 25), con filtro por estado, y alta de contrato (tarea 31); filtros solo visuales. Sin lógica ni alta de pago."

## Restricciones
- Solo el formulario. No crear alta de pago ni estado de cuenta.
- No crear BindingAdapter, `DatePicker` ni agregar librerías. No inventar propiedades en el ViewModel.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`).
- Desde Contratos, el botón "Nuevo contrato" abre el formulario con los cinco campos y el botón Guardar (que no hace nada).
- `grep TEMPORAL-DISEÑO` (sin contar los `.md`) pasa de 68 a 72 marcas.
- El layout nuevo no tiene textos fijos ni `@{...}`.
