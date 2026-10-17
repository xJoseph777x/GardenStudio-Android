# Tarea: Módulo 1 - Login (correcciones)

## Objetivo
Corregir la implementación del login para que respete CONTEXT.md: repositorio en data/, ViewModel sin Android, navegación de un solo uso y layout aprobado.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/data/repository/AuthRepository.kt
- app/src/main/java/com/example/triplejardines7/data/repository/TemporaryAuthRepository.kt

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/ui/auth/LoginViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/auth/LoginFragment.kt
- app/src/main/res/layout/fragment_login.xml
- app/src/main/res/values/strings.xml (solo para agregar textos nuevos, sin borrar los existentes)

## Archivos que NO se tocan
- nav_graph.xml, activity_main.xml, build.gradle.kts, libs.versions.toml, themes.xml, colors.xml
- Cualquier archivo fuera de ui/auth/ y data/repository/

## Requisitos

### data/repository/AuthRepository.kt
- Interfaz pública `AuthRepository` con una sola función:
  `suspend fun login(usuario: String, contrasena: String): Result<Unit>`
- Sin imports de android.*.

### data/repository/TemporaryAuthRepository.kt
- Implementa AuthRepository.
- Devuelve `Result.success(Unit)` siempre. Marcar la clase con comentario `// TEMPORAL: reemplazar por repositorio con Room`.

### ui/auth/LoginViewModel.kt
- Extiende `ViewModel` (no AndroidViewModel). Sin imports de android.app, android.view ni android.widget.
- Constructor recibe `authRepository: AuthRepository` como parámetro obligatorio, sin valor por defecto. Sin @JvmOverloads.
- Define `enum class LoginError { CAMPOS_VACIOS, CREDENCIALES_INVALIDAS }`.
- `LoginUiState` expone: Idle, Loading, Success, Error(val error: LoginError).
- Expone `state: LiveData<LoginUiState>` (solo lectura) para la UI.
- Para la navegación, expone un evento de un solo uso `navigationEvent: LiveData<Event<Unit>>` o equivalente, que se consume una vez. Puedes usar una clase `Event` propia dentro del mismo paquete.
- `fun login(usuario: String, contrasena: String)` valida campos vacíos (emite Error(CAMPOS_VACIOS)) y, si son válidos, lanza `viewModelScope.launch` que llama a `authRepository.login`.
- Al éxito emite Success y dispara el evento de navegación. Al fallo emite Error(CREDENCIALES_INVALIDAS).
- Ignora nuevas llamadas a `login` mientras el estado sea Loading.

### ui/auth/LoginFragment.kt
- Usa ViewBinding (FragmentLoginBinding) y libera `_binding` en onDestroyView.
- Obtiene el ViewModel con `by viewModels()`.
- Al presionar btnIngresar llama `viewModel.login(...)`.
- Muestra progressLogin mientras esté en Loading. Deshabilita btnIngresar (`isEnabled = false`) en lugar de ocultarlo.
- Traduce el LoginError a texto con getString(R.string.*) y lo muestra en tvError.
- Observa `navigationEvent` y navega con `findNavController().navigate(R.id.action_login_to_dashboard)` solo una vez por evento.
- No contiene lógica de negocio.

### ui/auth/LoginFragment.kt (ajustes de layout)
- Usa `btnOlvideContrasena` como id del botón de recuperar contraseña, sin acción por ahora.

### res/layout/fragment_login.xml
- Reemplaza el contenido actual por la versión del diseño aprobado: NestedScrollView con LinearLayout vertical, centrado, padding 24dp.
- Mantén los IDs: ivLogo, tvTitulo, tvSubtitulo, tilUsuario, etUsuario, tilContrasena, etContrasena, tvError, btnIngresar, progressLogin, btnOlvideContrasena.
- Usa estilos Widget.Material3.* (no MaterialComponents).
- tvError: `android:textColor="?attr/colorError"`, visibility gone.
- Quita btnRegistrar.
- Logo: `@mipmap/ic_launcher`.
- Cada botón y campo con `android:layout_width="match_parent"` cuando corresponda.

### res/values/strings.xml
- Agrega solo los textos que falten para tvTitulo,