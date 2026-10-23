# CLAUDE.md: Triple Jardines

## Prioridad de reglas
Si dos reglas chocan, gana la de número menor:
1. App con XML para el diseño, dejando solo el espacio para DataBinding.
2. Objetivo a corto plazo: pantallas y diseño, no la lógica.
3. `app/src/main/Proyecto_Jardineria_Referencia.md` (dominio: roles, módulos, reglas UML).
4. Este archivo.

## Proyecto
- App Android en Kotlin para la gestión de jardinería y viveros. La app final es para los 4 roles: Administrador, Jardinero, Vendedor y Cliente. El rol determina qué módulos ve cada usuario.
- Raíz del repo: la carpeta que contiene `gradlew` (se llama `TripleJardines7`). Código en `app/src/main`. Rama: `main`.
- Stack: Kotlin, minSdk 28, targetSdk 36, AGP 9.2.1, DataBinding estricto (`dataBinding = true`), Navigation Component (un solo NavHostFragment en MainActivity), Material 1.10.0, Fragment KTX, Navigation KTX, LiveData/ViewModel.
- Compilar: `./gradlew :app:assembleDebug` desde la raíz del repo.

## Arquitectura: MVVM (3 capas)

| Capa | Contenido |
|---|---|
| Vista | Layouts XML en `res/layout` (estructura y enlaces `@{...}`) y Fragments en `ui/<modulo>/` |
| VistaModelo | ViewModels en `ui/<modulo>/` (estado en LiveData y lógica de presentación) |
| Modelo | Entidades puras en `domain/`, sin dependencias de Android |

- Dependencia: Vista → VistaModelo → Modelo. La Vista nunca accede al Modelo directamente.
- `ui/AppModule.kt` es el único lugar que instancia repositorios.
- Almacenamiento: pendiente (ver "Pendiente para la etapa lógica").

## Etapa actual: diseño de pantallas (visual)
- Se prioriza lo visual y dejar la puerta abierta a DataBinding en los XML. La lógica de negocio llega en una etapa posterior.
- Excepción: los accesos de prueba entre pantallas (botones, acciones del grafo, strings) son temporales y se permiten fuera de la lista de la tarea, siempre que se registren en "Pendientes de borrado".
- Marca obligatoria: comentario `TEMPORAL-DISEÑO: borrar en etapa lógica` en XML y Kotlin, strings con prefijo `dev_`, acciones `action_dev_...`, IDs `btnDevX`. Se localizan con `grep "TEMPORAL-DISEÑO"` y `grep dev_`.
- Los botones temporales usan listener directo en el Fragment. Los botones definitivos se enlazan con `@{() -> viewModel.onX()}`, el ViewModel emite un `Event` y el Fragment navega.
- Datos dinámicos futuros: la vista existe con su `id` y valores de ejemplo con atributos `tools:` (`tools:text`, `tools:listitem`). Se cambian por `@{viewModel.x}` en la etapa lógica.
- No inventar propiedades en el ViewModel por adelantado. No crear `BindingAdapter`.

## Patrón de código
- Layouts: solo estructura y enlaces `@{...}` hacia `viewModel`, declarado en `<data>`. Sin lógica de negocio ni cálculos o consultas en el XML.
- Nombres: `<Nombre>Fragment.kt` y `<Nombre>ViewModel.kt` en `ui/<modulo>/`; layout `fragment_<nombre>.xml` (snake_case); IDs con prefijo por tipo (`tvX`, `btnX`, `etX`, `tilX`, `rvX`, `progressX`, `cardX`, `ivX`, `rgX`, `rbX`, `cbX`, `ratingX`).
- Textos visibles en `res/values/strings.xml`, nunca hardcodeados. Colores en `res/values/colors.xml`, referenciados desde el tema.
- ViewModel: extiende `ViewModel`, sin imports de `android.*`, sin Context, sin navegación. `_state` privado arranca en `Loading`, `state` público de solo lectura. `Failure` pasa a `Error`. Recibe sus dependencias por constructor. Excepción: las pantallas que no cargan datos al abrir (Login) arrancan en `Idle`.
- Fragment: `private object Factory : ViewModelProvider.Factory` anidada al final, con `require(modelClass.isAssignableFrom(...))`. Se usa con `by viewModels { Factory }` (sin constructor: `by viewModels()`). Asigna `binding.viewModel` y `binding.lifecycleOwner = viewLifecycleOwner`. En `onDestroyView` libera `_binding` (y `rvX.adapter = null` si hay RecyclerView).
- Repositorios temporales con el comentario `// TEMPORAL: reemplazar por repositorio con Room`. Solo `ui/AppModule.kt` instancia repositorios (`provideXRepository()`), sin factories. El comentario se actualizará cuando se decida el almacenamiento.
- Eventos de un solo uso (navegación, mensajes): clase `Event` en `ui/Event.kt`, observada en el Fragment, no en el XML.
- Texto de error: el Fragment lo escribe en la vista desde `state`. No hay `BindingAdapter` aprobado.
- Sin pruebas ni librerías extra sin aprobación.

## Reglas de trabajo
- Cada módulo tiene su tarea en `app/src/main/tareas/`. Hacer solo lo que indica la tarea.
- No tocar archivos fuera de la lista de la tarea (salvo la excepción de la etapa visual). Si algo requiere un archivo no listado, detenerse y reportarlo.
- Antes de editar, mostrar el plan o el diff y esperar confirmación explícita.
- Al terminar, listar archivos creados, modificados y eliminados, y explicar las decisiones y desviaciones.
- No hacer commits sin pedirlo.
- No añadir pruebas ni librerías sin aprobación.
- No crear archivos fuera de la lista de la tarea.
- No revertir ni "corregir" cambios de otros módulos sin reportarlo primero.

## Referencia del dominio
Resumen de `Proyecto_Jardineria_Referencia.md`. Ante cualquier duda, ese archivo manda sobre este.
- Módulos (13): 1 Login y Roles, 2 Dashboard, 3 Clientes, 4 Jardines, 5 Catálogo de Plantas, 6 Inventario, 7 Agenda de Visitas, 8 Registro de Visitas, 9 Pedidos, 10 Pagos y Contratos, 11 Valoración de Jardineros, 12 Portafolio, 13 Reportes. La app cubre los módulos 1 a 4; los módulos 5 a 13 están en maqueta de diseño.
- Persona (base compartida): `Cliente` y `Usuario` heredan de `Persona`. `Persona` usa clases aparte: `Correo`, `Telefono` y `Nombres` (varios correos y teléfonos por persona).
- Reglas UML (Parte 3 del archivo): aplican a los diagramas, no al código Kotlin.

## Pendiente para la etapa lógica
- Almacenamiento: sin decidir (Room local o conexión a un servidor). No escribir `Room`, `ConexionBD` ni `TablaX` hasta resolverlo. Las reglas de `data/dao` y `AppDatabase` quedan en suspenso.
- `Persona`: no existe aún en `domain/`. Hoy `Cliente` y `Jardin` son `data class` sueltas. Crear `Persona` y hacer que `Cliente` herede de ella.

## Pendientes de borrado (al iniciar la etapa lógica)
- Dashboard a Clientes: `action_dev_dashboard_to_cliente`, `btnDevClientes`, `dev_btn_clientes` y su listener en `DashboardFragment`. Decidido como temporal (antes sin marca).
- Clientes a Alta de cliente: `action_dev_cliente_to_cliente_form`, `btnDevNuevoCliente`, `dev_btn_nuevo_cliente` y su listener en `ClienteFragment`.
- Jardines a Alta de jardín: `action_dev_jardin_to_jardin_form`, `btnDevNuevoJardin`, `dev_btn_nuevo_jardin` y su listener en `JardinFragment`.
- Dashboard a Catálogo: `action_dev_dashboard_to_planta`, `btnDevCatalogo`, `dev_btn_catalogo` y su listener en `DashboardFragment`.
- Dashboard a Inventario: `action_dev_dashboard_to_insumo`, `btnDevInventario`, `dev_btn_inventario` y su listener en `DashboardFragment`.
- Dashboard a Agenda: `action_dev_dashboard_to_visita`, `btnDevAgenda`, `dev_btn_agenda` y su listener en `DashboardFragment`.
- Agenda a Alta de visita: `action_dev_visita_to_visita_form`, `btnDevNuevaVisita`, `dev_btn_nueva_visita` y su listener en `VisitaFragment`.
- Agenda a Registro de visita: `action_dev_visita_to_registro_visita`, `btnDevRegistrarVisita`, `dev_btn_registrar_visita` y su listener en `VisitaFragment`.
- Dashboard a Pedidos: `action_dev_dashboard_to_pedido`, `btnDevPedidos`, `dev_btn_pedidos` y su listener en `DashboardFragment`.
- Pedidos a Alta de pedido: `action_dev_pedido_to_pedido_form`, `btnDevNuevoPedido`, `dev_btn_nuevo_pedido` y su listener en `PedidoFragment`.
- Dashboard a Pagos: `action_dev_dashboard_to_pago`, `btnDevPagos`, `dev_btn_pagos` y su listener en `DashboardFragment`.
- Pagos a Contratos: `action_dev_pago_to_contrato`, `btnDevContratos`, `dev_btn_contratos` y su listener en `PagoFragment`.
- Dashboard a Ranking: `action_dev_dashboard_to_calificacion`, `btnDevRanking`, `dev_btn_ranking` y su listener en `DashboardFragment`.
- Dashboard a Portafolio: `action_dev_dashboard_to_portafolio`, `btnDevPortafolio`, `dev_btn_portafolio` y su listener en `DashboardFragment`.
- Dashboard a Reportes: `action_dev_dashboard_to_reporte`, `btnDevReportes`, `dev_btn_reportes` y su listener en `DashboardFragment`.
- Ranking a Calificar visita: `action_dev_calificacion_to_calificar_visita`, `btnDevCalificarVisita`, `dev_btn_calificar_visita` y su listener en `CalificacionFragment`.
- Inventario a Historial: `action_dev_insumo_to_historial_insumo`, `btnDevHistorial`, `dev_btn_historial_insumo` y su listener en `InsumoFragment`.
- Contratos a Alta de contrato: `action_dev_contrato_to_contrato_form`, `btnDevNuevoContrato`, `dev_btn_nuevo_contrato` y su listener en `ContratoFragment`.
- Pedidos a Detalle de pedido: `action_dev_pedido_to_pedido_detalle`, `btnDevDetallePedido`, `dev_btn_detalle_pedido` y su listener en `PedidoFragment`.
- Portafolio a Vista del cliente: `action_dev_portafolio_to_portafolio_cliente`, `btnDevPortafolioCliente`, `dev_btn_portafolio_cliente` y su listener en `PortafolioFragment`.
- Dashboard a Menú: `action_dev_dashboard_to_menu`, `btnDevMenu`, `dev_btn_menu` y su listener en `DashboardFragment`.
- Clientes a Detalle del cliente: `action_dev_cliente_to_cliente_detalle`, `btnDevDetalleCliente`, `dev_btn_detalle_cliente` y su listener en `ClienteFragment`.
- Pagos a Estado de cuenta: `action_dev_pago_to_estado_cuenta`, `btnDevEstadoCuenta`, `dev_btn_estado_cuenta` y su listener en `PagoFragment`.
- Pagos a Alta de pago: `action_dev_pago_to_pago_form`, `btnDevNuevoPago`, `dev_btn_nuevo_pago` y su listener en `PagoFragment`.
- Jardines a Detalle del jardín: `action_dev_jardin_to_jardin_detalle`, `btnDevDetalleJardin`, `dev_btn_detalle_jardin` y su listener en `JardinFragment`.
- Catálogo a Detalle de planta: `action_dev_planta_to_planta_detalle`, `btnDevDetallePlanta`, `dev_btn_detalle_planta` y su listener en `PlantaFragment`.
- Catálogo a Alta de planta: `action_dev_planta_to_planta_form`, `btnDevNuevaPlanta`, `dev_btn_nueva_planta` y su listener en `PlantaFragment`.
- Inventario a Alta de insumo: `action_dev_insumo_to_insumo_form`, `btnDevNuevoInsumo`, `dev_btn_nuevo_insumo` y su listener en `InsumoFragment`.
- Ranking a Historial del jardinero: `action_dev_calificacion_to_historial_jardinero`, `btnDevHistorialJardinero`, `dev_btn_historial_jardinero` y su listener en `CalificacionFragment`.
- Agenda a Reasignar visita: `action_dev_visita_to_reasignar_visita`, `btnDevReasignarVisita`, `dev_btn_reasignar_visita` y su listener en `VisitaFragment`.
- Dashboard a Perfil del cliente: `action_dev_dashboard_to_perfil_cliente`, `btnDevPerfilCliente`, `dev_btn_perfil_cliente` y su listener en `DashboardFragment`.

## Estado del proyecto (23/10/2026)

**Etapa de diseño v1 cerrada el 23/10/2026** (etiqueta git `diseno-v1`). Todas las pantallas que pide la referencia existen en maqueta (tareas 01 a 44). La siguiente etapa es la lógica; sus reglas se definirán en una tarea propia. Mientras tanto siguen vigentes las de "Etapa actual".

| Módulo | Tareas | Estado |
|---|---|---|
| 1. Login | 01, 01b, 02, 03b, 04, 04b, 16 | Terminado y commiteado (8f49483, a0af597). El caso de credenciales inválidas no se puede probar: el repositorio temporal siempre devuelve éxito. Tarea 16 (quitar `id` sin prefijo de la raíz) en b629ac2. |
| 2. Dashboard | 05, 06, 10, 16 | Compila y está commiteado (f795ef8, 756ccce). Con mensaje de error unificado (tarea 10). Tarea 16 (6 indicadores de la referencia, `state` público, quitar `id` sin prefijo) en b629ac2. |
| 3. Clientes | 07, 09, 11, 12, 13, 14, 16, 35, 44 | Compila y está commiteado (52ade9f, 756ccce, 48dfc52). Tarea 09 (navegación a Jardines) en 48dfc52, tarea 11 (filas Material3 y estado vacío) en 859ea3e y tarea 12 (limpieza del aviso `bundleOf`) en 2bef744 y tarea 13 (alta de cliente en maqueta) en 81d7ce5. Tarea 14 (scroll en el formulario) en 2e2e03d. Tarea 16 (alta de cliente con los datos de `Persona`) en b629ac2. Tarea 35 (detalle del cliente con jardines, contratos activos y adeudo) en maqueta, en el commit de las tareas 35 a 39. Tarea 44 (perfil del cliente con sus datos y accesos a sus servicios) en maqueta. |
| 4. Jardines | 08, 09, 10, 11, 14, 38 | Compila y está commiteado (756ccce, 48dfc52). Tareas 09 y 10 (jardines por cliente, vista de error unificada) en 48dfc52 y tarea 11 (filas Material3 y estado vacío) en 859ea3e. Tarea 14 (alta de jardín en maqueta) en 2e2e03d. Tarea 38 (detalle del jardín con características e historial de mantenimiento) en maqueta, en el commit de las tareas 35 a 39. |
| 5. Catálogo de Plantas | 17, 39, 40 | Maqueta de lista (tarea 17), detalle con foto y guía de cuidado (tarea 39) y alta de planta (tarea 40). Sin lógica ni temporada (pendiente de decisión). |
| 6. Inventario | 18, 30, 41 | Maqueta de lista (tarea 18), historial de movimientos (tarea 30), con filtro por tipo solo visual, y alta de insumo (tarea 41). Sin lógica. |
| 7. Agenda de Visitas | 19, 20, 43 | Maqueta de lista (tarea 19), con filtro por zona y botón Reasignar solo visuales, alta de visita (tarea 20) y reasignar visita (tarea 43). Sin lógica. |
| 8. Registro de Visitas | 21 | Maqueta del registro de visita en diseño (tarea 21): checklist por tipo de servicio, insumos, observaciones y fotos antes/después, solo visuales. Sin lógica ni cámara. |
| 9. Pedidos | 22, 23, 32 | Maqueta de lista (tarea 22), con filtro por estado solo visual, alta de pedido (tarea 23) y detalle del pedido (tarea 32), con botón Cambiar estado solo visual. Sin lógica. |
| 10. Pagos y Contratos | 24, 25, 31, 36, 37 | Maqueta de lista de pagos (tarea 24), con adeudo total y filtro por tipo, lista de contratos (tarea 25), con filtro por estado, alta de contrato (tarea 31), estado de cuenta (tarea 36) y alta de pago (tarea 37); filtros solo visuales. Sin lógica. |
| 11. Valoración de Jardineros | 26, 29, 42 | Maqueta del ranking de jardineros (tarea 26), calificar visita (tarea 29) e historial del jardinero (tarea 42). Solo visuales. Sin lógica ni notificación. |
| 12. Portafolio | 27, 33 | Maqueta del portafolio general (tarea 27): fotos antes/después, filtros por jardín y servicio y marca Destacado; y del portafolio del jardín del cliente (tarea 33). Solo visuales. Sin lógica ni acceso desde el perfil del cliente. |
| Menú principal | 34 | Maqueta en diseño (tarea 34): una tarjeta por módulo, sin navegación ni filtro por rol. |
| 13. Reportes | 28 | Maqueta de reportes en diseño (tarea 28): filtro de periodo y seis indicadores, solo visuales. Sin lógica ni detalle por reporte. |

## Pendientes y decisiones abiertas
- **Botón Reasignar:** en la etapa lógica, `btnReasignar` de cada fila de la Agenda (`item_visita.xml`) abre la pantalla de reasignar visita (tarea 43) con el id de la visita.
- **Prefijo de `rbPromedio`:** en `item_calificacion_jardinero.xml` (tarea 26) la RatingBar usa `rb`, que es el prefijo de RadioButton. Desde la tarea 29 las RatingBar usan `ratingX`. Renombrar a `ratingPromedio` cuando se toque esa fila.
- **Características del jardín:** la referencia no las detalla. La maqueta del detalle (tarea 38) usa superficie, zona y descripción; hay que definirlas con el modelo `Jardin` (hoy solo tiene nombre y dirección) y agregarlas al alta de jardín.
- **Accesos al estado de cuenta:** en la etapa lógica, `btnVerEstadoCuenta` del detalle del cliente (tarea 35) y la tarjeta "Pagos vencidos" del Dashboard deben abrir el estado de cuenta (tarea 36) con el id del cliente. Desde ahí, `btnRegistrarPago` abre el alta de pago (tarea 37) con el cliente ya elegido.
- **Clic en un cliente:** hoy abre sus Jardines (tarea 09). En la etapa lógica conviene que abra el detalle del cliente (tarea 35) y que los jardines se abran desde ahí.
- **Roles y menú:** definir qué tarjetas del menú principal (tarea 34) ve cada rol (Administrador, Jardinero, Vendedor, Cliente) y si el menú reemplaza al Dashboard como pantalla de inicio. El perfil del cliente (tarea 44) puede ser la pantalla de inicio del rol Cliente; sus tarjetas deben abrir las pantallas filtradas por ese cliente.
- **Jardines sin cliente:** resuelta en la tarea 09. `Jardin` tiene `clienteId` y el Fragment lo recibe como argumento de navegación desde Clientes. El acceso temporal desde Dashboard se eliminó.

## Riesgos conocidos
- Los ViewModels usan `init { viewModelScope.launch { repo.x().fold(...) } }` sin `try/catch`. Si un repositorio lanza una excepción en lugar de devolver `Result.failure`, el estado se queda en `Loading` y la app se cae. Hoy no ocurre porque los repositorios temporales siempre devuelven éxito.
- `RecyclerView` no está declarado en `build.gradle.kts` ni en `libs.versions.toml`. Llega de forma transitiva (`recyclerview:1.1.0` vía `material:1.10.0`). Reportar antes de declararlo.
- Git muestra avisos de "LF will be replaced by CRLF". Son normales en Windows y no indican error.

## Preferencias del usuario
- Responder en español.
- Verificaciones en tablas con columnas: punto, estado (OK / FALLA), evidencia (archivo y línea).
- Aprobación explícita antes de editar. No aplicar cambios con un "sí" implícito.
- Mantener cada cambio dentro de su módulo. Si un cambio afecta a otro módulo, reportarlo.
