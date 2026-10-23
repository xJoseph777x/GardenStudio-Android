# Estados de verificación

## Tarea 44: Perfil del cliente (maqueta visual)

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| `PerfilClienteViewModel : ViewModel()`, sin constructor, propiedades ni funciones, sin `android.*` | OK | `ui/cliente/PerfilClienteViewModel.kt:1-6` |
| `PerfilClienteFragment` con `inflate`, `viewModel`, `lifecycleOwner`, `by viewModels()` y `_binding = null` | OK | `ui/cliente/PerfilClienteFragment.kt:16-36` |
| Sin listeners ni lógica | OK | `ui/cliente/PerfilClienteFragment.kt:1-37` |
| `<layout>` con `<data>` y `viewModel` de tipo `PerfilClienteViewModel`; raíz `NestedScrollView` con `tools:context` | OK | `res/layout/fragment_perfil_cliente.xml:5-17` |
| `cardDatos` con `tvNombre`, `tvCorreo`, `tvTelefono` y `tvDireccion` (`tools:text`) y comentario | OK | `res/layout/fragment_perfil_cliente.xml:33-81` |
| `btnEditarPerfil` (`TextButton`, alineado a la derecha) sin listener | OK | `res/layout/fragment_perfil_cliente.xml:84-91` |
| Sección Mis servicios con comentario de navegación | OK | `res/layout/fragment_perfil_cliente.xml:93-103` |
| Seis tarjetas `Outlined` en orden: Mi jardín, Mis pedidos, Estado de cuenta, Historial, Calificar y Catálogo, cada una con título y descripción | OK | `res/layout/fragment_perfil_cliente.xml:105-312`; `grep CardView.Outlined`: 6 |
| `btnCerrarSesion` (`OutlinedButton`) sin listener | OK | `res/layout/fragment_perfil_cliente.xml:314-321` |
| Layout nuevo sin textos fijos ni `@{...}` | OK | `grep` de `@{`, `android:text="` y `android:hint="` sin `@`: sin resultados |
| `btnDevPerfilCliente` justo después de `btnDevMenu`, con comentario TEMPORAL-DISEÑO | OK | `res/layout/fragment_dashboard.xml:356-364` |
| Listener temporal en `DashboardFragment` | OK | `ui/dashboard/DashboardFragment.kt:87-90` |
| Acción `action_dev_dashboard_to_perfil_cliente` y destino `perfilClienteFragment` | OK | `res/navigation/nav_graph.xml:77-80`, `res/navigation/nav_graph.xml:398-402` |
| Strings nuevos sin modificar existentes | OK | `res/values/strings.xml` (bloque `perfil_cliente_*` y `dev_btn_perfil_cliente`) |
| `grep TEMPORAL-DISEÑO` (sin `.md`): de 120 a 124 marcas | OK | `DashboardFragment.kt`, `fragment_dashboard.xml`, `nav_graph.xml`, `strings.xml` |
| `CLAUDE.md`: pendiente de borrado, fila del módulo 3 (solo esa fila) y decisión "Roles y menú" | OK | `CLAUDE.md:98`, `CLAUDE.md:106`, `CLAUDE.md:125` |
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug`: BUILD SUCCESSFUL, sin warnings |

### Archivos creados
- `app/src/main/java/com/example/triplejardines7/ui/cliente/PerfilClienteViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/cliente/PerfilClienteFragment.kt`
- `app/src/main/res/layout/fragment_perfil_cliente.xml`
- `app/src/main/tareas/44-perfil-cliente-maqueta.md`

### Archivos modificados
- `app/src/main/res/layout/fragment_dashboard.xml`
- `app/src/main/java/com/example/triplejardines7/ui/dashboard/DashboardFragment.kt`
- `app/src/main/res/navigation/nav_graph.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/CLAUDE.md`
- `app/src/main/tareas/estados.md`

### Archivos eliminados
- Ninguno.

### Desviaciones / notas
- **Accesos según la referencia:** las seis tarjetas salen del rol Cliente ("catálogo, pedidos, historial, calificaciones, portafolio propio") más el estado de cuenta (módulo 3). En la etapa lógica cada una abre su pantalla filtrada por el cliente con sesión.
- **Historial de servicios sin pantalla propia:** hoy no hay una lista de visitas del cliente; puede resolverse con el historial de mantenimiento de cada jardín (tarea 38) o con una pantalla nueva.
- **Editar datos y Cerrar sesión solo visuales:** la edición puede reutilizar el alta de cliente (tarea 13); cerrar sesión depende del módulo 1.
- **Layout generado con un script:** las seis tarjetas se generaron con la misma plantilla para que sean idénticas.
- **Pendiente de revisión manual:** en el dispositivo los datos salen sin valor.
- No se hizo commit al terminar la tarea; se incluyó en el commit de cierre de la etapa de diseño v1.
