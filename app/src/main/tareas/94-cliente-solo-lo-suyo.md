# Tarea 94: El Cliente solo lee lo suyo (rama `ligero`)

> **Estado: HECHA (15/11/2026).** La usuaria eligió esta tarea (opción 1 después de la 93): desde que cualquiera puede crearse una cuenta de Cliente, un Cliente con sesión no debe poder leer los datos de los demás.

## Problema
- Con la decisión C de la tarea 92, cualquier usuario con sesión lee todo: clientes, pagos, pedidos, contratos, jardines y usuarios.
- El registro de la tarea 93 deja que **cualquier cuenta de Authentication**, aunque no tenga usuario, lea `clientes` y `usuarios` para sacar los ids nuevos.
- Las pantallas a las que entra el Cliente muestran botones del personal (Nuevo jardín, Programar visita, Nueva planta, Registrar pago, Despachar/Entregar y Cancelar pedido), como en la rama base.

## Cómo queda
| # | Tema | Decisión |
|---|---|---|
| 1 | Qué lee el Cliente | **Solo lo suyo** en lo que tiene datos personales o dinero: su cliente, sus jardines, sus pedidos, sus pagos y sus contratos. De `usuarios`, su propio documento y los jardineros (sus nombres salen en el historial y al calificar) |
| 2 | Qué sigue leyendo el Cliente | Catálogo (`plantas`), `insumos` (la disponibilidad del catálogo), `movimientos`, `visitas`, `registros`, `calificaciones` y `destacados`. No tienen nombres, teléfonos, direcciones ni montos, solo ids; cerrarlos pide guardar el cliente en cada documento (otra tarea) |
| 3 | Cómo lo pide la app | Las reglas no filtran: si una consulta puede traer documentos ajenos, Firestore la niega completa. Con un Cliente con sesión, los repositorios de clientes, jardines, pedidos, pagos y contratos escuchan solo `clienteId == su cliente`, y el de usuarios solo los jardineros. El personal sigue leyendo todo |
| 4 | Lista vacía del Cliente | Un Cliente sin jardines o sin pedidos recibe la lista vacía (no "cargando" para siempre) y **nunca** escribe datos de ejemplo |
| 5 | Qué escribe el Cliente | Solo **calificar** una visita de su jardín (y crear su cuenta en el Login). Lo demás lo escribe el personal. Las reglas lo revisan |
| 6 | Botones del personal en las pantallas del Cliente | Se ocultan al Cliente: Nuevo jardín, Programar visita, Nueva planta, Registrar pago, Despachar/Entregar y Cancelar pedido. Sin ocultarlos fallarían: el id nuevo (mayor + 1) sale de su lista filtrada y chocaría con documentos de otros clientes |
| 7 | Ids del registro en el Login | Ya no se leen `clientes` ni `usuarios`. Los últimos ids usados se guardan en `contadores/clientes` (`ultimoId`, `ultimoCorreoId`, `ultimoTelefonoId`) y `contadores/usuarios` (`ultimoId`). Quien crea un cliente o un usuario (el personal, los datos de ejemplo o el registro) actualiza el contador en el mismo lote; las reglas piden que el contador nunca quede atrás |
| 8 | Contadores al publicar | Se escriben una vez desde fuera, con la cuenta del Administrador, con los ids que ya existen |

## Excepción a "XML igual" y a "mismo comportamiento que la base"
Se agrega `android:visibility` a 4 botones (`fragment_jardin.xml`, `fragment_jardin_detalle.xml`, `fragment_planta.xml`, `fragment_estado_cuenta.xml`). Los dos botones del detalle del pedido ya tienen su visibilidad: se resuelve en el ViewModel, sin tocar su XML. En la base el Cliente veía esos botones.

## Reglas (`firestore.rules`)
- `esPersonal()`: con sesión y rol distinto de Cliente. `esClienteDe(id)`: rol Cliente ligado a ese cliente.
- **Leer** `clientes` (por `id`), `jardines`, `pedidos`, `pagos` y `contratos` (por `clienteId`): el personal o su cliente.
- **Leer** `usuarios`: el personal, el propio documento o los jardineros.
- **Escribir** en todos los módulos: solo el personal. Excepciones: calificar una visita de su jardín, y el registro de la tarea 93.
- `contadores`: los lee cualquier cuenta (solo tienen números); los escribe el personal, o el registro con los ids de su cliente y su usuario nuevos.
- La usuaria publica el archivo en la consola.

## Archivos
- **Crear:** esta tarea.
- **Modificar:**
  - `modelo/comun/LecturaFirestore.kt` (cliente con sesión y su consulta).
  - `modelo/auth/AuthRepository.kt` (`esPersonal`, el cliente con sesión, registro con contadores).
  - Repositorios: `modelo/cliente/ClienteRepository.kt`, `modelo/jardin/JardinRepository.kt`, `modelo/pedido/PedidoRepository.kt`, `modelo/pago/PagoRepository.kt`, `modelo/contrato/ContratoRepository.kt`, `modelo/usuario/UsuarioRepository.kt`.
  - ViewModels: `vistamodelo/jardin/JardinViewModel.kt`, `JardinDetalleViewModel.kt`, `vistamodelo/planta/PlantaViewModel.kt`, `vistamodelo/pago/EstadoCuentaViewModel.kt`, `vistamodelo/pedido/PedidoDetalleViewModel.kt`.
  - Los 4 XML de arriba.
  - `firestore.rules`, `tareas/92-cuentas-ejemplo.js` (contador de usuarios), `CLAUDE.md`, `tareas/manual-de-pruebas-ligero.md`, `tareas/estados.md`.

## Criterio de terminado
- Compila; sin `Long` ni `Double`; Firebase solo en `modelo/`.
- **En el emulador, como Cliente** (`maria` y una cuenta nueva): Mi perfil, Mi jardín, Mis pedidos, Estado de cuenta, Historial, Por calificar y Catálogo cargan, sin los botones del personal y sin errores de permisos. Una cuenta nueva sin datos ve sus listas vacías. Calificar funciona.
- **Como personal** (`admin`): todo sigue igual (crear un cliente actualiza su contador).
- **Desde fuera, con las reglas publicadas:**
  - **Negado:** un Cliente que lee clientes, pagos o usuarios de otros; una cuenta sin usuario que lee `clientes` o `usuarios`; un Cliente que escribe fuera de calificar.
  - **Permitido:** un Cliente que lee lo suyo; el registro con contadores.
- Se reporta en `tareas/estados.md`.
