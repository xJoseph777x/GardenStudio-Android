# Tarea 73: Reescribir el Registro de Visitas (módulo 8, rama `ligero`)

## Objetivo
Reescribir el módulo 8 con el "Patrón de pantalla" de `CLAUDE.md`. Tiene una sola pantalla (registro de visita: servicio con su checklist, insumos, observaciones y fotos), que hace lo mismo que antes; los XML no cambian. Es el primer módulo que no necesita ninguna corrutina temporal: todo lo que usa (Visitas, Jardines, Clientes e Inventario) ya está en `LiveData`.

## Qué cambia
| Archivo | Cambio |
|---|---|
| `modelo/registro/RegistroVisitaRepository.kt` | Pasa a ser una clase. Registros en `LiveData`; `registrarVisita(registro)` normal que lanza excepciones. Sigue siendo todo o nada: revisa que la visita no tenga registro, que haya al menos una actividad y que se pueda registrar (hoy o atrasada); luego descuenta los insumos con `InsumoRepository.gastarInsumos` (si uno no alcanza, no cambia nada), marca la visita con `VisitaRepository.marcarComoRealizada` y guarda el registro. Mismo dato de ejemplo |
| `modelo/registro/InMemoryRegistroVisitaRepository.kt` | Se elimina |
| `modelo/AppModule.kt` | Crea `RegistroVisitaRepository(visitaRepository, insumoRepository)` |
| `modelo/insumo/InsumoRepository.kt`, `modelo/visita/VisitaRepository.kt` | Se borran `registrarConsumo` y `marcarRealizada` (las versiones `suspend` temporales): su único usuario era este repositorio |
| `vistamodelo/registro/RegistroVisitaViewModel.kt` | Reescrito, sin `UiState`, `Factory`, constructor ni corrutinas. `FilaActividad`, `FilaInsumoUtilizado`, `ErrorAgregarInsumo` y `FotoRegistro` se quedan (el XML importa `FotoRegistro`) |
| `vista/registro/RegistroVisitaFragment.kt` | Sin `Factory`; llama `viewModel.mostrarVisita(id)`. `ServicioTexto.kt` no cambia |

## Lo que se queda temporal
`RegistroVisitaRepository` conserva `observarRegistros()` (con `Flow`) para Portafolio, Reportes y el detalle del jardín, con la marca `// TEMPORAL-REESCRITURA`.

## Comportamiento que no cambia
- Tarjeta de la visita (fecha y hora, jardín, cliente); error si la visita no existe o todavía no se puede registrar.
- Tipo de servicio con su checklist; al cambiar de tipo se quitan las actividades del anterior; mensajes de tipo y actividades obligatorios.
- Insumos: solo los que tienen existencia; no se puede pasar de lo que queda (menos lo ya agregado); se pueden quitar.
- Observaciones y fotos de antes y después desde la galería.
- Al finalizar: se descuentan los insumos, la visita queda Realizada, aviso y se abre "Calificar servicio"; avisos de inventario insuficiente y de error al guardar.

## Cambios pequeños (sin efecto visible)
Los mismos de la tarea 68 (cargas imposibles en memoria; los avisos de error salen una sola vez).

## Archivos a modificar
- `modelo/registro/RegistroVisitaRepository.kt`, `modelo/AppModule.kt`, `modelo/insumo/InsumoRepository.kt`, `modelo/visita/VisitaRepository.kt`
- `vistamodelo/registro/RegistroVisitaViewModel.kt`, `vista/registro/RegistroVisitaFragment.kt`
- `tareas/estados.md`

## Archivos a crear
- `tareas/73-registro-visitas.md`

## Archivos a eliminar
- `modelo/registro/InMemoryRegistroVisitaRepository.kt`

## Restricciones
- No tocar XML, `RegistroVisita.kt`, `ValidacionRegistroVisita.kt` ni `ServicioTexto.kt`.
- No reescribir otros módulos: solo lo necesario para que compilen.
- Sin pruebas ni librerías nuevas. No hacer commits.

## Criterio de terminado
- `./gradlew clean :app:assembleDebug` compila.
- `grep -rnE "InMemoryRegistroVisitaRepository|\bRegistroVisitaUiState\b" app/src/main/java app/src/main/res` no encuentra nada.
- `Factory`, `llamadaSegura`, `Mutex` y `viewModelScope` no aparecen en `vista/registro`, `vistamodelo/registro` ni `modelo/registro`; `suspend` tampoco.
- `grep "TEMPORAL-REESCRITURA"` lista `RegistroVisitaRepository.kt` y ya no tiene `registrarConsumo` ni `marcarRealizada`.
- Se reporta en `tareas/estados.md`.
