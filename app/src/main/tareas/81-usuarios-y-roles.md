# Tarea 81: Reescribir Usuarios y roles (módulo 1, rama `ligero`)

## Objetivo
Reescribir el módulo 1 (Usuarios, sesión, Login y menú por rol) con el "Patrón de pantalla" de `CLAUDE.md` y quitar con él todo lo temporal de la reescritura. Las pantallas hacen lo mismo y el XML no cambia.

## Decisión: Login y menú entran en esta tarea
Se había pensado partirla en dos (81 Usuarios y sesión, 82 Login y menú). No se parte: al cambiar la sesión a `LiveData`, Login y menú dejarían de compilar, y habría que escribirles un puente que se borra en la tarea siguiente. Es más corto hacerlos de una vez (59 y 97 líneas).

## Decisiones de diseño
| Tema | Decisión |
|---|---|
| `UsuarioRepository` | Una clase (se fusionan la interfaz y `InMemoryUsuarioRepository`). Guarda `usuarios` y `jardineros` en `LiveData`. Funciones normales: `buscarUsuario(id)`, `buscarPorNombreUsuario(texto)`, `buscarJardinero(id)` y `agregarUsuario(usuario)` (lanza `NombreUsuarioRepetidoException`, `ClienteConCuentaException`, `IllegalArgumentException` o `NoSuchElementException`) |
| Jardineros | `JardineroRepository` y `UsuarioJardineroRepository` se borran. Los jardineros siguen siendo los usuarios con rol Jardinero y los mismos ids; la lista de `Jardinero` y `buscarJardinero` viven en `UsuarioRepository`. `VisitaRepository` recibe el `UsuarioRepository` |
| `AuthRepository` | Una clase. `sesion: LiveData<Usuario?>`, `iniciarSesion(usuario, contrasena): Usuario` (lanza `CredencialesInvalidasException`) y `cerrarSesion()` |
| Ranking, Agenda y demás | Leen los jardineros de `UsuarioRepository.jardineros` como cualquier otra lista (`addSource`), sin corrutinas |
| Login | Sin `LoginUiState`: `LiveData` del error (`LoginError?`). "Cargando" nunca se ve porque entrar es instantáneo |
| Menú y perfil del cliente | Escuchan `AuthRepository.sesion` con un `MediatorLiveData`; sin sesión mandan al Login igual que antes |

## Qué se queda temporal
Nada. Con esta tarea se borran todas las marcas `TEMPORAL-REESCRITURA` y `LiveDataComoFlow.kt`.

## Archivos a eliminar
- `modelo/usuario/InMemoryUsuarioRepository.kt`, `JardineroRepository.kt`, `UsuarioJardineroRepository.kt`
- `modelo/auth/InMemoryAuthRepository.kt`
- `modelo/LiveDataComoFlow.kt` y `vistamodelo/LlamadaSegura.kt` (si nadie más los usa)

## Archivos a reescribir
- `modelo/usuario/UsuarioRepository.kt`, `modelo/auth/AuthRepository.kt`
- `vistamodelo/usuario/UsuarioViewModel.kt`, `UsuarioFormViewModel.kt`, `vistamodelo/auth/LoginViewModel.kt`, `vistamodelo/menu/MenuViewModel.kt`
- `vista/usuario/UsuarioFragment.kt`, `UsuarioFormFragment.kt`, `vista/auth/LoginFragment.kt`, `vista/menu/MenuFragment.kt` (sin `Factory`)

## Archivos a modificar (solo lo necesario)
- `modelo/AppModule.kt`, `modelo/usuario/Jardinero.kt` (comentario), `modelo/visita/VisitaRepository.kt`
- Quitan lo temporal: `vistamodelo/calificacion/CalificacionViewModel.kt`, `PorCalificarViewModel.kt`, `CalificarVisitaViewModel.kt`, `HistorialJardineroViewModel.kt`, `vistamodelo/visita/VisitaViewModel.kt`, `VisitaFormViewModel.kt`, `ReasignarVisitaViewModel.kt`, `vistamodelo/cliente/PerfilClienteViewModel.kt`, `vistamodelo/portafolio/PortafolioViewModel.kt`, `vistamodelo/insumo/HistorialInsumoViewModel.kt`, `vistamodelo/jardin/JardinDetalleViewModel.kt`
- Borran sus funciones temporales (si ya nadie las usa): `ClienteRepository`, `JardinRepository`, `PlantaRepository`, `VisitaRepository`, `RegistroVisitaRepository`
- `tareas/estados.md`, `CLAUDE.md` (el plan y la nota "Temporal")

## Comportamiento que no cambia
Datos de ejemplo (7 usuarios con los ids 1 a 4 para los jardineros), contraseñas con sal y SHA-256, alta solo para el Administrador (nombre de usuario de 3 a 20 caracteres, sin repetir; contraseña de 6 o más; zona para Jardinero; cliente sin cuenta para el rol Cliente), tarjetas del menú por rol, pantalla de inicio por rol, cierre de sesión que regresa al Login, y mismos mensajes de error.

## Restricciones
- No tocar XML. Sin pruebas ni librerías nuevas. No hacer commits.

## Criterio de terminado
- `./gradlew clean :app:assembleDebug` compila.
- `grep "TEMPORAL-REESCRITURA"` no encuentra nada; `comoFlow` y `llamadaSegura` ya no existen.
- Sin `Factory`, `Mutex`, `viewModelScope`, `suspend`, `Flow` ni `StateFlow` en `vista/`, `vistamodelo/` ni `modelo/`.
- Sin `Long` ni `Double`; ningún archivo de `vistamodelo/` ni `modelo/` importa de `vista/`.
- Se reporta en `tareas/estados.md`.
