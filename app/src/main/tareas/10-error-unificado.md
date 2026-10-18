# Tarea 10: Vista de error unificada (hasError en Clientes, Jardines y Dashboard)

## Objetivo
Que Clientes, Jardines y Dashboard muestren el error de carga con el mismo patrón que Login: el ViewModel expone `hasError`, y el XML enlaza la visibilidad de `tvError` con `@{viewModel.hasError ? View.VISIBLE : View.GONE}`. Requiere que la tarea 09 esté terminada.

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteFragment.kt
- app/src/main/java/com/example/triplejardines7/ui/jardin/JardinViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/dashboard/DashboardViewModel.kt
- app/src/main/res/layout/fragment_cliente.xml
- app/src/main/res/layout/fragment_jardin.xml
- app/src/main/res/layout/fragment_dashboard.xml
- app/src/main/res/values/strings.xml (solo agregar strings nuevos)
- app/src/main/CLAUDE.md (solo actualizar riesgos y estado)

## Archivos que NO se tocan
- Módulo 1 (Login), JardinFragment.kt, DashboardFragment.kt, AppModule.kt, nav_graph.xml, repositorios, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml.

## Requisitos

### ViewModels (Clientes, Jardines, Dashboard)
- Agregar `val hasError: LiveData<Boolean> = _state.map { it is XUiState.Error }`, con el mismo estilo que `isLoading` y que `LoginViewModel`.
- No cambiar `_state`, `state`, `isLoading` ni el manejo de `Failure`.
- Sin imports de android.*.

### fragment_cliente.xml
- `tvError`: reemplazar `android:visibility="gone"` por `android:visibility="@{viewModel.hasError ? View.VISIBLE : View.GONE}"`.
- Texto fijo en el XML: `android:text="@string/cliente_error_carga"` (hay una sola causa de error, no requiere traducción en el Fragment).
- Quitar `tools:text` si queda redundante; dejar `tools:visibility="visible"`.

### ClienteFragment.kt
- Quitar del observer de `state` todo el manejo de `tvError` (visibilidad y texto).
- Dejar solo `if (state is ClienteUiState.Success) adapter.submit(state.clientes)`.
- No tocar el adaptador ni el `navigationEvent` de la tarea 09.

### fragment_jardin.xml
- Agregar `tvError` (id `tvError`), debajo del `ProgressBar` y antes del `RecyclerView`, con el mismo estilo de color y tamaño que en Clientes, `android:text="@string/jardin_error_carga"` y visibilidad enlazada a `viewModel.hasError`.

### fragment_dashboard.xml
- Agregar `tvError` (id `tvError`) con el mismo estilo, `android:text="@string/dashboard_error_carga"` y visibilidad enlazada a `viewModel.hasError`.
- Ubicarlo junto a `progressDashboard`, sin mover los demás elementos.
- Importar `android.view.View` en `<data>` si no está importado.

### res/values/strings.xml
- Agregar: `jardin_error_carga` ("No se pudieron cargar los jardines") y `dashboard_error_carga` ("No se pudo cargar el resumen del día"). No modificar existentes.

### CLAUDE.md
- Quitar el riesgo "Inconsistencia: Login y Dashboard ocultan vistas de error..." y corregir el estado del Dashboard ("Sin mensaje de error").

## Restricciones
- No crear archivos nuevos.
- No crear BindingAdapter ni agregar librerías.
- No tocar el Módulo 1. Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores (`./gradlew :app:assembleDebug`).
- Los tres layouts enlazan `tvError` con `viewModel.hasError`; ningún Fragment cambia la visibilidad de `tvError`.
- Ningún ViewModel importa nada de android.*.
- Al terminar, lista archivos creados, modificados y eliminados, y las desviaciones.
