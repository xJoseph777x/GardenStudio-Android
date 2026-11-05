# Tarea 77: Reescribir la Valoración de Jardineros (módulo 11, rama `ligero`)

## Objetivo
Reescribir el módulo 11 con el "Patrón de pantalla" de `CLAUDE.md`. Las 4 pantallas (ranking, visitas por calificar, calificar visita e historial del jardinero) hacen lo mismo que antes y los XML no cambian.

## Qué cambia
| Archivo | Cambio |
|---|---|
| `modelo/calificacion/CalificacionRepository.kt` | Pasa a ser una clase (antes interfaz). Calificaciones en `LiveData`; `estaCalificada(visitaId)` y `calificarVisita(calificacion)` normales (lanzan excepciones). Mismas reglas: estrellas de 1 a 5, una calificación por visita (`VisitaYaCalificadaException`), solo visitas realizadas; el jardinero se toma de la visita y se guarda el usuario con sesión. Mismo dato de ejemplo |
| `modelo/calificacion/InMemoryCalificacionRepository.kt` | Se elimina |
| `modelo/AppModule.kt`, `modelo/registro/RegistroVisitaRepository.kt` | Crear `CalificacionRepository(...)`; quitar el nombre viejo en comentarios |
| `vistamodelo/calificacion/` | `CalificacionViewModel`, `PorCalificarViewModel`, `CalificarVisitaViewModel` y `HistorialJardineroViewModel` reescritos, sin `UiState`, `Factory` ni constructor. `FilaRanking`, `FilaPorCalificar`, `FilaCalificacionJardinero`, `CierreCalificacion` y `CalificacionTexto.kt` se quedan |
| `vista/calificacion/` | Los 4 Fragments sin `Factory`; llaman `mostrarVisitas(clienteId)`, `mostrarVisita(id)` y `mostrarJardinero(id)` |

## Lo que se queda temporal
- La lista de jardineros (ranking y visitas por calificar) todavía viene del módulo de Usuarios con `Flow`: una corrutina marcada `// TEMPORAL-REESCRITURA` en `CalificacionViewModel` y en `PorCalificarViewModel`.
- `CalificacionRepository` conserva `observarCalificaciones()` (`Flow`) para el Dashboard, con la marca.
- Calificar visita e historial del jardinero ya no necesitan nada temporal: usan `buscarJardinero`.

## Comportamiento que no cambia
- Ranking: mayor promedio primero (empate: más calificaciones, luego nombre); los jardineros sin calificaciones van al final sin posición; botón "Por calificar (n)" con el número de visitas realizadas sin calificar; tocar un jardinero abre su historial.
- Por calificar: visitas realizadas sin calificación, de la más reciente a la más antigua; con id de cliente solo las de sus jardines; al calificar, la visita sale de la lista.
- Calificar: tarjeta de la visita, estrellas obligatorias (aviso que se quita al elegirlas), comentario opcional, "Omitir"; avisos de ya calificada y de error; error si la visita no existe, no está realizada o ya está calificada.
- Historial: nombre, promedio con estrellas, número de calificaciones, visitas realizadas y las calificaciones por fecha de visita.

## Cambios pequeños (sin efecto visible)
Los mismos de la tarea 68.

## Archivos a modificar
- `modelo/calificacion/CalificacionRepository.kt`, `modelo/AppModule.kt`, `modelo/registro/RegistroVisitaRepository.kt`
- `vistamodelo/calificacion/CalificacionViewModel.kt`, `PorCalificarViewModel.kt`, `CalificarVisitaViewModel.kt`, `HistorialJardineroViewModel.kt`
- `vista/calificacion/CalificacionFragment.kt`, `PorCalificarFragment.kt`, `CalificarVisitaFragment.kt`, `HistorialJardineroFragment.kt`
- `tareas/estados.md`

## Archivos a crear
- `tareas/77-valoracion.md`

## Archivos a eliminar
- `modelo/calificacion/InMemoryCalificacionRepository.kt`

## Restricciones
- No tocar XML, `Calificacion.kt`, `ValidacionCalificacion.kt` ni `CalificacionTexto.kt`.
- No reescribir otros módulos: solo lo necesario para que compilen.
- Sin pruebas ni librerías nuevas. No hacer commits.

## Criterio de terminado
- `./gradlew clean :app:assembleDebug` compila.
- `grep -rnE "InMemoryCalificacionRepository|\b(CalificacionUiState|PorCalificarUiState|CalificarVisitaUiState|HistorialJardineroUiState|CalificacionNavegacion)\b" app/src/main/java app/src/main/res` no encuentra nada.
- `Factory`, `llamadaSegura` y `Mutex` no aparecen en `vista/calificacion`, `vistamodelo/calificacion` ni `modelo/calificacion`; `viewModelScope` y `suspend` solo en lo temporal.
- Ningún archivo de `vistamodelo/` ni de `modelo/` importa nada de `vista/`.
- Se reporta en `tareas/estados.md`.
