# Tarea 80: Reescribir Dashboard (módulo 2, rama `ligero`)

## Objetivo
Reescribir el módulo 2 con el "Patrón de pantalla" de `CLAUDE.md`. La pantalla (seis tarjetas con accesos directos) hace lo mismo que antes y el XML no cambia.

## Decisión: el Dashboard ya no tiene repositorio
Igual que Reportes (tarea 79): `DashboardRepository` no guardaba nada, solo combinaba los datos de otros cinco repositorios y llamaba a `calcularResumenDia`. Se borran la interfaz y `InMemoryDashboardRepository`, y el ViewModel calcula el resumen con `calcularResumenDia` (que se queda en `ResumenDia.kt`) a partir de los `LiveData` de Visitas, Pagos, Inventario, Pedidos y Valoración.

## Qué cambia
| Archivo | Cambio |
|---|---|
| `modelo/dashboard/DashboardRepository.kt`, `InMemoryDashboardRepository.kt` | Se eliminan |
| `modelo/AppModule.kt` | Se quita el repositorio del Dashboard y su `provideDashboardRepository()` |
| `vistamodelo/dashboard/DashboardViewModel.kt` | Reescrito, sin `DashboardUiState`, corrutinas ni constructor. El resumen se calcula de nuevo cuando cambia una visita, un pago, un insumo, un pedido o una calificación. Se quita `cargar()` (nadie lo llamaba más que el `init`) |
| `vista/dashboard/DashboardFragment.kt` | Sin `Factory` |
| `modelo/calificacion/CalificacionRepository.kt` | Se borra `observarCalificaciones()` (temporal) |
| `modelo/insumo/InsumoRepository.kt` | Se borran `observarInsumos()`, `observarExistenciaPorPlanta()` y `descontarPlantas()` (temporales; esta última y `observarExistenciaPorPlanta` ya no las usaba nadie) |
| `modelo/pago/PagoRepository.kt` | Se borra `observarPagos()` (temporal) |
| `modelo/pedido/PedidoRepository.kt` | Se borra `observarPedidos()` (temporal) |

## Lo que se queda temporal
`VisitaRepository.observarVisitas()` (la usan `HistorialInsumoViewModel` y `JardinDetalleViewModel`) y el resto de marcas de otros módulos. Se quitan cinco funciones temporales.

## Comportamiento que no cambia
Seis indicadores de hoy: visitas de hoy, jardines pendientes, pagos vencidos, insumos bajos, servicios próximos (mañana a 7 días) y actividades pendientes (pedidos pendientes + visitas por calificar, con su detalle). Cada tarjeta lleva a su pantalla: Agenda (visitas de hoy y servicios próximos), "Visitas por registrar" (jardines pendientes), Pagos, Inventario y Pedidos. Los números se actualizan solos al volver a la pantalla o cambiar los datos. Estados cargando y error igual que antes.

## Cambios pequeños (sin efecto visible)
Los mismos de la tarea 68.

## Archivos a modificar
- `modelo/AppModule.kt`, `modelo/calificacion/CalificacionRepository.kt`, `modelo/insumo/InsumoRepository.kt`, `modelo/pago/PagoRepository.kt`, `modelo/pedido/PedidoRepository.kt`
- `vistamodelo/dashboard/DashboardViewModel.kt`, `vista/dashboard/DashboardFragment.kt`
- `tareas/estados.md`

## Archivos a crear
- `tareas/80-dashboard.md`

## Archivos a eliminar
- `modelo/dashboard/DashboardRepository.kt`, `modelo/dashboard/InMemoryDashboardRepository.kt`

## Restricciones
- No tocar XML ni `ResumenDia.kt`.
- No reescribir otros módulos: solo lo necesario para que compilen.
- Sin pruebas ni librerías nuevas. No hacer commits.

## Criterio de terminado
- `./gradlew clean :app:assembleDebug` compila.
- `grep -rnE "DashboardRepository|DashboardUiState" app/src/main/java app/src/main/res` no encuentra nada.
- `Factory`, `llamadaSegura`, `Mutex`, `viewModelScope` y `suspend` no aparecen en `vista/dashboard`, `vistamodelo/dashboard` ni `modelo/dashboard`.
- `observarCalificaciones`, `observarInsumos`, `observarPagos`, `observarPedidos`, `observarExistenciaPorPlanta` y `descontarPlantas` ya no existen.
- Ningún archivo de `vistamodelo/` ni de `modelo/` importa nada de `vista/`.
- Se reporta en `tareas/estados.md`.
