# Tarea 78: Reescribir el Portafolio (módulo 12, rama `ligero`)

## Objetivo
Reescribir el módulo 12 con el "Patrón de pantalla" de `CLAUDE.md`. Las 2 pantallas (portafolio general y "Mi jardín" del cliente) hacen lo mismo que antes y los XML no cambian. Ningún otro módulo usa el repositorio del portafolio, así que no deja funciones temporales.

## Qué cambia
| Archivo | Cambio |
|---|---|
| `modelo/portafolio/PortafolioRepository.kt` | Pasa a ser una clase (antes interfaz). `trabajos` en `LiveData` (se arma con los registros de visita, las visitas y los destacados) y `cambiarDestacado` normal (lanza `NoSuchElementException` o `IllegalStateException`). Los destacados viven aquí; sin datos de ejemplo (las fotos son URIs del teléfono) |
| `modelo/portafolio/InMemoryPortafolioRepository.kt` | Se elimina |
| `modelo/AppModule.kt` | Crea `PortafolioRepository(registroVisitaRepository, visitaRepository)` |
| `vistamodelo/portafolio/` | `PortafolioViewModel` y `PortafolioClienteViewModel` reescritos, sin `UiState`, `Factory` ni constructor. `FilaTrabajo` se queda |
| `vista/portafolio/` | `PortafolioFragment` y `PortafolioClienteFragment` sin `Factory`; el segundo llama `mostrarPortafolio(clienteId)` |

## Lo que se queda temporal
Solo el dato de si hay un administrador con sesión (quien puede destacar), que `PortafolioViewModel` lee del módulo de Auth (`Flow`), con la marca `// TEMPORAL-REESCRITURA`. Antes lo leía el Fragment; ahora la vista no toca repositorios.

## Comportamiento que no cambia
- Portafolio general: trabajos con fotos de antes y después (el logo si falta una), destacados primero y luego los más recientes; filtros por jardín (solo los que tienen trabajos), por servicio y "solo destacados"; mensaje distinto si no hay trabajos o si ninguno coincide con el filtro; botón destacar o quitar destacado solo para el Administrador, con aviso si falla.
- Mi jardín: error si el cliente no existe; aviso si no tiene jardines; se elige el primer jardín (o el que ya estaba elegido); los trabajos de ese jardín por fecha, sin poner primero los destacados; aviso si no tiene trabajos.

## Cambios pequeños (sin efecto visible)
Los mismos de la tarea 68.

## Archivos a modificar
- `modelo/portafolio/PortafolioRepository.kt`, `modelo/AppModule.kt`
- `vistamodelo/portafolio/PortafolioViewModel.kt`, `PortafolioClienteViewModel.kt`
- `vista/portafolio/PortafolioFragment.kt`, `PortafolioClienteFragment.kt`
- `tareas/estados.md`

## Archivos a crear
- `tareas/78-portafolio.md`

## Archivos a eliminar
- `modelo/portafolio/InMemoryPortafolioRepository.kt`

## Restricciones
- No tocar XML ni `Portafolio.kt`.
- No reescribir otros módulos: solo lo necesario para que compilen.
- Sin pruebas ni librerías nuevas. No hacer commits.

## Criterio de terminado
- `./gradlew clean :app:assembleDebug` compila.
- `grep -rnE "InMemoryPortafolioRepository|\b(PortafolioUiState|PortafolioClienteUiState)\b" app/src/main/java app/src/main/res` no encuentra nada.
- `Factory`, `llamadaSegura`, `Mutex` y `suspend` no aparecen en `vista/portafolio`, `vistamodelo/portafolio` ni `modelo/portafolio`; `viewModelScope` tampoco.
- Ningún archivo de `vistamodelo/` ni de `modelo/` importa nada de `vista/`.
- Se reporta en `tareas/estados.md`.
