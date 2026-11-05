# Tarea 76: Reescribir Contratos (módulo 10, segunda parte, rama `ligero`)

## Objetivo
Terminar el módulo 10 con el "Patrón de pantalla" de `CLAUDE.md`. Las 2 pantallas de Contratos (lista y alta de contrato) hacen lo mismo que antes y los XML no cambian. Como Contratos es la última pieza que usaba `Flow` en Pagos y en el detalle del cliente, esta tarea también quita esas partes temporales.

## Qué cambia
| Archivo | Cambio |
|---|---|
| `modelo/contrato/ContratoRepository.kt` | Pasa a ser una clase (antes interfaz). Contratos en `LiveData`; `buscarContrato` y `agregarContrato` normales (lanzan `IllegalArgumentException`). Mismas reglas: fin posterior al inicio, mensualidad mayor que 0, visitas de 1 a 31, el cliente debe existir y el jardín ser suyo; al crearlo genera sus mensualidades con `PagoRepository.crearCargos` (si fallan, el contrato no se guarda). Mismos 3 contratos de ejemplo (`contratosDeEjemplo`, que también usa Pagos) |
| `modelo/contrato/InMemoryContratoRepository.kt` | Se elimina |
| `modelo/pago/PagoRepository.kt` | Se borra `agregarCargos` (`suspend`): su único usuario era el repositorio de contratos |
| `modelo/AppModule.kt` | Crea `ContratoRepository(...)` |
| `vistamodelo/contrato/` | `ContratoViewModel` y `ContratoFormViewModel` reescritos, sin `UiState`, `Factory` ni constructor. `FilaContrato`, `FechaContrato` y `SelectorFechaContrato` se quedan |
| `vista/contrato/` | `ContratoFragment` y `ContratoFormFragment` sin `Factory`. `ContratoTexto.kt` no cambia |
| `vistamodelo/pago/EstadoCuentaViewModel.kt`, `vistamodelo/cliente/ClienteDetalleViewModel.kt` | Leen los contratos de `ContratoRepository.contratos` (`LiveData`): se quitan sus corrutinas y sus marcas temporales |

## Lo que se queda temporal
Nada en Contratos: no queda ninguna función `Flow` ni `suspend` en el módulo.

## Comportamiento que no cambia
- Lista de contratos (más reciente primero) con cliente, estado en color, servicio con sus visitas al mes, jardín, vigencia y mensualidad; filtro por estado; tocar uno abre el estado de cuenta de su cliente; botón "Nuevo contrato".
- Alta: cliente, jardín (solo los de ese cliente; al cambiar de cliente se quita el jardín), servicio, visitas al mes, fechas de inicio y fin con selectores, mensualidad; aviso de cuántas mensualidades se generarán; mismos mensajes de error.
- Crear un contrato genera sus mensualidades en Pagos.
- El estado de cuenta y el detalle del cliente muestran los contratos no vencidos y se actualizan al crear uno.

## Cambios pequeños (sin efecto visible)
Los mismos de la tarea 68.

## Archivos a modificar
- `modelo/contrato/ContratoRepository.kt`, `modelo/pago/PagoRepository.kt`, `modelo/AppModule.kt`
- `vistamodelo/contrato/ContratoViewModel.kt`, `ContratoFormViewModel.kt`
- `vista/contrato/ContratoFragment.kt`, `ContratoFormFragment.kt`
- `vistamodelo/pago/EstadoCuentaViewModel.kt`, `vistamodelo/cliente/ClienteDetalleViewModel.kt`
- `tareas/estados.md`

## Archivos a crear
- `tareas/76-contratos.md`

## Archivos a eliminar
- `modelo/contrato/InMemoryContratoRepository.kt`

## Restricciones
- No tocar XML, `Contrato.kt`, `ValidacionContrato.kt` ni `ContratoTexto.kt`.
- No reescribir otros módulos: solo lo necesario para que compilen.
- Sin pruebas ni librerías nuevas. No hacer commits.

## Criterio de terminado
- `./gradlew clean :app:assembleDebug` compila.
- `grep -rnE "InMemoryContratoRepository|\b(ContratoUiState|ContratoFormUiState|ContratoNavegacion)\b" app/src/main/java app/src/main/res` no encuentra nada.
- `Factory`, `llamadaSegura`, `Mutex`, `viewModelScope` y `suspend` no aparecen en `vista/contrato`, `vistamodelo/contrato` ni `modelo/contrato`.
- `EstadoCuentaViewModel` y `ClienteDetalleViewModel` ya no tienen la marca `TEMPORAL-REESCRITURA`.
- Se reporta en `tareas/estados.md`.
