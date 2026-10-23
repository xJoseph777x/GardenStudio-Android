# Tarea 35: Detalle del cliente (maqueta visual)

## Objetivo
Crear la pantalla de detalle de un cliente (módulo 3) como maqueta de la etapa de diseño. Según la referencia, el módulo hace el "registro y administración de datos de cada cliente, sus jardines asociados, contratos activos y estado de cuenta". La pantalla reúne esas cuatro partes: datos del cliente, sus jardines (reutiliza `item_jardin.xml`), sus contratos activos (reutiliza `item_contrato.xml`) y un resumen del estado de cuenta con el adeudo y un botón para verlo completo (la pantalla de estado de cuenta será la tarea 36). Solo diseño: layout listo para DataBinding, valores de ejemplo con `tools:` y sin lógica. Se llega desde la lista de Clientes con un botón temporal.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteDetalleViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteDetalleFragment.kt
- app/src/main/res/layout/fragment_cliente_detalle.xml

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteFragment.kt (solo el listener temporal)
- app/src/main/res/layout/fragment_cliente.xml (solo el botón temporal)
- app/src/main/res/navigation/nav_graph.xml (solo el destino nuevo y la acción temporal)
- app/src/main/res/values/strings.xml (solo strings nuevos)
- app/src/main/CLAUDE.md (pendientes de borrado y estado del módulo 3)
- app/src/main/tareas/estados.md (reemplazar con la verificación de esta tarea)

## Archivos que NO se tocan
- `ClienteViewModel.kt`, el adaptador y la navegación existente de `ClienteFragment` (`action_cliente_to_jardin`), el alta de cliente, `item_jardin.xml` e `item_contrato.xml` (solo se reutilizan), otros módulos, repositorios, `domain/`, `AppModule.kt`, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml, Proyecto_Jardineria_Referencia.md.

## Requisitos

### res/layout/fragment_cliente_detalle.xml
- `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.cliente.ClienteDetalleViewModel`.
- Raíz `androidx.core.widget.NestedScrollView` (`fillViewport="true"`, `match_parent`, fondo `?attr/colorSurface`, `tools:context=".ui.cliente.ClienteDetalleFragment"`) con `LinearLayout` vertical y padding 24dp.
- `tvTitulo` con `@string/cliente_detalle_titulo` y `HeadlineSmall`.
- Datos del cliente: `MaterialCardView` `cardDatos` (`Widget.Material3.CardView.Elevated`, `marginTop="16dp"`) con `LinearLayout` vertical (padding 16dp): `tvNombre` (`TitleLarge`, `colorOnSurface`, `tools:text="Nombre del cliente"`), y con `BodyMedium` y `colorOnSurfaceVariant`: `tvRfc` (`marginTop="4dp"`, `tools:text="RFC"`), `tvTelefono` (`tools:text="Teléfono"`), `tvCorreo` (`tools:text="Correo electrónico"`) y `tvDireccion` (`tools:text="Dirección"`). Comentario: `<!-- Datos de Persona del cliente: se enlazan en la etapa lógica. -->`.
- Encabezados de sección (`TitleSmall`, `colorOnSurfaceVariant`, `marginTop="24dp"`):
  - `tvSeccionJardines` (`@string/cliente_detalle_seccion_jardines`) y `RecyclerView` `rvJardines` (`wrap_content`, `nestedScrollingEnabled="false"`, `marginTop="8dp"`, `tools:listitem="@layout/item_jardin"`, `tools:itemCount="2"`).
  - `tvSeccionContratos` (`@string/cliente_detalle_seccion_contratos`) y `RecyclerView` `rvContratos` (igual, con `tools:listitem="@layout/item_contrato"` y `tools:itemCount="1"`).
  - `tvSeccionEstadoCuenta` (`@string/cliente_detalle_seccion_estado_cuenta`).
- Estado de cuenta: `MaterialCardView` `cardEstadoCuenta` (`Widget.Material3.CardView.Filled`, `marginTop="8dp"`) con `LinearLayout` horizontal (padding 16dp, `gravity="center_vertical"`): `tvAdeudoEtiqueta` (`0dp`, peso 1, `TitleMedium`, `@string/cliente_detalle_adeudo`) y `tvAdeudo` (`TitleLarge`, `?attr/colorError`, `tools:text="$0.00"`). Comentario: `<!-- Adeudo del cliente: lo calcula el ViewModel en la etapa lógica. -->`.
- `btnVerEstadoCuenta` (`Widget.Material3.Button.OutlinedButton`, `match_parent`, `marginTop="8dp"`, `textAllCaps="false"`) con `@string/cliente_detalle_ver_estado_cuenta`. Comentario: `<!-- Navegación al estado de cuenta (tarea 36): se enlaza en la etapa lógica. -->`. Sin listener.
- Sin textos fijos ni `@{...}` a propiedades.

### ui/cliente/ClienteDetalleViewModel.kt
- `class ClienteDetalleViewModel : ViewModel()`, sin constructor, propiedades ni funciones. Sin imports de android.*.
- Comentario: `// Maqueta de diseño: el estado, el cliente, sus jardines, contratos y adeudo llegan en la etapa lógica.`

### ui/cliente/ClienteDetalleFragment.kt
- Mismo patrón que `ClienteFormFragment`: `FragmentClienteDetalleBinding.inflate`, `binding.viewModel`, `binding.lifecycleOwner = viewLifecycleOwner`, `by viewModels()` y `_binding = null` en `onDestroyView`. Sin adaptadores ni listeners.

### Acceso temporal desde Clientes
- `fragment_cliente.xml`: agregar después de `btnDevNuevoCliente` un `MaterialButton` `btnDevDetalleCliente` (`Widget.Material3.Button`, `marginTop="16dp"`, `textAllCaps="false"`) con `@string/dev_btn_detalle_cliente` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- `ClienteFragment.kt`: listener directo `findNavController().navigate(R.id.action_dev_cliente_to_cliente_detalle)` con comentario `// TEMPORAL-DISEÑO: borrar en etapa lógica`, después del listener de `btnDevNuevoCliente`.

### res/navigation/nav_graph.xml
- Destino `clienteDetalleFragment` (`ui.cliente.ClienteDetalleFragment`, label `@string/cliente_detalle_titulo`, `tools:layout="@layout/fragment_cliente_detalle"`) al final del archivo.
- En `clienteFragment`, acción `action_dev_cliente_to_cliente_detalle` con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`. No cambiar `action_cliente_to_jardin`.

### res/values/strings.xml
- Agregar: `cliente_detalle_titulo` ("Detalle del cliente"), `cliente_detalle_seccion_jardines` ("Jardines"), `cliente_detalle_seccion_contratos` ("Contratos activos"), `cliente_detalle_seccion_estado_cuenta` ("Estado de cuenta"), `cliente_detalle_adeudo` ("Adeudo"), `cliente_detalle_ver_estado_cuenta` ("Ver estado de cuenta") y `dev_btn_detalle_cliente` ("Ver detalle", con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`).

### CLAUDE.md
- En "Pendientes de borrado": Clientes a Detalle del cliente: `action_dev_cliente_to_cliente_detalle`, `btnDevDetalleCliente`, `dev_btn_detalle_cliente` y su listener en `ClienteFragment`.
- Fila del módulo 3: agregar la tarea 35 y "Tarea 35 (detalle del cliente con jardines, contratos activos y adeudo) en maqueta, sin commitear."
- En "Pendientes y decisiones abiertas": **Clic en un cliente:** hoy abre sus Jardines (tarea 09). En la etapa lógica conviene que abra el detalle del cliente y que los jardines se abran desde ahí.

## Restricciones
- Solo el detalle. No cambiar a dónde navega el clic de la lista de clientes (es lógica y es otra tarea).
- No crear la pantalla de estado de cuenta (tarea 36).
- No crear BindingAdapter ni agregar librerías. No inventar propiedades en el ViewModel.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`).
- Desde Clientes, el botón "Ver detalle" abre la pantalla con los datos, Jardines, Contratos activos, el adeudo y el botón Ver estado de cuenta (que no hace nada).
- `grep TEMPORAL-DISEÑO` (sin contar los `.md`) pasa de 84 a 88 marcas.
- El layout nuevo no tiene textos fijos ni `@{...}`.
