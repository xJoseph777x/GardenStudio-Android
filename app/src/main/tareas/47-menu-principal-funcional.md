# Tarea 47: Menú principal funcional

## Objetivo
Primer paso de la lógica v1 (Fase 0, tarea 46). Después del Login se abre el **menú principal** (`MainMenu` de la referencia) y cada tarjeta navega a su módulo. Se borran los accesos temporales que el menú reemplaza. Todavía no hay usuario ni rol: se ven todas las tarjetas.

## Archivos a modificar
- res/navigation/nav_graph.xml
- res/layout/fragment_menu.xml
- res/layout/fragment_dashboard.xml
- res/layout/fragment_visita.xml
- res/layout/fragment_pago.xml
- res/values/strings.xml
- java/.../ui/menu/MenuViewModel.kt
- java/.../ui/menu/MenuFragment.kt
- java/.../ui/auth/LoginFragment.kt
- java/.../ui/dashboard/DashboardFragment.kt
- java/.../ui/visita/VisitaFragment.kt
- java/.../ui/pago/PagoFragment.kt
- CLAUDE.md (pendientes de borrado y estado)
- tareas/estados.md

## Archivos a crear
- tareas/47-menu-principal-funcional.md

## Requisitos

### Navegación
- `action_login_to_dashboard` se cambia por `action_login_to_menu` (destino `menuFragment`, `popUpTo` del Login inclusivo: Atrás desde el menú cierra la app).
- `menuFragment` tiene una acción `action_menu_to_X` por tarjeta: Dashboard, Clientes, Catálogo, Inventario, Agenda, Registro de visitas, Pedidos, Pagos, Contratos, Ranking, Portafolio, Reportes y Perfil del cliente.
- Jardines no tiene tarjeta: se abre desde un cliente (necesita su `clienteId`).

### Menú
- Tarjetas nuevas: **Resumen del día** (Dashboard, módulo 2), a todo lo ancho arriba de la cuadrícula, y **Perfil del cliente**, en el hueco que quedaba junto a Reportes. Strings `menu_dashboard` y `menu_perfil_cliente`.
- Cada tarjeta: `android:onClick="@{() -> viewModel.navegarModulo(MenuDestino.X)}"`.
- `MenuViewModel`: `enum class MenuDestino` (en el mismo archivo) y `navegarModulo(destino)`, que publica un `Event<MenuDestino>`. Sin imports de Android ni navegación.
- `MenuFragment` observa el evento y navega con la acción de cada destino.

### Accesos temporales que se borran (tienen reemplazo en el menú)
- Los 11 del Dashboard: Clientes, Catálogo, Inventario, Agenda, Pedidos, Pagos, Ranking, Portafolio, Reportes, Menú y Perfil del cliente (acción, botón, string y listener).
- Agenda a Registro de visita (`btnDevRegistrarVisita`): lo reemplaza la tarjeta Registro de visitas.
- Pagos a Contratos (`btnDevContratos`): lo reemplaza la tarjeta Contratos.
- Se tachan en "Pendientes de borrado" de `CLAUDE.md`.

### Accesos temporales que se quedan
- Los de altas, detalles, historial, estado de cuenta, calificar, reasignar y vista del cliente. Necesitan datos (un id de la fila) o un botón definitivo, y se borran al conectar su módulo.

## Restricciones
- No cambiar el Login (solo el destino de su navegación).
- No agregar filtro por rol (fase 4).
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos.
- Login → Menú principal; cada tarjeta abre su pantalla y Atrás regresa al menú.
- `grep "TEMPORAL-DISEÑO"` ya no encuentra nada en `DashboardFragment` ni en `fragment_dashboard.xml`.
