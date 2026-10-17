# Tarea: Diseño de vista del Dashboard (solo XML)

## Objetivo
Crear el layout de la pantalla principal del vendedor con DataBinding. Solo se diseña la vista; no se crean clases Kotlin.

## Archivo a crear
- app/src/main/res/layout/fragment_dashboard.xml

## Requisitos
- Envuelto en `<layout>` con bloque `<data>` que declara:
  `<variable name="viewModel" type="com.example.triplejardines7.ui.dashboard.DashboardViewModel" />`
- Contenido dentro de un `NestedScrollView` con `LinearLayout` vertical, padding 24dp, fondo `?attr/colorSurface`.
- Título con `@string/dashboard_titulo`.
- Tres tarjetas `MaterialCardView` tocables (`clickable` y `focusable` en true):
    - `cardVisitas`: etiqueta `@string/dashboard_visitas_hoy`, valor enlazado a `@{String.valueOf(viewModel.visitasHoy)}` en `tvVisitasValor`.
    - `cardPagos`: etiqueta `@string/dashboard_pagos_vencidos`, valor enlazado a `@{String.valueOf(viewModel.pagosVencidos)}` en `tvPagosValor`.
    - `cardInventario`: etiqueta `@string/dashboard_insumos_bajos`, valor enlazado a `@{String.valueOf(viewModel.insumosBajos)}` en `tvInventarioValor`.
- `ProgressBar` con id `progressDashboard` y `android:visibility="@{viewModel.isLoading ? View.VISIBLE : View.GONE}"`.
- Estilos `Widget.Material3.*`. Sin colores ni textos fijos en el XML.

## Restricciones
- Crear solo el archivo indicado.
- No tocar strings.xml ni ningún archivo Kotlin.
- Si falta un string o propiedad, repórtalo en lugar de inventarlo.

## Criterio de terminado
- Compila (assembleDebug) cuando existan `DashboardViewModel` y los strings.
- Todos los IDs listados existen.
- Al terminar, lista los IDs y las variables enlazadas.