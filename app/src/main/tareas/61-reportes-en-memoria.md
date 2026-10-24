# Tarea 61: Módulo 13, Reportes en memoria

## Objetivo
Fase 3. Reportes consolidados de la operación por periodo: jardines atendidos, visitas realizadas, ingresos, insumos consumidos, jardineros activos y servicios pendientes. No genera datos propios: consulta registros de visita, visitas, pagos e inventario. Patrón de las tareas 51 a 60.

Decisiones de la usuaria (23/10/2026):
- **Periodos de calendario:** Hoy, Esta semana (lunes a domingo), Este mes y Este año. Al abrir se elige "Este mes".
- **Visitas realizadas:** registros de visita con fecha en el periodo.
- **Jardines atendidos:** jardines distintos de esos registros.
- **Jardineros activos:** jardineros distintos de esos registros.
- **Ingresos:** suma de los cargos pagados con fecha de pago en el periodo.
- **Insumos consumidos:** número de insumos distintos con algún consumo (registro de visitas) en el periodo, sin lista de detalle.
- **Servicios pendientes:** visitas que siguen Programadas con fecha en el periodo, incluidas las atrasadas de ese periodo.

Decisiones de esta tarea (recomendación, cambiables):
- **Rango visible:** debajo del periodo se muestra "Del ... al ..." con las fechas del periodo.
- **`ReporteRepository`** (el `GestorReportes` del UML): no guarda nada; combina los `Flow` de los otros repositorios. En la versión 2 serán consultas de Room y solo cambia `AppModule`.
- Las ventas de pedidos (tipo Venta) no cuentan como insumos consumidos: son plantas vendidas, no usadas en visitas.

## Archivos a crear
- java/.../domain/Reporte.kt (`PeriodoReporte`, `Reporte`, `calcularReporte`)
- java/.../data/repository/ReporteRepository.kt, InMemoryReporteRepository.kt
- java/.../ui/reporte/ReporteTexto.kt (texto de los periodos)
- tareas/61-reportes-en-memoria.md

## Archivos a modificar
- java/.../ui/AppModule.kt
- java/.../ui/reporte/ReporteViewModel.kt, ReporteFragment.kt
- res/layout/fragment_reporte.xml
- res/values/strings.xml
- CLAUDE.md, tareas/estados.md

## Requisitos

### Dominio
- `PeriodoReporte` (`HOY`, `SEMANA`, `MES`, `ANIO`) con `rango(hoy)`: primer y último día del periodo de calendario.
- `Reporte(jardinesAtendidos, visitasRealizadas, ingresosCentavos, insumosConsumidos, jardinerosActivos, serviciosPendientes)`.
- `calcularReporte(inicio, fin, registros, visitas, pagos, movimientos)` con las definiciones de arriba.

### Repositorio
- `ReporteRepository.observarReporte(periodo)`: `Flow<Reporte>` que se actualiza solo con cada registro, pago, consumo o visita.
- `AppModule`: una sola instancia.

### Pantalla (`ReporteFragment`)
- Estados `Loading`, `Success` y `Error`.
- Menú de periodo (las opciones las pone el Fragment); al cambiarlo se recalcula.
- Texto con el rango del periodo y las seis tarjetas enlazadas; ingresos con `Dinero.formatear`.

## Restricciones
- Sin detalle por indicador ni gráficas. Sin exportar.
- Sin usuarios (fase 4): "Jardineros activos" cuenta los jardineros de ejemplo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos.
- En el emulador, "Este mes" con los datos de ejemplo: 1 visita realizada, 1 jardín y 1 jardinero (la de Ana Torres, si fue en este mes); los ingresos suman las mensualidades y la compra pagadas este mes; insumos consumidos 0; servicios pendientes cuenta las visitas programadas del mes. Al registrar la visita atrasada con un insumo: visitas, jardines, jardineros e insumos suben y los pendientes bajan. Registrar un pago sube los ingresos. "Hoy" y "Este año" cambian el rango y los números.
