# Estados de verificación

## Tarea 09: Jardines por cliente (navegación Clientes a Jardines)

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| `Jardin.clienteId` | OK | `domain/Jardin.kt:5` |
| `obtenerJardines(clienteId)` | OK | `data/repository/JardinRepository.kt:6` |
| 3 jardines, filtrado por `clienteId` (cliente 3 vacío) | OK | `TemporaryJardinRepository.kt:9-13` |
| ViewModel `(repository, clienteId)` e `init` | OK | `ui/jardin/JardinViewModel.kt:20,30` |
| `ARG_CLIENTE_ID` + Factory con `CreationExtras` | OK | `ui/jardin/JardinFragment.kt:92,97-104` |
| `navigationEvent` + `onClienteSeleccionado` | OK | `ui/cliente/ClienteViewModel.kt:26-30` |
| Adapter `onClick` + navegación con `bundleOf` | OK | `ui/cliente/ClienteFragment.kt:28,64-67,111` |
| `action_cliente_to_jardin` + `argument clienteId` | OK | `nav_graph.xml:42,54-55` |
| Acceso temporal Dashboard retirado | OK | `grep dev_` y `grep TEMPORAL-DISEÑO` ya no aparecen en código/XML |
| ViewModels sin `import android.*` | OK | grep vacío en ambos ViewModels |
| Compila | OK | `./gradlew :app:assembleDebug` (BUILD SUCCESSFUL) |

### Archivos modificados
- `app/src/main/java/com/example/triplejardines7/domain/Jardin.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/JardinRepository.kt`
- `app/src/main/java/com/example/triplejardines7/data/repository/TemporaryJardinRepository.kt`
- `app/src/main/java/com/example/triplejardines7/ui/jardin/JardinViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/jardin/JardinFragment.kt`
- `app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteFragment.kt`
- `app/src/main/java/com/example/triplejardines7/ui/dashboard/DashboardFragment.kt`
- `app/src/main/res/layout/fragment_dashboard.xml`
- `app/src/main/res/navigation/nav_graph.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/CLAUDE.md`

### Archivos creados
- Ninguno.

### Archivos eliminados
- Ninguno.

### Desviaciones / notas
- `DEFAULT_ARGS_KEY` en lifecycle 2.10.0 ya no vive en `ViewModelProvider`: es una clave top-level en `androidx.lifecycle` (archivo `SavedStateHandleSupport.kt`). Import usado: `androidx.lifecycle.DEFAULT_ARGS_KEY`. Estaba disponible, así que no se detuvo la tarea.
- `bundleOf` existe pero está deprecado (aviso de compilación en `ClienteFragment.kt:57`). Se mantuvo por indicación explícita de la tarea (sin Safe Args).
- `DashboardFragment.kt`, `fragment_dashboard.xml` y `strings.xml` quedan idénticos a HEAD: el `TEMPORAL-DISEÑO` que se quitó provenía de la tarea 08 aún sin commitear, así que esos tres archivos ya no difieren del índice.
- No se hizo commit.

---

## Tarea 10: Vista de error unificada (hasError en Clientes, Jardines y Dashboard)

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| `hasError` en ClienteViewModel | OK | `ui/cliente/ClienteViewModel.kt:25` |
| `hasError` en JardinViewModel | OK | `ui/jardin/JardinViewModel.kt:25` |
| `hasError` en DashboardViewModel | OK | `ui/dashboard/DashboardViewModel.kt:32` |
| `tvError` Clientes enlazado a `hasError` + texto XML | OK | `fragment_cliente.xml:44,48` |
| `tvError` Jardines agregado y enlazado | OK | `fragment_jardin.xml:40-49` |
| `tvError` Dashboard agregado y enlazado | OK | `fragment_dashboard.xml:167-176` |
| ClienteFragment sin manejo de `tvError` | OK | `ui/cliente/ClienteFragment.kt:47-51` (solo `if Success`) |
| Ningún Fragment cambia `tvError` | OK | grep `tvError` en `java/` solo aparece en Módulo 1 (LoginFragment) |
| ViewModels sin `import android.*` | OK | grep vacío en los tres |
| Strings nuevos | OK | `strings.xml:22-23` |
| Compila | OK | `./gradlew :app:assembleDebug` (BUILD SUCCESSFUL) |

### Archivos modificados
- `app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteFragment.kt`
- `app/src/main/java/com/example/triplejardines7/ui/jardin/JardinViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/dashboard/DashboardViewModel.kt`
- `app/src/main/res/layout/fragment_cliente.xml`
- `app/src/main/res/layout/fragment_jardin.xml`
- `app/src/main/res/layout/fragment_dashboard.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/CLAUDE.md`

### Archivos creados
- Ninguno.

### Archivos eliminados
- Ninguno.

### Desviaciones / notas
- Eliminado también el comentario `// El ViewModel no puede traducir el error sin Context...` en `ClienteFragment`, por ser parte del manejo de `tvError` que se retiraba.
- En `CLAUDE.md` actualizada además la fila del Módulo 4 (Jardines), que decía "Sin vista de error" y ya era falsa, porque entra en "estado".
- No se tocó la línea pendiente "Tarea 06b (opcional): recuperar el mensaje de error del Dashboard": queda obsoleta tras esta tarea (el mensaje ya se agregó). Queda a decisión del usuario borrarla.
- Persiste el aviso de `bundleOf` deprecado en `ClienteFragment.kt:57` (viene de la tarea 09).
