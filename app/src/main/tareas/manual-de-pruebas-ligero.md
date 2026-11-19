# Manual de uso y pruebas: Garden Studio, rama `ligero`

Sirve para comprobar, pantalla por pantalla, que la versión **ligera** hace lo mismo que la versión **base**. Cada punto tiene una casilla `[ ]`: márcala cuando la ligera se vea y se comporte como dice el texto **y** como la base.

> La usuaria probó la rama `ligero` en el emulador y funciona (14/11/2026). Desde la tarea 91 los datos se guardan en Cloud Firestore. Este manual sirve para repetir la prueba después de cada cambio.

---

## 0. Preparación

### 0.1 Dos versiones, una al lado de la otra
La base es la etiqueta `base-v1` (la misma app, con el código "profesional"). Para tenerla en otra carpeta sin tocar tu trabajo, desde la raíz del repo:

```bash
git worktree add ../TripleJardines7-base base-v1
```

Abre esa carpeta en Android Studio y compila. Las dos apps tienen el mismo identificador, así que **instala una a la vez** (la segunda reemplaza a la primera). Cuando termines:

```bash
git worktree remove ../TripleJardines7-base
```

### 0.2 Cómo probar
- Los datos se guardan en **Cloud Firestore** (tareas 86 a 92): **al cerrar la app los datos siguen** y todos los teléfonos ven los mismos. La **sesión también se recuerda** (Firebase Authentication): al abrir la app entra directo con el último usuario; para cambiar de usuario usa **Cerrar sesión**.
- **Para empezar con los datos de ejemplo:** en la consola de Firebase (Firestore Database → Datos) borra las colecciones de datos (`clientes`, `jardines`, `plantas`, `insumos`, `movimientos`, `visitas`, `registros`, `pedidos`, `pagos`, `contratos`, `calificaciones`, `destacados`) y en el emulador borra los datos de la app (Ajustes → Apps → Garden Studio → Almacenamiento → Borrar datos). **No borres `usuarios` ni las cuentas de Authentication**: la app ya no crea los usuarios de ejemplo (si se borran, ver `tareas/92-cuentas-ejemplo.js`). Al entrar con internet, cada colección escribe sus datos de ejemplo con las fechas de ese día. Las reglas no dejan borrar desde la app ni desde fuera; la consola sí puede.
- La primera vez que se abre una pantalla se ve el indicador de carga mientras llegan sus datos.
- Sigue el orden de este manual: algunos pasos dependen de los anteriores (por ejemplo, el inventario baja al despachar un pedido). **Excepción:** la sección 15 (Dashboard) se hace con la app recién abierta, antes de cambiar datos; sus cifras iniciales dejan de valer después.
- Haz el recorrido completo en la base y luego en la ligera, el **mismo día** (las fechas de ejemplo dependen de hoy).
- Para el Portafolio necesitas una foto en la galería del emulador: arrastra una imagen `.jpg` a la ventana del emulador.
- Lo que está en `código` es el texto exacto de la pantalla.

### 0.3 Usuarios de ejemplo
| Usuario | Contraseña | Rol | Nombre |
|---|---|---|---|
| `admin` | `CONTRASEÑA_EJEMPLO` | Administrador | Laura Castillo |
| `vendedor` | `CONTRASEÑA_EJEMPLO` | Vendedor | Jorge Navarro |
| `carlos` | `CONTRASEÑA_EJEMPLO` | Jardinero (zona Centro) | Carlos Ramírez |
| `ana` | `CONTRASEÑA_EJEMPLO` | Jardinero (zona Norte) | Ana Torres |
| `luis` | `CONTRASEÑA_EJEMPLO` | Jardinero (zona Sur) | Luis Méndez |
| `sofia` | `CONTRASEÑA_EJEMPLO` | Jardinero (zona Centro) | Sofía Herrera |
| `maria` | `CONTRASEÑA_EJEMPLO` | Cliente | María López Hernández |

### 0.4 Datos de ejemplo (hoy = D)
| Módulo | Datos |
|---|---|
| Clientes | María López Hernández, Juan Pérez, Ana Gómez Ruiz |
| Jardines | **Jardín Central** (María, zona Centro, 250 m²), **Jardín Norte** (María, zona Norte, 80.5 m²), **Jardín Sur** (Juan, zona Sur, sin superficie) |
| Plantas | Bugambilia $180.00 · Lavanda $95.50 · Crisantemo $75.00 · Helecho $120.00 |
| Inventario | Bugambilia 12 · Lavanda 3 · Crisantemo 0 · Helecho 8 · Maceta de barro 30 cm 20 · Tierra preparada 6 bultos · Fertilizante triple 17 15 kg · Tijeras de podar 4 |
| Visitas | V1 Central, Carlos, D 9:00 · V2 Norte, Ana, D+1 10:30 · V3 Sur, Luis, D+2 8:00 · V4 Central, Sofía, D+3 12:00 · V5 Norte, Ana, D-3, **Realizada** · V6 Sur, Luis, D-1 11:00 (**atrasada**) |
| Pedidos | #0001 María, Entregado, $646.50 · #0002 Juan, Pendiente, Helecho ×2 = $240.00 · #0003 Ana, Pendiente, Crisantemo ×5 = $375.00 |
| Contratos | María/Central, Mantenimiento general, 4 visitas, $1,500.00, **Vigente** · Juan/Sur, Riego, 2 visitas, $800.00, **Por vencer** · María/Norte, Poda, 1 visita, $600.00, **Vencido** |
| Cargos | Servicio adicional de Ana "Retiro de árbol seco" $1,200.00 **Vencido** · Compra de plantas de María $646.50 Pagado · mensualidades de los contratos |
| Valoración | Una calificación: Ana Torres, 5 estrellas, "Muy puntual y dejó todo limpio" |

---

## 1. Login
- [ ] **L1** Se ve el título "Garden Studio", "Bienvenido a Garden Studio", los campos **Usuario** y **Contraseña** y el botón **Iniciar Sesión**.
- [ ] **L2** Con los dos campos vacíos y **Iniciar Sesión**: `Usuario y contraseña son obligatorios`.
- [ ] **L3** `admin` con contraseña `mala`: `Usuario o contraseña incorrectos`.
- [ ] **L4** Un usuario que no existe (`pepe` / `123456`): el mismo mensaje `Usuario o contraseña incorrectos`.
- [ ] **L5** Con ` ADMIN ` (mayúsculas y espacios) y `CONTRASEÑA_EJEMPLO` **sí** entra.
- [ ] **L6** `admin` / `CONTRASEÑA_EJEMPLO` abre el **Menú principal** con `Hola, Laura Castillo` y el rol `Administrador`.
- [ ] **L7** `maria` / `CONTRASEÑA_EJEMPLO` **no** abre el menú: abre **Mi perfil** (el cliente entra directo a su perfil).
- [ ] **L8** En el menú, **Cerrar sesión** regresa al Login y el botón Atrás ya no regresa al menú.
- [ ] **L9** Con la sesión cerrada, volver a entrar con otro usuario funciona.
- [ ] **L10** *(Solo en la ligera, tarea 93)* Debajo de "¿Olvidaste tu contraseña?" está **¿No tienes cuenta? Crear cuenta**; abre **Crear cuenta** con Nombre, Apellido paterno, Apellido materno, Teléfono, Dirección, Usuario y Contraseña.
- [ ] **L11** **Crear cuenta** con todo vacío: `Campo obligatorio` en los campos con `*` (no en Apellido materno). Con teléfono `123`, usuario `Ro` y contraseña `abc`: `El teléfono debe tener 10 dígitos`, el mensaje del formato de usuario y `Mínimo 6 caracteres`.
- [ ] **L12** Con datos válidos y el usuario `carlos`: `Ese usuario ya existe` en el campo Usuario.
- [ ] **L13** Con datos válidos y un usuario nuevo: `Cuenta creada` y abre **Mi perfil** con ese nombre. El `admin` lo ve en **Clientes** y en **Usuarios** con el rol Cliente. Al cerrar sesión, entrar con ese usuario y contraseña funciona. (Para quitarlo después: consola de Firebase → Authentication, y sus documentos en `usuarios` y `clientes`.)

## 2. Menú por rol
Entra con cada usuario y revisa **exactamente** estas tarjetas.
- [ ] **M1** Administrador: Resumen del día, Clientes, Catálogo de plantas, Inventario, Agenda de visitas, Registro de visitas, Pedidos, Pagos, Contratos, Ranking de jardineros, Portafolio, Reportes y **Usuarios** (sin "Perfil del cliente").
- [ ] **M2** Vendedor (`vendedor`): Resumen del día, Clientes, Catálogo de plantas, Pedidos, Pagos y Contratos.
- [ ] **M3** Jardinero (`carlos`): Agenda de visitas, Registro de visitas, Inventario y Catálogo de plantas.
- [ ] **M4** Cliente (`maria`): su perfil con los accesos Mi jardín, Mis pedidos, Estado de cuenta, Historial de servicios, Calificar servicios y Catálogo de plantas; y el botón **Cerrar sesión**.
- [ ] **M5** El saludo cambia con el usuario (`Hola, Jorge Navarro`, etc.) y muestra su rol.
- [ ] **M6** Cada tarjeta abre su pantalla; Atrás regresa al menú.
- [ ] **M7** *(Solo en la ligera, tarea 97)* `admin` y `vendedor` tienen además la tarjeta **Mensajes**; `carlos` no. En el perfil de `maria` hay un acceso más: **Mensajes**.

## 3. Clientes (entra como `admin`)
- [ ] **C1** La lista muestra los 3 clientes, por orden alfabético de nombre.
- [ ] **C2** Tocar un cliente abre el **Detalle del cliente**: nombre, correo y teléfono si tiene, dirección, sus jardines, contratos activos, estado de cuenta con el **Adeudo** y los botones **Ver jardines**, **Ver portafolio** y **Ver estado de cuenta**.
- [ ] **C3** **Nuevo cliente** vacío y **Guardar**: `Campo obligatorio` en Nombre, Apellido paterno, Teléfono y Dirección (los demás son opcionales).
- [ ] **C4** Teléfono `123` → `El teléfono debe tener 10 dígitos`.
- [ ] **C5** Correo `abc` → `Correo electrónico no válido`.
- [ ] **C6** Código postal `12` → `El código postal debe tener 5 dígitos`.
- [ ] **C7** CURP `ABC` → `La CURP debe tener 18 caracteres con el formato oficial`; RFC `ABC` → `El RFC debe tener 12 o 13 caracteres con el formato oficial`.
- [ ] **C8** Fecha de nacimiento `31/02/2000` → `Usa el formato dd/mm/aaaa con una fecha que exista`; una fecha futura → `La fecha no puede ser posterior a hoy`.
- [ ] **C9** Cliente válido (nombre, apellido, teléfono de 10 dígitos, dirección): aviso `Cliente guardado`, regresa a la lista y el cliente nuevo aparece en su lugar alfabético.
- [ ] **C10** El sexo se elige con Masculino o Femenino (solo uno a la vez) y se puede dejar sin elegir.

## 4. Jardines
- [ ] **J1** Detalle de **María** → **Ver jardines**: Jardín Central y Jardín Norte, cada uno con su zona (`Zona: Centro`, `Zona: Norte`). **Juan** tiene Jardín Sur. **Ana**: `Este cliente aún no tiene jardines`.
- [ ] **J2** **Nuevo jardín** vacío: `Campo obligatorio` en Nombre, Dirección y Zona.
- [ ] **J3** Superficie `0` → `La superficie debe ser un número mayor que 0`. Con `120.5` se acepta.
- [ ] **J4** Jardín válido: `Jardín guardado` y aparece en la lista del cliente.
- [ ] **J5** Detalle de **Jardín Central**: dirección, zona, `Superficie: 250 m²`, la descripción "Pasto, dos jardineras y riego por aspersión", `Cliente: María López Hernández` y el historial `Aún no hay visitas registradas en este jardín`.
- [ ] **J6** Detalle de **Jardín Norte**: `Superficie: 80.5 m²` y **un** registro en el historial (mantenimiento general de hace 3 días, Ana Torres).
- [ ] **J7** El botón **Programar visita** del detalle abre **Nueva visita** con ese jardín ya elegido.

## 5. Catálogo de plantas
- [ ] **P1** Se ven las 4 plantas con su precio y temporada; **Bugambilia, Lavanda y Helecho** dicen `Disponible` y **Crisantemo** dice `Agotada`.
- [ ] **P2** El detalle muestra la guía de cuidado (Cuidados, Riego, Poda, Fertilización). Bugambilia las tiene todas; Lavanda solo cuidados y riego.
- [ ] **P3** **Nueva planta** vacía: `Campo obligatorio` en Nombre y Precio.
- [ ] **P4** Precio `0` o `10.999` → `El precio debe ser mayor que 0, con hasta 2 decimales`; `85.50` se acepta.
- [ ] **P5** **Agregar foto** abre la galería; después el botón dice **Cambiar foto** y la foto se ve.
- [ ] **P6** Planta válida: `Planta guardada`; en el catálogo sale **Agotada** (todavía no tiene inventario ligado).
- [ ] **P7** El selector de temporada ofrece Primavera, Verano, Otoño, Invierno y Todo el año.
- [ ] **P8** (tarea 95) Crea como `admin` una planta **con foto**. Cierra sesión y entra como `maria`: la planta se ve **con su foto** en el catálogo y en el detalle (no con el logo). También después de borrar los datos de la app (Ajustes → Apps → Garden Studio → Almacenamiento → Borrar datos).

## 6. Inventario
- [ ] **I1** Se ven los 8 insumos. Con `Stock bajo`: **Lavanda, Crisantemo y Tierra preparada**. Ejemplos de texto: `Existencia: 12 piezas · Mínimo: 5`, `6 bultos`, `15 kg`.
- [ ] **I2** **Nuevo insumo** vacío: `Campo obligatorio` en Nombre, Tipo y Unidad.
- [ ] **I3** Si el tipo es **Planta** aparece **Planta del catálogo** (obligatoria); con otros tipos no aparece.
- [ ] **I4** Crea un insumo de tipo Planta ligado a tu planta nueva con existencia inicial 5 → `Insumo guardado` y en el Catálogo esa planta pasa a **Disponible**.
- [ ] **I5** **Registrar movimiento** (en Tijeras de podar): **Entrada** con cantidad `0` → `La cantidad debe ser un número entero mayor que 0`; con `5` → `Movimiento registrado` y la existencia sube 5.
- [ ] **I6** **Ajuste** (en Tijeras de podar) con la misma existencia actual → `Escribe un número entero (0 o más) distinto de la existencia actual`; con otra cifra se guarda la **diferencia** como movimiento.
- [ ] **I7** **Ver movimientos** muestra el historial; el filtro "Tipo de movimiento" ofrece Todos, Entrada, Consumo, Ajuste y Venta.
- [ ] **I8** Los movimientos de ejemplo dicen `Sin usuario`; el que hiciste con `admin` muestra `Laura Castillo`.

## 7. Agenda de visitas (entra como `admin`)
- [ ] **A1** Se ven **5** visitas programadas en este orden: Jardín Sur (ayer, marcada `Atrasada`), Jardín Central (hoy 9:00), Jardín Norte (mañana 10:30), Jardín Sur (D+2 8:00) y Jardín Central (D+3 12:00). La visita realizada (V5) **no** aparece.
- [ ] **A2** Cada una muestra jardín, cliente (`Cliente: …`), `Jardinero: …` y la zona.
- [ ] **A3** Filtro **Zona**: `Todas` = 5, `Centro` = 2, `Norte` = 1, `Sur` = 2.
- [ ] **A4** Solo las de hoy y la atrasada tienen el botón **Registrar**; todas tienen **Reasignar** y **Cancelar**.
- [ ] **A5** **Nueva visita** vacía: `Campo obligatorio` en Jardín, Fecha, Hora y Jardinero. La zona se llena sola al elegir el jardín y no se edita.
- [ ] **A6** Fecha de ayer → `La fecha no puede ser anterior a hoy`. Hoy con una hora que ya pasó → `Esa hora de hoy ya pasó`.
- [ ] **A7** Ana, mañana a las 10:30 (la hora de V2) → `El jardinero ya tiene una visita a esa fecha y hora`.
- [ ] **A8** Visita válida (Jardín Sur, D+5 a las 9:00, Luis): `Visita programada` y aparece ordenada por fecha y hora.
- [ ] **A9** **Reasignar** la visita de Sofía en Jardín Central (D+3): propone **Carlos** (misma zona Centro). Al confirmar, la visita queda con `Jardinero: Carlos Ramírez`.
- [ ] **A10** **Reasignar** la de Ana en Jardín Norte: como no hay otro de la zona Norte, ofrece **todos los demás** jardineros.
- [ ] **A11** Reasignar a un jardinero que ya tiene visita a esa hora → `El jardinero ya tiene una visita a esa fecha y hora`.
- [ ] **A12** **Cancelar** la visita que creaste en A8: pregunta `¿Cancelar la visita?` con **Cancelar visita** / **Volver**. **Volver** no cancela; al confirmar, `Visita cancelada` y sale de la agenda.
- [ ] **A13** Sesión de `carlos`: la Agenda solo muestra **sus** visitas (la de hoy y la que reasignaste en A9). Con `luis`: solo las suyas (la atrasada y D+2).
- [ ] **A14** Tarjeta **Registro de visitas** con `luis`: abre "Visitas por registrar" con **solo** la atrasada. Con `ana` (nada por registrar): `No hay visitas por registrar`.

## 8. Registro de visitas
Sigue con `admin`. Abre **Registrar** en la visita de **hoy** (Jardín Central).
- [ ] **R1** Sin elegir tipo se lee `Elige el tipo de servicio para ver sus actividades`.
- [ ] **R2** Cada tipo muestra **su** checklist:
  - Poda: arbustos y setos, árboles, retiro de ramas secas, limpieza de los restos.
  - Riego: riego de áreas verdes, revisión de aspersores, revisión de fugas.
  - Fertilización: pasto, plantas, abono en jardineras.
  - Mantenimiento general: corte de pasto, deshierbe, barrido de hojas, limpieza general.
  - Plantación: preparación del suelo, plantación de especies, riego inicial.
- [ ] **R3** **Finalizar visita** sin tipo o sin ninguna actividad marcada: `Campo obligatorio` y no finaliza.
- [ ] **R4** **Agregar insumo** sin elegir insumo: `Campo obligatorio`. Con cantidad `0` o vacía: error de cantidad.
- [ ] **R5** Fertilizante triple 17 con cantidad `20` (hay 15): error que dice que hay `15 kg`. Con `3` se agrega a la lista "Insumos utilizados".
- [ ] **R6** Agregar el mismo insumo otra vez **suma** la cantidad en una sola fila. **Quitar** lo elimina; sin insumos se lee `Sin insumos agregados`.
- [ ] **R7** Las fotos **Antes** y **Después** se eligen de la galería y son opcionales.
- [ ] **R8** Elige Mantenimiento general, marca Corte de pasto y Deshierbe, agrega Fertilizante ×3 y **Finalizar visita**: aviso `Visita registrada` y se abre **Calificar servicio**; toca **Omitir** (la calificarás en la sección 9).
- [ ] **R9** La visita desaparece de la Agenda. En Inventario el fertilizante bajó a **12 kg** y en sus movimientos hay un **Consumo** con la visita y el jardín.
- [ ] **R10** En el detalle de Jardín Central el historial muestra ahora ese registro con el nombre del jardinero.

## 9. Valoración (Ranking)
- [ ] **V1** El Ranking muestra a **Ana Torres** primero, con 5 estrellas y `1 calificación`. Carlos, Luis y Sofía aparecen después con `Sin calificaciones` y sin posición (`–`).
- [ ] **V2** El botón dice `Por calificar (1)` (la visita de Jardín Central que omitiste en R8).
- [ ] **V3** **Por calificar** lista esa visita con jardín, cliente y jardinero, y el botón **Calificar**.
- [ ] **V4** **Calificar servicio** sin estrellas no se puede enviar. Con 4 estrellas y un comentario: `Calificación enviada`.
- [ ] **V5** La visita sale de "Por calificar" (queda `No hay visitas por calificar`) y el Ranking muestra a **Carlos** con 4 estrellas, debajo de Ana.
- [ ] **V6** Tocar a un jardinero abre su **Historial del jardinero** con el promedio y las calificaciones recibidas (para Ana: "Muy puntual y dejó todo limpio"). Para uno sin calificaciones: `Todavía no tiene calificaciones`.
- [ ] **V7** El orden del Ranking es: mayor promedio, luego más calificaciones, luego nombre.

## 10. Pedidos
- [ ] **PE1** La lista muestra `Pedido #0003`, `#0002` y `#0001` con su cliente, número de plantas y estado (Pendiente, Pendiente, Entregado).
- [ ] **PE2** El filtro **Estado** ofrece Todos, Pendiente, Despachado, Entregado y Cancelado y filtra bien.
- [ ] **PE3** Detalle del **#0001**: líneas `Cantidad: 2 · $180.00 c/u`, total `$646.50` y **sin** botones de cambio de estado.
- [ ] **PE4** **Nuevo pedido** vacío: `Campo obligatorio` en el cliente y en las plantas.
- [ ] **PE5** Agrega Crisantemo (agotada): se acepta con el aviso `Hay 0 en inventario; se revisa al despachar`. El total se calcula con el precio del catálogo.
- [ ] **PE6** Pedido válido: `Pedido guardado` y aparece como Pendiente.
- [ ] **PE7** Detalle del **#0002** (Pendiente): botones **Marcar como despachado** y **Cancelar pedido**.
- [ ] **PE8** **Despachar** pide confirmación (`¿Despachar el pedido?`, "Se descuentan sus plantas del inventario."). Al confirmar: `Estado actualizado`, estado Despachado.
- [ ] **PE9** Después de despachar: Helecho bajó de 8 a **6** (movimiento tipo **Venta** con el pedido) y en **Pagos** hay un cargo "Compra de plantas" de **$240.00** de Juan Pérez que vence en 7 días.
- [ ] **PE10** Un pedido Despachado ofrece **Marcar como entregado** (con confirmación) y **ya no** ofrece Cancelar.
- [ ] **PE11** Detalle del **#0003** (Crisantemo ×5, existencia 0): **Despachar** + Confirmar → `No hay existencia suficiente de Crisantemo en el inventario` y el pedido **sigue Pendiente**; el inventario no cambia.
- [ ] **PE12** **Cancelar pedido** del #0003: `¿Cancelar el pedido?` / "Un pedido cancelado ya no se puede despachar." → `Pedido cancelado`, estado Cancelado y sin más botones.

## 11. Pagos y estado de cuenta
- [ ] **PA1** La lista de cargos muestra arriba el **Adeudo total**. Los cargos traen cliente, tipo, estado (Pendiente / Vencido / Pagado) y `Vence el …` o `Pagado el …`.
- [ ] **PA2** Está el servicio adicional de Ana "Retiro de árbol seco" de **$1,200.00** como **Vencido**, y la compra de plantas de María de **$646.50** como **Pagado**.
- [ ] **PA3** Los filtros por tipo (Mensualidad, Servicio adicional, Compra de plantas) y por estado funcionan.
- [ ] **PA4** Las mensualidades de **meses futuros no se ven** ni cuentan en el adeudo. (Compara el Adeudo total con el de la base: debe ser el mismo número.)
- [ ] **PA5** **Registrar pago** vacío: `Campo obligatorio` en Cliente, Tipo y, según el tipo, Cargo o Concepto.
- [ ] **PA6** Elige a Ana y el tipo **Servicio adicional** (con cargo existente): el menú **Cargo a pagar** solo ofrece cargos **sin pagar** de ese cliente y tipo, con el formato `concepto · $monto · vence el dd/mm/aaaa`.
- [ ] **PA7** Monto `0` → `El monto debe ser mayor que 0, con hasta 2 decimales`.
- [ ] **PA8** Registra el pago del cargo de Ana (el pago liquida el cargo **completo**): `Pago registrado`, el cargo pasa a **Pagado** y el Adeudo total baja $1,200.00.
- [ ] **PA9** Un servicio adicional **nuevo** (cliente, concepto, monto, fecha) queda como cargo ya **Pagado**.
- [ ] **PA10** **Estado de cuenta** (desde el detalle del cliente): Cargado, Pagado y Adeudo con sus cifras, la lista "Cargos y pagos" y el botón **Registrar pago**. Para un cliente sin cargos: `Este cliente no tiene cargos`. Sin contrato: `Sin contrato vigente`.
- [ ] **PA11** El Adeudo del detalle del cliente coincide con el del Estado de cuenta y con la lista de Pagos.

## 12. Contratos
- [ ] **CT1** La lista tiene 3 contratos. Ejemplo: `Mantenimiento general · 4 visitas al mes`, `Jardín: Jardín Central`, vigencia `dd/mm/aaaa al dd/mm/aaaa`, mensualidad `$1,500.00`. Estados: **Vigente**, **Por vencer** y **Vencido**.
- [ ] **CT2** El filtro **Estado** (Todos, Vigente, Por vencer, Vencido) funciona.
- [ ] **CT3** **Nuevo contrato** vacío: `Campo obligatorio` en Cliente, Jardín, Servicio, Visitas, Jardinero, Hora, Inicio, Fin y Mensualidad.
- [ ] **CT4** Al elegir el cliente, el menú de jardines ofrece **solo los de ese cliente**.
- [ ] **CT5** Visitas al mes `0` o `32` → `Escribe un número de 1 a 31`.
- [ ] **CT6** Fin igual o anterior al inicio → `El fin debe ser posterior al inicio`. Mensualidad `0` → error de monto.
- [ ] **CT7** Al poner inicio y fin se lee `Se generarán N mensualidades` (una por mes de la vigencia; con una sola mensualidad dice `Se generará 1 mensualidad`).
- [ ] **CT8** Contrato válido (María, Jardín Norte, hoy a +3 meses): `Contrato guardado`. En **Pagos** aparecen sus mensualidades (solo las exigibles) y el Adeudo total cambia igual que en la base.
- [ ] **CT9** Un contrato que empieza en el futuro cuenta como **Vigente**.
- [ ] **CT10** (tarea 96) Al elegir el Jardín Norte, **Jardinero de las visitas** ofrece solo a Ana Torres (Norte). Al cambiar de jardín, el jardinero se borra.
- [ ] **CT11** (tarea 96) Con 4 visitas al mes, hoy a +3 meses y hora 10:00 se lee `Se programarán N visitas en la Agenda`. Al guardar, la **Agenda** muestra esas visitas del Jardín Norte con Ana a las 10:00, repartidas en cada mes.
- [ ] **CT12** (tarea 96) Otro contrato con Ana a las 10:00 en las mismas fechas: `El jardinero ya tiene visitas a esa hora en alguna de las fechas` y no se guarda nada (ni contrato ni mensualidades ni visitas).

## 13. Portafolio
- [ ] **PO1** Al inicio: `Todavía no hay trabajos con fotos` (los datos de ejemplo no tienen fotos).
- [ ] **PO2** Registra la visita atrasada del Jardín Sur (Registro de visitas, sección 8) **con foto** de antes y después, y omite la calificación: el trabajo aparece con su jardín, fecha y fotos. Si falta una foto se ve el logo.
- [ ] **PO3** Como **Administrador** hay botón **Destacar** en cada trabajo; al tocarlo pasa a `Destacado` y el trabajo sube al principio. **Quitar destacado** lo revierte.
- [ ] **PO4** Los filtros **Jardín**, **Tipo de servicio** y **Solo destacados** funcionan; sin coincidencias: `Ningún trabajo coincide con los filtros`.
- [ ] **PO5** Con `maria` (Cliente) el Portafolio se ve **sin** botón de destacar.
- [ ] **PO6** Detalle de María → **Ver portafolio** abre **Mi jardín**: selector de jardín, datos del jardín y los trabajos por fecha (sin destacados primero y sin botón de destacar).
- [ ] **PO7** En **Mi jardín** de Ana: `Este cliente no tiene jardines`; en un jardín sin fotos: `Este jardín todavía no tiene trabajos con fotos`.
- [ ] **PO8** (tarea 95) Las fotos del trabajo de **PO2** también se ven con otra cuenta (`maria`, en el Portafolio) y en **Mi jardín** del cliente del jardín, aunque no se eligieron en ese teléfono.

## 14. Reportes
- [ ] **RE1** El periodo inicial es **Este mes**; hay chips Hoy, Esta semana, Este mes y Este año.
- [ ] **RE2** Cada periodo muestra `Del dd/mm/aaaa al dd/mm/aaaa` (la semana va de **lunes a domingo**).
- [ ] **RE3** Se ven los seis indicadores: Jardines atendidos, Visitas realizadas, Ingresos, Insumos consumidos, Jardineros activos y Servicios pendientes.
- [ ] **RE4** Los seis números coinciden con los de la base en cada periodo.
- [ ] **RE5** Tras registrar una visita (sección 8): Visitas realizadas **+1**, Insumos consumidos **+1** (si usaste insumo) y Servicios pendientes **−1** (si caía en el periodo).
- [ ] **RE6** Tras registrar un pago (sección 11): Ingresos sube según la **fecha de pago** del periodo.
- [ ] **RE7** Las ventas de pedidos **no** cuentan como insumos consumidos.

## 15. Dashboard (Resumen del día)
**Hazla con la app recién abierta**, antes de cambiar datos (justo después del menú), o cierra y abre la app. Entra como `admin` o `vendedor`:
- [ ] **D1** Visitas de hoy = **1**.
- [ ] **D2** Jardines pendientes = **1** (el Jardín Sur, por la visita atrasada).
- [ ] **D3** Insumos bajos = **3** (Lavanda, Crisantemo, Tierra).
- [ ] **D4** Servicios próximos = **3** (las visitas de mañana, D+2 y D+3).
- [ ] **D5** Actividades pendientes = **2**, con el detalle `Pedidos por despachar: 2 · Por calificar: 0`.
- [ ] **D6** Pagos vencidos coincide con la cantidad de cargos `Vencido` de la pantalla de Pagos (al menos el servicio de Ana y la mensualidad atrasada de Juan).
- [ ] **D7** Cada tarjeta abre su pantalla: Visitas de hoy y Servicios próximos → Agenda; Jardines pendientes → "Visitas por registrar"; Pagos vencidos → Pagos; Insumos bajos → Inventario; Actividades pendientes → Pedidos.
- [ ] **D8** Después de despachar o cancelar pedidos, registrar visitas o pagos, los números cambian al volver al Dashboard.

## 16. Usuarios (solo `admin`)
- [ ] **U1** La lista muestra 7 usuarios por orden alfabético, cada uno con rol, `Usuario: …` y su zona (jardineros) o su cliente (`Cliente: …`).
- [ ] **U2** **Nuevo usuario** vacío: `Campo obligatorio` en Nombre, Apellido paterno, Usuario, Contraseña y Rol.
- [ ] **U3** Usuario `AB` o `Mi Usuario` → `Usa de 3 a 20 letras minúsculas, números, punto o guion bajo`.
- [ ] **U4** Contraseña de 3 caracteres → `Mínimo 6 caracteres`.
- [ ] **U5** Al elegir rol **Jardinero** aparece **Zona** (obligatoria); al elegir **Cliente** aparece **Cliente ligado**; con los demás roles no aparece ninguno.
- [ ] **U6** El menú de **Cliente ligado** no incluye a María (ya tiene cuenta) pero sí a los clientes nuevos que creaste.
- [ ] **U7** Usuario `carlos` (ya existe) → `Ese usuario ya existe`, junto al campo.
- [ ] **U8** Usuario válido: `Usuario guardado` y aparece en la lista.
- [ ] **U9** Crea un jardinero (`pedro` / `pedro123`, zona `Sur`) y comprueba que sale en el Ranking (`Sin calificaciones`), en **Nueva visita** y en **Reasignar**. Cierra sesión y entra con `pedro`: ve el menú de Jardinero.
- [ ] **U10** Con un cliente nuevo, crea su cuenta con rol Cliente y entra con ella: abre **Mi perfil** con los datos de **ese** cliente.

## 17. Perfil del cliente (entra como `maria`)
- [ ] **PC1** **Mi perfil** muestra nombre, correo, teléfono y dirección de María López Hernández.
- [ ] **PC2** **Mi jardín** abre su portafolio; **Mis pedidos**, su estado de cuenta, historial y "Calificar servicios" abren sus pantallas con **solo** sus datos.
- [ ] **PC3** **Catálogo de plantas** abre el catálogo.
- [ ] **PC4** **Cerrar sesión** regresa al Login.
- [ ] **PC5** *(Solo en la ligera, tarea 94)* Como `maria` no se ven los botones del personal: **Nuevo jardín** (Historial), **Programar visita** (detalle del jardín), **Nueva planta** (Catálogo), **Registrar pago** (Estado de cuenta), ni **Despachar/Entregar** o **Cancelar** en el detalle de un pedido. Como `admin` sí se ven.
- [ ] **PC6** Una cuenta nueva creada en el Login (sin jardines, pedidos ni pagos) ve en cada pantalla su mensaje de vacío (`No hay pedidos para mostrar`, `Este cliente aún no tiene jardines`, adeudo `$0.00`), sin quedarse cargando.
- [ ] **PC7** `admin` registra una visita de hoy del Jardín Central y pulsa **Omitir**; `maria` la ve en **Calificar servicios** y la califica; la visita desaparece de la lista.
- [ ] **PC8** *(Tarea 97)* `maria` → **Mensajes**: `Todavía no hay mensajes` y la ayuda `Escribe a Garden Studio para pedir…`. **Enviar** vacío → `Campo obligatorio`. Escribe `Quiero una visita de poda el viernes` → sale a la derecha con `Tú · fecha`.
- [ ] **PC9** *(Tarea 97)* `vendedor` → **Mensajes**: María López con su último mensaje y **Por responder**. Abre la conversación (`Con María López`): el mensaje de María sale a la izquierda. Contesta: al volver, el renglón ya no dice **Por responder**.
- [ ] **PC10** *(Tarea 97)* `maria` ve la respuesta a la izquierda con el nombre de quien contestó (`Jorge Navarro · fecha`).

## 17b. Avisos (solo en la ligera, tarea 98)
Las notificaciones llegan con la app abierta o en segundo plano. La primera vez que un usuario entra en el teléfono no se avisa lo que ya existía.
- [ ] **AV1** Al abrir la app por primera vez (Android 13 o más nuevo) pide permiso para notificaciones. Si se niega, la app funciona igual.
- [ ] **AV2** Entra como `ana` y cierra sesión. Entra como `admin` y programa una visita del Jardín Norte para Ana. Cierra sesión y entra como `ana`: llega `Nueva visita en Jardín Norte` con la fecha y la hora.
- [ ] **AV3** Un contrato con Ana de varias visitas (sección 12): al entrar `ana` llega **una sola** notificación `Tienes N avisos nuevos`.
- [ ] **AV4** Entra como `maria` y cierra sesión. Como `admin`, registra una visita de un jardín de María (Omitir la calificación), crea un pedido de María y despáchalo (el servicio adicional se registra ya pagado y no se avisa) y contesta en sus Mensajes. Entra como `maria`: llegan `Califica tu visita en…`, `Cargo nuevo de $…` y `Mensaje de Laura Castillo`.
- [ ] **AV5** Con `vendedor` con sesión (app en segundo plano), un mensaje de María llega como `Mensaje de María López…`. (Con un solo teléfono: entra como `vendedor`, cierra sesión, escribe como `maria` y vuelve a entrar como `vendedor`.)
- [ ] **AV6** Reabrir la app o volver a entrar con el mismo usuario no repite lo ya avisado. Tocar una notificación abre la app.

## 18. Comportamiento general
- [ ] **G1** **Rotar el teléfono** en un formulario con datos escritos (Nuevo cliente, Nuevo pedido, Registrar visita) no pierde lo escrito ni las opciones elegidas.
- [ ] **G2** El botón **Atrás** regresa a la pantalla anterior en todos los flujos (ninguno cierra la app por error ni se queda en blanco).
- [ ] **G3** Un dato creado en una pantalla se ve en las demás (cliente nuevo en Pedidos, Pagos y Contratos; jardín nuevo en Nueva visita; jardinero nuevo en Reasignar).
- [ ] **G4** Cerrar la app por completo y abrirla conserva **todo** lo que se creó o cambió, y entra directo con el mismo usuario (sin pasar por el Login).
- [ ] **G5** Los listados vacíos muestran su mensaje (por ejemplo, filtro sin resultados) y no una pantalla en blanco.
- [ ] **G6** Ninguna pantalla se cierra sola ni muestra un error técnico.
- [ ] **G7** **Sin internet** (modo avión), con la sesión ya iniciada antes: la app abre con ese usuario, se ven los datos y un cambio (por ejemplo, cancelar una visita) se guarda y sigue al cerrar la app. Al volver la red, el cambio llega a Firestore. (Iniciar sesión con otro usuario sí pide internet.)
- [ ] **G8** **Dos teléfonos** (o el emulador y la consola de Firebase): lo que se crea en uno aparece en el otro en la pantalla abierta, sin reiniciar la app.

---

## 19. Diferencias que **sí** se esperan (no son fallas)
La rama ligera cambió el código, no las pantallas. Estas diferencias son por diseño:
- **Los datos se guardan**: en la base se pierden al cerrar la app; en la ligera siguen (Cloud Firestore) y se comparten entre teléfonos. Los datos de ejemplo se escriben una sola vez.
- **"Cargando"**: la primera vez que se abre una pantalla se ve el indicador mientras llegan los datos de Firestore. En el Login se ve mientras Firebase revisa la contraseña, y en Nuevo usuario mientras se crea la cuenta.
- **Sesión recordada**: en la base, cerrar la app cierra la sesión; en la ligera, la app vuelve a abrir con el último usuario hasta que se pulse **Cerrar sesión**.
- **Sin internet no se puede iniciar sesión** con otro usuario (Firebase revisa la contraseña en el servidor); el mensaje es el mismo `Usuario o contraseña incorrectos`.
- **Crear cuenta en el Login** (tarea 93): la base no lo tiene. En la ligera una persona se crea su cuenta, siempre de **Cliente**; las del personal las sigue creando el Administrador en Usuarios.
- **El contrato programa sus visitas** (tarea 96): en la base, Nuevo contrato no pide jardinero ni hora y no crea visitas; en la ligera los pide y programa las visitas de la vigencia en la Agenda.
- **Avisos** (tarea 98): la base no avisa nada. En la ligera llegan notificaciones de visitas nuevas (Jardinero), cargos, visitas por calificar y respuestas (Cliente) y mensajes de clientes (Administrador y Vendedor).
- **Mensajes** (tarea 97): la base no los tiene. En la ligera el Cliente escribe a Garden Studio desde **Mi perfil → Mensajes** y el Administrador y el Vendedor contestan desde la tarjeta **Mensajes** del menú.
- **Las fotos se ven en todos los teléfonos** (tarea 95): en la base solo se veían en el teléfono que las eligió; en los demás salía el logo. En la ligera se guardan reducidas en Firestore. Al elegir una foto pasa un momento antes de que se vea (se está reduciendo).
- **El Cliente no ve los botones del personal** (tarea 94): en la base, las pantallas que abre el Cliente desde Mi perfil muestran Nuevo jardín, Programar visita, Nueva planta, Registrar pago y los botones del pedido; en la ligera solo los ve el personal, y el Cliente solo puede leer sus propios datos.
- **Límite de dinero**: los importes se guardan en `Int`. El máximo es **$21,474,836.47**; un monto mayor se rechaza.
- **Decimales**: la superficie y los promedios se guardan como enteros (centésimas), pero se muestran igual (`80.5 m²`, `4.5` estrellas).
- Todo lo demás (campos, textos, mensajes, orden, navegación, datos de ejemplo) debe ser **igual** que en la base. Si ves otra diferencia, es una falla.

## 20. Cómo reportar una falla
Anota una línea por falla con este formato y pásamela:

```
Punto: R5
Rol/usuario: admin
Pasos: Registrar → Fertilizante → cantidad 20 → Agregar insumo
Base: error "hay 15 kg"
Ligera: se agregó sin error
```

Con el punto, el rol y lo que pasa en cada versión puedo ubicar la causa en el código.

## 21. Hoja de resultados
| Sección | Puntos | OK | Fallas | Notas |
|---|---|---|---|---|
| 1 Login | 13 | | | |
| 2 Menú por rol | 7 | | | |
| 3 Clientes | 10 | | | |
| 4 Jardines | 7 | | | |
| 5 Catálogo | 8 | | | |
| 6 Inventario | 8 | | | |
| 7 Agenda | 14 | | | |
| 8 Registro de visitas | 10 | | | |
| 9 Valoración | 7 | | | |
| 10 Pedidos | 12 | | | |
| 11 Pagos | 11 | | | |
| 12 Contratos | 12 | | | |
| 13 Portafolio | 8 | | | |
| 14 Reportes | 7 | | | |
| 15 Dashboard | 8 | | | |
| 16 Usuarios | 10 | | | |
| 17 Perfil del cliente | 10 | | | |
| 17b Avisos | 6 | | | |
| 18 General | 8 | | | |
| **Total** | **176** | | | |
