# Tarea 59: Módulo 11, Valoración de jardineros en memoria

## Objetivo
Fase 3. El cliente califica cada visita realizada (1 a 5 estrellas y comentario opcional). El administrador consulta el ranking de jardineros y el historial de calificaciones de cada uno. Patrón de las tareas 51 a 58.

Decisiones de la usuaria (23/10/2026):
- **Captura sin usuarios (hasta la fase 4), por dos caminos:** al finalizar el registro de una visita (módulo 8) se abre "Calificar servicio" para que el cliente califique en ese teléfono, con opción de omitir. Además, el Ranking tiene "Por calificar", con las visitas realizadas sin calificación, para capturarlas después.
- **Qué se califica:** solo visitas Realizadas y sin calificación. Una calificación por visita, que no se edita. Sin límite de tiempo.
- **Ranking:** mayor promedio primero; si empatan, el de más calificaciones (y luego por nombre). Los jardineros sin calificaciones salen al final con "Sin calificaciones" y sin posición.

Decisiones de esta tarea (recomendación, cambiables):
- La calificación guarda el jardinero de la visita (al calificar ya no se puede reasignar: solo se reasignan las programadas).
- El promedio se muestra con un decimal ("4.5").
- El historial del jardinero muestra sus calificaciones por fecha de la visita, de la más reciente a la más antigua, y cuenta sus visitas realizadas.
- Calificación de ejemplo para la visita realizada de ejemplo (Ana Torres, Jardín Norte), con la marca `DATOS-EJEMPLO`.

## Archivos a crear
- java/.../domain/Calificacion.kt (`Calificacion`, `ResumenJardinero`, `rankingJardineros`, `VisitaYaCalificadaException`)
- java/.../domain/ValidacionCalificacion.kt (`CampoCalificacion`, `DatosCalificacion`)
- java/.../data/repository/CalificacionRepository.kt, InMemoryCalificacionRepository.kt
- java/.../ui/calificacion/CalificacionTexto.kt (promedio con un decimal)
- java/.../ui/calificacion/PorCalificarFragment.kt, PorCalificarViewModel.kt
- res/layout/fragment_por_calificar.xml, item_por_calificar.xml
- tareas/59-valoracion-en-memoria.md

## Archivos a modificar
- java/.../ui/AppModule.kt
- java/.../ui/calificacion/CalificacionViewModel.kt, CalificacionFragment.kt
- java/.../ui/calificacion/CalificarVisitaViewModel.kt, CalificarVisitaFragment.kt
- java/.../ui/calificacion/HistorialJardineroViewModel.kt, HistorialJardineroFragment.kt
- res/layout/fragment_calificacion.xml, fragment_calificar_visita.xml, fragment_historial_jardinero.xml
- res/layout/item_calificacion_jardinero.xml (`rbPromedio` → `ratingPromedio`), item_calificacion_visita.xml (solo el comentario)
- Módulo 8: java/.../ui/registro/RegistroVisitaFragment.kt (al guardar abre "Calificar servicio" en lugar de volver a la Agenda)
- res/navigation/nav_graph.xml
- res/values/strings.xml
- CLAUDE.md, tareas/estados.md

## Requisitos

### Dominio
- `Calificacion(id, visitaId, jardineroId, estrellas, comentario?, fechaHora)`.
- `ResumenJardinero(jardinero, cantidad, promedio?)`; `rankingJardineros(jardineros, calificaciones)` con el orden de la decisión.
- `DatosCalificacion(visitaId, estrellas, comentario).validar()`: estrellas de 1 a 5 obligatorias. `aCalificacion(jardineroId, fechaHora)`: comentario vacío → `null`.

### Repositorio
- `CalificacionRepository`: `observarCalificaciones()` (`Flow`), `estaCalificada(visitaId)` y `calificarVisita(calificacion)` (`suspend` + `Result`).
- `InMemoryCalificacionRepository`: con `Mutex`; revisa que la visita exista, esté Realizada y no tenga calificación (`VisitaYaCalificadaException`); toma el jardinero de la visita y revisa las estrellas.
- `AppModule`: una sola instancia.

### Ranking (`CalificacionFragment`)
- Estados `Loading`, `Success`, `Empty` (sin jardineros) y `Error`.
- Fila: posición (o "–"), nombre, cantidad de calificaciones (o "Sin calificaciones"), promedio y estrellas.
- Clic en una fila → historial del jardinero.
- Botón "Por calificar (n)" con el número de visitas realizadas sin calificación.

### Por calificar (`PorCalificarFragment`, pantalla nueva)
- Visitas realizadas sin calificación, de la más reciente a la más antigua: fecha y hora, jardín, cliente y jardinero; botón "Calificar".
- Estados `Loading`, `Success`, `Empty` y `Error`. Se actualiza sola al calificar.

### Calificar servicio (`CalificarVisitaFragment`)
- Recibe `visitaId`. `Loading`; `Error` si la visita no existe, no está realizada o ya tiene calificación; luego el formulario.
- Tarjeta con fecha y hora, jardín y jardinero.
- Estrellas y comentario con doble vía; error si no hay estrellas.
- "Enviar calificación" con `llamadaSegura`; aviso al guardar y regreso. "Omitir" regresa sin guardar (la visita queda en "Por calificar").

### Historial del jardinero (`HistorialJardineroFragment`)
- Recibe `jardineroId`. `Loading`, `Error` (jardinero no existe) o los datos.
- Resumen: nombre, promedio y estrellas (o "Sin calificaciones"), cantidad de calificaciones y visitas realizadas.
- Lista: fecha de la visita, jardín, estrellas y comentario (oculto si no hay); texto si no hay ninguna.

### Registro de visitas (módulo 8)
- Al finalizar el registro se abre "Calificar servicio" con esa visita; el registro sale de la pila, así que "Omitir", "Enviar" y Atrás regresan a la Agenda.

### Navegación
- `calificacionFragment`: `action_calificacion_to_historial_jardinero`, `action_calificacion_to_por_calificar`.
- `porCalificarFragment` (nuevo): `action_por_calificar_to_calificar_visita`.
- `calificarVisitaFragment`: argumento `visitaId` (`long`). `historialJardineroFragment`: argumento `jardineroId` (`long`).
- `registroVisitaFragment`: `action_registro_visita_to_calificar_visita` con `popUpTo` del registro (inclusive).
- Se borran `action_dev_calificacion_to_calificar_visita`, `action_dev_calificacion_to_historial_jardinero`, `btnDevCalificarVisita`, `btnDevHistorialJardinero`, `dev_btn_calificar_visita`, `dev_btn_historial_jardinero` y sus listeners; se tachan en `CLAUDE.md`.

## Restricciones
- Sin notificaciones reales (se abre la pantalla en el mismo teléfono). Sin editar ni borrar calificaciones.
- Sin usuarios (fase 4): no se guarda quién califica. La tarjeta "Calificar servicios" del perfil del cliente se conecta en la fase 4.
- Sin reportes ni dashboard (módulos 13 y 2).
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos.
- En el emulador: el Ranking muestra a Ana Torres en 1.º con 5.0 y "1 calificación", y a los demás con "Sin calificaciones". "Por calificar (0)". Registrar la visita atrasada (Luis Méndez, Jardín Sur) abre "Calificar servicio"; con 4 estrellas, Luis queda 2.º con 4.0. Registrar la de hoy (Carlos Ramírez) y omitir: "Por calificar (1)"; calificarla desde ahí la quita de la lista. Enviar sin estrellas muestra el error. El historial de Luis muestra la visita del Jardín Sur con 4 estrellas.
