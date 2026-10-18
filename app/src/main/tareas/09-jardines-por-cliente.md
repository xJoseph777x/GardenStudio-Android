# Tarea 09: Jardines por cliente (navegación Clientes a Jardines)

## Objetivo
Que la lista de Jardines muestre solo los jardines de un cliente. Se llega desde la lista de Clientes tocando una fila, y se pasa el `clienteId` como argumento de navegación. Se elimina el acceso temporal desde Dashboard.

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/domain/Jardin.kt
- app/src/main/java/com/example/triplejardines7/data/repository/JardinRepository.kt
- app/src/main/java/com/example/triplejardines7/data/repository/TemporaryJardinRepository.kt
- app/src/main/java/com/example/triplejardines7/ui/jardin/JardinViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/jardin/JardinFragment.kt
- app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteFragment.kt
- app/src/main/java/com/example/triplejardines7/ui/dashboard/DashboardFragment.kt (solo quitar el listener TEMPORAL-DISEÑO)
- app/src/main/res/layout/fragment_dashboard.xml (solo quitar btnDevJardines)
- app/src/main/res/navigation/nav_graph.xml
- app/src/main/res/values/strings.xml (solo quitar dev_btn_jardines)
- app/src/main/CLAUDE.md (solo actualizar "Pendientes de borrado" y el estado de los módulos)

## Archivos que NO se tocan
- Módulo 1 (Login), AppModule.kt, fragment_cliente.xml, fragment_jardin.xml, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml.

## Requisitos

### domain/Jardin.kt
- Agregar `val clienteId: Int` a `Jardin`. Sin imports de android.*.

### data/repository/JardinRepository.kt
- Cambiar a `suspend fun obtenerJardines(clienteId: Int): Result<List<Jardin>>`.

### data/repository/TemporaryJardinRepository.kt
- Mantener el comentario `// TEMPORAL: reemplazar por repositorio con Room`.
- Datos de ejemplo: 3 jardines. Dos con `clienteId = 1`, uno con `clienteId = 2`. El cliente 3 no tiene jardines (permite ver el estado vacío).
- Devolver `Result.success` con los jardines filtrados por `clienteId`.

### ui/jardin/JardinViewModel.kt
- Constructor: `(repository: JardinRepository, clienteId: Int)`, sin valores por defecto.
- `init` llama `repository.obtenerJardines(clienteId)`.
- Resto sin cambios. Sin imports de android.*.

### ui/jardin/JardinFragment.kt
- Agregar `companion object { const val ARG_CLIENTE_ID = "clienteId" }`.
- La `Factory` sigue siendo `private object Factory : ViewModelProvider.Factory`, con `require(modelClass.isAssignableFrom(JardinViewModel::class.java))`.
- La Factory sobrescribe `create(modelClass: Class<T>, extras: CreationExtras)` y lee el argumento desde `extras[DEFAULT_ARGS_KEY]` (los argumentos del Fragment). Si falta `clienteId`, lanza `IllegalArgumentException` con mensaje claro.
- Devuelve `JardinViewModel(AppModule.provideJardinRepository(), clienteId)`.
- Sin otros cambios.

### ui/cliente/ClienteViewModel.kt
- Agregar `_navigationEvent: MutableLiveData<Event<Int>>` privado y `navigationEvent: LiveData<Event<Int>>` público, usando `ui/Event.kt` (mismo patrón que LoginViewModel).
- Agregar `fun onClienteSeleccionado(clienteId: Int)` que emite `Event(clienteId)`.
- Sin imports de android.*, sin navegación en el ViewModel.

### ui/cliente/ClienteFragment.kt
- `ClienteAdapter` recibe un `onClick: (Cliente) -> Unit` y lo asigna a `itemView.setOnClickListener` en el ViewHolder.
- El Fragment crea el adaptador con `{ viewModel.onClienteSeleccionado(it.id) }`.
- Observa `navigationEvent`; con `getContentIfNotHandled()` navega con `findNavController().navigate(R.id.action_cliente_to_jardin, bundleOf(JardinFragment.ARG_CLIENTE_ID to id))`.
- El manejo de `tvError` queda como está (se unifica en la tarea 10).

### res/navigation/nav_graph.xml
- En `clienteFragment`, agregar la acción `action_cliente_to_jardin` con destino `jardinFragment`.
- En `jardinFragment`, agregar `<argument android:name="clienteId" app:argType="integer" />`.
- Eliminar la acción `action_dev_dashboard_to_jardin` y su comentario TEMPORAL-DISEÑO.

### Retirar el acceso temporal desde Dashboard
- Quitar `btnDevJardines` de `fragment_dashboard.xml`, su listener en `DashboardFragment.kt` y `dev_btn_jardines` en `strings.xml`.
- No tocar `btnClientes` ni su acción.

### CLAUDE.md
- Quitar de "Pendientes de borrado" el acceso Dashboard a Jardines.
- Actualizar el estado de los módulos 3 y 4 y la decisión de "Jardines sin cliente" como resuelta.

## Restricciones
- No crear archivos nuevos.
- No agregar dependencias ni plugins (sin Safe Args). Si `bundleOf` o `DEFAULT_ARGS_KEY` no estuvieran disponibles, detente y repórtalo.
- No usar `simple_list_item_2` en nada nuevo; las filas existentes se mantienen.
- No hacer commits.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.

## Criterio de terminado
- Compila sin errores (`./gradlew :app:assembleDebug`).
- Tocar un cliente abre Jardines con solo sus jardines. El cliente 3 muestra la lista vacía.
- `ClienteViewModel` y `JardinViewModel` no importan nada de android.*.
- `grep dev_` y `grep "TEMPORAL-DISEÑO"` ya no encuentran el acceso a Jardines.
- Al terminar, lista archivos creados, modificados y eliminados, y las desviaciones.
