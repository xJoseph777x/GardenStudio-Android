# Tarea 12: Limpieza técnica (bundleOf deprecado y restos en nav_graph)

## Objetivo
Eliminar el único aviso de compilación del proyecto (`bundleOf` deprecado en `ClienteFragment.kt`) y quitar los restos obsoletos de `nav_graph.xml`. Sin cambios de comportamiento. Requiere que las tareas 09 y 11 estén terminadas.

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteFragment.kt
- app/src/main/res/navigation/nav_graph.xml
- app/src/main/CLAUDE.md (solo actualizar pendientes y riesgos)

## Archivos que NO se tocan
- Módulo 1 (Login), Dashboard (ViewModel, Fragment y layout), Jardines, ViewModels, repositorios, domain/, strings.xml, CONTEXT.md, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml.

## Requisitos

### ClienteFragment.kt
- Reemplazar `bundleOf(JardinFragment.ARG_CLIENTE_ID to clienteId)` por un `Bundle` de la plataforma: `Bundle().apply { putInt(JardinFragment.ARG_CLIENTE_ID, clienteId) }`.
- Quitar el import `androidx.core.os.bundleOf` (el import de `android.os.Bundle` ya existe). No agregar imports innecesarios.
- Sin otros cambios: el `navigationEvent`, el adaptador y la `Factory` quedan igual.

### res/navigation/nav_graph.xml
- En el destino `dashboardFragment`, quitar el comentario `<!-- Destino provisional del Módulo 2; la clase aún no existe. -->` y el atributo `tools:ignore="MissingClass"`.
- Mantener `xmlns:tools` (lo siguen usando los `tools:layout` de los otros destinos).
- No cambiar IDs, acciones, argumentos ni etiquetas.

### CLAUDE.md
- Quitar de "Pendientes y decisiones abiertas" la línea "Limpieza de `nav_graph.xml`...".
- Quitar la línea de CONTEXT.md sobre "dos líneas que dicen casi lo mismo" de "Dependencias entre capas": al revisarlas, una trata de las factories dentro del Fragment y la otra de que `AppModule` es el único lugar que instancia repositorios; no se repiten, así que no hay nada que unificar.
- Actualizar el estado de los módulos 3 y 4 si corresponde.

## Restricciones
- No crear archivos nuevos.
- No tocar CONTEXT.md.
- No agregar dependencias ni plugins (sin Safe Args). Si quitar `tools:ignore` provoca un error de lint o de compilación, detente y repórtalo en lugar de restaurarlo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores (`./gradlew :app:assembleDebug`) y sin el aviso de `bundleOf` deprecado.
- `grep bundleOf` y `grep MissingClass` no encuentran nada en `app/src/main`.
- Tocar un cliente sigue abriendo Jardines con sus jardines (mismo comportamiento que antes).
- Al terminar, lista archivos creados, modificados y eliminados, y las desviaciones.
