# Tarea 21: Registro de visita (maqueta visual)

## Objetivo
Crear la pantalla del Registro de Visitas (módulo 8) como maqueta de la etapa de diseño: es la pantalla que usa el jardinero en campo para registrar una visita agendada. Según la referencia, registra "actividades realizadas, insumos utilizados, observaciones y fotografías antes/después", y la mejora aprobada pide un "checklist configurable por tipo de servicio". Solo diseño: layout listo para DataBinding, filas de ejemplo con `tools:` y sin lógica. Se llega desde la Agenda con un botón temporal. Requiere que la tarea 20 esté terminada.

## Archivos a crear
- app/src/main/java/com/example/triplejardines7/ui/registro/RegistroVisitaViewModel.kt
- app/src/main/java/com/example/triplejardines7/ui/registro/RegistroVisitaFragment.kt
- app/src/main/res/layout/fragment_registro_visita.xml
- app/src/main/res/layout/item_actividad.xml
- app/src/main/res/layout/item_insumo_utilizado.xml

## Archivos a modificar
- app/src/main/java/com/example/triplejardines7/ui/visita/VisitaFragment.kt (solo el listener temporal)
- app/src/main/res/layout/fragment_visita.xml (solo el botón temporal)
- app/src/main/res/navigation/nav_graph.xml (solo el destino nuevo y la acción temporal)
- app/src/main/res/values/strings.xml (solo strings nuevos)
- app/src/main/CLAUDE.md (pendientes de borrado, estado de los módulos, línea "La app cubre los módulos..." y prefijo `cb`)
- app/src/main/tareas/estados.md (reemplazar con la verificación de esta tarea)

## Archivos que NO se tocan
- Módulos 1 a 6, `VisitaViewModel.kt`, `VisitaFormFragment.kt`, `VisitaFormViewModel.kt`, `item_visita.xml`, `fragment_visita_form.xml`, Dashboard, repositorios, `domain/`, `AppModule.kt`, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml, drawables, Proyecto_Jardineria_Referencia.md.

## Requisitos

### res/layout/fragment_registro_visita.xml
- `<layout>` con `<data>` que declara `viewModel` de tipo `com.example.triplejardines7.ui.registro.RegistroVisitaViewModel`.
- Raíz `androidx.core.widget.NestedScrollView` (`fillViewport="true"`, `match_parent`, fondo `?attr/colorSurface`, `tools:context=".ui.registro.RegistroVisitaFragment"`) con un `LinearLayout` vertical y padding 24dp.
- `tvTitulo` con `@string/registro_visita_titulo` y `HeadlineSmall`.
- Resumen de la visita: `MaterialCardView` `cardVisita` (`Widget.Material3.CardView.Filled`, `marginTop="16dp"`) con `tvFechaHora` (`LabelLarge`, `colorPrimary`, `tools:text="Lun 20 oct · 09:00"`), `tvJardin` (`TitleMedium`, `tools:text="Nombre del jardín"`) y `tvCliente` (`BodyMedium`, `colorOnSurfaceVariant`, `tools:text="Cliente"`), como `item_visita.xml`. Comentario: `<!-- Datos de la visita agendada: se enlazan en la etapa lógica. -->`.
- Encabezados de sección (`TitleSmall`, `colorOnSurfaceVariant`, `marginTop="24dp"`), como en los formularios:
  - `tvSeccionServicio` (`@string/registro_visita_seccion_servicio`): `tilTipoServicio` / `etTipoServicio`, menú desplegable (`ExposedDropdownMenu` + `MaterialAutoCompleteTextView`, `inputType="none"`), hint `@string/registro_visita_tipo_servicio`, `marginTop="16dp"`. Comentario: `<!-- Tipos de servicio: se cargan en la etapa lógica. -->`.
  - `tvSeccionActividades` (`@string/registro_visita_seccion_actividades`): `RecyclerView` `rvActividades` (`wrap_content`, `nestedScrollingEnabled="false"`, `marginTop="8dp"`, `tools:listitem="@layout/item_actividad"`, `tools:itemCount="4"`). Comentario: `<!-- Checklist según el tipo de servicio: se carga en la etapa lógica. -->`.
  - `tvSeccionInsumos` (`@string/registro_visita_seccion_insumos`): `RecyclerView` `rvInsumosUtilizados` (`wrap_content`, `nestedScrollingEnabled="false"`, `marginTop="8dp"`, `tools:listitem="@layout/item_insumo_utilizado"`, `tools:itemCount="2"`) y `btnAgregarInsumo` (`Widget.Material3.Button.OutlinedButton`, `wrap_content`, `marginTop="8dp"`, `textAllCaps="false"`, `@string/registro_visita_agregar_insumo`).
  - `tvSeccionObservaciones` (`@string/registro_visita_seccion_observaciones`): `tilObservaciones` / `etObservaciones` (`OutlinedBox`, `marginTop="16dp"`, hint `@string/registro_visita_observaciones`, `inputType="textMultiLine|textCapSentences"`, `minLines="3"`, `gravity="top|start"`).
  - `tvSeccionFotos` (`@string/registro_visita_seccion_fotos`): `LinearLayout` horizontal (`marginTop="16dp"`) con dos `MaterialCardView` `Widget.Material3.CardView.Outlined` lado a lado (`0dp`, `layout_weight="1"`, 16dp de separación, `clickable`/`focusable`): `cardFotoAntes` y `cardFotoDespues`. Cada una con un `LinearLayout` vertical: `ImageView` `ivFotoAntes` / `ivFotoDespues` (`match_parent` x `120dp`, `scaleType="centerCrop"`, fondo `?attr/colorSurfaceVariant`, `contentDescription` con su string) y `TextView` `tvFotoAntes` / `tvFotoDespues` (`LabelLarge`, centrado, padding 8dp) con `@string/registro_visita_foto_antes` / `@string/registro_visita_foto_despues`. Comentario: `<!-- Captura de fotos: se enlaza en la etapa lógica. -->`.
- `btnFinalizar` (`Widget.Material3.Button`, `match_parent`, `marginTop="24dp"`, `textAllCaps="false"`) con `@string/registro_visita_finalizar`. Sin `onClick` ni listener.
- Sin textos fijos ni `@{...}` a propiedades.

### res/layout/item_actividad.xml
- `MaterialCheckBox` `cbActividad` (`match_parent`, `wrap_content`, `TextAppearance.Material3.BodyLarge`, `tools:text="Actividad del servicio"`). Raíz del archivo: el propio checkbox.

### res/layout/item_insumo_utilizado.xml
- `LinearLayout` horizontal (`match_parent`, `wrap_content`, `gravity="center_vertical"`, `paddingVertical="8dp"`) con `tvNombre` (`0dp`, `layout_weight="1"`, `BodyLarge`, `colorOnSurface`, `tools:text="Nombre del insumo"`) y `tvCantidad` (`BodyMedium`, `colorOnSurfaceVariant`, `tools:text="Cantidad: 0"`).

### ui/registro/RegistroVisitaViewModel.kt
- `class RegistroVisitaViewModel : ViewModel()`, sin constructor, propiedades ni funciones. Sin imports de android.*.
- Comentario: `// Maqueta de diseño: el estado, el checklist, los insumos y las fotos llegan en la etapa lógica.`

### ui/registro/RegistroVisitaFragment.kt
- Mismo patrón que `VisitaFormFragment`: `FragmentRegistroVisitaBinding.inflate`, `binding.viewModel`, `binding.lifecycleOwner = viewLifecycleOwner`, `by viewModels()` y `_binding = null` en `onDestroyView`.
- Sin adaptadores, cámara, navegación ni lógica.

### Acceso temporal desde la Agenda
- `fragment_visita.xml`: agregar después de `btnDevNuevaVisita` un `MaterialButton` `btnDevRegistrarVisita` (`Widget.Material3.Button`, `marginTop="16dp"`, `textAllCaps="false"`) con `@string/dev_btn_registrar_visita` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- `VisitaFragment.kt`: listener directo `findNavController().navigate(R.id.action_dev_visita_to_registro_visita)` con comentario `// TEMPORAL-DISEÑO: borrar en etapa lógica`.
- No tocar el botón ni el listener existentes.

### res/navigation/nav_graph.xml
- Destino `registroVisitaFragment` (`ui.registro.RegistroVisitaFragment`, label `@string/registro_visita_titulo`, `tools:layout="@layout/fragment_registro_visita"`) al final del archivo.
- En `visitaFragment`, acción `action_dev_visita_to_registro_visita` con destino `registroVisitaFragment` y comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`.
- No cambiar IDs, acciones ni argumentos existentes.

### res/values/strings.xml
- Agregar: `registro_visita_titulo` ("Registro de visita"), `registro_visita_seccion_servicio` ("Servicio"), `registro_visita_tipo_servicio` ("Tipo de servicio"), `registro_visita_seccion_actividades` ("Actividades realizadas"), `registro_visita_seccion_insumos` ("Insumos utilizados"), `registro_visita_agregar_insumo` ("Agregar insumo"), `registro_visita_seccion_observaciones` ("Observaciones"), `registro_visita_observaciones` ("Notas del servicio"), `registro_visita_seccion_fotos` ("Fotografías"), `registro_visita_foto_antes` ("Antes"), `registro_visita_foto_despues` ("Después"), `registro_visita_foto_antes_descripcion` ("Foto antes del servicio"), `registro_visita_foto_despues_descripcion` ("Foto después del servicio"), `registro_visita_finalizar` ("Finalizar visita") y `dev_btn_registrar_visita` ("Registrar visita", con comentario `<!-- TEMPORAL-DISEÑO: borrar en etapa lógica -->`).
- No modificar existentes.

### CLAUDE.md
- En "Pendientes de borrado": Agenda a Registro de visita: `action_dev_visita_to_registro_visita`, `btnDevRegistrarVisita`, `dev_btn_registrar_visita` y su listener en `VisitaFragment`.
- Fila nueva del módulo 8: "Maqueta del registro de visita en diseño (tarea 21): checklist por tipo de servicio, insumos, observaciones y fotos antes/después, solo visuales. Sin lógica ni cámara."
- Cambiar "los módulos 5, 6 y 7 están en maqueta de diseño" por "los módulos 5 a 8 están en maqueta de diseño".
- En "Patrón de código", agregar `cbX` a la lista de prefijos de IDs (checkbox).

## Restricciones
- Solo la pantalla de registro. No crear la selección de insumo, la cámara ni la configuración del checklist.
- No crear BindingAdapter, drawables ni agregar librerías.
- No inventar propiedades en el ViewModel.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`).
- Desde la Agenda, el botón "Registrar visita" abre la pantalla con todas las secciones y el botón Finalizar (que no hace nada).
- `grep TEMPORAL-DISEÑO` (sin contar los `.md`) pasa de 28 a 32 marcas.
- Los layouts nuevos no tienen textos fijos ni `@{...}`.
- Al terminar, lista archivos creados, modificados y eliminados, y las desviaciones.
