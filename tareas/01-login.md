# Tarea: Módulo 1 - Login

## Objetivo
Crear la lógica de la pantalla de login sobre el layout ya existente.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/auth/LoginFragment.kt
- app/src/main/java/com/example/triplejardines7/ui/auth/LoginViewModel.kt

## Archivos a modificar
- app/src/main/res/layout/activity_main.xml (solo si hace falta agregar el NavHostFragment)
- app/src/main/res/navigation/nav_graph.xml (crear si no existe, con el destino de login)

## Requisitos de LoginFragment.kt
- Infla fragment_login.xml usando ViewBinding (FragmentLoginBinding).
- Al presionar btnIngresar, lee etUsuario y etContrasena.
- Muestra progressLogin y oculta btnIngresar mientras valida.
- Muestra el mensaje de error en tvError si la validación falla.
- Al éxito, navega al destino del dashboard definido en nav_graph.xml.
- No contiene lógica de negocio: delega en LoginViewModel.

## Requisitos de LoginViewModel.kt
- Expone un estado: Idle, Loading, Success, Error(mensaje).
- No importa android.view ni android.widget.
- Llama a AuthRepository (no a un DAO). Si el repositorio no existe aún, define una interfaz temporal y repórtalo.

## Restricciones
- No hardcodear textos visibles: usa strings.xml.
- No modificar fragment_login.xml, salvo que se indique.
- No tocar archivos de otros módulos.

## Criterio de terminado
- Compila sin errores.
- Todos los IDs usados en LoginFragment.kt existen en fragment_login.xml.
- La pantalla se ve igual que el preview de fragment_login.xml.