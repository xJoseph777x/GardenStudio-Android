# Tarea 71: Reescribir el Inventario (módulo 6, rama `ligero`)

## Objetivo
Reescribir el módulo 6 con el "Patrón de pantalla" de `CLAUDE.md`. Las 4 pantallas (lista de insumos, alta de insumo, ventana de movimiento e historial) hacen lo mismo que antes y los XML no cambian. Además, al tener ya la existencia por planta en `LiveData`, el Catálogo (módulo 5) deja de usar su corrutina temporal.

## Qué cambia
| Archivo | Cambio |
|---|---|
| `modelo/insumo/InsumoRepository.kt` | Pasa a ser una clase (antes interfaz). Expone `insumos`, `movimientos` y `existenciaPorPlanta` en `LiveData`; funciones normales `buscarInsumo`, `agregarInsumo`, `registrarEntrada`, `registrarAjuste`, `gastarInsumos` (consumo de una visita) y `venderPlantas` (pedido despachado). Las operaciones de varias listas siguen siendo todo o nada y guardan sus movimientos. Los errores son excepciones. Mismos datos de ejemplo |
| `modelo/insumo/InMemoryInsumoRepository.kt` | Se elimina |
| `modelo/AppModule.kt` | Crea `InsumoRepository(plantaRepository) { usuarioConSesionId() }` |
| `vistamodelo/insumo/` | `InsumoViewModel`, `InsumoFormViewModel`, `MovimientoInsumoViewModel` y `HistorialInsumoViewModel` reescritos, sin `UiState` ni `Factory`. `FilaMovimiento` se queda en el archivo del historial |
| `vista/insumo/` | `InsumoFragment`, `InsumoFormFragment`, `MovimientoInsumoFragment` y `HistorialInsumoFragment` sin `Factory`. `InsumoTexto.kt` no cambia |
| `vistamodelo/planta/PlantaViewModel.kt`, `PlantaDetalleViewModel.kt`, `vista/planta/PlantaDetalleFragment.kt` | La disponibilidad lee `existenciaPorPlanta` (`LiveData`): se quitan sus corrutinas y sus 2 marcas temporales |

## Lo que se queda temporal
- `InsumoRepository` conserva, con la marca `// TEMPORAL-REESCRITURA`, las funciones que otros módulos aún llaman: `observarInsumos()`, `observarMovimientos()`, `observarExistenciaPorPlanta()`, y las dos versiones `suspend` que devuelven `Result`: `registrarConsumo` (Registro de visitas) y `descontarPlantas` (Pedidos). Estas dos envuelven a `gastarInsumos` y `venderPlantas`, de modo que el todo-o-nada y las excepciones (`ExistenciaInsuficienteException`, `PlantaInsuficienteException`) llegan igual a sus llamadores.
- `HistorialInsumoViewModel` conserva la combinación con Visitas, Jardines y Usuarios (módulos aún con `Flow`), con la marca.

## Comportamiento que no cambia
- Lista por nombre con tipo, existencia con su unidad y mínimo, y aviso de stock bajo; botones "Historial" y "Nuevo insumo"; tocar un insumo abre la ventana inferior.
- Ventana: entrada (suma) o ajuste (la existencia pasa a la contada, se guarda la diferencia), con sus mensajes de error; se cierra al guardar.
- Alta: nombre, tipo, unidad, planta (solo si el tipo es planta), existencia y mínimo; la existencia inicial queda como entrada; menús desplegables que conservan su texto al girar.
- Historial: todos los movimientos del más reciente al más antiguo, filtro por tipo, jardín de la visita, pedido, usuario ("Sin usuario" en los de ejemplo).
- Registrar una visita descuenta insumos y un pedido despachado descuenta plantas, igual que antes.

## Cambios pequeños (sin efecto visible)
Los mismos de la tarea 68. En la ventana de movimiento, el error de carga sí existe (insumo no encontrado).

## Archivos a modificar
- `modelo/insumo/InsumoRepository.kt`, `modelo/AppModule.kt`
- `vistamodelo/insumo/InsumoViewModel.kt`, `InsumoFormViewModel.kt`, `MovimientoInsumoViewModel.kt`, `HistorialInsumoViewModel.kt`
- `vista/insumo/InsumoFragment.kt`, `InsumoFormFragment.kt`, `MovimientoInsumoFragment.kt`, `HistorialInsumoFragment.kt`
- `vistamodelo/planta/PlantaViewModel.kt`, `PlantaDetalleViewModel.kt`, `vista/planta/PlantaDetalleFragment.kt`
- `tareas/estados.md`

## Archivos a crear
- `tareas/71-inventario.md`

## Archivos a eliminar
- `modelo/insumo/InMemoryInsumoRepository.kt`

## Restricciones
- No tocar XML, `Insumo.kt`, `ValidacionInsumo.kt` ni `InsumoTexto.kt`.
- No reescribir otros módulos: solo lo necesario para que compilen.
- Sin pruebas ni librerías nuevas. No hacer commits.

## Criterio de terminado
- `./gradlew clean :app:assembleDebug` compila.
- `grep -rnE "InMemoryInsumoRepository|\b(InsumoUiState|InsumoFormUiState|MovimientoInsumoUiState|HistorialInsumoUiState|InsumoNavegacion)\b" app/src/main/java app/src/main/res` no encuentra nada.
- `Factory`, `llamadaSegura` y `Mutex` no aparecen en `vista/insumo`, `vistamodelo/insumo`, `modelo/insumo` ni `vistamodelo/planta`; `viewModelScope` y `suspend` solo en lo temporal.
- `grep "TEMPORAL-REESCRITURA"` ya no lista los dos ViewModels de Plantas y sí lista `InsumoRepository.kt` y `HistorialInsumoViewModel.kt`.
- Se reporta en `tareas/estados.md`.
