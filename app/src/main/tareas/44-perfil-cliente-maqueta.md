# Tarea 44: Perfil del cliente (maqueta visual)

## Objetivo
Crear la pantalla de perfil del cliente como maqueta de la etapa de diseño. Según la referencia, el rol Cliente es de "consumo del servicio: catálogo, pedidos, historial, calificaciones, portafolio propio", y la mejora aprobada del módulo 12 dice que "el cliente puede consultar el portafolio de su propio jardín desde su perfil". La pantalla muestra los datos del cliente (de `Persona`) y seis accesos a lo que el cliente usa: Mi jardín (portafolio, tarea 33), Mis pedidos, Estado de cuenta (tarea 36), Historial de servicios, Calificar servicios (tarea 29) y Catálogo de plantas. Además, botones para editar el perfil y cerrar sesión. Solo diseño: layout listo para DataBinding, valores de ejemplo con `tools:` y sin lógica. Las tarjetas no navegan todavía. Se llega desde el Dashboard con un botón temporal.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/cliente/PerfilClienteViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/cliente/PerfilClienteFragment.kt
- app/src/main/res/layout/fragment_perfil_cliente.xml

## Archivos a modificar
- app/src/main/res/layout/fragment_dashboard.xml (solo el botón temporal)
- app/src/main/java/com/example/triplejardines7/ui/dashboard/DashboardFragment.kt (solo el listener temporal)
- app/src/main/res/navigation/nav_graph.xml (solo el destino nuevo y la acción temporal)
- app/src/main/res/values/strings.xml (solo strings nuevos)
- app/src/main/CLAUDE.md (pendientes de borrado, estado del módulo 3 y decisión de roles)
- app/src/main/tareas/estados.md (reemplazar con la verificación de esta tarea)

## Archivos que NO se tocan
- `DashboardViewModel.kt`, las pantallas a las que apuntan los accesos (tareas 22, 29, 33, 36 y 17), el detalle y el alta de cliente, repositorios, `domain/`, `AppModule.kt`, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml, drawables, Proyecto_Jardineria_Referencia.md.

## Requisitos

### res/layout/fragment_perfil_cliente.xml
- `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.cliente.PerfilClienteViewModel`.
- Raíz `androidx.core.widget.NestedScrollView` (`fillViewport="true"`, `match_parent`, fondo `?attr/colorSurface`, `tools:context=".ui.cliente.PerfilClienteFragment"`) con `LinearLayout` vertical y padding 24dp.
- `tvTitulo` con `@string/perfil_cliente_titulo` y `HeadlineSmall`.
- Datos: `MaterialCardView` `cardDatos` (`Widget.Material3.CardView.Elevated`, `marginTop="16dp"`) con `LinearLayout` vertical (padding 16dp): `tvNombre` (`TitleLarge`, `tools:text="Nombre del cliente"`) y, con `BodyMedium` y `colorOnSurfaceVariant`, `tvCorreo` (`marginTop="4dp"`, `tools:text="Correo electrónico"`), `tvTelefono` (`tools:text="Teléfono"`) y `tvDireccion` (`tools:text="Dirección"`). Comentario: `<!-- Datos de Persona del cliente con sesión iniciada: se enlazan en la etapa lógica. -->`.
- `btnEditarPerfil` (`Widget.Material3.Button.TextButton`, `wrap_content`, `layout_gravity="end"`, `textAllCaps="false"`) con `@string/perfil_cliente_editar`. Sin listener.
- `tvSeccionAccesos` (`TitleSmall`, `colorOnSurfaceVariant`, `marginTop="16dp"`, `@string/perfil_cliente_seccion_accesos`). Comentario: `<!-- Navegación de cada acceso: se enlaza en la etapa lógica. -->`.
- Seis tarjetas de acceso, una debajo de otra (`MaterialCardView` `Widget.Material3.CardView.Outlined`, `match_parent`, `marginTop="8dp"`, `clickable`/`focusable`), cada una con `LinearLayout` vertical (padding 16dp), un título (`TitleSmall`, `colorOnSurface`) y una descripción (`BodySmall`, `colorOnSurfaceVariant`). IDs y textos, en este orden:
  - `cardMiJardin`: `tvMiJardin` (`@string/perfil_cliente_mi_jardin`) y `tvMiJardinDescripcion` (`@string/perfil_cliente_mi_jardin_descripcion`).
  - `cardMisPedidos`: `tvMisPedidos` y `tvMisPedidosDescripcion`.
  - `cardEstadoCuenta`: `tvEstadoCuenta` y `tvEstadoCuentaDescripcion`.
  - `cardHistorial`: `tvHistorial` y `tvHistorialDescripcion`.
  - `cardCalificar`: `tvCalificar` y `tvCalificarDescripcion`.
  - `cardCatalogo`: `tvCatalogo` y `tvCatalogoDescripcion`.
- `btnCerrarSesion` (`Widget.Material3.Button.OutlinedButton`, `match_parent`, `marginTop="24dp"`, `textAllCaps="false"`) con `@string/perfil_cliente_cerrar_sesion`. Sin listener.
- Sin íconos, textos fijos ni `@{...}`.

### ui/cliente/PerfilClienteViewModel.kt
- `class PerfilClienteViewModel : ViewModel()`, sin constructor, propiedades ni funciones. Sin imports de android.*.
- Comentario: `// Maqueta de diseño: el estado, los datos del cliente con sesión y la navegación llegan en la etapa lógica.`

### ui/cliente/PerfilClienteFragment.kt
- Mismo patrón que `ClienteDetalleFragment`: `FragmentPerfilClienteBinding.inflate`, `binding.viewModel`, `binding.lifecycleOwner = viewLifecycleOwner`, `by viewModels()` y `_binding = null` en `onDestroyView`. Sin listeners.

### Acceso temporal desde el Dashboard
- `fragment_dashboard.xml`: agregar justo después de `btnDevMenu` un `MaterialButton` `btnDevPerfilCliente` (`Widget.Material3.Button`, `marginTop="16dp"`, `textAllCaps="false"`) con `@string/dev_btn_perfil_cliente` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- `DashboardFragment.kt`: listener directo `findNavController().navigate(R.id.action_dev_dashboard_to_perfil_cliente)` con comentario `// TEMPORAL-DISEÑO: borrar en etapa lógica`.

### res/navigation/nav_graph.xml
- Destino `perfilClienteFragment` (`ui.cliente.PerfilClienteFragment`, label `@string/perfil_cliente_titulo`, `tools:layout="@layout/fragment_perfil_cliente"`) al final del archivo.
- En `dashboardFragment`, acción `action_dev_dashboard_to_perfil_cliente` con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.

### res/values/strings.xml
- Agregar:
  - `perfil_cliente_titulo` ("Mi perfil"), `perfil_cliente_editar` ("Editar datos"), `perfil_cliente_seccion_accesos` ("Mis servicios"), `perfil_cliente_cerrar_sesion` ("Cerrar sesión").
  - `perfil_cliente_mi_jardin` ("Mi jardín") / `perfil_cliente_mi_jardin_descripcion` ("Fotos de antes y después de los trabajos").
  - `perfil_cliente_mis_pedidos` ("Mis pedidos") / `perfil_cliente_mis_pedidos_descripcion` ("Plantas pedidas y su estado").
  - `perfil_cliente_estado_cuenta` ("Estado de cuenta") / `perfil_cliente_estado_cuenta_descripcion` ("Cargos, pagos y adeudo").
  - `perfil_cliente_historial` ("Historial de servicios") / `perfil_cliente_historial_descripcion` ("Visitas realizadas a mis jardines").
  - `perfil_cliente_calificar` ("Calificar servicios") / `perfil_cliente_calificar_descripcion` ("Visitas pendientes de calificar").
  - `perfil_cliente_catalogo` ("Catálogo de plantas") / `perfil_cliente_catalogo_descripcion` ("Especies disponibles y sus cuidados").
  - `dev_btn_perfil_cliente` ("Perfil del cliente", con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`).

### CLAUDE.md
- En "Pendientes de borrado": Dashboard a Perfil del cliente: `action_dev_dashboard_to_perfil_cliente`, `btnDevPerfilCliente`, `dev_btn_perfil_cliente` y su listener en `DashboardFragment`.
- Fila del módulo 3: agregar la tarea 44 y "Tarea 44 (perfil del cliente con sus datos y accesos a sus servicios) en maqueta."
- En la decisión "Roles y menú": agregar que el perfil del cliente (tarea 44) puede ser la pantalla de inicio del rol Cliente, y que sus tarjetas deben abrir las pantallas filtradas por ese cliente.

## Restricciones
- Solo el perfil. No crear la edición de datos ni la sesión.
- No conectar las tarjetas ni filtrar por cliente (es lógica).
- No crear drawables, BindingAdapter ni agregar librerías. No inventar propiedades en el ViewModel.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`).
- Desde el Dashboard, el botón "Perfil del cliente" abre la pantalla con los datos, las seis tarjetas y los botones Editar datos y Cerrar sesión (que no hacen nada).
- `grep TEMPORAL-DISEÑO` (sin contar los `.md`) pasa de 120 a 124 marcas.
- El layout nuevo no tiene textos fijos ni `@{...}`.
