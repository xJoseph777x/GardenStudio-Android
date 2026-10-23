# CLAUDE.md: Triple Jardines

## Prioridad de reglas
Si dos reglas chocan, gana la de número menor:
1. App con XML para el diseño; la vista solo se enlaza con DataBinding. La lógica nunca va en el XML.
2. Objetivo a corto plazo: lógica local v1 con Room, módulo por módulo, en el orden de "Etapa actual".
3. `app/src/main/Proyecto_Jardineria_Referencia.md` (dominio: roles, módulos, reglas UML).
4. Este archivo.

## Proyecto
- App Android en Kotlin para la gestión de jardinería y viveros. La app final es para los 4 roles: Administrador, Jardinero, Vendedor y Cliente. El rol determina qué módulos ve cada usuario.
- Raíz del repo: la carpeta que contiene `gradlew` (se llama `TripleJardines7`). Código en `app/src/main`. Rama: `main`.
- Stack: Kotlin (integrado en AGP, 2.2.10), minSdk 28, targetSdk 36, AGP 9.2.1, DataBinding estricto (`dataBinding = true`), Navigation Component (un solo NavHostFragment en MainActivity), Material 1.10.0, Fragment KTX, Navigation KTX, LiveData/ViewModel, **Room 2.8.4 con KSP 2.3.9** (tarea 45).
- Compilar: `./gradlew :app:assembleDebug` desde la raíz del repo.
- Esquemas de Room: se exportan a `app/schemas/` (argumento de KSP `room.schemaLocation`). Se versionan en git.

## Arquitectura: MVVM (3 capas)

| Capa | Contenido |
|---|---|
| Vista | Layouts XML en `res/layout` (estructura y enlaces `@{...}`) y Fragments en `ui/<modulo>/` |
| VistaModelo | ViewModels en `ui/<modulo>/` (estado en LiveData y lógica de presentación) |
| Modelo | Entidades puras y reglas de negocio en `domain/`; persistencia en `data/` |

- Dependencia: Vista → VistaModelo → Modelo. La Vista nunca accede a `data/` directamente.
- `ui/AppModule.kt` es el único lugar que instancia repositorios y la base de datos.
- Almacenamiento v1: **local con Room**. Sin servidor.

### Del UML al código
| UML (referencia) | Código |
|---|---|
| `UI_X` | `XFragment.kt` + `fragment_x.xml` en `ui/<modulo>/` |
| Entidad `X` (lógica) | `domain/X.kt`: `data class` sin dependencias de Android ni de Room |
| `GestorX` | `data/repository/XRepository.kt` (interfaz) + `RoomXRepository.kt` (implementación). Las reglas de negocio que tocan varias tablas van en el repositorio, dentro de una transacción |
| `TablaX` | `data/local/entity/XEntity.kt` (`@Entity`) + `data/local/dao/XDao.kt` (`@Dao`) |
| `ConexionBD` | `data/local/AppDatabase.kt` (`@Database`, una sola instancia) |

- Las `XEntity` no salen de `data/`. Se convierten con funciones `toDomain()` y `toEntity()` en el mismo archivo de la entidad.

## Etapa actual: lógica local v1
Se conecta la lógica módulo por módulo sobre las maquetas de la etapa de diseño v1 (etiqueta `diseno-v1`, tareas 01 a 44). Orden:

| Fase | Pasos |
|---|---|
| 0. Base | Reglas y Room (tarea 45); `AppDatabase`, convertidores, datos de ejemplo y patrón de estado con `try/catch`; `Persona`, `Correo`, `Telefono` y `Nombres` |
| 1. Quién usa la app | Módulo 1: Login y Roles (usuarios, roles, contraseña con hash, sesión) |
| 2. Datos maestros | Módulo 3 Clientes, módulo 4 Jardines, módulo 5 Catálogo, módulo 6 Inventario |
| 3. Operación | Módulo 7 Agenda, módulo 8 Registro de visitas, módulo 9 Pedidos, módulo 10 Pagos y Contratos |
| 4. Derivados | Módulo 11 Valoración, módulo 12 Portafolio, módulo 13 Reportes, módulo 2 Dashboard |
| 5. Cierre | Navegación por rol (menú principal y perfil del cliente) y limpieza final de TEMPORAL-DISEÑO |

Al conectar un módulo, en su tarea:
1. Entidades, DAO y repositorio Room; se borra su repositorio temporal (`TemporaryX`) y se cambia `AppModule`.
2. ViewModel con estado (`Loading`, `Success`, `Empty`, `Error`) y sus propiedades reales.
3. Layouts: los `tools:` de datos se cambian por `@{viewModel.x}`; los `tools:` de vista previa (`tools:listitem`, `tools:context`) se quedan.
4. Adaptadores de las listas y navegación definitiva (`@{() -> viewModel.onX()}`, `Event`, el Fragment navega).
5. Se borran los accesos TEMPORAL-DISEÑO de ese módulo que ya tengan reemplazo definitivo, y se tachan de "Pendientes de borrado".

### Reglas de datos
- **Hilos:** nada de Room en el hilo principal. DAOs con funciones `suspend` (o `Flow` si la pantalla debe actualizarse sola). Los ViewModels llaman al repositorio en `viewModelScope`.
- **Errores:** el repositorio devuelve `Result`. El ViewModel envuelve cada llamada con `try/catch` (o `runCatching`) y pasa a `Error`; nunca se queda en `Loading`.
- **Transacciones:** las operaciones que tocan varias tablas (por ejemplo, registrar una visita descuenta inventario y guarda el movimiento) van en una sola transacción (`@Transaction` o `withTransaction`).
- **Dinero:** se guarda en centavos (`Long`). Se formatea solo al mostrarlo.
- **Fechas y horas:** `java.time` en `domain/` (`LocalDate`, `LocalTime`, `LocalDateTime`); en Room se guardan con `@TypeConverter` en `data/local/`.
- **Estados y tipos fijos:** `enum class` en `domain/`; en Room se guardan como `String`.
- **Contraseñas:** nunca en texto plano. Se guarda un hash con sal (`MessageDigest`, SHA-256) en `UsuarioEntity`.
- **Fotos:** se guarda la ruta o URI del archivo en el teléfono, no la imagen en la base.
- **Versiones del esquema:** mientras no haya una versión publicada, cada cambio de esquema sube la versión de `AppDatabase` y se usa `fallbackToDestructiveMigration()` (se pierden los datos locales; los datos de ejemplo se vuelven a crear). Al publicar, se cambia por migraciones.
- **Datos de ejemplo:** se insertan al crear la base (`RoomDatabase.Callback`). Llevan la marca `// DATOS-EJEMPLO: borrar antes de publicar` y se localizan con `grep "DATOS-EJEMPLO"`.

### Accesos temporales
- Los accesos TEMPORAL-DISEÑO siguen existiendo hasta que su módulo tenga navegación definitiva. No se crean accesos temporales nuevos sin registrarlos en "Pendientes de borrado".
- Marca: comentario `TEMPORAL-DISEÑO: borrar en etapa lógica` en XML y Kotlin, strings con prefijo `dev_`, acciones `action_dev_...`, IDs `btnDevX`. Se localizan con `grep "TEMPORAL-DISEÑO"` y `grep dev_`.

## Patrón de código
- Layouts: solo estructura y enlaces `@{...}` hacia `viewModel`, declarado en `<data>`. Sin lógica de negocio ni cálculos o consultas en el XML. La visibilidad se enlaza con `@{viewModel.x ? View.VISIBLE : View.GONE}`.
- Nombres: `<Nombre>Fragment.kt` y `<Nombre>ViewModel.kt` en `ui/<modulo>/`; layout `fragment_<nombre>.xml` (snake_case); IDs con prefijo por tipo (`tvX`, `btnX`, `etX`, `tilX`, `rvX`, `progressX`, `cardX`, `ivX`, `rgX`, `rbX`, `cbX`, `ratingX`).
- Textos visibles en `res/values/strings.xml`, nunca hardcodeados. Colores en `res/values/colors.xml`, referenciados desde el tema.
- ViewModel: extiende `ViewModel`, sin imports de `android.*`, sin Context, sin navegación. `_state` privado arranca en `Loading`, `state` público de solo lectura. `Failure` pasa a `Error`. Recibe sus dependencias por constructor. Excepción: las pantallas que no cargan datos al abrir (Login, formularios de alta) arrancan en `Idle`.
- Fragment: `private object Factory : ViewModelProvider.Factory` anidada al final, con `require(modelClass.isAssignableFrom(...))`. Se usa con `by viewModels { Factory }` (sin constructor: `by viewModels()`). Asigna `binding.viewModel` y `binding.lifecycleOwner = viewLifecycleOwner`. En `onDestroyView` libera `_binding` (y `rvX.adapter = null` si hay RecyclerView).
- Adaptadores: clase privada dentro del Fragment, con `ListAdapter` y `DiffUtil` para las listas nuevas. Las filas se llenan en el `ViewHolder`.
- Repositorios: interfaz en `data/repository/`; implementación `RoomXRepository`. Solo `ui/AppModule.kt` los instancia (`provideXRepository()`). Los repositorios temporales (`TemporaryX`, comentario `// TEMPORAL: reemplazar por repositorio con Room`) se borran al conectar su módulo.
- Eventos de un solo uso (navegación, mensajes): clase `Event` en `ui/Event.kt`, observada en el Fragment, no en el XML.
- Texto de error y fotos: el Fragment los escribe en la vista desde `state`. No hay `BindingAdapter` aprobado; si hace falta uno, se pide aprobación en la tarea.
- Sin pruebas ni librerías extra sin aprobación.

## Reglas de trabajo
- Cada cambio tiene su tarea en `app/src/main/tareas/`. Hacer solo lo que indica la tarea.
- No tocar archivos fuera de la lista de la tarea. Si algo requiere un archivo no listado, detenerse y reportarlo.
- Al terminar, compilar, verificar y reportar en `tareas/estados.md`; listar archivos creados, modificados y eliminados, y explicar las decisiones y desviaciones.
- No hacer commits sin pedirlo. No hacer push sin indicación.
- No añadir pruebas ni librerías sin aprobación.
- No revertir ni "corregir" cambios de otros módulos sin reportarlo primero.

## Referencia del dominio
Resumen de `Proyecto_Jardineria_Referencia.md`. Ante cualquier duda, ese archivo manda sobre este.
- Módulos (13): 1 Login y Roles, 2 Dashboard, 3 Clientes, 4 Jardines, 5 Catálogo de Plantas, 6 Inventario, 7 Agenda de Visitas, 8 Registro de Visitas, 9 Pedidos, 10 Pagos y Contratos, 11 Valoración de Jardineros, 12 Portafolio, 13 Reportes. Todos tienen sus pantallas en maqueta (diseño v1). Los módulos 1 a 4 tienen ViewModels y repositorios temporales de la etapa de diseño; ninguno tiene lógica real todavía.
- Persona (base compartida): `Cliente` y `Usuario` heredan de `Persona`. `Persona` usa clases aparte: `Correo`, `Telefono` y `Nombres` (varios correos y teléfonos por persona).
- Reglas UML (Parte 3 del archivo): aplican a los diagramas, no al código Kotlin.

## Decisiones tomadas
- **Almacenamiento v1:** local con Room (23/10/2026). Sin servidor en esta versión.
- **Cliente y Usuario son registros distintos** (23/10/2026): una `Persona` es `Cliente` o `Usuario`, nunca las dos. Para que un cliente entre a la app se usa una **cuenta ligada**: un `Usuario` con rol Cliente guarda el `clienteId` del `Cliente` al que representa. Los usuarios de los otros roles no tienen `clienteId`.
- **Orden de la etapa lógica:** el de la tabla de "Etapa actual" (23/10/2026).

## Pendientes de borrado (al conectar cada módulo)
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

**Etapa de diseño v1 cerrada el 23/10/2026** (etiqueta git `diseno-v1`, tareas 01 a 44). **Etapa lógica local v1 iniciada el 23/10/2026** (tarea 45: estas reglas y Room).

### Etapa lógica v1
| Fase | Tareas | Estado |
|---|---|---|
| 0. Base | 45 | Reglas de la etapa lógica y Room 2.8.4 con KSP 2.3.9 agregados (tarea 45). Falta `AppDatabase`, datos de ejemplo, patrón de estado y `Persona`. |
| 1 a 5 | | Sin empezar. |

### Diseño v1 (maquetas)
| Módulo | Tareas | Estado |
|---|---|---|
| 1. Login | 01, 01b, 02, 03b, 04, 04b, 16 | Terminado y commiteado (8f49483, a0af597). El caso de credenciales inválidas no se puede probar: el repositorio temporal siempre devuelve éxito. Tarea 16 (quitar `id` sin prefijo de la raíz) en b629ac2. |
| 2. Dashboard | 05, 06, 10, 16 | Compila y está commiteado (f795ef8, 756ccce). Con mensaje de error unificado (tarea 10). Tarea 16 (6 indicadores de la referencia, `state` público, quitar `id` sin prefijo) en b629ac2. |
| 3. Clientes | 07, 09, 11, 12, 13, 14, 16, 35, 44 | Compila y está commiteado (52ade9f, 756ccce, 48dfc52). Tarea 09 (navegación a Jardines) en 48dfc52, tarea 11 (filas Material3 y estado vacío) en 859ea3e y tarea 12 (limpieza del aviso `bundleOf`) en 2bef744 y tarea 13 (alta de cliente en maqueta) en 81d7ce5. Tarea 14 (scroll en el formulario) en 2e2e03d. Tarea 16 (alta de cliente con los datos de `Persona`) en b629ac2. Tarea 35 (detalle del cliente con jardines, contratos activos y adeudo) en 492951a. Tarea 44 (perfil del cliente con sus datos y accesos a sus servicios) en 760ce4a. |
| 4. Jardines | 08, 09, 10, 11, 14, 38 | Compila y está commiteado (756ccce, 48dfc52). Tareas 09 y 10 (jardines por cliente, vista de error unificada) en 48dfc52 y tarea 11 (filas Material3 y estado vacío) en 859ea3e. Tarea 14 (alta de jardín en maqueta) en 2e2e03d. Tarea 38 (detalle del jardín con características e historial de mantenimiento) en 492951a. |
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
Decisiones que hay que tomar antes del paso indicado:

| Decisión | Antes de |
|---|---|
| **Características del jardín** (la maqueta de la tarea 38 usa superficie, zona y descripción; `Jardin` hoy solo tiene nombre y dirección) y si la **zona** es dato del jardín o de la visita | Módulo 4 |
| **Temporada de las plantas** (pendiente en la referencia) | Módulo 5 (opcional) |
| **Estados** de visita, pedido, pago y contrato | Módulo 7 |
| **Tipos de servicio** y actividades del checklist | Módulo 8 |
| **Datos del contrato** (visitas al mes, jardines incluidos) | Módulo 10 |
| **Roles y menú:** qué tarjetas del menú principal (tarea 34) ve cada rol y cuál es su pantalla de inicio. El perfil del cliente (tarea 44) puede ser la del rol Cliente; sus tarjetas abren las pantallas filtradas por ese cliente | Fase 5 |

Notas para conectar módulos:
- **Clic en un cliente:** hoy abre sus Jardines (tarea 09). Conviene que abra el detalle del cliente (tarea 35) y que los jardines se abran desde ahí.
- **Accesos al estado de cuenta:** `btnVerEstadoCuenta` del detalle del cliente (tarea 35) y la tarjeta "Pagos vencidos" del Dashboard abren el estado de cuenta (tarea 36) con el id del cliente. Desde ahí, `btnRegistrarPago` abre el alta de pago (tarea 37) con el cliente ya elegido.
- **Botón Reasignar:** `btnReasignar` de cada fila de la Agenda (`item_visita.xml`) abre la pantalla de reasignar visita (tarea 43) con el id de la visita.
- **Historial de servicios del cliente:** la tarjeta del perfil (tarea 44) no tiene pantalla propia; puede usar el historial de mantenimiento de cada jardín (tarea 38) o una pantalla nueva.
- **Prefijo de `rbPromedio`:** en `item_calificacion_jardinero.xml` (tarea 26) la RatingBar usa `rb`, que es el prefijo de RadioButton. Renombrar a `ratingPromedio` al conectar el módulo 11.
- **Jardines sin cliente:** resuelta en la tarea 09. `Jardin` tiene `clienteId` y el Fragment lo recibe como argumento de navegación desde Clientes.

## Riesgos conocidos
- Los ViewModels de los módulos 1 a 4 usan `init { viewModelScope.launch { repo.x().fold(...) } }` sin `try/catch`. Si un repositorio lanza una excepción, el estado se queda en `Loading` y la app se cae. Se corrige en la Fase 0 (patrón de estado) y es obligatorio antes de usar Room, porque Room sí puede lanzar excepciones.
- `RecyclerView` no está declarado en `build.gradle.kts` ni en `libs.versions.toml`. Llega de forma transitiva (`recyclerview:1.1.0` vía `material:1.10.0`). Reportar antes de declararlo. `ListAdapter` y `DiffUtil` vienen en esa versión.
- KSP con el Kotlin integrado de AGP 9: en la tarea 45 solo se comprobó que la tarea `kspDebugKotlin` corre sin clases de Room. La primera `@Entity` (Fase 0) confirma que genera código.
- Git muestra avisos de "LF will be replaced by CRLF". Son normales en Windows y no indican error.

## Preferencias del usuario
- Responder en español.
- Verificaciones en tablas con columnas: punto, estado (OK / FALLA), evidencia (archivo y línea).
- Por cada cambio: escribir la tarea en `tareas/` y realizarla de inmediato; se pueden proponer mejoras que respeten estas reglas.
- Compilar y verificar en pasos separados.
- Commit solo cuando se pida; push solo con indicación explícita.
- Mantener cada cambio dentro de su módulo. Si un cambio afecta a otro módulo, reportarlo.
