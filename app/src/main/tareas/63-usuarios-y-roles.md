# Tarea 63: Fase 4, usuarios y roles (módulo 1)

## Objetivo
Fase 4 completa en una sola tarea (decisión de la usuaria). Usuarios en memoria con contraseña con hash y sal, Login real, sesión, menú por rol, perfil del cliente con su cuenta ligada, los jardineros pasan a ser usuarios y el usuario queda en los movimientos de inventario y en las calificaciones. Se borra `TemporaryAuthRepository` e `InMemoryJardineroRepository`.

Decisión de la usuaria (23/10/2026): **una sola tarea**.

Decisiones por recomendación (la usuaria no eligió; cambiables):
- **Tarjetas por rol** (según la referencia, sección 1.3):
  - Administrador: todas, menos "Perfil del cliente", más "Usuarios".
  - Jardinero: Agenda (solo sus visitas), Registro de visitas (solo las suyas), Inventario y Catálogo.
  - Vendedor: Resumen del día, Clientes, Catálogo, Pedidos, Pagos y Contratos.
  - Cliente: Perfil del cliente, Catálogo y Portafolio.
- **Pantalla de inicio:** Administrador, Jardinero y Vendedor entran al menú principal; el Cliente entra a su perfil. Todos tienen "Cerrar sesión".
- **Usuarios:** pantalla "Usuarios" (lista y alta) solo para el Administrador. Pantallas nuevas, sin maqueta.

Decisiones de esta tarea (recomendación, cambiables):
- **Usuario** = `Persona` (nombres y dirección opcional) + nombre de usuario, hash y sal de la contraseña, rol, `clienteId` (solo rol Cliente, cuenta ligada) y zona (solo Jardinero).
- **Contraseña:** SHA-256 de la sal + la contraseña (`MessageDigest`), sal aleatoria de 16 bytes (`SecureRandom`) por usuario; mínimo 6 caracteres. Nunca se guarda en texto plano.
- **Nombre de usuario:** de 3 a 20 letras minúsculas, números, punto o guion bajo, sin repetir. Al entrar no importan las mayúsculas.
- **Jardineros:** los 4 de ejemplo pasan a ser usuarios con rol Jardinero y conservan los ids 1 a 4 (las visitas de ejemplo los usan). `JardineroRepository` se implementa sobre los usuarios (`UsuarioJardineroRepository`).
- **Usuarios de ejemplo** (`DATOS-EJEMPLO`):
  - Jardineros `carlos`, `ana`, `luis` y `sofia`, con contraseña `CONTRASEÑA_EJEMPLO`.
  - `admin` / `CONTRASEÑA_EJEMPLO`.
  - `vendedor` / `CONTRASEÑA_EJEMPLO`.
  - Cliente `maria` / `CONTRASEÑA_EJEMPLO`, ligada a María López.
- **Usuario en los registros:** los movimientos de inventario y las calificaciones guardan el id del usuario con sesión. El historial de inventario muestra su nombre ("Sin usuario" en los de ejemplo).
- **Perfil del cliente:** datos del cliente ligado y accesos. Mi jardín → "Mi jardín" con su `clienteId`. Mis pedidos → Pedidos solo de ese cliente. Estado de cuenta → su estado de cuenta. Historial de servicios → sus jardines (cada detalle tiene el historial de mantenimiento). Calificar → "Visitas por calificar" solo de sus jardines. Catálogo → Catálogo. "Editar datos" se oculta (la edición sigue pendiente).
- **Destacar en el portafolio:** solo el Administrador ve el botón.
- **Sin sesión** (la app se reabrió en una pantalla interna): el menú y el perfil regresan al Login.

## Archivos a crear
- java/.../domain/Usuario.kt (`Rol`, `Usuario`, `NombreUsuarioRepetidoException`, `CredencialesInvalidasException`)
- java/.../domain/Contrasena.kt
- java/.../domain/ValidacionUsuario.kt (`CampoUsuario`, `DatosUsuario`)
- java/.../data/repository/UsuarioRepository.kt, InMemoryUsuarioRepository.kt
- java/.../data/repository/UsuarioJardineroRepository.kt
- java/.../data/repository/InMemoryAuthRepository.kt
- java/.../ui/usuario/UsuarioViewModel.kt, UsuarioFragment.kt, UsuarioFormViewModel.kt, UsuarioFormFragment.kt, RolTexto.kt
- res/layout/fragment_usuario.xml, item_usuario.xml, fragment_usuario_form.xml
- tareas/63-usuarios-y-roles.md

## Archivos a eliminar
- java/.../data/repository/TemporaryAuthRepository.kt
- java/.../data/repository/InMemoryJardineroRepository.kt

## Archivos a modificar
- java/.../domain/Calificacion.kt (`usuarioId`)
- java/.../data/repository/AuthRepository.kt (sesión), JardineroRepository.kt (solo el comentario)
- java/.../data/repository/InMemoryInsumoRepository.kt, InMemoryCalificacionRepository.kt (usuario con sesión)
- java/.../ui/AppModule.kt
- Módulo 1: java/.../ui/auth/LoginViewModel.kt, LoginFragment.kt; res/layout/fragment_login.xml
- Menú: java/.../ui/menu/MenuViewModel.kt, MenuFragment.kt; res/layout/fragment_menu.xml
- Módulo 3: java/.../ui/cliente/PerfilClienteViewModel.kt, PerfilClienteFragment.kt; res/layout/fragment_perfil_cliente.xml
- Módulo 6: java/.../ui/insumo/HistorialInsumoViewModel.kt, HistorialInsumoFragment.kt
- Módulo 7: java/.../ui/visita/VisitaViewModel.kt, VisitaFragment.kt (solo las visitas del jardinero con sesión)
- Módulo 9: java/.../ui/pedido/PedidoViewModel.kt, PedidoFragment.kt (argumento `clienteId`); res/layout/fragment_pedido.xml (título "Mis pedidos" y sin "Nuevo pedido" para el cliente)
- Módulo 11: java/.../ui/calificacion/PorCalificarViewModel.kt, PorCalificarFragment.kt (argumento `clienteId`)
- Módulo 12: java/.../ui/portafolio/PortafolioViewModel.kt, PortafolioFragment.kt (destacar solo Administrador)
- res/navigation/nav_graph.xml
- res/values/strings.xml
- CLAUDE.md, tareas/estados.md

## Requisitos
- Login: usuario y contraseña obligatorios; credenciales inválidas con su mensaje; según el rol, al menú o al perfil.
- Menú: saludo con nombre y rol; solo las tarjetas del rol; "Usuarios" para el Administrador; "Cerrar sesión" regresa al Login y borra la pila.
- Usuarios: lista (nombre, usuario, rol y zona o cliente) y alta con validaciones por campo (nombre, apellido paterno, usuario, contraseña, rol, zona si es Jardinero, cliente si es Cliente); usuario repetido y cliente que ya tiene cuenta con su mensaje.
- Jardinero en la Agenda y en "Visitas por registrar": solo sus visitas.
- Los ViewModels leen la sesión del `AuthRepository`; ninguno usa `Context`.

## Restricciones
- Permisos dentro de cada pantalla (por ejemplo, que el Jardinero no programe visitas o que el Cliente no registre pagos) quedan pendientes; solo se filtran el menú, la Agenda del jardinero y el botón de destacar.
- Sin editar ni desactivar usuarios. Sin recuperar contraseña ("¿Olvidaste tu contraseña?" sigue sin acción).
- La sesión vive en memoria: al cerrar la app se pierde (como todos los datos de la v1).
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos.
- En el emulador:
  1. Con una contraseña incorrecta sale "credenciales inválidas".
  2. `admin` ve todas las tarjetas y "Usuarios".
  3. `luis` ve 4 tarjetas. En la Agenda solo ve sus 2 visitas del Jardín Sur (ayer y dentro de 2 días); en "Registro de visitas", solo la de ayer.
  4. `vendedor` ve sus 6 tarjetas.
  5. `maria` entra a "Mi perfil" con sus datos; "Mis pedidos" muestra solo los suyos.
  6. Una entrada de inventario hecha por `admin` muestra su nombre en el historial.
  7. Un usuario nuevo creado por `admin` puede entrar.
  8. "Cerrar sesión" regresa al Login; Atrás no regresa al menú.
