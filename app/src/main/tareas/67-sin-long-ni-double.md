# Tarea 67: Sin `Long` ni `Double` en todo el código (rama `ligero`)

## Objetivo
Cumplir la regla "ningún `Long` ni `Double` en ninguna clase" antes de reescribir módulos. Se hace ahora y en todo el proyecto a la vez, porque los ids se pasan de un módulo a otro (`clienteId`, `jardinId`, `visitaId`...): si un módulo cambiara a `Int` y sus vecinos siguieran con `Long`, nada compilaría. Es un cambio de tipos, sin cambios de comportamiento visible.

**Por qué va antes del módulo piloto:** Clientes es usado por 20 clases de otros módulos. Cambiar solo sus ids a `Int` rompería esas clases. Con los tipos ya unificados, la tarea 68 (piloto de Clientes) solo reescribe estilo y estructura.

## Qué cambia
| Dato | Antes | Después |
|---|---|---|
| Ids (`id`, `clienteId`, `jardinId`, `jardineroId`, `visitaId`, ...) y sus contadores | `Long` (`1L`) | `Int` (`1`) |
| Dinero en centavos (`montoCentavos`, `precioCentavos`, `adeudoCentavos()`, ...) | `Long` | `Int` |
| Argumentos de navegación | `putLong`/`getLong`, `argType="long"`, `defaultValue="-1L"` | `putInt`/`getInt`, `argType="integer"`, `defaultValue="-1"` |
| Lectura de montos | `BigDecimal.longValueExact()` | `intValueExact()` |
| Formato de pesos | `BigDecimal.valueOf(centavos, 2)` | `BigDecimal(centavos).movePointLeft(2)` |
| Superficie del jardín (`Jardin.superficieM2`, `ValidacionJardin.leerSuperficie`, `formatearSuperficie`) | `Double?` en m² | `Int?` en centésimas de m² (`superficieCentesimasM2`). Se muestra igual: `12.5` si no es entera y `12` si lo es. El texto se lee con la misma regla que el dinero: hasta 2 decimales |
| Promedio de estrellas (`Calificacion.promedio`, `promedio()`, `formatearPromedio`, `_promedio` de `HistorialJardineroViewModel`) | `Double?` | `Int?` en centésimas (`promedioCentesimas`, `450` = 4.50). Se muestra igual: `4.5`. Se usan centésimas y no décimas para que el orden del ranking no cambie por redondeo |
| Constantes de días (`DIAS_PARA_PAGAR_PEDIDO = 7L`, `DIAS_POR_VENCER`, `DIAS_SERVICIOS_PROXIMOS`) | `Long` | `Int` |
| `plusDays(CONSTANTE)` y `plusMonths(n)` con una constante o variable `Int` | acepta `Long` | `plus(Period.ofDays(CONSTANTE))` y `plus(Period.ofMonths(n))` (aceptan `Int`). Con un número escrito (`plusDays(5)`) no hace falta cambiar nada |
| Selector de fechas de Material | `(seleccion as? Long)?.let { ... Instant.ofEpochMilli(it) ... }` en 3 Fragments | Una sola función `alElegirFecha` en `vista/SelectorFecha.kt`: convierte los milisegundos a días con `BigDecimal` y suma esos días a 1970-01-01 con `Period.ofDays`. Los 3 Fragments la usan |

## Archivos a modificar
- Todos los `.kt` de `modelo/`, `vistamodelo/` y `vista/` que mencionen `Long`, `Double`, literales con `L`, `getLong`/`putLong`, `toLong`/`toDouble` o `longValueExact` (89 archivos con `Long`; los de `Double` son `Calificacion.kt`, `Jardin.kt`, `ValidacionJardin.kt`, `CalificacionTexto.kt`, `HistorialJardineroViewModel.kt`, `JardinDetalleViewModel.kt` y los que consuman esos valores).
- `res/navigation/nav_graph.xml` (`argType="long"` y `defaultValue="-1L"`).
- Layouts que enlacen `superficie` o `promedio` con `@{...}`: solo si el nombre de la propiedad cambia. Cada cambio se anota en el reporte.
- `tareas/estados.md`

## Archivos a crear
- `tareas/67-sin-long-ni-double.md`
- `vista/SelectorFecha.kt`

## Excepciones
Ninguna en el código escrito. Hay valores de 64 bits que entregan las APIs de Android o Java, y se usan sin escribir el tipo:
- `toEpochMilli()` y `setSelection(...)` del selector de fechas (se pasan sin declarar el tipo).
- La selección del selector de fechas, que se convierte en `vista/SelectorFecha.kt`.

## Límites nuevos (consecuencia de `Int`)
- Un monto, un total o un adeudo no puede pasar de 2,147,483,647 centavos (21,474,836.47 pesos). Un monto más grande en un formulario se rechaza como inválido (`intValueExact` falla).
- Las sumas (totales de pedido, adeudo, ingresos de un reporte) no se revisan por desbordamiento. Con los datos de la v1 no ocurre.
- Superficie máxima: 21,474,836.47 m². Hasta 2,147,483,647 registros por lista.

## Restricciones
- Sin cambios de comportamiento: las pantallas muestran los mismos textos y números.
- No reescribir estilo ni mover lógica: eso es de las tareas por módulo.
- Sin pruebas ni librerías nuevas. No hacer commits.

## Criterio de terminado
- `grep -rnE "\bLong\b|[0-9]L\b|toLong|\bDouble\b|toDouble|getLong|putLong|longValueExact" app/src/main/java app/src/main/res` no encuentra nada.
- `grep -rn 'argType="long"' app/src/main/res` no encuentra nada.
- `./gradlew clean :app:assembleDebug` compila.
- Se reporta en `tareas/estados.md`, con una tabla de verificación.
