# Tarea 52: Módulo 4, Jardines en memoria

## Objetivo
Fase 1. La lista de jardines de un cliente, el alta y el detalle del jardín funcionan con datos en memoria. Patrón de la tarea 51 (Clientes).

Decisiones de la usuaria (23/10/2026):
- Un jardín tiene **nombre, dirección, zona, superficie y descripción** (los de la maqueta de la tarea 38).
- La **zona es dato del jardín**, no de la visita. La Agenda (módulo 7) filtrará por la zona del jardín.

Decisiones de esta tarea (recomendación, cambiables):
- **Obligatorios:** nombre, dirección y zona. **Opcionales:** superficie (m², número mayor que 0, acepta decimales) y descripción.
- **Zona como texto libre.** Si más adelante se quiere una lista fija de zonas, se cambia por un catálogo.
- El jardín se guarda solo si su cliente existe: el repositorio de jardines consulta al de clientes.

## Archivos a crear
- java/.../domain/ValidacionJardin.kt
- java/.../data/repository/InMemoryJardinRepository.kt
- tareas/52-jardines-en-memoria.md

## Archivos a modificar
- java/.../domain/Jardin.kt
- java/.../domain/ValidacionCliente.kt (`ErrorCampo` pasa a su propio archivo, `domain/ErrorCampo.kt`, porque lo usan los dos formularios)
- java/.../data/repository/JardinRepository.kt
- java/.../ui/AppModule.kt
- java/.../ui/jardin/JardinViewModel.kt, JardinFragment.kt
- java/.../ui/jardin/JardinFormViewModel.kt, JardinFormFragment.kt
- java/.../ui/jardin/JardinDetalleViewModel.kt, JardinDetalleFragment.kt
- res/layout/fragment_jardin.xml, item_jardin.xml, fragment_jardin_form.xml, fragment_jardin_detalle.xml
- res/layout/fragment_cliente_detalle.xml (**módulo 3**: se quita `rvJardines`, que estaba en maqueta; los jardines se abren con "Ver jardines")
- res/navigation/nav_graph.xml
- res/values/strings.xml
- CLAUDE.md, tareas/estados.md

## Archivos a crear (además)
- java/.../domain/ErrorCampo.kt

## Archivos a eliminar
- java/.../data/repository/TemporaryJardinRepository.kt

## Requisitos

### Dominio
- `Jardin(id: Long, clienteId: Long, nombre, direccion, zona, superficieM2: Double?, descripcion: String?)`.
- `ValidacionJardin.kt`:
  - `CampoJardin`.
  - `DatosJardin(clienteId, nombre, direccion, zona, superficie, descripcion)` con `validar()` y `aJardin()`.
  - La superficie acepta punto o coma decimal.

### Repositorio en memoria
- `JardinRepository`:
  - `observarJardines(clienteId): Flow<List<Jardin>>`.
  - `obtenerJardin(id): Result<Jardin>`.
  - `agregarJardin(jardin): Result<Jardin>`.
- `InMemoryJardinRepository(clienteRepository)`:
  - `MutableStateFlow` y `Mutex`; ids por contador; ordena por nombre.
  - Falla si faltan obligatorios o si el cliente no existe.
  - Carga 3 jardines de ejemplo: 2 del cliente 1 y 1 del cliente 2, con la marca `DATOS-EJEMPLO`.
- `AppModule`: una sola instancia; recibe el repositorio de clientes. Se borra `TemporaryJardinRepository`.

### Lista (`JardinFragment`)
- `Flow` con `.catch`; `ListAdapter` con `DiffUtil`.
- Cada fila muestra nombre, dirección y zona (`tvZona` nuevo en `item_jardin.xml`).
- Clic en un jardín: abre su detalle. Botón definitivo `btnNuevoJardin`: abre el alta con el `clienteId`. Se borran `btnDevNuevoJardin` y `btnDevDetalleJardin`.

### Alta (`JardinFormFragment`)
- Recibe `clienteId`.
- Campos nuevos: zona, superficie y descripción. Enlace de doble vía.
- `*` en los obligatorios y nota de obligatorios.
- Errores por campo en cada `TextInputLayout`. Al guardar: aviso "Jardín guardado" y regreso a la lista.

### Detalle (`JardinDetalleFragment`)
- Recibe `jardinId`. Estados `Loading`, `Success` y `Error`.
- Muestra nombre, dirección, nombre del cliente, superficie, zona y descripción. La superficie y la descripción se ocultan si no hay.
- Historial de mantenimiento y "Programar visita" siguen en maqueta (módulos 7 y 8).

### Navegación
- `jardinFragment`: `action_jardin_to_jardin_form` y `action_jardin_to_jardin_detalle`; se borran las dos acciones `dev`.
- `jardinFormFragment`: argumento `clienteId` (`long`).
- `jardinDetalleFragment`: argumento `jardinId` (`long`).

## Restricciones
- Sin edición de jardines (solo alta).
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos.
- Se borran 2 accesos temporales; se tachan en "Pendientes de borrado".
- En el emulador: María López tiene 2 jardines. Al dar de alta uno, aparece en su lista. El detalle muestra los datos y el nombre del cliente.
