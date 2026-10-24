# CLAUDE.md: Garden Studio

## Prioridad de reglas
Si dos reglas chocan, gana la de número menor:
1. App con XML para el diseño; la vista solo se enlaza con DataBinding. La lógica nunca va en el XML.
2. Objetivo a corto plazo: lógica v1 en memoria (sin persistencia), módulo por módulo, en el orden de "Etapa actual".
3. `app/src/main/Proyecto_Jardineria_Referencia.md` (dominio: roles, módulos, reglas UML).
4. Este archivo.

## Proyecto
- **Nombre oficial de la app: Garden Studio** (tarea 48). Logo oficial en `res/drawable/logo.jpg` (`@drawable/logo`): icono de la app, Login e imagen provisional de las plantas. El repositorio, la carpeta, `rootProject.name`, el paquete `com.example.triplejardines7`, el `applicationId` y el tema (`Theme.TripleJardines7`) conservan el nombre anterior.
- App Android en Kotlin para la gestión de jardinería y viveros. La app final es para los 4 roles: Administrador, Jardinero, Vendedor y Cliente. El rol determina qué módulos ve cada usuario.
- Raíz del repo: la carpeta que contiene `gradlew` (se llama `TripleJardines7`). Código en `app/src/main`. Rama: `main`.
- Stack: Kotlin (integrado en AGP, 2.2.10), minSdk 28, targetSdk 36, AGP 9.2.1, DataBinding estricto (`dataBinding = true`), Navigation Component (un solo NavHostFragment en MainActivity), Material 1.10.0, Fragment KTX, Navigation KTX, LiveData/ViewModel. **Room 2.8.4 con KSP 2.3.9** (tarea 45) ya está en Gradle, sin uso hasta la versión 2 (persistente).
- Compilar: `./gradlew :app:assembleDebug` desde la raíz del repo.
- Esquemas de Room (versión 2): se exportan a `app/schemas/` (argumento de KSP `room.schemaLocation`). Se versionan en git.

## Arquitectura: MVVM (3 capas)

| Capa | Contenido |
|---|---|
| Vista | Layouts XML en `res/layout` (estructura y enlaces `@{...}`) y Fragments en `ui/<modulo>/` |
| VistaModelo | ViewModels en `ui/<modulo>/` (estado en LiveData y lógica de presentación) |
| Modelo | Entidades puras y reglas de negocio en `domain/`; persistencia en `data/` |

- Dependencia: Vista → VistaModelo → Modelo. La Vista nunca accede a `data/` directamente.
- `ui/AppModule.kt` es el único lugar que instancia repositorios (y, en la versión 2, la base de datos).
- Almacenamiento v1: **en memoria** (tarea 46). Los datos duran mientras la app está abierta y se pierden al cerrarla. Sin servidor ni base de datos. La versión 2 los guarda con Room.

### Del UML al código
| UML (referencia) | Código |
|---|---|
| `UI_X` | `XFragment.kt` + `fragment_x.xml` en `ui/<modulo>/` |
| `MainMenu` | `MenuFragment.kt` + `fragment_menu.xml` en `ui/menu/` (un `navegarModuloX()` por tarjeta) |
| Entidad `X` (lógica) | `domain/X.kt`: `data class` sin dependencias de Android ni de Room |
| `GestorX` | `data/repository/XRepository.kt` (interfaz) + `InMemoryXRepository.kt` (v1) / `RoomXRepository.kt` (v2). Las reglas de negocio que tocan varias listas o tablas van en el repositorio, en una sola operación |
| `TablaX` | v1: la lista en memoria dentro de `InMemoryXRepository`. v2: `data/local/entity/XEntity.kt` (`@Entity`) + `data/local/dao/XDao.kt` (`@Dao`) |
| `ConexionBD` | v2: `data/local/AppDatabase.kt` (`@Database`, una sola instancia) |

## Etapa actual: lógica v1 en memoria (cerrada, tarea 64)
Se conecta la lógica módulo por módulo sobre las maquetas de la etapa de diseño v1 (etiqueta `diseno-v1`, tareas 01 a 44). **El diseño v1 no es el final**: se afina después. Orden:

| Fase | Pasos |
|---|---|
| 0. Base | Reglas (tareas 45 y 46); menú principal funcional y borrado de los accesos temporales del Dashboard (tarea 47); patrón de estado con `try/catch` en los módulos 1 a 4; `Persona`, `Correo`, `Telefono` y `Nombres` |
| 1. Datos maestros | Módulo 3 Clientes, módulo 4 Jardines, módulo 5 Catálogo, módulo 6 Inventario |
| 2. Operación | Módulo 7 Agenda, módulo 8 Registro de visitas, módulo 9 Pedidos, módulo 10 Pagos y Contratos |
| 3. Derivados | Módulo 11 Valoración, módulo 12 Portafolio, módulo 13 Reportes, módulo 2 Dashboard |
| 4. Usuarios y roles | Módulo 1: usuarios en memoria, roles, contraseña con hash, sesión y menú por rol (qué tarjetas ve cada rol y su pantalla de inicio). Hasta aquí el Login se queda como está |
| 5. Cierre | Limpieza final de TEMPORAL-DISEÑO |

Después de la versión 1: **versión 2** con persistencia en Room (ver "Reglas de Room") y el diseño final.

Al conectar un módulo, en su tarea:
1. Entidades en `domain/` y repositorio `InMemoryXRepository` con datos de ejemplo; se borra su repositorio temporal (`TemporaryX`) y se cambia `AppModule`.
2. ViewModel con estado (`Loading`, `Success`, `Empty`, `Error`) y sus propiedades reales.
3. Layouts: los `tools:` de datos se cambian por `@{viewModel.x}`; los `tools:` de vista previa (`tools:listitem`, `tools:context`) se quedan.
4. Adaptadores de las listas y navegación definitiva (`@{() -> viewModel.onX()}`, `Event`, el Fragment navega).
5. Se borran los accesos TEMPORAL-DISEÑO de ese módulo que ya tengan reemplazo definitivo, y se tachan de "Pendientes de borrado".

### Reglas de datos (v1)
- **Una sola instancia:** cada `InMemoryXRepository` se crea una vez en `AppModule` (`by lazy` o `object`), para que todas las pantallas vean y cambien los mismos datos.
- **Misma interfaz que tendrá Room:** funciones `suspend` que devuelven `Result`. Así, en la versión 2 solo cambia `AppModule`. Si una pantalla debe actualizarse sola, el repositorio expone `StateFlow`.
- **Hilos:** los ViewModels llaman al repositorio en `viewModelScope`. Las listas en memoria se protegen con `Mutex` si dos operaciones pueden cambiarlas a la vez.
- **Errores:** el ViewModel envuelve cada llamada con `try/catch` (o `runCatching`) y pasa a `Error`; nunca se queda en `Loading`.
- **Operaciones de varias listas:** por ejemplo, registrar una visita descuenta inventario y guarda el movimiento. Van en una sola función del repositorio, que valida todo antes de cambiar algo.
- **Ids:** `Long` generados por el repositorio (contador), como los generará Room.
- **Dinero:** se guarda en centavos (`Long`). Se formatea solo al mostrarlo. `domain/Dinero.kt` (tarea 53): `leerPesos(texto)` para los formularios y `formatear(centavos)` para mostrar (`$1,234.50`).
- **Fechas y horas:** `java.time` en `domain/` (`LocalDate`, `LocalTime`, `LocalDateTime`).
- **Estados y tipos fijos:** `enum class` en `domain/`.
- **Contraseñas:** nunca en texto plano. Se guarda un hash con sal (`MessageDigest`, SHA-256).
- **Fotos:** se guarda la ruta o URI del archivo en el teléfono, no la imagen.
- **Datos de ejemplo:** se cargan al crear el repositorio. Llevan la marca `// DATOS-EJEMPLO: borrar antes de publicar` y se localizan con `grep "DATOS-EJEMPLO"`.

### Reglas de Room (versión 2)
- DAOs con funciones `suspend` (o `Flow`); nada de Room en el hilo principal.
- Transacciones con `@Transaction` o `withTransaction` para las operaciones de varias tablas.
- Fechas con `@TypeConverter` en `data/local/`; enums guardados como `String`; contraseña en `UsuarioEntity`.
- Las `XEntity` no salen de `data/`. Se convierten con `toDomain()` y `toEntity()` en el mismo archivo de la entidad.
- Mientras no haya una versión publicada, cada cambio de esquema sube la versión de `AppDatabase` y se usa `fallbackToDestructiveMigration()`. Al publicar, se cambia por migraciones.
- Datos de ejemplo con `RoomDatabase.Callback`.

### Accesos temporales
- Los accesos TEMPORAL-DISEÑO siguen existiendo hasta que su módulo tenga navegación definitiva. No se crean accesos temporales nuevos sin registrarlos en "Pendientes de borrado".
- Marca: comentario `TEMPORAL-DISEÑO: borrar en etapa lógica` en XML y Kotlin, strings con prefijo `dev_`, acciones `action_dev_...`, IDs `btnDevX`. Se localizan con `grep "TEMPORAL-DISEÑO"` y `grep dev_`.

## Patrón de código
- Layouts: solo estructura y enlaces `@{...}` hacia `viewModel`, declarado en `<data>`. Sin lógica de negocio ni cálculos o consultas en el XML. La visibilidad se enlaza con `@{viewModel.x ? View.VISIBLE : View.GONE}`.
- Nombres: `<Nombre>Fragment.kt` y `<Nombre>ViewModel.kt` en `ui/<modulo>/`; layout `fragment_<nombre>.xml` (snake_case); IDs con prefijo por tipo (`tvX`, `btnX`, `etX`, `tilX`, `rvX`, `progressX`, `cardX`, `ivX`, `rgX`, `rbX`, `cbX`, `ratingX`).
- Textos visibles en `res/values/strings.xml`, nunca hardcodeados. Colores en `res/values/colors.xml`, referenciados desde el tema.
- ViewModel: extiende `ViewModel`, sin imports de `android.*`, sin Context, sin navegación. `_state` privado arranca en `Loading`, `state` público de solo lectura. `Failure` pasa a `Error`. Recibe sus dependencias por constructor. Cada llamada al repositorio pasa por `llamadaSegura { repository.x() }` (`ui/LlamadaSegura.kt`, tarea 49): convierte una excepción en `Result.failure` y deja pasar la cancelación. La carga va en una función pública `cargar()`, llamada desde `init`. Las listas usan `Empty` cuando llegan vacías (no `Success` con lista vacía). Si el repositorio devuelve un `Flow` (listas que se actualizan solas, como Clientes), el ViewModel lo recolecta en `cargar()` con `.catch { Error }` en lugar de `llamadaSegura`.
- Formularios: campos con enlace de doble vía (`@={viewModel.x}`); la validación vive en `domain/` y devuelve errores por campo (ejemplo: `DatosCliente.validar()`); el Fragment escribe el texto del error en cada `TextInputLayout`. Excepción: las pantallas que no cargan datos al abrir (Login, formularios de alta) arrancan en `Idle`.
- Fragment: `private object Factory : ViewModelProvider.Factory` anidada al final, con `require(modelClass.isAssignableFrom(...))`. Se usa con `by viewModels { Factory }` (sin constructor: `by viewModels()`). Asigna `binding.viewModel` y `binding.lifecycleOwner = viewLifecycleOwner`. En `onDestroyView` libera `_binding` (y `rvX.adapter = null` si hay RecyclerView).
- Adaptadores: clase privada dentro del Fragment, con `ListAdapter` y `DiffUtil` para las listas nuevas. Las filas se llenan en el `ViewHolder`.
- Repositorios: interfaz en `data/repository/`; implementación `InMemoryXRepository` en v1 (`RoomXRepository` en v2). Solo `ui/AppModule.kt` los instancia (`provideXRepository()`), una sola vez cada uno. Los repositorios temporales (`TemporaryX`, comentario `// TEMPORAL: reemplazar por repositorio con Room`) se borran al conectar su módulo.
- Eventos de un solo uso (navegación, mensajes): clase `Event` en `ui/Event.kt`, observada en el Fragment, no en el XML.
- Texto de error y fotos: el Fragment los escribe en la vista desde `state`. No hay `BindingAdapter` aprobado; si hace falta uno, se pide aprobación en la tarea.
- Fotos (tarea 53): se eligen con el selector de fotos de Android (`PickVisualMedia`, sin permisos) y se guarda su URI. Se muestran con `ImageView.mostrarFoto(uri, scope)` de `ui/Fotos.kt`, que reduce la foto con `ImageDecoder` fuera del hilo principal; sin foto se ve el logo. Textos de enums (como la temporada): funciones `textoRes()` en `ui/<modulo>/`.
- Menús desplegables (tarea 54): `ExposedDropdownMenu` con `MaterialAutoCompleteTextView`; el Fragment pone las opciones con `setSimpleItems`, avisa al ViewModel con `setOnItemClickListener` y vuelve a escribir el texto elegido desde el ViewModel (`setText(texto, false)`). Ventanas sobre una lista: `BottomSheetDialogFragment` como destino `<dialog>` del grafo, con su propio ViewModel (ejemplo: `MovimientoInsumoFragment`).
- Fecha y hora (tarea 55): `MaterialDatePicker` y `MaterialTimePicker` (vienen en Material). El ViewModel pide el selector con un `Event` que lleva el valor actual (envuelto en una clase, porque `Event` no distingue un contenido `null`); el Fragment lo muestra con `childFragmentManager` y un tag, y en `onViewCreated` le vuelve a poner su respuesta si la pantalla giró con el selector abierto. El selector de fecha trabaja en milisegundos UTC: se convierte con `ZoneOffset.UTC`. Textos de fecha y hora en `ui/visita/VisitaTexto.kt`.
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
- Módulos (13): 1 Login y Roles, 2 Dashboard, 3 Clientes, 4 Jardines, 5 Catálogo de Plantas, 6 Inventario, 7 Agenda de Visitas, 8 Registro de Visitas, 9 Pedidos, 10 Pagos y Contratos, 11 Valoración de Jardineros, 12 Portafolio, 13 Reportes. Todos tienen sus pantallas en maqueta (diseño v1). Los módulos 3 (Clientes), 4 (Jardines), 5 (Catálogo), 6 (Inventario), 7 (Agenda), 8 (Registro de visitas), 9 (Pedidos), 10 (Pagos y Contratos), 11 (Valoración), 12 (Portafolio), 13 (Reportes) y 2 (Dashboard) tienen lógica en memoria (tareas 51 a 62), y el módulo 1 (Login y Roles), desde la tarea 63. Ya no queda ningún repositorio temporal.
- Persona (base compartida): `Cliente` y `Usuario` heredan de `Persona`. `Persona` usa clases aparte: `Correo`, `Telefono` y `Nombres` (varios correos y teléfonos por persona).
- Reglas UML (Parte 3 del archivo): aplican a los diagramas, no al código Kotlin.

## Decisiones tomadas
- **Almacenamiento v1:** en memoria, no persistente (23/10/2026, tarea 46; antes era Room). Sin servidor. **Room queda para la versión 2.**
- **Diseño v1 no es el final** (23/10/2026): las pantallas funcionan, pero el diseño se afina después de la lógica v1.
- ~~**Login sin cambios** (23/10/2026) hasta la fase 4 (usuarios y roles): sigue el repositorio temporal que acepta cualquier usuario. Mientras tanto, el menú principal muestra todas las tarjetas.~~ Reemplazado en la tarea 63.
- **Usuarios y roles** (23/10/2026, tarea 63; una sola tarea por decisión de la usuaria; lo demás, por recomendación y cambiable):
  - **Usuario:** es una `Persona` con nombre de usuario (3 a 20 minúsculas, números, punto o guion bajo; sin repetir), contraseña con SHA-256 de sal + contraseña (sal de 16 bytes por usuario, mínimo 6 caracteres), rol, `clienteId` (solo rol Cliente) y zona (solo Jardinero).
  - **Sesión:** en memoria, `AuthRepository.observarSesion()` (`StateFlow`); se pierde al cerrar la app.
  - **Tarjetas por rol** (`destinosMenu()` en `ui/menu/MenuViewModel.kt`): Administrador todas menos "Perfil del cliente", más "Usuarios"; Jardinero Agenda, Registro de visitas, Inventario y Catálogo (en la Agenda solo sus visitas); Vendedor Resumen del día, Clientes, Catálogo, Pedidos, Pagos y Contratos; Cliente Perfil, Catálogo y Portafolio.
  - **Pantalla de inicio:** el menú; el Cliente entra a su perfil. "Cerrar sesión" o la falta de sesión regresan al Login y borran la pila.
  - **Jardineros:** son los usuarios con rol Jardinero (`UsuarioJardineroRepository`), con los ids 1 a 4.
  - **Usuario en los registros:** los movimientos de inventario y las calificaciones guardan el usuario con sesión.
  - **Destacar en el Portafolio:** solo el Administrador.
  - **Alta de usuarios:** solo el Administrador; sin editar ni desactivar usuarios.
- **Nombre y logo oficiales** (23/10/2026, tarea 48): la app se llama Garden Studio y usa el logo de `res/drawable/logo.jpg`. Solo cambian los textos visibles y el icono; los nombres internos se quedan.
- **Alta de cliente** (23/10/2026, tarea 51): obligatorios nombre, apellido paterno, un teléfono (10 dígitos) y la dirección; el resto es opcional. `tipoPersona` vale `CLIENTE` o `USUARIO`.
- **Datos del jardín** (23/10/2026, tarea 52): nombre, dirección y zona (obligatorios), superficie en m² y descripción (opcionales). **La zona es dato del jardín**, como texto libre; la Agenda filtrará por la zona del jardín. Un jardín solo se guarda si su cliente existe.
- **Catálogo** (23/10/2026, tarea 53): temporada = primavera, verano, otoño, invierno o todo el año. Obligatorios: nombre y precio. La disponibilidad se calcula con el inventario (tarea 54). La foto se elige de la galería.
- **Inventario** (23/10/2026, tarea 54): tipos fijos (planta, maceta, tierra, herramienta, fertilizante, otro) y unidad por insumo (pieza, kg, litro, bulto), con cantidades enteras. Movimientos: entrada (compra), ajuste (se escribe la existencia contada y se guarda la diferencia) y consumo (lo generará el módulo 8); la existencia inicial cuenta como entrada. "Sin usuario" hasta la fase 4. Stock bajo: existencia menor que el mínimo. Un insumo de tipo planta se liga a una planta del catálogo: "Disponible" con existencia mayor que 0, "Agotada" con 0 o sin insumo ligado (si hay varios, se suman).
- **Agenda** (23/10/2026, tarea 55): estados de visita Programada, Realizada y Cancelada (la Agenda programa y cancela; el módulo 8 marca Realizada). Jardineros: lista de ejemplo en memoria (`Jardinero`: id, nombre y una zona) hasta la fase 4, en la que pasan a ser usuarios con rol Jardinero con el mismo id. Al reasignar se proponen los jardineros de la zona del jardín; si no hay otros, todos. La Agenda muestra todas las visitas programadas por fecha y hora, con filtro por zona; las atrasadas (sin registrar) salen marcadas (cambio de la tarea 56; en la 55 solo se veían de hoy en adelante). Un jardinero no puede tener dos visitas programadas a la misma fecha y hora (sin duración). No se programan visitas en fechas u horas pasadas.
- **Registro de visitas** (23/10/2026, tarea 56): tipos de servicio fijos en el código (Poda, Riego, Fertilización, Mantenimiento general y Plantación), cada uno con su checklist fijo (`Actividad` en `domain/RegistroVisita.kt`); un tipo por visita. Obligatorios: el tipo y al menos una actividad. Se registran las visitas programadas de hoy o atrasadas, desde el botón "Registrar" de la Agenda; la tarjeta "Registro de visitas" del menú abre la Agenda con solo esas visitas (`soloPorRegistrar`). Fotos de antes y después solo de la galería y opcionales. Los insumos usados se descuentan al finalizar (todo o nada) y quedan como Consumo con su visita; la visita pasa a Realizada. El registro no guarda usuario hasta la fase 4 (se usa el jardinero de la visita).
- **Pedidos** (23/10/2026, tarea 57): estados Pendiente → Despachado → Entregado, en ese orden; Cancelado solo desde Pendiente. Al despachar se descuentan las plantas de sus insumos ligados, en orden de id, hasta cubrir la cantidad; si entre todos no alcanza, no se despacha y no cambia nada (`PlantaInsuficienteException`). Cada descuento queda en el inventario como Venta con el pedido. Se puede pedir una planta agotada o más de su existencia: al crear solo se avisa. El precio de cada línea se congela con el del catálogo al crear el pedido. Obligatorios: cliente y al menos una planta.
- **Pagos y Contratos** (23/10/2026, tarea 58): **cargos con estado**: cada mensualidad, compra de plantas o servicio adicional es un `Pago` (cargo) con fecha límite; está Pendiente, Vencido (pasó la fecha sin pagar) o Pagado, calculado con la fecha. "Registrar pago" liquida un cargo completo (sin pagos parciales); un servicio adicional se registra como cargo ya pagado. Adeudo = cargos exigibles sin pagar. **Mensualidades automáticas** al crear un contrato: una por mes de la vigencia, con fecha límite el mismo día del mes en que empieza; las de meses futuros no se muestran ni cuentan en el adeudo (compras y servicios adicionales siempre). **Pedido despachado** → cargo "Compra de plantas" por el total, a 7 días. **Contrato**: cliente, jardín (del mismo cliente), tipo de servicio, visitas al mes (1 a 31), vigencia y mensualidad; estado por fechas: Vigente, Por vencer (30 días o menos para el fin) o Vencido; uno que empieza en el futuro cuenta como Vigente.
- **Valoración** (23/10/2026, tarea 59): solo se califican visitas Realizadas y sin calificación; una por visita (1 a 5 estrellas y comentario opcional), sin editar ni límite de tiempo. La calificación guarda el jardinero de la visita. Sin usuarios (hasta la fase 4) se captura por dos caminos: al finalizar el registro de visita se abre "Calificar servicio" (se puede omitir) y el Ranking tiene "Por calificar" con las visitas realizadas sin calificación. Ranking: mayor promedio primero; si empatan, más calificaciones y luego nombre; los jardineros sin calificaciones van al final sin posición.
- **Portafolio** (23/10/2026, tarea 60): un trabajo es un registro de visita con al menos una foto; si falta una se ve el logo. El destacado es dato del portafolio (`InMemoryPortafolioRepository` guarda los ids de los registros destacados) y se cambia con un botón en cada trabajo del portafolio general; los destacados salen primero y hay filtro "Solo destacados". La vista del cliente ("Mi jardín") se abre con "Ver portafolio" del detalle del cliente hasta la fase 4; muestra los trabajos de un jardín por fecha, sin botón de destacar. Sin datos de ejemplo con fotos (son URIs del teléfono).
- **Reportes** (23/10/2026, tarea 61): periodos de calendario Hoy, Esta semana (lunes a domingo), Este mes (al abrir) y Este año. Visitas realizadas = registros de visita del periodo; jardines atendidos y jardineros activos = distintos de esos registros; ingresos = cargos pagados con fecha de pago en el periodo; insumos consumidos = insumos distintos con algún Consumo en el periodo (las ventas de pedidos no cuentan); servicios pendientes = visitas Programadas con fecha en el periodo. `ReporteRepository` no guarda datos: combina los `Flow` de los otros repositorios.
- **Dashboard** (23/10/2026, tarea 62): resumen de hoy que se actualiza solo. Visitas de hoy = programadas con fecha de hoy; jardines pendientes = jardines distintos con visitas atrasadas; pagos vencidos = cargos con estado Vencido; insumos bajos = `stockBajo`; servicios próximos = programadas de mañana a dentro de 7 días; actividades pendientes = pedidos Pendientes + visitas realizadas sin calificar. Accesos directos: Agenda (visitas de hoy y próximos), "Visitas por registrar" (jardines pendientes), Pagos, Inventario y Pedidos (actividades). `DashboardRepository` no guarda datos: combina los `Flow` de los otros repositorios.
- **Cliente y Usuario son registros distintos** (23/10/2026): una `Persona` es `Cliente` o `Usuario`, nunca las dos. Para que un cliente entre a la app se usa una **cuenta ligada**: un `Usuario` con rol Cliente guarda el `clienteId` del `Cliente` al que representa. Los usuarios de los otros roles no tienen `clienteId`.
- **Orden de la etapa lógica:** el de la tabla de "Etapa actual" (23/10/2026).

## Pendientes de borrado (al conectar cada módulo)
- ~~Dashboard a Clientes: `action_dev_dashboard_to_cliente`, `btnDevClientes`, `dev_btn_clientes` y su listener en `DashboardFragment`. Decidido como temporal (antes sin marca).~~ Borrado en la tarea 47 (lo reemplaza el menú principal).
- ~~Clientes a Alta de cliente: `action_dev_cliente_to_cliente_form`, `btnDevNuevoCliente`, `dev_btn_nuevo_cliente` y su listener en `ClienteFragment`.~~ Borrado en la tarea 51 (botón `btnNuevoCliente` y clic en la fila).
- ~~Jardines a Alta de jardín: `action_dev_jardin_to_jardin_form`, `btnDevNuevoJardin`, `dev_btn_nuevo_jardin` y su listener en `JardinFragment`.~~ Borrado en la tarea 52 (botón `btnNuevoJardin` y clic en la fila).
- ~~Dashboard a Catálogo: `action_dev_dashboard_to_planta`, `btnDevCatalogo`, `dev_btn_catalogo` y su listener en `DashboardFragment`.~~ Borrado en la tarea 47 (lo reemplaza el menú principal).
- ~~Dashboard a Inventario: `action_dev_dashboard_to_insumo`, `btnDevInventario`, `dev_btn_inventario` y su listener en `DashboardFragment`.~~ Borrado en la tarea 47 (lo reemplaza el menú principal).
- ~~Dashboard a Agenda: `action_dev_dashboard_to_visita`, `btnDevAgenda`, `dev_btn_agenda` y su listener en `DashboardFragment`.~~ Borrado en la tarea 47 (lo reemplaza el menú principal).
- ~~Agenda a Alta de visita: `action_dev_visita_to_visita_form`, `btnDevNuevaVisita`, `dev_btn_nueva_visita` y su listener en `VisitaFragment`.~~ Borrado en la tarea 55 (botón `btnNuevaVisita` y botones de cada fila).
- ~~Agenda a Registro de visita: `action_dev_visita_to_registro_visita`, `btnDevRegistrarVisita`, `dev_btn_registrar_visita` y su listener en `VisitaFragment`.~~ Borrado en la tarea 47 (lo reemplaza el menú principal).
- ~~Dashboard a Pedidos: `action_dev_dashboard_to_pedido`, `btnDevPedidos`, `dev_btn_pedidos` y su listener en `DashboardFragment`.~~ Borrado en la tarea 47 (lo reemplaza el menú principal).
- ~~Pedidos a Alta de pedido: `action_dev_pedido_to_pedido_form`, `btnDevNuevoPedido`, `dev_btn_nuevo_pedido` y su listener en `PedidoFragment`.~~ Borrado en la tarea 57 (botón `btnNuevoPedido` y clic en la fila).
- ~~Dashboard a Pagos: `action_dev_dashboard_to_pago`, `btnDevPagos`, `dev_btn_pagos` y su listener en `DashboardFragment`.~~ Borrado en la tarea 47 (lo reemplaza el menú principal).
- ~~Pagos a Contratos: `action_dev_pago_to_contrato`, `btnDevContratos`, `dev_btn_contratos` y su listener en `PagoFragment`.~~ Borrado en la tarea 47 (lo reemplaza el menú principal).
- ~~Dashboard a Ranking: `action_dev_dashboard_to_calificacion`, `btnDevRanking`, `dev_btn_ranking` y su listener en `DashboardFragment`.~~ Borrado en la tarea 47 (lo reemplaza el menú principal).
- ~~Dashboard a Portafolio: `action_dev_dashboard_to_portafolio`, `btnDevPortafolio`, `dev_btn_portafolio` y su listener en `DashboardFragment`.~~ Borrado en la tarea 47 (lo reemplaza el menú principal).
- ~~Dashboard a Reportes: `action_dev_dashboard_to_reporte`, `btnDevReportes`, `dev_btn_reportes` y su listener en `DashboardFragment`.~~ Borrado en la tarea 47 (lo reemplaza el menú principal).
- ~~Ranking a Calificar visita: `action_dev_calificacion_to_calificar_visita`, `btnDevCalificarVisita`, `dev_btn_calificar_visita` y su listener en `CalificacionFragment`.~~ Borrado en la tarea 59 (botón `btnPorCalificar` y cierre del registro de visita).
- ~~Inventario a Historial: `action_dev_insumo_to_historial_insumo`, `btnDevHistorial`, `dev_btn_historial_insumo` y su listener en `InsumoFragment`.~~ Borrado en la tarea 54 (botones `btnHistorial` y `btnNuevoInsumo`).
- ~~Contratos a Alta de contrato: `action_dev_contrato_to_contrato_form`, `btnDevNuevoContrato`, `dev_btn_nuevo_contrato` y su listener en `ContratoFragment`.~~ Borrado en la tarea 58 (botón `btnNuevoContrato`).
- ~~Pedidos a Detalle de pedido: `action_dev_pedido_to_pedido_detalle`, `btnDevDetallePedido`, `dev_btn_detalle_pedido` y su listener en `PedidoFragment`.~~ Borrado en la tarea 57 (botón `btnNuevoPedido` y clic en la fila).
- ~~Portafolio a Vista del cliente: `action_dev_portafolio_to_portafolio_cliente`, `btnDevPortafolioCliente`, `dev_btn_portafolio_cliente` y su listener en `PortafolioFragment`.~~ Borrado en la tarea 60 (botón `btnVerPortafolio` del detalle del cliente). **Era el último:** `grep "TEMPORAL-DISEÑO"` ya no encuentra nada en `java/` ni en `res/`.
- ~~Dashboard a Menú: `action_dev_dashboard_to_menu`, `btnDevMenu`, `dev_btn_menu` y su listener en `DashboardFragment`.~~ Borrado en la tarea 47 (lo reemplaza el menú principal).
- ~~Clientes a Detalle del cliente: `action_dev_cliente_to_cliente_detalle`, `btnDevDetalleCliente`, `dev_btn_detalle_cliente` y su listener en `ClienteFragment`.~~ Borrado en la tarea 51 (botón `btnNuevoCliente` y clic en la fila).
- ~~Pagos a Estado de cuenta: `action_dev_pago_to_estado_cuenta`, `btnDevEstadoCuenta`, `dev_btn_estado_cuenta` y su listener en `PagoFragment`.~~ Borrado en la tarea 58 (clic en un cargo o un contrato y `btnVerEstadoCuenta` del detalle del cliente).
- ~~Pagos a Alta de pago: `action_dev_pago_to_pago_form`, `btnDevNuevoPago`, `dev_btn_nuevo_pago` y su listener en `PagoFragment`.~~ Borrado en la tarea 58 (botón `btnNuevoPago` y `btnRegistrarPago` del estado de cuenta).
- ~~Jardines a Detalle del jardín: `action_dev_jardin_to_jardin_detalle`, `btnDevDetalleJardin`, `dev_btn_detalle_jardin` y su listener en `JardinFragment`.~~ Borrado en la tarea 52 (botón `btnNuevoJardin` y clic en la fila).
- ~~Catálogo a Detalle de planta: `action_dev_planta_to_planta_detalle`, `btnDevDetallePlanta`, `dev_btn_detalle_planta` y su listener en `PlantaFragment`.~~ Borrado en la tarea 53 (botón `btnNuevaPlanta` y clic en la fila).
- ~~Catálogo a Alta de planta: `action_dev_planta_to_planta_form`, `btnDevNuevaPlanta`, `dev_btn_nueva_planta` y su listener en `PlantaFragment`.~~ Borrado en la tarea 53 (botón `btnNuevaPlanta` y clic en la fila).
- ~~Inventario a Alta de insumo: `action_dev_insumo_to_insumo_form`, `btnDevNuevoInsumo`, `dev_btn_nuevo_insumo` y su listener en `InsumoFragment`.~~ Borrado en la tarea 54 (botones `btnHistorial` y `btnNuevoInsumo`).
- ~~Ranking a Historial del jardinero: `action_dev_calificacion_to_historial_jardinero`, `btnDevHistorialJardinero`, `dev_btn_historial_jardinero` y su listener en `CalificacionFragment`.~~ Borrado en la tarea 59 (clic en una fila del ranking).
- ~~Agenda a Reasignar visita: `action_dev_visita_to_reasignar_visita`, `btnDevReasignarVisita`, `dev_btn_reasignar_visita` y su listener en `VisitaFragment`.~~ Borrado en la tarea 55 (botón `btnNuevaVisita` y botones de cada fila).
- ~~Dashboard a Perfil del cliente: `action_dev_dashboard_to_perfil_cliente`, `btnDevPerfilCliente`, `dev_btn_perfil_cliente` y su listener en `DashboardFragment`.~~ Borrado en la tarea 47 (lo reemplaza el menú principal).

## Estado del proyecto (23/10/2026)

**Etapa de diseño v1 cerrada el 23/10/2026** (etiqueta git `diseno-v1`, tareas 01 a 44). **Etapa lógica v1 iniciada el 23/10/2026** (tarea 45: reglas y Room; tarea 46: la v1 pasa a memoria y Room queda para la v2) y **cerrada el 23/10/2026** (tarea 64), con las decisiones abiertas por confirmar. Siguiente: probar en el emulador y la **versión 2** (Room y diseño final).

### Etapa lógica v1
| Fase | Tareas | Estado |
|---|---|---|
| 0. Base | 45 a 50 | **Terminada.** Reglas de la etapa lógica y Room 2.8.4 con KSP 2.3.9 en Gradle (tarea 45). Lógica v1 en memoria (tarea 46). Menú principal funcional después del Login y accesos temporales del Dashboard borrados (tarea 47). Nombre y logo oficiales, Garden Studio (tarea 48). Patrón de estado con `llamadaSegura`, `cargar()` y `Empty` en los módulos 1 a 4 (tarea 49). `Persona`, `Nombres`, `Correo` y `Telefono` en `domain/` (tarea 50). |
| 1. Datos maestros | 51 a 54 | **Terminada.** **Módulo 3, Clientes, conectado** (tarea 51): `Cliente` implementa `Persona`; `InMemoryClienteRepository` con `Flow`; lista, alta con validaciones y detalle con datos reales; clic en un cliente abre su detalle y de ahí sus jardines. **Módulo 4, Jardines, conectado** (tarea 52): `Jardin` con zona, superficie y descripción; `InMemoryJardinRepository` con `Flow` (revisa que el cliente exista); lista por cliente, alta con validaciones y detalle con el nombre del cliente. **Módulo 5, Catálogo, conectado** (tarea 53): `Planta` con precio en centavos y temporada; `InMemoryPlantaRepository` con `Flow`; lista con foto, alta con foto de la galería y detalle con guía de cuidado. **Módulo 6, Inventario, conectado** (tarea 54): `Insumo` y `MovimientoInsumo`; `InMemoryInsumoRepository` con `Flow` (revisa que la planta exista; cada movimiento cambia la existencia y queda en el historial en una sola operación); lista con stock bajo, ventana para registrar entrada o ajuste, alta con tipo, unidad y planta, e historial con filtro por tipo. La disponibilidad de las plantas del catálogo sale del inventario. Siguiente: fase 2 (decidir antes estados, tipos de servicio y datos del contrato). |
| 2. Operación | 55 a 58 | **Terminada.** **Módulo 7, Agenda, conectado** (tarea 55): `Visita` con estados y `Jardinero` de ejemplo; `InMemoryVisitaRepository` con `Flow` (revisa jardín, jardinero, fecha pasada y horario ocupado); agenda de hoy en adelante con filtro por zona y cancelación; alta con selectores de fecha y hora; reasignación con jardineros de la zona; "Programar visita" desde el detalle del jardín. **Módulo 8, Registro de visitas, conectado** (tarea 56): `RegistroVisita` con tipo de servicio, checklist, insumos, observaciones y fotos; `InMemoryRegistroVisitaRepository` descuenta los insumos (`registrarConsumo`, todo o nada) y marca la visita como Realizada; la Agenda marca las atrasadas y tiene "Registrar"; historial de mantenimiento en el detalle del jardín; consumos con su visita en el historial del inventario. **Módulo 9, Pedidos, conectado** (tarea 57): `Pedido` con `DetallePedido` y estados; `InMemoryPedidoRepository` con `Flow` (revisa cliente y plantas; congela el precio; al despachar llama a `descontarPlantas`, todo o nada); lista con filtro por estado, alta con plantas, cantidades, aviso de existencia y total, detalle con avance de estado y cancelación con confirmación; ventas con su pedido en el historial del inventario. **Módulo 10, Pagos y Contratos, conectado** (tarea 58): `Pago` (cargo con estado) y `Contrato`; `InMemoryPagoRepository` y `InMemoryContratoRepository` con `Flow` (el alta de contrato genera sus mensualidades; el despacho de un pedido crea su cargo); lista de pagos con adeudo y filtro por tipo, alta de pago (liquidar un cargo o servicio adicional pagado), estado de cuenta del cliente, lista de contratos con filtro por estado y alta con jardín, servicio, visitas y vigencia; contratos activos y adeudo en el detalle del cliente. |
| 3. Derivados | 59 a 62 | **Terminada.** **Módulo 11, Valoración, conectado** (tarea 59): `Calificacion` y `rankingJardineros` en `domain/`; `InMemoryCalificacionRepository` con `Flow` (solo visitas realizadas y sin calificación; toma el jardinero de la visita); ranking con posición, promedio y estrellas; pantalla nueva "Visitas por calificar"; calificar servicio con estrellas, comentario y "Omitir"; historial del jardinero con resumen y calificaciones. Al finalizar el registro de una visita se abre "Calificar servicio". **Módulo 12, Portafolio, conectado** (tarea 60): `TrabajoPortafolio` y `armarPortafolio` en `domain/`; `InMemoryPortafolioRepository` con `Flow` (combina registros, visitas y destacados); portafolio general con fotos, filtros por jardín, servicio y solo destacados, y botón para destacar; "Mi jardín" con los trabajos de cada jardín del cliente, desde "Ver portafolio" del detalle del cliente. Borrado el último acceso TEMPORAL-DISEÑO. **Módulo 13, Reportes, conectado** (tarea 61): `PeriodoReporte`, `Reporte` y `calcularReporte` en `domain/`; `InMemoryReporteRepository` combina registros, visitas, pagos y movimientos; menú de periodo, rango de fechas y seis indicadores que se recalculan solos. **Módulo 2, Dashboard, conectado** (tarea 62): `ResumenDia` y `calcularResumenDia` en `domain/`; `InMemoryDashboardRepository` combina visitas, pagos, insumos, pedidos y calificaciones (se borró `TemporaryDashboardRepository`); seis indicadores de hoy con acceso directo a su módulo. Siguiente: fase 4 (decidir antes roles y menú). |
| 4. Usuarios y roles | 63 | **Terminada** (una sola tarea). `Usuario`, `Rol`, `Contrasena` y `DatosUsuario` en `domain/`. `InMemoryUsuarioRepository`, con usuarios de ejemplo de cada rol. `InMemoryAuthRepository`, con sesión. `UsuarioJardineroRepository` reemplaza a `InMemoryJardineroRepository`; se borró `TemporaryAuthRepository`. Login real con pantalla de inicio por rol, menú por rol con saludo y "Cerrar sesión", pantalla de Usuarios (lista y alta) y perfil del cliente con sus accesos (Mi jardín, Mis pedidos, Estado de cuenta, Historial, Calificar y Catálogo). Agenda filtrada para el jardinero, destacar solo para el Administrador y usuario en los movimientos y las calificaciones. Siguiente: fase 5 (revisión final). |
| 5. Cierre | 64 | **Terminada.** Sin marcas TEMPORAL-DISEÑO ni repositorios temporales. Lint: 0 errores, de 37 a 25 avisos. Se quitaron 8 colores y 2 textos sin uso; `contrato_servicio` pasó a plural ("1 visita al mes"); `toUri()` en `ui/Fotos.kt`; se corrigieron los comentarios que hablaban de la fase 4 como futura. Los 25 avisos que quedan son de configuración (versiones de dependencias, Gradle y `targetSdk`, ícono monocromo) o de diseño (alineación, pesos anidados, sobredibujo): se ven con la versión 2 y el diseño final. |

### Diseño v1 (maquetas)
| Módulo | Tareas | Estado |
|---|---|---|
| 1. Login | 01, 01b, 02, 03b, 04, 04b, 16 | Terminado y commiteado (8f49483, a0af597). El caso de credenciales inválidas ya se puede probar desde la tarea 63 (antes el repositorio temporal siempre devolvía éxito). Tarea 16 (quitar `id` sin prefijo de la raíz) en b629ac2. |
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
| Menú principal | 34, 47 | Maqueta en diseño (tarea 34): una tarjeta por módulo. Funcional desde la tarea 47: se abre después del Login y cada tarjeta navega a su módulo. Filtro por rol, saludo, "Usuarios" y "Cerrar sesión" desde la tarea 63. |
| 13. Reportes | 28 | Maqueta de reportes en diseño (tarea 28): filtro de periodo y seis indicadores, solo visuales. Sin lógica ni detalle por reporte. |

## Pendientes y decisiones abiertas
Decisiones que hay que tomar antes del paso indicado:

| Decisión | Antes de |
|---|---|
| **Confirmar los roles de la tarea 63:** la usuaria pidió una sola tarea y no eligió el menú por rol, la pantalla de inicio ni la pantalla de usuarios; se usaron las opciones recomendadas (ver "Usuarios y roles" en Decisiones tomadas) | Cerrar la v1 |
| **Permisos dentro de cada pantalla:** hoy solo se filtran el menú, la Agenda del jardinero y el botón de destacar. Por ejemplo, el Jardinero todavía puede programar, reasignar y cancelar visitas; el Cliente puede registrar pagos desde su estado de cuenta y dar de alta jardines o plantas; el Vendedor puede abrir cualquier cliente | Cerrar la v1 |

Notas para conectar módulos:
- **Jardines del cliente:** se abren con `btnVerJardines` del detalle del cliente. En la tarea 52 se quitó la lista `rvJardines` del detalle (estaba en maqueta y repetía esa pantalla).
- **Edición de clientes y jardines:** las tareas 51 y 52 solo hacen el alta. Editar datos (y agregar más correos y teléfonos al cliente) queda pendiente.
- **Accesos al estado de cuenta (resuelto en la tarea 58):** `btnVerEstadoCuenta` del detalle del cliente, el clic en un cargo de la lista de pagos y en un contrato abren el estado de cuenta con el id del cliente; `btnRegistrarPago` abre el alta de pago con el cliente elegido y el clic en un cargo sin pagar, con ese cargo. La tarjeta "Pagos vencidos" del Dashboard abre la lista de pagos (tarea 62).
- **Registrar una visita (resuelto en la tarea 56):** `InMemoryRegistroVisitaRepository` revisa la visita, descuenta los insumos (todo o nada) y luego la marca Realizada. Son tres listas en memoria con su propio `Mutex`: si la visita cambiara entre el descuento y el cambio de estado, el inventario quedaría descontado. En la versión 2 con Room va en una sola transacción (`withTransaction`).
- **Calificación (resuelto en la tarea 59):** al finalizar un registro, `RegistroVisitaFragment` abre "Calificar servicio" con `action_registro_visita_to_calificar_visita` (saca el registro de la pila). Las fotos del registro (`fotoAntesUri`, `fotoDespuesUri`) alimentan el Portafolio (módulo 12).
- **Perfil del cliente (resuelto en la tarea 63):** Mi jardín → `portafolioClienteFragment`; Mis pedidos → `pedidoFragment` con `clienteId`; Estado de cuenta; Historial → sus jardines (`jardinFragment`); Calificar → `porCalificarFragment` con `clienteId`; Catálogo. "Editar datos" (`btnEditarPerfil`) queda oculto hasta que exista la edición.
- **Desempeño de jardineros (pendiente, sin decidir):** la tarea 61 no lo incluye (no está entre los seis indicadores); si se pide un detalle por jardinero, puede usar `rankingJardineros`.
- **Jardineros (resuelto en la tarea 63):** `UsuarioJardineroRepository` da los usuarios con rol Jardinero; los ids 1 a 4 de los datos de ejemplo se conservan.
- **Ids de Persona:** clientes y usuarios tienen su propio contador en memoria (los dos empiezan en 1). En la versión 2 con Room, si `Persona` tiene una sola tabla, sus ids deben ser únicos entre los dos.
- **Dashboard (resuelto en la tarea 62):** "Visitas de hoy" cuenta las programadas con fecha de hoy e "Insumos bajos", los insumos con `stockBajo`. "Pagos vencidos" cuenta cargos y abre la lista de pagos (no el estado de cuenta de un cliente).
- **Historial de servicios del cliente:** la tarjeta del perfil (tarea 44) no tiene pantalla propia; puede usar el historial de mantenimiento de cada jardín (tarea 38) o una pantalla nueva.
- **Consumo de insumos (resuelto en la tarea 56):** `InsumoRepository.registrarConsumo(consumos, visitaId)`. Desde la tarea 63 cada movimiento guarda el usuario con sesión.
- **Descuento por pedido (resuelto en la tarea 57):** `InsumoRepository.descontarPlantas(plantas, pedidoId)`. Como en el registro de visitas, son dos listas con su propio `Mutex` (inventario y pedidos); en la versión 2 con Room va en una sola transacción.
- **Pago de un pedido (resuelto en la tarea 58):** al despachar, `InMemoryPedidoRepository` crea el cargo con `PagoRepository.agregarCargos`. Pedido, inventario y pagos tienen cada uno su `Mutex`; en la versión 2 con Room va en una sola transacción.
- **Reportes (resuelto en la tarea 61):** "ingresos" suma los cargos pagados (`fechaPago`) del periodo. El adeudo no es indicador del reporte.
- ~~**Prefijo de `rbPromedio`:** en `item_calificacion_jardinero.xml` (tarea 26) la RatingBar usa `rb`, que es el prefijo de RadioButton. Renombrar a `ratingPromedio` al conectar el módulo 11.~~ Renombrado en la tarea 59.

## Riesgos conocidos
- `RecyclerView` no está declarado en `build.gradle.kts` ni en `libs.versions.toml`. Llega de forma transitiva (`recyclerview:1.1.0` vía `material:1.10.0`). Reportar antes de declararlo. `ListAdapter` y `DiffUtil` vienen en esa versión.
- KSP con el Kotlin integrado de AGP 9: en la tarea 45 solo se comprobó que la tarea `kspDebugKotlin` corre sin clases de Room. La primera `@Entity` (versión 2) confirma que genera código.
- Git muestra avisos de "LF will be replaced by CRLF". Son normales en Windows y no indican error.

## Preferencias del usuario
- Responder en español.
- Verificaciones en tablas con columnas: punto, estado (OK / FALLA), evidencia (archivo y línea).
- Por cada cambio: escribir la tarea en `tareas/` y realizarla de inmediato; se pueden proponer mejoras que respeten estas reglas.
- Compilar y verificar en pasos separados.
- Commit solo cuando se pida; push solo con indicación explícita.
- Mantener cada cambio dentro de su módulo. Si un cambio afecta a otro módulo, reportarlo.
