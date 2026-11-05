# Tarea 66: Quitar Room y KSP de Gradle (rama `ligero`)

## Objetivo
Room y KSP están en Gradle desde la tarea 45 y nunca se han usado: la app guarda todo en memoria. En esta rama, que es un prototipo ligero, se quitan. Menos dependencias y un proyecto más fácil de entender. Sin cambios de comportamiento.

## Qué cambia
| Archivo | Cambio |
|---|---|
| `build.gradle.kts` (raíz) | Borrar la línea 4: `alias(libs.plugins.ksp) apply false` |
| `app/build.gradle.kts` | Borrar la línea 3 `alias(libs.plugins.ksp)`, el bloque `ksp { ... }` con su comentario (líneas 44 a 47) y las 3 dependencias de Room (líneas 58 a 60: `room.runtime`, `room.ktx` y `ksp(room.compiler)`) |
| `gradle/libs.versions.toml` | Borrar las versiones `ksp` y `room` (líneas 13 y 14), las 3 librerías `androidx-room-*` (líneas 28 a 30) y el plugin `ksp` (línea 34) |

## Archivos a modificar
- `build.gradle.kts`
- `app/build.gradle.kts`
- `gradle/libs.versions.toml`
- `app/src/main/CLAUDE.md`: en "Decisiones de la rama", la fila de Room y KSP pasa de "Se quitan" a "Quitados en la tarea 66". En "Decisiones tomadas", la línea "Room queda para la versión 2" se tacha, porque la rama no usa Room.
- `app/src/main/tareas/estados.md`

## Archivos a crear
- `app/src/main/tareas/66-quitar-room-ksp.md`

## Restricciones
- No tocar ningún `.kt` ni ningún XML: Room no se usa en el código (se comprobó con `grep`: ningún `import androidx.room` ni `@Entity`).
- No quitar ninguna otra dependencia, ni actualizar versiones.
- `app/schemas/` no existe; no hay nada que borrar.
- Sin pruebas ni librerías nuevas. No hacer commits.

## Criterio de terminado
- `grep -rniE "room|ksp" build.gradle.kts app/build.gradle.kts gradle/libs.versions.toml` no encuentra nada.
- `./gradlew clean :app:assembleDebug` compila.
- Se reporta en `tareas/estados.md`.
