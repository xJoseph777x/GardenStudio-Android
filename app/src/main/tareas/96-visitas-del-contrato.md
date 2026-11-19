# Tarea 96: Las visitas del contrato se programan solas (rama `ligero`)

> **Estado: HECHA (19/11/2026), probada en el emulador (ver `estados.md`).** La usuaria eligió poner el jardinero y la hora en el formulario del contrato (19/11/2026).

## Problema
- Un contrato dice cuántas visitas al mes lleva, pero nadie las programa: el Administrador tiene que darlas de alta una por una en la Agenda.

## Cómo queda
| # | Tema | Decisión |
|---|---|---|
| 1 | Campos nuevos | En "Nuevo contrato", después de "Visitas al mes": **Jardinero de las visitas** y **Hora de las visitas**, los dos obligatorios. Se proponen los jardineros de la zona del jardín elegido; si no hay ninguno, todos (como al reasignar). Al cambiar de jardín se quita el jardinero |
| 2 | Fechas | En cada mes de la vigencia (el mismo que el de las mensualidades: desde el día de inicio), las visitas se reparten a lo largo del mes: la primera el día que empieza ese mes y las demás cada `días del mes / visitas al mes` días. Ninguna pasa del fin del contrato. Como máximo una por día |
| 3 | Fechas pasadas | Un contrato que ya empezó solo programa las visitas que todavía no pasaron (fecha y hora), igual que la Agenda no programa en el pasado |
| 4 | Todo o nada | El contrato, sus mensualidades y sus visitas se guardan en un solo lote. Si el jardinero ya tiene otra visita programada a la misma fecha y hora en alguna de las fechas, no se guarda nada y sale el error en el campo del jardinero |
| 5 | Límite | Un lote de Firestore acepta 500 escrituras. Si contrato + mensualidades + visitas pasan de 500, no se guarda y sale el error en "Visitas al mes" |
| 6 | Aviso en el formulario | Debajo de la hora: "Se programarán N visitas en la Agenda" (como el texto de las mensualidades) |
| 7 | El contrato no cambia | El documento del contrato sigue igual: el jardinero y la hora quedan en cada visita. Las visitas son visitas normales: se reasignan, se cancelan y se registran como las demás |

## Excepción a "XML igual" y a "mismo comportamiento que la base"
`fragment_contrato_form.xml`: dos campos nuevos (jardinero y hora) y el texto de las visitas que se programarán. En la base el contrato no programa visitas.

## Archivos
- **Crear:** esta tarea.
- **Modificar:**
  - `modelo/contrato/Contrato.kt` (`fechasVisitas()`, `DemasiadasVisitasException`), `ValidacionContrato.kt` (jardinero y hora obligatorios), `ContratoRepository.kt` (programa las visitas en el lote).
  - `modelo/visita/VisitaRepository.kt` (`programarVisitas(..., lote)`).
  - `modelo/AppModule.kt` (el repositorio de contratos recibe el de visitas).
  - `vistamodelo/contrato/ContratoFormViewModel.kt`, `vista/contrato/ContratoFormFragment.kt`.
  - `res/layout/fragment_contrato_form.xml`, `res/values/strings.xml`.
  - `CLAUDE.md`, `tareas/manual-de-pruebas-ligero.md`, `tareas/estados.md`.

## Criterio de terminado
- Compila; sin `Long` ni `Double`; Firebase solo en `modelo/`.
- Sin jardinero o sin hora: `Campo obligatorio` en cada uno.
- Contrato de María, Jardín Norte, 4 visitas al mes, de hoy a +3 meses, con un jardinero del Norte a las 10:00: se guarda y la Agenda muestra sus visitas (unas 12) con ese jardinero y esa hora.
- Otro contrato con el mismo jardinero, a la misma hora y con fechas que coinciden: error en el jardinero y no se guarda nada (ni contrato ni mensualidades).
- Se reporta en `tareas/estados.md`.
