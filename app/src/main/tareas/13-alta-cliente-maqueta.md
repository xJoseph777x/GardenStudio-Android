# Tarea 13: Alta de cliente (maqueta visual)

## Objetivo
Crear la pantalla de alta de cliente como maqueta de la etapa de diseño: formulario Material3 con nombre y teléfono, con el layout listo para DataBinding pero sin lógica de guardado. Se llega desde la lista de Clientes con un botón temporal. Requiere que la tarea 12 esté terminada.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteFormViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteFormFragment.kt
- app/src/main/res/layout/fragment_cliente_form.xml

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteFragment.kt (solo el listener temporal)
- app/src/main/res/layout/fragment_cliente.xml (solo el botón temporal)
- app/src/main/res/navigation/nav_graph.xml (solo el destino nuevo y la acción)
- app/src/main/res/values/strings.xml (solo agregar strings nuevos)
- app/src/main/CLAUDE.md (solo estado y pendientes de borrado)

## Archivos que NO se tocan
- Módulo 1 (Login), Dashboard, Jardines, `ClienteViewModel.kt`, repositorios, domain/, `AppModule.kt`, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml.

## Requisitos

### res/layout/fragment_cliente_form.xml
- `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.cliente.ClienteFormViewModel`.
- Raíz `LinearLayout` vertical con `?attr/colorSurface` y padding 24dp, como los demás layouts.
- Título `tvTitulo` con `@string/cliente_form_titulo` y `TextAppearance.Material3.HeadlineSmall`.
- Dos `TextInputLayout` con `style="@style/Widget.Material3.TextInputLayout.OutlinedBox"`, cada uno con su `TextInputEditText`:
  - `tilNombre` / `etNombre`, hint `@string/cliente_form_nombre`, `inputType="textPersonName"`.
  - `tilTelefono` / `etTelefono`, hint `@string/cliente_form_telefono`, `inputType="phone"`.
- `MaterialButton` `btnGuardar` con `style="@style/Widget.Material3.Button"` y `@string/cliente_form_guardar`. Sin `onClick` ni listener: el guardado llega en la etapa lógica.
- Sin textos fijos. Sin enlaces `@{...}` a propiedades que no existan.

### ui/cliente/ClienteFormViewModel.kt
- `class ClienteFormViewModel : ViewModel()`, sin constructor, sin propiedades ni funciones. Sin imports de android.*.
- Comentario: `// Maqueta de diseño: el estado y la lógica de guardado llegan en la etapa lógica.`
- No crear `_state`, repositorios ni eventos todavía.

### ui/cliente/ClienteFormFragment.kt
- Usa `FragmentClienteFormBinding.inflate`, asigna `binding.viewModel` y `binding.lifecycleOwner = viewLifecycleOwner`.
- `private val viewModel: ClienteFormViewModel by viewModels()` (sin `Factory`: el ViewModel no tiene dependencias; la `Factory` se agrega cuando reciba un repositorio).
- En `onDestroyView` libera `_binding`.
- Sin lógica de negocio ni navegación.

### res/navigation/nav_graph.xml
- Agregar el destino `clienteFormFragment` (`ui.cliente.ClienteFormFragment`, label `@string/cliente_form_titulo`, `tools:layout="@layout/fragment_cliente_form"`).
- Agregar en `clienteFragment` la acción `action_dev_cliente_to_cliente_form` con destino `clienteFormFragment`, con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- No cambiar IDs, acciones ni argumentos existentes.

### res/layout/fragment_cliente.xml y ClienteFragment.kt (acceso temporal)
- Agregar al final de `fragment_cliente.xml`, después del `RecyclerView`, un `MaterialButton` `btnDevNuevoCliente` (`Widget.Material3.Button`, `layout_marginTop="16dp"`) con `@string/dev_btn_nuevo_cliente` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- En `ClienteFragment.kt`, agregar su listener directo: `findNavController().navigate(R.id.action_dev_cliente_to_cliente_form)`, con comentario `// TEMPORAL-DISEÑO: borrar en etapa lógica`.
- No tocar el adaptador, el `navigationEvent` ni la `Factory`.

### res/values/strings.xml
- Agregar: `cliente_form_titulo` ("Nuevo cliente"), `cliente_form_nombre` ("Nombre"), `cliente_form_telefono` ("Teléfono"), `cliente_form_guardar` ("Guardar") y `dev_btn_nuevo_cliente` ("Nuevo cliente", con comentario TEMPORAL-DISEÑO). No modificar existentes.

### CLAUDE.md
- Agregar a "Pendientes de borrado" el acceso temporal: `action_dev_cliente_to_cliente_form`, `btnDevNuevoCliente`, `dev_btn_nuevo_cliente` y su listener en `ClienteFragment`.
- Actualizar el estado del Módulo 3 (alta de cliente en maqueta, tarea 13).

## Restricciones
- Solo crear los tres archivos listados.
- No crear BindingAdapter ni agregar librerías (`TextInputLayout` viene en Material 1.10.0).
- No guardar datos ni validar campos: es solo diseño.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`).
- Desde Clientes, el botón "Nuevo cliente" abre el formulario con los dos campos y el botón Guardar (que no hace nada).
- `ClienteFormViewModel` no importa nada de android.* y `grep TEMPORAL-DISEÑO` encuentra los cuatro puntos del acceso temporal.
- Al terminar, lista archivos creados, modificados y eliminados, y las desviaciones.
