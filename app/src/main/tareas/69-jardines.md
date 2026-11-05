# Tarea 69: Reescribir Jardines (módulo 4, rama `ligero`)

## Objetivo
Reescribir el módulo 4 con el "Patrón de pantalla" aprobado en la tarea 68 (ver `CLAUDE.md`). Las 3 pantallas (lista de jardines de un cliente, alta de jardín y detalle del jardín) hacen lo mismo que antes y los XML no cambian.

## Qué cambia
| Archivo | Cambio |
|---|---|
| `modelo/jardin/JardinRepository.kt` | Pasa a ser una clase (antes interfaz). Lista de todos los jardines en `LiveData`; `jardinesDelCliente(clienteId)`, `buscarJardin(id)` y `agregarJardin(jardin)`. Si faltan datos o el cliente no existe, `agregarJardin` lanza `IllegalArgumentException`. Datos de ejemplo iguales (Jardín Central, Norte y Sur) |
| `modelo/jardin/InMemoryJardinRepository.kt` | Se elimina |
| `modelo/LiveDataComoFlow.kt` (nuevo) | Función temporal `LiveData.comoFlow()`; la usan los repositorios que aún deben ofrecer `Flow` |
| `modelo/cliente/ClienteRepository.kt` | `observarClientes()` usa `comoFlow()` en vez de su propio `callbackFlow` |
| `modelo/AppModule.kt`, `modelo/visita/InMemoryVisitaRepository.kt` | Crear `JardinRepository(clienteRepository)`; quitar el import y el comentario con el nombre viejo |
| `vistamodelo/jardin/` | `JardinViewModel`, `JardinFormViewModel` y `JardinDetalleViewModel` reescritos: sin constructor, sin `UiState`, sin corrutinas (salvo el historial, temporal). Con `Estado` |
| `vista/jardin/` | `JardinFragment`, `JardinFormFragment` y `JardinDetalleFragment` sin `Factory`; llaman `mostrarJardines(id)`, `prepararAlta(id)` y `mostrarJardin(id)` |

## Lo que se queda temporal
Otras 18 clases (Contratos, Visitas, Calificación, Portafolio, Pagos, Inventario, Registro, Cliente...) llaman `observarJardines(clienteId)`, `observarTodosLosJardines()` y `obtenerJardin(id)`. `JardinRepository` conserva esas 3 funciones con la marca `// TEMPORAL-REESCRITURA`. `JardinDetalleViewModel` conserva sin cambios la combinación de registros, visitas y jardineros del historial (módulos 7 y 8), también con la marca.

## Comportamiento que no cambia
- Lista de los jardines del cliente por nombre, con estado vacío y botón "Nuevo jardín" (lleva el id del cliente).
- Alta con las mismas validaciones y mensajes (nombre, dirección y zona obligatorios; superficie opcional y mayor que 0), aviso al guardar y regreso a la lista, que ya muestra el jardín nuevo.
- Detalle con nombre, dirección, nombre del cliente (oculto si no se encuentra), zona, superficie y descripción (ocultas si faltan), historial de mantenimiento (más reciente primero) y botón "Programar visita".
- Un jardín solo se guarda si su cliente existe.

## Cambios pequeños (sin efecto visible)
- Mismos de la tarea 68: las vistas de carga y de error de la lista y del alta ya no pueden aparecer; el aviso de error al guardar sale una sola vez. En el detalle, el error sí existe (jardín no encontrado).

## Archivos a modificar
- `modelo/jardin/JardinRepository.kt`, `modelo/cliente/ClienteRepository.kt`, `modelo/AppModule.kt`, `modelo/visita/InMemoryVisitaRepository.kt`
- `vistamodelo/jardin/JardinViewModel.kt`, `JardinFormViewModel.kt`, `JardinDetalleViewModel.kt`
- `vista/jardin/JardinFragment.kt`, `JardinFormFragment.kt`, `JardinDetalleFragment.kt`
- `CLAUDE.md` (cómo se llama la función temporal) y `tareas/estados.md`

## Archivos a crear
- `tareas/69-jardines.md`
- `modelo/LiveDataComoFlow.kt`

## Archivos a eliminar
- `modelo/jardin/InMemoryJardinRepository.kt`

## Restricciones
- No tocar XML ni `Jardin.kt` ni `ValidacionJardin.kt` (ya son simples).
- No reescribir otros módulos: solo lo necesario para que compilen.
- Sin pruebas ni librerías nuevas. No hacer commits.

## Criterio de terminado
- `./gradlew clean :app:assembleDebug` compila.
- `grep -rnE "InMemoryJardinRepository|\b(JardinUiState|JardinFormUiState|JardinDetalleUiState|JardinNavegacion)\b" app/src/main/java app/src/main/res` no encuentra nada.
- `grep -rn "TEMPORAL-REESCRITURA" app/src/main/java` lista: `LiveDataComoFlow.kt`, `ClienteRepository.kt`, `JardinRepository.kt`, `ClienteDetalleViewModel.kt`, `PerfilClienteViewModel.kt` y `JardinDetalleViewModel.kt`.
- En `vista/jardin/` y `vistamodelo/jardin/` no hay `Factory`, `llamadaSegura` ni `Mutex`; `viewModelScope` y `suspend` solo en lo temporal.
- Se reporta en `tareas/estados.md`.
