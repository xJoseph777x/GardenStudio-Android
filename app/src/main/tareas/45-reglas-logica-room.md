# Tarea 45: Reglas de la etapa lógica y Room

## Objetivo
Iniciar la etapa lógica local v1 (Fase 0). Reescribir `CLAUDE.md` para la nueva etapa y agregar Room al proyecto. Decisiones de la usuaria (23/10/2026): la primera versión de la lógica es **local** (Room, sin servidor), el orden es el de las fases propuestas y **un cliente no puede ser un usuario**; para que un cliente entre a la app se usa una **cuenta ligada** (un `Usuario` con rol Cliente guarda el `clienteId`). La usuaria aprobó agregar Room y KSP.

## Archivos a modificar
- gradle/libs.versions.toml (versiones, librerías y plugin de Room y KSP)
- build.gradle.kts (raíz: plugin KSP con `apply false`)
- app/build.gradle.kts (plugin KSP, dependencias de Room y `room.schemaLocation`)
- app/src/main/CLAUDE.md (reescritura para la etapa lógica)
- app/src/main/tareas/estados.md (reemplazar con la verificación de esta tarea)

## Archivos a crear
- app/src/main/tareas/45-reglas-logica-room.md

## Archivos que NO se tocan
- Código Kotlin, layouts, navegación, strings, `Proyecto_Jardineria_Referencia.md`. Esta tarea no crea entidades ni `AppDatabase` (siguiente tarea de la Fase 0).

## Requisitos

### Gradle
- Versiones: `ksp = "2.3.9"` y `room = "2.8.4"`. KSP 2.3.x es compatible con el Kotlin integrado de AGP 9.2.1 (Kotlin 2.2.10).
- Librerías: `androidx-room-runtime`, `androidx-room-ktx` y `androidx-room-compiler`.
- Plugin: `ksp` (`com.google.devtools.ksp`), declarado en la raíz con `apply false` y aplicado en `app`.
- Dependencias en `app`: `implementation` de `room-runtime` y `room-ktx`, `ksp` de `room-compiler`.
- `ksp { arg("room.schemaLocation", "$projectDir/schemas") }` para exportar el esquema.

### CLAUDE.md
- Prioridad de reglas: la 2 pasa a "lógica local v1 con Room, módulo por módulo".
- Stack con Room y KSP.
- Tabla "Del UML al código" (`UI_X`, entidad, `GestorX`, `TablaX`, `ConexionBD`).
- "Etapa actual: lógica local v1" con la tabla de fases, los pasos para conectar un módulo y las reglas de datos (hilos, errores, transacciones, dinero en centavos, `java.time`, enums, contraseñas con hash, fotos como URI, versiones del esquema y datos de ejemplo con la marca `DATOS-EJEMPLO`).
- "Decisiones tomadas": almacenamiento local, Cliente y Usuario distintos con cuenta ligada, orden de las fases.
- "Pendientes de borrado": se conserva la lista completa.
- "Estado del proyecto": sección "Etapa lógica v1" y la tabla de diseño v1 con los commits de las tareas 35 y 44.
- "Pendientes y decisiones abiertas": tabla con cada decisión y el paso antes del cual se necesita.
- "Riesgos conocidos": el `try/catch` es obligatorio antes de usar Room; la prueba de KSP queda para la primera `@Entity`.
- "Preferencias del usuario": la forma de trabajar actual (escribir y realizar la tarea, compilar y verificar por separado, commit y push solo cuando se pidan).

## Restricciones
- No crear código Kotlin ni archivos de Room en esta tarea.
- No agregar otras librerías (lifecycle-livedata-ktx, coroutines, etc.); si una tarea las necesita, se piden en esa tarea.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`) y corre la tarea `kspDebugKotlin`.
- `CLAUDE.md` describe la etapa lógica y las decisiones tomadas.
- Al terminar, lista archivos modificados y desviaciones.
