# Estados de verificación

## Tarea 43: Reasignar visita (maqueta visual)

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| `ReasignarVisitaViewModel : ViewModel()`, sin constructor, propiedades ni funciones, sin `android.*` | OK | `ui/visita/ReasignarVisitaViewModel.kt:1-6` |
| `ReasignarVisitaFragment` con `inflate`, `viewModel`, `lifecycleOwner`, `by viewModels()` y `_binding = null` | OK | `ui/visita/ReasignarVisitaFragment.kt:16-36` |
| `<layout>` con `<data>` y `viewModel` de tipo `ReasignarVisitaViewModel`; raíz `NestedScrollView` con `tools:context` | OK | `res/layout/fragment_reasignar_visita.xml:6-18` |
| `cardVisita` con `tvFechaHora`, `tvJardin` y `tvZona` (`tools:text`) y comentario | OK | `res/layout/fragment_reasignar_visita.xml:34-75` |
| Sección Jardinero actual: `tvJardineroActual` | OK | `res/layout/fragment_reasignar_visita.xml:77-94` |
| Sección Nuevo jardinero: `tilJardinero` (menú con `helperText` de zona) y comentario | OK | `res/layout/fragment_reasignar_visita.xml:96-122` |
| `btnConfirmar` sin `onClick` ni listener | OK | `res/layout/fragment_reasignar_visita.xml:124-131` |
| Layout nuevo sin textos fijos ni `@{...}` | OK | `grep` de `@{`, `android:text="`, `android:hint="` y `helperText="` sin `@`: sin resultados |
| `btnDevReasignarVisita` después de `btnDevRegistrarVisita`, con comentario TEMPORAL-DISEÑO | OK | `res/layout/fragment_visita.xml:75-83` |
| Listener temporal en `VisitaFragment` | OK | `ui/visita/VisitaFragment.kt:44-47` |
| Acción `action_dev_visita_to_reasignar_visita` y destino `reasignarVisitaFragment` | OK | `res/navigation/nav_graph.xml:187-190`, `res/navigation/nav_graph.xml:387-391` |
| Strings nuevos sin modificar existentes | OK | `res/values/strings.xml:268-275` |
| `item_visita.xml` sin tocar (su `btnReasignar` se conecta en la etapa lógica) | OK | `git status`: no aparece |
| `grep TEMPORAL-DISEÑO` (sin `.md`): de 116 a 120 marcas | OK | `VisitaFragment.kt`, `fragment_visita.xml`, `nav_graph.xml`, `strings.xml` |
| `CLAUDE.md`: pendiente de borrado, fila del módulo 7 y nota "Botón Reasignar" | OK | `CLAUDE.md:97`, `CLAUDE.md:109`, `CLAUDE.md:119` |
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug`: BUILD SUCCESSFUL, sin warnings |

### Archivos creados
- `ui/visita/ReasignarVisitaViewModel.kt`, `ui/visita/ReasignarVisitaFragment.kt`, `res/layout/fragment_reasignar_visita.xml`, `tareas/43-reasignar-visita-maqueta.md`.

### Archivos modificados
- `ui/visita/VisitaFragment.kt`, `res/layout/fragment_visita.xml`, `res/navigation/nav_graph.xml`, `res/values/strings.xml`, `CLAUDE.md`, `tareas/estados.md`.

### Desviaciones / notas
- **Solo el jardinero:** la reasignación cambia el jardinero; cambiar fecha, hora o jardín sería editar la visita (otra pantalla, si el equipo la pide).
- **Agenda con cuatro botones temporales:** la lista de la Agenda tiene ahora cuatro accesos temporales debajo; en pantallas pequeñas le quitan espacio. Desaparecen al borrar los TEMPORAL-DISEÑO.
- **Pendiente de revisión manual:** el menú de jardineros se abre vacío.
- No se hizo commit.

## Tarea 42: Historial de un jardinero (maqueta visual)

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| `HistorialJardineroViewModel : ViewModel()`, sin constructor, propiedades ni funciones, sin `android.*` | OK | `ui/calificacion/HistorialJardineroViewModel.kt:1-6` |
| `HistorialJardineroFragment` con `inflate`, `viewModel`, `lifecycleOwner`, `by viewModels()` y `_binding = null` | OK | `ui/calificacion/HistorialJardineroFragment.kt:16-36` |
| `<layout>` con `<data>` y `viewModel` de tipo `HistorialJardineroViewModel`; raíz `NestedScrollView` con `tools:context` | OK | `res/layout/fragment_historial_jardinero.xml:5-17` |
| `cardResumen` con `tvJardinero`, `tvPromedio`, `ratingPromedio` (indicador), `tvCantidad` y `tvVisitas`, y comentario | OK | `res/layout/fragment_historial_jardinero.xml:33-102` |
| `rvCalificaciones` con `item_calificacion_visita` (3 filas) | OK | `res/layout/fragment_historial_jardinero.xml:104-121` |
| `item_calificacion_visita.xml`: `tvFecha`, `ratingCalificacion` (indicador), `tvJardin` y `tvComentario` (3 líneas máx.) | OK | `res/layout/item_calificacion_visita.xml:22-62` |
| RatingBar nuevas con prefijo `ratingX` | OK | `ratingPromedio`, `ratingCalificacion` |
| Layouts nuevos sin textos fijos ni `@{...}` | OK | `grep` de `@{`, `android:text="` y `android:hint="` sin `@`: sin resultados |
| `btnDevHistorialJardinero` después de `btnDevCalificarVisita`, con comentario TEMPORAL-DISEÑO | OK | `res/layout/fragment_calificacion.xml:47-55` |
| Listener temporal en `CalificacionFragment` | OK | `ui/calificacion/CalificacionFragment.kt:39-42` |
| Acción `action_dev_calificacion_to_historial_jardinero` y destino `historialJardineroFragment` | OK | `res/navigation/nav_graph.xml:272-275`, `res/navigation/nav_graph.xml:376-380` |
| Strings nuevos sin modificar existentes | OK | `res/values/strings.xml:264-267` |
| `item_calificacion_jardinero.xml` (tarea 26) sin tocar | OK | `git status`: no aparece |
| `grep TEMPORAL-DISEÑO` (sin `.md`): de 112 a 116 marcas | OK | `CalificacionFragment.kt`, `fragment_calificacion.xml`, `nav_graph.xml`, `strings.xml` |
| `CLAUDE.md`: pendiente de borrado, fila del módulo 11 y nota del prefijo `rbPromedio` | OK | `CLAUDE.md:96`, `CLAUDE.md:112`, `CLAUDE.md:118` |
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug`: BUILD SUCCESSFUL, sin warnings |

### Archivos creados
- `ui/calificacion/HistorialJardineroViewModel.kt`, `ui/calificacion/HistorialJardineroFragment.kt`, `res/layout/fragment_historial_jardinero.xml`, `res/layout/item_calificacion_visita.xml`, `tareas/42-historial-jardinero-maqueta.md`.

### Archivos modificados
- `ui/calificacion/CalificacionFragment.kt`, `res/layout/fragment_calificacion.xml`, `res/navigation/nav_graph.xml`, `res/values/strings.xml`, `CLAUDE.md`, `tareas/estados.md`.

### Desviaciones / notas
- **Prefijo `rbPromedio` (tarea 26):** la RatingBar del ranking usa `rb`, que en `CLAUDE.md` es RadioButton. No se cambió (es otra tarea); quedó anotado en "Pendientes y decisiones abiertas" para renombrarla a `ratingPromedio`.
- **Clic en el ranking sin conectar:** en la etapa lógica, tocar un jardinero del ranking debe abrir este historial con su id.
- **Pendiente de revisión manual:** en el dispositivo el resumen sale sin valores y la lista vacía.
- No se hizo commit.

## Tarea 41: Alta de insumo (maqueta visual)

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| `InsumoFormViewModel : ViewModel()`, sin constructor, propiedades ni funciones, sin `android.*` | OK | `ui/insumo/InsumoFormViewModel.kt:1-6` |
| `InsumoFormFragment` con `inflate`, `viewModel`, `lifecycleOwner`, `by viewModels()` y `_binding = null` | OK | `ui/insumo/InsumoFormFragment.kt:16-36` |
| `<layout>` con `<data>` y `viewModel` de tipo `InsumoFormViewModel`; raíz `NestedScrollView` con `tools:context` | OK | `res/layout/fragment_insumo_form.xml:6-18` |
| Sección Datos: `tilNombre`, `tilTipo` (menú) y `tilPlanta` (menú con `helperText`), con comentarios | OK | `res/layout/fragment_insumo_form.xml:34-93` |
| Sección Existencias: `tilExistencia` y `tilMinimo` (`number`) lado a lado, y `tvMinimoNota` | OK | `res/layout/fragment_insumo_form.xml:95-154` |
| `btnGuardar` sin `onClick` ni listener | OK | `res/layout/fragment_insumo_form.xml:156-163` |
| Layout nuevo sin textos fijos ni `@{...}` | OK | `grep` de `@{`, `android:text="`, `android:hint="` y `helperText="` sin `@`: sin resultados |
| `btnDevNuevoInsumo` después de `btnDevHistorial`, con comentario TEMPORAL-DISEÑO | OK | `res/layout/fragment_insumo.xml:48-56` |
| Listener temporal en `InsumoFragment` | OK | `ui/insumo/InsumoFragment.kt:39-42` |
| Acción `action_dev_insumo_to_insumo_form` y destino `insumoFormFragment` | OK | `res/navigation/nav_graph.xml:164-167`, `res/navigation/nav_graph.xml:365-369` |
| Strings nuevos sin modificar existentes | OK | `res/values/strings.xml:251-263` |
| `grep TEMPORAL-DISEÑO` (sin `.md`): de 108 a 112 marcas | OK | `InsumoFragment.kt`, `fragment_insumo.xml`, `nav_graph.xml`, `strings.xml` |
| `CLAUDE.md`: pendiente de borrado y fila del módulo 6 | OK | `CLAUDE.md:95`, `CLAUDE.md:106` |
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug`: BUILD SUCCESSFUL, sin warnings |

### Archivos creados
- `ui/insumo/InsumoFormViewModel.kt`, `ui/insumo/InsumoFormFragment.kt`, `res/layout/fragment_insumo_form.xml`, `tareas/41-alta-insumo-maqueta.md`.

### Archivos modificados
- `ui/insumo/InsumoFragment.kt`, `res/layout/fragment_insumo.xml`, `res/navigation/nav_graph.xml`, `res/values/strings.xml`, `CLAUDE.md`, `tareas/estados.md`.

### Desviaciones / notas
- **Planta del catálogo siempre visible:** en la maqueta se ve siempre con su texto de ayuda; en la etapa lógica se muestra solo si el tipo es planta. Conecta el Inventario con el Catálogo ("disponibilidad de planta depende del stock").
- **Sin unidad de medida ni precio:** la referencia no los pide. Si el equipo los necesita (por ejemplo, kilos de tierra o litros de fertilizante), se agregan en otra tarea.
- **Pendiente de revisión manual:** los menús de tipo y planta se abren vacíos.
- No se hizo commit.

## Tarea 40: Alta de planta (maqueta visual)

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| `PlantaFormViewModel : ViewModel()`, sin constructor, propiedades ni funciones, sin `android.*` | OK | `ui/planta/PlantaFormViewModel.kt:1-6` |
| `PlantaFormFragment` con `inflate`, `viewModel`, `lifecycleOwner`, `by viewModels()` y `_binding = null` | OK | `ui/planta/PlantaFormFragment.kt:16-36` |
| `<layout>` con `<data>` y `viewModel` de tipo `PlantaFormViewModel`; raíz `NestedScrollView` con `tools:context` | OK | `res/layout/fragment_planta_form.xml:6-18` |
| `cardFoto` (`Outlined`, clicable) con `ivFoto` y `tvAgregarFoto`, y comentario | OK | `res/layout/fragment_planta_form.xml:34-69` |
| Sección Datos: `tilNombre` (`textCapWords`) y `tilPrecio` (`numberDecimal`, prefijo `$`) | OK | `res/layout/fragment_planta_form.xml:71-112` |
| Sección Guía de cuidado: `tilCuidados`, `tilRiego`, `tilPoda` y `tilFertilizacion` multilínea, con los strings del detalle | OK | `res/layout/fragment_planta_form.xml:114-194` |
| `tvDisponibilidadNota` con `planta_form_nota_disponibilidad` | OK | `res/layout/fragment_planta_form.xml:196-203` |
| `btnGuardar` sin `onClick` ni listener | OK | `res/layout/fragment_planta_form.xml:205-212` |
| Sin campos de disponibilidad ni temporada | OK | Solo la nota informativa; `grep temporada`: sin resultados |
| Layout nuevo sin textos fijos ni `@{...}` | OK | `grep` de `@{`, `android:text="` y `android:hint="` sin `@`: sin resultados |
| `btnDevNuevaPlanta` después de `btnDevDetallePlanta`, con comentario TEMPORAL-DISEÑO | OK | `res/layout/fragment_planta.xml:48-56` |
| Listener temporal en `PlantaFragment` | OK | `ui/planta/PlantaFragment.kt:39-42` |
| Acción `action_dev_planta_to_planta_form` y destino `plantaFormFragment` | OK | `res/navigation/nav_graph.xml:146-149`, `res/navigation/nav_graph.xml:354-358` |
| Strings nuevos sin modificar existentes | OK | `res/values/strings.xml:240-250` |
| `grep TEMPORAL-DISEÑO` (sin `.md`): de 104 a 108 marcas | OK | `PlantaFragment.kt`, `fragment_planta.xml`, `nav_graph.xml`, `strings.xml` |
| `CLAUDE.md`: pendiente de borrado y fila del módulo 5 | OK | `CLAUDE.md:94`, `CLAUDE.md:104` |
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug`: BUILD SUCCESSFUL, sin warnings |

### Archivos creados
- `app/src/main/java/com/example/triplejardines7/ui/planta/PlantaFormViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/planta/PlantaFormFragment.kt`
- `app/src/main/res/layout/fragment_planta_form.xml`
- `app/src/main/tareas/40-alta-planta-maqueta.md`

### Archivos modificados
- `app/src/main/java/com/example/triplejardines7/ui/planta/PlantaFragment.kt`
- `app/src/main/res/layout/fragment_planta.xml`
- `app/src/main/res/navigation/nav_graph.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/CLAUDE.md`
- `app/src/main/tareas/estados.md`

### Archivos eliminados
- Ninguno.

### Desviaciones / notas
- **Disponibilidad no se captura:** según la referencia, "la disponibilidad de planta depende del stock" del Inventario. En lugar de un campo, el formulario muestra una nota.
- **Strings reutilizados:** los hints de la guía de cuidado usan los strings del detalle (`planta_detalle_cuidados`, `_riego`, `_poda`, `_fertilizacion`) para que ambas pantallas digan lo mismo.
- **Pendiente de revisión manual:** el recuadro de foto no abre nada; el selector de imágenes es lógica.
- No se hizo commit.
