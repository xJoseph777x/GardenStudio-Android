# Tarea 93: Crear cuenta desde el Login (rama `ligero`)

> **Estado: HECHA (15/11/2026).** La usuaria pidió que, ya con Firebase Authentication, también se puedan crear usuarios nuevos desde el Login y no solo desde la pantalla de Usuarios. Eligió la recomendación: **quien se registra solo es Cliente**. Jardinero, Vendedor y Administrador los sigue creando el Administrador.

## Objetivo
Un botón "Crear cuenta" en el Login abre una pantalla nueva donde una persona escribe sus datos de cliente y su usuario y contraseña. Al guardar se crean **su cliente nuevo** y **su usuario con rol Cliente ligado a ese cliente**, y entra directo a su perfil. Las reglas de Firestore lo permiten solo así: nadie se registra con otro rol ni se liga a un cliente que ya existe.

## Excepciones a las reglas de la rama
- **Prioridad 2** (mismo comportamiento que la rama base): la base no tiene registro desde el Login. Se anota como tercera excepción en `CLAUDE.md`.
- **XML**: se agrega un botón al final de `fragment_login.xml` y una pantalla nueva `fragment_crear_cuenta.xml` con el mismo estilo que los formularios de Clientes y Usuarios. El resto del Login no cambia.

## Cómo queda
| # | Tema | Decisión |
|---|---|---|
| 1 | Rol | Siempre Cliente (aprobada) |
| 2 | Campos | Nombre, apellido paterno, apellido materno (opcional), teléfono, dirección, usuario y contraseña. Mismas validaciones y mensajes que el alta de cliente y el alta de usuario (se usan `DatosCliente` y `DatosUsuario`) |
| 3 | Usuario repetido | Lo detecta Authentication (el correo `nombre@gardenstudio.app` ya existe): "Ese usuario ya existe" en el campo |
| 4 | Ids | Id del cliente, de su teléfono y del usuario = mayor + 1, igual que siempre. Se leen una vez del servidor después de crear la cuenta, porque todavía no hay repositorios abiertos |
| 5 | Guardado | Cliente y usuario en un solo lote (todo o nada). Si algo falla después de crear la cuenta de Authentication, la cuenta se borra para no dejar el nombre de usuario ocupado |
| 6 | Internet | Hace falta, como en el Login. Sin internet: "No se pudo crear la cuenta. Revisa tu conexión" |
| 7 | Al terminar | Entra con la cuenta nueva: regresa al Login, que lo manda a su perfil por su rol |
| 8 | Dónde va el código | `AuthRepository.crearCuenta()`: antes de tener sesión no se abren los repositorios de datos (sus escuchas fallarían sin sesión) |

## Reglas (`firestore.rules`)
- **Leer `clientes` y `usuarios`:** cualquier cuenta de Authentication, también la que se está registrando (necesita los ids). Antes pedía documento en `usuarios`.
- **Crear `usuarios/<uid>`:** el Administrador, **o** la propia cuenta (`uid` = el suyo) con rol `CLIENTE`, sin zona, con el nombre de usuario de su correo, ligada a un cliente que **no existía** y que se crea en el mismo lote.
- **Crear `clientes/<id>`:** con sesión, **o** una cuenta sin documento en `usuarios` cuyo usuario, creado en el mismo lote, queda ligado a ese cliente.
- **Lo que esto abre (para que la usuaria lo sepa):** con el registro abierto, cualquiera que tenga la app puede crearse una cuenta de Cliente, y con la decisión C de la tarea 92 un Cliente con sesión lee todos los módulos. Leer solo lo suyo pide otra tarea.
- La usuaria publica el archivo en la consola (Firestore Database → Reglas → Publicar).

## Archivos
- **Crear:** `res/layout/fragment_crear_cuenta.xml`, `vista/auth/CrearCuentaFragment.kt`, `vistamodelo/auth/CrearCuentaViewModel.kt`, esta tarea.
- **Modificar:** `res/layout/fragment_login.xml` (botón), `res/navigation/nav_graph.xml` (pantalla y acción), `res/values/strings.xml`, `vista/auth/LoginFragment.kt` (abrir la pantalla), `modelo/auth/AuthRepository.kt` (`crearCuenta`), `modelo/cliente/ClienteRepository.kt` y `modelo/usuario/UsuarioRepository.kt` (sus conversiones a documento y los ids nuevos pasan a funciones que también usa `AuthRepository`), `firestore.rules`, `CLAUDE.md`, `tareas/manual-de-pruebas-ligero.md`, `tareas/estados.md`.

## Criterio de terminado
- Compila; sin `Long` ni `Double`; Firebase solo en `modelo/`.
- En el emulador: crear una cuenta desde el Login y entrar a su perfil; campos vacíos y mal escritos; usuario repetido; sin internet; cerrar sesión y entrar con la cuenta nueva; el cliente nuevo aparece en Clientes del Administrador.
- Con las reglas publicadas, desde fuera: una cuenta nueva no puede registrarse como Administrador, ni ligarse a un cliente que ya existe, ni crear un cliente sin su usuario.
- Se reporta en `tareas/estados.md`.
