# Tarea 33: Portafolio del jardín del cliente (maqueta visual)

## Objetivo
Crear la pantalla del portafolio que ve el cliente de su propio jardín (módulo 12) como maqueta de la etapa de diseño. Es la mejora aprobada de la referencia: "el cliente puede consultar el portafolio de su propio jardín desde su perfil, no solo el catálogo general. Da transparencia y valor al servicio". La pantalla muestra el jardín del cliente (nombre y dirección), un selector de jardín para clientes con más de uno (solo visual) y la lista de trabajos realizados (reutiliza `item_portafolio.xml` de la tarea 27). Solo diseño: layout listo para DataBinding, valores de ejemplo con `tools:` y sin lógica. Como el perfil del cliente todavía no existe (depende de los roles), se llega desde el Portafolio general con un botón temporal. Requiere que la tarea 27 esté terminada.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/portafolio/PortafolioClienteViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/portafolio/PortafolioClienteFragment.kt
- app/src/main/res/layout/fragment_portafolio_cliente.xml

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/ui/portafolio/PortafolioFragment.kt (solo el listener temporal y sus imports)
- app/src/main/res/layout/fragment_portafolio.xml (solo el botón temporal)
- app/src/main/res/navigation/nav_graph.xml (solo el destino nuevo y la acción temporal)
- app/src/main/res/values/strings.xml (solo strings nuevos)
- app/src/main/CLAUDE.md (pendientes de borrado y estado del módulo 12)
- app/src/main/tareas/estados.md (reemplazar con la verificación de esta tarea)

## Archivos que NO se tocan
- `PortafolioViewModel.kt`, `item_portafolio.xml` (solo se reutiliza), otros módulos, repositorios, `domain/`, `AppModule.kt`, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml, Proyecto_Jardineria_Referencia.md.

## Requisitos

### res/layout/fragment_portafolio_cliente.xml
- `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.portafolio.PortafolioClienteViewModel`.
- Raíz `LinearLayout` vertical, `match_parent`, fondo `?attr/colorSurface`, padding 24dp, `tools:context=".ui.portafolio.PortafolioClienteFragment"`.
- `tvTitulo` con `@string/portafolio_cliente_titulo` y `HeadlineSmall`.
- Selector: `tilJardin` / `etJardin` (`OutlinedBox.ExposedDropdownMenu`, `MaterialAutoCompleteTextView` con `inputType="none"`, `marginTop="16dp"`, hint `@string/portafolio_cliente_jardin`). Comentario: `<!-- Jardines del cliente: se cargan en la etapa lógica. -->`.
- Jardín: `MaterialCardView` `cardJardin` (`Widget.Material3.CardView.Elevated`, `marginTop="16dp"`) con `LinearLayout` vertical (padding 16dp): `tvNombreJardin` (`TitleMedium`, `tools:text="Nombre del jardín"`) y `tvDireccion` (`BodyMedium`, `colorOnSurfaceVariant`, `tools:text="Dirección"`). Comentario: `<!-- Datos del jardín: se enlazan en la etapa lógica. -->`.
- `tvSeccionTrabajos` (`TitleSmall`, `colorOnSurfaceVariant`, `marginTop="24dp"`, `@string/portafolio_cliente_seccion_trabajos`).
- `RecyclerView` `rvTrabajos` (`0dp` de alto, `layout_weight="1"`, `marginTop="8dp"`, `tools:listitem="@layout/item_portafolio"`, `tools:itemCount="2"`).
- Sin textos fijos ni `@{...}` a propiedades.

### ui/portafolio/PortafolioClienteViewModel.kt
- `class PortafolioClienteViewModel : ViewModel()`, sin constructor, propiedades ni funciones. Sin imports de android.*.
- Comentario: `// Maqueta de diseño: el estado, los jardines del cliente y sus trabajos llegan en la etapa lógica.`

### ui/portafolio/PortafolioClienteFragment.kt
- Mismo patrón que `PortafolioFragment`: `FragmentPortafolioClienteBinding.inflate`, `binding.viewModel`, `binding.lifecycleOwner = viewLifecycleOwner`, `by viewModels()` y `_binding = null` en `onDestroyView`.

### Acceso temporal desde Portafolio
- `fragment_portafolio.xml`: agregar después de `rvTrabajos` un `MaterialButton` `btnDevPortafolioCliente` (`Widget.Material3.Button`, `marginTop="16dp"`, `textAllCaps="false"`) con `@string/dev_btn_portafolio_cliente` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- `PortafolioFragment.kt`: listener directo `findNavController().navigate(R.id.action_dev_portafolio_to_portafolio_cliente)` con comentario `// TEMPORAL-DISEÑO: borrar en etapa lógica`. Agregar imports (`R`, `findNavController`).

### res/navigation/nav_graph.xml
- Destino `portafolioClienteFragment` (`ui.portafolio.PortafolioClienteFragment`, label `@string/portafolio_cliente_titulo`, `tools:layout="@layout/fragment_portafolio_cliente"`) al final del archivo.
- Convertir `portafolioFragment` en elemento con hijos y agregarle la acción `action_dev_portafolio_to_portafolio_cliente` con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.

### res/values/strings.xml
- Agregar: `portafolio_cliente_titulo` ("Mi jardín"), `portafolio_cliente_jardin` ("Jardín"), `portafolio_cliente_seccion_trabajos` ("Trabajos realizados") y `dev_btn_portafolio_cliente` ("Vista del cliente", con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`).

### CLAUDE.md
- En "Pendientes de borrado": Portafolio a Vista del cliente: `action_dev_portafolio_to_portafolio_cliente`, `btnDevPortafolioCliente`, `dev_btn_portafolio_cliente` y su listener en `PortafolioFragment`.
- Fila del módulo 12: tareas "27, 33" y estado "Maqueta del portafolio general (tarea 27): fotos antes/después, filtros por jardín y servicio y marca Destacado; y del portafolio del jardín del cliente (tarea 33). Solo visuales. Sin lógica ni acceso desde el perfil del cliente."

## Restricciones
- Solo la pantalla del cliente. No crear el perfil del cliente ni el control por roles.
- No crear BindingAdapter ni agregar librerías. No inventar propiedades en el ViewModel.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`).
- Desde Portafolio, el botón "Vista del cliente" abre la pantalla con el selector, el jardín y la sección de trabajos.
- `grep TEMPORAL-DISEÑO` (sin contar los `.md`) pasa de 76 a 80 marcas.
- El layout nuevo no tiene textos fijos ni `@{...}`.
