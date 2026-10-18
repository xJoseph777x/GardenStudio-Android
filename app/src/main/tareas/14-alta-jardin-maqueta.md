# Tarea 14: Alta de jardín (maqueta visual) y scroll en los formularios

## Objetivo
Crear la pantalla de alta de jardín como maqueta de la etapa de diseño, con el mismo patrón que el alta de cliente (tarea 13): formulario Material3 con nombre y dirección, layout listo para DataBinding y sin lógica de guardado. Se llega desde la lista de Jardines con un botón temporal. Además, hacer que los formularios se desplacen para que el teclado no tape el botón Guardar. Requiere que la tarea 13 esté terminada.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/jardin/JardinFormViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/jardin/JardinFormFragment.kt
- app/src/main/res/layout/fragment_jardin_form.xml

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/ui/jardin/JardinFragment.kt (solo el listener temporal)
- app/src/main/res/layout/fragment_jardin.xml (solo el botón temporal)
- app/src/main/res/layout/fragment_cliente_form.xml (solo envolver el contenido en scroll)
- app/src/main/res/navigation/nav_graph.xml (solo el destino nuevo y la acción)
- app/src/main/res/values/strings.xml (solo agregar strings nuevos)
- app/src/main/CLAUDE.md (solo estado y pendientes de borrado)

## Archivos que NO se tocan
- Módulo 1 (Login), Dashboard, `ClienteFormFragment.kt`, `ClienteFormViewModel.kt`, `JardinViewModel.kt`, repositorios, domain/, `AppModule.kt`, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml.

## Requisitos

### res/layout/fragment_jardin_form.xml
- `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.jardin.JardinFormViewModel`.
- Raíz `androidx.core.widget.NestedScrollView` (`fillViewport="true"`, ancho y alto `match_parent`, fondo `?attr/colorSurface`) con un `LinearLayout` vertical y padding 24dp dentro, como en el Dashboard.
- Título `tvTitulo` con `@string/jardin_form_titulo` y `TextAppearance.Material3.HeadlineSmall`.
- Dos `TextInputLayout` con `style="@style/Widget.Material3.TextInputLayout.OutlinedBox"`, cada uno con su `TextInputEditText`:
  - `tilNombre` / `etNombre`, hint `@string/jardin_form_nombre`, `inputType="textCapWords"`.
  - `tilDireccion` / `etDireccion`, hint `@string/jardin_form_direccion`, `inputType="textPostalAddress"`.
- `MaterialButton` `btnGuardar` con `style="@style/Widget.Material3.Button"`, `@string/jardin_form_guardar` y `textAllCaps="false"`. Sin `onClick` ni listener.
- Sin textos fijos. Sin enlaces `@{...}` a propiedades que no existan.

### ui/jardin/JardinFormViewModel.kt
- `class JardinFormViewModel : ViewModel()`, sin constructor, propiedades ni funciones. Sin imports de android.*.
- Comentario: `// Maqueta de diseño: el estado y la lógica de guardado llegan en la etapa lógica.`
- No recibir ni guardar el `clienteId` todavía.

### ui/jardin/JardinFormFragment.kt
- Mismo patrón que `ClienteFormFragment`: `FragmentJardinFormBinding.inflate`, `binding.viewModel`, `binding.lifecycleOwner = viewLifecycleOwner`, `by viewModels()` (sin `Factory`: el ViewModel no tiene dependencias) y `_binding = null` en `onDestroyView`.
- Sin lógica de negocio ni navegación.

### res/navigation/nav_graph.xml
- Agregar el destino `jardinFormFragment` (`ui.jardin.JardinFormFragment`, label `@string/jardin_form_titulo`, `tools:layout="@layout/fragment_jardin_form"`).
- Agregar en `jardinFragment` la acción `action_dev_jardin_to_jardin_form` con destino `jardinFormFragment`, con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- No cambiar IDs, acciones ni el argumento `clienteId` existentes.

### res/layout/fragment_jardin.xml y JardinFragment.kt (acceso temporal)
- Agregar al final de `fragment_jardin.xml`, después del `RecyclerView`, un `MaterialButton` `btnDevNuevoJardin` (`Widget.Material3.Button`, `layout_marginTop="16dp"`, `textAllCaps="false"`) con `@string/dev_btn_nuevo_jardin` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- En `JardinFragment.kt`, agregar su listener directo: `findNavController().navigate(R.id.action_dev_jardin_to_jardin_form)`, con comentario `// TEMPORAL-DISEÑO: borrar en etapa lógica`. Agregar los imports que falten (`findNavController`).
- No tocar el adaptador, la `Factory` ni `ARG_CLIENTE_ID`.

### res/layout/fragment_cliente_form.xml (scroll)
- Envolver el `LinearLayout` actual en un `androidx.core.widget.NestedScrollView` (`fillViewport="true"`, `match_parent`, fondo `?attr/colorSurface`). El `LinearLayout` conserva su padding y sus hijos; mover el fondo al scroll.
- No cambiar IDs, textos, `<data>` ni el comportamiento.

### res/values/strings.xml
- Agregar: `jardin_form_titulo` ("Nuevo jardín"), `jardin_form_nombre` ("Nombre"), `jardin_form_direccion` ("Dirección"), `jardin_form_guardar` ("Guardar") y `dev_btn_nuevo_jardin` ("Nuevo jardín", con comentario TEMPORAL-DISEÑO). No modificar existentes.

### CLAUDE.md
- Agregar a "Pendientes de borrado" el acceso temporal: `action_dev_jardin_to_jardin_form`, `btnDevNuevoJardin`, `dev_btn_nuevo_jardin` y su listener en `JardinFragment`.
- Actualizar el estado de los módulos 3 y 4 (tarea 14).

## Restricciones
- Solo crear los tres archivos listados.
- No crear BindingAdapter ni agregar librerías (`NestedScrollView` ya se usa en el Dashboard).
- No guardar datos ni validar campos: es solo diseño.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`).
- Desde Jardines, el botón "Nuevo jardín" abre el formulario con los dos campos y el botón Guardar (que no hace nada).
- Los dos formularios se desplazan con el teclado abierto y el botón Guardar sigue alcanzable.
- `JardinFormViewModel` no importa nada de android.* y `grep TEMPORAL-DISEÑO` encuentra los cuatro puntos del acceso temporal de jardín.
- Al terminar, lista archivos creados, modificados y eliminados, y las desviaciones.
