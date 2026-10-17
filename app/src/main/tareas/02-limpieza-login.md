# Tarea: Limpieza del Módulo 1 - Login

## Objetivo
Centralizar la inyección de dependencias del login, mover utilidades fuera del ViewModel y validar la Factory. Sin cambiar comportamiento visible.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/utils/Event.kt
- app/src/main/java/com/example/triplejardines7/utils/AppModule.kt

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/ui/auth/LoginViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/auth/LoginFragment.kt

## Archivos que NO se tocan
- Cualquier archivo fuera de los listados.
- fragment_login.xml, strings.xml, nav_graph.xml, build.gradle.kts, libs.versions.toml.
- data/repository/* (no cambiar AuthRepository ni TemporaryAuthRepository).

## Requisitos

### utils/Event.kt
- Mover la clase `Event<out T>` desde LoginViewModel.kt a este archivo, sin cambios de lógica.
- Paquete: com.example.triplejardines7.utils.
- Quitar la definición de LoginViewModel.kt y añadir el import correspondiente.

### utils/AppModule.kt
- `object AppModule` con una función `provideAuthRepository(): AuthRepository` que devuelve `TemporaryAuthRepository()`.
- Comentario: `// TEMPORAL: punto único de inyección. Cambiar aquí cuando exista el repositorio con Room.`
- Este es el único lugar del proyecto donde se instancia TemporaryAuthRepository.

### ui/auth/LoginViewModel.kt
- Quitar `Event` de este archivo y usar el de utils.
- Quitar `Factory` y el `companion object`.
- El constructor sigue recibiendo `authRepository: AuthRepository` sin valor por defecto.
- No cambiar nada más de la lógica.

### ui/auth/LoginFragment.kt
- Reemplazar `by viewModels { LoginViewModel.Factory }` por una factory creada en el Fragment que use `AppModule.provideAuthRepository()`:
```kotlin
  private val viewModel: LoginViewModel by viewModels {
      object : ViewModelProvider.Factory {
          override fun <T : ViewModel> create(modelClass: Class<T>): T {
              require(modelClass.isAssignableFrom(LoginViewModel::class.java)) {
                  "Clase de ViewModel desconocida: ${modelClass.name}"
              }
              @Suppress("UNCHECKED_CAST")
              return LoginViewModel(AppModule.provideAuthRepository()) as T
          }
      }
  }
```
- Añadir los imports necesarios (ViewModel, ViewModelProvider).
- No cambiar nada más.

## Restricciones
- Sin cambios visibles en la pantalla.
- No crear archivos fuera de los listados.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.

## Criterio de terminado
- Compila sin errores.
- Solo existe una instancia de `TemporaryAuthRepository()` en el proyecto, dentro de AppModule.kt.
- `Event` está definido una sola vez, en utils/Event.kt.
- LoginViewModel.kt no contiene `companion object`.
- Al terminar, lista los archivos tocados y las decisiones tomadas.