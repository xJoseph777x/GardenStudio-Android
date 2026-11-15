# Tarea 85: Estado actual de la rama `ligero` antes de la persistencia

## Objetivo
Dejar la documentación igual que el estado real antes de pasar a la etapa de persistencia. No cambia código ni pantallas.

## Decisiones de la usuaria (14/11/2026)
- **Funciones cortas:** ya no se exige el límite de unas 20 líneas. Con la reducción de la reescritura se da por cumplida la regla; las 44 funciones largas de la tarea 82 se quedan como están.
- **Prueba en el emulador:** la usuaria probó esta versión en el emulador y funciona.

## Qué se corrige
| Dónde | Estaba | Queda |
|---|---|---|
| `CLAUDE.md`, "Código simple" | Funciones de unas 20 líneas como máximo | Una idea por función, sin límite de líneas |
| `CLAUDE.md`, "Plan de reescritura" | Tareas 68 a 81 sin probar en el emulador | Probadas; siguiente etapa: persistencia |
| `CLAUDE.md`, "Decisiones de la rama" | — | Dos filas nuevas: funciones cortas y prueba en el emulador |
| `estados.md`, resumen de arriba | Resumen de la rama base del 23/10/2026 (`ui/`, `domain/`, `Long`, `Flow`, Room en Gradle) | Resumen nuevo de `ligero`; el viejo queda como histórico |
| `estados.md`, tareas 65 a 83 | "No se hizo commit" y "NO PROBADO" | Están en el commit `f118a89` (05/11/2026) y probadas por la usuaria |
| `manual-de-pruebas-ligero.md`, aviso inicial | "Todo el código está sin probar" | Probado; el manual sirve para repetir la prueba |

## Qué no se hace
- No se cambia código, XML ni el resto del manual de pruebas (las casillas no se marcan).
- No se corrigen las notas de las tareas 64 y anteriores (rama base).

## Archivos a modificar
- `CLAUDE.md`
- `tareas/estados.md`
- `tareas/manual-de-pruebas-ligero.md`

## Criterio de terminado
- Ninguna nota de las tareas 65 a 83 dice "No se hizo commit" ni "NO PROBADO".
- El resumen de arriba de `estados.md` describe la rama `ligero` de hoy.
- Se reporta en `tareas/estados.md`.
