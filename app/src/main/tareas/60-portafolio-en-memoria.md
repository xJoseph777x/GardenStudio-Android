# Tarea 60: Módulo 12, Portafolio en memoria

## Objetivo
Fase 3. El portafolio reúne las fotos de antes y después de los registros de visita (módulo 8), por jardín y tipo de servicio. El administrador destaca los mejores trabajos. El cliente consulta los trabajos de sus jardines. Patrón de las tareas 51 a 59.

Decisiones de la usuaria (23/10/2026):
- **Qué entra:** cada registro de visita con al menos una foto (antes, después o ambas). Si falta una, en su lugar se ve el logo.
- **Destacado:** botón "Destacar" / "Quitar destacado" en cada trabajo del portafolio general. Los destacados salen primero; filtro "Solo destacados". En la fase 4 solo el administrador verá el botón.
- **Vista del cliente ("Mi jardín"):** se abre con "Ver portafolio" del detalle del cliente (módulo 3), con el menú de sus jardines y los trabajos del que elija. En la fase 4 se abrirá desde su perfil.

Decisiones de esta tarea (recomendación, cambiables):
- **Fecha del trabajo:** la del registro (como el historial de mantenimiento del jardín, tarea 56). Después de los destacados, del más reciente al más antiguo.
- **El destacado es dato del portafolio** (`InMemoryPortafolioRepository` guarda los ids de los registros destacados), no del registro de visita: el módulo 8 no cambia.
- **Filtros del portafolio general:** jardín ("Todos los jardines" y los que tienen trabajos), tipo de servicio ("Todos los servicios" y los cinco tipos) y "Solo destacados".
- **Vista del cliente:** al abrir se elige su primer jardín; los trabajos van por fecha (sin poner primero los destacados) y sin el botón de destacar.
- **Sin datos de ejemplo con fotos:** las fotos son URIs del teléfono y no hay una que sirva en todos. El portafolio arranca vacío; se prueba registrando una visita con fotos de la galería.

## Archivos a crear
- java/.../domain/Portafolio.kt (`TrabajoPortafolio`, `armarPortafolio`)
- java/.../data/repository/PortafolioRepository.kt, InMemoryPortafolioRepository.kt
- tareas/60-portafolio-en-memoria.md

## Archivos a modificar
- java/.../ui/AppModule.kt
- java/.../ui/portafolio/PortafolioViewModel.kt, PortafolioFragment.kt
- java/.../ui/portafolio/PortafolioClienteViewModel.kt, PortafolioClienteFragment.kt
- res/layout/fragment_portafolio.xml, fragment_portafolio_cliente.xml, item_portafolio.xml
- Módulo 3: java/.../ui/cliente/ClienteDetalleViewModel.kt, ClienteDetalleFragment.kt; res/layout/fragment_cliente_detalle.xml (botón "Ver portafolio")
- res/navigation/nav_graph.xml
- res/values/strings.xml
- CLAUDE.md, tareas/estados.md

## Requisitos

### Dominio
- `TrabajoPortafolio(registroId, visitaId, jardinId, tipoServicio, fecha, fotoAntesUri?, fotoDespuesUri?, destacado)`.
- `armarPortafolio(registros, visitas, destacados)`: solo registros con al menos una foto y con su visita; destacados primero y luego del más reciente al más antiguo.

### Repositorio
- `PortafolioRepository`: `observarTrabajos()` (`Flow`) y `cambiarDestacado(registroId, destacado)` (`suspend` + `Result`).
- `InMemoryPortafolioRepository`: combina los registros, las visitas y los destacados; `cambiarDestacado` revisa con `Mutex` que el registro exista y tenga fotos.
- `AppModule`: una sola instancia.

### Portafolio general (`PortafolioFragment`)
- Estados `Loading`, `Success`, `Empty` (sin trabajos o sin coincidencias con los filtros, con texto distinto) y `Error`.
- Filtros de jardín y tipo de servicio (menús desplegables) y casilla "Solo destacados".
- Fila: fotos de antes y después, jardín, marca "Destacado", servicio, fecha y botón "Destacar" / "Quitar destacado". Error al cambiar con aviso.

### Vista del cliente (`PortafolioClienteFragment`)
- Recibe `clienteId`. `Loading`; `Error` si el cliente no existe; texto si no tiene jardines.
- Menú de sus jardines; tarjeta con nombre y dirección del elegido; sus trabajos por fecha, con la marca "Destacado" y sin botón; texto si no hay.

### Detalle del cliente (módulo 3)
- Botón "Ver portafolio" (`btnVerPortafolio`) debajo de "Ver jardines": abre la vista del cliente.

### Navegación
- `portafolioClienteFragment`: argumento `clienteId` (`long`).
- `clienteDetalleFragment`: `action_cliente_detalle_to_portafolio_cliente`.
- Se borran `action_dev_portafolio_to_portafolio_cliente`, `btnDevPortafolioCliente`, `dev_btn_portafolio_cliente` y su listener (último acceso TEMPORAL-DISEÑO); se tachan en `CLAUDE.md`.

## Restricciones
- Sin cámara ni fotos nuevas en el portafolio (vienen del registro de visita). Sin ver la foto en grande.
- Sin usuarios (fase 4): cualquiera puede destacar. La tarjeta del perfil del cliente se conecta en la fase 4.
- El módulo 8 no cambia.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos.
- En el emulador: Menú → Portafolio dice que todavía no hay trabajos con fotos. Registrar la visita atrasada (Jardín Sur) con foto de antes y de después, y la de hoy (Jardín Central) solo con foto de después: el portafolio muestra los dos, el más reciente primero, con el logo donde falta la foto. Destacar el del Jardín Sur: sube al primer lugar con "Destacado"; "Solo destacados" deja solo ese; filtro "Poda" sin coincidencias muestra su texto. Clientes → dueño del Jardín Sur → "Ver portafolio": su jardín con ese trabajo y la marca, sin botón. Un cliente sin jardines muestra su texto.
