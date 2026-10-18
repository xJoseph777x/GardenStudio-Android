# Tarea: Módulo 4 - Gestión de Jardines (lista, datos temporales)

## Objetivo
Crear la pantalla de lista de jardines de un cliente, con DataBinding y el patrón de los módulos 1 a 3. Sin alta todavía.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/domain/Jardin.kt
- app/src/main/java/com/example/triplejardines7/data/repository/JardinRepository.kt
- app/src/main/java/com/example/triplejardines7/data/repository/TemporaryJardinRepository.kt
- app/src/main/java/com/example/triplejardines7/ui/jardin/JardinViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/jardin/JardinFragment.kt
- app/src/main/res/layout/fragment_jardin.xml

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/ui/AppModule.kt (solo agregar provideJardinRepository())
- app/src/main/res/values/strings.xml (solo agregar strings nuevos)
- app/src/main/res/navigation/nav_graph.xml (solo agregar el destino jardinFragment)

## Archivos que NO se tocan
- Módulos 1 a 3, fragment_dashboard.xml, fragment_cliente.xml, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml.

## Requisitos

### domain/Jardin.kt
- `data class Jardin(val id: Int, val nombre: String, val direccion: String)`.
- Sin imports de android.*.

### data/repository/JardinRepository.kt
- Interfaz pública con `suspend fun obtenerJardines(): Result<List<Jardin>>`.

### data/repository/TemporaryJardinRepository.kt
- Implementa JardinRepository y devuelve `Result.success` con dos jardines de ejemplo.
- Comentario: `// TEMPORAL: reemplazar por repositorio con Room`.

### ui/AppModule.kt
- Agregar `fun provideJardinRepository(): JardinRepository = TemporaryJardinRepository()` con comentario TEMPORAL.
- No agregar factories aquí.

### ui/jardin/JardinViewModel.kt
- Extiende `ViewModel`. Sin imports de android.*.
- Constructor: `(repository: JardinRepository)`, sin valor por defecto.
- `sealed interface JardinUiState { Loading; data class Success(val jardines: List<Jardin>); object Error }`.
- `_state` privado que arranca en Loading; `state` público de solo lectura.
- `isLoading: LiveData<Boolean>` derivado de `state` con `map`.
- `init` llama `viewModelScope.launch { obtenerJardines() }`. Failure pasa a Error.
- Sin navegación en el ViewModel.

### ui/jardin/JardinFragment.kt
- Usa `FragmentJardinBinding.inflate`, asigna `binding.viewModel` y `binding.lifecycleOwner = viewLifecycleOwner`.
- `private val viewModel: JardinViewModel by viewModels { Factory }`.
- `private object Factory : ViewModelProvider.Factory` con `require(modelClass.isAssignableFrom(JardinViewModel::class.java))` que devuelve `JardinViewModel(AppModule.provideJardinRepository())`.
- Observa `state` y pasa la lista a un adaptador de RecyclerView con nombre y dirección.
- Libera `_binding` y `binding.rvJardines.adapter` en onDestroyView.
- Sin lógica de negocio.

### res/layout/fragment_jardin.xml
- `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.jardin.JardinViewModel`.
- Título `@string/jardin_titulo`, `ProgressBar` id `progressJardines` enlazado a `viewModel.isLoading`, `RecyclerView` id `rvJardines`.
- Estilos Widget.Material3.*. Sin textos fijos.

### res/navigation/nav_graph.xml
- Agregar fragment `jardinFragment` con `ui.jardin.JardinFragment`. No crear acciones desde otros destinos.

### res/values/strings.xml
- Agregar: `jardin_titulo`. No modificar existentes.

## Restricciones
- No crear archivos fuera de la lista.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- RecyclerView: no agregar dependencias; reportar si requiere cambio en build.gradle.kts.

## Criterio de terminado
- Compila sin errores (assembleDebug).
- `JardinViewModel` no importa nada de android.*.
- `JardinFragment` no instancia `JardinViewModel` fuera de la factory anidada.
- Al terminar, lista archivos creados y modificados, y las desviaciones.