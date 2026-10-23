# Tarea 51: Módulo 3, Clientes en memoria

## Objetivo
Fase 1, primer módulo con lógica. La lista, el alta y el detalle de clientes funcionan con datos en memoria: un cliente dado de alta aparece en la lista mientras la app siga abierta.

Decisiones de la usuaria (23/10/2026):
- **Obligatorios:** nombre, apellido paterno, un teléfono y la dirección. **Opcionales:** apellido materno, CURP, RFC, fecha de nacimiento, sexo, correo y código postal.
- `tipoPersona` significa Cliente o Usuario (como quedó en la tarea 50).

## Archivos a crear
- java/.../domain/ValidacionCliente.kt
- java/.../data/repository/InMemoryClienteRepository.kt
- tareas/51-clientes-en-memoria.md

## Archivos a modificar
- java/.../domain/Cliente.kt (implementa `Persona`)
- java/.../domain/Persona.kt (`codigoPostal` opcional)
- java/.../data/repository/ClienteRepository.kt
- java/.../ui/AppModule.kt
- java/.../ui/cliente/ClienteViewModel.kt, ClienteFragment.kt
- java/.../ui/cliente/ClienteFormViewModel.kt, ClienteFormFragment.kt
- java/.../ui/cliente/ClienteDetalleViewModel.kt, ClienteDetalleFragment.kt
- res/layout/fragment_cliente.xml, fragment_cliente_form.xml, fragment_cliente_detalle.xml
- res/navigation/nav_graph.xml
- res/values/strings.xml
- **Módulo 4 (se reporta):** java/.../domain/Jardin.kt, data/repository/JardinRepository.kt, data/repository/TemporaryJardinRepository.kt, ui/jardin/JardinViewModel.kt, ui/jardin/JardinFragment.kt. Solo cambia `clienteId` de `Int` a `Long`, porque el id de `Cliente` pasa a `Long`.
- CLAUDE.md, tareas/estados.md

## Archivos a eliminar
- java/.../data/repository/TemporaryClienteRepository.kt

## Requisitos

### Dominio
- `Cliente` implementa `Persona` con `tipoPersona = CLIENTE`. Ids `Long`.
- `Persona.codigoPostal` pasa a `String?` (es opcional).
- `ValidacionCliente.kt`:
  - `DatosCliente`: los textos del formulario tal como se escriben, más el sexo elegido.
  - `CampoCliente` y `ErrorCampo` (`OBLIGATORIO`, `FORMATO_INVALIDO`, `FECHA_FUTURA`).
  - `validar(hoy)`: devuelve los errores por campo; si está vacío, los datos son válidos.
  - `aCliente()`: arma el `Cliente`. Quita espacios, pasa CURP y RFC a mayúsculas, deja solo los dígitos del teléfono y convierte los opcionales vacíos en `null`.
  - Fecha de nacimiento en formato `dd/mm/aaaa`, validada de forma estricta (no acepta 31/02).

### Repositorio en memoria
- `ClienteRepository`:
  - `observarClientes(): Flow<List<Cliente>>`: la lista se actualiza sola; Room devolverá lo mismo en la versión 2.
  - `obtenerCliente(id): Result<Cliente>`.
  - `agregarCliente(cliente): Result<Cliente>`.
- `InMemoryClienteRepository`:
  - Guarda la lista en un `MutableStateFlow` y protege las altas con un `Mutex`.
  - Asigna los ids de cliente, correo y teléfono con contadores.
  - Vuelve a revisar los campos obligatorios (falla con `IllegalArgumentException`).
  - Ordena la lista por nombre completo.
  - Carga 3 clientes de ejemplo con los ids 1 a 3, para que sigan coincidiendo con los jardines temporales. Llevan la marca `DATOS-EJEMPLO`.
- `AppModule`: una sola instancia (`by lazy`). Se borra `TemporaryClienteRepository`.

### Lista (`ClienteFragment`)
- El ViewModel observa el `Flow` con `.catch` (no `llamadaSegura`, que es para funciones `suspend`) y pasa a `Success`, `Empty` o `Error`.
- `ListAdapter` con `DiffUtil`. Cada fila muestra el nombre completo y el primer teléfono.
- Clic en un cliente: abre su **detalle** (nota de `CLAUDE.md`), no sus jardines.
- Botón definitivo `btnNuevoCliente`, enlazado con `@{() -> viewModel.onNuevoCliente()}`. Reemplaza a `btnDevNuevoCliente` y `btnDevDetalleCliente`, que se borran.
- La navegación se pide con un `Event` y la hace el Fragment.

### Alta (`ClienteFormFragment`)
- Campos con enlace de doble vía (`@={viewModel.x}`). El sexo se enlaza con el `checked` de cada `RadioButton`.
- Las etiquetas de los obligatorios llevan `*`, con una nota debajo del título.
- La fecha muestra el formato `dd/mm/aaaa` como texto de ayuda.
- `guardar()`: si hay errores, el estado es `Invalido(errores)` y el Fragment escribe cada error en su `TextInputLayout`. Si no hay errores: `Guardando` → `agregarCliente` → `Guardado` (aviso "Cliente guardado" y regreso a la lista) o `ErrorGuardar` (aviso de error).
- `btnGuardar` se desactiva mientras se guarda.

### Detalle (`ClienteDetalleFragment`)
- Recibe `clienteId` (`long`).
- Estados `Loading`, `Success` y `Error`, con barra de progreso y mensaje de error.
- Muestra nombre completo, CURP, RFC, teléfonos, correos, dirección y código postal. Los datos opcionales que faltan se ocultan.
- Botón `btnVerJardines`: abre los jardines del cliente (hoy era el clic en la fila).
- Las secciones de jardines, contratos y estado de cuenta siguen en maqueta hasta los módulos 4 y 10.

### Navegación
- `clienteFragment`: `action_cliente_to_cliente_form` y `action_cliente_to_cliente_detalle`. Se borran `action_cliente_to_jardin` y las dos acciones `dev`.
- `clienteDetalleFragment`: argumento `clienteId` (`long`) y `action_cliente_detalle_to_jardin`.
- `jardinFragment`: argumento `clienteId` pasa a `long`.

## Restricciones
- Perfil del cliente: sin cambios (depende del usuario con sesión, fase 4).
- No se valida CURP o RFC repetidos (se puede agregar después).
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos.
- Se borran 2 accesos temporales; se tachan en "Pendientes de borrado".
- En el emulador: lista con 3 clientes. Al dar de alta uno, aparece en la lista. Los campos obligatorios vacíos o con formato mal muestran su error. El detalle muestra los datos y abre los jardines.
