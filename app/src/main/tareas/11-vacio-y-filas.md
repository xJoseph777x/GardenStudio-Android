# Tarea 11: Estado vacío y filas Material3 (Clientes y Jardines)

## Objetivo
Pulir lo visual de las listas de Clientes y Jardines. Se reemplaza `android.R.layout.simple_list_item_2` por filas propias con estilo Material3. Se agrega un mensaje de estado vacío enlazado por DataBinding con `hasEmpty`. Requiere que las tareas 09 y 10 estén terminadas.

## Archivos a crear
- app/src/main/res/layout/item_cliente.xml
- app/src/main/res/layout/item_jardin.xml

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/cliente/ClienteFragment.kt
- app/src/main/java/com/example/triplejardines7/ui/jardin/JardinViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/jardin/JardinFragment.kt
- app/src/main/res/layout/fragment_cliente.xml
- app/src/main/res/layout/fragment_jardin.xml
- app/src/main/res/values/strings.xml (solo agregar strings nuevos)
- app/src/main/CLAUDE.md (solo actualizar riesgos y estado)

## Archivos que NO se tocan
- Módulo 1 (Login), Dashboard (ViewModel, Fragment y layout), AppModule.kt, repositorios, domain/, nav_graph.xml, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml.

## Requisitos

### res/layout/item_cliente.xml
- Layout simple (sin `<layout>` ni `<data>`): la fila se rellena desde el adaptador, igual que hoy.
- Raíz `com.google.android.material.card.MaterialCardView` con `style="@style/Widget.Material3.CardView.Filled"`, `layout_width="match_parent"`, `layout_marginBottom="8dp"`, `android:clickable="true"` y `android:focusable="true"` (efecto de pulsación).
- Dentro, un `LinearLayout` vertical con padding 16dp y dos `TextView`:
  - `tvNombre` con `TextAppearance.Material3.TitleMedium` y `?attr/colorOnSurface`.
  - `tvTelefono` con `TextAppearance.Material3.BodyMedium` y `?attr/colorOnSurfaceVariant`.
- Valores de ejemplo solo con `tools:text`. Sin textos fijos.

### res/layout/item_jardin.xml
- Igual que `item_cliente.xml`, pero **sin** `clickable` ni `focusable` (la fila de jardín no navega).
- IDs: `tvNombre` y `tvDireccion`.

### ViewModels (Clientes y Jardines)
- Agregar `val hasEmpty: LiveData<Boolean> = _state.map { it is XUiState.Success && it.<lista>.isEmpty() }` (`clientes` en Clientes, `jardines` en Jardines), con el mismo estilo que `isLoading` y `hasError`.
- No cambiar `_state`, `state`, `isLoading`, `hasError`, `navigationEvent` ni el manejo de `Failure`.
- Sin imports de android.*.

### fragment_cliente.xml y fragment_jardin.xml
- Agregar `tvVacio` (id `tvVacio`), debajo de `tvError` y antes del `RecyclerView`, con `TextAppearance.Material3.BodyMedium`, `?attr/colorOnSurfaceVariant`, `layout_marginTop="16dp"` y `android:visibility="@{viewModel.hasEmpty ? View.VISIBLE : View.GONE}"`.
- Texto fijo en el XML: `@string/cliente_vacio` en Clientes y `@string/jardin_vacio` en Jardines. Dejar `tools:visibility="visible"`.
- En el `RecyclerView`, reemplazar `tools:listitem="@android:layout/simple_list_item_2"` por `tools:listitem="@layout/item_cliente"` (o `@layout/item_jardin`).

### ClienteFragment.kt y JardinFragment.kt
- En `onCreateViewHolder`, inflar `R.layout.item_cliente` / `R.layout.item_jardin` en lugar de `android.R.layout.simple_list_item_2`.
- En el ViewHolder, buscar los ids nuevos (`tvNombre`, `tvTelefono` / `tvDireccion`) con `findViewById`, en lugar de `android.R.id.text1` y `android.R.id.text2`.
- Mantener el `onClick` del adaptador de Clientes, el `navigationEvent`, la `Factory` y todo lo demás sin cambios.
- Sin lógica de negocio en el Fragment.

### res/values/strings.xml
- Agregar: `cliente_vacio` ("Aún no hay clientes") y `jardin_vacio` ("Este cliente aún no tiene jardines"). No modificar existentes.

### CLAUDE.md
- Quitar el riesgo "Clientes y Jardines usan `android.R.layout.simple_list_item_2`...".
- Actualizar el estado de los módulos 3 y 4 (filas Material3 y estado vacío).

## Restricciones
- Solo crear los dos archivos listados.
- No usar `<layout>` / DataBinding en las filas: los datos se asignan desde el adaptador. Enlazar las filas a DataBinding queda para la etapa lógica.
- No crear BindingAdapter ni agregar librerías. `MaterialCardView` viene en Material 1.10.0.
- No tocar el Módulo 1 ni Dashboard. Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores (`./gradlew :app:assembleDebug`).
- `grep simple_list_item_2` y `grep "android.R.id"` ya no encuentran nada en `app/src/main`.
- El cliente 3 (Ana Gómez) muestra "Este cliente aún no tiene jardines"; los clientes 1 y 2 muestran sus jardines en tarjetas.
- Los dos ViewModels no importan nada de android.*, y ningún Fragment cambia la visibilidad de `tvVacio`.
- Al terminar, lista archivos creados, modificados y eliminados, y las desviaciones.
