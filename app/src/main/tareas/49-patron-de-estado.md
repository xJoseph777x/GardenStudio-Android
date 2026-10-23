# Tarea 49: Patrón de estado con try/catch

## Objetivo
Fase 0. Corregir el riesgo conocido: los ViewModels de los módulos 1 a 4 llaman al repositorio sin `try/catch`. Si el repositorio lanza una excepción, la pantalla se queda en `Loading` o la app se cierra. Se define un patrón único antes de conectar el primer módulo con datos en memoria.

## Archivos a crear
- java/.../ui/LlamadaSegura.kt
- tareas/49-patron-de-estado.md

## Archivos a modificar
- java/.../ui/auth/LoginViewModel.kt
- java/.../ui/dashboard/DashboardViewModel.kt
- java/.../ui/cliente/ClienteViewModel.kt
- java/.../ui/cliente/ClienteFragment.kt (observar `Empty`)
- java/.../ui/jardin/JardinViewModel.kt
- java/.../ui/jardin/JardinFragment.kt (observar `Empty`)
- CLAUDE.md (patrón de código, riesgos y estado)
- tareas/estados.md

## Requisitos

### `llamadaSegura`
- Función `suspend fun <T> llamadaSegura(llamada: suspend () -> Result<T>): Result<T>` en `ui/LlamadaSegura.kt`.
- Si la llamada lanza una excepción, devuelve `Result.failure(e)`. Así el ViewModel solo maneja un `Result` y nunca se queda en `Loading`.
- `CancellationException` se vuelve a lanzar: es la forma en que se cancela la corrutina al cerrar la pantalla y no es un error.

### ViewModels
- Cada llamada al repositorio pasa por `llamadaSegura { ... }` y termina en `Success`, `Empty` o `Error`.
- La carga inicial va en una función pública `cargar()`, llamada desde `init`. Sirve para volver a cargar la lista después de un alta (fase 1) o desde un botón de reintentar.
- Listas (Clientes y Jardines): estado `Empty` explícito cuando la lista llega vacía; `hasEmpty` se calcula con `it is Empty`.
- Login: misma protección; un fallo pasa a `Error(CREDENCIALES_INVALIDAS)`, como hoy.

### Fragments
- Clientes y Jardines: con `Empty` el adaptador se vacía, para que no queden filas viejas al recargar.

## Restricciones
- No cambiar layouts ni repositorios.
- No convertir los adaptadores a `ListAdapter`: se hace al conectar cada módulo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos.
- Ningún ViewModel de los módulos 1 a 4 llama al repositorio fuera de `llamadaSegura`.
