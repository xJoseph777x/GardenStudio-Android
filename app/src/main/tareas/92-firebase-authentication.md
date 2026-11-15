# Tarea 92: Firebase Authentication (rama `ligero`)

> **Estado: APROBADA (15/11/2026).** La usuaria pidió cambiar la decisión 3 de la tarea 86 (usuarios propios con sal y SHA-256, sin Firebase Authentication) por **usar Firebase Authentication** y eligió las tres recomendaciones: **A** la sesión se guarda (al abrir la app entra directo, también sin internet); **B** las 7 cuentas de ejemplo se crean una sola vez desde fuera de la app, antes de publicar las reglas; **C** reglas por rol solo para `usuarios` (solo el Administrador los crea); los demás módulos, cualquier usuario con sesión.

## Objetivo
Que las reglas de Firestore puedan saber **quién** lee y escribe: solo los usuarios de la app con sesión iniciada leen y escriben, y solo el Administrador crea usuarios. Las contraseñas las guarda Firebase Authentication; el hash y la sal propios desaparecen de Firestore. Las pantallas y los XML no cambian.

## Relación con la tarea 91
El paso 1 de la tarea 91 (datos que siguen al cerrar la app, sin internet y entre teléfonos) quedó hecho y sigue valiendo. Sus reglas (`firestore.rules`) **no se publican**: esta tarea las reescribe pidiendo sesión. La 91 se cierra cuando se publiquen las reglas de esta tarea.

## Cómo queda (recomendado)
| # | Tema | Recomendación | Alternativa |
|---|---|---|---|
| 1 | Librería | `firebase-auth` del BoM ya aprobado | — |
| 2 | Tipo de cuenta | Correo y contraseña. La usuaria sigue escribiendo su **nombre de usuario**; la app lo convierte en un correo fijo `nombre@gardenstudio.app` que nadie ve | Pedir correos reales (cambia el Login y el alta: XML) |
| 3 | Contraseñas | Las guarda Firebase. Se quitan `contrasenaHash`, `sal`, `contrasenaCorrecta()` y `modelo/comun/Contrasena.kt`. Mínimo 6 caracteres, igual que ahora | — |
| 4 | Documento del usuario | `usuarios/<uid de Authentication>` (excepción al "nombre = id", como `destacados`); el `id` entero se queda como campo (los jardineros siguen siendo 1 a 4) | Colección aparte `cuentas/<uid>` con el rol |
| 5 | Sesión | **Ver pregunta A** | — |
| 6 | Usuarios de ejemplo | **Ver pregunta B** | — |
| 7 | Reglas | **Ver pregunta C**. En todas: leer y escribir solo con sesión y con documento en `usuarios`; crear usuarios solo el Administrador; se conservan las revisiones de forma de la tarea 91 | — |
| 8 | Alta de usuario (Administrador) | Se crea la cuenta con una segunda conexión de Firebase, para no sacar al Administrador de su sesión; luego se escribe `usuarios/<uid>`. "Guardando" sí se ve mientras tanto | — |
| 9 | Cerrar sesión | Cierra la sesión de Firebase y vuelve a crear los repositorios en el siguiente inicio (sin sesión, Firestore corta sus escuchas) | No cerrar la sesión de Firebase (el teléfono seguiría con acceso) |
| 10 | Login | "Cargando" mientras Firebase revisa la contraseña. Usuario o contraseña incorrectos: el mismo mensaje de siempre | — |

## Acción de la usuaria en la consola (una sola vez)
Firebase → **Authentication** → Comenzar → **Correo electrónico/contraseña** → Habilitar.

## Archivos (si se aprueba tal cual)
- Gradle: `gradle/libs.versions.toml`, `app/build.gradle.kts` (`firebase-auth`).
- `modelo/AppModule.kt`, `modelo/auth/AuthRepository.kt`, `modelo/usuario/Usuario.kt`, `UsuarioRepository.kt`, `ValidacionUsuario.kt`; se borra `modelo/comun/Contrasena.kt`.
- `vistamodelo/auth/LoginViewModel.kt`, `vistamodelo/usuario/UsuarioFormViewModel.kt`, `vistamodelo/menu/MenuViewModel.kt`, `vistamodelo/cliente/PerfilClienteViewModel.kt` (cerrar sesión).
- `firestore.rules`, `CLAUDE.md` (decisiones 3 y 8, plan), `tareas/manual-de-pruebas-ligero.md`, `tareas/estados.md`.
- **Agregados al ejecutarla:** `modelo/comun/LecturaFirestore.kt` y los 12 repositorios con escucha (`escuchasAbiertas`, para quitarlas al cerrar sesión sin errores); `vistamodelo/visita/ReasignarVisitaViewModel.kt`, `vistamodelo/calificacion/CalificarVisitaViewModel.kt` y `HistorialJardineroViewModel.kt` (esperan a los jardineros, que ya no se cargan en el Login); `tareas/92-cuentas-ejemplo.js` (cómo se crearon las cuentas de ejemplo). Los Fragments de Menú y Perfil no cambiaron: `cerrarSesion()` sigue igual.

## Criterio de terminado
- Compila; sin `Long` ni `Double`; Firebase solo en `modelo/`; sin XML tocados.
- Sin `contrasenaHash` ni `sal` en Firestore.
- En el emulador: entrar con cada rol; contraseña mala; crear un usuario y entrar con él; cerrar sesión y entrar con otro; los datos siguen al cerrar la app.
- Con las reglas publicadas: sin sesión no se lee nada desde fuera; con la cuenta de un usuario que no es Administrador no se crean usuarios.
- Se reporta en `tareas/estados.md`.
