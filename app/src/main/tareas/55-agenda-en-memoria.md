# Tarea 55: Módulo 7, Agenda de visitas en memoria

## Objetivo
Fase 2. La agenda, el alta de visita y la reasignación de jardinero funcionan con datos en memoria. Patrón de las tareas 51 a 54.

Decisiones de la usuaria (23/10/2026):
- **Estados de visita:** Programada, Realizada y Cancelada. La Agenda crea visitas programadas y puede cancelarlas; el Registro de visitas (módulo 8) las marcará como realizadas.
- **Jardineros antes de la fase 4:** lista de ejemplo en memoria (id, nombre y zona). En la fase 4 se cambian por los usuarios con rol Jardinero y se conserva el id.
- **Zonas:** una zona por jardinero. Al reasignar se muestran los jardineros de la zona del jardín; si no hay ninguno, todos. La zona de la visita es la de su jardín (decisión de la tarea 52).
- **Lista:** visitas programadas de hoy en adelante, por fecha y hora, con filtro por zona. Un jardinero no puede tener dos visitas programadas a la misma fecha y hora.

Decisiones de esta tarea (recomendación, cambiables):
- **Fecha y hora:** se eligen con `MaterialDatePicker` y `MaterialTimePicker` (vienen en Material, sin librerías nuevas). No se aceptan fechas ni horas que ya pasaron.
- **Obligatorios del alta:** jardín, fecha, hora y jardinero. La zona se muestra sola al elegir el jardín (no se edita).
- **Cancelar:** botón en cada fila con confirmación. La visita cancelada sale de la Agenda pero se conserva.
- **"Programar visita"** del detalle del jardín (módulo 4) abre el alta con ese jardín ya elegido.

## Archivos a crear
- java/.../domain/Jardinero.kt
- java/.../domain/Visita.kt (`Visita`, `EstadoVisita`, `HorarioOcupadoException`)
- java/.../domain/ValidacionVisita.kt
- java/.../data/repository/JardineroRepository.kt, InMemoryJardineroRepository.kt
- java/.../data/repository/VisitaRepository.kt, InMemoryVisitaRepository.kt
- java/.../ui/visita/VisitaTexto.kt (fecha y hora para mostrar)
- tareas/55-agenda-en-memoria.md

## Archivos a modificar
- java/.../ui/AppModule.kt
- java/.../ui/visita/VisitaViewModel.kt, VisitaFragment.kt
- java/.../ui/visita/VisitaFormViewModel.kt, VisitaFormFragment.kt
- java/.../ui/visita/ReasignarVisitaViewModel.kt, ReasignarVisitaFragment.kt
- res/layout/fragment_visita.xml, item_visita.xml, fragment_visita_form.xml, fragment_reasignar_visita.xml
- Módulo 4: java/.../data/repository/JardinRepository.kt, InMemoryJardinRepository.kt (todos los jardines); java/.../ui/jardin/JardinDetalleViewModel.kt, JardinDetalleFragment.kt; res/layout/fragment_jardin_detalle.xml ("Programar visita")
- res/navigation/nav_graph.xml
- res/values/strings.xml
- CLAUDE.md, tareas/estados.md

## Requisitos

### Dominio
- `Jardinero(id: Long, nombre, zona)`.
- `Visita(id: Long, jardinId, jardineroId, fecha: LocalDate, hora: LocalTime, estado: EstadoVisita)`.
- `DatosVisita.validar(ahora)`: obligatorios; fecha y hora no anteriores a `ahora`.
- `mismaZona(a, b)`: compara zonas sin distinguir mayúsculas ni espacios de los extremos.

### Repositorios en memoria
- `JardineroRepository`: `observarJardineros()`, `obtenerJardinero(id)`. Datos de ejemplo: 4 jardineros en las zonas de los jardines de ejemplo, con la marca `DATOS-EJEMPLO`.
- `VisitaRepository`: `observarVisitas()`, `obtenerVisita(id)`, `agregarVisita(visita)`, `reasignarVisita(visitaId, jardineroId)`, `cancelarVisita(visitaId)` (`suspend` + `Result`).
- `InMemoryVisitaRepository`:
  - `MutableStateFlow` y `Mutex`; ids por contador; ordenadas por fecha y hora.
  - Revisa que existan el jardín y el jardinero, que la fecha y hora no hayan pasado y que el jardinero no tenga otra visita programada a esa fecha y hora (`HorarioOcupadoException`).
  - Solo se reasignan o cancelan visitas programadas.
  - Datos de ejemplo con la marca `DATOS-EJEMPLO`, con fechas relativas a hoy (4 programadas y 1 realizada).
- `JardinRepository.observarTodosLosJardines()` (módulo 4).
- `AppModule`: una sola instancia de cada uno.

### Agenda (`VisitaFragment`)
- Barra de progreso, error y lista vacía. `Flow` con `.catch`; `ListAdapter` con `DiffUtil`.
- Cada fila: fecha y hora, jardín, cliente, jardinero y zona; botones Reasignar y Cancelar (con confirmación).
- Filtro por zona: "Todas" y las zonas de las visitas que se muestran.
- Botón definitivo `btnNuevaVisita`. Se borran `btnDevNuevaVisita` y `btnDevReasignarVisita`.

### Alta (`VisitaFormFragment`)
- Recibe `jardinId` opcional (`-1` sin jardín).
- Jardín ("Jardín · Cliente") y jardinero ("Nombre · Zona") con menús desplegables (`setSimpleItems`). La zona se muestra al elegir el jardín.
- Fecha y hora con los selectores de Material; se vuelven a enlazar si la pantalla gira con un selector abierto.
- Errores por campo; horario ocupado en el campo del jardinero; aviso al guardar y regreso.

### Reasignar (`ReasignarVisitaFragment`)
- Recibe `visitaId`. Estados `Loading`, `Success` y `Error`.
- Tarjeta con fecha y hora, jardín y zona; jardinero actual.
- Opciones: jardineros de la zona sin el actual; si no hay, todos sin el actual (el texto de ayuda cambia).
- Confirmar con `llamadaSegura`; horario ocupado en el campo; aviso y regreso.

### Jardín (módulo 4)
- `btnProgramarVisita` con `@{() -> viewModel.onProgramarVisita()}`, `Event` y navegación al alta con `jardinId`.

### Navegación
- `visitaFragment`: `action_visita_to_visita_form` y `action_visita_to_reasignar_visita`; se borran las dos acciones `dev`.
- `visitaFormFragment`: argumento `jardinId` (`long`, `-1L` por defecto).
- `reasignarVisitaFragment`: argumento `visitaId` (`long`).
- `jardinDetalleFragment`: `action_jardin_detalle_to_visita_form`.

## Restricciones
- Sin edición de visitas (solo alta, reasignación y cancelación). Sin duración de la visita: el choque es por la misma fecha y hora.
- Sin registro de visita (módulo 8) ni calificación (módulo 11). El historial de mantenimiento del jardín sigue en maqueta.
- Sin usuarios ni roles (fase 4). El Dashboard ("Visitas de hoy") sigue con datos temporales.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos.
- Se borran 2 accesos temporales; se tachan en "Pendientes de borrado".
- En el emulador: 4 visitas de ejemplo de hoy en adelante; el filtro por zona las reduce. Programar una visita desde el detalle de un jardín la muestra en la Agenda. Programar otra con el mismo jardinero, fecha y hora marca el error. Reasignar cambia el jardinero de la fila. Cancelar la quita de la lista.
