# Tarea: Migración del Módulo 1 a DataBinding

## Objetivo
Migrar el login a DataBinding estricto y ajustar la estructura a ui/, data/, domain/ según CONTEXT.md. Sin cambios visibles en pantalla.

## Archivos a modificar
- app/build.gradle.kts (solo agregar buildFeatures { dataBinding = true }; quitar viewBinding)
- app/src/main/res/layout/fragment_login.xml
- app/src/main/java/com/example/triplejardines7/ui/auth/LoginFragment.kt
- app/src/main/java/com/example/triplejardines7/ui/auth/LoginViewModel.kt

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/AppModule.kt (contenido de di/AppModule.kt)
- app/src/main/java/com/example/triplejardines7/ui/Event.kt (contenido de utils/Event.kt)

## Archivos a eliminar
- app/src/main/java/com/example/triplejardines7/di/AppModule.kt
- app/src/main/java/com/example/triplejardines7/utils/Event.kt

## Archivos que NO se tocan
- Cualquier archivo fuera de los listados.
- data/repository/*, strings.xml, nav_graph.xml, colors.xml, themes.xml.

## Requisitos

### build.gradle.kts
- Dentro de buildFeatures: `dataBinding = true`. Quitar `viewBinding = true`.

### fragment_login.xml
- Envolver el contenido en `<layout>` con bloque `<data>` que declara `<variable name="viewModel" type="com.example.triplejardines7.ui.auth.LoginViewModel" />`.
- Enlazar: `android:text` no cambia; `app:errorText` no se usa.
- tvError: `android:text="@{viewModel.errorMessage}"` y `android:visibility="@{viewModel.hasError ? View.VISIBLE : View.GONE}"`.
- progressLogin: `android:visibility="@{viewModel.isLoading ? View.VISIBLE : View.GONE}"`.
- btnIngresar: `android:enabled="@{!viewModel.isLoading}"`.
- btnIngresar: `android:onClick="@{() -> viewModel.login(etUsuario.getText().toString(), etContrasena.getText().toString())}"`.
- Mantener los IDs existentes.

### LoginViewModel.kt
- Exponer `isLoading: LiveData<Boolean>`, `hasError: LiveData<Boolean>` y `errorMessage: LiveData<String>` derivados de `state`, con `Transformations.map` o `MediatorLiveData`.
- El texto del error se resuelve en Fragment, así que `errorMessage` expone el mensaje ya traducido: esta tarea lo deja pendiente, repórtalo si no es posible sin Context.
- Mantener `navigationEvent` con Event.
- Sin imports de android.* salvo lo permitido.

### LoginFragment.kt
- Usar `FragmentLoginBinding.inflate`, asignar `binding.viewModel = viewModel` y `binding.lifecycleOwner = viewLifecycleOwner`.
- Mantener la observación de `navigationEvent` para navegar.
- Liberar `_binding` en onDestroyView.

### ui/AppModule.kt y ui/Event.kt
- Mover contenido, actualizar paquetes e imports en todos los archivos que los usen.

## Criterio de terminado
- Compila sin errores.
- No quedan referencias a viewBinding ni a di/ o utils/ para AppModule o Event.
- Los tres casos del Módulo 1 siguen funcionando.
- Al terminar, lista archivos tocados, creados y eliminados, y decisiones tomadas.