# Estados de verificación

## Tarea 39: Detalle de planta (maqueta visual)

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| `PlantaDetalleViewModel : ViewModel()`, sin constructor, propiedades ni funciones, sin `android.*` | OK | `ui/planta/PlantaDetalleViewModel.kt:1-6` |
| `PlantaDetalleFragment` con `inflate`, `viewModel`, `lifecycleOwner`, `by viewModels()` y `_binding = null` | OK | `ui/planta/PlantaDetalleFragment.kt:16-36` |
| `<layout>` con `<data>` y `viewModel` de tipo `PlantaDetalleViewModel`; raíz `NestedScrollView` con `tools:context` | OK | `res/layout/fragment_planta_detalle.xml:5-17` |
| `cardFoto` con `ivFoto` (200dp, `centerCrop`, `planta_foto_descripcion`) y comentario | OK | `res/layout/fragment_planta_detalle.xml:33-49` |
| `tvNombre`, `tvPrecio` (`colorPrimary`) y `tvDisponibilidad` con comentario de inventario | OK | `res/layout/fragment_planta_detalle.xml:51-85` |
| Guía de cuidado: `cardCuidados` con Cuidados, Riego, Poda y Fertilización (etiqueta y valor) | OK | `res/layout/fragment_planta_detalle.xml:87-178` |
| Sin campo de temporada | OK | `grep temporada` en el layout: sin resultados |
| Layout nuevo sin textos fijos ni `@{...}` | OK | `grep` de `@{`, `android:text="` y `android:hint="` sin `@`: sin resultados |
| `btnDevDetallePlanta` después de `rvPlantas`, con comentario TEMPORAL-DISEÑO | OK | `res/layout/fragment_planta.xml:38-46` |
| Listener temporal en `PlantaFragment` con imports | OK | `ui/planta/PlantaFragment.kt:9-10`, `ui/planta/PlantaFragment.kt:34-37` |
| Acción `action_dev_planta_to_planta_detalle` y destino `plantaDetalleFragment` | OK | `res/navigation/nav_graph.xml:141-144`, `res/navigation/nav_graph.xml:343-347` |
| Strings nuevos sin modificar existentes (`planta_foto_descripcion` y `planta_disponible` se reutilizan) | OK | `res/values/strings.xml:232-239` |
| `grep TEMPORAL-DISEÑO` (sin `.md`): de 100 a 104 marcas | OK | `PlantaFragment.kt`, `fragment_planta.xml`, `nav_graph.xml`, `strings.xml` |
| `CLAUDE.md`: pendiente de borrado y fila del módulo 5 | OK | `CLAUDE.md:93`, `CLAUDE.md:103` |
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug`: BUILD SUCCESSFUL, sin warnings |

### Archivos creados
- `ui/planta/PlantaDetalleViewModel.kt`, `ui/planta/PlantaDetalleFragment.kt`, `res/layout/fragment_planta_detalle.xml`, `tareas/39-detalle-planta-maqueta.md`.

### Archivos modificados
- `ui/planta/PlantaFragment.kt`, `res/layout/fragment_planta.xml`, `res/navigation/nav_graph.xml`, `res/values/strings.xml`, `CLAUDE.md`, `tareas/estados.md`.

### Desviaciones / notas
- **Temporada fuera:** la referencia la deja como "mejora pendiente de decisión". Si se aprueba, cabe como un quinto bloque en la guía de cuidado.
- **Foto sin imagen:** el recuadro muestra solo el fondo `colorSurfaceVariant`; no se crearon drawables.
- **Pendiente de revisión manual:** en el dispositivo los datos salen sin valor.
- No se hizo commit.

## Tarea 38: Detalle del jardín con historial de mantenimiento (maqueta visual)

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| `JardinDetalleViewModel : ViewModel()`, sin constructor, propiedades ni funciones, sin `android.*` | OK | `ui/jardin/JardinDetalleViewModel.kt:1-6` |
| `JardinDetalleFragment` con `inflate`, `viewModel`, `lifecycleOwner`, `by viewModels()` y `_binding = null` | OK | `ui/jardin/JardinDetalleFragment.kt:16-36` |
| `<layout>` con `<data>` y `viewModel` de tipo `JardinDetalleViewModel`; raíz `NestedScrollView` con `tools:context` | OK | `res/layout/fragment_jardin_detalle.xml:5-17` |
| `cardDatos` con `tvNombre`, `tvDireccion` y `tvCliente` (`tools:text`) y comentario | OK | `res/layout/fragment_jardin_detalle.xml:33-74` |
| Sección Características: `cardCaracteristicas` con `tvSuperficie`, `tvZona` y `tvDescripcion` y comentario | OK | `res/layout/fragment_jardin_detalle.xml:76-127` |
| Sección Historial: `rvHistorial` con `item_historial_jardin` (3 filas) y comentario | OK | `res/layout/fragment_jardin_detalle.xml:129-147` |
| `btnProgramarVisita` (`OutlinedButton`) sin listener, con comentario de la tarea 20 | OK | `res/layout/fragment_jardin_detalle.xml:149-156` |
| `item_historial_jardin.xml`: `tvFecha`, `tvServicio`, `tvJardinero` y `tvObservaciones` (2 líneas máx.) | OK | `res/layout/item_historial_jardin.xml:15-48` |
| Layouts nuevos sin textos fijos ni `@{...}` | OK | `grep` de `@{`, `android:text="` y `android:hint="` sin `@`: sin resultados |
| `btnDevDetalleJardin` después de `btnDevNuevoJardin`, con comentario TEMPORAL-DISEÑO | OK | `res/layout/fragment_jardin.xml:80-88` |
| Listener temporal en `JardinFragment`; adaptador, `Factory` y `ARG_CLIENTE_ID` intactos | OK | `ui/jardin/JardinFragment.kt:58-61`, `ui/jardin/JardinFragment.kt:104-116` |
| Acción `action_dev_jardin_to_jardin_detalle`, destino `jardinDetalleFragment` y argumento `clienteId` intacto | OK | `res/navigation/nav_graph.xml:114`, `res/navigation/nav_graph.xml:123-125`, `res/navigation/nav_graph.xml:330-334` |
| Strings nuevos sin modificar existentes | OK | `res/values/strings.xml:226-231` |
| `grep TEMPORAL-DISEÑO` (sin `.md`): de 96 a 100 marcas | OK | `JardinFragment.kt`, `fragment_jardin.xml`, `nav_graph.xml`, `strings.xml` |
| `CLAUDE.md`: pendiente de borrado, fila del módulo 4 y decisión "Características del jardín" | OK | `CLAUDE.md:92`, `CLAUDE.md:101`, `CLAUDE.md:114` |
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug`: BUILD SUCCESSFUL, sin warnings |

### Archivos creados
- `ui/jardin/JardinDetalleViewModel.kt`, `ui/jardin/JardinDetalleFragment.kt`, `res/layout/fragment_jardin_detalle.xml`, `res/layout/item_historial_jardin.xml`, `tareas/38-detalle-jardin-maqueta.md`.

### Archivos modificados
- `ui/jardin/JardinFragment.kt`, `res/layout/fragment_jardin.xml`, `res/navigation/nav_graph.xml`, `res/values/strings.xml`, `CLAUDE.md`, `tareas/estados.md`.

### Desviaciones / notas
- **Características provisionales:** la referencia dice "características físicas" sin detallarlas. Se usaron superficie, zona y descripción como propuesta; quedó como decisión abierta en `CLAUDE.md`, junto con agregarlas a `Jardin` y al alta de jardín.
- **Zona en el jardín:** si la zona queda como dato del jardín, el campo Zona del alta de visita (tarea 20) puede llenarse solo al elegir el jardín.
- **Pendiente de revisión manual:** en el dispositivo los datos salen sin valor y el historial vacío.
- No se hizo commit.

## Tarea 37: Alta de pago (maqueta visual)

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| `PagoFormViewModel : ViewModel()`, sin constructor, propiedades ni funciones, sin `android.*` | OK | `ui/pago/PagoFormViewModel.kt:1-6` |
| `PagoFormFragment` con `inflate`, `viewModel`, `lifecycleOwner`, `by viewModels()` y `_binding = null` | OK | `ui/pago/PagoFormFragment.kt:16-36` |
| `<layout>` con `<data>` y `viewModel` de tipo `PagoFormViewModel`; raíz `NestedScrollView` con `tools:context` | OK | `res/layout/fragment_pago_form.xml:6-18` |
| Sección Cliente: `tilCliente`/`etCliente` (menú) con comentario | OK | `res/layout/fragment_pago_form.xml:34-59` |
| Sección Pago: `tilTipo` (menú), `tilConcepto` (texto) y `tilPedido` (menú con `helperText`) con comentarios | OK | `res/layout/fragment_pago_form.xml:61-120` |
| Sección Monto y fecha: `tilMonto` (`numberDecimal`, prefijo `$`) y `tilFecha` (`date`) lado a lado | OK | `res/layout/fragment_pago_form.xml:122-172` |
| `btnGuardar` sin `onClick` ni listener | OK | `res/layout/fragment_pago_form.xml:174-181` |
| Layout nuevo sin textos fijos ni `@{...}` | OK | `grep` de `@{`, `android:text="`, `android:hint="` y `helperText="` sin `@`: sin resultados |
| `btnDevNuevoPago` después de `btnDevEstadoCuenta`, con comentario TEMPORAL-DISEÑO | OK | `res/layout/fragment_pago.xml:110-118` |
| Listener temporal en `PagoFragment` | OK | `ui/pago/PagoFragment.kt:44-47` |
| Acción `action_dev_pago_to_pago_form` y destino `pagoFormFragment` | OK | `res/navigation/nav_graph.xml:219-222`, `res/navigation/nav_graph.xml:319-323` |
| Strings nuevos sin modificar existentes | OK | `res/values/strings.xml:211-225` |
| `grep TEMPORAL-DISEÑO` (sin `.md`): de 92 a 96 marcas | OK | `PagoFragment.kt`, `fragment_pago.xml`, `nav_graph.xml`, `strings.xml` |
| `CLAUDE.md`: pendiente de borrado, fila del módulo 10 y decisión de accesos | OK | `CLAUDE.md:91`, `CLAUDE.md:106`, `CLAUDE.md:113` |
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug`: BUILD SUCCESSFUL, sin warnings |

### Archivos creados
- `ui/pago/PagoFormViewModel.kt`, `ui/pago/PagoFormFragment.kt`, `res/layout/fragment_pago_form.xml`, `tareas/37-alta-pago-maqueta.md`.

### Archivos modificados
- `ui/pago/PagoFragment.kt`, `res/layout/fragment_pago.xml`, `res/navigation/nav_graph.xml`, `res/values/strings.xml`, `CLAUDE.md`, `tareas/estados.md`.

### Desviaciones / notas
- **Pedido relacionado siempre visible:** en la maqueta se ve siempre, con el texto de ayuda "Solo para compras de plantas". En la etapa lógica se muestra solo con ese tipo de pago.
- **Sin método de pago ni comprobante:** la referencia no los pide; se agregan si el equipo lo decide.
- **Pendiente de revisión manual:** los menús de cliente, tipo y pedido se abren vacíos.
- No se hizo commit.

## Tarea 36: Estado de cuenta (maqueta visual)

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| `EstadoCuentaViewModel : ViewModel()`, sin constructor, propiedades ni funciones, sin `android.*` | OK | `ui/pago/EstadoCuentaViewModel.kt:1-6` |
| `EstadoCuentaFragment` con `inflate`, `viewModel`, `lifecycleOwner`, `by viewModels()` y `_binding = null` | OK | `ui/pago/EstadoCuentaFragment.kt:16-36` |
| `<layout>` con `<data>` y `viewModel` de tipo `EstadoCuentaViewModel`; raíz `NestedScrollView` con `tools:context` | OK | `res/layout/fragment_estado_cuenta.xml:5-17` |
| `cardCliente` con `tvCliente` y `tvContrato` (`tools:text`) y comentario | OK | `res/layout/fragment_estado_cuenta.xml:33-65` |
| `cardResumen` con Cargado, Pagado y Adeudo (`colorError`) en tres columnas y comentario | OK | `res/layout/fragment_estado_cuenta.xml:67-158` |
| `rvMovimientos` con `item_estado_cuenta` (4 filas) | OK | `res/layout/fragment_estado_cuenta.xml:160-177` |
| `btnRegistrarPago` sin listener, con comentario de la tarea 37 | OK | `res/layout/fragment_estado_cuenta.xml:179-186` |
| `item_estado_cuenta.xml`: `tvConcepto`/`tvMonto` y `tvFecha`/`tvEstado`, sin repetir el cliente | OK | `res/layout/item_estado_cuenta.xml:16-56` |
| Layouts nuevos sin textos fijos ni `@{...}` | OK | `grep` de `@{`, `android:text="` y `android:hint="` sin `@`: sin resultados |
| `btnDevEstadoCuenta` después de `btnDevContratos`, con comentario TEMPORAL-DISEÑO | OK | `res/layout/fragment_pago.xml:100-108` |
| Listener temporal en `PagoFragment` | OK | `ui/pago/PagoFragment.kt:39-42` |
| Acción `action_dev_pago_to_estado_cuenta` y destino `estadoCuentaFragment` | OK | `res/navigation/nav_graph.xml:214-217`, `res/navigation/nav_graph.xml:308-312` |
| Strings nuevos sin modificar existentes | OK | `res/values/strings.xml:203-210` |
| `grep TEMPORAL-DISEÑO` (sin `.md`): de 88 a 92 marcas | OK | `PagoFragment.kt`, `fragment_pago.xml`, `nav_graph.xml`, `strings.xml` |
| `CLAUDE.md`: pendiente de borrado, fila del módulo 10 y decisión "Accesos al estado de cuenta" | OK | `CLAUDE.md:90`, `CLAUDE.md:112`, tabla de estado |
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug`: BUILD SUCCESSFUL, sin warnings |

### Archivos creados
- `ui/pago/EstadoCuentaViewModel.kt`, `ui/pago/EstadoCuentaFragment.kt`, `res/layout/fragment_estado_cuenta.xml`, `res/layout/item_estado_cuenta.xml`, `tareas/36-estado-cuenta-maqueta.md`.

### Archivos modificados
- `ui/pago/PagoFragment.kt`, `res/layout/fragment_pago.xml`, `res/navigation/nav_graph.xml`, `res/values/strings.xml`, `CLAUDE.md`, `tareas/estados.md`.

### Desviaciones / notas
- **Fila propia `item_estado_cuenta.xml`:** no se reutilizó `item_pago.xml` porque repite el cliente en cada fila; aquí el cliente ya está arriba.
- **Accesos definitivos sin conectar:** `btnVerEstadoCuenta` del detalle del cliente y la tarjeta "Pagos vencidos" del Dashboard abrirán esta pantalla en la etapa lógica (anotado en `CLAUDE.md`).
- **Pendiente de revisión manual:** en el dispositivo los totales salen sin valor y la lista vacía.
- No se hizo commit.

## Tarea 35: Detalle del cliente (maqueta visual)

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| `ClienteDetalleViewModel : ViewModel()`, sin constructor, propiedades ni funciones, sin `android.*` | OK | `ui/cliente/ClienteDetalleViewModel.kt:1-6` |
| `ClienteDetalleFragment` con `inflate`, `viewModel`, `lifecycleOwner`, `by viewModels()` y `_binding = null` | OK | `ui/cliente/ClienteDetalleFragment.kt:16-36` |
| Sin adaptadores, listeners ni lógica | OK | `ui/cliente/ClienteDetalleFragment.kt:1-37` |
| `<layout>` con `<data>` y `viewModel` de tipo `ClienteDetalleViewModel` | OK | `res/layout/fragment_cliente_detalle.xml:5-10` |
| Raíz `NestedScrollView` (`fillViewport`, `colorSurface`, `tools:context`) | OK | `res/layout/fragment_cliente_detalle.xml:12-17` |
| `tvTitulo` con `cliente_detalle_titulo` | OK | `res/layout/fragment_cliente_detalle.xml:26` |
| `cardDatos` con `tvNombre`, `tvRfc`, `tvTelefono`, `tvCorreo` y `tvDireccion` (`tools:text`) y comentario | OK | `res/layout/fragment_cliente_detalle.xml:33-90` |
| Sección Jardines: `rvJardines` con `item_jardin` (2 filas) | OK | `res/layout/fragment_cliente_detalle.xml:92-109` |
| Sección Contratos activos: `rvContratos` con `item_contrato` (1 fila) | OK | `res/layout/fragment_cliente_detalle.xml:111-128` |
| Sección Estado de cuenta: `cardEstadoCuenta` con `tvAdeudoEtiqueta` y `tvAdeudo` (`colorError`) y comentario | OK | `res/layout/fragment_cliente_detalle.xml:130-174` |
| `btnVerEstadoCuenta` (`OutlinedButton`) sin listener, con comentario de la tarea 36 | OK | `res/layout/fragment_cliente_detalle.xml:176-183` |
| Layout nuevo sin textos fijos ni `@{...}` | OK | `grep` de `@{`, `android:text="` y `android:hint="` sin `@`: sin resultados |
| `btnDevDetalleCliente` después de `btnDevNuevoCliente`, con comentario TEMPORAL-DISEÑO | OK | `res/layout/fragment_cliente.xml:80-88` |
| Listener temporal en `ClienteFragment` | OK | `ui/cliente/ClienteFragment.kt:66-69` |
| Navegación existente intacta (`action_cliente_to_jardin` y el adaptador) | OK | `ui/cliente/ClienteFragment.kt:55`, `res/navigation/nav_graph.xml:86`; `git diff` de `ClienteFragment.kt`: 5 inserciones, 0 borrados |
| Acción `action_dev_cliente_to_cliente_detalle` en `clienteFragment` y destino `clienteDetalleFragment` | OK | `res/navigation/nav_graph.xml:95-97`, `res/navigation/nav_graph.xml:297-301` |
| Strings nuevos sin modificar existentes | OK | `res/values/strings.xml:195-202`; `git diff`: 8 inserciones, 0 borrados |
| `grep TEMPORAL-DISEÑO` (sin `.md`): de 84 a 88 marcas | OK | `ClienteFragment.kt`, `fragment_cliente.xml`, `nav_graph.xml`, `strings.xml` |
| `CLAUDE.md`: pendiente de borrado, fila del módulo 3 y decisión "Clic en un cliente" | OK | `CLAUDE.md:89`, `CLAUDE.md:97`, `CLAUDE.md:111` |
| Archivos no listados sin tocar | OK | `git status`: solo los archivos de la tarea |
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug`: BUILD SUCCESSFUL, sin warnings |

### Archivos creados
- `app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteDetalleViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteDetalleFragment.kt`
- `app/src/main/res/layout/fragment_cliente_detalle.xml`
- `app/src/main/tareas/35-detalle-cliente-maqueta.md`

### Archivos modificados
- `app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteFragment.kt`
- `app/src/main/res/layout/fragment_cliente.xml`
- `app/src/main/res/navigation/nav_graph.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/CLAUDE.md`
- `app/src/main/tareas/estados.md`

### Archivos eliminados
- Ninguno.

### Desviaciones / notas
- **Reutilización de filas:** `item_contrato.xml` muestra el nombre del cliente en cada fila; dentro del detalle del cliente es redundante. Si molesta, en la etapa lógica se puede ocultar o crear una fila propia.
- **Clic en la lista de clientes sin cambiar:** sigue abriendo Jardines (tarea 09). Cambiarlo es lógica; quedó anotado en "Pendientes y decisiones abiertas" de `CLAUDE.md`.
- **Pendiente de revisión manual:** el botón "Ver detalle" abre la pantalla; en el dispositivo las listas se ven vacías y los datos sin valor. Las filas de ejemplo solo aparecen en la vista previa del editor.
- No se hizo commit.
