# Estados de verificación

## Tarea 14: Alta de jardín (maqueta visual) y scroll en los formularios

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| `JardinFormViewModel : ViewModel()`, sin constructor, propiedades ni funciones | OK | `ui/jardin/JardinFormViewModel.kt:6` |
| Comentario de maqueta en el ViewModel | OK | `ui/jardin/JardinFormViewModel.kt:5` |
| `JardinFormViewModel` sin imports de `android.*` | OK | `ui/jardin/JardinFormViewModel.kt:1-5` |
| `JardinFormViewModel` no recibe ni guarda `clienteId` | OK | `ui/jardin/JardinFormViewModel.kt:6` |
| `JardinFormFragment`: `FragmentJardinFormBinding.inflate` | OK | `ui/jardin/JardinFormFragment.kt:23` |
| Asigna `binding.viewModel` y `binding.lifecycleOwner = viewLifecycleOwner` | OK | `ui/jardin/JardinFormFragment.kt:29-30` |
| `private val viewModel: JardinFormViewModel by viewModels()` (sin `Factory`) | OK | `ui/jardin/JardinFormFragment.kt:16` |
| `onDestroyView` libera `_binding` | OK | `ui/jardin/JardinFormFragment.kt:33-36` |
| Layout `<layout>` con `<data>` y `viewModel` de tipo `JardinFormViewModel` | OK | `res/layout/fragment_jardin_form.xml:7-11` |
| Raíz `NestedScrollView` (`fillViewport`, `match_parent`, `?attr/colorSurface`) | OK | `res/layout/fragment_jardin_form.xml:13-18` |
| `LinearLayout` vertical con padding 24dp dentro | OK | `res/layout/fragment_jardin_form.xml:20-24` |
| `tvTitulo` con `jardin_form_titulo` y `HeadlineSmall` | OK | `res/layout/fragment_jardin_form.xml:26-32` |
| `tilNombre`/`etNombre` (OutlinedBox, `textCapWords`) | OK | `res/layout/fragment_jardin_form.xml:34-48` |
| `tilDireccion`/`etDireccion` (OutlinedBox, `textPostalAddress`) | OK | `res/layout/fragment_jardin_form.xml:50-64` |
| `btnGuardar` Material3 con `jardin_form_guardar`, `textAllCaps="false"`, sin `onClick` | OK | `res/layout/fragment_jardin_form.xml:66-73` |
| Destino `jardinFormFragment` en `nav_graph.xml` | OK | `res/navigation/nav_graph.xml:73-77` |
| Acción `action_dev_jardin_to_jardin_form` + comentario TEMPORAL-DISEÑO | OK | `res/navigation/nav_graph.xml:66-69` |
| IDs, acciones y argumento `clienteId` existentes intactos | OK | `res/navigation/nav_graph.xml:8-64` |
| `btnDevNuevoJardin` tras el `RecyclerView` con comentario TEMPORAL-DISEÑO | OK | `res/layout/fragment_jardin.xml:70-78` |
| Listener temporal en `JardinFragment` con comentario TEMPORAL-DISEÑO | OK | `ui/jardin/JardinFragment.kt:53-56` |
| Import `findNavController` agregado | OK | `ui/jardin/JardinFragment.kt:13` |
| Adaptador, `Factory` y `ARG_CLIENTE_ID` intactos | OK | `ui/jardin/JardinFragment.kt:27,98-114` |
| `fragment_cliente_form.xml`: `LinearLayout` envuelto en `NestedScrollView` | OK | `res/layout/fragment_cliente_form.xml:13-24` |
| Fondo movido al scroll; `LinearLayout` conserva padding e hijos | OK | `res/layout/fragment_cliente_form.xml:16,20-24` |
| IDs, textos, `<data>` y comportamiento del formulario de cliente sin cambios | OK | `res/layout/fragment_cliente_form.xml:6-11,26-73` |
| Strings nuevos (`jardin_form_titulo`, `jardin_form_nombre`, `jardin_form_direccion`, `jardin_form_guardar`, `dev_btn_nuevo_jardin`) | OK | `res/values/strings.xml:32-36` |
| Strings existentes sin modificar | OK | `res/values/strings.xml:1-31` |
| `grep TEMPORAL-DISEÑO` encuentra los 4 puntos del acceso temporal de jardín | OK | `JardinFragment.kt:53`, `fragment_jardin.xml:70`, `nav_graph.xml:66`, `strings.xml:36` |
| Pendiente de borrado agregado a `CLAUDE.md` | OK | `CLAUDE.md:42` |
| Estado de los módulos 3 y 4 actualizado (tarea 14) | OK | `CLAUDE.md:50-51` |
| Compila sin errores ni avisos nuevos | OK | `./gradlew :app:assembleDebug` (BUILD SUCCESSFUL, sin warnings) |

### Archivos creados
- `app/src/main/java/com/example/triplejardines7/ui/jardin/JardinFormViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/jardin/JardinFormFragment.kt`
- `app/src/main/res/layout/fragment_jardin_form.xml`

### Archivos modificados
- `app/src/main/java/com/example/triplejardines7/ui/jardin/JardinFragment.kt`
- `app/src/main/res/layout/fragment_jardin.xml`
- `app/src/main/res/layout/fragment_cliente_form.xml`
- `app/src/main/res/navigation/nav_graph.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/CLAUDE.md`

### Archivos eliminados
- Ninguno.

### Desviaciones / notas
- El destino `jardinFormFragment` se colocó al final de `nav_graph.xml`, después de `jardinFragment`; no se alteró el orden ni los IDs de los destinos existentes.
- En `fragment_cliente_form.xml` el `NestedScrollView` recibe `tools:context` (antes en el `LinearLayout`); es una decisión de estilo para no duplicar atributos y no cambia el comportamiento.
- La tarea pedía actualizar el estado de los módulos 3 y 4: el módulo 3 se marca con la tarea 14 (scroll del formulario de cliente) y el módulo 4 con la tarea 14 (alta de jardín en maqueta).
- No se hizo commit.
