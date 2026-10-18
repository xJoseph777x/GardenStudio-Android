# Tarea: Lógica del Dashboard (Kotlin y strings)

## Objetivo
Implementar la lógica del Dashboard con el patrón del Módulo 1: repositorio temporal, ViewModel sin Android, factory anidada en el Fragment, navegación de un solo uso. Debe existir todo lo que `fragment_dashboard.xml` ya referencia.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/domain/ResumenDia.kt
- app/src/main/java/com/example/triplejardines7/data/repository/DashboardRepository.kt
- app/src/main/java/com/example/triplejardines7/data/repository/TemporaryDashboardRepository.kt
- app/src/main/java/com/example/triplejardines7/ui/dashboard/DashboardViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/dashboard/DashboardFragment.kt

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/ui/AppModule.kt (solo agregar provideDashboardRepository())
- app/src/main/res/values/strings.xml (solo agregar strings nuevos)

## Archivos que NO se tocan
- fragment_dashboard.xml (ya existe y se usa tal cual).
- fragment_login.xml, LoginFragment.kt, LoginViewModel.kt, nav_graph.xml, data/repository/AuthRepository.kt, TemporaryAuthRepository.kt, build.gradle.kts, colors.xml, themes.xml.

## Requisitos

### domain/ResumenDia.kt
- `data class ResumenDia(val visitasHoy: Int, val pagosVencidos: Int, val insumosBajos: Int)`.
- Sin imports de android.*.

### data/repository/DashboardRepository.kt
- Interfaz pública con `suspend fun obtenerResumen(): Result<ResumenDia>`.

### data/repository/TemporaryDashboardRepository.kt
- Implementa DashboardRepository y devuelve `Result.success(ResumenDia(3, 1, 2))`.
- Comentario: `// TEMPORAL: reemplazar por repositorio con Room`.

### ui/AppModule.kt
- Agregar `fun provideDashboardRepository(): DashboardRepository = TemporaryDashboardRepository()` con comentario TEMPORAL.
- No agregar factories aquí.

### ui/dashboard/DashboardViewModel.kt
- Extiende `ViewModel`. Sin imports de android.*.
- Constructor: `(repository: DashboardRepository)`, sin valor por defecto.
- Propiedades públicas de solo lectura, todas `LiveData`:
    - `visitasHoy: LiveData<Int>`, `pagosVencidos: LiveData<Int>`, `insumosBajos: LiveData<Int>`, `isLoading: LiveData<Boolean>`.
    - Derivadas de un `MutableLiveData<DashboardUiState>` privado, usando `map`.
- `sealed interface DashboardUiState { object Loading; data class Success(val resumen: ResumenDia); object Error }`.
- `init` lanza `viewModelScope.launch` y llama a `obtenerResumen()`; Success actualiza el estado, Failure pasa a Error.
- Sin navegación en el ViewModel.

### ui/dashboard/DashboardFragment.kt
- Usa `FragmentDashboardBinding.inflate`, asigna `binding.viewModel = viewModel` y `binding.lifecycleOwner = viewLifecycleOwner`.
- `private val viewModel: DashboardViewModel by viewModels { Factory }`.
- `private object Factory : ViewModelProvider.Factory` que valida con `require(modelClass.isAssignableFrom(DashboardViewModel::class.java))` y devuelve `DashboardViewModel(AppModule.provideDashboardRepository())`.
- Libera `_binding` en onDestroyView.
- Sin lógica de negocio ni `findViewById`.

### res/values/strings.xml
- Agregar: `dashboard_titulo`, `dashboard_visitas_hoy`, `dashboard_pagos_vencidos`, `dashboard_insumos_bajos`. No modificar los existentes.

## Restricciones
- No crear archivos fuera de la lista.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.

## Criterio de terminado
- Compila sin errores (assembleDebug).
- `DashboardViewModel` no importa nada de android.*.
- Al abrir la app con cualquier credencial válida, el Dashboard muestra 3, 1 y 2.
- No aparece `ClassNotFoundException` de DashboardFragment.
- Al terminar, lista archivos creados y modificados, y las decisiones tomadas.