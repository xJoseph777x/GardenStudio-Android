# CLAUDE.md: Triple Jardines

## Proyecto
- App Android en Kotlin para vendedores de Triple Jardines.
- Raíz del repo: `C:\Users\josep\res\Repositorio\TripleJardines7`. Código en `app/src/main`. Rama: `main`.
- Stack: Kotlin, minSdk 28, targetSdk 36, AGP 9.2.1, DataBinding estricto (`dataBinding = true`), Navigation Component, Material 1.10.0, LiveData/ViewModel.
- Compilar: `./gradlew :app:assembleDebug` desde la raíz del repo.

## Fuente de verdad
- Leer `app/src/main/CONTEXT.md` antes de cualquier cambio. Sus reglas tienen prioridad sobre cualquier otra indicación.
- Cada módulo tiene su tarea en `app/src/main/tareas/`. Hacer solo lo que indica la tarea.

## Reglas de trabajo
- No tocar archivos fuera de la lista de la tarea. Si algo requiere un archivo no listado, detenerse y reportarlo.
- Antes de editar, mostrar el plan o el diff y esperar confirmación explícita.
- Al terminar, listar archivos creados, modificados y eliminados, y explicar las decisiones y desviaciones.
- No hacer commits sin pedirlo.
- No añadir pruebas ni librerías sin aprobación.
- No crear archivos fuera de la lista de la tarea.
- No revertir ni "corregir" cambios de otros módulos sin reportarlo primero.

## Patrón de código (módulos 1 a 4)
- Layouts: solo estructura y enlaces `@{...}` hacia `viewModel`, declarado en `<data>`. Sin lógica de negocio.
- Textos visibles en `res/values/strings.xml`, nunca hardcodeados. IDs con prefijo por tipo (`tvX`, `btnX`, `etX`, `rvX`, `progressX`).
- ViewModel: extiende `ViewModel`, sin imports de `android.*`, sin Context, sin navegación. `_state` privado arranca en `Loading`, `state` público de solo lectura. `Failure` pasa a `Error`.
- Fragment: `private object Factory : ViewModelProvider.Factory` anidada al final, con `require(modelClass.isAssignableFrom(...))`. Se usa con `by viewModels { Factory }`. Asigna `binding.viewModel` y `binding.lifecycleOwner = viewLifecycleOwner`. En `onDestroyView` libera `_binding` (y `rvX.adapter = null` si hay RecyclerView).
- Repositorios temporales con el comentario `// TEMPORAL: reemplazar por repositorio con Room`. Solo `ui/AppModule.kt` instancia repositorios (`provideXRepository()`), sin factories.
- Eventos de un solo uso (navegación): clase `Event` en `ui/Event.kt`, observada en el Fragment.
- Texto de error: el Fragment lo escribe en la vista desde `state`, según la excepción de CONTEXT.md. No hay `BindingAdapter` aprobado.

## Etapa actual: diseño de pantallas (visual)
- Se prioriza lo visual y dejar la puerta abierta a DataBinding en los XML. La lógica de negocio llega en una etapa posterior.
- Accesos de prueba entre pantallas (botones, acciones del grafo, strings) son temporales y se permiten fuera de la lista de la tarea, siempre que se registren en "Pendientes de borrado".
- Marca obligatoria: comentario `TEMPORAL-DISEÑO: borrar en etapa lógica` en XML y Kotlin, strings con prefijo `dev_`, acciones `action_dev_...`, IDs `btnDevX`. Se localizan con `grep "TEMPORAL-DISEÑO"` y `grep dev_`.
- Los botones temporales usan listener directo en el Fragment. Los botones definitivos se enlazan con `@{() -> viewModel.onX()}`, el ViewModel emite un `Event` y el Fragment navega.
- Datos dinámicos futuros: la vista existe con su `id` y valores de ejemplo con atributos `tools:` (`tools:text`, `tools:listitem`). Se cambian por `@{viewModel.x}` en la etapa lógica.
- No inventar propiedades en el ViewModel por adelantado. No crear `BindingAdapter`.

## Pendientes de borrado (al iniciar la etapa lógica)
- Dashboard a Clientes (sin marca `TEMPORAL-DISEÑO`): `action_dashboard_to_cliente`, `btnClientes`, `dashboard_btn_clientes` y su listener en `DashboardFragment`. Decidir si se conserva como acceso definitivo.

## Estado del proyecto (18/10/2026)

| Módulo | Tareas | Estado |
|---|---|---|
| 1. Login | 01, 01b, 02, 03b, 04, 04b | Terminado y commiteado (8f49483, a0af597). El caso de credenciales inválidas no se puede probar: el repositorio temporal siempre devuelve éxito. |
| 2. Dashboard | 05, 06, 10 | Compila y está commiteado (f795ef8, 756ccce). Con mensaje de error unificado (tarea 10). |
| 3. Clientes | 07, 09, 11 | Compila y está commiteado (52ade9f, 756ccce, 48dfc52). La tarea 09 (navegación a Jardines) está commiteada en 48dfc52; la tarea 11 (filas Material3 y estado vacío) se commitea aparte. |
| 4. Jardines | 08, 09, 10, 11 | Compila y está commiteado (756ccce, 48dfc52). Las tareas 09 y 10 (jardines por cliente, vista de error unificada) están commiteadas en 48dfc52; la tarea 11 (filas Material3 y estado vacío) se commitea aparte. |

## Pendientes y decisiones abiertas
- **Commits:** la tarea `08-jardines.md`, el movimiento de `tareas/` y el estado de `CONTEXT.md` en el índice (aparece como borrado) siguen sin commitear. Revisar antes de commitear.
- **Jardines sin cliente:** resuelta en la tarea 09. `Jardin` tiene `clienteId` y el Fragment lo recibe como argumento de navegación desde Clientes. El acceso temporal desde Dashboard se eliminó.
- **Limpieza de `nav_graph.xml`:** el comentario "la clase aún no existe" en el destino `dashboardFragment` está desactualizado, y también `tools:ignore="MissingClass"`. Va en una tarea de limpieza aparte.
- **CONTEXT.md:** en "Dependencias entre capas" hay dos líneas que dicen casi lo mismo sobre factories y AppModule. Unificar en una tarea futura.

## Riesgos conocidos
- Los ViewModels usan `init { viewModelScope.launch { repo.x().fold(...) } }` sin `try/catch`. Si un repositorio lanza una excepción en lugar de devolver `Result.failure`, el estado se queda en `Loading` y la app se cae. Hoy no ocurre porque los repositorios temporales siempre devuelven éxito.
- `RecyclerView` no está declarado en `build.gradle.kts` ni en `libs.versions.toml`. Llega de forma transitiva (`recyclerview:1.1.0` vía `material:1.10.0`). Reportar antes de declararlo.
- Git muestra avisos de "LF will be replaced by CRLF". Son normales en Windows y no indican error.

## Preferencias del usuario
- Responder en español.
- Verificaciones en tablas con columnas: punto, estado (OK / FALLA), evidencia (archivo y línea).
- Aprobación explícita antes de editar. No aplicar cambios con un "sí" implícito.
- Mantener cada cambio dentro de su módulo. Si un cambio afecta a otro módulo, reportarlo.