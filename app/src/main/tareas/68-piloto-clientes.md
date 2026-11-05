# Tarea 68: Módulo piloto, Clientes (rama `ligero`)

## Objetivo
Reescribir el módulo 3 (Clientes) con el estilo simple de la rama. Sirve de **patrón** para los demás módulos: si se aprueba, cada módulo se reescribe igual. Las 4 pantallas (lista, alta, detalle y perfil del cliente) hacen lo mismo que antes y los XML no cambian.

## El patrón (a aprobar)
| Pieza | Antes | Ahora |
|---|---|---|
| Repositorio | Interfaz + `InMemoryXRepository`, funciones `suspend` que devuelven `Result`, `Flow`, `Mutex` | Una clase `XRepository`. Lista en `LiveData`; `buscarX(id): X?` y `agregarX(x)` normales; los errores son excepciones |
| ViewModel | Recibe el repositorio por constructor y exige un `Factory` en el Fragment. Estado con `sealed interface` y `Event` | Toma el repositorio de `AppModule` y se crea con `by viewModels()`. Estado con un solo enum compartido, `Estado { CARGANDO, VACIO, CON_DATOS, ERROR }` |
| Datos de la pantalla | Corrutinas, `llamadaSegura`, `Flow.collect` | `LiveData` derivados con `map`. Sin corrutinas en el módulo |
| Pantallas con id | `Factory` que lee `DEFAULT_ARGS_KEY` | El Fragment llama `viewModel.mostrarCliente(id)` con el argumento |
| Fragment | `Factory` anidada, `when` sobre el estado | Observa `LiveData` directo; navegación con `Event` |
| Comentarios | Varios por archivo | Solo uno corto donde el código no diga el porqué |

## Qué cambia
- `modelo/cliente/ClienteRepository.kt`: pasa a ser la clase con los datos de ejemplo; incluye `buscarCliente` y `agregarCliente`.
- `modelo/cliente/InMemoryClienteRepository.kt`: se elimina.
- `modelo/AppModule.kt`: crea `ClienteRepository()`.
- `vistamodelo/Estado.kt` (nuevo): el enum compartido.
- `vistamodelo/cliente/`: los 4 ViewModels reescritos (`ClienteViewModel`, `ClienteFormViewModel`, `ClienteDetalleViewModel`, `PerfilClienteViewModel`). Se quitan los `sealed interface ...UiState`. `PerfilDestino` se queda (lo importa el XML).
- `vista/cliente/`: los 4 Fragments, sin `Factory`.
- `modelo/jardin/`, `modelo/pedido/`, `modelo/usuario/`: se quita el `import` de `InMemoryClienteRepository` y se corrige el comentario que lo nombra.

## Lo que se queda temporal
Otros 20 archivos (Contratos, Pagos, Pedidos, Visitas, Usuarios...) siguen llamando `observarClientes()` (un `Flow`) y `obtenerCliente(id)` (`suspend`, devuelve `Result`). Hasta que se reescriba cada uno, `ClienteRepository` conserva esas dos funciones, marcadas `// TEMPORAL-REESCRITURA`. Se borran con el último módulo que las use. Se localizan con `grep "TEMPORAL-REESCRITURA"`.

Por la misma razón, `ClienteDetalleViewModel` conserva sin cambios el cálculo de contratos activos y adeudo (usa los repositorios de Contratos, Pagos y Jardines), y `PerfilClienteViewModel` conserva la lectura de la sesión (repositorio de Auth). Ambos con la marca.

## Comportamiento que no cambia
Lista ordenada por nombre, con estado vacío; alta con las mismas validaciones y mensajes, aviso al guardar y regreso a la lista; detalle con datos, contratos activos, adeudo y accesos a Jardines, Portafolio y Estado de cuenta; perfil con sesión y sus 6 accesos; datos de ejemplo (María López, Juan Pérez y Ana Gómez con los mismos ids).

## Cambios pequeños (sin efecto visible)
- Las vistas de carga y de error de la lista y del alta ya no pueden verse: el guardado y la lectura en memoria son inmediatos. Los XML se quedan igual.
- El aviso de error al guardar sale una sola vez (es un `Event`), no cada vez que se gira la pantalla.

## Archivos a modificar
- `modelo/cliente/ClienteRepository.kt`, `modelo/AppModule.kt`
- `modelo/jardin/InMemoryJardinRepository.kt`, `modelo/pedido/InMemoryPedidoRepository.kt`, `modelo/usuario/InMemoryUsuarioRepository.kt`
- `vistamodelo/cliente/ClienteViewModel.kt`, `ClienteFormViewModel.kt`, `ClienteDetalleViewModel.kt`, `PerfilClienteViewModel.kt`
- `vista/cliente/ClienteFragment.kt`, `ClienteFormFragment.kt`, `ClienteDetalleFragment.kt`, `PerfilClienteFragment.kt`
- `CLAUDE.md` (patrón aprobado) y `tareas/estados.md`

## Archivos a crear
- `tareas/68-piloto-clientes.md`
- `vistamodelo/Estado.kt`

## Archivos a eliminar
- `modelo/cliente/InMemoryClienteRepository.kt`

## Restricciones
- No tocar XML. No tocar `Cliente.kt` ni `ValidacionCliente.kt` (ya son simples).
- No reescribir otros módulos: solo lo estrictamente necesario para que compilen.
- Sin pruebas ni librerías nuevas. No hacer commits.

## Criterio de terminado
- `./gradlew clean :app:assembleDebug` compila.
- `grep -rnE "InMemoryClienteRepository|(ClienteUiState|ClienteFormUiState|ClienteDetalleUiState|PerfilClienteUiState|ClienteNavegacion)" app/src/main/java app/src/main/res` no encuentra nada.
- `grep -rn "TEMPORAL-REESCRITURA" app/src/main/java` lista solo 3 marcas: el repositorio, `ClienteDetalleViewModel` y `PerfilClienteViewModel`.
- En `vistamodelo/cliente/` y `vista/cliente/` no hay `Factory`, `llamadaSegura` ni `Mutex`, y `viewModelScope` y `suspend` solo aparecen en las partes marcadas como temporales.
- Se reporta en `tareas/estados.md`.
