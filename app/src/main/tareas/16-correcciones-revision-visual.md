# Tarea 16: Correcciones de la revisión visual (tarea 15)

## Objetivo
Resolver los 5 fallos del reporte de la tarea 15: quitar dos IDs sin prefijo, completar el patrón del `DashboardViewModel`, documentar la excepción del Login, completar el Dashboard con los 6 indicadores de la referencia y ampliar el alta de cliente con los datos de `Persona`. Todo en la etapa visual: sin lógica, sin guardar ni validar datos. Requiere que la tarea 15 esté terminada.

## Archivos a crear
- Ninguno.

## Archivos a modificar
- app/src/main/res/layout/fragment_login.xml (solo quitar el `id` de la raíz)
- app/src/main/res/layout/fragment_dashboard.xml (quitar el `id` de la raíz y agregar 3 tarjetas)
- app/src/main/res/layout/fragment_cliente_form.xml (agregar campos)
- app/src/main/java/com/example/triplejardines7/ui/dashboard/DashboardViewModel.kt (solo exponer `state`)
- app/src/main/res/values/strings.xml (solo agregar strings nuevos)
- app/src/main/CLAUDE.md (excepción de `Idle`, prefijos de ID y estado)
- app/src/main/tareas/estados.md (reemplazar con la verificación de esta tarea)

## Archivos que NO se tocan
- Todos los Fragments, `LoginViewModel.kt`, `ClienteFormViewModel.kt`, `nav_graph.xml`, `item_cliente.xml`, `item_jardin.xml`, `domain/` (incluido `ResumenDia` y `Cliente`), repositorios, `AppModule.kt`, build.gradle.kts, libs.versions.toml, colors.xml, themes.xml, Proyecto_Jardineria_Referencia.md.

## Requisitos

### Fallo 1: IDs sin prefijo
- `fragment_login.xml:16`: quitar `android:id="@+id/loginRoot"` del `NestedScrollView`.
- `fragment_dashboard.xml:16`: quitar `android:id="@+id/dashboardRoot"` del `NestedScrollView`.
- No cambiar ningún otro atributo. Ningún archivo usa esos IDs.

### Fallo 2: DashboardViewModel.kt
- Agregar debajo de `_state`: `val state: LiveData<DashboardUiState> get() = _state`.
- No cambiar nada más (ni el `init`, ni las propiedades existentes).

### Fallo 3: excepción del Login (CLAUDE.md)
- En "Patrón de código", regla del ViewModel, agregar: "Excepción: las pantallas que no cargan datos al abrir (Login) arrancan en `Idle`".
- No tocar `LoginViewModel.kt`.

### Fallo 4: Dashboard con 6 indicadores (fragment_dashboard.xml)
- Agregar 3 `MaterialCardView` con la misma estructura que las existentes (`Widget.Material3.CardView.Elevated`, `marginTop="16dp"`, `clickable` y `focusable`, `LinearLayout` interno con padding 16dp, etiqueta `TitleMedium` y valor `HeadlineMedium`).
- Orden final, igual que la referencia: visitas de hoy, jardines pendientes, pagos vencidos, insumos bajos, servicios próximos, actividades pendientes.
  - `cardJardinesPendientes`: `tvJardinesPendientesEtiqueta` (`@string/dashboard_jardines_pendientes`) y `tvJardinesPendientesValor`.
  - `cardServiciosProximos`: `tvServiciosProximosEtiqueta` (`@string/dashboard_servicios_proximos`) y `tvServiciosProximosValor`.
  - `cardActividadesPendientes`: `tvActividadesPendientesEtiqueta` (`@string/dashboard_actividades_pendientes`) y `tvActividadesPendientesValor`.
- Los valores nuevos usan solo `tools:text="0"`, sin `@{...}`: el ViewModel no tiene esas propiedades y no se inventan.
- No cambiar las 3 tarjetas existentes, el botón temporal, el `ProgressBar` ni `tvError`.

### Fallo 5: alta de cliente con datos de Persona (fragment_cliente_form.xml)
- Conservar `tvTitulo`, `tilNombre`/`etNombre`, `tilTelefono`/`etTelefono` y `btnGuardar` con sus IDs.
- Organizar en secciones con un título `TextAppearance.Material3.TitleSmall` y `?attr/colorOnSurfaceVariant` cada una:
  - Nombre (`tvSeccionNombre`): `tilNombre`, `tilApellidoPaterno`/`etApellidoPaterno`, `tilApellidoMaterno`/`etApellidoMaterno` (`textPersonName`).
  - Identificación (`tvSeccionIdentificacion`):
    - `tilCurp`/`etCurp` (`textCapCharacters`, `maxLength="18"`)
    - `tilRfc`/`etRfc` (`textCapCharacters`, `maxLength="13"`)
    - `tilFechaNacimiento`/`etFechaNacimiento` (`inputType="date"`, sin selector de fecha)
    - `rgSexo`, un `RadioGroup` horizontal con `rbMasculino` y `rbFemenino` (`MaterialRadioButton`). Solo dos opciones.
  - Contacto (`tvSeccionContacto`): `tilCorreo`/`etCorreo` (`textEmailAddress`) y `tilTelefono` (el existente).
  - Domicilio (`tvSeccionDomicilio`): `tilDireccion`/`etDireccion` (`textPostalAddress`) y `tilCodigoPostal`/`etCodigoPostal` (`number`, `maxLength="5"`).
- Todos los `TextInputLayout` con `Widget.Material3.TextInputLayout.OutlinedBox` y `marginTop="16dp"`. Títulos de sección con `marginTop="24dp"`.
- Un solo correo y un solo teléfono. Los múltiples quedan para la etapa lógica.
- Sin `onClick`, sin `@{...}`, sin validaciones.

### res/values/strings.xml
- Agregar: `dashboard_jardines_pendientes` ("Jardines pendientes"), `dashboard_servicios_proximos` ("Servicios próximos"), `dashboard_actividades_pendientes` ("Actividades pendientes"), `cliente_form_seccion_nombre` ("Nombre"), `cliente_form_seccion_identificacion` ("Identificación"), `cliente_form_seccion_contacto` ("Contacto"), `cliente_form_seccion_domicilio` ("Domicilio"), `cliente_form_apellido_paterno` ("Apellido paterno"), `cliente_form_apellido_materno` ("Apellido materno"), `cliente_form_curp` ("CURP"), `cliente_form_rfc` ("RFC"), `cliente_form_fecha_nacimiento` ("Fecha de nacimiento"), `cliente_form_sexo` ("Sexo"), `cliente_form_sexo_masculino` ("Masculino"), `cliente_form_sexo_femenino` ("Femenino"), `cliente_form_correo` ("Correo electrónico"), `cliente_form_direccion` ("Dirección"), `cliente_form_codigo_postal` ("Código postal").
- No modificar strings existentes.

### CLAUDE.md
- Excepción de `Idle` (fallo 3).
- Agregar a la lista de prefijos de ID: `cardX`, `ivX`, `rgX`, `rbX`.
- Actualizar el estado de los módulos 1, 2 y 3 (tarea 16).

## Restricciones
- No crear BindingAdapter ni agregar librerías (`MaterialRadioButton` viene en Material 1.10.0).
- No inventar propiedades en los ViewModels (solo `state` en el Dashboard, que exige el patrón).
- No guardar datos ni validar campos: es solo diseño.
- Si algo requiere tocar un archivo no listado, detente y repórtalo.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos (`./gradlew :app:assembleDebug`).
- `grep "loginRoot\|dashboardRoot"` en `res/` y `java/` no encuentra nada.
- El Dashboard muestra 6 tarjetas en el orden de la referencia.
- El alta de cliente muestra las 4 secciones, se desplaza con el teclado abierto y el botón Guardar sigue alcanzable.
- `grep TEMPORAL-DISEÑO` sigue encontrando las mismas 12 marcas.
- Al terminar, lista archivos creados, modificados y eliminados, y las desviaciones.
