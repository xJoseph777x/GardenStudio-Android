# Tarea 82: Limpieza tras el análisis de cumplimiento (rama `ligero`)

## Objetivo
Cerrar tres hallazgos del análisis de cumplimiento hecho después de la tarea 81. No cambia ninguna pantalla.

## Qué cambia
| Hallazgo | Cambio |
|---|---|
| Funciones sin ningún uso | Se borran `ContratoRepository.buscarContrato` y `UsuarioRepository.buscarUsuario` |
| Imports sin usar (solo aparecían en comentarios) | Se quitan de `Cliente.kt`, `Persona.kt` (2), `RegistroVisita.kt`, `Usuario.kt` y `ValidacionUsuario.kt` |
| `sealed interface` (Kotlin avanzado) | `PedidoMensaje` y `ErrorAgregarInsumo` pasan a `enum class`. Los datos que llevaban dentro pasan a una propiedad del ViewModel: `plantaSinExistencia` (Pedidos) y `disponibleDelInsumo` (Registro de visitas; el insumo es el seleccionado) |

## Qué no se hace
- No se parten las funciones largas ni los `onViewCreated` (decisión pendiente de la usuaria).
- Sin cambios de XML, de textos ni de comportamiento.

## Archivos a modificar
- `modelo/contrato/ContratoRepository.kt`, `modelo/usuario/UsuarioRepository.kt`
- `modelo/cliente/Cliente.kt`, `modelo/comun/Persona.kt`, `modelo/registro/RegistroVisita.kt`, `modelo/usuario/Usuario.kt`, `modelo/usuario/ValidacionUsuario.kt`
- `vistamodelo/pedido/PedidoDetalleViewModel.kt`, `vista/pedido/PedidoDetalleFragment.kt`
- `vistamodelo/registro/RegistroVisitaViewModel.kt`, `vista/registro/RegistroVisitaFragment.kt`
- `tareas/estados.md`

## Criterio de terminado
- `./gradlew clean :app:assembleDebug` compila.
- `grep "sealed"` no encuentra nada en `java`.
- `buscarContrato` y `buscarUsuario` ya no existen.
- Sin imports sin usar (comprobación ignorando comentarios).
- Sin `Long`/`Double`; ningún archivo de `vistamodelo/` ni `modelo/` importa de `vista/`.
- Se reporta en `tareas/estados.md`.
