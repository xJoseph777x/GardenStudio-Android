# Tarea 83: Resumen del día en blanco (rama `ligero`)

## Falla
Con `admin`, el Resumen del día mostraba solo el título: ni tarjetas, ni indicador de carga, y sin errores en el log. Encontrada en la prueba del manual (punto D1 a D8). Reproducida en el emulador.

## Causa
`DashboardViewModel` guardaba el estado a mano (`estado.value = CON_DATOS`) dentro del cálculo del resumen. El cálculo arranca cuando el DataBinding se suscribe a `visitasHoy` (y los demás números), pero `hasResumen`, que muestra las tarjetas, ya se había leído antes con `false`. El DataBinding ignora los cambios que llegan mientras se está suscribiendo a otro dato, así que las tarjetas quedaban ocultas para siempre. El indicador de carga también se ocultaba porque se leía después, con el estado ya en `CON_DATOS`.

## Cambio
`vistamodelo/dashboard/DashboardViewModel.kt`: el estado se deriva del resumen (`resumen.map { CON_DATOS }`) en vez de asignarse. Así `hasResumen` recibe el valor en su propia suscripción. Se declara `resumen` antes que `estado`. Sin cambios de XML ni de comportamiento.

## Criterio de terminado
- Compila y el Resumen del día muestra los seis números y el detalle de actividades pendientes.
- Valores iniciales con los datos de ejemplo: Visitas de hoy 1, Jardines pendientes 1, Insumos bajos 3, Servicios próximos 3, Actividades pendientes 2 (`Pedidos por despachar: 2 · Por calificar: 0`).
