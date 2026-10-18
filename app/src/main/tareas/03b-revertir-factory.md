# Tarea: Corrección de la factory de LoginViewModel

## Objetivo
Dejar a di/ como composition root: es el único paquete que instancia repositorios y ViewModels. El Fragment solo obtiene su ViewModel mediante una factory de di/AppModule. Sin cambios visibles en pantalla.

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/di/AppModule.kt
- app/src/main/java/com/example/triplejardines7/ui/auth/LoginFragment.kt
- CONTEXT.md (solo la regla de dependencias y la descripción de di/)

## Archivos que NO se tocan
- Cualquier archivo fuera de los listados.
- LoginViewModel.kt, Event.kt, data/repository/*, fragment_login.xml, strings.xml, nav_graph.xml, build.gradle.kts.

## Requisitos

### di/AppModule.kt
- `object AppModule` con:
    - `fun provideAuthRepository(): AuthRepository` que devuelve `TemporaryAuthRepository()`. Conserva el comentario `// TEMPORAL: punto único de inyección. Cambiar aquí cuando exista el repositorio con Room.`
    - `fun loginViewModelFactory(): ViewModelProvider.Factory` que valida con `require` que `modelClass` sea asignable desde `LoginViewModel` y devuelve `LoginViewModel(provideAuthRepository())`.
- Puede importar `ui.auth.LoginViewModel`. Es la única excepción permitida a la regla de capas.
- Quitar la función genérica `viewModelFactory(create)` si existe.

### ui/auth/LoginFragment.kt
- Usar `by viewModels { AppModule.loginViewModelFactory() }`.
- No instanciar `LoginViewModel` ni `TemporaryAuthRepository`.
- Ajustar imports (quitar los que no se usen).

### CONTEXT.md
- En la estructura, la descripción de `di/` debe decir: "Composition root. Único paquete que instancia repositorios y ViewModels (AppModule). Puede importar de ui/ y data/."
- En dependencias entre capas: "Los Fragments obtienen sus ViewModels solo mediante factories expuestas por di/AppModule."
- No modificar otras reglas.

## Restricciones
- No crear archivos.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.

## Criterio de terminado
- Compila sin errores.
- `LoginFragment.kt` no referencia `LoginViewModel(` ni `TemporaryAuthRepository`.
- `TemporaryAuthRepository()` aparece una sola vez, en di/AppModule.kt.
- Al terminar, lista los archivos modificados y las decisiones tomadas.