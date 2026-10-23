# Tarea 46: Lógica v1 en memoria

## Objetivo
Cambiar las reglas de la etapa lógica según la decisión de la usuaria (23/10/2026):
- Las pantallas actuales son la **versión 1 del diseño**, no la final. Se afinan después.
- La **lógica v1 guarda los datos solo en memoria** (no persistente): duran mientras la app está abierta y se pierden al cerrarla. Room queda para la **versión 2** (persistente).
- Se avanza poco a poco. El **Login se queda como está** (repositorio temporal que acepta cualquier usuario) hasta la fase de usuarios y roles.
- Lo primero es **quitar los botones temporales que ya tengan reemplazo y hacer funcional el menú principal**, todavía sin usuario ni rol (se ven todas las tarjetas).

## Archivos a modificar
- app/src/main/CLAUDE.md
- app/src/main/tareas/estados.md

## Archivos a crear
- app/src/main/tareas/46-logica-v1-en-memoria.md

## Archivos que NO se tocan
- Código Kotlin, layouts, navegación, strings y Gradle.

## Requisitos (CLAUDE.md)
- Prioridad de reglas 2: "lógica v1 en memoria (sin persistencia), módulo por módulo".
- Stack: Room y KSP se quedan en Gradle, sin uso hasta la versión 2.
- Almacenamiento v1: repositorios en memoria `InMemoryXRepository` (un `object` o una sola instancia por repositorio en `AppModule`, para que todas las pantallas vean los mismos datos).
- Tabla "Del UML al código": `GestorX` → interfaz `XRepository` + `InMemoryXRepository` (v1) / `RoomXRepository` (v2); `TablaX` y `ConexionBD` → versión 2.
- Fases nuevas: 0 Base (reglas, menú principal, patrón de estado, `Persona`), 1 Datos maestros, 2 Operación, 3 Derivados, 4 Usuarios y roles (módulo 1 y menú por rol), 5 Cierre. Después: versión 2 (Room y diseño final).
- Reglas de datos: las que valen en v1 (hilos con `suspend`, `Result` y `try/catch`, operaciones de varias listas juntas, dinero en centavos, `java.time`, enums, contraseñas con hash, fotos como URI, datos de ejemplo con la marca `DATOS-EJEMPLO`) y una sección aparte con las de Room para la versión 2.
- Decisiones tomadas: almacenamiento v1 en memoria; Room en v2; diseño v1 no es final; Login sin cambios hasta la fase 4.

## Recomendación aplicada
- Los repositorios en memoria tienen la **misma interfaz** (`suspend` y `Result`) que tendrán los de Room. Así, en la versión 2 solo cambia `AppModule` y las pantallas no se tocan.
- No se quita Room de Gradle: ya está aprobado y probado al compilar, y se usará en la versión 2.

## Restricciones
- No tocar código. No hacer commits.

## Criterio de terminado
- `CLAUDE.md` describe la lógica v1 en memoria, las fases nuevas y las reglas de Room para la versión 2.
