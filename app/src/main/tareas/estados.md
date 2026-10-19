# Estados de verificación

## Tarea 21: Registro de visita (maqueta visual)

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| `RegistroVisitaViewModel : ViewModel()`, sin constructor, propiedades ni funciones | OK | `ui/registro/RegistroVisitaViewModel.kt:6` |
| Comentario de maqueta en el ViewModel | OK | `ui/registro/RegistroVisitaViewModel.kt:5` |
| `RegistroVisitaViewModel` sin imports de `android.*` | OK | `ui/registro/RegistroVisitaViewModel.kt:3` |
| `RegistroVisitaFragment`: `FragmentRegistroVisitaBinding.inflate` | OK | `ui/registro/RegistroVisitaFragment.kt:23` |
| Asigna `binding.viewModel` y `binding.lifecycleOwner = viewLifecycleOwner` | OK | `ui/registro/RegistroVisitaFragment.kt:29-30` |
| `by viewModels()` sin `Factory` | OK | `ui/registro/RegistroVisitaFragment.kt:16` |
| `onDestroyView` libera `_binding` | OK | `ui/registro/RegistroVisitaFragment.kt:33-36` |
| Sin adaptadores, cámara, navegación ni lógica | OK | `ui/registro/RegistroVisitaFragment.kt:1-37` |
| `fragment_registro_visita.xml`: `<layout>` con `<data>` y `viewModel` de tipo `RegistroVisitaViewModel` | OK | `res/layout/fragment_registro_visita.xml:6-11` |
| Raíz `NestedScrollView` (`fillViewport`, `colorSurface`, `tools:context`) con `LinearLayout` y padding 24dp | OK | `res/layout/fragment_registro_visita.xml:13-24` |
| `tvTitulo` con `registro_visita_titulo` y `HeadlineSmall` | OK | `res/layout/fragment_registro_visita.xml:26-32` |
| `cardVisita` con `tvFechaHora`, `tvJardin` y `tvCliente` (`tools:text`) y comentario | OK | `res/layout/fragment_registro_visita.xml:34-75` |
| Sección Servicio: `tilTipoServicio`/`etTipoServicio` como menú desplegable con comentario | OK | `res/layout/fragment_registro_visita.xml:77-102` |
| Sección Actividades: `rvActividades` (`wrap_content`, sin scroll anidado, `item_actividad`, 4 filas) con comentario | OK | `res/layout/fragment_registro_visita.xml:104-122` |
| Sección Insumos: `rvInsumosUtilizados` (`item_insumo_utilizado`, 2 filas) y `btnAgregarInsumo` (`OutlinedButton`) | OK | `res/layout/fragment_registro_visita.xml:124-150` |
| Sección Observaciones: `tilObservaciones`/`etObservaciones` multilínea, 3 líneas mínimo | OK | `res/layout/fragment_registro_visita.xml:152-178` |
| Sección Fotografías: `cardFotoAntes` y `cardFotoDespues` lado a lado con `ivFoto*` y `tvFoto*`, y comentario | OK | `res/layout/fragment_registro_visita.xml:180-269` |
| `btnFinalizar` con `registro_visita_finalizar`, sin `onClick` ni listener | OK | `res/layout/fragment_registro_visita.xml:272-279` |
| `item_actividad.xml`: `MaterialCheckBox` `cbActividad` con `tools:text` | OK | `res/layout/item_actividad.xml:2-8` |
| `item_insumo_utilizado.xml`: `tvNombre` (peso 1) y `tvCantidad` con `tools:text` | OK | `res/layout/item_insumo_utilizado.xml:2-27` |
| Layouts nuevos sin textos fijos ni `@{...}` | OK | `grep` en los 3 layouts nuevos: sin resultados |
| `btnDevRegistrarVisita` después de `btnDevNuevaVisita`, con comentario TEMPORAL-DISEÑO | OK | `res/layout/fragment_visita.xml:65-73` |
| Listener temporal en `VisitaFragment` con comentario TEMPORAL-DISEÑO | OK | `ui/visita/VisitaFragment.kt:39-42` |
| Botón y listener existentes intactos | OK | `git diff`: solo inserciones en `VisitaFragment.kt` (5) y `fragment_visita.xml` (10) |
| Destino `registroVisitaFragment` al final de `nav_graph.xml` | OK | `res/navigation/nav_graph.xml:131-135` |
| Acción `action_dev_visita_to_registro_visita` en `visitaFragment` con comentario TEMPORAL-DISEÑO | OK | `res/navigation/nav_graph.xml:118-121` |
| IDs, acciones y argumentos existentes intactos | OK | `git diff` de `nav_graph.xml`: 11 inserciones, 0 borrados |
| Strings nuevos (`registro_visita_*` y `dev_btn_registrar_visita`) | OK | `res/values/strings.xml:84-99` |
| Strings existentes sin modificar | OK | `git diff` de `strings.xml`: 16 inserciones, 0 borrados |
| `grep TEMPORAL-DISEÑO` (sin `.md`): de 28 a 32 marcas | OK | `VisitaFragment.kt:39`, `fragment_visita.xml:65`, `nav_graph.xml:118`, `strings.xml:98` |
| `grep dev_`: 3 elementos temporales nuevos | OK | `btnDevRegistrarVisita`, `action_dev_visita_to_registro_visita`, `dev_btn_registrar_visita` |
| Prefijo `cbX` agregado a la lista de `CLAUDE.md` | OK | `CLAUDE.md:38` |
| Línea "La app cubre..." actualizada | OK | `CLAUDE.md:59` |
| Pendiente de borrado agregado a `CLAUDE.md` | OK | `CLAUDE.md:75` |
| Fila del módulo 8 en la tabla de estado | OK | `CLAUDE.md:88` |
| Archivos no listados sin tocar | OK | `git status`: solo los archivos de la tarea |
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug`: BUILD SUCCESSFUL, sin warnings |

### Archivos creados
- `app/src/main/java/com/example/triplejardines7/ui/registro/RegistroVisitaViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/registro/RegistroVisitaFragment.kt`
- `app/src/main/res/layout/fragment_registro_visita.xml`
- `app/src/main/res/layout/item_actividad.xml`
- `app/src/main/res/layout/item_insumo_utilizado.xml`
- `app/src/main/tareas/21-registro-visita-maqueta.md`

### Archivos modificados
- `app/src/main/java/com/example/triplejardines7/ui/visita/VisitaFragment.kt`
- `app/src/main/res/layout/fragment_visita.xml`
- `app/src/main/res/navigation/nav_graph.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/CLAUDE.md`
- `app/src/main/tareas/estados.md`

### Archivos eliminados
- Ninguno.

### Desviaciones / notas
- **Acceso desde la Agenda y no desde cada fila:** el botón temporal va en la lista de la Agenda. En la etapa lógica, el registro se abrirá desde la visita elegida y recibirá su id como argumento.
- **Fotos sin imagen:** los recuadros muestran solo el fondo `colorSurfaceVariant` y la etiqueta, sin drawable nuevo, como pide la tarea.
- **Pendiente de revisión manual:** el botón "Registrar visita" abre la pantalla; en el dispositivo el checklist y los insumos se ven vacíos y el menú de tipo de servicio no tiene opciones. Las filas de ejemplo solo aparecen en la vista previa del editor.
- No se hizo commit.
