# Estados de verificación

## Tarea 20: Alta de visita (maqueta visual)

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| `VisitaFormViewModel : ViewModel()`, sin constructor, propiedades ni funciones | OK | `ui/visita/VisitaFormViewModel.kt:6` |
| Comentario de maqueta en el ViewModel | OK | `ui/visita/VisitaFormViewModel.kt:5` |
| `VisitaFormViewModel` sin imports de `android.*` | OK | `ui/visita/VisitaFormViewModel.kt:3` |
| `VisitaFormFragment`: `FragmentVisitaFormBinding.inflate` | OK | `ui/visita/VisitaFormFragment.kt:23` |
| Asigna `binding.viewModel` y `binding.lifecycleOwner = viewLifecycleOwner` | OK | `ui/visita/VisitaFormFragment.kt:29-30` |
| `by viewModels()` sin `Factory` | OK | `ui/visita/VisitaFormFragment.kt:16` |
| `onDestroyView` libera `_binding` | OK | `ui/visita/VisitaFormFragment.kt:33-36` |
| Sin adaptadores, selectores, navegación ni lógica | OK | `ui/visita/VisitaFormFragment.kt:1-37` |
| `fragment_visita_form.xml`: `<layout>` con `<data>` y `viewModel` de tipo `VisitaFormViewModel` | OK | `res/layout/fragment_visita_form.xml:6-11` |
| Raíz `NestedScrollView` (`fillViewport`, `colorSurface`, `tools:context`) con `LinearLayout` y padding 24dp | OK | `res/layout/fragment_visita_form.xml:13-24` |
| `tvTitulo` con `visita_form_titulo` y `HeadlineSmall` | OK | `res/layout/fragment_visita_form.xml:26-32` |
| Sección Lugar: `tilJardin`/`etJardin` y `tilZona`/`etZona` como menús desplegables con comentario | OK | `res/layout/fragment_visita_form.xml:34-76` |
| Sección Fecha y hora: `tilFecha`/`etFecha` (`date`) y `tilHora`/`etHora` (`time`) lado a lado | OK | `res/layout/fragment_visita_form.xml:78-128` |
| Sección Asignación: `tilJardinero`/`etJardinero` como menú desplegable con comentario | OK | `res/layout/fragment_visita_form.xml:130-155` |
| `btnGuardar` con `visita_form_guardar`, sin `onClick` ni listener | OK | `res/layout/fragment_visita_form.xml:157-164` |
| Layout nuevo sin textos fijos ni `@{...}` | OK | `grep` en `fragment_visita_form.xml`: sin resultados |
| `btnDevNuevaVisita` después de `rvVisitas`, con comentario TEMPORAL-DISEÑO | OK | `res/layout/fragment_visita.xml:55-63` |
| Listener temporal en `VisitaFragment` con comentario TEMPORAL-DISEÑO e imports | OK | `ui/visita/VisitaFragment.kt:9-10`, `ui/visita/VisitaFragment.kt:34-37` |
| Destino `visitaFormFragment` al final de `nav_graph.xml` | OK | `res/navigation/nav_graph.xml:120-124` |
| Acción `action_dev_visita_to_visita_form` en `visitaFragment` con comentario TEMPORAL-DISEÑO | OK | `res/navigation/nav_graph.xml:113-116` |
| IDs, acciones y argumentos existentes intactos | OK | `git diff` de `nav_graph.xml`: 15 inserciones, 1 cambio (cierre de `visitaFragment` para alojar la acción) |
| Strings nuevos (`visita_form_*` y `dev_btn_nueva_visita`) | OK | `res/values/strings.xml:72-83` |
| Strings existentes sin modificar | OK | `git diff` de `strings.xml`: 12 inserciones, 0 borrados |
| `grep TEMPORAL-DISEÑO` (sin `.md`): de 24 a 28 marcas | OK | `VisitaFragment.kt:34`, `fragment_visita.xml:55`, `nav_graph.xml:113`, `strings.xml:82` |
| `grep dev_`: 3 elementos temporales nuevos | OK | `btnDevNuevaVisita`, `action_dev_visita_to_visita_form`, `dev_btn_nueva_visita` |
| Pendiente de borrado agregado a `CLAUDE.md` | OK | `CLAUDE.md:74` |
| Fila del módulo 7 actualizada | OK | `CLAUDE.md:86` |
| Archivos no listados sin tocar | OK | `git status`: solo los archivos de la tarea |
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug`: BUILD SUCCESSFUL, sin warnings |

### Archivos creados
- `app/src/main/java/com/example/triplejardines7/ui/visita/VisitaFormViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/visita/VisitaFormFragment.kt`
- `app/src/main/res/layout/fragment_visita_form.xml`
- `app/src/main/tareas/20-alta-visita-maqueta.md`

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
- **Margen de fecha y hora:** el `marginTop="16dp"` va en cada `TextInputLayout` de la fila, no en el `LinearLayout` horizontal, para respetar la regla "todos los `TextInputLayout` con `marginTop`".
- **Fecha y hora se escriben a mano:** sin `DatePicker`/`TimePicker`, como pide la tarea. En la etapa lógica conviene abrir los selectores de Material al tocar el campo.
- **Zona como campo propio:** la referencia la pide en la agenda. Si en la etapa lógica la zona sale del jardín, este campo pasaría a ser solo de lectura.
- **Pendiente de revisión manual:** el botón "Nueva visita" abre el formulario; los menús de jardín, zona y jardinero se abren vacíos.
- No se hizo commit.
