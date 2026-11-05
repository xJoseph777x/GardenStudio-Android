# Tarea 70: Reescribir el Catálogo de Plantas (módulo 5, rama `ligero`)

## Objetivo
Reescribir el módulo 5 con el "Patrón de pantalla" de `CLAUDE.md`. Las 3 pantallas (catálogo, alta de planta y detalle de planta) hacen lo mismo que antes y los XML no cambian.

## Qué cambia
| Archivo | Cambio |
|---|---|
| `modelo/planta/PlantaRepository.kt` | Pasa a ser una clase. Catálogo en `LiveData` (`plantas`); `buscarPlanta(id)` y `agregarPlanta(planta)` (lanza `IllegalArgumentException` si falta el nombre o el precio es 0). Mismos 4 datos de ejemplo |
| `modelo/planta/InMemoryPlantaRepository.kt` | Se elimina |
| `modelo/AppModule.kt`, `modelo/insumo/InMemoryInsumoRepository.kt`, `modelo/pedido/InMemoryPedidoRepository.kt` | Crear `PlantaRepository()`; quitar el import y el nombre viejo en los comentarios |
| `vistamodelo/planta/` | `PlantaViewModel`, `PlantaFormViewModel` y `PlantaDetalleViewModel` reescritos, con `Estado` y sin `UiState` ni `Factory`. `FilaPlanta` se queda en `PlantaViewModel.kt`. El detalle expone `planta` (el Fragment la usa para la foto y la temporada) |
| `vista/planta/` | `PlantaFragment`, `PlantaFormFragment` y `PlantaDetalleFragment` sin `Factory`. `DisponibilidadTexto.kt` y `TemporadaTexto.kt` no cambian |

## Lo que se queda temporal
- La disponibilidad sale del Inventario (módulo 6), que aún ofrece `observarExistenciaPorPlanta()` con `Flow`. El catálogo y el detalle lo siguen leyendo con una corrutina marcada `// TEMPORAL-REESCRITURA`; el resto es `LiveData`.
- `PlantaRepository` conserva `observarPlantas()` y `obtenerPlanta(id)` para los módulos que aún las usan (Inventario, Pedidos), con la marca.

## Comportamiento que no cambia
- Catálogo por nombre con foto, precio, temporada y disponibilidad (verde o rojo); estado vacío; botón "Nueva planta".
- La disponibilidad cambia sola al registrar un movimiento de inventario.
- Alta con nombre y precio obligatorios (mismos mensajes), temporada con botones de opción, 4 campos de cuidado opcionales, foto de la galería con cambio de texto del botón; aviso al guardar y regreso al catálogo.
- Detalle con foto, nombre, precio, temporada, disponibilidad y guía de cuidado (cada dato y la sección se ocultan si faltan).

## Cambios pequeños (sin efecto visible)
Los mismos de la tarea 68 (cargas y errores imposibles en memoria; aviso de error una sola vez). En el detalle el error sí existe (planta no encontrada).

## Archivos a modificar
- `modelo/planta/PlantaRepository.kt`, `modelo/AppModule.kt`, `modelo/insumo/InMemoryInsumoRepository.kt`, `modelo/pedido/InMemoryPedidoRepository.kt`
- `vistamodelo/planta/PlantaViewModel.kt`, `PlantaFormViewModel.kt`, `PlantaDetalleViewModel.kt`
- `vista/planta/PlantaFragment.kt`, `PlantaFormFragment.kt`, `PlantaDetalleFragment.kt`
- `tareas/estados.md`

## Archivos a crear
- `tareas/70-catalogo-plantas.md`

## Archivos a eliminar
- `modelo/planta/InMemoryPlantaRepository.kt`

## Restricciones
- No tocar XML, `Planta.kt`, `ValidacionPlanta.kt` ni los dos archivos de textos.
- No reescribir otros módulos: solo lo necesario para que compilen.
- Sin pruebas ni librerías nuevas. No hacer commits.

## Criterio de terminado
- `./gradlew clean :app:assembleDebug` compila.
- `grep -rnE "InMemoryPlantaRepository|\b(PlantaUiState|PlantaFormUiState|PlantaDetalleUiState|PlantaNavegacion)\b" app/src/main/java app/src/main/res` no encuentra nada.
- `Factory`, `llamadaSegura` y `Mutex` no aparecen en `vista/planta`, `vistamodelo/planta` ni `modelo/planta`; `viewModelScope` y `suspend` solo en lo temporal.
- Se reporta en `tareas/estados.md`.
