# Tarea 79: Reescribir Reportes (módulo 13, rama `ligero`)

## Objetivo
Reescribir el módulo 13 con el "Patrón de pantalla" de `CLAUDE.md`. La pantalla (periodo y seis indicadores) hace lo mismo que antes y el XML no cambia.

## Decisión: Reportes ya no tiene repositorio
`ReporteRepository` no guardaba nada: solo combinaba los datos de otros cuatro repositorios y llamaba a `calcularReporte`. Para tener menos clases, se borran la interfaz y `InMemoryReporteRepository`, y el ViewModel calcula el reporte directamente con `calcularReporte` (que ya es una función sencilla y se queda en `Reporte.kt`) a partir de los `LiveData` de Registro de visitas, Visitas, Pagos e Inventario.

## Qué cambia
| Archivo | Cambio |
|---|---|
| `modelo/reporte/ReporteRepository.kt`, `InMemoryReporteRepository.kt` | Se eliminan |
| `modelo/AppModule.kt` | Se quita el repositorio de reportes y su `provideReporteRepository()` |
| `vistamodelo/reporte/ReporteViewModel.kt` | Reescrito, sin `UiState`, `Factory` ni constructor. El reporte se arma de nuevo cuando cambia un registro, una visita, un pago, un movimiento de inventario o el periodo |
| `vista/reporte/ReporteFragment.kt` | Sin `Factory` |
| `modelo/insumo/InsumoRepository.kt` | Se borra `observarMovimientos()` (temporal): su único usuario era el repositorio de reportes |

## Lo que se queda temporal
Nada nuevo. Se quita una función temporal (`observarMovimientos`).

## Comportamiento que no cambia
Periodos de calendario Hoy, Esta semana (lunes a domingo), Este mes (al abrir) y Este año; fechas "Del … al …"; visitas realizadas, jardines atendidos, jardineros activos, ingresos (cargos pagados en el periodo), insumos consumidos (las ventas de pedidos no cuentan) y servicios pendientes; los indicadores se recalculan solos al registrar una visita, un pago o un consumo.

## Cambios pequeños (sin efecto visible)
Los mismos de la tarea 68.

## Archivos a modificar
- `modelo/AppModule.kt`, `modelo/insumo/InsumoRepository.kt`
- `vistamodelo/reporte/ReporteViewModel.kt`, `vista/reporte/ReporteFragment.kt`
- `tareas/estados.md`

## Archivos a crear
- `tareas/79-reportes.md`

## Archivos a eliminar
- `modelo/reporte/ReporteRepository.kt`, `modelo/reporte/InMemoryReporteRepository.kt`

## Restricciones
- No tocar XML, `Reporte.kt` ni `ReporteTexto.kt`.
- No reescribir otros módulos: solo lo necesario para que compilen.
- Sin pruebas ni librerías nuevas. No hacer commits.

## Criterio de terminado
- `./gradlew clean :app:assembleDebug` compila.
- `grep -rnE "ReporteRepository|\bReporteUiState\b" app/src/main/java app/src/main/res` no encuentra nada.
- `Factory`, `llamadaSegura`, `Mutex`, `viewModelScope` y `suspend` no aparecen en `vista/reporte`, `vistamodelo/reporte` ni `modelo/reporte`.
- `observarMovimientos` ya no existe.
- Ningún archivo de `vistamodelo/` ni de `modelo/` importa nada de `vista/`.
- Se reporta en `tareas/estados.md`.
