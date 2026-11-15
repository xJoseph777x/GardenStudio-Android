# Tarea 86 (propuesta): Persistencia con Firebase (rama `ligero`)

> **Estado: tarea 86 HECHA (base y piloto Clientes, 14/11/2026).** La usuaria aprobó todas las recomendaciones de la tabla de decisiones. Las fases 87 a 91 se escriben cada una en su propia tarea. Resultado en `tareas/estados.md`.

## Objetivo
Que los datos dejen de perderse al cerrar la app: se guardan en **Cloud Firestore** y todos los teléfonos ven los mismos datos. Las pantallas, los XML y las reglas de negocio no cambian. El código sigue igual de simple: Firebase solo se usa dentro de los repositorios de `modelo/`.

## Cómo queda el patrón de repositorio
Cada repositorio conserva su forma actual (lista en `MutableLiveData`, `buscarX(id)` y `agregarX(x)`). Lo único que cambia es de dónde salen los datos:

| Hoy (en memoria) | Con Firestore |
|---|---|
| Datos de ejemplo en `init` | En `init` se escucha la colección (`addSnapshotListener`) y cada cambio llena el `MutableLiveData` |
| `agregarX` suma a la lista | `agregarX` escribe el documento; la caché local de Firestore lo muestra al instante, también sin internet |
| Id = contador en memoria | Id `Int` = el mayor id de la lista + 1; el documento se llama igual que el id (`"7"`) |
| Datos de ejemplo siempre | Se escriben una sola vez, si la colección está vacía (marca `DATOS-EJEMPLO` igual) |
| Operaciones "todo o nada" en memoria | `WriteBatch` de Firestore (también funciona sin internet) |

- **Una colección por entidad:** `clientes`, `jardines`, `plantas`, `insumos`, `movimientos`, `visitas`, `registros`, `pedidos`, `pagos`, `contratos`, `calificaciones`, `destacados` y `usuarios`. Las listas internas (correos, teléfonos, detalle del pedido, insumos utilizados, actividades) van dentro del documento.
- **Conversión a mano:** cada repositorio tiene dos funciones, `aDocumento(x): Map<String, Any?>` y `desdeDocumento(doc): X`. No se usa `toObject()`: obligaría a dar valor por defecto a todos los campos y no entiende `LocalDate`.
- **Sin `Long` ni `Double`:** Firestore devuelve los números como 64 bits. Se leen con una sola función compartida en `modelo/comun/` (`(valor as Number).toInt()`), sin escribir el tipo. Nunca `getLong` ni `getDouble`.
- **Fechas como texto:** `LocalDate` como `"2026-11-14"` y `LocalDateTime` como `"2026-11-14T09:30"` (se ordenan bien como texto).
- **Enums como texto:** `name` al guardar y `valueOf` al leer.
- **Reportes y Dashboard** no cambian: no tienen repositorio y combinan los `LiveData` de los demás.

## Cambios que sí tocan los ViewModels (por la carga asíncrona)
Hoy los datos existen desde el primer instante; con Firestore llegan unos momentos después. Esto afecta:
1. **Estado CARGANDO real:** las listas empiezan sin datos hasta la primera respuesta. El estado se **deriva con `map`** del `LiveData` del repositorio, nunca se asigna a mano (lección de las tareas 83 y 84).
2. **Login:** si los usuarios aún no llegan, decir "Usuario o contraseña incorrectos" estaría mal. El Login espera a los usuarios y muestra su indicador de carga (ya existe en el XML y hoy nunca se ve).
3. **Pantallas de detalle (`mostrarX(id)`):** hoy buscan una sola vez. Si la lista no ha llegado (por ejemplo, Android cerró la app y la reabre en esa pantalla), saldría el error. Se cambian a buscar dentro del `LiveData` de la lista (`map` o `switchMap`), como ya hace `JardinViewModel`.
4. **Perfil del cliente:** además de la sesión, escucha la lista de clientes, por si el cliente llega después del Login.

## Fases (una tarea por fase, igual que la reescritura)
| Tarea | Qué incluye |
|---|---|
| 86 | **Base y piloto Clientes:** Firebase en Gradle, `google-services.json`, función de lectura de números, reglas de Firestore, `ClienteRepository` con Firestore, detalle y perfil del cliente con el punto 3 y 4 de arriba. Decisiones nuevas en `CLAUDE.md` |
| 87 | **Datos maestros:** Jardines, Catálogo e Inventario (movimientos con `WriteBatch`) |
| 88 | **Operación:** Agenda, Registro de visitas (consumos + visita Realizada en un `WriteBatch`), Pedidos (despacho + movimientos + cargo), Pagos y Contratos (contrato + mensualidades) |
| 89 | **Derivados:** Valoración y Portafolio (destacados); comprobar Reportes y Dashboard |
| 90 | **Usuarios y roles:** usuarios en Firestore y Login con estado de carga |
| 91 | **Cierre:** prueba en el emulador (los datos siguen tras cerrar la app, sin internet, dos teléfonos), `grep` de tipos prohibidos, `CLAUDE.md` y manual de pruebas al día |

## Decisiones (aprobadas el 14/11/2026: se sigue la columna "Recomendación")
| # | Tema | Recomendación | Alternativa |
|---|---|---|---|
| 1 | Librerías nuevas | Aprobar Firebase BoM + `firebase-firestore` + plugin `com.google.gms.google-services` (la versión estable más reciente al ejecutar; revisar que sea compatible con AGP 9.2.1) | — |
| 2 | Proyecto de Firebase | La usuaria lo crea en la consola con el paquete `com.example.triplejardines7` y pasa el `google-services.json` a `app/` | — |
| 3 | Login | **Seguir con los usuarios propios** (colección `usuarios` con sal y SHA-256, mismo Login por nombre de usuario y mismos mensajes) | Firebase Authentication: más seguro, pero el alta de usuarios por el Administrador cerraría su propia sesión y pide un truco extra (una segunda instancia de Firebase) |
| 4 | Reglas de seguridad | Modo de prueba durante el desarrollo, con fecha de vencimiento; cerrarlas en la tarea 91 | Cerrarlas desde el inicio (exige la opción "Firebase Authentication" de la decisión 3) |
| 5 | Fotos | **Seguir guardando la URI del teléfono**: la foto solo se ve en el teléfono que la eligió | Firebase Storage: se ven en todos los teléfonos, pero los proyectos nuevos piden el plan Blaze (con tarjeta) |
| 6 | Ids nuevos | **Mayor id + 1** (sencillo, funciona sin internet) | Contador con transacción: sin choques entre dos teléfonos, pero no funciona sin internet y el guardado deja de ser instantáneo |
| 7 | Datos de ejemplo | **Se escriben si la colección está vacía**; las fechas quedan fijas desde ese día (el Dashboard y la Agenda irán cambiando) | No escribir datos de ejemplo y empezar vacío |
| 8 | Sesión | Seguir en memoria (se pierde al cerrar la app), igual que hoy | Recordar la sesión entre aperturas |
| 9 | `google-services.json` en git | Subirlo (no es secreto; la protección son las reglas) | Dejarlo fuera con `.gitignore` y pasarlo aparte a cada compañero |

## Reglas de `CLAUDE.md` que cambian (si se aprueba)
- **Prioridad 2:** "Mismo comportamiento que la rama base", con una excepción: los datos se guardan.
- **Almacenamiento:** "en memoria, no persistente" pasa a "Cloud Firestore con caché local".
- **Patrón de repositorio:** se agrega la escucha de la colección, la conversión a mano y el `WriteBatch`.
- **Rama `profesional`:** no se toca; Firebase es solo de `ligero`.

## Riesgos
- **Dos teléfonos sin internet** que crean un registro a la vez pueden tomar el mismo id; el último en sincronizar gana (decisión 6).
- **Reglas en modo de prueba:** cualquiera con los datos del proyecto puede leer y escribir hasta que se cierren.
- **Contraseñas:** con los usuarios propios, la sal y el hash quedan en Firestore; las reglas deben impedir leerlos desde fuera de la app.

## Archivos (tarea 86)
- `gradle/libs.versions.toml`, `build.gradle.kts`, `app/build.gradle.kts`, `app/google-services.json` (nuevo)
- `modelo/comun/` (función de lectura de números), `modelo/cliente/ClienteRepository.kt`
- `vistamodelo/cliente/ClienteDetalleViewModel.kt`, `vistamodelo/cliente/PerfilClienteViewModel.kt` y, si hace falta por el estado de carga, `vistamodelo/cliente/ClienteViewModel.kt`
- `CLAUDE.md`, `tareas/estados.md`

## Criterio de terminado (tarea 86)
- Compila; sin `Long` ni `Double` (`grep` del `CLAUDE.md`).
- En el emulador: los 3 clientes de ejemplo aparecen en Firestore; un cliente nuevo sigue ahí después de cerrar y abrir la app; sin internet, el alta se ve al instante y sube al volver la conexión.
- Clientes, detalle, alta y perfil del cliente se ven y funcionan igual que hoy.
- Se reporta en `tareas/estados.md`.
