# Estados de verificación

## Tarea 11: Estado vacío y filas Material3 (Clientes y Jardines)

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| `item_cliente.xml` creado (CardView Filled, clickable/focusable) | OK | `item_cliente.xml:1-39` |
| `item_jardin.xml` creado (sin clickable/focusable, IDs `tvNombre`/`tvDireccion`) | OK | `item_jardin.xml:1-35` |
| `hasEmpty` en ClienteViewModel | OK | `ui/cliente/ClienteViewModel.kt:26-27` |
| `hasEmpty` en JardinViewModel | OK | `ui/jardin/JardinViewModel.kt:28-29` |
| `tvVacio` en fragment_cliente + `tools:listitem` nuevo | OK | `fragment_cliente.xml:52-61,69` |
| `tvVacio` en fragment_jardin + `tools:listitem` nuevo | OK | `fragment_jardin.xml:52-61,69` |
| Adapters inflan `item_*` y usan `findViewById(R.id.tvNombre…)` | OK | `ClienteFragment.kt:83,94-95` / `JardinFragment.kt:70,82-83` |
| `onClick`/`navigationEvent`/`Factory` intactos | OK | `ClienteFragment.kt:28,53-60,105-113` |
| Strings nuevos | OK | `strings.xml:20,24` |
| `grep simple_list_item_2` en `app/src/main` | OK | sin resultados |
| `grep "android.R.id"` en `app/src/main` | OK | sin resultados |
| ViewModels sin `import android.*`; ningún Fragment cambia `tvVacio` | OK | grep vacío |
| Cliente 3 (Ana Gómez) sin jardines -> estado vacío | OK | `TemporaryClienteRepository.kt:12` (id 3) y `TemporaryJardinRepository.kt:9-11` (solo ids 1 y 2) |
| Compila | OK | `./gradlew :app:assembleDebug` (BUILD SUCCESSFUL) |

### Archivos creados
- `app/src/main/res/layout/item_cliente.xml`
- `app/src/main/res/layout/item_jardin.xml`

### Archivos modificados
- `app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteFragment.kt`
- `app/src/main/java/com/example/triplejardines7/ui/jardin/JardinViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/jardin/JardinFragment.kt`
- `app/src/main/res/layout/fragment_cliente.xml`
- `app/src/main/res/layout/fragment_jardin.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/CLAUDE.md`

### Archivos eliminados
- Ninguno.

### Desviaciones / notas
- `JardinFragment` requirió agregar `import com.example.triplejardines7.R` (antes no importaba `R`); es parte del archivo listado, sin tocar nada más.
- `hasEmpty` quedó en dos líneas por formato; la lógica es la exacta pedida (`it is XUiState.Success && it.<lista>.isEmpty()`).
- En `CLAUDE.md` se quitó el riesgo de `simple_list_item_2` y se actualizó el estado de los módulos 3 y 4 (filas Material3 y estado vacío).
- Persiste el aviso de `bundleOf` deprecado en `ClienteFragment.kt:57` (heredado de la tarea 09).
- No se hizo commit.
