# Tarea 98: Avisos dentro de la app (rama `ligero`)

> **Estado: HECHA EN CÓDIGO (19/11/2026); probados en el emulador los avisos del jardinero. Los del cliente y del personal esperan las reglas publicadas (tarea 97).** La usuaria eligió avisos dentro de la app, sin servidor ni librerías (19/11/2026), en lugar de push con Cloud Functions (pide el plan Blaze) o WorkManager (librería nueva).

## Problema
- Nadie se entera de nada si no abre su pantalla: el jardinero no sabe que le programaron una visita, el cliente no sabe que tiene un cargo nuevo, que puede calificar una visita o que le contestaron, y el personal no sabe que un cliente le escribió.

## Cómo queda
| # | Tema | Decisión |
|---|---|---|
| 1 | Qué se avisa | **Jardinero:** cada visita programada a su nombre, de hoy en adelante (alta, reasignación o contrato). **Cliente:** cada cargo exigible sin pagar (una mensualidad se avisa el mes en que se cobra), cada visita realizada de sus jardines sin calificar (lo pide la referencia, módulo 11) y cada mensaje del personal. **Administrador y Vendedor:** cada mensaje de un cliente |
| 2 | Cómo | Notificación de Android (canal "Avisos"), mientras la app está abierta o en segundo plano. Con la app cerrada no llega nada; lo nuevo se avisa al volver a abrirla |
| 3 | De dónde salen | De los datos que la app ya escucha para cada rol; **no hay colección nueva** ni reglas nuevas. `AvisosViewModel` (de la actividad) arma la lista de avisos del usuario con sesión, cada uno con una clave única (`visita-<id>-<jardinero>`, `pago-<id>`, `calificar-<visita>`, `mensaje-<id>`) |
| 4 | No avisar dos veces | Las claves ya avisadas se guardan en el teléfono, por usuario (`SharedPreferences`). La primera vez que un usuario entra en un teléfono, lo que ya existía se guarda sin avisar (para no llenar la pantalla de avisos viejos) |
| 5 | Muchos a la vez | Con más de 3 avisos nuevos juntos (por ejemplo, las visitas de un contrato) sale una sola notificación: "Tienes N avisos nuevos" |
| 6 | Al tocarla | Abre la app donde estaba, como el icono |
| 7 | Permiso | Android 13 o más nuevo pide permiso para notificaciones: la app lo pide al abrirse. Si se niega, la app funciona igual, sin avisos |

## Desviación de lo propuesto
- En la pregunta del 19/11/2026 la opción decía "colección `avisos` por usuario" y "una lista de avisos en el menú". Al diseñarla: una colección obligaba a que cada módulo (Agenda, Contratos, Pagos, Pedidos, Registro, Mensajes) escribiera avisos en sus lotes, con reglas nuevas, y el Cliente no puede saber los ids del personal. Sacar los avisos de los datos que ya se escuchan da lo mismo sin tocar esos módulos.
- La lista ya existe por rol: Agenda (jardinero), Estado de cuenta y Calificar servicios (cliente) y Mensajes con "Por responder" (personal). No se agrega otra pantalla.

## Excepción a "mismo comportamiento que la base"
La base no avisa nada. Las pantallas no cambian. Archivos de recursos nuevos: el icono `ic_aviso.xml` y los textos de los avisos.

## Archivos
- **Crear:** esta tarea; `modelo/aviso/Aviso.kt`; `vistamodelo/aviso/AvisosViewModel.kt`; `vista/aviso/Notificaciones.kt`; `res/drawable/ic_aviso.xml`.
- **Modificar:** `MainActivity.kt` (canal, permiso y escuchar los avisos); `AndroidManifest.xml` (`POST_NOTIFICATIONS`); `res/values/strings.xml`; `CLAUDE.md`, `tareas/manual-de-pruebas-ligero.md`, `tareas/estados.md`.

## Criterio de terminado
- Compila; sin `Long` ni `Double`; Firebase solo en `modelo/`.
- Con `ana` (Jardinero, Norte) con sesión en el emulador, `admin` programa desde otro teléfono (o desde fuera) una visita para Ana: le llega "Nueva visita en Jardín Norte".
- `maria` recibe el aviso de un cargo nuevo, de una visita registrada por calificar y de una respuesta en Mensajes. `vendedor` recibe el aviso de un mensaje de María.
- Al cerrar sesión y entrar con otro usuario no llegan los avisos del anterior. Lo ya avisado no se repite al reabrir la app.
- Se reporta en `tareas/estados.md`.
