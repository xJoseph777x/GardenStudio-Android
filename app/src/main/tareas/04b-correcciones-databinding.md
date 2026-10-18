# Tarea: Correcciones de la migración a DataBinding (Módulo 1)

## Objetivo
Corregir inconsistencias entre el código y CONTEXT.md tras la migración a DataBinding, sin crear archivos nuevos. Sin cambios visibles en pantalla.

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/ui/AppModule.kt
- app/src/main/java/com/example/triplejardines7/ui/auth/LoginViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/auth/LoginFragment.kt
- CONTEXT.md (solo las secciones de DataBinding y de dependencias)

## Archivos que NO se tocan
- Cualquier archivo fuera de los listados. No crear archivos nuevos.
- fragment_login.xml, data/repository/*, strings.xml, build.gradle.kts, nav_graph.xml.

## Requisitos

### ui/AppModule.kt
- Eliminar `loginViewModelFactory()`.
- Conservar únicamente `provideAuthRepository(): AuthRepository` y su comentario TEMPORAL.
- No debe importar nada de `ui.auth`.

### ui/auth/LoginFragment.kt
- Agregar, como clase anidada privada al final del archivo, una `ViewModelProvider.Factory` llamada `Factory`, que valide con `require` que `modelClass` sea `LoginViewModel` y devuelva `LoginViewModel(AppModule.provideAuthRepository())`.
- Usar `by viewModels { Factory }`.
- No instanciar `LoginViewModel` fuera de esa factory.
- Mantener la navegación de un solo uso y la escritura de `tvError` desde `state`.
- Ajustar imports (ViewModel, ViewModelProvider, AppModule) y quitar los que no se usen.

### ui/auth/LoginViewModel.kt
- Eliminar `errorMessage` y su comentario PENDIENTE. No debe quedar ninguna referencia a él en el proyecto.
- Conservar `isLoading`, `hasError`, `state` y `navigationEvent`.

### CONTEXT.md
- En la sección DataBinding, agregar:
  "Excepción: los textos de error se traducen en el Fragment mientras no exista un BindingAdapter aprobado."
- En "Dependencias entre capas", reemplazar la línea de factories por:
  "Las factories de ViewModel viven dentro del Fragment de su módulo (clase anidada Factory); ui/AppModule solo instancia repositorios."
- No modificar otras reglas.

## Criterio de terminado
- Compila sin errores (assembleDebug).
- `loginViewModelFactory` no existe en el proyecto.
- `errorMessage` no aparece en el proyecto.
- LoginFragment no contiene `LoginViewModel(` fuera de la clase Factory.
- No se creó ningún archivo.
- Al terminar, lista archivos modificados y las decisiones tomadas.