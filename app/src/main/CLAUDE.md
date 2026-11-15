# CLAUDE.md: Garden Studio (rama `ligero`)

## Qué es esta rama
- Misma aplicación que la rama base (`main`, etiqueta `base-v1`), con el código "de atrás" (Kotlin) **reescrito** para que lo entiendan compañeros de desarrollo principiantes. Es un prototipo ligero y simple.
- Las pantallas visuales (XML en `res/`) **se quedan igual**. Solo se reescribe el código Kotlin.
- Todas las pantallas deben hacer **absolutamente lo mismo** y verse y funcionar igual a simple vista que en la rama base.
- La rama `profesional` sigue el otro camino (arquitectura completa). No se mezclan: nada de `ligero` se fusiona en `profesional` ni al revés. Los arreglos comunes se hacen desde `base-v1`.
- Nace en `630dfec` (03/11/2026). La reescritura se hace por módulos, cada uno en su tarea.

## Prioridad de reglas
Si dos reglas chocan, gana la de número menor:
1. App con XML para el diseño; la vista solo se enlaza con DataBinding. La lógica nunca va en el XML.
2. Mismo comportamiento que la rama base en cada pantalla. Excepciones: los datos se guardan en Firestore (tarea 86) la sesión se recuerda al cerrar la app (tarea 92) en el Login se puede crear una cuenta de Cliente (tarea 93) y el Cliente no ve los botones del personal en sus pantallas (tarea 94).
3. `app/src/main/Proyecto_Jardineria_Referencia.md` (dominio: roles, módulos, reglas UML).
4. Este archivo.

## Estructura del código Kotlin: solo 3 carpetas
```
java/com/example/triplejardines7/
  MainActivity.kt        (único archivo fuera de las 3 carpetas)
  vista/                 Fragments, adaptadores de listas y textos para mostrar
  vistamodelo/           ViewModels
  modelo/                datos, validaciones y repositorios en memoria
```
- Dentro de cada carpeta puede haber subcarpetas (por ejemplo `vista/cliente/`), pero no hay otras carpetas al nivel de estas tres.
- Los nombres de carpeta y de paquete van en minúscula (DataBinding no resuelve paquetes con mayúscula en el XML). Una carpeta = un paquete.
- Dependencia: vista → vistamodelo → modelo. La vista nunca crea ni llama repositorios.
- Los repositorios se crean una sola vez, en un solo lugar de `modelo/`, para que todas las pantallas vean los mismos datos.
- Subcarpetas: una por módulo (`auth`, `calificacion`, `cliente`, `contrato`, `dashboard`, `insumo`, `jardin`, `menu`, `pago`, `pedido`, `planta`, `portafolio`, `registro`, `reporte`, `usuario`, `visita`) con el mismo nombre en `vista/`, `vistamodelo/` y `modelo/`. Lo compartido entre módulos (`Persona`, `Correo`, `Telefono`, `Nombres`, `Dinero`, `ErrorCampo`, lectura de Firestore) va en `modelo/comun/`.

| Antes | Después |
|---|---|
| `ui/<módulo>/` Fragments, adaptadores y textos con `R.string` | `vista/<módulo>/` |
| `ui/<módulo>/` ViewModels y textos sin Android | `vistamodelo/<módulo>/` |
| `ui/Fotos.kt` | `vista/` |
| `ui/Event.kt` | `vistamodelo/` |
| `ui/AppModule.kt` | `modelo/` |
| `domain/*` y `data/repository/*` | `modelo/<módulo>/` (o `modelo/comun/`) |

## Código simple para principiantes
- **El código se explica solo:** nombres claros en español para clases, funciones y variables. Pocos comentarios: solo uno corto cuando haga falta explicar el *por qué* de algo que el código no puede decir. Nada de bloques largos ni documentación en cada función.
- **Funciones cortas:** una sola idea por función. Evitar anidar más de dos niveles de `if` o `for`. Ya no hay límite de líneas (tarea 85).
- **Kotlin básico:** `data class`, `enum class`, `if`, `when`, `for`, `listOf`, `mutableListOf`, `map` y `filter` sencillos. Evitar lo avanzado salvo que sea imprescindible para que la pantalla se vea igual: genéricos propios, `inline`, delegados complicados, cadenas largas de lambdas, operadores de `Flow` combinados.
- **Todas las pantallas se escriben igual:** el mismo orden en el Fragment, el mismo patrón de estado en el ViewModel y la misma forma en el repositorio. Quien entienda una, entiende todas.
- **Menos clases:** no se crea una clase, interfaz o archivo que un prototipo no necesite. Una interfaz solo si hay dos implementaciones. No se crean ayudantes de un solo uso.
- **Sin pruebas ni librerías extra** sin aprobación.

## Patrón de pantalla (piloto Clientes, tarea 68)
Modelo a seguir en cada módulo. Ejemplo completo: `cliente/` en las tres carpetas.
- **Repositorio** (`modelo/<módulo>/XRepository.kt`): una clase, sin interfaz. La lista vive en `MutableLiveData` y se expone como `LiveData`. Funciones normales: `buscarX(id): X?` y `agregarX(x): X`. Si faltan datos lanza `IllegalArgumentException`. Datos de ejemplo en `init`, con la marca `// DATOS-EJEMPLO: borrar antes de publicar`.
- **Repositorio con Firestore** (tarea 86; ejemplo: `modelo/cliente/ClienteRepository.kt`): en `init` escucha su colección con `addSnapshotListener(MetadataChanges.INCLUDE)` y llena el `MutableLiveData`; si la lectura falla, `errorAlCargar` pasa a `true`. `agregarX` escribe el documento (nombre = id) y actualiza la lista enseguida. Id nuevo = mayor id + 1. Conversión a mano con `aDocumento` y `desdeDocumento`; números con `entero()` y listas internas con `listaDeMapas()` (`modelo/comun/LecturaFirestore.kt`); fechas y enums como texto. Datos de ejemplo solo si el servidor dice que la colección está vacía; una colección que puede quedar vacía de verdad (`destacados`) no tiene datos de ejemplo y acepta la lista vacía también desde la caché. Operaciones de "todo o nada" con `WriteBatch`: si tocan varios módulos, quien empieza crea el lote, los otros repositorios anotan en él (`crearCargos(..., lote)`, `gastarInsumos(..., lote)`, `venderPlantas(..., lote)`, `marcarComoRealizada(..., lote)`) y quien empezó lo guarda. Firebase solo se usa en `modelo/`. La escucha se anota en `escuchasAbiertas` (`modelo/comun/LecturaFirestore.kt`): al cerrar sesión `AppModule` las quita y crea los repositorios de nuevo, porque Firestore pide sesión (tarea 92).
- **Carga asíncrona en el ViewModel:** el estado empieza en `CARGANDO` (`MediatorLiveData(Estado.CARGANDO)` con el `LiveData` del repositorio como fuente; nunca se asigna desde otro cálculo). Las pantallas de detalle buscan el registro dentro del `LiveData` de la lista (`switchMap`), no una sola vez. Las que combinan varias fuentes arman un solo resultado en un `MediatorLiveData` (null = no existe) y el estado sale de él (ejemplo: `EstadoCuentaViewModel`). Las que no deben cambiar después de guardar (reasignar, registrar visita, calificar) se arman una sola vez, cuando ya llegaron sus datos, y el estado sale de ese resultado. Los usuarios y jardineros se leen después de entrar (tarea 92): quien los use espera su `LiveData` como cualquier otra fuente. Con un Cliente con sesión (`clienteConSesion`, tarea 94), los repositorios de clientes, jardines, pedidos, pagos y contratos escuchan solo los suyos (`consultaDelCliente`), el de usuarios solo a los jardineros, y una lista vacía del servidor no escribe datos de ejemplo.
- **ViewModel** (`vistamodelo/<módulo>/`): sin constructor; toma su repositorio de `AppModule.provideXRepository()`. Sin corrutinas ni `llamadaSegura`. Los datos de la pantalla son `LiveData` derivados con `map`. El estado usa el enum `Estado { CARGANDO, VACIO, CON_DATOS, ERROR }` y las propiedades que enlaza el XML (`isLoading`, `hasError`, `hasEmpty`) salen de él. Eventos de un solo uso (navegar, avisar) con `Event`.
- **Fragment** (`vista/<módulo>/`): `by viewModels()`, sin `Factory`. Si recibe un id, llama `viewModel.mostrarX(requireArguments().getInt(ARG_X_ID))` (en una lista filtrada por ese id, el ViewModel usa `switchMap`; ejemplo: `JardinViewModel`). Observa los `LiveData` y navega al recibir un `Event`. El adaptador de la lista es una clase privada dentro del Fragment.
- **Validación:** el formulario guarda las `errores` por campo en un `LiveData`; el Fragment escribe el texto de cada error.
- **Entre módulos:** un ViewModel que necesita datos de otro módulo los lee del `LiveData` de ese repositorio (`addSource` en un `MediatorLiveData`). No hay `Flow`, `suspend` ni `Result` en los repositorios.

## Tipos de datos: prohibidos `Long` y `Double`
- En ninguna clase hay `Long` ni `Double`: ni declarados, ni literales (`1L`, `1.5`), ni conversiones (`toLong()`, `toDouble()`, `toLongOrNull()`, `toDoubleOrNull()`).
- Ids, contadores, dinero en centavos, cantidades y argumentos de navegación son `Int` (`putInt`/`getInt`, `argType="integer"`).
- Los decimales se guardan como enteros (superficie en centésimas de m², promedio de estrellas en décimas). El texto decimal se lee con `BigDecimal` y `intValueExact()`.
- `Float` solo donde Android lo exige (`RatingBar`).
- Límite que trae `Int`: el dinero llega a 21,474,836.47 pesos (2,147,483,647 centavos).
- Verificación al cerrar cada tarea: `grep -rnE "\bLong\b|[0-9]L\b|toLong|\bDouble\b|toDouble" app/src/main/java app/src/main/res` no debe encontrar nada.

## Los XML y el comportamiento
- Lo visual no cambia: mismos campos, botones, textos, colores y distribución.
- Solo se permite tocar un XML para ajustar nombres de clase o paquete (`type` en `<data>`, `android:name` en `nav_graph.xml`) o una expresión `@{viewModel.x}` cuando una propiedad cambie de nombre. Cada cambio en un XML se anota en la tarea. Excepciones aprobadas: el botón "Crear cuenta" del Login y su pantalla `fragment_crear_cuenta.xml` (tarea 93); la visibilidad de 4 botones del personal (`fragment_jardin.xml`, `fragment_jardin_detalle.xml`, `fragment_planta.xml`, `fragment_estado_cuenta.xml`, tarea 94).
- Cada pantalla conserva sus campos, validaciones, mensajes, navegación, estados (cargando, vacío, error) y datos de ejemplo. Se comprueba pantalla por pantalla contra la rama base.
- Almacenamiento: Cloud Firestore con caché local y Firebase Authentication (tareas 86 a 92); ya no queda nada en memoria. Las "Decisiones tomadas" de abajo son la especificación del comportamiento: se respetan igual.

## Plan de reescritura
1. **Base:** (a) mover los archivos a las 3 carpetas sin cambiar su lógica (tarea 65); (b) quitar Room y KSP de Gradle (tarea 66); (c) quitar `Long` y `Double` en todo el código a la vez, porque los ids viajan entre módulos (tarea 67); (d) escribir el patrón de pantalla (Fragment, ViewModel, repositorio) con un módulo piloto: Clientes (tarea 68).
2. **Datos maestros:** Clientes, Jardines, Catálogo, Inventario.
3. **Operación:** Agenda, Registro de visitas, Pedidos, Pagos y Contratos.
4. **Derivados:** Valoración, Portafolio, Reportes, Dashboard.
5. **Usuarios y roles:** Login, sesión, menú por rol (tarea 81).
6. **Cierre:** borrar lo viejo, `grep` de tipos prohibidos y compilar (tareas 82 a 85). La usuaria lo probó en el emulador y funciona (14/11/2026).
7. **Persistencia con Firebase** (tareas 86 a 92): 86 base y Clientes (hecha), 87 Jardines, Catálogo e Inventario (hecha), 88 Agenda, Registro, Pedidos, Pagos y Contratos (hecha), 89 Valoración y Portafolio (hecha), 90 Usuarios y Login (hecha), 91 cierre (hecha), 92 Firebase Authentication y reglas cerradas (hecha). Después: 93 crear cuenta de Cliente desde el Login (hecha), 94 el Cliente solo lee lo suyo (hecha).

## Reglas de trabajo
- Cada cambio tiene su tarea en `app/src/main/tareas/`. Hacer solo lo que indica la tarea.
- No tocar archivos fuera de la lista de la tarea. Si algo requiere un archivo no listado, detenerse y reportarlo.
- Al terminar, compilar, verificar y reportar en `tareas/estados.md`: archivos creados, modificados y eliminados, decisiones y desviaciones.
- No hacer commits sin pedirlo. No hacer push sin indicación.
- Trabajar solo en `ligero`. No revertir ni "corregir" cambios de otros módulos sin reportarlo primero.
- Compilar: `./gradlew :app:assembleDebug` desde la raíz del repo (la carpeta con `gradlew`).

## Decisiones de la rama (aprobadas el 03/11/2026)
Todas aprobadas por la usuaria, igual que el mapa de carpetas:
| Tema | Decisión |
|---|---|
| Excepciones de API | Si una API pide un tipo de 64 bits, no se escribe el tipo en el código. Sumar días y meses con `Period.ofDays(n)` y `Period.ofMonths(n)` (aceptan `Int`). El selector de fechas de Material entrega ese tipo: se convierte en un solo lugar, sin declararlo, con `Instant.ofEpochMilli(seleccion)` |
| Room y KSP | Quitados de Gradle en la tarea 66 |
| Repositorios | Una clase por módulo, sin interfaz. Datos con `LiveData` y sin `Mutex`; las pantallas se actualizan al volver a ellas. La interfaz y la clase `InMemory` de cada módulo se fusionan cuando se reescribe ese módulo, no al mover los archivos |
| Prioridad de reglas | Se cambió el punto 2 (antes "lógica v1 en memoria") por "mismo comportamiento que la rama base" |
| Funciones cortas (14/11/2026) | Se quita el límite de unas 20 líneas: con la reducción de la reescritura se da por cumplida. Las funciones largas que quedan no se parten |
| Prueba en el emulador (14/11/2026) | La usuaria probó la rama en el emulador y funciona. Lo que se cambie después se prueba en su tarea |
| Persistencia con Firebase (14/11/2026) | Cloud Firestore (proyecto `garden-studio-347d6`, `app/google-services.json` en git). ~~Usuarios propios con sal y SHA-256 (sin Firebase Authentication)~~ (reemplazado en la tarea 92); ~~reglas en modo de prueba hasta la tarea 91~~ (cerradas en la tarea 92); fotos como URI del teléfono (sin Storage); id nuevo = mayor + 1; datos de ejemplo una sola vez; ~~sesión en memoria~~ (tarea 92). Librerías aprobadas: Firebase BoM, `firebase-firestore` y el plugin `google-services` |
| Firebase Authentication (15/11/2026, tarea 92) | Cuentas de correo y contraseña; el correo se arma con el nombre de usuario (`nombre@gardenstudio.app`, `correoDeUsuario()`) y nadie lo ve. La contraseña la guarda Authentication: sin hash ni sal en la app. El documento del usuario es `usuarios/<uid>` (el id entero va dentro). **Sesión recordada:** al abrir la app entra directo, también sin internet; "Cerrar sesión" la cierra. Las 7 cuentas de ejemplo se crearon una sola vez desde fuera (`tareas/92-cuentas-ejemplo.js`); la app ya no escribe usuarios de ejemplo. **Reglas** (`firestore.rules`, se publican en la consola): leer y escribir solo con sesión y documento en `usuarios`; solo el Administrador crea usuarios; forma de cada documento revisada; historial solo se crea. Librería `firebase-auth` fija en 24.0.1 (la del BoM pide Kotlin 2.4) |
| Crear cuenta en el Login (15/11/2026, tarea 93) | Botón "Crear cuenta" en el Login y pantalla nueva. Quien se registra **siempre es Cliente**: escribe nombre, apellidos, teléfono, dirección, usuario y contraseña, y se crean su cliente nuevo y su usuario ligado en un solo lote (`AuthRepository.crearCuenta()`, sin abrir los repositorios de datos antes de tener sesión). Si falla después de crear la cuenta de Authentication, la cuenta se borra. **Reglas:** cualquier cuenta de Authentication lee `clientes` y `usuarios` (necesita los ids); la cuenta nueva solo crea su propio usuario Cliente ligado a un cliente que no existía y que crea en el mismo lote |
| El Cliente solo lee lo suyo (15/11/2026, tarea 94) | El Cliente lee solo su cliente, sus jardines, pedidos, pagos y contratos, su propio usuario y los jardineros; sigue leyendo catálogo, inventario, visitas, registros, calificaciones y destacados (solo ids, sin datos personales). Solo escribe sus calificaciones (visitas de sus jardines) y su cuenta del Login; todo lo demás lo escribe el personal, y sus botones se ocultan al Cliente (`AuthRepository.esPersonal`). Los ids del registro salen de `contadores/clientes` y `contadores/usuarios`, que actualiza en el mismo lote quien crea un cliente o un usuario |

## Referencia del dominio
Resumen de `Proyecto_Jardineria_Referencia.md`. Ante cualquier duda, ese archivo manda sobre este.
- Módulos (13): 1 Login y Roles, 2 Dashboard, 3 Clientes, 4 Jardines, 5 Catálogo de Plantas, 6 Inventario, 7 Agenda de Visitas, 8 Registro de Visitas, 9 Pedidos, 10 Pagos y Contratos, 11 Valoración de Jardineros, 12 Portafolio, 13 Reportes. Todos tienen sus pantallas en maqueta (diseño v1). Los módulos 3 (Clientes), 4 (Jardines), 5 (Catálogo), 6 (Inventario), 7 (Agenda), 8 (Registro de visitas), 9 (Pedidos), 10 (Pagos y Contratos), 11 (Valoración), 12 (Portafolio), 13 (Reportes) y 2 (Dashboard) tienen lógica en memoria (tareas 51 a 62), y el módulo 1 (Login y Roles), desde la tarea 63. Ya no queda ningún repositorio temporal.
- Persona (base compartida): `Cliente` y `Usuario` heredan de `Persona`. `Persona` usa clases aparte: `Correo`, `Telefono` y `Nombres` (varios correos y teléfonos por persona).
- Reglas UML (Parte 3 del archivo): aplican a los diagramas, no al código Kotlin.

## Decisiones tomadas
- **Almacenamiento v1:** en memoria, no persistente (23/10/2026, tarea 46; antes era Room). Sin servidor. ~~Room queda para la versión 2.~~ En la rama `ligero` no hay Room (tarea 66). Desde la tarea 86 los datos se guardan en Cloud Firestore.
- **Diseño v1 no es el final** (23/10/2026): las pantallas funcionan, pero el diseño se afina después de la lógica v1.
- ~~**Login sin cambios** (23/10/2026) hasta la fase 4 (usuarios y roles): sigue el repositorio temporal que acepta cualquier usuario. Mientras tanto, el menú principal muestra todas las tarjetas.~~ Reemplazado en la tarea 63.
- **Usuarios y roles** (23/10/2026, tarea 63; una sola tarea por decisión de la usuaria; lo demás, por recomendación y cambiable):
  - **Usuario:** es una `Persona` con nombre de usuario (3 a 20 minúsculas, números, punto o guion bajo; sin repetir), ~~contraseña con SHA-256 de sal + contraseña (sal de 16 bytes por usuario)~~ contraseña en Firebase Authentication desde la tarea 92 (mínimo 6 caracteres), rol, `clienteId` (solo rol Cliente) y zona (solo Jardinero).
  - **Sesión:** `AuthRepository.sesion` (`LiveData`). ~~En memoria; se pierde al cerrar la app.~~ Desde la tarea 92 la recuerda Firebase Authentication.
  - **Tarjetas por rol** (`destinosMenu()` en el ViewModel del menú): Administrador todas menos "Perfil del cliente", más "Usuarios"; Jardinero Agenda, Registro de visitas, Inventario y Catálogo (en la Agenda solo sus visitas); Vendedor Resumen del día, Clientes, Catálogo, Pedidos, Pagos y Contratos; Cliente Perfil, Catálogo y Portafolio.
  - **Pantalla de inicio:** el menú; el Cliente entra a su perfil. "Cerrar sesión" o la falta de sesión regresan al Login y borran la pila.
  - **Jardineros:** son los usuarios con rol Jardinero (`UsuarioRepository.jardineros`), con los ids 1 a 4.
  - **Usuario en los registros:** los movimientos de inventario y las calificaciones guardan el usuario con sesión.
  - **Destacar en el Portafolio:** solo el Administrador.
  - **Alta de usuarios:** solo el Administrador; sin editar ni desactivar usuarios. Excepción (tarea 93): en el Login una persona se crea su propia cuenta, siempre de Cliente, con su cliente nuevo.
  - **El Cliente solo consulta** (tarea 94): ve sus datos y califica sus visitas; no crea ni cambia nada más.
- **Nombre y logo oficiales** (23/10/2026, tarea 48): la app se llama Garden Studio y usa el logo de `res/drawable/logo.jpg`. Solo cambian los textos visibles y el icono; los nombres internos se quedan.
- **Alta de cliente** (23/10/2026, tarea 51): obligatorios nombre, apellido paterno, un teléfono (10 dígitos) y la dirección; el resto es opcional. `tipoPersona` vale `CLIENTE` o `USUARIO`.
- **Datos del jardín** (23/10/2026, tarea 52): nombre, dirección y zona (obligatorios), superficie en m² y descripción (opcionales). **La zona es dato del jardín**, como texto libre; la Agenda filtrará por la zona del jardín. Un jardín solo se guarda si su cliente existe.
- **Catálogo** (23/10/2026, tarea 53): temporada = primavera, verano, otoño, invierno o todo el año. Obligatorios: nombre y precio. La disponibilidad se calcula con el inventario (tarea 54). La foto se elige de la galería.
- **Inventario** (23/10/2026, tarea 54): tipos fijos (planta, maceta, tierra, herramienta, fertilizante, otro) y unidad por insumo (pieza, kg, litro, bulto), con cantidades enteras. Movimientos: entrada (compra), ajuste (se escribe la existencia contada y se guarda la diferencia) y consumo (lo generará el módulo 8); la existencia inicial cuenta como entrada. "Sin usuario" hasta la fase 4. Stock bajo: existencia menor que el mínimo. Un insumo de tipo planta se liga a una planta del catálogo: "Disponible" con existencia mayor que 0, "Agotada" con 0 o sin insumo ligado (si hay varios, se suman).
- **Agenda** (23/10/2026, tarea 55): estados de visita Programada, Realizada y Cancelada (la Agenda programa y cancela; el módulo 8 marca Realizada). Jardineros: lista de ejemplo en memoria (`Jardinero`: id, nombre y una zona) hasta la fase 4, en la que pasan a ser usuarios con rol Jardinero con el mismo id. Al reasignar se proponen los jardineros de la zona del jardín; si no hay otros, todos. La Agenda muestra todas las visitas programadas por fecha y hora, con filtro por zona; las atrasadas (sin registrar) salen marcadas (cambio de la tarea 56; en la 55 solo se veían de hoy en adelante). Un jardinero no puede tener dos visitas programadas a la misma fecha y hora (sin duración). No se programan visitas en fechas u horas pasadas.
- **Registro de visitas** (23/10/2026, tarea 56): tipos de servicio fijos en el código (Poda, Riego, Fertilización, Mantenimiento general y Plantación), cada uno con su checklist fijo (`Actividad` en el modelo del registro de visita); un tipo por visita. Obligatorios: el tipo y al menos una actividad. Se registran las visitas programadas de hoy o atrasadas, desde el botón "Registrar" de la Agenda; la tarjeta "Registro de visitas" del menú abre la Agenda con solo esas visitas (`soloPorRegistrar`). Fotos de antes y después solo de la galería y opcionales. Los insumos usados se descuentan al finalizar (todo o nada) y quedan como Consumo con su visita; la visita pasa a Realizada. El registro no guarda usuario hasta la fase 4 (se usa el jardinero de la visita).
- **Pedidos** (23/10/2026, tarea 57): estados Pendiente → Despachado → Entregado, en ese orden; Cancelado solo desde Pendiente. Al despachar se descuentan las plantas de sus insumos ligados, en orden de id, hasta cubrir la cantidad; si entre todos no alcanza, no se despacha y no cambia nada (`PlantaInsuficienteException`). Cada descuento queda en el inventario como Venta con el pedido. Se puede pedir una planta agotada o más de su existencia: al crear solo se avisa. El precio de cada línea se congela con el del catálogo al crear el pedido. Obligatorios: cliente y al menos una planta.
- **Pagos y Contratos** (23/10/2026, tarea 58): **cargos con estado**: cada mensualidad, compra de plantas o servicio adicional es un `Pago` (cargo) con fecha límite; está Pendiente, Vencido (pasó la fecha sin pagar) o Pagado, calculado con la fecha. "Registrar pago" liquida un cargo completo (sin pagos parciales); un servicio adicional se registra como cargo ya pagado. Adeudo = cargos exigibles sin pagar. **Mensualidades automáticas** al crear un contrato: una por mes de la vigencia, con fecha límite el mismo día del mes en que empieza; las de meses futuros no se muestran ni cuentan en el adeudo (compras y servicios adicionales siempre). **Pedido despachado** → cargo "Compra de plantas" por el total, a 7 días. **Contrato**: cliente, jardín (del mismo cliente), tipo de servicio, visitas al mes (1 a 31), vigencia y mensualidad; estado por fechas: Vigente, Por vencer (30 días o menos para el fin) o Vencido; uno que empieza en el futuro cuenta como Vigente.
- **Valoración** (23/10/2026, tarea 59): solo se califican visitas Realizadas y sin calificación; una por visita (1 a 5 estrellas y comentario opcional), sin editar ni límite de tiempo. La calificación guarda el jardinero de la visita. Sin usuarios (hasta la fase 4) se captura por dos caminos: al finalizar el registro de visita se abre "Calificar servicio" (se puede omitir) y el Ranking tiene "Por calificar" con las visitas realizadas sin calificación. Ranking: mayor promedio primero; si empatan, más calificaciones y luego nombre; los jardineros sin calificaciones van al final sin posición.
- **Portafolio** (23/10/2026, tarea 60): un trabajo es un registro de visita con al menos una foto; si falta una se ve el logo. El destacado es dato del portafolio (`PortafolioRepository` guarda los ids de los registros destacados) y se cambia con un botón en cada trabajo del portafolio general; los destacados salen primero y hay filtro "Solo destacados". La vista del cliente ("Mi jardín") se abre con "Ver portafolio" del detalle del cliente hasta la fase 4; muestra los trabajos de un jardín por fecha, sin botón de destacar. Sin datos de ejemplo con fotos (son URIs del teléfono).
- **Reportes** (23/10/2026, tarea 61): periodos de calendario Hoy, Esta semana (lunes a domingo), Este mes (al abrir) y Este año. Visitas realizadas = registros de visita del periodo; jardines atendidos y jardineros activos = distintos de esos registros; ingresos = cargos pagados con fecha de pago en el periodo; insumos consumidos = insumos distintos con algún Consumo en el periodo (las ventas de pedidos no cuentan); servicios pendientes = visitas Programadas con fecha en el periodo. Reportes no tiene repositorio: su ViewModel combina los `LiveData` de los otros módulos.
- **Dashboard** (23/10/2026, tarea 62): resumen de hoy que se actualiza solo. Visitas de hoy = programadas con fecha de hoy; jardines pendientes = jardines distintos con visitas atrasadas; pagos vencidos = cargos con estado Vencido; insumos bajos = `stockBajo`; servicios próximos = programadas de mañana a dentro de 7 días; actividades pendientes = pedidos Pendientes + visitas realizadas sin calificar. Accesos directos: Agenda (visitas de hoy y próximos), "Visitas por registrar" (jardines pendientes), Pagos, Inventario y Pedidos (actividades). El Dashboard no tiene repositorio: su ViewModel combina los `LiveData` de los otros módulos.
- **Cliente y Usuario son registros distintos** (23/10/2026): una `Persona` es `Cliente` o `Usuario`, nunca las dos. Para que un cliente entre a la app se usa una **cuenta ligada**: un `Usuario` con rol Cliente guarda el `clienteId` del `Cliente` al que representa. Los usuarios de los otros roles no tienen `clienteId`.

## Preferencias del usuario
- Responder en español.
- Verificaciones en tablas con columnas: punto, estado (OK / FALLA), evidencia (archivo y línea).
- Por cada cambio: escribir la tarea en `tareas/` y realizarla de inmediato; se pueden proponer mejoras que respeten estas reglas.
- Compilar y verificar en pasos separados.
- Commit solo cuando se pida; push solo con indicación explícita.
- Mantener cada cambio dentro de su módulo. Si un cambio afecta a otro módulo, reportarlo.
