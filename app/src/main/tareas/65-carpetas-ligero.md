# Tarea 65: Mover el código a las 3 carpetas (rama `ligero`)

## Objetivo
Pasar el Kotlin de `ui/`, `domain/` y `data/repository/` a `vista/`, `vistamodelo/` y `modelo/`, con una subcarpeta por módulo. **Solo se mueven archivos y se ajustan paquetes e imports.** La lógica no cambia: la reescritura viene después, módulo por módulo.

## Mapa
| Antes | Después |
|---|---|
| `ui/<módulo>/*Fragment.kt` | `vista/<módulo>/` |
| `ui/<módulo>/*ViewModel.kt` | `vistamodelo/<módulo>/` |
| `ui/<módulo>/*Texto.kt` con `R.string` o Android | `vista/<módulo>/` |
| `ui/<módulo>/*Texto.kt` sin Android | `vistamodelo/<módulo>/` |
| `ui/Fotos.kt` | `vista/` |
| `ui/Event.kt`, `ui/LlamadaSegura.kt` | `vistamodelo/` |
| `ui/AppModule.kt` | `modelo/` |
| `domain/*` y `data/repository/*` | `modelo/<módulo>/` |
| `Persona`, `Correo`, `Telefono`, `Nombres`, `Dinero`, `ErrorCampo`, `Contrasena` | `modelo/comun/` |

Casos por decidir el módulo: `Jardinero`, `JardineroRepository` y `UsuarioJardineroRepository` → `usuario`; `ResumenDia` → `dashboard`; `RegistroVisita` → `registro`.

## Qué cambia
- Se mueve con `git mv` para conservar el historial.
- Paquetes: `...triplejardines7.vista.<módulo>`, `...vistamodelo.<módulo>`, `...modelo.<módulo>`, `...modelo.comun`.
- Imports de Kotlin en todos los archivos. Donde dos clases del mismo paquete viejo quedan en carpetas distintas, se añade el import.
- XML: solo el nombre completo de las clases en `type` de `<data>` y en `android:name` de `nav_graph.xml`.

## Qué no cambia
Ninguna línea de lógica, ningún `Long` ni `Double`, ningún repositorio fusionado, ningún layout fuera del nombre de clase. `MainActivity.kt` y `AndroidManifest.xml` se quedan.

## Restricciones
- Sin pruebas ni librerías nuevas. No hacer commits.
- Si un ViewModel (`vistamodelo`) depende de algo que quedó en `vista`, se reporta sin arreglarlo: se resuelve al reescribir ese módulo.

## Criterio de terminado
- `ui/`, `domain/` y `data/` ya no existen.
- `grep -rn "triplejardines7\.\(ui\|domain\|data\)" app/src` no encuentra nada.
- `./gradlew :app:assembleDebug` compila.
- Se reporta en `tareas/estados.md`.
