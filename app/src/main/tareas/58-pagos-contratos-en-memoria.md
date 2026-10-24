# Tarea 58: Módulo 10, Pagos y Contratos en memoria

## Objetivo
Fase 2 (cierre). Contratos, cargos y pagos funcionan con datos en memoria: lista y alta de contratos, lista de pagos con adeudo, alta de pago, estado de cuenta del cliente y su resumen en el detalle del cliente. Patrón de las tareas 51 a 57.

Decisiones de la usuaria (23/10/2026):
- **Cargos con estado:** cada mensualidad, compra de plantas o servicio adicional es un cargo con fecha límite. Está Pendiente, Vencido (pasó la fecha sin pagar) o Pagado. "Registrar pago" liquida un cargo completo; sin pagos parciales. Adeudo = suma de los cargos no pagados.
- **Mensualidades automáticas:** al crear un contrato se genera un cargo por cada mes de la vigencia, con fecha límite el mismo día del mes en que empieza. Las listas solo muestran los cargos con fecha límite hasta el fin del mes actual; los futuros no cuentan en el adeudo.
- **Pedidos:** al pasar a Despachado se crea un cargo "Compra de plantas" por el total, con fecha límite a 7 días.
- **Contrato:** cliente, jardín, tipo de servicio (los del módulo 8), visitas al mes, vigencia y mensualidad. Estado por fechas: Vigente, Por vencer (faltan 30 días o menos para el fin) o Vencido.

Decisiones de esta tarea (recomendación, cambiables):
- **Alta de pago:** se elige cliente y tipo. Para mensualidad o compra se elige uno de sus cargos sin pagar (el monto es el del cargo). Para servicio adicional se escriben concepto y monto, y se guarda como un cargo ya pagado. La fecha de pago no puede ser futura.
- **Un contrato que empieza en el futuro** cuenta como Vigente.
- **Accesos:** tocar un pago o un contrato abre el estado de cuenta de su cliente. Tocar un cargo sin pagar en el estado de cuenta abre el alta de pago con ese cargo elegido; "Registrar pago" abre el alta con el cliente elegido.
- **Detalle del cliente** (módulo 3): contratos activos (no vencidos), adeudo y "Ver estado de cuenta".
- **Concepto visible:** "Mensualidad octubre 2026", "Pedido #0002" o el concepto escrito del servicio adicional.

## Archivos a crear
- java/.../domain/Pago.kt (`Pago`, `TipoPago`, `EstadoPago`, `adeudoCentavos`)
- java/.../domain/Contrato.kt (`Contrato`, `EstadoContrato`, mensualidades)
- java/.../domain/ValidacionPago.kt, ValidacionContrato.kt
- java/.../data/repository/PagoRepository.kt, InMemoryPagoRepository.kt
- java/.../data/repository/ContratoRepository.kt, InMemoryContratoRepository.kt
- java/.../ui/pago/PagoTexto.kt, java/.../ui/contrato/ContratoTexto.kt
- tareas/58-pagos-contratos-en-memoria.md

## Archivos a modificar
- java/.../ui/AppModule.kt
- java/.../ui/pago/PagoViewModel.kt, PagoFragment.kt, PagoFormViewModel.kt, PagoFormFragment.kt, EstadoCuentaViewModel.kt, EstadoCuentaFragment.kt
- java/.../ui/contrato/ContratoViewModel.kt, ContratoFragment.kt, ContratoFormViewModel.kt, ContratoFormFragment.kt
- res/layout/fragment_pago.xml, item_pago.xml, fragment_pago_form.xml, fragment_estado_cuenta.xml, item_estado_cuenta.xml, fragment_contrato.xml, item_contrato.xml, fragment_contrato_form.xml
- Módulo 9: java/.../data/repository/InMemoryPedidoRepository.kt (cargo al despachar)
- Módulo 3: java/.../ui/cliente/ClienteDetalleViewModel.kt, ClienteDetalleFragment.kt; res/layout/fragment_cliente_detalle.xml
- res/navigation/nav_graph.xml
- res/values/strings.xml
- CLAUDE.md, tareas/estados.md

## Requisitos

### Dominio
- `Pago(id, clienteId, tipo, montoCentavos, fechaLimite, fechaPago?, concepto?, contratoId?, pedidoId?)`; `estado(hoy)`; `esExigible(hoy)` (mensualidades con fecha límite hasta el fin del mes actual; compras y servicios adicionales, siempre).
- `List<Pago>.adeudoCentavos(hoy)`: cargos exigibles sin pagar.
- `Contrato(id, clienteId, jardinId, tipoServicio, visitasPorMes, fechaInicio, fechaFin, mensualidadCentavos)`; `estado(hoy)`; `mensualidades()`.
- `DatosContrato.validar()`: todos obligatorios; visitas de 1 a 31; fin posterior al inicio; mensualidad mayor que 0.
- `DatosPago.validar(hoy)`: cliente, tipo y fecha obligatorios; fecha no futura; cargo (mensualidad o compra) o concepto y monto (servicio adicional).

### Repositorios
- `PagoRepository`: `observarPagos()`, `obtenerPago(id)`, `agregarCargos(cargos)`, `registrarPago(pagoId, fechaPago)`.
- `ContratoRepository`: `observarContratos()`, `obtenerContrato(id)`, `agregarContrato(contrato)`; el alta revisa cliente y jardín (del mismo cliente) y genera las mensualidades.
- `InMemoryPedidoRepository`: al despachar, crea el cargo de la compra.
- Datos de ejemplo con la marca `DATOS-EJEMPLO`: 3 contratos (vigente, por vencer y vencido) con sus mensualidades (pagadas hasta el mes pasado, menos una vencida), la compra del pedido entregado (pagada) y un servicio adicional vencido.
- `AppModule`: una sola instancia de cada uno.

### Pagos (`PagoFragment`)
- Adeudo total; filtro por tipo; progreso, error y vacío. Cargos exigibles, del más reciente al más antiguo.
- Cada fila: concepto, estado (color), cliente, tipo, fecha (límite o de pago) y monto. Clic: estado de cuenta del cliente.
- Botón definitivo `btnNuevoPago`. Se borran `btnDevEstadoCuenta` y `btnDevNuevoPago`.

### Alta de pago (`PagoFormFragment`)
- Argumentos opcionales `clienteId` y `pagoId` (`-1` sin valor).
- Cliente, tipo y cargo con menús; concepto y monto solo para servicio adicional; fecha con selector (hoy por defecto, sin fechas futuras).
- Errores por campo; aviso al guardar y regreso.

### Estado de cuenta (`EstadoCuentaFragment`)
- Recibe `clienteId`. Cliente, contratos activos, cargado, pagado y adeudo; cargos exigibles del cliente.
- Clic en un cargo sin pagar: alta de pago con ese cargo. "Registrar pago": alta con el cliente.

### Contratos (`ContratoFragment`, `ContratoFormFragment`)
- Lista con filtro por estado; cada fila: cliente, estado (color), servicio con visitas, jardín, vigencia y mensualidad. Clic: estado de cuenta. Botón definitivo `btnNuevoContrato`; se borra `btnDevNuevoContrato`.
- Alta: cliente, jardín (de ese cliente), servicio, visitas al mes, inicio y fin con selector, mensualidad; aviso de cuántas mensualidades se generarán.

### Detalle del cliente (módulo 3)
- Contratos activos con `item_contrato`, texto si no hay; adeudo; `btnVerEstadoCuenta` con `Event` y navegación.

### Navegación
- `pagoFragment`: `action_pago_to_estado_cuenta`, `action_pago_to_pago_form`; se borran las acciones `dev`.
- `contratoFragment`: `action_contrato_to_contrato_form`, `action_contrato_to_estado_cuenta`; se borra la acción `dev`.
- `estadoCuentaFragment`: argumento `clienteId`; `action_estado_cuenta_to_pago_form`.
- `pagoFormFragment`: argumentos `clienteId` y `pagoId` (`long`, `-1L`).
- `clienteDetalleFragment`: `action_cliente_detalle_to_estado_cuenta`.

## Restricciones
- Sin edición ni cancelación de contratos o cargos. Sin pagos parciales. Sin recargos por atraso.
- El Dashboard ("Pagos vencidos") y los Reportes siguen con datos temporales (fase 3).
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos.
- Se borran 3 accesos temporales; se tachan en "Pendientes de borrado".
- En el emulador: la lista de pagos muestra un adeudo mayor que 0; registrar el pago de una mensualidad vencida lo reduce. Un contrato nuevo de 12 meses genera 12 mensualidades (solo las de hasta este mes se ven). Despachar el pedido de Helecho crea su cargo de compra.
