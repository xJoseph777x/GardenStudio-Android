# Estados de verificación

## Tarea 12: Limpieza técnica (bundleOf deprecado y restos en nav_graph)

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| `bundleOf` reemplazado por `Bundle().apply { putInt(...) }` | OK | `ui/cliente/ClienteFragment.kt:56` |
| Import `androidx.core.os.bundleOf` eliminado | OK | `ui/cliente/ClienteFragment.kt:1-21` (sin el import) |
| `navigationEvent`, adaptador y `Factory` intactos | OK | `ui/cliente/ClienteFragment.kt:53-60,105-113` |
| Comentario "Destino provisional..." eliminado | OK | `nav_graph.xml:22-25` (sin comentario) |
| `tools:ignore="MissingClass"` eliminado | OK | `nav_graph.xml:22-25` |
| `xmlns:tools` conservado (lo usan los `tools:layout`) | OK | `nav_graph.xml:4,12,37,49` |
| Pendiente "Limpieza de `nav_graph.xml`..." eliminado | OK | `CLAUDE.md` (sección "Pendientes y decisiones abiertas") |
| Pendiente "CONTEXT.md ... dos líneas..." eliminado | OK | `CLAUDE.md` (sección "Pendientes y decisiones abiertas") |
| Estado del Módulo 3 actualizado (tarea 12) | OK | `CLAUDE.md:48` |
| `grep bundleOf` en `app/src/main` | OK | sin resultados |
| `grep MissingClass` en `app/src/main` | OK | sin resultados |
| Compila sin el aviso de `bundleOf` deprecado | OK | `./gradlew :app:assembleDebug` (BUILD SUCCESSFUL, sin warnings) |

### Archivos creados
- Ninguno.

### Archivos modificados
- `app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteFragment.kt`
- `app/src/main/res/navigation/nav_graph.xml`
- `app/src/main/CLAUDE.md`

### Archivos eliminados
- Ninguno.

### Desviaciones / notas
- El Módulo 4 (Jardines) no se actualizó en el estado: la tarea 12 no toca ningún archivo de Jardines (solo `ClienteFragment` y `nav_graph`), así que "si corresponde" no aplica. El Módulo 3 sí se actualizó con la tarea 12.
- Durante la edición de `nav_graph.xml` se creó por error un comentario duplicado; se corrigió en el mismo cambio y el archivo final no contiene el comentario ni `tools:ignore`.
- No se hizo commit.
