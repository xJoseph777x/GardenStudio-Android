# Tarea 89: Firebase en Valoración y Portafolio (rama `ligero`)

## Objetivo
Cuarta fase de la persistencia: las calificaciones y los trabajos destacados del portafolio se guardan en Cloud Firestore con el patrón de las tareas 86 a 88. Las pantallas, los XML y las reglas de negocio no cambian.

## Qué cambia
| Repositorio | Colección | Datos de ejemplo (una sola vez) |
|---|---|---|
| `CalificacionRepository` | `calificaciones` | 1 calificación (id 1, de la visita 5, jardinero 2, 5 estrellas) |
| `PortafolioRepository` | `destacados` (un documento por registro destacado, con nombre = id del registro) | Ninguno: al principio no hay destacados |

- **Calificación:** fecha y hora como texto; `comentario` y `usuarioId` pueden ir vacíos (`null`). Id nuevo = mayor + 1.
- **Destacar:** marcar escribe el documento `destacados/<registroId>`; quitar lo borra. La lista se actualiza enseguida.
- **Destacados vacíos:** una colección sin destacados es lo normal, así que también se acepta vacía desde la caché (no se espera al servidor ni se escriben datos de ejemplo).
- **Trabajos:** `PortafolioRepository.trabajos` espera a que lleguen los registros, las visitas y los destacados.

**ViewModels:**
- Listas (`CalificacionViewModel` ranking, `PorCalificarViewModel`, `PortafolioViewModel`): el estado empieza en `CARGANDO` y pasa a `ERROR` si Firestore no deja leer. Esperan también a los jardines y clientes que usan para los nombres.
- `HistorialJardineroViewModel` y `PortafolioClienteViewModel`: se vuelven a armar solos con un `MediatorLiveData` y el estado sale de ese resultado (como `EstadoCuentaViewModel`), en vez de asignarlo a mano.
- `CalificarVisitaViewModel`: se arma **una sola vez**, cuando ya llegaron las visitas, las calificaciones y los jardines (como `RegistroVisitaViewModel`). Así no muestra el error un instante después de enviar (la visita ya queda calificada).

## Qué no se hace
- Usuarios y jardineros siguen en memoria (tarea 90).
- El Dashboard ya espera a las calificaciones (`?: return`); no se toca.
- Sin cambios de XML ni de Fragments.

## Archivos a modificar
- `modelo/calificacion/CalificacionRepository.kt`, `modelo/portafolio/PortafolioRepository.kt`
- `vistamodelo/calificacion/CalificacionViewModel.kt`, `CalificarVisitaViewModel.kt`, `HistorialJardineroViewModel.kt`, `PorCalificarViewModel.kt`
- `vistamodelo/portafolio/PortafolioViewModel.kt`, `PortafolioClienteViewModel.kt`
- `CLAUDE.md` (plan: tarea 89 hecha), `tareas/estados.md`

## Criterio de terminado
- Compila; sin `Long` ni `Double`; Firebase solo en `modelo/`; sin XML tocados.
- Firestore: `calificaciones` con su dato de ejemplo.
- En el emulador: Ranking con la calificación de ejemplo; registrar una visita y calificarla (sale de "Por calificar", sube en el Ranking y en el historial del jardinero); registrar una visita con foto, verla en el Portafolio, destacarla y quitarle el destacado; "Mi jardín" del cliente muestra el trabajo. Todo sigue después de cerrar la app.
- Se reporta en `tareas/estados.md`.
