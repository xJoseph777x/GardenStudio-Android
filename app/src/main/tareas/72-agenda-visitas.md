# Tarea 72: Reescribir la Agenda de Visitas (módulo 7, rama `ligero`)

## Objetivo
Reescribir el módulo 7 con el "Patrón de pantalla" de `CLAUDE.md`. Las 3 pantallas (agenda, alta de visita y reasignar visita) hacen lo mismo que antes y los XML no cambian.

## Qué cambia
| Archivo | Cambio |
|---|---|
| `modelo/visita/VisitaRepository.kt` | Pasa a ser una clase. Visitas en `LiveData`; `buscarVisita`, `agregarVisita`, `reasignarVisita`, `cancelarVisita` y `marcarComoRealizada` normales (lanzan excepciones, entre ellas `HorarioOcupadoException`). Mismas reglas: no fechas pasadas, jardín y jardinero deben existir, un jardinero no tiene dos visitas programadas a la misma fecha y hora. Mismos datos de ejemplo |
| `modelo/visita/InMemoryVisitaRepository.kt` | Se elimina |
| `modelo/usuario/UsuarioRepository.kt`, `InMemoryUsuarioRepository.kt`, `JardineroRepository.kt`, `UsuarioJardineroRepository.kt` | Cambio mínimo: una función normal `buscarUsuario(id)` y `buscarJardinero(id)` (devuelven `null` si no existe), porque ahora el repositorio de visitas ya no es `suspend`. Es la misma función que tendrá el módulo cuando se reescriba |
| `modelo/AppModule.kt`, `modelo/calificacion/InMemoryCalificacionRepository.kt` | Crear `VisitaRepository(jardinRepository, jardineroRepository)`; quitar el nombre viejo |
| `vistamodelo/visita/` | `VisitaViewModel`, `VisitaFormViewModel` y `ReasignarVisitaViewModel` reescritos, sin `UiState`, `Factory` ni constructor. `FilaVisita`, `OpcionJardin`, `DetalleReasignacion` y `VisitaTexto.kt` se quedan |
| `vista/visita/` | `VisitaFragment`, `VisitaFormFragment` y `ReasignarVisitaFragment` sin `Factory`: llaman `mostrarAgenda(soloPorRegistrar)`, `prepararAlta(jardinId)` y `mostrarVisita(id)` |

## Lo que se queda temporal
- Los jardineros (Usuarios, módulo 1) aún se piden con `Flow`: la agenda, el alta y la reasignación los leen con una corrutina marcada `// TEMPORAL-REESCRITURA`. El resto (visitas, jardines, clientes) ya es `LiveData`.
- La agenda lee la sesión (Auth, `Flow`) para mostrar solo las visitas del jardinero con sesión; también con marca. La vista ya no toca repositorios: antes lo hacía en su `Factory`.
- `VisitaRepository` conserva `observarVisitas()`, `obtenerVisita(id)` y `marcarRealizada(id)` (esta última, `suspend` que devuelve `Result`) para los módulos que aún las usan (Dashboard, Portafolio, Reportes, Calificación, Registro de visitas, Inventario, Jardines), con la marca.

## Comportamiento que no cambia
- Agenda: visitas programadas por fecha y hora, con atrasadas marcadas, filtro por zona, botones Reasignar, Cancelar (con confirmación) y Registrar (solo hoy y atrasadas); título y vacío cambian con "Registro de visitas"; el jardinero con sesión solo ve las suyas.
- Alta: jardín (con su cliente), zona del jardín, jardinero, fecha y hora con selectores; valida fecha y hora no pasadas y horario libre; si se abre desde el detalle de un jardín, ese jardín ya viene elegido.
- Reasignar: datos de la visita, jardineros de la zona del jardín (si no hay otros, todos), avisos de horario ocupado, error al guardar y regreso a la agenda.

## Cambios pequeños (sin efecto visible)
Los mismos de la tarea 68.

## Archivos a modificar
- `modelo/visita/VisitaRepository.kt`, `modelo/AppModule.kt`, `modelo/calificacion/InMemoryCalificacionRepository.kt`
- `modelo/usuario/UsuarioRepository.kt`, `InMemoryUsuarioRepository.kt`, `JardineroRepository.kt`, `UsuarioJardineroRepository.kt`
- `vistamodelo/visita/VisitaViewModel.kt`, `VisitaFormViewModel.kt`, `ReasignarVisitaViewModel.kt`
- `vista/visita/VisitaFragment.kt`, `VisitaFormFragment.kt`, `ReasignarVisitaFragment.kt`
- `tareas/estados.md`

## Archivos a crear
- `tareas/72-agenda-visitas.md`

## Archivos a eliminar
- `modelo/visita/InMemoryVisitaRepository.kt`

## Restricciones
- No tocar XML, `Visita.kt`, `ValidacionVisita.kt` ni `VisitaTexto.kt`.
- No reescribir otros módulos: solo lo necesario para que compilen.
- Sin pruebas ni librerías nuevas. No hacer commits.

## Criterio de terminado
- `./gradlew clean :app:assembleDebug` compila.
- `grep -rnE "InMemoryVisitaRepository|\b(VisitaUiState|VisitaFormUiState|ReasignarVisitaUiState|VisitaNavegacion)\b" app/src/main/java app/src/main/res` no encuentra nada.
- `Factory`, `llamadaSegura` y `Mutex` no aparecen en `vista/visita`, `vistamodelo/visita` ni `modelo/visita`; `viewModelScope` y `suspend` solo en lo temporal.
- Se reporta en `tareas/estados.md`.
