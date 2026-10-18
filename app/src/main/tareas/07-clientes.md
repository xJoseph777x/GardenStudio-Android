# Tarea: Módulo 3 - Gestión de Clientes (lista y alta, datos temporales)

## Objetivo
Crear la pantalla de lista de clientes del vendedor con DataBinding, usando el patrón de los módulos 1 y 2: repositorio temporal, ViewModel sin Android, factory anidada en el Fragment. Sin formularios de alta todavía; solo lista.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/domain/Cliente.kt
- app/src/main/java/com/example/triplejardines7/data/repository/ClienteRepository.kt
- app/src/main/java/com/example/triplejardines7/data/repository/TemporaryClienteRepository.kt
- app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteFragment.kt
- app/src/main/res/layout/fragment_cliente.xml

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/ui/AppModule.kt (solo agregar provideClienteRepository())
- app/src/main/res/values/strings.xml (solo agregar strings nuevos)
- app/src/main/res/navigation/nav_graph.xml (solo agregar el destino clienteFragment, sin acciones nuevas desde otros destinos)

## Archivos que NO se tocan
- Cualquier archivo de los módulos 1 y 2, fragment_dashboard.xml, fragment_login.xml, DashboardViewModel.kt, LoginViewModel.kt, data/repository/AuthRepository.kt, DashboardRepository.kt, build.gradle.kts, colors.xml, themes.xml.

## Requisitos

### domain/Cliente.kt
- `data class Cliente(val id: Int, val nombre: String, val telefono: String)`.
- Sin imports de android.*.

### data/repository/ClienteRepository.kt
- Interfaz pública con `suspend fun obtenerClientes(): Result<List<Cliente>>`.

### data/repository/TemporaryClienteRepository.kt
- Implementa ClienteRepository y devuelve `Result.success` con tres clientes de ejemplo.
- Comentario: `// TEMPORAL: reemplazar por repositorio con Room`.

### ui/AppModule.kt
- Agregar `fun provideClienteRepository(): ClienteRepository = TemporaryClienteRepository()` con comentario TEMPORAL.
- No agregar factories aquí.

### ui/cliente/ClienteViewModel.kt
- Extiende `ViewModel`. Sin imports de android.*.
- Constructor: `(repository: ClienteRepository)`, sin valor por defecto.
- Sealed interface `ClienteUiState { Loading; data class Success(val clientes: List<Cliente>); object Error }` con `_state` privado que arranca en Loading.
- `state: LiveData<ClienteUiState>` público de solo lectura.
- `init` llama `viewModelScope.launch { obtenerClientes() }`. Failure pasa a Error; nunca se queda en Loading.
- Sin navegación en el ViewModel.

### ui/cliente/ClienteFragment.kt
- Usa `FragmentClienteBinding.inflate`, asigna `binding.viewModel` y `binding.lifecycleOwner = viewLifecycleOwner`.
- `private val viewModel: ClienteViewModel by viewModels { Factory }`.
- `private object Factory : ViewModelProvider.Factory` que valida con `require(modelClass.isAssignableFrom(ClienteViewModel::class.java))` y devuelve `ClienteViewModel(AppModule.provideClienteRepository())`.
- Observa `state` y, en Error, muestra `tvError` con `getString(R.string.cliente_error_carga)`. En Success, llena un `RecyclerView` simple (adaptador en el mismo Fragment como clase anidada) con nombre y teléfono.
- Libera `_binding` en onDestroyView.
- Sin lógica de negocio.

### res/layout/fragment_cliente.xml
- Envuelto en `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.cliente.ClienteViewModel`.
- Título `@string/cliente_titulo`, `ProgressBar` con id `progressClientes` enlazado a `viewModel.isLoading`, `RecyclerView` con id `rvClientes`, `TextView` con id `tvError` oculto por defecto.
- Estilos Widget.Material3.*. Sin textos fijos.

### res/navigation/nav_graph.xml
- Agregar fragment `clienteFragment` con `ui.cliente.ClienteFragment`. No crear acciones desde otros destinos todavía.

### res/values/strings.xml
- Agregar: `cliente_titulo`, `cliente_error_carga`. No modificar existentes.

## Restricciones
- No crear archivos fuera de la lista.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.

## Criterio de terminado
- Compila sin errores (assembleDebug).
- `ClienteViewModel` no importa nada de android.*.
- El fragment no instancia ClienteViewModel fuera de la factory anidada.
- Al terminar, lista archivos creados y modificados, y las decisiones tomadas.