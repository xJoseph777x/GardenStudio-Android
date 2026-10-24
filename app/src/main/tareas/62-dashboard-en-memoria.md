# Tarea 62: Módulo 2, Dashboard en memoria

## Objetivo
Fase 3 (última tarea). El Dashboard ("Resumen del día") muestra en tiempo real el estado de la empresa con datos reales y un acceso directo desde cada tarjeta a su módulo (mejora aprobada de la referencia). Se borra `TemporaryDashboardRepository`. Patrón de las tareas 51 a 61.

Decisiones de la usuaria (23/10/2026):
- **Jardines pendientes:** jardines distintos con al menos una visita programada atrasada (fecha anterior a hoy, sin registrar). Abre "Visitas por registrar".
- **Servicios próximos:** visitas programadas de mañana a dentro de 7 días. Abre la Agenda.
- **Actividades pendientes:** pedidos en estado Pendiente (por despachar) más visitas realizadas sin calificar. La tarjeta dice cuántos de cada uno. Abre Pedidos.
- **Pagos vencidos:** abre la lista de pagos.

Decisiones de esta tarea (recomendación, cambiables):
- **Visitas de hoy:** visitas programadas con fecha de hoy (las que faltan por hacer hoy). Abre la Agenda.
- **Pagos vencidos:** número de cargos con estado Vencido (fecha límite pasada y sin pagar).
- **Insumos bajos:** insumos con existencia menor que su mínimo (`stockBajo`). Abre el Inventario.
- **`DashboardRepository`** (el `GestorDashboard` del UML) no guarda datos: combina los `Flow` de los otros repositorios. Su función pasa de `obtenerResumen()` a `observarResumen()` para actualizarse sola.

## Archivos a crear
- java/.../data/repository/InMemoryDashboardRepository.kt
- tareas/62-dashboard-en-memoria.md

## Archivos a eliminar
- java/.../data/repository/TemporaryDashboardRepository.kt

## Archivos a modificar
- java/.../domain/ResumenDia.kt (seis indicadores y `calcularResumenDia`)
- java/.../data/repository/DashboardRepository.kt (`observarResumen()`)
- java/.../ui/AppModule.kt
- java/.../ui/dashboard/DashboardViewModel.kt, DashboardFragment.kt
- res/layout/fragment_dashboard.xml
- res/navigation/nav_graph.xml (acciones del Dashboard a Agenda, Pagos, Inventario y Pedidos)
- res/values/strings.xml
- CLAUDE.md, tareas/estados.md

## Requisitos

### Dominio
- `ResumenDia(visitasHoy, jardinesPendientes, pagosVencidos, insumosBajos, serviciosProximos, pedidosPendientes, visitasPorCalificar)`.
- `calcularResumenDia(hoy, visitas, pagos, insumos, pedidos, calificaciones)` con las definiciones de arriba.

### Repositorio
- `DashboardRepository.observarResumen()`: `Flow<ResumenDia>`.
- `InMemoryDashboardRepository`: combina visitas, pagos, insumos, pedidos y calificaciones. Una sola instancia en `AppModule`; se borra `TemporaryDashboardRepository`.

### Pantalla
- Estados `Loading`, `Success` y `Error`; se actualiza sola (`Flow` con `.catch`).
- Los seis valores enlazados; "Actividades pendientes" con el total y el detalle "n pedidos por despachar · m visitas por calificar".
- Clic en cada tarjeta (`@{() -> viewModel.onX()}`) → `Event` → el Fragment navega: Visitas de hoy y Servicios próximos → Agenda; Jardines pendientes → Agenda con `soloPorRegistrar = true`; Pagos vencidos → Pagos; Insumos bajos → Inventario; Actividades pendientes → Pedidos.
- Los indicadores se ocultan mientras carga o si hay error.

## Restricciones
- Sin filtros ni periodos (es el resumen de hoy). Sin usuarios (fase 4): todos ven lo mismo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos.
- En el emulador, con los datos de ejemplo: visitas de hoy 1, jardines pendientes 1 (Jardín Sur), pagos vencidos según los cargos de ejemplo, insumos bajos según el inventario de ejemplo, servicios próximos 3, actividades pendientes = pedidos pendientes + 0 por calificar. Registrar la visita atrasada: jardines pendientes 0 y, si se omite la calificación, actividades sube 1. Cada tarjeta abre su módulo.
