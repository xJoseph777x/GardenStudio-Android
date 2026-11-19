# Tarea 97: Mensajes entre el Cliente y el personal (rama `ligero`)

> **Estado: HECHA EN CÓDIGO (19/11/2026); falta la prueba en el emulador con las reglas publicadas.** La usuaria eligió que el Cliente pida las cosas "mediante mensajería" (19/11/2026). Lo demás, por recomendación y cambiable.

## Problema
- El Cliente solo consulta: no puede pedir una visita ni plantas, ni avisar que pagó. Todo pasa por fuera de la app.

## Cómo queda
| # | Tema | Decisión |
|---|---|---|
| 1 | Qué es | Una **conversación por cliente** con Garden Studio, en texto libre. Ahí el Cliente pide visitas o plantas o avisa que pagó; el personal lo atiende con las pantallas de siempre (Agenda, Pedidos, Registrar pago) y le contesta |
| 2 | Quién contesta | El **Administrador** y el **Vendedor**: tarjeta nueva **Mensajes** en su menú. El Jardinero no la ve |
| 3 | Pantallas | **Mensajes** del personal: un renglón por cliente con su último mensaje, la fecha y **Por responder** si el último lo escribió el Cliente (esos van primero). **Conversación**: los mensajes por fecha (los propios a la derecha), un campo para escribir y **Enviar**. El Cliente entra a su conversación desde una tarjeta nueva **Mensajes** en Mi perfil |
| 4 | Mensaje | Cliente, texto (1 a 500 letras), fecha y hora, quién lo escribió (id y nombre) y si lo escribió el Cliente. El nombre se guarda en el mensaje porque el Cliente no puede leer los usuarios del personal (tarea 94). No se editan ni se borran |
| 5 | Nombre del documento | Lo pone Firestore (`document()`), no "mayor id + 1": los dos lados escriben sin ver todos los mensajes y, sin internet, dos mensajes podrían tomar el mismo número |
| 6 | Sin mensajes | Es lo normal y no hay datos de ejemplo. Una lista vacía de la caché no se acepta: se espera al servidor, como en los demás repositorios (cambio de la tarea 98: una caché nueva todavía no tiene los mensajes viejos y los avisos los tomarían como nuevos). Sin internet y sin caché, la conversación se queda cargando |
| 7 | Avisos | Que llegue un mensaje nuevo se avisa en la tarea 98 |

## Excepción a "XML igual" y a "mismo comportamiento que la base"
- Nuevos: `fragment_conversaciones.xml`, `fragment_mensajes.xml`, `item_conversacion.xml`, `item_mensaje.xml`.
- Cambian: `fragment_menu.xml` (tarjeta Mensajes), `fragment_perfil_cliente.xml` (tarjeta Mensajes), `nav_graph.xml` (dos pantallas y sus acciones).
- La base no tiene mensajes.

## Reglas (`firestore.rules`)
- `match /mensajes/{docId}`: leer el personal o el cliente de la conversación. Crear: el Cliente en su conversación (`delCliente == true`) o el personal (`delCliente == false`), siempre con su propio id de usuario, solo los campos de la tabla y texto de 1 a 500 letras. No se cambian ni se borran.
- La usuaria publica el archivo en la consola.

## Archivos
- **Crear:** esta tarea; `modelo/mensaje/Mensaje.kt`, `modelo/mensaje/MensajeRepository.kt`; `vistamodelo/mensaje/ConversacionesViewModel.kt`, `vistamodelo/mensaje/MensajesViewModel.kt`; `vista/mensaje/ConversacionesFragment.kt`, `vista/mensaje/MensajesFragment.kt`; los 4 XML nuevos.
- **Modificar:** `modelo/AppModule.kt`; `vistamodelo/menu/MenuViewModel.kt`, `vista/menu/MenuFragment.kt`, `res/layout/fragment_menu.xml`; `vistamodelo/cliente/PerfilClienteViewModel.kt`, `vista/cliente/PerfilClienteFragment.kt`, `res/layout/fragment_perfil_cliente.xml`; `res/navigation/nav_graph.xml`; `res/values/strings.xml`; `firestore.rules`; `CLAUDE.md`, `tareas/manual-de-pruebas-ligero.md`, `tareas/estados.md`.

## Criterio de terminado
- Compila; sin `Long` ni `Double`; Firebase solo en `modelo/`.
- `maria` → Mi perfil → Mensajes: lista vacía con la ayuda; escribe "Quiero una visita de poda el viernes" → se ve a la derecha.
- `vendedor` → Mensajes: María López con **Por responder**; abre la conversación, contesta → el renglón deja de decir Por responder. `maria` ve la respuesta con el nombre de quien contestó.
- Un mensaje vacío no se envía (`Campo obligatorio`). El Jardinero no ve la tarjeta.
- Un Cliente no lee la conversación de otro (reglas).
- Se reporta en `tareas/estados.md`.
