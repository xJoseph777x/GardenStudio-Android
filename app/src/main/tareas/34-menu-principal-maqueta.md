# Tarea 34: Menú principal (maqueta visual)

## Objetivo
Crear el menú principal de la app como maqueta de la etapa de diseño: una pantalla con una tarjeta por cada módulo con pantalla propia (3 a 13), en dos columnas. En la etapa lógica reemplazará a los botones temporales y mostrará solo los módulos que permite el rol del usuario ("el rol del usuario determina qué módulos son visibles", módulo 1 de la referencia). Solo diseño: layout listo para DataBinding y sin lógica. Las tarjetas no navegan todavía. Se llega desde el Dashboard con un botón temporal.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/menu/MenuViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/menu/MenuFragment.kt
- app/src/main/res/layout/fragment_menu.xml

## Archivos a modificar
- app/src/main/res/layout/fragment_dashboard.xml (solo el botón temporal)
- app/src/main/java/com/example/triplejardines7/ui/dashboard/DashboardFragment.kt (solo el listener temporal)
- app/src/main/res/navigation/nav_graph.xml (solo el destino nuevo y la acción temporal)
- app/src/main/res/values/strings.xml (solo strings nuevos)
- app/src/main/CLAUDE.md (pendientes de borrado, estado y decisión abierta de roles)
- app/src/main/tareas/estados.md (reemplazar con la verificación de esta tarea)

## Archivos que NO se tocan
- Pantallas de los módulos, `DashboardViewModel.kt`, repositorios, `domain/`, `AppModule.kt`, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml, drawables, Proyecto_Jardineria_Referencia.md.

## Requisitos

### res/layout/fragment_menu.xml
- `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.menu.MenuViewModel`.
- Raíz `androidx.core.widget.NestedScrollView` (`fillViewport="true"`, `match_parent`, fondo `?attr/colorSurface`, `tools:context=".ui.menu.MenuFragment"`) con `LinearLayout` vertical y padding 24dp.
- `tvTitulo` con `@string/menu_titulo` y `HeadlineSmall`.
- Comentario: `<!-- Visibilidad por rol y navegación de cada tarjeta: se enlazan en la etapa lógica. -->`.
- Seis filas (`LinearLayout` horizontal, `marginTop="16dp"`) con dos tarjetas cada una (`0dp`, `layout_weight="1"`, 16dp de separación). La última fila lleva una sola tarjeta y un `Space` con peso 1 para conservar el ancho.
- Cada tarjeta: `MaterialCardView` `Widget.Material3.CardView.Elevated`, alto `96dp`, `clickable` y `focusable`, con un `TextView` centrado (`match_parent`, `gravity="center"`, padding 16dp, `TitleSmall`, `colorOnSurface`). IDs y textos, en este orden:
  - `cardMenuClientes` / `tvMenuClientes` (`@string/menu_clientes`)
  - `cardMenuCatalogo` / `tvMenuCatalogo` (`@string/menu_catalogo`)
  - `cardMenuInventario` / `tvMenuInventario` (`@string/menu_inventario`)
  - `cardMenuAgenda` / `tvMenuAgenda` (`@string/menu_agenda`)
  - `cardMenuRegistroVisita` / `tvMenuRegistroVisita` (`@string/menu_registro_visita`)
  - `cardMenuPedidos` / `tvMenuPedidos` (`@string/menu_pedidos`)
  - `cardMenuPagos` / `tvMenuPagos` (`@string/menu_pagos`)
  - `cardMenuContratos` / `tvMenuContratos` (`@string/menu_contratos`)
  - `cardMenuRanking` / `tvMenuRanking` (`@string/menu_ranking`)
  - `cardMenuPortafolio` / `tvMenuPortafolio` (`@string/menu_portafolio`)
  - `cardMenuReportes` / `tvMenuReportes` (`@string/menu_reportes`)
- Sin íconos (no se crean drawables en esta tarea), sin textos fijos ni `@{...}`.

### ui/menu/MenuViewModel.kt
- `class MenuViewModel : ViewModel()`, sin constructor, propiedades ni funciones. Sin imports de android.*.
- Comentario: `// Maqueta de diseño: los módulos visibles por rol y la navegación llegan en la etapa lógica.`

### ui/menu/MenuFragment.kt
- Mismo patrón que `ReporteFragment`: `FragmentMenuBinding.inflate`, `binding.viewModel`, `binding.lifecycleOwner = viewLifecycleOwner`, `by viewModels()` y `_binding = null` en `onDestroyView`. Sin listeners.

### Acceso temporal desde el Dashboard
- `fragment_dashboard.xml`: agregar justo después de `btnDevReportes` un `MaterialButton` `btnDevMenu` (`Widget.Material3.Button`, `marginTop="16dp"`, `textAllCaps="false"`) con `@string/dev_btn_menu` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- `DashboardFragment.kt`: listener directo `findNavController().navigate(R.id.action_dev_dashboard_to_menu)` con comentario `// TEMPORAL-DISEÑO: borrar en etapa lógica`.

### res/navigation/nav_graph.xml
- Destino `menuFragment` (`ui.menu.MenuFragment`, label `@string/menu_titulo`, `tools:layout="@layout/fragment_menu"`) al final del archivo.
- En `dashboardFragment`, acción `action_dev_dashboard_to_menu` con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.

### res/values/strings.xml
- Agregar: `menu_titulo` ("Menú principal"), `menu_clientes` ("Clientes"), `menu_catalogo` ("Catálogo de plantas"), `menu_inventario` ("Inventario"), `menu_agenda` ("Agenda de visitas"), `menu_registro_visita` ("Registro de visitas"), `menu_pedidos` ("Pedidos"), `menu_pagos` ("Pagos"), `menu_contratos` ("Contratos"), `menu_ranking` ("Ranking de jardineros"), `menu_portafolio` ("Portafolio"), `menu_reportes` ("Reportes") y `dev_btn_menu` ("Menú principal", con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`).

### CLAUDE.md
- En "Pendientes de borrado": Dashboard a Menú: `action_dev_dashboard_to_menu`, `btnDevMenu`, `dev_btn_menu` y su listener en `DashboardFragment`.
- Fila del módulo 1 o una fila nueva "Menú principal | 34 | Maqueta en diseño (tarea 34): una tarjeta por módulo, sin navegación ni filtro por rol."
- En "Pendientes y decisiones abiertas": **Roles y menú:** definir qué tarjetas del menú ve cada rol (Administrador, Jardinero, Vendedor, Cliente) y si el menú reemplaza al Dashboard como pantalla de inicio.

## Restricciones
- Solo el menú. No conectar las tarjetas ni filtrar por rol.
- No crear drawables, BindingAdapter ni agregar librerías. No inventar propiedades en el ViewModel.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`).
- Desde el Dashboard, el botón "Menú principal" abre la pantalla con las 11 tarjetas.
- `grep TEMPORAL-DISEÑO` (sin contar los `.md`) pasa de 80 a 84 marcas.
- El layout nuevo no tiene textos fijos ni `@{...}`.
