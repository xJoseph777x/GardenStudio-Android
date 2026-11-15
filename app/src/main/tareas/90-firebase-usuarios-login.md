# Tarea 90: Firebase en Usuarios y Login (rama `ligero`)

## Objetivo
Quinta fase de la persistencia: los usuarios se guardan en Cloud Firestore con el patrón de las tareas 86 a 89. El Login espera a que lleguen los usuarios antes de dejar entrar. La sesión sigue en memoria (decisión 8 de la tarea 86). Las pantallas, los XML y las reglas de negocio no cambian.

## Qué cambia
| Repositorio | Colección | Datos de ejemplo (una sola vez) |
|---|---|---|
| `UsuarioRepository` | `usuarios` | 7 usuarios (ids 1 a 7): los 4 jardineros, `admin`, `vendedor` y `maria` (ligada al cliente 1) |

- **Contraseñas:** se guardan solo el hash (SHA-256 de sal + contraseña) y la sal de cada usuario, como en memoria. La contraseña nunca llega a Firestore.
- **Datos de `Persona`:** igual que el cliente (nombres, CURP, RFC, fecha de nacimiento y sexo como texto, correos y teléfonos como listas internas), más nombre de usuario, hash, sal, rol (texto), `clienteId` y zona.
- **Id nuevo** = mayor + 1. El nombre de usuario repetido y el cliente con cuenta se revisan con la lista ya cargada, como hasta ahora.
- **Jardineros:** siguen saliendo de los usuarios con rol Jardinero; se arman cada vez que llega la lista.

**ViewModels:**
- `LoginViewModel`: `isLoading` empieza en `true` y pasa a `false` cuando llegan los usuarios (o si Firestore no deja leerlos). Mientras carga, el XML ya desactiva el botón "Entrar" y muestra el indicador. Si se pulsa antes de que lleguen, no hace nada.
- `UsuarioViewModel` (lista): el estado empieza en `CARGANDO` y pasa a `ERROR` si Firestore no deja leer. Espera también a los clientes.

## Por qué no se tocan las demás pantallas
Todas se abren después del Login, que ya esperó a los usuarios; el repositorio es único y sigue escuchando su colección. Si la app se cierra, la sesión se pierde y se vuelve al Login.

## Qué no se hace
- La sesión no se guarda (decisión 8).
- `UsuarioFormViewModel` no se toca: se abre desde la lista de usuarios, que ya cargó.
- Las reglas de seguridad siguen en modo de prueba hasta la tarea 91. Con ellas abiertas cualquiera con la clave del proyecto podría leer los hash y las sales; se cierran en la tarea 91.
- Sin cambios de XML ni de Fragments.

## Archivos a modificar
- `modelo/usuario/UsuarioRepository.kt`, `modelo/auth/AuthRepository.kt` (solo el comentario de la sesión)
- `vistamodelo/auth/LoginViewModel.kt`, `vistamodelo/usuario/UsuarioViewModel.kt`
- `CLAUDE.md` (plan: tarea 90 hecha), `tareas/estados.md`

## Criterio de terminado
- Compila; sin `Long` ni `Double`; Firebase solo en `modelo/`; sin XML tocados.
- Firestore: `usuarios` con los 7 usuarios de ejemplo, con hash y sal, sin contraseñas.
- En el emulador: entrar con `admin`, `carlos` y `maria` (cada rol a su pantalla de inicio); contraseña mala da el error; crear un usuario nuevo, salir y entrar con él; después de cerrar la app el usuario nuevo sigue entrando. Un jardinero nuevo aparece en el Ranking.
- Se reporta en `tareas/estados.md`.
