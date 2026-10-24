# Estados de verificación

## Resumen para continuar (23/10/2026)

Punto de entrega para quien siga el proyecto. Las reglas completas están en `app/src/main/CLAUDE.md`; esto es el estado y el siguiente paso.

### Dónde estamos
- **App:** Garden Studio (nombre y logo oficiales, tarea 48). Repositorio, paquete y tema siguen como `TripleJardines7`.
- **Etapa:** lógica v1 **en memoria**. Los datos viven mientras la app está abierta y se pierden al cerrarla. Room ya está en Gradle, pero se usa hasta la versión 2. El diseño de las pantallas es la versión 1 y se afina al final.
- **Flujo actual:** Login con usuario y contraseña → **Menú principal** con las tarjetas de su rol (el Cliente entra a "Mi perfil") → cada módulo. Usuarios de ejemplo: `admin`/`CONTRASEÑA_EJEMPLO`, `vendedor`/`CONTRASEÑA_EJEMPLO`, `carlos`, `ana`, `luis`, `sofia`/`CONTRASEÑA_EJEMPLO`, `maria`/`CONTRASEÑA_EJEMPLO`.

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
| 54 | **Módulo 6, Inventario:** lista con stock bajo, ventana para registrar entrada o ajuste, alta con tipo, unidad y planta del catálogo, historial con filtro por tipo; disponibilidad de las plantas en el catálogo |
| 55 | **Módulo 7, Agenda:** visitas programadas de hoy en adelante con filtro por zona y cancelación, alta con selectores de fecha y hora, reasignación con jardineros de la zona, "Programar visita" desde el jardín; jardineros de ejemplo hasta la fase 4 |
| 56 | **Módulo 8, Registro de visitas:** tipo de servicio con checklist fijo, insumos (se descuentan al finalizar), observaciones y fotos de la galería; la visita queda Realizada; la Agenda marca las atrasadas y tiene "Registrar"; historial de mantenimiento del jardín |
| 57 | **Módulo 9, Pedidos:** lista con filtro por estado, alta con plantas del catálogo, aviso de existencia y total, detalle con Pendiente → Despachado → Entregado y cancelación; al despachar se descuenta el inventario (Venta) |
| 58 | **Módulo 10, Pagos y Contratos:** cargos con estado (pendiente, vencido, pagado), mensualidades automáticas al crear un contrato, cargo al despachar un pedido; lista de pagos con adeudo, alta de pago, estado de cuenta, lista y alta de contratos; contratos activos y adeudo en el detalle del cliente |
| 59 | **Módulo 11, Valoración:** ranking de jardineros por promedio, pantalla "Visitas por calificar", calificar servicio (1 a 5 estrellas, comentario y "Omitir"), historial del jardinero; al finalizar el registro de una visita se abre "Calificar servicio" |
| 60 | **Módulo 12, Portafolio:** trabajos con fotos de los registros de visita, filtros por jardín, servicio y solo destacados, botón para destacar; "Mi jardín" desde el detalle del cliente; borrado el último acceso temporal |
| 61 | **Módulo 13, Reportes:** periodo Hoy, Esta semana, Este mes o Este año con su rango; seis indicadores (jardines atendidos, visitas realizadas, ingresos, insumos consumidos, jardineros activos y servicios pendientes) que se recalculan solos |
| 62 | **Módulo 2, Dashboard:** seis indicadores de hoy con datos reales (visitas de hoy, jardines pendientes, pagos vencidos, insumos bajos, servicios próximos y actividades pendientes) y acceso directo de cada tarjeta a su módulo; borrado `TemporaryDashboardRepository` |
| 63 | **Fase 4, usuarios y roles:** usuarios en memoria con contraseña con hash y sal, Login real, sesión, menú por rol con "Cerrar sesión", pantalla de Usuarios (lista y alta), perfil del cliente con sus accesos, jardineros como usuarios, Agenda del jardinero, destacar solo Administrador y usuario en movimientos y calificaciones |
| 64 | **Fase 5, cierre:** revisión final; sin marcas temporales; 8 colores y 2 textos sin uso borrados; "1 visita al mes" con plural; lint con 0 errores (25 avisos de configuración y diseño) |

### Lo que falta (en orden)
1. **Fase 3, derivados: terminada** (tareas 59 a 62: Valoración, Portafolio, Reportes y Dashboard).
2. **Fase 4, usuarios y roles: terminada** (tarea 63, una sola tarea). Confirmar las decisiones que se tomaron por recomendación y los permisos dentro de cada pantalla ("Pendientes y decisiones abiertas" de `CLAUDE.md`).
3. **Fase 5, cierre: terminada** (tarea 64): sin marcas temporales, recursos sin uso borrados y lint con 0 errores. **La etapa lógica v1 está cerrada.**
4. **Versión 2:** persistencia con Room y diseño final.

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
- **Probar en el emulador las tareas 46 a 64:** compilan sin errores ni avisos, pero no se han probado en el emulador. Cada tarea trae abajo sus pasos de prueba.
- **Hacer `git pull` antes de empezar.** Los dos tocamos `nav_graph.xml`, `strings.xml`, `CLAUDE.md` y este archivo.
- **Archivos de Kotlin con expresiones regulares:** si se generan con scripts de Bash, revisar que `\\d` no quede como `\d`; rompe la compilación (pasó en la tarea 53).
- **Pendientes menores:** edición de clientes, jardines, plantas, insumos, visitas y registros (hoy solo hay altas); nombres o CURP repetidos sin validar.

## Tarea 64: Fase 5, cierre de la lógica v1

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug --warning-mode all`: BUILD SUCCESSFUL, sin `w:` ni `e:` |
| Sin marcas ni accesos temporales | OK | `grep -rn "TEMPORAL\|dev_\|action_dev\|btnDev" java res`: 0 |
| Sin comentarios que hablen de la fase 4 como futura | OK | `grep -rni "hasta la fase\|en la fase 4 se\|etapa lógica" java res`: 0 |
| Lint: 0 errores; sin recursos sin uso, plurales ni KTX | OK | `./gradlew :app:lintDebug`: "0 errors, 25 warnings" (antes 37); sin `UnusedResources`, `PluralsCandidate` ni `UseKtx` |
| "1 visita al mes" con plural | OK | `res/values/strings.xml:274-277`; `ui/contrato/ContratoFragment.kt:120`; `ui/cliente/ClienteDetalleFragment.kt:120` |
| `toUri()` en las fotos | OK | `ui/Fotos.kt:7, 20` |

### Archivos creados
- `app/src/main/tareas/64-cierre-logica-v1.md`

### Archivos modificados
- `app/src/main/res/values/colors.xml` (sin `purple_200`, `purple_500`, `teal_700`, `red_200`, `red_500`, `green_500`, `background_color` ni `error_color`)
- `app/src/main/res/values/strings.xml` (sin `create_account` ni `login_bienvenida`; `contrato_servicio` como plural)
- `app/src/main/java/com/example/triplejardines7/ui/contrato/ContratoFragment.kt` (módulo 10)
- `app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteDetalleFragment.kt`, `ClienteDetalleViewModel.kt` (comentario); `app/src/main/res/layout/fragment_cliente_detalle.xml` (comentario) (módulo 3)
- `app/src/main/java/com/example/triplejardines7/ui/Fotos.kt`
- `app/src/main/java/com/example/triplejardines7/domain/Insumo.kt`, `Jardinero.kt`, `RegistroVisita.kt` (comentarios)
- `app/src/main/java/com/example/triplejardines7/ui/portafolio/PortafolioClienteViewModel.kt` (comentario)
- `app/src/main/CLAUDE.md`
- `app/src/main/tareas/estados.md`

### Archivos eliminados
- Ninguno.

### Desviaciones / notas
- **Avisos de lint que quedan (25), sin tocar:**
  - Versiones: 11 de dependencias, 1 de Gradle y 1 de `targetSdk`. Cambiarlas requiere aprobación.
  - Ícono: 2 de ícono monocromo y 1 de ubicación del ícono.
  - Diseño: 7 de alineación de líneas base, 1 de pesos anidados (`fragment_portafolio_cliente.xml`) y 1 de sobredibujo (`item_estado_cuenta.xml`). Se ven con el diseño final.
- **Colores borrados:** eran de la plantilla de Android Studio o de la etapa de diseño y ninguna pantalla ni el tema los usaba (según lint). Si el diseño final los necesita, se vuelven a agregar.
- **Pendiente para cerrar del todo la v1:** confirmar los roles de la tarea 63 y decidir los permisos dentro de cada pantalla (decisiones abiertas de `CLAUDE.md`).
- No se probó en el emulador. No se hizo commit.

### Pasos de prueba en el emulador
1. Contratos → nuevo contrato con 1 visita al mes: la fila dice "Riego · 1 visita al mes"; con 2, "2 visitas al mes". Lo mismo en el detalle del cliente.
2. Catálogo y Portafolio: las fotos se siguen viendo (el cambio a `toUri()` no cambia nada visible).
3. El resto de la app se ve igual que en la tarea 63.

## Tarea 63: Fase 4, usuarios y roles

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug --warning-mode all`: BUILD SUCCESSFUL, sin `w:` ni `e:`; clases nuevas en `build/` (`InMemoryAuthRepository`, `InMemoryUsuarioRepository`, `UsuarioJardineroRepository`, `UsuarioFormFragment`) |
| Contraseña: SHA-256 de sal + contraseña, sal aleatoria, comparación en tiempo constante | OK | `domain/Contrasena.kt:17, 23, 24, 31`; `domain/Usuario.kt:37` |
| Validación: usuario (formato), contraseña mínima, zona del jardinero, cliente del rol Cliente | OK | `domain/ValidacionUsuario.kt:38, 42, 43, 64` |
| Usuarios de ejemplo con marca; usuario repetido; cliente con cuenta | OK | `data/repository/InMemoryUsuarioRepository.kt:28, 59, 72` |
| Login: credenciales inválidas; abre la sesión | OK | `data/repository/InMemoryAuthRepository.kt:22, 24`; cerrar sesión `:29` |
| Jardineros = usuarios con rol Jardinero | OK | `data/repository/UsuarioJardineroRepository.kt:16`; `ui/AppModule.kt:48` |
| Usuario con sesión en movimientos y calificaciones | OK | `ui/AppModule.kt:45, 56, 78`; `InMemoryInsumoRepository.kt:219`; `InMemoryCalificacionRepository.kt:67` |
| Pantalla de inicio por rol | OK | `ui/auth/LoginFragment.kt:48`; `res/navigation/nav_graph.xml:22` |
| Menú: tarjetas por rol; solo navega a las del rol; sin sesión al Login | OK | `ui/menu/MenuViewModel.kt:33-44, 81, 87`; `ui/menu/MenuFragment.kt:52`; `res/layout/fragment_menu.xml:43, 67, 440` |
| Perfil del cliente: cliente ligado, accesos y cerrar sesión | OK | `ui/cliente/PerfilClienteViewModel.kt:73, 86`; `res/layout/fragment_perfil_cliente.xml:64, 181, 355`; `nav_graph.xml:623` |
| Agenda: solo las visitas del jardinero con sesión | OK | `ui/visita/VisitaViewModel.kt:111`; `ui/visita/VisitaFragment.kt:201` |
| Mis pedidos y Por calificar filtrados por cliente | OK | `ui/pedido/PedidoViewModel.kt:86`; `ui/calificacion/PorCalificarViewModel.kt:83`; `res/layout/fragment_pedido.xml:26, 97` |
| Destacar solo Administrador | OK | `ui/portafolio/PortafolioFragment.kt:147, 170` |
| Historial de inventario con el nombre del usuario | OK | `ui/insumo/HistorialInsumoFragment.kt:114` |
| Alta de usuario: errores de usuario repetido y cliente con cuenta | OK | `ui/usuario/UsuarioFormFragment.kt:76, 78` |
| Navegación: acciones y argumentos nuevos | OK | `res/navigation/nav_graph.xml:22, 212, 288, 424, 429, 444, 449, 623` |
| Borrados los repositorios temporal y de jardineros, sin referencias | OK | `grep "TemporaryAuth\|InMemoryJardineroRepository" java`: 0; `grep "TEMPORAL" java res`: 0 |
| `domain/` sin `android.*` | OK | `grep "import android" domain`: 0 |

### Archivos creados
- `app/src/main/tareas/63-usuarios-y-roles.md`
- `app/src/main/java/com/example/triplejardines7/domain/Usuario.kt`, `Contrasena.kt`, `ValidacionUsuario.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/UsuarioRepository.kt`, `InMemoryUsuarioRepository.kt`, `UsuarioJardineroRepository.kt`, `InMemoryAuthRepository.kt`
- `app/src/main/java/com/example/triplejardines7/ui/usuario/UsuarioViewModel.kt`, `UsuarioFragment.kt`, `UsuarioFormViewModel.kt`, `UsuarioFormFragment.kt`, `RolTexto.kt`
- `app/src/main/res/layout/fragment_usuario.xml`, `item_usuario.xml`, `fragment_usuario_form.xml`

### Archivos modificados
- `app/src/main/java/com/example/triplejardines7/domain/Calificacion.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/AuthRepository.kt`, `JardineroRepository.kt` (comentario), `InMemoryInsumoRepository.kt`, `InMemoryCalificacionRepository.kt`
- `app/src/main/java/com/example/triplejardines7/ui/AppModule.kt`
- `app/src/main/java/com/example/triplejardines7/ui/auth/LoginViewModel.kt`, `LoginFragment.kt`; `app/src/main/res/layout/fragment_login.xml`
- `app/src/main/java/com/example/triplejardines7/ui/menu/MenuViewModel.kt`, `MenuFragment.kt`; `app/src/main/res/layout/fragment_menu.xml`
- `app/src/main/java/com/example/triplejardines7/ui/cliente/PerfilClienteViewModel.kt`, `PerfilClienteFragment.kt`; `app/src/main/res/layout/fragment_perfil_cliente.xml` (módulo 3)
- `app/src/main/java/com/example/triplejardines7/ui/insumo/HistorialInsumoViewModel.kt`, `HistorialInsumoFragment.kt` (módulo 6)
- `app/src/main/java/com/example/triplejardines7/ui/visita/VisitaViewModel.kt`, `VisitaFragment.kt` (módulo 7)
- `app/src/main/java/com/example/triplejardines7/ui/pedido/PedidoViewModel.kt`, `PedidoFragment.kt`; `app/src/main/res/layout/fragment_pedido.xml` (módulo 9)
- `app/src/main/java/com/example/triplejardines7/ui/calificacion/PorCalificarViewModel.kt`, `PorCalificarFragment.kt` (módulo 11)
- `app/src/main/java/com/example/triplejardines7/ui/portafolio/PortafolioViewModel.kt`, `PortafolioFragment.kt` (módulo 12)
- `app/src/main/res/navigation/nav_graph.xml`
- `app/src/main/res/values/strings.xml` (`email` → `login_usuario`)
- `app/src/main/CLAUDE.md`
- `app/src/main/tareas/estados.md`

### Archivos eliminados
- `app/src/main/java/com/example/triplejardines7/data/repository/TemporaryAuthRepository.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/InMemoryJardineroRepository.kt`

### Desviaciones / notas
- **Decisiones por recomendación:** la usuaria pidió una sola tarea y no eligió en las otras tres preguntas (menú por rol, pantalla de inicio, pantalla de usuarios). Se usaron las opciones recomendadas; quedan en "Pendientes y decisiones abiertas" de `CLAUDE.md` para confirmarlas.
- **Cambios en otros módulos (reportados):** 3 (perfil del cliente), 6 (usuario en el historial), 7 (Agenda del jardinero), 9 ("Mis pedidos", sin alta), 11 (por calificar del cliente) y 12 (destacar solo Administrador).
- **Archivos de la lista que cambiaron:** `Persona.kt` no hizo falta tocarlo; se agregó `fragment_pedido.xml` (título "Mis pedidos" y botón oculto para el cliente).
- **Pantallas nuevas sin maqueta:** Usuarios (lista y alta). Tarjeta nueva "Usuarios" en el menú; saludo y "Cerrar sesión" en el menú.
- **Login:** el campo dice "Usuario" en lugar de "Email" (se entra con nombre de usuario).
- **Menú con tarjetas ocultas:** las filas de dos tarjetas dejan huecos cuando un rol ve solo una o ninguna; el diseño se afina después (el diseño v1 no es el final).
- **Permisos dentro de las pantallas:** solo se filtran el menú, la Agenda del jardinero, el botón de destacar y el alta de pedidos del cliente. Lo demás queda pendiente (anotado en `CLAUDE.md`).
- **"¿Olvidaste tu contraseña?"** sigue sin acción.
- No se probó en el emulador. No se hizo commit.

### Pasos de prueba en el emulador
1. Login con `admin` / `incorrecta`: "Usuario o contraseña incorrectos". Con `admin` / `CONTRASEÑA_EJEMPLO`: menú con "Hola, Laura Castillo", "Administrador", la tarjeta "Usuarios" y todas las demás menos "Perfil del cliente".
2. Inventario → registrar una entrada → Historial: el movimiento dice "Laura Castillo"; los de ejemplo dicen "Sin usuario".
3. Usuarios: 7 usuarios (4 jardineros con su zona, administrador, vendedor y María López como Cliente). Nuevo usuario: guardar vacío marca nombre, apellido paterno, usuario, contraseña y rol; con rol Jardinero pide zona; con rol Cliente pide cliente (solo salen Juan Pérez y Ana Gómez). Usuario `carlos`: "Ese usuario ya existe". Crear `pedro` / `pedro123`, Vendedor.
4. "Cerrar sesión": regresa al Login; Atrás cierra la app (no regresa al menú). Entrar con `pedro` / `pedro123`: 6 tarjetas de Vendedor.
5. `luis` / `CONTRASEÑA_EJEMPLO`: 4 tarjetas. Agenda: solo sus 2 visitas del Jardín Sur. Registro de visitas: solo la de ayer.
6. `admin` → Portafolio: con trabajos, cada uno tiene "Destacar". Jardinero y Vendedor no tienen la tarjeta del Portafolio; el Cliente ve sus trabajos en "Mi jardín", sin el botón.
7. `maria` / `CONTRASEÑA_EJEMPLO`: entra a "Mi perfil" con sus datos. Mis pedidos: solo el pedido #0001, sin "Nuevo pedido". Estado de cuenta: el suyo. Historial de servicios: sus jardines. Calificar servicios: solo visitas de sus jardines. "Cerrar sesión" regresa al Login.

## Tarea 62: Módulo 2, Dashboard en memoria

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug --warning-mode all`: BUILD SUCCESSFUL, sin `w:` ni `e:`; `InMemoryDashboardRepository.class` nuevo en `build/`; sin rastro de `TemporaryDashboardRepository` |
| Seis indicadores con las definiciones decididas | OK | `domain/ResumenDia.kt:38-44` |
| Repositorio sin datos propios: combina visitas, pagos, insumos, pedidos y calificaciones | OK | `data/repository/InMemoryDashboardRepository.kt:19, 26` |
| Una sola instancia en `AppModule`; borrado el repositorio temporal | OK | `ui/AppModule.kt:65, 74`; `grep "TemporaryDashboard\|obtenerResumen" java`: 0 |
| ViewModel: `Flow` con `.catch`; un `onX()` por tarjeta | OK | `ui/dashboard/DashboardViewModel.kt:66, 72-83` |
| Fragment: accesos directos (jardines pendientes con `soloPorRegistrar`) | OK | `ui/dashboard/DashboardFragment.kt:40, 42, 45-47` |
| Navegación: acciones del Dashboard | OK | `res/navigation/nav_graph.xml:30, 34, 38, 42` |
| Layout: clics, visibilidad, valores y detalle de actividades | OK | `res/layout/fragment_dashboard.xml` (`@{() -> viewModel.onX()}` en las seis tarjetas; `:271`) |
| `domain/` sin `android.*` | OK | `grep "import android" domain`: 0 |

### Archivos creados
- `app/src/main/tareas/62-dashboard-en-memoria.md`
- `app/src/main/java/com/example/triplejardines7/data/repository/InMemoryDashboardRepository.kt`

### Archivos modificados
- `app/src/main/java/com/example/triplejardines7/domain/ResumenDia.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/DashboardRepository.kt` (`obtenerResumen()` → `observarResumen()`)
- `app/src/main/java/com/example/triplejardines7/ui/AppModule.kt`
- `app/src/main/java/com/example/triplejardines7/ui/dashboard/DashboardViewModel.kt`, `DashboardFragment.kt`
- `app/src/main/res/layout/fragment_dashboard.xml`
- `app/src/main/res/navigation/nav_graph.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/CLAUDE.md`
- `app/src/main/tareas/estados.md`

### Archivos eliminados
- `app/src/main/java/com/example/triplejardines7/data/repository/TemporaryDashboardRepository.kt`

### Desviaciones / notas
- **Detalle nuevo** (`tvActividadesPendientesDetalle`): "Pedidos por despachar: n · Por calificar: m" debajo del total de actividades, sin plurales.
- **Las tarjetas se ocultan** mientras carga o si hay error (`hasResumen`); antes mostraban 0.
- **"Pagos vencidos" cuenta cargos**, no clientes; la tarjeta abre la lista de pagos (decisión de la usuaria).
- Ningún otro módulo cambia (solo se agregan acciones desde el Dashboard). No se probó en el emulador. No se hizo commit.

### Pasos de prueba en el emulador
1. Menú → Resumen del día, con los datos de ejemplo: visitas de hoy 1; jardines pendientes 1 (Jardín Sur, visita de ayer); pagos vencidos 2 o más (la mensualidad del mes pasado de Juan Pérez, el servicio adicional de Ana Gómez y las mensualidades de este mes con fecha límite pasada); insumos bajos 3 (Lavanda, Crisantemo y Tierra preparada); servicios próximos 3; actividades pendientes 2 ("Pedidos por despachar: 2 · Por calificar: 0").
2. Tocar cada tarjeta: Visitas de hoy y Servicios próximos → Agenda; Jardines pendientes → "Visitas por registrar"; Pagos vencidos → Pagos (los vencidos en rojo, mismo número); Insumos bajos → Inventario; Actividades → Pedidos.
3. Registrar la visita atrasada y "Omitir" la calificación; volver al Dashboard: jardines pendientes 0, actividades 3 (por calificar 1).
4. Despachar el pedido #2: actividades baja 1; si deja una planta bajo su mínimo, insumos bajos sube.

## Tarea 61: Módulo 13, Reportes en memoria

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug --warning-mode all`: BUILD SUCCESSFUL, sin `w:` ni `e:`; `InMemoryReporteRepository.class` y `FragmentReporteBindingImpl.java` nuevos en `build/` |
| Periodos de calendario (semana de lunes a domingo) | OK | `domain/Reporte.kt:15` |
| Jardines y jardineros distintos de los registros del periodo | OK | `domain/Reporte.kt:52, 62` |
| Ingresos: cargos pagados en el periodo | OK | `domain/Reporte.kt:55` |
| Insumos distintos con Consumo (sin ventas) | OK | `domain/Reporte.kt:58` |
| Pendientes: programadas con fecha en el periodo | OK | `domain/Reporte.kt:63` |
| Repositorio sin datos propios: combina registros, visitas, pagos y movimientos | OK | `data/repository/InMemoryReporteRepository.kt:19, 25` |
| Una sola instancia en `AppModule` | OK | `ui/AppModule.kt:56, 90` |
| ViewModel: "Este mes" al abrir; recalcula al cambiar de periodo; error; ingresos con formato | OK | `ui/reporte/ReporteViewModel.kt:37, 47, 65, 70` |
| Fragment: opciones del periodo | OK | `ui/reporte/ReporteFragment.kt:37, 39` |
| Layout: rango, progreso, error, filas y seis valores enlazados | OK | `res/layout/fragment_reporte.xml:57, 68, 79, 88, 114, 149, 168, 194, 229, 248, 274, 309` |
| `domain/` sin `android.*` | OK | `grep "import android" domain`: 0 |

### Archivos creados
- `app/src/main/tareas/61-reportes-en-memoria.md`
- `app/src/main/java/com/example/triplejardines7/domain/Reporte.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/ReporteRepository.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/InMemoryReporteRepository.kt`
- `app/src/main/java/com/example/triplejardines7/ui/reporte/ReporteTexto.kt`

### Archivos modificados
- `app/src/main/java/com/example/triplejardines7/ui/AppModule.kt`
- `app/src/main/java/com/example/triplejardines7/ui/reporte/ReporteViewModel.kt`, `ReporteFragment.kt`
- `app/src/main/res/layout/fragment_reporte.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/CLAUDE.md`
- `app/src/main/tareas/estados.md`

### Archivos eliminados
- Ninguno. El módulo 13 no tenía repositorios temporales ni accesos TEMPORAL-DISEÑO.

### Desviaciones / notas
- **Rango visible nuevo** (`tvRango`): "Del ... al ..." debajo del periodo, para saber qué fechas cuenta.
- **Las tres filas de tarjetas** se ocultan mientras carga o si hay error (`hasReporte`), en lugar de envolverlas en un contenedor nuevo.
- **La etiqueta "Insumos consumidos"** no cambia, aunque el número es de insumos distintos (decisión de la usuaria).
- Ningún otro módulo cambia. No se probó en el emulador. No se hizo commit.

### Pasos de prueba en el emulador
1. Menú → Reportes: periodo "Este mes" con su rango ("Del ... 1 ... al ... 31/30 ..."). Con los datos de ejemplo (si hoy es día 5 o más del mes): visitas realizadas 1, jardines atendidos 1, jardineros activos 1 (la visita de Ana Torres de hace 3 días), ingresos $646.50 (la compra del pedido 1, pagada hace 4 días; las mensualidades de ejemplo se pagaron en meses anteriores), insumos consumidos 0 y servicios pendientes 5 (hoy, mañana, en 2 y 3 días y la atrasada de ayer, si caen en el mes).
2. "Hoy": visitas 0, ingresos $0.00, pendientes 1 (la de hoy).
3. Agenda → visita atrasada → Registrar con 2 bultos de tierra preparada → Finalizar. Reportes "Este mes": visitas 2, jardines 2, jardineros 2, insumos 1 y pendientes 4.
4. Pagos → registrar el pago de una mensualidad con fecha de hoy: los ingresos de "Este mes" y "Hoy" suben ese monto.
5. "Este año": el rango va del 1 de enero al 31 de diciembre; los ingresos incluyen las mensualidades pagadas en meses anteriores.

## Tarea 60: Módulo 12, Portafolio en memoria

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug --warning-mode all`: BUILD SUCCESSFUL, sin `w:` ni `e:`; clases nuevas en `build/` (`InMemoryPortafolioRepository`, `PortafolioClienteViewModel`) |
| Trabajo = registro con al menos una foto y con su visita | OK | `domain/Portafolio.kt:18, 29, 32` |
| Orden: destacados primero y luego por fecha | OK | `domain/Portafolio.kt:30, 45` |
| Repositorio: combina registros, visitas y destacados; `Mutex`; registro inexistente o sin fotos | OK | `data/repository/InMemoryPortafolioRepository.kt:24, 31, 33, 35` |
| Una sola instancia en `AppModule` | OK | `ui/AppModule.kt:50, 83` |
| Portafolio: jardines con trabajos; filtros de jardín, servicio y destacados; vacío por filtro | OK | `ui/portafolio/PortafolioViewModel.kt:83, 128-130, 133` |
| Portafolio: destacar y aviso de error | OK | `ui/portafolio/PortafolioViewModel.kt:111`; `ui/portafolio/PortafolioFragment.kt:90, 138` |
| Portafolio: fotos con el logo si faltan; casilla "Solo destacados" | OK | `ui/portafolio/PortafolioFragment.kt:78, 131, 132` |
| Portafolio: layout enlazado (casilla y texto vacío) | OK | `res/layout/fragment_portafolio.xml:78, 106` |
| Fila: "Destacado" y botón ocultos por defecto | OK | `res/layout/item_portafolio.xml:104, 127, 135` |
| Mi jardín: cliente inexistente → error; primer jardín; trabajos por fecha | OK | `ui/portafolio/PortafolioClienteViewModel.kt:67, 81, 100` |
| Mi jardín: layout enlazado (sin jardines, tarjeta, vacío) | OK | `res/layout/fragment_portafolio_cliente.xml:58, 67, 103, 112, 138` |
| Detalle del cliente: "Ver portafolio" | OK | `ui/cliente/ClienteDetalleViewModel.kt:123`; `ui/cliente/ClienteDetalleFragment.kt:71`; `res/layout/fragment_cliente_detalle.xml:164, 169` |
| Navegación: acción nueva y argumento `clienteId` | OK | `res/navigation/nav_graph.xml:313, 405` |
| Borrado el último acceso temporal (de 4 a 0 marcas), sin referencias | OK | `grep -rn "TEMPORAL-DISEÑO\|dev_portafolio\|btnDevPortafolio\|dev_btn_portafolio" java res`: 0; `CLAUDE.md`, "Pendientes de borrado" |
| `domain/` sin `android.*` | OK | `grep "import android" domain`: 0 |

### Archivos creados
- `app/src/main/tareas/60-portafolio-en-memoria.md`
- `app/src/main/java/com/example/triplejardines7/domain/Portafolio.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/PortafolioRepository.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/InMemoryPortafolioRepository.kt`

### Archivos modificados
- `app/src/main/java/com/example/triplejardines7/ui/AppModule.kt`
- `app/src/main/java/com/example/triplejardines7/ui/portafolio/PortafolioViewModel.kt`, `PortafolioFragment.kt`, `PortafolioClienteViewModel.kt`, `PortafolioClienteFragment.kt`
- `app/src/main/res/layout/fragment_portafolio.xml`, `fragment_portafolio_cliente.xml`, `item_portafolio.xml`
- `app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteDetalleViewModel.kt`, `ClienteDetalleFragment.kt`; `app/src/main/res/layout/fragment_cliente_detalle.xml` (módulo 3)
- `app/src/main/res/navigation/nav_graph.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/CLAUDE.md`
- `app/src/main/tareas/estados.md`

### Archivos eliminados
- Ninguno. El módulo 12 no tenía repositorios temporales (`TemporaryX`) que borrar.

### Desviaciones / notas
- **Sin datos de ejemplo:** las fotos son URIs del teléfono y no hay una que sirva en todos los equipos; el portafolio arranca vacío. Para probarlo hace falta tener fotos en la galería del emulador.
- **Cambio en otro módulo (reportado):** módulo 3, botón "Ver portafolio" en el detalle del cliente. El módulo 8 no cambia.
- **Elementos nuevos en las maquetas:** casilla `cbSoloDestacados` en el portafolio general y botón `btnDestacar` en la fila (oculto en la vista del cliente).
- **Fila en "Mi jardín":** como el jardín ya está en la tarjeta de arriba, el título de la fila muestra el tipo de servicio y se oculta `tvServicio`.
- **Adaptador repetido:** cada Fragment tiene su adaptador privado (regla del patrón); el de "Mi jardín" no tiene botón.
- **Fase 5:** ya no queda ningún acceso TEMPORAL-DISEÑO; la limpieza de la fase 5 queda solo como revisión final.
- No se probó en el emulador. No se hizo commit.

### Pasos de prueba en el emulador
1. Menú → Portafolio: "Todavía no hay trabajos con fotos".
2. Agenda → visita atrasada (Jardín Sur) → Registrar con foto de antes y de después → Finalizar (y calificar u omitir). Agenda → visita de hoy (Jardín Central) → Registrar solo con foto de después → Finalizar.
3. Portafolio: los dos trabajos, el más reciente primero; el del Jardín Central con el logo en "Antes".
4. "Destacar" en el del Jardín Sur: sube al primer lugar con "Destacado" y el botón cambia a "Quitar destacado".
5. "Solo destacados": solo el del Jardín Sur. Quitar la casilla y elegir "Poda" (si no se registró poda): "Ningún trabajo coincide con los filtros". Filtro de jardín: solo aparecen Jardín Central y Jardín Sur.
6. Clientes → dueño del Jardín Sur → "Ver portafolio": "Mi jardín" con el Jardín Sur elegido, su dirección y el trabajo con "Destacado", sin botón.
7. Un cliente sin jardines (Ana Gómez) → "Ver portafolio": "Este cliente no tiene jardines".

## Tarea 59: Módulo 11, Valoración de jardineros en memoria

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug --warning-mode all`: BUILD SUCCESSFUL, sin `w:` ni `e:`; clases nuevas en `build/` (`PorCalificarFragment`, `InMemoryCalificacionRepository`) |
| Estrellas con doble vía (adaptador de la librería de DataBinding, sin `BindingAdapter` propio) | OK | `res/layout/fragment_calificar_visita.xml:126`; `FragmentCalificarVisitaBindingImpl.java:70, 588` (generado) |
| Ranking: promedio, luego cantidad y nombre; sin calificaciones al final | OK | `domain/Calificacion.kt:26, 30, 38` |
| Validación: estrellas de 1 a 5; comentario vacío → `null` | OK | `domain/ValidacionCalificacion.kt:18, 20, 31` |
| Repositorio: `Mutex`; ya calificada; solo realizadas; jardinero de la visita | OK | `data/repository/InMemoryCalificacionRepository.kt:49, 55, 59, 62` |
| Calificación de ejemplo con marca | OK | `data/repository/InMemoryCalificacionRepository.kt:28` |
| Una sola instancia en `AppModule` | OK | `ui/AppModule.kt:45, 76` |
| Ranking: posición solo con calificaciones; número por calificar | OK | `ui/calificacion/CalificacionViewModel.kt:76, 79` |
| Ranking: guion, "Sin calificaciones", plural y clic en la fila | OK | `ui/calificacion/CalificacionFragment.kt:98, 102, 104, 114` |
| Ranking: botón "Por calificar (n)" enlazado | OK | `res/layout/fragment_calificacion.xml:78, 79` |
| Por calificar: realizadas sin calificación, de la más reciente a la más antigua | OK | `ui/calificacion/PorCalificarViewModel.kt:80, 81` |
| Calificar: error si no existe, no está realizada o ya se calificó | OK | `ui/calificacion/CalificarVisitaViewModel.kt:97` |
| Calificar: aviso de estrellas que se quita al elegirlas; ya calificada; omitir | OK | `ui/calificacion/CalificarVisitaViewModel.kt:75, 135, 146`; `res/layout/fragment_calificar_visita.xml:138, 156, 179` |
| Calificar: regreso al enviar u omitir | OK | `ui/calificacion/CalificarVisitaFragment.kt:55, 57` |
| Historial: jardinero inexistente → error; sus calificaciones por fecha de visita; visitas realizadas | OK | `ui/calificacion/HistorialJardineroViewModel.kt:79, 89, 102, 105` |
| Historial: layout enlazado (resumen, promedio, estrellas, vacío) | OK | `res/layout/fragment_historial_jardinero.xml:60, 80, 91, 97, 110, 155` |
| Registro de visita abre "Calificar servicio" y sale de la pila | OK | `ui/registro/RegistroVisitaFragment.kt:158`; `res/navigation/nav_graph.xml:169, 171, 172` |
| Navegación: acciones nuevas, pantalla "Por calificar" y argumentos | OK | `res/navigation/nav_graph.xml:237, 241, 247, 253, 502` |
| `rbPromedio` renombrado a `ratingPromedio` | OK | `res/layout/item_calificacion_jardinero.xml:65` |
| Borrados 2 accesos temporales (de 12 a 4 marcas), sin referencias | OK | `grep -rn "TEMPORAL-DISEÑO" java res`: 4 (solo Portafolio); `grep "dev_calificacion\|btnDevCalificar\|btnDevHistorialJardinero\|dev_btn_calificar\|dev_btn_historial_jardinero\|rbPromedio"`: 0; `CLAUDE.md`, "Pendientes de borrado" |
| `domain/` sin `android.*` | OK | `grep "import android" domain`: 0 |

### Archivos creados
- `app/src/main/tareas/59-valoracion-en-memoria.md`
- `app/src/main/java/com/example/triplejardines7/domain/Calificacion.kt`
- `app/src/main/java/com/example/triplejardines7/domain/ValidacionCalificacion.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/CalificacionRepository.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/InMemoryCalificacionRepository.kt`
- `app/src/main/java/com/example/triplejardines7/ui/calificacion/CalificacionTexto.kt`
- `app/src/main/java/com/example/triplejardines7/ui/calificacion/PorCalificarViewModel.kt`, `PorCalificarFragment.kt`
- `app/src/main/res/layout/fragment_por_calificar.xml`, `item_por_calificar.xml`

### Archivos modificados
- `app/src/main/java/com/example/triplejardines7/ui/AppModule.kt`
- `app/src/main/java/com/example/triplejardines7/ui/calificacion/CalificacionViewModel.kt`, `CalificacionFragment.kt`, `CalificarVisitaViewModel.kt`, `CalificarVisitaFragment.kt`, `HistorialJardineroViewModel.kt`, `HistorialJardineroFragment.kt`
- `app/src/main/res/layout/fragment_calificacion.xml`, `fragment_calificar_visita.xml`, `fragment_historial_jardinero.xml`, `item_calificacion_jardinero.xml`, `item_calificacion_visita.xml` (solo el comentario)
- `app/src/main/java/com/example/triplejardines7/ui/registro/RegistroVisitaFragment.kt` (módulo 8)
- `app/src/main/res/navigation/nav_graph.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/CLAUDE.md`
- `app/src/main/tareas/estados.md`

### Archivos eliminados
- Ninguno. El módulo 11 no tenía repositorios temporales (`TemporaryX`) que borrar.

### Desviaciones / notas
- **Pantalla nueva "Visitas por calificar"** (`PorCalificarFragment`): no estaba en las maquetas. Es el segundo camino de captura que eligió la usuaria; se abre con `btnPorCalificar` del Ranking, que ocupa el lugar de los dos botones temporales.
- **Cambio en otro módulo (reportado):** módulo 8. Al finalizar el registro ya no se regresa a la Agenda: se abre "Calificar servicio" y el registro sale de la pila (`popUpTo` inclusive), así que "Enviar", "Omitir" y Atrás regresan a la Agenda. La tarea 56 decía "Sin calificación del cliente al cerrar la visita (módulo 11)"; esta tarea la conecta.
- **"Omitir"** (`btnOmitir`) es nuevo en la maqueta de calificar. El aviso de estrellas (`tvErrorEstrellas`) lo calcula el ViewModel (`errorEstrellas`) y se quita en cuanto se eligen.
- **Fecha del historial:** cada calificación muestra la fecha de su visita (no la de cuando se calificó), para que coincida con el historial de mantenimiento del jardín.
- **Tarjeta "Calificar servicios" del perfil del cliente:** sin conectar hasta la fase 4 (anotado en `CLAUDE.md`).
- No se probó en el emulador. No se hizo commit.

### Pasos de prueba en el emulador
1. Menú → Ranking de jardineros: Ana Torres en 1.º, con 5.0 y "1 calificación". Carlos Ramírez, Luis Méndez y Sofía Herrera con "–" y "Sin calificaciones". Botón "Por calificar (0)".
2. Tocar a Ana Torres: historial con 5.0, "1 calificación", "1 visita realizada" y la visita del Jardín Norte con 5 estrellas y su comentario.
3. Menú → Agenda → visita atrasada de ayer (Luis Méndez, Jardín Sur) → Registrar con un tipo y una actividad → Finalizar: aviso "Visita registrada" y se abre "Calificar servicio" con esa visita.
4. "Enviar calificación" sin estrellas: sale "Elige de 1 a 5 estrellas"; al elegir 4 estrellas el aviso se quita. Escribir un comentario y enviar: aviso "Calificación enviada" y regresa a la Agenda (no al registro).
5. Ranking: Ana Torres 1.º (5.0), Luis Méndez 2.º (4.0, "1 calificación").
6. Agenda → visita de hoy (Carlos Ramírez, Jardín Central) → Registrar → Finalizar → "Omitir": regresa a la Agenda. En el Ranking: "Por calificar (1)".
7. "Por calificar": la visita del Jardín Central con Carlos Ramírez → Calificar con 3 estrellas: regresa a la lista, que queda vacía ("No hay visitas por calificar"); en el Ranking, Carlos 3.º (3.0).
8. Historial de Luis Méndez: la visita del Jardín Sur con 4 estrellas y "1 visita realizada".

## Tarea 58: Módulo 10, Pagos y Contratos en memoria

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug --warning-mode all`: BUILD SUCCESSFUL, sin `w:` ni `e:`; clases nuevas en `build/` con la hora de la compilación (`InMemoryPagoRepository`, `ContratoFormViewModel`, `EstadoCuentaViewModel`) |
| Estado del cargo por fecha; exigibles; adeudo | OK | `domain/Pago.kt:38, 46, 51` |
| Compra a 7 días | OK | `domain/Pago.kt:21` |
| Estado del contrato por fechas (30 días para "por vencer") | OK | `domain/Contrato.kt:13, 27` |
| Mensualidades: una por mes, mismo día del inicio | OK | `domain/Contrato.kt:35, 42` |
| Validación del contrato: visitas 1 a 31; fin posterior al inicio | OK | `domain/ValidacionContrato.kt:16, 31, 40, 47` |
| Validación del pago: cargo obligatorio (mensualidad o compra); fecha no futura | OK | `domain/ValidacionPago.kt:30, 44, 50` |
| Contrato: jardín del mismo cliente; mensualidades antes de guardar | OK | `data/repository/InMemoryContratoRepository.kt:82, 88` |
| Contratos de ejemplo en una sola fuente, con marca | OK | `data/repository/InMemoryContratoRepository.kt:12, 16, 56` |
| Cargos: alta todo o nada; no se paga dos veces ni con fecha futura | OK | `data/repository/InMemoryPagoRepository.kt:60, 78, 81` |
| Cargos de ejemplo con marca (mensualidades pagadas hasta el mes pasado, una vencida) | OK | `data/repository/InMemoryPagoRepository.kt:24, 33, 35` |
| Pedido despachado crea su cargo (módulo 9) | OK | `data/repository/InMemoryPedidoRepository.kt:98, 103` |
| Una sola instancia en `AppModule` | OK | `ui/AppModule.kt:43-45` |
| Pagos: exigibles y adeudo total; filtro por tipo | OK | `ui/pago/PagoViewModel.kt:82, 85, 96` |
| Pagos: navegación y color del estado | OK | `ui/pago/PagoFragment.kt:71, 74, 115` |
| Pagos: adeudo, progreso, error, vacío y botón definitivo | OK | `res/layout/fragment_pago.xml:57, 84, 100, 111, 124` |
| Alta de pago: cliente o cargo inicial; cargos del cliente y tipo; liquidar o servicio pagado | OK | `ui/pago/PagoFormViewModel.kt:98, 162, 164, 177` |
| Alta de pago: fecha sin futuras; selector reenlazado; argumentos opcionales | OK | `ui/pago/PagoFormFragment.kt:93, 134, 181-182` |
| Alta de pago: campos según el tipo; fecha y guardar enlazados | OK | `res/layout/fragment_pago_form.xml:106, 126, 162, 193, 208` |
| Estado de cuenta: contratos activos, totales y navegación | OK | `ui/pago/EstadoCuentaViewModel.kt:81, 94, 107, 111`; `ui/pago/EstadoCuentaFragment.kt:55, 71` |
| Estado de cuenta: layout enlazado | OK | `res/layout/fragment_estado_cuenta.xml:58, 123, 175, 201` |
| Contratos: lista con filtro y navegación | OK | `ui/contrato/ContratoViewModel.kt:74, 99`; `ui/contrato/ContratoFragment.kt:74, 77`; `res/layout/fragment_contrato.xml:75, 88` |
| Alta de contrato: jardines del cliente; número de mensualidades; guardar | OK | `ui/contrato/ContratoFormViewModel.kt:81, 122, 125, 176` |
| Alta de contrato: layout enlazado (jardín, visitas, fechas, aviso, guardar) | OK | `res/layout/fragment_contrato_form.xml:73, 129, 167, 190, 234, 244`; `res/layout/item_contrato.xml:53` |
| Detalle del cliente: contratos activos, adeudo y estado de cuenta | OK | `ui/cliente/ClienteDetalleViewModel.kt:89, 91, 101`; `ui/cliente/ClienteDetalleFragment.kt:70`; `res/layout/fragment_cliente_detalle.xml:190, 229, 243` |
| Navegación: acciones y argumentos | OK | `res/navigation/nav_graph.xml:198, 202, 214, 218, 379, 395, 413` |
| Borrados 3 accesos temporales (de 24 a 12 marcas), sin referencias | OK | `grep -rn "TEMPORAL-DISEÑO" java res`: 12; `grep "dev_pago_to\|dev_contrato_to\|btnDevEstadoCuenta\|btnDevNuevoPago\|btnDevNuevoContrato\|dev_btn_estado_cuenta\|dev_btn_nuevo_pago\|dev_btn_nuevo_contrato"`: 0; `CLAUDE.md`, "Pendientes de borrado" |
| `domain/` sin `android.*` | OK | `grep "import android" domain`: 0 |

### Archivos creados
- `app/src/main/tareas/58-pagos-contratos-en-memoria.md`
- `app/src/main/java/com/example/triplejardines7/domain/Pago.kt`
- `app/src/main/java/com/example/triplejardines7/domain/Contrato.kt`
- `app/src/main/java/com/example/triplejardines7/domain/ValidacionPago.kt`
- `app/src/main/java/com/example/triplejardines7/domain/ValidacionContrato.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/PagoRepository.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/InMemoryPagoRepository.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/ContratoRepository.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/InMemoryContratoRepository.kt`
- `app/src/main/java/com/example/triplejardines7/ui/pago/PagoTexto.kt`
- `app/src/main/java/com/example/triplejardines7/ui/contrato/ContratoTexto.kt`

### Archivos modificados
- `app/src/main/java/com/example/triplejardines7/ui/AppModule.kt`
- `app/src/main/java/com/example/triplejardines7/ui/pago/PagoViewModel.kt`, `PagoFragment.kt`, `PagoFormViewModel.kt`, `PagoFormFragment.kt`, `EstadoCuentaViewModel.kt`, `EstadoCuentaFragment.kt`
- `app/src/main/java/com/example/triplejardines7/ui/contrato/ContratoViewModel.kt`, `ContratoFragment.kt`, `ContratoFormViewModel.kt`, `ContratoFormFragment.kt`
- `app/src/main/res/layout/fragment_pago.xml`, `item_pago.xml`, `fragment_pago_form.xml`, `fragment_estado_cuenta.xml`, `item_estado_cuenta.xml`, `fragment_contrato.xml`, `item_contrato.xml`, `fragment_contrato_form.xml`
- `app/src/main/java/com/example/triplejardines7/data/repository/InMemoryPedidoRepository.kt` (módulo 9)
- `app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteDetalleViewModel.kt`, `ClienteDetalleFragment.kt`; `app/src/main/res/layout/fragment_cliente_detalle.xml` (módulo 3)
- `app/src/main/res/navigation/nav_graph.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/CLAUDE.md`
- `app/src/main/tareas/estados.md`

### Archivos eliminados
- Ninguno. El módulo 10 no tenía repositorios temporales (`TemporaryX`) que borrar.

### Desviaciones / notas
- **Decisión de pagos aclarada:** en la primera ronda se eligió "solo pagos recibidos", que choca con las mensualidades automáticas y el cargo por pedido (también elegidos). Se preguntó otra vez y quedó "cargos con estado".
- **Ajuste a "solo hasta el mes actual":** se aplica solo a las mensualidades. Una compra despachada a fin de mes vence el mes siguiente y, con la regla para todos los cargos, no se habría visto ni contado en el adeudo hasta entonces.
- **Alta de pago distinta de la maqueta:** "Pedido relacionado" se cambió por "Cargo a pagar" (mensualidad o compra); concepto y monto solo se ven para servicio adicional; la fecha usa el selector. `pago_form_pedido` y su ayuda se reemplazaron por `pago_form_cargo`.
- **Campos nuevos en el contrato:** jardín y visitas al mes (`tilJardin`, `tilVisitas`); en la fila del contrato, `tvJardin`. En el detalle del cliente la fila muestra el jardín en lugar del cliente y oculta `tvJardin`.
- **Cambios en otros módulos (reportados):** módulo 9 (el despacho crea el cargo de la compra) y módulo 3 (contratos activos, adeudo y "Ver estado de cuenta" en el detalle del cliente).
- **Sin transacción entre listas:** pedido, inventario y pagos (y contrato y pagos) tienen cada uno su `Mutex`; anotado en `CLAUDE.md` para la versión 2.
- **Cargos de ejemplo:** las mensualidades de los 3 contratos se generan con la misma regla que el alta; se dan por pagadas a tiempo las anteriores al mes actual, menos la última del contrato de Juan Pérez (vencida). Las del mes actual quedan pendientes o vencidas según el día.
- No se probó en el emulador. No se hizo commit.

### Pasos de prueba en el emulador
1. Menú → Pagos: el adeudo total es mayor que 0. Los cargos van del vencimiento más reciente al más antiguo; entre los primeros están "Pedido #0001" (Pagado), el servicio adicional "Retiro de árbol seco" de Ana Gómez ($1,200.00, Vencido) y las mensualidades del mes. No hay mensualidades de meses futuros.
2. Filtro "Compra de plantas": solo "Pedido #0001" (Pagado).
3. Tocar una mensualidad de Juan Pérez: abre su estado de cuenta con su contrato de Riego (Jardín Sur), los totales y sus cargos; la mensualidad vencida sale en rojo.
4. Tocar la mensualidad vencida: abre "Registrar pago" con Juan Pérez, Mensualidad y ese cargo ya elegidos; Guardar: regresa y el cargo sale Pagado; el adeudo baja $800.00.
5. Registrar pago → Servicio adicional sin concepto ni monto: marca los dos. Con "Poda extra" y 350: se guarda como Pagado.
6. Elegir una fecha futura en el selector: no deja (solo hasta hoy).
7. Menú → Contratos: 3 contratos (Vigente, Por vencer en rojo y Vencido). Filtro "Por vencer": solo el de Juan Pérez.
8. Nuevo contrato: Ana Gómez; el menú de jardín está vacío (no tiene jardines). María López → Jardín Central; Riego; 2 visitas; inicio hoy, fin dentro de un año menos un día: "Se generarán 12 mensualidades"; mensualidad 900; Guardar.
9. Pagos: aparece la mensualidad de este mes del contrato nuevo (Pendiente); las otras 11 no se ven todavía.
10. Pedidos → #0002 (Helecho) → Marcar como despachado: en Pagos aparece "Pedido #0002" de Juan Pérez por $240.00, Pendiente, con vencimiento a 7 días.
11. Clientes → María López: contratos activos (Jardín Central, dos contratos si se hizo el paso 8) y su adeudo; "Ver estado de cuenta" abre su estado de cuenta.

## Tarea 57: Módulo 9, Pedidos en memoria

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug --warning-mode all`: BUILD SUCCESSFUL, sin `w:` ni `e:`; clases nuevas en `build/` con la hora de la compilación (`InMemoryPedidoRepository`, `PedidoDetalleViewModel`) |
| Estados en orden; cancelar solo Pendiente | OK | `domain/Pedido.kt:13, 19` |
| Subtotal y total en centavos | OK | `domain/Pedido.kt:28, 39` |
| Planta insuficiente como excepción propia | OK | `domain/Pedido.kt:44` |
| Validación: cliente y al menos una planta; la misma planta se junta | OK | `domain/ValidacionPedido.kt:18, 34` |
| Movimiento Venta con el pedido | OK | `domain/Insumo.kt:43, 56` |
| Descuento por planta en sus insumos, en orden de id, todo o nada | OK | `data/repository/InMemoryInsumoRepository.kt:152, 161, 171, 178` |
| Repositorio: revisa el cliente; congela el precio del catálogo | OK | `data/repository/InMemoryPedidoRepository.kt:59, 66` |
| Repositorio: descuenta el inventario antes de despachar; cancelar solo Pendiente | OK | `data/repository/InMemoryPedidoRepository.kt:87, 98` |
| Del más reciente al más antiguo; datos de ejemplo con marca | OK | `data/repository/InMemoryPedidoRepository.kt:28, 111` |
| Una sola instancia en `AppModule` | OK | `ui/AppModule.kt:39, 63` |
| Lista: pedidos con su cliente; filtro por estado | OK | `ui/pedido/PedidoViewModel.kt:79, 91` |
| Lista: navegación y color del estado | OK | `ui/pedido/PedidoFragment.kt:72, 76, 118` |
| Lista: progreso, error, vacío y botón definitivo | OK | `res/layout/fragment_pedido.xml:48, 64, 75, 88` |
| Alta: existencia de cada planta para el aviso; líneas unidas; guardar con `llamadaSegura` | OK | `ui/pedido/PedidoFormViewModel.kt:97, 117, 129, 156` |
| Alta: aviso de existencia y Quitar en la línea; error sin plantas | OK | `ui/pedido/PedidoFormFragment.kt:89, 149, 151`; `res/layout/item_detalle_pedido.xml:35, 56` |
| Alta: layout enlazado (vacío, cantidad, agregar, total, guardar) | OK | `res/layout/fragment_pedido_form.xml:89, 104, 151, 161, 195, 211` |
| Detalle: se actualiza solo; avance y cancelación con confirmación | OK | `ui/pedido/PedidoDetalleViewModel.kt:92, 110, 117, 122`; `ui/pedido/PedidoDetalleFragment.kt:84` |
| Detalle: existencia insuficiente con el nombre de la planta | OK | `ui/pedido/PedidoDetalleViewModel.kt:142`; `ui/pedido/PedidoDetalleFragment.kt:69` |
| Detalle: botones según el estado | OK | `res/layout/fragment_pedido_detalle.xml:60, 86, 190, 192, 206` |
| Inventario: ventas con "Pedido #0000" | OK | `ui/insumo/HistorialInsumoFragment.kt:118` |
| Navegación: acciones y argumento `pedidoId` | OK | `res/navigation/nav_graph.xml:176, 180, 285` |
| Borrados 2 accesos temporales (de 32 a 24 marcas), sin referencias | OK | `grep -rn "TEMPORAL-DISEÑO" java res`: 24; `grep "dev_pedido_to\|btnDevNuevoPedido\|btnDevDetallePedido\|dev_btn_nuevo_pedido\|dev_btn_detalle_pedido"`: 0; `CLAUDE.md`, "Pendientes de borrado" |
| `domain/` sin `android.*` | OK | `grep "import android" domain`: 0 |

### Archivos creados
- `app/src/main/tareas/57-pedidos-en-memoria.md`
- `app/src/main/java/com/example/triplejardines7/domain/Pedido.kt`
- `app/src/main/java/com/example/triplejardines7/domain/ValidacionPedido.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/PedidoRepository.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/InMemoryPedidoRepository.kt`
- `app/src/main/java/com/example/triplejardines7/ui/pedido/PedidoTexto.kt`

### Archivos modificados
- `app/src/main/java/com/example/triplejardines7/ui/AppModule.kt`
- `app/src/main/java/com/example/triplejardines7/ui/pedido/PedidoViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/pedido/PedidoFragment.kt`
- `app/src/main/java/com/example/triplejardines7/ui/pedido/PedidoFormViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/pedido/PedidoFormFragment.kt`
- `app/src/main/java/com/example/triplejardines7/ui/pedido/PedidoDetalleViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/pedido/PedidoDetalleFragment.kt`
- `app/src/main/res/layout/fragment_pedido.xml`
- `app/src/main/res/layout/item_pedido.xml`
- `app/src/main/res/layout/fragment_pedido_form.xml`
- `app/src/main/res/layout/fragment_pedido_detalle.xml`
- `app/src/main/res/layout/item_detalle_pedido.xml`
- `app/src/main/java/com/example/triplejardines7/domain/Insumo.kt` (módulo 6)
- `app/src/main/java/com/example/triplejardines7/data/repository/InsumoRepository.kt` (módulo 6)
- `app/src/main/java/com/example/triplejardines7/data/repository/InMemoryInsumoRepository.kt` (módulo 6)
- `app/src/main/java/com/example/triplejardines7/ui/insumo/InsumoTexto.kt` (módulo 6)
- `app/src/main/java/com/example/triplejardines7/ui/insumo/HistorialInsumoFragment.kt` (módulo 6)
- `app/src/main/res/layout/item_movimiento_insumo.xml` (módulo 6, solo el comentario)
- `app/src/main/res/navigation/nav_graph.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/CLAUDE.md`
- `app/src/main/tareas/estados.md`

### Archivos eliminados
- Ninguno. El módulo 9 no tenía repositorio temporal (`TemporaryX`) que borrar.

### Desviaciones / notas
- **Cambios en el módulo 6 (reportados):** tipo de movimiento nuevo Venta (aparece en el filtro del historial), `pedidoId` en el movimiento y `descontarPlantas`. La fila del historial usa `tvVisita` para mostrar el origen: la visita de un consumo o el pedido de una venta. `HistorialInsumoViewModel` no cambió (la lista de la tarea decía que sí; no hizo falta).
- **Botón "Cancelar pedido" nuevo** en el detalle (la maqueta solo tenía "Cambiar estado"). "Cambiar estado" muestra el siguiente paso: "Marcar como despachado" o "Marcar como entregado", y se oculta en los entregados y cancelados.
- **Insumos en la misma pantalla del alta:** como en el registro de visitas (tarea 56), se agregaron el menú de planta, la cantidad y "Quitar" en cada línea; `item_detalle_pedido.xml` tiene `tvAviso` y `btnQuitar`, que solo se ven en el alta.
- **Precio del catálogo en el repositorio:** el alta calcula el total con el precio que ve, pero el repositorio vuelve a poner el del catálogo al guardar; si cambia en ese momento, gana el del catálogo.
- **Sin transacción entre listas:** inventario y pedidos tienen su propio `Mutex`; anotado en `CLAUDE.md` para la versión 2.
- **Pedido entregado de ejemplo** sin movimiento en el inventario (es dato de ejemplo).
- Sin pago (módulo 10). No se probó en el emulador. No se hizo commit.

### Pasos de prueba en el emulador
1. Menú → Pedidos: 3 pedidos, el más reciente arriba: #0003 de Ana Gómez (Crisantemo, Pendiente), #0002 de Juan Pérez (Helecho, Pendiente) y #0001 de María López (Entregado, $646.50).
2. Filtro "Pendiente": solo #0003 y #0002.
3. Abrir #0003 → Marcar como despachado → Confirmar: "No hay existencia suficiente de Crisantemo en el inventario"; sigue Pendiente.
4. Abrir #0002 → Marcar como despachado → Confirmar: pasa a Despachado; "Cancelar pedido" desaparece y el botón dice "Marcar como entregado".
5. Inventario: Helecho con 6 piezas. Ver movimientos: Venta de -2 piezas con "Pedido #0002".
6. Nuevo pedido sin datos → Guardar: marca cliente y "Agrega al menos una planta". Elegir María López; Bugambilia 2 y Lavanda 4: en Lavanda sale "Hay 3 en inventario; se revisa al despachar". El total suma $360.00 + $382.00 = $742.00.
7. Guardar: aparece arriba como #0004, Pendiente.
8. Abrir #0004 → Cancelar pedido → Confirmar: queda Cancelado (en rojo) y sin botones.

## Tarea 56: Módulo 8, Registro de visitas en memoria

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug --warning-mode all`: BUILD SUCCESSFUL, sin `w:` ni `e:`; clases nuevas en `build/` con la hora de la compilación (`InMemoryRegistroVisitaRepository`, `RegistroVisitaViewModel`) |
| Tipos de servicio y checklist fijos por tipo | OK | `domain/RegistroVisita.kt:6, 16, 36` |
| Existencia insuficiente como excepción propia | OK | `domain/RegistroVisita.kt:58` |
| Hoy o atrasadas se registran; atrasada = programada antes de hoy | OK | `domain/Visita.kt:24, 28` |
| Validación: tipo obligatorio y al menos una actividad de ese tipo | OK | `domain/ValidacionRegistroVisita.kt:23, 27` |
| Insumos repetidos se suman | OK | `domain/ValidacionRegistroVisita.kt:50` |
| Consumo todo o nada, con la visita en el movimiento | OK | `data/repository/InMemoryInsumoRepository.kt:129, 137, 146` |
| Marcar realizada solo si se puede registrar | OK | `data/repository/InMemoryVisitaRepository.kt:100` |
| Visita atrasada de ejemplo (ayer) | OK | `data/repository/InMemoryVisitaRepository.kt:42` (dentro del bloque `DATOS-EJEMPLO`) |
| Registro: sin doble registro; revisa la visita; descuenta y marca realizada | OK | `data/repository/InMemoryRegistroVisitaRepository.kt:48, 55, 60, 63` |
| Registro de ejemplo con marca | OK | `data/repository/InMemoryRegistroVisitaRepository.kt:28` |
| Una sola instancia en `AppModule` | OK | `ui/AppModule.kt:34, 56` |
| Agenda: atrasadas marcadas; "Registrar" solo si se puede; modo "por registrar" | OK | `ui/visita/VisitaViewModel.kt:108, 118, 149`; `ui/visita/VisitaFragment.kt:87, 164, 166, 197` |
| Agenda: título y vacío según el modo; marca y botón en la fila | OK | `res/layout/fragment_visita.xml:26, 73`; `res/layout/item_visita.xml:25, 69` |
| Registro: carga solo visitas que se pueden registrar | OK | `ui/registro/RegistroVisitaViewModel.kt:155` |
| Registro: al cambiar de tipo se quitan las actividades del anterior | OK | `ui/registro/RegistroVisitaViewModel.kt:169, 171` |
| Registro: la cantidad no pasa la existencia (menos lo ya agregado) | OK | `ui/registro/RegistroVisitaViewModel.kt:201` |
| Registro: finaliza con `llamadaSegura`; existencia insuficiente con aviso | OK | `ui/registro/RegistroVisitaViewModel.kt:254, 260`; `ui/registro/RegistroVisitaFragment.kt:144` |
| Registro: casillas sin avisos falsos al reciclar; fotos con permiso permanente | OK | `ui/registro/RegistroVisitaFragment.kt:52, 58, 130, 209` |
| Registro: layout enlazado (estado, checklist, insumos, observaciones, fotos, finalizar) | OK | `res/layout/fragment_registro_visita.xml:62, 164, 179, 206, 257, 267, 298, 327, 364, 402`; `res/layout/item_insumo_utilizado.xml:28` |
| Inventario: consumos con "Visita: jardín" | OK | `ui/insumo/HistorialInsumoViewModel.kt:25, 68`; `ui/insumo/HistorialInsumoFragment.kt:113` |
| Jardín: historial de mantenimiento de sus visitas y texto si no hay | OK | `ui/jardin/JardinDetalleViewModel.kt:72, 86`; `ui/jardin/JardinDetalleFragment.kt:47, 93`; `res/layout/fragment_jardin_detalle.xml:184` |
| Navegación: registro con `visitaId`; Agenda con `soloPorRegistrar`; tarjeta del menú a la Agenda | OK | `res/navigation/nav_graph.xml:132, 137, 164, 320, 324` |
| Marcas TEMPORAL-DISEÑO sin cambios (32) | OK | `grep -rn "TEMPORAL-DISEÑO" java res`: 32 (el módulo 8 no tenía accesos temporales) |
| `domain/` sin `android.*` | OK | `grep "import android" domain`: 0 |

### Archivos creados
- `app/src/main/tareas/56-registro-visitas-en-memoria.md`
- `app/src/main/java/com/example/triplejardines7/domain/RegistroVisita.kt`
- `app/src/main/java/com/example/triplejardines7/domain/ValidacionRegistroVisita.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/RegistroVisitaRepository.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/InMemoryRegistroVisitaRepository.kt`
- `app/src/main/java/com/example/triplejardines7/ui/registro/ServicioTexto.kt`

### Archivos modificados
- `app/src/main/java/com/example/triplejardines7/domain/Visita.kt`
- `app/src/main/java/com/example/triplejardines7/ui/AppModule.kt`
- `app/src/main/java/com/example/triplejardines7/ui/registro/RegistroVisitaViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/registro/RegistroVisitaFragment.kt`
- `app/src/main/res/layout/fragment_registro_visita.xml`
- `app/src/main/res/layout/item_insumo_utilizado.xml`
- `app/src/main/java/com/example/triplejardines7/data/repository/VisitaRepository.kt` (módulo 7)
- `app/src/main/java/com/example/triplejardines7/data/repository/InMemoryVisitaRepository.kt` (módulo 7)
- `app/src/main/java/com/example/triplejardines7/ui/visita/VisitaViewModel.kt` (módulo 7)
- `app/src/main/java/com/example/triplejardines7/ui/visita/VisitaFragment.kt` (módulo 7)
- `app/src/main/res/layout/fragment_visita.xml` (módulo 7)
- `app/src/main/res/layout/item_visita.xml` (módulo 7)
- `app/src/main/java/com/example/triplejardines7/data/repository/InsumoRepository.kt` (módulo 6)
- `app/src/main/java/com/example/triplejardines7/data/repository/InMemoryInsumoRepository.kt` (módulo 6)
- `app/src/main/java/com/example/triplejardines7/ui/insumo/HistorialInsumoViewModel.kt` (módulo 6)
- `app/src/main/java/com/example/triplejardines7/ui/insumo/HistorialInsumoFragment.kt` (módulo 6)
- `app/src/main/res/layout/item_movimiento_insumo.xml` (módulo 6, solo el comentario)
- `app/src/main/java/com/example/triplejardines7/ui/jardin/JardinDetalleViewModel.kt` (módulo 4)
- `app/src/main/java/com/example/triplejardines7/ui/jardin/JardinDetalleFragment.kt` (módulo 4)
- `app/src/main/res/layout/fragment_jardin_detalle.xml` (módulo 4)
- `app/src/main/res/navigation/nav_graph.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/CLAUDE.md`
- `app/src/main/tareas/estados.md`

### Archivos eliminados
- Ninguno.

### Desviaciones / notas
- **Cambios en otros módulos (reportados):** módulo 7 (la Agenda muestra las atrasadas, "Registrar" y el modo "por registrar"; `marcarRealizada`), módulo 6 (`registrarConsumo` y la visita en el historial) y módulo 4 (historial de mantenimiento del jardín). Son los enlaces que la referencia pide entre estos módulos.
- **Decisión de la tarea 55 cambiada:** la Agenda ya no oculta las visitas atrasadas; salen primero (son las de fecha más antigua) y marcadas en rojo.
- **Tarjeta del menú:** `action_menu_to_registro_visita` ahora lleva a la Agenda con `soloPorRegistrar = true`, sin tocar `MenuFragment` ni `MenuViewModel`. El registro siempre necesita una visita.
- **Insumos en la misma pantalla:** la maqueta solo tenía el botón "Agregar insumo"; se agregaron el menú de insumo, la cantidad y "Quitar" en cada fila (`btnQuitar`, nuevo en `item_insumo_utilizado.xml`). El menú solo muestra insumos con existencia.
- **Tres listas sin transacción:** el registro revisa la visita, descuenta los insumos y la marca realizada. Si la visita cambiara justo entre esos pasos, el inventario quedaría descontado; en la versión 2 con Room irá en una sola transacción. Anotado en `CLAUDE.md`.
- **Registro de ejemplo:** la visita realizada de ejemplo (Jardín Norte, hace 3 días) tiene un registro sin insumos ni fotos, para que el historial del jardín no salga vacío.
- **"Registrar" en su propia línea:** con Cancelar y Reasignar no cabían tres botones en una fila en teléfonos angostos.
- Sin calificación al cerrar (módulo 11) ni portafolio (módulo 12). No se probó en el emulador. No se hizo commit.

### Pasos de prueba en el emulador
1. Menú → Agenda: la primera visita es la de ayer (Jardín Sur, Luis Méndez) con "Atrasada" y "Registrar". La de hoy también tiene "Registrar"; las de días siguientes, no.
2. Menú → Registro de visitas: título "Visitas por registrar", solo la de ayer y la de hoy.
3. Registrar la de ayer → Finalizar sin datos: marca el tipo de servicio. Elegir Mantenimiento general sin marcar actividades: "Marca al menos una actividad realizada".
4. Marcar Corte de pasto y Deshierbe. Cambiar a Poda y volver: las casillas se desmarcan.
5. Insumo Tierra preparada (hay 6 bultos), cantidad 7 → Agregar: "Solo hay 6 bultos disponibles". Con 2 → aparece en la lista; "Quitar" lo borra; agregarlo de nuevo.
6. Elegir foto de antes y de después desde la galería: se ven en sus tarjetas.
7. Finalizar: "Visita registrada" y regresa; la visita ya no está en la Agenda.
8. Inventario: Tierra preparada con 4 bultos. Ver movimientos: arriba un Consumo de -2 bultos con "Visita: Jardín Sur".
9. Clientes → Juan Pérez → Ver jardines → Jardín Sur: el historial muestra el registro de hoy (Mantenimiento general, Luis Méndez). Jardín Norte muestra el registro de ejemplo de hace 3 días.

## Tarea 55: Módulo 7, Agenda de visitas en memoria

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug --warning-mode all`: BUILD SUCCESSFUL, sin `w:` ni `e:`; clases nuevas en `build/` con la hora de la compilación (`InMemoryVisitaRepository`, `InMemoryJardineroRepository`) |
| Estados Programada, Realizada y Cancelada | OK | `domain/Visita.kt:8` |
| Horario ocupado como excepción propia | OK | `domain/Visita.kt:25` |
| Zonas comparadas sin mayúsculas ni espacios | OK | `domain/Jardinero.kt:13` |
| Validación: obligatorios; fecha u hora pasadas | OK | `domain/ValidacionVisita.kt:8, 28, 37, 43` |
| Jardineros de ejemplo con marca | OK | `data/repository/InMemoryJardineroRepository.kt:15` |
| Repositorio: revisa fecha pasada, jardín y jardinero | OK | `data/repository/InMemoryVisitaRepository.kt:55, 58, 61` |
| Repositorio: horario ocupado en alta y reasignación | OK | `data/repository/InMemoryVisitaRepository.kt:67, 85, 109` |
| Repositorio: solo se reasignan o cancelan visitas programadas; cancelar conserva la visita | OK | `data/repository/InMemoryVisitaRepository.kt:93, 99` |
| Visitas de ejemplo con marca, relativas a hoy | OK | `data/repository/InMemoryVisitaRepository.kt:29` |
| Todos los jardines (módulo 4) | OK | `data/repository/JardinRepository.kt:11`; `data/repository/InMemoryJardinRepository.kt:53` |
| Una sola instancia de cada repositorio en `AppModule` | OK | `ui/AppModule.kt:28-30, 47` |
| Agenda: 4 `Flow` combinados; solo programadas de hoy en adelante | OK | `ui/visita/VisitaViewModel.kt:89, 100` |
| Agenda: filtro por zona y cancelación con `llamadaSegura` | OK | `ui/visita/VisitaViewModel.kt:125, 140` |
| Agenda: `ListAdapter`, confirmación al cancelar, navegación | OK | `ui/visita/VisitaFragment.kt:77, 79, 105, 124` |
| Agenda: progreso, error, vacío, botón definitivo y botones por fila | OK | `res/layout/fragment_visita.xml:48, 64, 75, 88`; `res/layout/item_visita.xml:64, 73` |
| Alta: jardín inicial desde el detalle del jardín | OK | `ui/visita/VisitaFormViewModel.kt:109`; `ui/visita/VisitaFormFragment.kt:197` |
| Alta: evento del selector con el valor envuelto (abre aunque no haya fecha) | OK | `ui/visita/VisitaFormViewModel.kt:34` |
| Alta: solo fechas de hoy en adelante; selectores reenlazados al girar | OK | `ui/visita/VisitaFormFragment.kt:88-89, 136` |
| Alta: valida y marca horario ocupado en el jardinero | OK | `ui/visita/VisitaFormViewModel.kt:154, 168`; `ui/visita/VisitaFormFragment.kt:98` |
| Alta: zona del jardín sin editar; fecha, hora y guardar enlazados | OK | `res/layout/fragment_visita_form.xml:86, 125, 149, 190` |
| Reasignar: solo programadas; jardineros de la zona o todos | OK | `ui/visita/ReasignarVisitaViewModel.kt:91, 104, 132` |
| Reasignar: ayuda según la zona; confirmar enlazado | OK | `res/layout/fragment_reasignar_visita.xml:61, 146, 164` |
| Jardín: "Programar visita" con `Event` y navegación | OK | `ui/jardin/JardinDetalleViewModel.kt:58`; `ui/jardin/JardinDetalleFragment.kt:43`; `res/layout/fragment_jardin_detalle.xml:193` |
| Navegación: acciones, `jardinId` con `-1L` y `visitaId` | OK | `res/navigation/nav_graph.xml:124, 128, 142, 375, 430` |
| Borrados 2 accesos temporales (de 40 a 32 marcas), sin referencias | OK | `grep -rn "TEMPORAL-DISEÑO" java res`: 32; `grep "dev_visita_to\|btnDevNuevaVisita\|btnDevReasignarVisita\|dev_btn_nueva_visita\|dev_btn_reasignar_visita"`: 0; `CLAUDE.md`, "Pendientes de borrado" |
| `domain/` sin `android.*` | OK | `grep "import android" domain`: 0 |

### Archivos creados
- `app/src/main/tareas/55-agenda-en-memoria.md`
- `app/src/main/java/com/example/triplejardines7/domain/Jardinero.kt`
- `app/src/main/java/com/example/triplejardines7/domain/Visita.kt`
- `app/src/main/java/com/example/triplejardines7/domain/ValidacionVisita.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/JardineroRepository.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/InMemoryJardineroRepository.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/VisitaRepository.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/InMemoryVisitaRepository.kt`
- `app/src/main/java/com/example/triplejardines7/ui/visita/VisitaTexto.kt`

### Archivos modificados
- `app/src/main/java/com/example/triplejardines7/ui/AppModule.kt`
- `app/src/main/java/com/example/triplejardines7/ui/visita/VisitaViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/visita/VisitaFragment.kt`
- `app/src/main/java/com/example/triplejardines7/ui/visita/VisitaFormViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/visita/VisitaFormFragment.kt`
- `app/src/main/java/com/example/triplejardines7/ui/visita/ReasignarVisitaViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/visita/ReasignarVisitaFragment.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/JardinRepository.kt` (módulo 4)
- `app/src/main/java/com/example/triplejardines7/data/repository/InMemoryJardinRepository.kt` (módulo 4)
- `app/src/main/java/com/example/triplejardines7/ui/jardin/JardinDetalleViewModel.kt` (módulo 4)
- `app/src/main/java/com/example/triplejardines7/ui/jardin/JardinDetalleFragment.kt` (módulo 4)
- `app/src/main/res/layout/fragment_visita.xml`
- `app/src/main/res/layout/item_visita.xml`
- `app/src/main/res/layout/fragment_visita_form.xml`
- `app/src/main/res/layout/fragment_reasignar_visita.xml`
- `app/src/main/res/layout/fragment_jardin_detalle.xml` (módulo 4)
- `app/src/main/res/navigation/nav_graph.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/CLAUDE.md`
- `app/src/main/tareas/estados.md`

### Archivos eliminados
- Ninguno. El módulo 7 no tenía repositorio temporal (`TemporaryX`) que borrar.

### Desviaciones / notas
- **Cambios en el módulo 4 (reportados):** `JardinRepository` tiene `observarTodosLosJardines()` (la Agenda muestra jardines de todos los clientes) y el botón "Programar visita" del detalle del jardín abre el alta con ese jardín. No cambia nada más del módulo 4.
- **Jardineros sin usuarios:** `Jardinero` y `InMemoryJardineroRepository` son provisionales hasta la fase 4 (decisión de hoy). No llevan la marca TEMPORAL-DISEÑO porque no son accesos de diseño; quedan anotados en "Notas para conectar módulos" de `CLAUDE.md`.
- **`ErrorCampo` sin cambios:** la fecha u hora pasadas usan `FORMATO_INVALIDO` con su propio texto, y el horario ocupado es un estado aparte del formulario. Agregar valores a `ErrorCampo` habría obligado a tocar el `when` del alta de cliente (módulo 3).
- **Zona en el alta:** se muestra la del jardín sin poder editarla (la maqueta la tenía como menú desplegable). La zona de la visita es la del jardín (tarea 52).
- **Cancelar:** botón nuevo en cada fila, con confirmación (no estaba en la maqueta). La visita cancelada se conserva con su estado.
- **Choque de horario:** solo por la misma fecha y hora exactas; las visitas no tienen duración.
- **Visita de hoy ya pasada:** la de ejemplo de las 09:00 sigue en la Agenda todo el día (la lista filtra por fecha, no por hora), porque aún no se registra (módulo 8).
- No se probó en el emulador. No se hizo commit.

### Pasos de prueba en el emulador
1. Menú → Agenda: 4 visitas (hoy, mañana, en 2 y en 3 días), con jardín, cliente, jardinero y zona.
2. Filtro "Centro": 2 visitas (Carlos y Sofía). "Todas": las 4.
3. Reasignar la visita de hoy (Carlos, Centro): se propone solo Sofía Herrera. Confirmar: la fila muestra a Sofía. En la del Jardín Norte (Ana) no hay otros en la zona: la ayuda dice que se muestran todos.
4. Cancelar la visita de mañana → Cancelar visita: sale de la lista y aparece "Visita cancelada".
5. Nueva visita sin datos → Guardar: marca jardín, fecha, hora y jardinero. Elegir hoy y una hora que ya pasó: "Esa hora de hoy ya pasó".
6. Programar Jardín Sur con Luis Méndez en 2 días a las 08:00: "El jardinero ya tiene una visita a esa fecha y hora". Con las 09:00 se guarda y aparece en la Agenda.
7. Clientes → María López → Ver jardines → Jardín Central → Programar visita: el alta abre con el jardín y la zona Centro ya puestos. Al guardar, regresa al detalle del jardín.
8. Girar la pantalla con el selector de fecha abierto y elegir una fecha: el campo la muestra.

## Tarea 54: Módulo 6, Inventario en memoria

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug --warning-mode all`: BUILD SUCCESSFUL, sin `w:` ni `e:`; las clases nuevas están en `build/` (`FragmentMovimientoInsumoBinding`, `InMemoryInsumoRepository`) |
| Tipos de insumo, unidades y movimientos como `enum` | OK | `domain/Insumo.kt:6, 16, 38` |
| Stock bajo: existencia menor que el mínimo | OK | `domain/Insumo.kt:34` |
| Disponibilidad: mayor que 0 disponible, si no agotada | OK | `domain/Insumo.kt:57, 62` |
| Cantidades enteras de hasta 6 dígitos, sin signo | OK | `domain/ValidacionInsumo.kt:13` (expresión revisada: `\\d`) |
| Alta: planta obligatoria solo con tipo planta | OK | `domain/ValidacionInsumo.kt:35, 41` |
| Movimiento: entrada mayor que 0; ajuste distinto de la existencia | OK | `domain/ValidacionInsumo.kt:75, 79` |
| Repositorio: existencia por planta (suma de insumos ligados) | OK | `data/repository/InMemoryInsumoRepository.kt:72` |
| Repositorio: no liga plantas que no existen | OK | `data/repository/InMemoryInsumoRepository.kt:97` |
| Repositorio: existencia inicial como entrada | OK | `data/repository/InMemoryInsumoRepository.kt:103` |
| Repositorio: existencia y movimiento en una sola operación; rechaza movimientos sin cambio | OK | `data/repository/InMemoryInsumoRepository.kt:127, 136` |
| Historial del más reciente al más antiguo | OK | `data/repository/InMemoryInsumoRepository.kt:155` |
| Datos de ejemplo con marca | OK | `data/repository/InMemoryInsumoRepository.kt:31, 158` |
| Una sola instancia en `AppModule`, con el repositorio de plantas | OK | `ui/AppModule.kt:22, 36` |
| Lista: `Flow` con `.catch`, `ListAdapter`, stock bajo por fila | OK | `ui/insumo/InsumoViewModel.kt:52`; `ui/insumo/InsumoFragment.kt:78, 105`; `res/layout/item_insumo.xml:43, 49` |
| Lista: progreso, error, vacío y botones definitivos | OK | `res/layout/fragment_insumo.xml:31, 47, 58, 71, 81` |
| Movimiento: entrada o ajuste con `checked` enlazado; pista según el tipo | OK | `res/layout/fragment_movimiento_insumo.xml:93, 101, 113-114, 123` |
| Movimiento: valida y guarda con `llamadaSegura`; se cierra al guardar | OK | `ui/insumo/MovimientoInsumoViewModel.kt:91, 100`; `ui/insumo/MovimientoInsumoFragment.kt:53, 63` |
| Alta: tipo, unidad y planta con `setSimpleItems`; texto restaurado desde el ViewModel | OK | `ui/insumo/InsumoFormFragment.kt:50, 54, 64, 69, 72, 75` |
| Alta: campo de unidad nuevo; planta solo con tipo planta; 3 campos con doble vía | OK | `res/layout/fragment_insumo_form.xml:68, 90, 113, 156, 175, 197` |
| Alta: guarda con `llamadaSegura` | OK | `ui/insumo/InsumoFormViewModel.kt:102` |
| Historial: movimientos con nombre del insumo; filtro funcional | OK | `ui/insumo/HistorialInsumoViewModel.kt:58, 74` |
| Historial: cantidad con signo y color, "Sin usuario", visita oculta | OK | `ui/insumo/HistorialInsumoFragment.kt:109, 112, 113` |
| Historial: progreso, error y vacío | OK | `res/layout/fragment_historial_insumo.xml:48, 64, 75` |
| Catálogo: disponibilidad en la lista y el detalle, se actualiza sola | OK | `ui/planta/PlantaViewModel.kt:64-65`; `ui/planta/PlantaDetalleViewModel.kt:66`; `ui/planta/PlantaFragment.kt:114`; `ui/planta/PlantaDetalleFragment.kt:54`; `res/layout/fragment_planta_detalle.xml:115` |
| Navegación: 3 acciones y destino `<dialog>` con `insumoId` | OK | `res/navigation/nav_graph.xml:104, 108, 112, 396, 403` |
| Borrados 2 accesos temporales (de 48 a 40 marcas), sin referencias | OK | `grep -rn "TEMPORAL-DISEÑO" java res`: 40; `grep "dev_insumo\|btnDevNuevoInsumo\|dev_btn_historial_insumo\|dev_btn_nuevo_insumo"`: 0; `CLAUDE.md`, "Pendientes de borrado" |
| `domain/` sin `android.*` | OK | `grep "import android" domain`: 0 |

### Archivos creados
- `app/src/main/tareas/54-inventario-en-memoria.md`
- `app/src/main/java/com/example/triplejardines7/domain/Insumo.kt`
- `app/src/main/java/com/example/triplejardines7/domain/ValidacionInsumo.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/InsumoRepository.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/InMemoryInsumoRepository.kt`
- `app/src/main/java/com/example/triplejardines7/ui/insumo/InsumoTexto.kt`
- `app/src/main/java/com/example/triplejardines7/ui/insumo/MovimientoInsumoFragment.kt`
- `app/src/main/java/com/example/triplejardines7/ui/insumo/MovimientoInsumoViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/planta/DisponibilidadTexto.kt`
- `app/src/main/res/layout/fragment_movimiento_insumo.xml`

### Archivos modificados
- `app/src/main/java/com/example/triplejardines7/ui/AppModule.kt`
- `app/src/main/java/com/example/triplejardines7/ui/insumo/InsumoViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/insumo/InsumoFragment.kt`
- `app/src/main/java/com/example/triplejardines7/ui/insumo/InsumoFormViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/insumo/InsumoFormFragment.kt`
- `app/src/main/java/com/example/triplejardines7/ui/insumo/HistorialInsumoViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/insumo/HistorialInsumoFragment.kt`
- `app/src/main/java/com/example/triplejardines7/ui/planta/PlantaViewModel.kt` (módulo 5)
- `app/src/main/java/com/example/triplejardines7/ui/planta/PlantaFragment.kt` (módulo 5)
- `app/src/main/java/com/example/triplejardines7/ui/planta/PlantaDetalleViewModel.kt` (módulo 5)
- `app/src/main/java/com/example/triplejardines7/ui/planta/PlantaDetalleFragment.kt` (módulo 5)
- `app/src/main/res/layout/fragment_insumo.xml`
- `app/src/main/res/layout/item_insumo.xml`
- `app/src/main/res/layout/fragment_insumo_form.xml`
- `app/src/main/res/layout/fragment_historial_insumo.xml`
- `app/src/main/res/layout/item_movimiento_insumo.xml`
- `app/src/main/res/layout/item_planta.xml` (módulo 5)
- `app/src/main/res/layout/fragment_planta_detalle.xml` (módulo 5)
- `app/src/main/res/navigation/nav_graph.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/CLAUDE.md`
- `app/src/main/tareas/estados.md`

### Archivos eliminados
- Ninguno. El módulo 6 no tenía repositorio temporal (`TemporaryX`) que borrar.

### Desviaciones / notas
- **Cambios en el módulo 5 (reportados):** la lista y el detalle del catálogo reciben también el repositorio de insumos para mostrar "Disponible" (color primario) o "Agotada" (color de error). La lista ahora trabaja con `FilaPlanta` (planta + disponibilidad). Se agregó `ui/planta/DisponibilidadTexto.kt`, que no estaba en la primera versión de la tarea (ya está en su lista).
- **Ajuste por conteo:** se escribe la existencia contada, no la diferencia, para no pedir números negativos. Es la recomendación de la tarea y se puede cambiar.
- **Planta sin insumo:** sale "Agotada". Si se prefiere ocultar la disponibilidad de las plantas que no están en el inventario, es un cambio pequeño en `PlantaViewModel` y `PlantaDetalleViewModel`.
- **Campo de unidad nuevo** en el alta (`tilUnidad`, `etUnidad`): la maqueta de la tarea 41 no lo tenía.
- **Ventana de movimiento:** `BottomSheetDialogFragment` como destino `<dialog>` del grafo, con su propio ViewModel y su layout con DataBinding. No necesita librerías nuevas (viene en Material).
- **Filtro del historial funcional:** en la maqueta era solo visual. El tipo Consumo aparece en el filtro, pero no habrá consumos hasta el módulo 8.
- **Textos con plural:** las cantidades usan `<plurals>` ("1 pieza", "12 piezas"; con signo en el historial: "+5 kg").
- **Sin edición ni borrado de insumos**, igual que en los módulos 3 a 5. El Dashboard ("Insumos bajos") sigue con datos temporales hasta la fase 3.
- No se probó en el emulador. No se hizo commit.

### Pasos de prueba en el emulador
1. Menú → Inventario: 8 insumos; Crisantemo, Lavanda y Tierra preparada con "Stock bajo".
2. Menú → Catálogo: Crisantemo "Agotada" en rojo; las otras tres, "Disponible".
3. Inventario → tocar Crisantemo → Entrada, 6 → Guardar: aviso y la fila muestra "Existencia: 6 piezas · Mínimo: 4", sin "Stock bajo".
4. Catálogo: Crisantemo ahora "Disponible".
5. Inventario → tocar Lavanda → Ajuste, 3 → Guardar: error (igual a la existencia). Con 1 → se guarda.
6. Inventario → Ver movimientos: arriba el ajuste de Lavanda (-2 piezas, rojo) y la entrada de Crisantemo (+6 piezas, verde). Filtro "Ajuste": solo ajustes. Filtro "Consumo": "No hay movimientos para mostrar".
7. Inventario → Nuevo insumo: Guardar vacío marca nombre, tipo y unidad. Tipo Planta muestra el campo de planta, obligatorio. Guardar uno de tipo Planta ligado a Helecho con existencia 2: aparece en la lista y en el historial como entrada.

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
