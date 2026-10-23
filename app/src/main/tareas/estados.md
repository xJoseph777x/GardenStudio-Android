# Estados de verificación

## Tareas 27 a 34 (maquetas visuales)

Verificación conjunta. Las tareas 27 a 31 se compilaron juntas y la 32 a 34 en una segunda compilación.

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| Tarea 27: Portafolio (`PortafolioFragment`, `fragment_portafolio.xml`, `item_portafolio.xml`) | OK | `ui/portafolio/`, `res/layout/fragment_portafolio.xml` |
| Tarea 28: Reportes (filtro de periodo y 6 indicadores) | OK | `ui/reporte/`, `res/layout/fragment_reporte.xml` |
| Tarea 29: Calificar visita (`RatingBar` 1 a 5 y comentario) | OK | `ui/calificacion/CalificarVisitaFragment.kt`, `res/layout/fragment_calificar_visita.xml` |
| Tarea 30: Historial de movimientos de inventario | OK | `ui/insumo/HistorialInsumoFragment.kt`, `res/layout/fragment_historial_insumo.xml`, `item_movimiento_insumo.xml` |
| Tarea 31: Alta de contrato | OK | `ui/contrato/ContratoFormFragment.kt`, `res/layout/fragment_contrato_form.xml` |
| Tarea 32: Detalle de pedido (reutiliza `item_detalle_pedido.xml`) | OK | `ui/pedido/PedidoDetalleFragment.kt`, `res/layout/fragment_pedido_detalle.xml` |
| Tarea 33: Portafolio del cliente (reutiliza `item_portafolio.xml`) | OK | `ui/portafolio/PortafolioClienteFragment.kt`, `res/layout/fragment_portafolio_cliente.xml` |
| Tarea 34: Menú principal (11 tarjetas) | OK | `ui/menu/`, `res/layout/fragment_menu.xml`: 11 `cardMenu` |
| ViewModels nuevos sin constructor, propiedades ni imports `android.*` | OK | 8 ViewModels, cada uno con solo `import androidx.lifecycle.ViewModel` y su comentario de maqueta |
| Fragments nuevos con `inflate`, `viewModel`, `lifecycleOwner`, `by viewModels()` y `_binding = null` | OK | 8 Fragments con el mismo patrón que `InsumoFragment` |
| Layouts nuevos sin textos fijos ni `@{...}` | OK | `grep` de `@{`, `android:text="` y `android:hint="` sin `@` en los 10 layouts nuevos: sin resultados |
| Accesos temporales con marca TEMPORAL-DISEÑO | OK | `grep TEMPORAL-DISEÑO` (sin `.md`): de 52 a 84 marcas (4 por tarea) |
| Pendientes de borrado de las 8 tareas en `CLAUDE.md` | OK | "Pendientes de borrado": Portafolio, Reportes, Calificar visita, Historial, Alta de contrato, Detalle de pedido, Vista del cliente y Menú |
| Tabla de estado de `CLAUDE.md` actualizada (módulos 6, 9, 10, 11, 12, 13 y Menú) | OK | `CLAUDE.md`, sección "Estado del proyecto" |
| Prefijo `ratingX` agregado | OK | `CLAUDE.md`, "Patrón de código" |
| Decisión abierta "Roles y menú" registrada | OK | `CLAUDE.md`, "Pendientes y decisiones abiertas" |
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug`: BUILD SUCCESSFUL (tareas 27 a 31 y después 32 a 34), sin warnings |

### Archivos creados
- Tareas: `tareas/27-portafolio-maqueta.md` a `tareas/34-menu-principal-maqueta.md`.
- Kotlin: `ui/portafolio/PortafolioFragment.kt`, `PortafolioViewModel.kt`, `PortafolioClienteFragment.kt`, `PortafolioClienteViewModel.kt`; `ui/reporte/ReporteFragment.kt`, `ReporteViewModel.kt`; `ui/calificacion/CalificarVisitaFragment.kt`, `CalificarVisitaViewModel.kt`; `ui/insumo/HistorialInsumoFragment.kt`, `HistorialInsumoViewModel.kt`; `ui/contrato/ContratoFormFragment.kt`, `ContratoFormViewModel.kt`; `ui/pedido/PedidoDetalleFragment.kt`, `PedidoDetalleViewModel.kt`; `ui/menu/MenuFragment.kt`, `MenuViewModel.kt`.
- Layouts: `fragment_portafolio.xml`, `item_portafolio.xml`, `fragment_reporte.xml`, `fragment_calificar_visita.xml`, `fragment_historial_insumo.xml`, `item_movimiento_insumo.xml`, `fragment_contrato_form.xml`, `fragment_pedido_detalle.xml`, `fragment_portafolio_cliente.xml`, `fragment_menu.xml`.

### Archivos modificados
- `ui/dashboard/DashboardFragment.kt` y `res/layout/fragment_dashboard.xml` (accesos a Portafolio, Reportes y Menú).
- `ui/calificacion/CalificacionFragment.kt`, `ui/insumo/InsumoFragment.kt`, `ui/contrato/ContratoFragment.kt`, `ui/pedido/PedidoFragment.kt` y `ui/portafolio/PortafolioFragment.kt`, con sus layouts (accesos temporales).
- `res/navigation/nav_graph.xml`, `res/values/strings.xml`, `CLAUDE.md`, `tareas/estados.md`.

### Archivos eliminados
- Ninguno.

### Desviaciones / notas
- **Verificación conjunta:** por decisión de la usuaria, estas tareas no se compilaron una por una; se verificaron juntas en dos compilaciones.
- **Menú sin íconos:** la tarea 34 no permite crear drawables. Los íconos serían una tarea aparte.
- **Portafolio del cliente desde el Portafolio general:** el perfil del cliente no existe todavía (depende de los roles); el acceso temporal está en el Portafolio.
- **Pendiente de revisión manual:** todas las pantallas nuevas se ven vacías en el dispositivo (listas sin filas y menús sin opciones). Las filas de ejemplo solo aparecen en la vista previa del editor.
