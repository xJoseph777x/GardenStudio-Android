# Estados de verificación

## Resumen para continuar (23/10/2026)

Punto de entrega para quien siga el proyecto. Las reglas completas están en `app/src/main/CLAUDE.md`; esto es el estado y el siguiente paso.

### Dónde estamos
- **App:** Garden Studio (nombre y logo oficiales, tarea 48). Repositorio, paquete y tema siguen como `TripleJardines7`.
- **Etapa:** lógica v1 **en memoria**. Los datos viven mientras la app está abierta y se pierden al cerrarla. Room ya está en Gradle, pero se usa hasta la versión 2. El diseño de las pantallas es la versión 1 y se afina al final.
- **Flujo actual:** Login (acepta cualquier usuario) → **Menú principal** con 13 tarjetas → cada módulo.

### Lo que ya está hecho
| Tarea | Qué quedó |
|---|---|
| 45 y 46 | Reglas de la etapa lógica en `CLAUDE.md`; v1 en memoria; Room para la v2 |
| 47 | Menú principal funcional después del Login; borrados los accesos temporales del Dashboard |
| 48 | Nombre Garden Studio y logo (`res/drawable/logo.jpg`) en el icono, el Login y la imagen provisional de las plantas |
| 49 | Patrón de estado: `llamadaSegura` (`ui/LlamadaSegura.kt`), función `cargar()` y estado `Empty` en las listas |
| 50 | `Persona` (sealed interface), `Nombres`, `Correo` y `Telefono` en `domain/` |
| 51 | **Módulo 3, Clientes:** lista, alta con validaciones (CURP, RFC, teléfono, correo, código postal, fecha) y detalle |
| 52 | **Módulo 4, Jardines:** lista por cliente, alta y detalle; la zona es dato del jardín |
| 53 | **Módulo 5, Catálogo:** lista con foto, alta con foto de la galería y temporada, detalle con guía de cuidado; precio en centavos (`domain/Dinero.kt`) |

### Lo que falta (en orden)
1. **Módulo 6, Inventario** (siguiente). Decisiones pendientes con la recomendación ya propuesta a la usuaria; confirmar antes de empezar:
   - Tipos de insumo fijos: planta, maceta, tierra, herramienta, fertilizante y otro.
   - Unidad por insumo: pieza, kg, litro o bulto, con cantidades enteras.
   - Al tocar un insumo, ventana para registrar una **entrada** (compra) o un **ajuste** (merma o corrección). Cada una queda en el historial; la existencia inicial también cuenta como entrada.
   - Movimientos "Sin usuario" hasta la fase 4.
   - Un insumo de tipo planta se liga a una planta del catálogo. La planta sale "Disponible" con existencia mayor que 0 y "Agotada" con 0; aquí se muestra la disponibilidad que hoy está oculta en el catálogo.
2. **Fase 2, operación:** módulo 7 Agenda, 8 Registro de visitas, 9 Pedidos y 10 Pagos y Contratos. Antes hay que decidir los **estados** de visita, pedido, pago y contrato, los **tipos de servicio** con su checklist y los **datos del contrato**.
3. **Fase 3, derivados:** módulo 11 Valoración, 12 Portafolio, 13 Reportes y 2 Dashboard (hoy con datos temporales).
4. **Fase 4, usuarios y roles:** módulo 1 con usuarios en memoria, contraseña con hash, sesión y menú por rol. Hasta entonces el Login no cambia.
5. **Fase 5:** borrar los accesos TEMPORAL-DISEÑO que queden (hoy 12 accesos, 48 marcas; lista en "Pendientes de borrado" de `CLAUDE.md`).
6. **Versión 2:** persistencia con Room y diseño final.

### Cómo conectar un módulo (modelo a copiar)
Usar como ejemplo el **módulo 5** (`ui/planta/`, `domain/Planta.kt`, `domain/ValidacionPlanta.kt`, `data/repository/InMemoryPlantaRepository.kt`) o el **módulo 4** (`ui/jardin/`):
- **Dominio:** `domain/X.kt`, con ids `Long` y dinero en centavos. La validación del formulario va en `domain/ValidacionX.kt` y devuelve errores por campo.
- **Repositorio:** interfaz `XRepository` con `observarX(): Flow`, `obtenerX(id)` y `agregarX(x)` (`suspend` + `Result`). Implementación `InMemoryXRepository` con `MutableStateFlow`, `Mutex` y datos de ejemplo marcados `DATOS-EJEMPLO`. Se instancia una sola vez en `ui/AppModule.kt` (`by lazy`).
- **Lista:** `Flow` con `.catch`, estados `Loading/Success/Empty/Error`, `ListAdapter` con `DiffUtil`, navegación con `Event`.
- **Alta:** campos `@={viewModel.x}`; el Fragment escribe los errores en cada `TextInputLayout`; guardar con `llamadaSegura`.
- **Detalle:** argumento `long` en `nav_graph.xml`; Factory con `CreationExtras`.
- Borrar los accesos TEMPORAL-DISEÑO del módulo y tacharlos en `CLAUDE.md`.
- Escribir la tarea en `tareas/NN-....md`, compilar (`./gradlew :app:assembleDebug`), verificar y reportar aquí.

### Avisos
- **Probar en el emulador las tareas 46 a 53:** compilan sin errores ni avisos, pero no se han probado en el emulador. Cada tarea trae abajo sus pasos de prueba.
- **Hacer `git pull` antes de empezar.** Los dos tocamos `nav_graph.xml`, `strings.xml`, `CLAUDE.md` y este archivo.
- **Archivos de Kotlin con expresiones regulares:** si se generan con scripts de Bash, revisar que `\\d` no quede como `\d`; rompe la compilación (pasó en la tarea 53).
- **Pendientes menores:** edición de clientes, jardines y plantas (hoy solo hay altas); nombres o CURP repetidos sin validar; la tarjeta "Registro de visitas" del menú se decide en el módulo 8.

## Tarea 53: Módulo 5, Catálogo de plantas en memoria

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug --warning-mode all`: BUILD SUCCESSFUL, sin `w:` ni `e:` (después de corregir el error de `Dinero.kt`, ver notas) |
| `Planta` con precio en centavos y `Temporada` | OK | `domain/Planta.kt:4, 14, 17` |
| `Dinero`: leer pesos a centavos y formatear en pesos mexicanos | OK | `domain/Dinero.kt:13, 24-25` |
| Lectura del precio probada | OK | `150` → 15000, `150.5` → 15050, `150,50` → 15050, `0.99` → 99; `1.234`, `-5`, `abc` y `12.` → no válidos |
| Validación: nombre y precio obligatorios | OK | `domain/ValidacionPlanta.kt:22, 40` |
| Repositorio en memoria con `Flow`, datos de ejemplo con marca | OK | `data/repository/InMemoryPlantaRepository.kt:20, 54, 56, 62` |
| Una sola instancia en `AppModule` | OK | `ui/AppModule.kt:19, 31` |
| Fotos: `ImageDecoder` reducido fuera del hilo principal | OK | `ui/Fotos.kt:17, 21` |
| Fotos: logo sin foto; no se pone en una fila reutilizada | OK | `ui/Fotos.kt:40, 47` |
| Lista: `Flow` con `.catch`, `ListAdapter`, foto, precio y temporada | OK | `ui/planta/PlantaViewModel.kt:51`; `ui/planta/PlantaFragment.kt:85, 105, 107` |
| Lista: progreso, error, vacío y botón Nueva planta | OK | `res/layout/fragment_planta.xml:32, 72` |
| Fila: temporada y disponibilidad oculta | OK | `res/layout/item_planta.xml:49, 63` |
| Alta: selector de fotos y permiso permanente | OK | `ui/planta/PlantaFormFragment.kt:36, 68, 101` |
| Alta: temporada con `checked` enlazado y `onClick` | OK | `res/layout/fragment_planta_form.xml:147-180`; `ui/planta/PlantaFormViewModel.kt:56` |
| Alta: 6 campos con doble vía, guardar con `llamadaSegura` | OK | `res/layout/fragment_planta_form.xml:103, 121, 205, 224, 243, 262, 286-287`; `ui/planta/PlantaFormViewModel.kt:90` |
| Detalle: guía con cada dato ocultable y temporada | OK | `ui/planta/PlantaDetalleViewModel.kt:47, 58`; `res/layout/fragment_planta_detalle.xml:110, 122, 132` |
| Navegación: acciones y argumento `plantaId` | OK | `ui/planta/PlantaFragment.kt:66, 70`; `res/navigation/nav_graph.xml:376` |
| Borrados 2 accesos temporales (de 56 a 48 marcas) | OK | `grep -rn "TEMPORAL-DISEÑO" java res`: 48; `CLAUDE.md`, "Pendientes de borrado" |
| `domain/` sin `android.*` | OK | `grep "import android" domain`: 0 |

### Archivos creados
- `app/src/main/tareas/53-catalogo-en-memoria.md`
- `app/src/main/java/com/example/triplejardines7/domain/Planta.kt`
- `app/src/main/java/com/example/triplejardines7/domain/Dinero.kt`
- `app/src/main/java/com/example/triplejardines7/domain/ValidacionPlanta.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/PlantaRepository.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/InMemoryPlantaRepository.kt`
- `app/src/main/java/com/example/triplejardines7/ui/Fotos.kt`
- `app/src/main/java/com/example/triplejardines7/ui/planta/TemporadaTexto.kt`

### Archivos modificados
- `app/src/main/java/com/example/triplejardines7/ui/AppModule.kt`
- `app/src/main/java/com/example/triplejardines7/ui/planta/PlantaViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/planta/PlantaFragment.kt`
- `app/src/main/java/com/example/triplejardines7/ui/planta/PlantaFormViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/planta/PlantaFormFragment.kt`
- `app/src/main/java/com/example/triplejardines7/ui/planta/PlantaDetalleViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/planta/PlantaDetalleFragment.kt`
- `app/src/main/res/layout/fragment_planta.xml`
- `app/src/main/res/layout/item_planta.xml`
- `app/src/main/res/layout/fragment_planta_form.xml`
- `app/src/main/res/layout/fragment_planta_detalle.xml`
- `app/src/main/res/navigation/nav_graph.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/CLAUDE.md`
- `app/src/main/tareas/estados.md`

### Archivos eliminados
- Ninguno.

### Desviaciones / notas
- **Primera compilación fallida y corregida:** `Dinero.kt` se creó desde la consola Bash, que convirtió las barras invertidas dobles de la expresión regular en simples (`\d` en lugar de `\\d`). Se corrigió con el editor de archivos. Se revisaron las otras 4 expresiones regulares del proyecto y están bien.
- **Obligatorios:** nombre y precio; la temporada arranca en "Todo el año". Es la recomendación de la tarea y se puede cambiar.
- **Fotos sin librerías:** se usa `ImageDecoder` (Android 9+, el `minSdk` del proyecto) en lugar de Glide o Coil. Si las listas con muchas fotos se sienten lentas, se puede pedir una librería.
- **Permiso permanente de la foto:** se pide para que la foto siga visible en la versión 2. En la versión 1 los datos se pierden al cerrar la app.
- **Disponibilidad:** queda oculta en la fila y en el detalle hasta el módulo 6.
- No se probó en el emulador. No se hizo commit.

## Tarea 52: Módulo 4, Jardines en memoria

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug --warning-mode all`: BUILD SUCCESSFUL, sin `w:` ni `e:` |
| `Jardin` con zona, superficie y descripción | OK | `domain/Jardin.kt:10-12` |
| Validación: obligatorios y superficie mayor que 0 con punto o coma | OK | `domain/ValidacionJardin.kt:22, 40, 51` |
| `ErrorCampo` en su propio archivo, compartido | OK | `domain/ErrorCampo.kt:5` |
| Repositorio con `Flow` por cliente, `obtenerJardin` y `agregarJardin` | OK | `data/repository/InMemoryJardinRepository.kt:49, 52, 58` |
| No guarda jardines de un cliente que no existe | OK | `data/repository/InMemoryJardinRepository.kt:63` |
| Datos de ejemplo con marca | OK | `data/repository/InMemoryJardinRepository.kt:22` |
| Una sola instancia, con el repositorio de clientes | OK | `ui/AppModule.kt:16, 26` |
| `TemporaryJardinRepository` eliminado, sin referencias | OK | `grep TemporaryJardinRepository`: 0 |
| Lista: `Flow` con `.catch` y eventos de navegación | OK | `ui/jardin/JardinViewModel.kt:54, 65, 69` |
| Lista: `ListAdapter`, zona en la fila, clic al detalle | OK | `ui/jardin/JardinFragment.kt:60, 64, 80, 100`; `res/layout/item_jardin.xml:8, 34` |
| Botón Nuevo jardín definitivo | OK | `res/layout/fragment_jardin.xml:71` |
| Alta: 5 campos con doble vía, zona y superficie nuevas | OK | `res/layout/fragment_jardin_form.xml:78, 96, 138` (5 `@={viewModel...}`) |
| Alta: valida y guarda con `llamadaSegura` | OK | `ui/jardin/JardinFormViewModel.kt:56, 64` |
| Detalle: jardín y nombre del cliente | OK | `ui/jardin/JardinDetalleViewModel.kt:56, 59`; `res/layout/fragment_jardin_detalle.xml:61, 99, 148` |
| Navegación: acciones y argumentos `clienteId` y `jardinId` | OK | `res/navigation/nav_graph.xml:60, 64, 366` |
| Detalle del cliente sin `rvJardines` (módulo 3) | OK | `grep rvJardines res/layout/fragment_cliente_detalle.xml`: 0 |
| Nota de obligatorios compartida (`form_obligatorios`) | OK | `res/layout/fragment_cliente_form.xml:39`, `res/layout/fragment_jardin_form.xml` |
| Borrados 2 accesos temporales (de 64 a 56 marcas) | OK | `grep -rn "TEMPORAL-DISEÑO" java res`: 56; `CLAUDE.md`, "Pendientes de borrado" |
| `domain/` sin `android.*` | OK | `grep "import android" domain`: 0 |

### Archivos creados
- `app/src/main/tareas/52-jardines-en-memoria.md`
- `app/src/main/java/com/example/triplejardines7/domain/ErrorCampo.kt`
- `app/src/main/java/com/example/triplejardines7/domain/ValidacionJardin.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/InMemoryJardinRepository.kt`

### Archivos modificados
- `app/src/main/java/com/example/triplejardines7/domain/Jardin.kt`
- `app/src/main/java/com/example/triplejardines7/domain/ValidacionCliente.kt` (se movió `ErrorCampo`)
- `app/src/main/java/com/example/triplejardines7/data/repository/JardinRepository.kt`
- `app/src/main/java/com/example/triplejardines7/ui/AppModule.kt`
- `app/src/main/java/com/example/triplejardines7/ui/jardin/JardinViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/jardin/JardinFragment.kt`
- `app/src/main/java/com/example/triplejardines7/ui/jardin/JardinFormViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/jardin/JardinFormFragment.kt`
- `app/src/main/java/com/example/triplejardines7/ui/jardin/JardinDetalleViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/jardin/JardinDetalleFragment.kt`
- `app/src/main/res/layout/fragment_jardin.xml`
- `app/src/main/res/layout/item_jardin.xml`
- `app/src/main/res/layout/fragment_jardin_form.xml`
- `app/src/main/res/layout/fragment_jardin_detalle.xml`
- `app/src/main/res/layout/fragment_cliente_detalle.xml` (módulo 3)
- `app/src/main/res/layout/fragment_cliente_form.xml` (módulo 3, solo el nombre del string)
- `app/src/main/res/navigation/nav_graph.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/CLAUDE.md`
- `app/src/main/tareas/estados.md`

### Archivos eliminados
- `app/src/main/java/com/example/triplejardines7/data/repository/TemporaryJardinRepository.kt`

### Desviaciones / notas
- **Obligatorios y tipo de zona:** nombre, dirección y zona son obligatorios; superficie y descripción, opcionales. La zona es texto libre. Son la recomendación de la tarea y se pueden cambiar.
- **Cambios en el módulo 3 (reportados):**
  - Se quitó `rvJardines` del detalle del cliente: estaba en maqueta y repetía la lista que abre "Ver jardines".
  - `cliente_form_obligatorios` pasó a `form_obligatorios`, porque lo usan los dos formularios.
- **Zona en el detalle:** se muestra arriba de la superficie; antes estaba debajo en la maqueta.
- **`TemporaryJardinRepository` se borró con `git rm -f`:** tenía los cambios de `Int` a `Long` de la tarea 51, que se iban con el archivo.
- Historial de mantenimiento y "Programar visita" siguen en maqueta (módulos 7 y 8).
- No se probó en el emulador. No se hizo commit.

## Tarea 51: Módulo 3, Clientes en memoria

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug --warning-mode all`: BUILD SUCCESSFUL, sin `w:` ni `e:` |
| `Cliente` implementa `Persona` con `tipoPersona = CLIENTE` e ids `Long` | OK | `domain/Cliente.kt:6-20` |
| Validación del alta: obligatorios, formatos y fecha estricta | OK | `domain/ValidacionCliente.kt:43, 80, 101` |
| Repositorio con `Flow`, `obtenerCliente` y `agregarCliente` | OK | `data/repository/ClienteRepository.kt` |
| Repositorio en memoria con `Mutex`, ids por contador y orden por nombre | OK | `data/repository/InMemoryClienteRepository.kt:50-83` |
| Datos de ejemplo con marca | OK | `data/repository/InMemoryClienteRepository.kt:25` |
| Una sola instancia en `AppModule` | OK | `ui/AppModule.kt:15, 23` |
| `TemporaryClienteRepository` eliminado, sin referencias | OK | `grep TemporaryClienteRepository`: 0 |
| Lista: `Flow` con `.catch`, `Empty` y eventos de navegación | OK | `ui/cliente/ClienteViewModel.kt:52, 63, 67` |
| Lista: `ListAdapter` con `DiffUtil` | OK | `ui/cliente/ClienteFragment.kt:76, 99` |
| Clic en un cliente abre su detalle; botón Nuevo cliente | OK | `ui/cliente/ClienteFragment.kt:58, 62`; `res/layout/fragment_cliente.xml:71-76` |
| Alta: 12 campos con doble vía, botón Guardar enlazado | OK | `res/layout/fragment_cliente_form.xml` (12 `@={viewModel...}`), líneas 295-296 |
| Alta: nota de obligatorios y formato de fecha | OK | `res/layout/fragment_cliente_form.xml:35, 157` |
| Alta: valida, guarda con `llamadaSegura` y regresa | OK | `ui/cliente/ClienteFormViewModel.kt:50, 71, 79`; `ui/cliente/ClienteFormFragment.kt:47, 50, 57` |
| Detalle: carga por `clienteId`, oculta datos opcionales vacíos | OK | `ui/cliente/ClienteDetalleViewModel.kt:61`; `res/layout/fragment_cliente_detalle.xml:36, 62` |
| Detalle: botón Ver jardines | OK | `res/layout/fragment_cliente_detalle.xml:153`; `ui/cliente/ClienteDetalleFragment.kt:43` |
| Navegación: acciones nuevas y argumentos `long` | OK | `res/navigation/nav_graph.xml:34, 38, 57, 335, 338` |
| Módulo 4: `clienteId` como `Long` | OK | `domain/Jardin.kt:5`, `JardinRepository.kt:6`, `TemporaryJardinRepository.kt:7-11`, `JardinViewModel.kt:22`, `JardinFragment.kt:117` |
| Borrados 2 accesos temporales (de 72 a 64 marcas) | OK | `grep -rn "TEMPORAL-DISEÑO" java res`: 64; `CLAUDE.md`, "Pendientes de borrado" |
| `domain/` sin `android.*` | OK | `grep "import android" domain`: 0 |

### Archivos creados
- `app/src/main/tareas/51-clientes-en-memoria.md`
- `app/src/main/java/com/example/triplejardines7/domain/ValidacionCliente.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/InMemoryClienteRepository.kt`

### Archivos modificados
- `app/src/main/java/com/example/triplejardines7/domain/Cliente.kt`
- `app/src/main/java/com/example/triplejardines7/domain/Persona.kt`
- `app/src/main/java/com/example/triplejardines7/domain/Jardin.kt` (módulo 4)
- `app/src/main/java/com/example/triplejardines7/data/repository/ClienteRepository.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/JardinRepository.kt` (módulo 4)
- `app/src/main/java/com/example/triplejardines7/data/repository/TemporaryJardinRepository.kt` (módulo 4)
- `app/src/main/java/com/example/triplejardines7/ui/AppModule.kt`
- `app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteFragment.kt`
- `app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteFormViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteFormFragment.kt`
- `app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteDetalleViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteDetalleFragment.kt`
- `app/src/main/java/com/example/triplejardines7/ui/jardin/JardinViewModel.kt` (módulo 4)
- `app/src/main/java/com/example/triplejardines7/ui/jardin/JardinFragment.kt` (módulo 4)
- `app/src/main/res/layout/fragment_cliente.xml`
- `app/src/main/res/layout/fragment_cliente_form.xml`
- `app/src/main/res/layout/fragment_cliente_detalle.xml`
- `app/src/main/res/navigation/nav_graph.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/CLAUDE.md`
- `app/src/main/tareas/estados.md`

### Archivos eliminados
- `app/src/main/java/com/example/triplejardines7/data/repository/TemporaryClienteRepository.kt`

### Desviaciones / notas
- **Cambio en el módulo 4 (reportado):** `clienteId` de `Jardin` pasa a `Long` en 5 archivos porque el id de `Cliente` ya es `Long`. No cambia nada más del módulo 4.
- **`Persona.codigoPostal` opcional:** en la tarea 50 quedó obligatorio; el código postal es opcional por la decisión de hoy.
- **La lista usa `Flow`:** al guardar un cliente, la lista se actualiza sola al regresar, sin volver a cargarla. Es lo que hará Room en la versión 2. Los errores del `Flow` se atrapan con `.catch`, que deja pasar la cancelación.
- **Clic en un cliente:** ahora abre su detalle. Los jardines se abren con "Ver jardines" en el detalle (antes, el clic iba directo a los jardines).
- **Detalle:** jardines, contratos y estado de cuenta siguen en maqueta (módulos 4 y 10). No se muestran la fecha de nacimiento ni el sexo; se agregan al afinar el diseño.
- **Errores del formulario:** se marcan al tocar Guardar y se recalculan en cada intento. Un campo corregido sigue marcado hasta el siguiente intento.
- **Sin pruebas automáticas** (requieren aprobación). Las expresiones regulares se probaron en la tarea 50.
- No se probó en el emulador. No se hizo commit.

## Tarea 50: Persona, Correo, Telefono y Nombres

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug --warning-mode all`: BUILD SUCCESSFUL, sin `w:` ni `e:` |
| `Persona` sellada con las propiedades de la referencia | OK | `domain/Persona.kt:17-28` |
| `TipoPersona` (CLIENTE, USUARIO) y `Sexo` (MASCULINO, FEMENINO) | OK | `domain/Persona.kt:5-13` |
| `fechaNacimiento` con `LocalDate` | OK | `domain/Persona.kt:23` |
| Validación de CURP, RFC y código postal | OK | `domain/Persona.kt:39-44` |
| `Nombres` con `nombreCompleto` sin espacios dobles | OK | `domain/Nombres.kt:4-14` |
| `Correo` con ids `Long` y `esValido` sin Android | OK | `domain/Correo.kt:5-16` |
| `Telefono` con `normalizar` y `esValido` (10 dígitos) | OK | `domain/Telefono.kt:5-20` |
| Expresiones probadas con ejemplos válidos e inválidos | OK | CURP `GOMA850101HMNRRN09` sí y con sexo `X` no; RFC de 13 y 12 sí, de 11 no; `ana.gomez@correo.com` sí, `ana@correo` no; `443 123-4567` sí, `12345` no |
| `domain/` sin `android.*` | OK | `grep "import android" domain`: 0 |
| `Cliente` sin cambios | OK | `domain/Cliente.kt` sin diferencias |
| `CLAUDE.md`: fase 0 terminada y nota para el módulo 3 | OK | `CLAUDE.md`, "Etapa lógica v1" y "Notas para conectar módulos" |

### Archivos creados
- `app/src/main/tareas/50-persona-correo-telefono-nombres.md`
- `app/src/main/java/com/example/triplejardines7/domain/Persona.kt`
- `app/src/main/java/com/example/triplejardines7/domain/Nombres.kt`
- `app/src/main/java/com/example/triplejardines7/domain/Correo.kt`
- `app/src/main/java/com/example/triplejardines7/domain/Telefono.kt`

### Archivos modificados
- `app/src/main/CLAUDE.md`
- `app/src/main/tareas/estados.md`

### Archivos eliminados
- Ninguno.

### Desviaciones / notas
- **`sealed interface` en lugar de herencia de clase:** en Kotlin una `data class` no se puede heredar. Con la interfaz sellada, `Cliente` y `Usuario` siguen siendo `data class` y el compilador impide una tercera clase de persona, que es la decisión "Cliente o Usuario, nunca las dos".
- **`tipoPersona` interpretado como Cliente o Usuario:** la referencia no dice sus valores. Si en realidad significa persona física o moral, se cambia el enum antes del módulo 3.
- **Operaciones de la referencia** (`agregarCorreo`, `consultarTelefono`, ...): van en los repositorios de cada módulo, no en la entidad.
- **Campos obligatorios:** CURP, RFC, fecha de nacimiento y sexo quedaron opcionales; se decide en el alta de cliente.
- No se hizo commit.

## Tarea 49: Patrón de estado con try/catch

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug --warning-mode all`: BUILD SUCCESSFUL, sin `w:` ni `e:` |
| `llamadaSegura` convierte excepciones en `Result.failure` | OK | `ui/LlamadaSegura.kt:8-15` |
| La cancelación se vuelve a lanzar | OK | `ui/LlamadaSegura.kt:11-12` |
| Login protegido | OK | `ui/auth/LoginViewModel.kt:46` |
| Dashboard protegido, con `cargar()` | OK | `ui/dashboard/DashboardViewModel.kt:37-48` |
| Clientes protegido, con `cargar()` y `Empty` | OK | `ui/cliente/ClienteViewModel.kt:17, 28, 34-52` |
| Jardines protegido, con `cargar()` y `Empty` | OK | `ui/jardin/JardinViewModel.kt:16, 30, 33-51` |
| Ninguna llamada al repositorio fuera de `llamadaSegura` | OK | `grep "epository\.(obtener|login)" ui`: 4 resultados, los 4 dentro de `llamadaSegura` |
| Los Fragments vacían la lista con `Empty` | OK | `ui/cliente/ClienteFragment.kt:49`, `ui/jardin/JardinFragment.kt:50` |
| `CLAUDE.md`: patrón documentado y riesgo quitado | OK | `CLAUDE.md`, "Patrón de código" y "Riesgos conocidos" |

### Archivos creados
- `app/src/main/tareas/49-patron-de-estado.md`
- `app/src/main/java/com/example/triplejardines7/ui/LlamadaSegura.kt`

### Archivos modificados
- `app/src/main/java/com/example/triplejardines7/ui/auth/LoginViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/dashboard/DashboardViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteFragment.kt`
- `app/src/main/java/com/example/triplejardines7/ui/jardin/JardinViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/jardin/JardinFragment.kt`
- `app/src/main/CLAUDE.md`
- `app/src/main/tareas/estados.md`

### Archivos eliminados
- Ninguno.

### Desviaciones / notas
- **Una función compartida en lugar de `try/catch` en cada ViewModel:** la regla permite `try/catch` o `runCatching`. `runCatching` también atrapa la cancelación de la corrutina, por eso se usa `llamadaSegura`, que la deja pasar.
- **Comportamiento visible igual:** con los repositorios temporales nada falla, así que las pantallas se ven como antes. La diferencia aparece cuando un repositorio real lance una excepción.
- No se hizo commit.

## Tarea 48: Nombre y logo oficiales (Garden Studio)

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug --warning-mode all`: BUILD SUCCESSFUL, sin `w:` ni `e:` |
| Nombre de la app (bajo el icono) | OK | `res/values/strings.xml:2`, `AndroidManifest.xml:10` |
| Título y bienvenida del Login | OK | `res/values/strings.xml:7, 11-12` |
| Sin "Triple Jardines" en textos visibles | OK | `grep -i "triple jardines" res/values`: 0 |
| `logo.xml` de la plantilla eliminado (choque con `logo.jpg`) | OK | `res/drawable`: solo `logo.jpg` e `ic_launcher_foreground.xml` |
| Color de fondo del logo | OK | `res/values/colors.xml:23` (#F9F9F7, medido en las esquinas del JPG) |
| Icono adaptable: fondo de color y logo con margen de 18dp | OK | `res/mipmap-anydpi/ic_launcher.xml:3-4`, `res/mipmap-anydpi/ic_launcher_round.xml:3-4`, `res/drawable/ic_launcher_foreground.xml:4-6` |
| Sin capa `monochrome` | OK | `grep -c monochrome res/mipmap-anydpi/*.xml`: 0 |
| Iconos `.webp` y fondo vectorial de la plantilla eliminados | OK | `res/mipmap-*dpi` ya no existen; solo queda `res/mipmap-anydpi` |
| Logo en el Login | OK | `res/layout/fragment_login.xml:35` |
| Logo como imagen provisional de las plantas | OK | `res/layout/item_planta.xml:21` |
| Sin `ic_launcher` en layouts | OK | `grep -rn ic_launcher res/layout`: 0 |
| El APK incluye el logo y el icono | OK | `app-debug.apk`: `res/drawable/logo.jpg`, `res/mipmap-anydpi-v21/ic_launcher.xml` |
| Nombres internos sin cambios | OK | `AndroidManifest.xml` (tema `Theme.TripleJardines7`), paquete `com.example.triplejardines7` |
| `CLAUDE.md`: nombre y decisión | OK | `CLAUDE.md:1`, "Proyecto" y "Decisiones tomadas" |

### Archivos creados
- `app/src/main/tareas/48-nombre-y-logo-garden-studio.md`

### Archivos modificados
- `app/src/main/res/values/strings.xml`
- `app/src/main/res/values/colors.xml`
- `app/src/main/res/layout/fragment_login.xml`
- `app/src/main/res/layout/item_planta.xml`
- `app/src/main/res/mipmap-anydpi/ic_launcher.xml`
- `app/src/main/res/mipmap-anydpi/ic_launcher_round.xml`
- `app/src/main/res/drawable/ic_launcher_foreground.xml`
- `app/src/main/CLAUDE.md`
- `app/src/main/tareas/estados.md`

### Archivos eliminados
- `app/src/main/res/drawable/logo.xml`
- `app/src/main/res/drawable/ic_launcher_background.xml`
- `app/src/main/res/mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher.webp` e `ic_launcher_round.webp` (10 archivos)

### Desviaciones / notas
- **`logo.xml` eliminado:** venía de la plantilla inicial (commit e31f915), no se usaba y tenía el mismo nombre de recurso que `logo.jpg`. Sin borrarlo, el proyecto no compila.
- **Título duplicado en el Login:** el logo ya trae el texto "GARDEN STUDIO" y debajo sigue `tvTitulo` con el mismo nombre. Se deja así; se decide al afinar el diseño.
- **Colores del tema sin cambios:** el logo usa verdes oscuros y el tema, el verde de Material (#4CAF50). Se pueden igualar al afinar el diseño.
- **Icono temático de Android 13:** sin capa `monochrome`, el icono sale a color aunque el usuario active los iconos temáticos. Para tenerlo, hace falta una versión del logo en una sola tinta con fondo transparente (PNG o vector).
- Los borrados quedaron preparados para el commit con `git rm`; `logo.jpg` ya estaba agregado al índice antes de esta tarea.
- No se probó en el emulador. No se hizo commit.

## Tarea 46: Lógica v1 en memoria

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| Prioridad 2: lógica v1 en memoria | OK | `CLAUDE.md:6` |
| Room y KSP en Gradle, sin uso hasta la versión 2 | OK | `CLAUDE.md:13-15` |
| Almacenamiento v1 en memoria | OK | `CLAUDE.md:27` |
| Tabla "Del UML al código" con `MainMenu`, `InMemoryXRepository` y Room en v2 | OK | `CLAUDE.md`, "Del UML al código" |
| Fases nuevas (0 a 5) con usuarios y roles en la fase 4 | OK | `CLAUDE.md`, "Etapa actual: lógica v1 en memoria" |
| Reglas de datos v1 y reglas de Room aparte para la versión 2 | OK | `CLAUDE.md`, "Reglas de datos (v1)" y "Reglas de Room (versión 2)" |
| Repositorios: `InMemoryXRepository`, una sola instancia | OK | `CLAUDE.md`, "Patrón de código" |
| Decisiones: memoria en v1, diseño v1 no final, Login sin cambios | OK | `CLAUDE.md`, "Decisiones tomadas" |
| Decisión de roles y menú movida a la fase 4 | OK | `CLAUDE.md`, "Pendientes y decisiones abiertas" |
| Sin cambios de código en esta tarea | OK | Solo `CLAUDE.md` y archivos de tareas |

## Tarea 47: Menú principal funcional

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug --warning-mode all`: BUILD SUCCESSFUL, sin `w:` ni `e:` |
| Login navega al menú y se quita de la pila | OK | `res/navigation/nav_graph.xml:15-18`, `ui/auth/LoginFragment.kt:46` |
| Dashboard sin acciones temporales | OK | `res/navigation/nav_graph.xml:23-25` |
| 13 acciones `action_menu_to_X` | OK | `res/navigation/nav_graph.xml:279-329` |
| `MenuDestino` y `navegarModulo()` con `Event`, sin `android.*` | OK | `ui/menu/MenuViewModel.kt:9, 28-33` |
| El Fragment observa el evento y navega | OK | `ui/menu/MenuFragment.kt:34-38, 46-60` |
| `MenuDestino` importado en `<data>` | OK | `res/layout/fragment_menu.xml:11` |
| 13 tarjetas con `onClick` enlazado al ViewModel | OK | `res/layout/fragment_menu.xml:45, 74, 96, 127, 149, 180, 202, 233, 255, 286, 308, 339, 361` |
| Tarjetas nuevas Resumen del día y Perfil del cliente | OK | `res/layout/fragment_menu.xml:37-57, 353-373`; `res/values/strings.xml:160, 172` |
| Borrados los 11 botones, listeners y strings del Dashboard | OK | `grep "TEMPORAL-DISEÑO"` en `DashboardFragment.kt` y `fragment_dashboard.xml`: 0 |
| Borrados Agenda a Registro y Pagos a Contratos | OK | `grep btnDevRegistrarVisita\|btnDevContratos` en `java` y `res`: 0 |
| Sin referencias a lo borrado | OK | `grep action_dev_dashboard\|action_login_to_dashboard\|dev_btn_clientes...`: 0 |
| Sin comentarios TEMPORAL huérfanos en `strings.xml` | OK | 18 comentarios para 18 strings `dev_` |
| Marcas TEMPORAL-DISEÑO: de 124 a 72 (13 accesos × 4 marcas) | OK | `grep -rn "TEMPORAL-DISEÑO" java res` |
| 13 accesos tachados en "Pendientes de borrado"; quedan 18 | OK | `CLAUDE.md`, "Pendientes de borrado" |

### Archivos creados
- `app/src/main/tareas/46-logica-v1-en-memoria.md`
- `app/src/main/tareas/47-menu-principal-funcional.md`

### Archivos modificados
- `app/src/main/CLAUDE.md`
- `app/src/main/tareas/estados.md`
- `app/src/main/res/navigation/nav_graph.xml`
- `app/src/main/res/layout/fragment_menu.xml`
- `app/src/main/res/layout/fragment_dashboard.xml`
- `app/src/main/res/layout/fragment_visita.xml`
- `app/src/main/res/layout/fragment_pago.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/java/com/example/triplejardines7/ui/menu/MenuViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/menu/MenuFragment.kt`
- `app/src/main/java/com/example/triplejardines7/ui/auth/LoginFragment.kt`
- `app/src/main/java/com/example/triplejardines7/ui/dashboard/DashboardFragment.kt`
- `app/src/main/java/com/example/triplejardines7/ui/visita/VisitaFragment.kt`
- `app/src/main/java/com/example/triplejardines7/ui/pago/PagoFragment.kt`

### Archivos eliminados
- Ninguno.

### Desviaciones / notas
- **Pantalla de inicio:** después del Login se abre el menú, no el Dashboard. El Dashboard pasa a ser la tarjeta "Resumen del día". En la fase 4 se decide la pantalla de inicio de cada rol.
- **Tarjetas agregadas:** Resumen del día (Dashboard) y Perfil del cliente. Sin ellas, esas dos pantallas quedaban sin acceso al borrar los botones del Dashboard.
- **Una función con parámetro:** la referencia pide un `navegarModuloX()` por módulo; se usa `navegarModulo(MenuDestino.X)`, con un valor del enum por módulo, para no repetir 13 funciones iguales.
- **Jardines sin tarjeta:** se abre desde un cliente porque necesita su `clienteId`.
- **Registro de visitas desde el menú:** al conectar el módulo 8, el registro necesita la visita. Entonces se decide si la tarjeta abre las visitas del día o si el registro se abre solo desde la Agenda.
- **Accesos temporales que quedan (18):** altas, detalles, historiales, estado de cuenta, calificar, reasignar y vista del cliente. Necesitan un id de la fila o un botón definitivo; se borran al conectar su módulo.
- No se probó en el emulador. No se hizo commit.
