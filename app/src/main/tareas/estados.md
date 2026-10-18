# Estados de verificación

## Tarea 13: Alta de cliente (maqueta visual)

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| `ClienteFormViewModel : ViewModel()`, sin constructor, propiedades ni funciones | OK | `ui/cliente/ClienteFormViewModel.kt:6` |
| Comentario de maqueta en el ViewModel | OK | `ui/cliente/ClienteFormViewModel.kt:5` |
| `ClienteFormViewModel` sin imports de `android.*` | OK | `ui/cliente/ClienteFormViewModel.kt:1-5` |
| `ClienteFormFragment`: `FragmentClienteFormBinding.inflate` | OK | `ui/cliente/ClienteFormFragment.kt:22` |
| Asigna `binding.viewModel` y `binding.lifecycleOwner = viewLifecycleOwner` | OK | `ui/cliente/ClienteFormFragment.kt:29-30` |
| `private val viewModel: ClienteFormViewModel by viewModels()` (sin `Factory`) | OK | `ui/cliente/ClienteFormFragment.kt:15` |
| `onDestroyView` libera `_binding` | OK | `ui/cliente/ClienteFormFragment.kt:33-36` |
| Layout `<layout>` con `<data>` y `viewModel` de tipo `ClienteFormViewModel` | OK | `res/layout/fragment_cliente_form.xml:7-11` |
| Raíz `LinearLayout` vertical, `?attr/colorSurface`, padding 24dp | OK | `res/layout/fragment_cliente_form.xml:14-19` |
| `tvTitulo` con `cliente_form_titulo` y `HeadlineSmall` | OK | `res/layout/fragment_cliente_form.xml:21-27` |
| `tilNombre`/`etNombre` (OutlinedBox, `textPersonName`) | OK | `res/layout/fragment_cliente_form.xml:29-40` |
| `tilTelefono`/`etTelefono` (OutlinedBox, `phone`) | OK | `res/layout/fragment_cliente_form.xml:42-54` |
| `btnGuardar` Material3 con `cliente_form_guardar`, sin `onClick` | OK | `res/layout/fragment_cliente_form.xml:56-63` |
| Destino `clienteFormFragment` en `nav_graph.xml` | OK | `res/navigation/nav_graph.xml:48-52` |
| Acción `action_dev_cliente_to_cliente_form` + comentario TEMPORAL-DISEÑO | OK | `res/navigation/nav_graph.xml:42-45` |
| IDs, acciones y argumentos existentes intactos | OK | `res/navigation/nav_graph.xml:8-55` |
| `btnDevNuevoCliente` tras el `RecyclerView` con comentario TEMPORAL-DISEÑO | OK | `res/layout/fragment_cliente.xml:70-78` |
| Listener temporal en `ClienteFragment` con comentario TEMPORAL-DISEÑO | OK | `ui/cliente/ClienteFragment.kt:60-64` |
| Adaptador, `navigationEvent` y `Factory` intactos | OK | `ui/cliente/ClienteFragment.kt:26-27,52-59,109-118` |
| Strings nuevos (`cliente_form_titulo`, `cliente_form_nombre`, `cliente_form_telefono`, `cliente_form_guardar`, `dev_btn_nuevo_cliente`) | OK | `res/values/strings.xml:27-31` |
| Strings existentes sin modificar | OK | `res/values/strings.xml:1-26` |
| `grep TEMPORAL-DISEÑO` encuentra los 4 puntos del acceso temporal | OK | `nav_graph.xml:43`, `fragment_cliente.xml:70`, `strings.xml:30`, `ClienteFragment.kt:61` |
| Pendiente de borrado agregado a `CLAUDE.md` | OK | `CLAUDE.md:41` |
| Estado del Módulo 3 actualizado (tarea 13) | OK | `CLAUDE.md:50` |
| Compila sin errores ni avisos nuevos | OK | `./gradlew :app:assembleDebug` (BUILD SUCCESSFUL, sin warnings) |

### Archivos creados
- `app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteFormViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteFormFragment.kt`
- `app/src/main/res/layout/fragment_cliente_form.xml`

### Archivos modificados
- `app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteFragment.kt`
- `app/src/main/res/layout/fragment_cliente.xml`
- `app/src/main/res/navigation/nav_graph.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/CLAUDE.md`

### Archivos eliminados
- Ninguno.

### Desviaciones / notas
- El botón temporal incluye `android:textAllCaps="false"` para seguir el estilo de los botones existentes (`fragment_login.xml` y el botón de Dashboard); la tarea no lo pedía pero es coherente con el patrón del módulo y no altera el requisito.
- El destino `clienteFormFragment` se colocó entre `clienteFragment` y `jardinFragment`; no se alteró el orden ni los IDs de los destinos existentes.
- No se hizo commit.
