# Tarea 15: Revisión final de la etapa visual

## Objetivo
Auditar las pantallas de los módulos 1 a 4 contra las reglas del nuevo CLAUDE.md antes de pasar a la etapa lógica. Es una tarea de verificación: no se corrige código, solo se reporta. Requiere que la tarea 14 esté terminada.

## Archivos a crear
- Ninguno.

## Archivos a modificar
- app/src/main/tareas/estados.md (reemplazar con la verificación de esta tarea)

## Archivos que NO se tocan
- Todo lo demás: código Kotlin, layouts, nav_graph.xml, strings.xml, repositorios, domain/, AppModule.kt, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml, CLAUDE.md y Proyecto_Jardineria_Referencia.md.

## Requisitos

### Verificaciones (todas en solo lectura)
1. **XML y DataBinding:** cada layout de pantalla tiene `<layout>`, `<data>` con `viewModel` y no contiene lógica de negocio. Los `@{...}` apuntan a propiedades que existen.
2. **Textos:** no hay textos hardcodeados en layouts ni en Kotlin. Todo sale de `strings.xml`.
3. **IDs:** todos usan prefijo por tipo (`tvX`, `btnX`, `etX`, `tilX`, `rvX`, `progressX`).
4. **Datos dinámicos:** los datos futuros usan `tools:` (`tools:text`, `tools:listitem`).
5. **ViewModels:** sin imports de `android.*`, sin Context y sin navegación. `_state` privado, `state` de solo lectura.
6. **Fragments:** `binding.viewModel`, `lifecycleOwner = viewLifecycleOwner` y `_binding = null` en `onDestroyView` (y `rvX.adapter = null` si hay RecyclerView).
7. **Accesos temporales:** `grep "TEMPORAL-DISEÑO"` y `grep dev_` coinciden exactamente con la lista de "Pendientes de borrado" de CLAUDE.md (3 accesos).
8. **Grafo de navegación:** todas las acciones y destinos de `nav_graph.xml` se usan o están marcados como temporales; sin destinos huérfanos.
9. **Compilación:** `./gradlew :app:assembleDebug` sin errores ni avisos nuevos.
10. **Coherencia con la referencia:** los nombres de módulos del código coinciden con Proyecto_Jardineria_Referencia.md (módulos 1 a 4).

### Verificación manual (la hace el usuario, no Claude)
- Recorrer las pantallas en emulador o dispositivo: tema claro y oscuro, pantalla pequeña, teclado abierto en los dos formularios.
- Claude lista qué pantallas revisar y en qué orden.

### Formato del reporte (estados.md)
- Tabla con columnas: punto, estado (OK / FALLA), evidencia (archivo y línea).
- Lista de hallazgos con FALLA y propuesta de corrección, sin aplicarla.

## Restricciones
- No corregir nada, ni siquiera lo evidente. Reportar y esperar instrucciones.
- No crear BindingAdapter ni agregar librerías.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Los 10 puntos están en `estados.md` con estado y evidencia.
- Cada FALLA tiene archivo, línea y propuesta.
- Al terminar, lista archivos creados, modificados y eliminados, y las desviaciones.
