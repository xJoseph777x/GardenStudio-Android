# Estados de verificación

## Tarea 16: Correcciones de la revisión visual

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| Fallo 1: `loginRoot` quitado de la raíz | OK | `res/layout/fragment_login.xml:15` (`NestedScrollView` sin `id`) |
| Fallo 1: `dashboardRoot` quitado de la raíz | OK | `res/layout/fragment_dashboard.xml:15` (`NestedScrollView` sin `id`) |
| Fallo 1: `grep "loginRoot\|dashboardRoot"` en `res/` y `java/` vacío | OK | Sin resultados |
| Fallo 2: `state` público de solo lectura en `DashboardViewModel` | OK | `ui/dashboard/DashboardViewModel.kt:21` |
| Fallo 2: resto del ViewModel sin cambios | OK | `git diff`: 1 línea añadida |
| Fallo 3: excepción de `Idle` en `CLAUDE.md` | OK | `CLAUDE.md:40` |
| Fallo 3: `LoginViewModel.kt` sin tocar | OK | No aparece en `git status` |
| Fallo 4: 6 tarjetas en el orden de la referencia | OK | `fragment_dashboard.xml:37,74,110,147,184,220` (visitas, jardines pendientes, pagos, insumos, servicios próximos, actividades pendientes) |
| Fallo 4: tarjetas nuevas con la misma estructura y `tools:text="0"`, sin `@{...}` | OK | `fragment_dashboard.xml:74-106,184-252`; los únicos `@{...}` son los previos (`:64,137,174,272,283`) |
| Fallo 4: tarjetas existentes, botón temporal, `ProgressBar` y `tvError` sin cambios | OK | `git diff` de `fragment_dashboard.xml`: solo inserciones y la línea del `id` |
| Fallo 5: sección Nombre (`tvSeccionNombre`, nombre y dos apellidos) | OK | `fragment_cliente_form.xml:36,45-88` |
| Fallo 5: sección Identificación (CURP 18, RFC 13, fecha `date`, `rgSexo` con 2 opciones) | OK | `fragment_cliente_form.xml:94,103-115,120-132,137-148,162-178` |
| Fallo 5: sección Contacto (correo y el `tilTelefono` existente) | OK | `fragment_cliente_form.xml:184,193-220` |
| Fallo 5: sección Domicilio (dirección y código postal 5) | OK | `fragment_cliente_form.xml:226,235-263` |
| Fallo 5: IDs previos conservados (`tvTitulo`, `tilNombre`, `etNombre`, `tilTelefono`, `etTelefono`, `btnGuardar`) | OK | `fragment_cliente_form.xml:27,45,53,209,217,268` |
| Fallo 5: sin `onClick`, `@{...}` ni validaciones | OK | `grep "@{"` en `fragment_cliente_form.xml`: sin resultados |
| 18 strings nuevos, cada uno usado una vez | OK | `res/values/strings.xml:18-20,34-48` |
| Strings existentes sin modificar | OK | `git diff` de `strings.xml`: 18 inserciones, 0 borrados |
| Prefijos `cardX`, `ivX`, `rgX`, `rbX` en `CLAUDE.md` | OK | `CLAUDE.md:38` |
| Estado de los módulos 1, 2 y 3 actualizado | OK | `CLAUDE.md`, tabla "Estado del proyecto" |
| `grep TEMPORAL-DISEÑO` sigue en 12 marcas | OK | 12 resultados |
| Archivos no listados sin tocar | OK | `git status`: solo los 7 archivos de la tarea más la propia tarea 16 |
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug --rerun-tasks`: BUILD SUCCESSFUL, sin warnings |

### Archivos creados
- Ninguno.

### Archivos modificados
- `app/src/main/res/layout/fragment_login.xml`
- `app/src/main/res/layout/fragment_dashboard.xml`
- `app/src/main/res/layout/fragment_cliente_form.xml`
- `app/src/main/java/com/example/triplejardines7/ui/dashboard/DashboardViewModel.kt`
- `app/src/main/res/values/strings.xml`
- `app/src/main/CLAUDE.md`
- `app/src/main/tareas/estados.md`

### Archivos eliminados
- Ninguno.

### Desviaciones / notas
- **Reporte de la tarea 15:** se commiteó en `1397ac6` antes de reemplazar este archivo, para no perderlo.
- **`tvSexo`:** se agregó una etiqueta (`BodyMedium`) encima de `rgSexo` para usar `cliente_form_sexo`. La tarea pedía ese string, pero no nombraba la vista que lo muestra.
- **Comentarios de sección:** se agregaron comentarios XML (`<!-- Sección: ... -->`) en el formulario de cliente para ubicar cada bloque.
- **Strings agrupados:** los del Dashboard van tras `dashboard_insumos_bajos` y los del formulario tras `cliente_form_guardar`, no al final del archivo.
- **Compilación forzada:** se compiló con `--rerun-tasks` para que Kotlin se recompilara y los avisos fueran visibles.
- **Pendiente de revisión manual:** que el formulario se desplace con el teclado abierto y que las 6 tarjetas se vean bien en tema claro y oscuro.
- No se hizo commit de la tarea 16.
