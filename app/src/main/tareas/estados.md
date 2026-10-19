# Estados de verificación

## Tarea 15: Revisión final de la etapa visual

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| 1. Las 6 pantallas tienen `<layout>`, `<data>` y `viewModel` | OK | `fragment_login.xml:2-13`, `fragment_dashboard.xml:2-13`, `fragment_cliente.xml:2-13`, `fragment_cliente_form.xml:2-11`, `fragment_jardin.xml:2-13`, `fragment_jardin_form.xml:2-11` |
| 1. Los `@{...}` apuntan a propiedades que existen | OK | `LoginViewModel.kt:29-35`, `DashboardViewModel.kt:22-32`, `ClienteViewModel.kt:24-27`, `JardinViewModel.kt:26-29` |
| 1. Sin lógica de negocio en los XML | OK | Solo visibilidad, `String.valueOf` (`fragment_dashboard.xml:65,102,139`) y un listener (`fragment_login.xml:109`) |
| 2. Sin textos fijos en layouts | OK | `grep 'android:(text\|hint\|contentDescription)="[^@?]'` en `res/layout`: sin resultados |
| 2. Sin textos fijos en Kotlin | OK | `grep '.text = "'` y `setText("` en `java/`: sin resultados |
| 3. IDs con prefijo por tipo | FALLA | `fragment_login.xml:16` (`loginRoot`), `fragment_dashboard.xml:16` (`dashboardRoot`) |
| 4. Datos dinámicos con `tools:` | OK | `item_cliente.xml:23,31`, `item_jardin.xml:21,29`, `fragment_cliente.xml:68`, `fragment_jardin.xml:68`, `fragment_dashboard.xml:68,105,142`, `fragment_login.xml:100` |
| 5. ViewModels sin `android.*`, Context ni navegación | OK | Solo imports `androidx.lifecycle` y `kotlinx` en los 6 ViewModels |
| 5. `_state` privado | OK | `LoginViewModel.kt:26`, `DashboardViewModel.kt:20`, `ClienteViewModel.kt:21`, `JardinViewModel.kt:23` |
| 5. `state` público de solo lectura | FALLA | `DashboardViewModel.kt:20`: tiene `_state` pero no expone `state` |
| 5. `_state` arranca en `Loading` | FALLA | `LoginViewModel.kt:26`: arranca en `Idle` |
| 6. Fragments: `binding.viewModel`, `lifecycleOwner` y `_binding = null` | OK | `LoginFragment.kt:34-35,53`, `DashboardFragment.kt:34-35,45`, `ClienteFragment.kt:40-41,70`, `ClienteFormFragment.kt:29-30,35`, `JardinFragment.kt:41-42,62`, `JardinFormFragment.kt:29-30,35` |
| 6. `rvX.adapter = null` donde hay RecyclerView | OK | `ClienteFragment.kt:69`, `JardinFragment.kt:61` |
| 7. `TEMPORAL-DISEÑO` coincide con "Pendientes de borrado" | OK | 12 marcas = 3 accesos × 4 puntos (Fragment, layout, `nav_graph.xml`, `strings.xml`) |
| 7. `dev_` coincide con "Pendientes de borrado" | OK | 3 strings (`strings.xml:22,32,38`), 3 acciones (`nav_graph.xml:29,46,69`), 3 usos en Kotlin y 3 en layouts |
| 8. Todas las acciones del grafo se usan | OK | `LoginFragment.kt:46`, `DashboardFragment.kt:39`, `ClienteFragment.kt:55,63`, `JardinFragment.kt:55` |
| 8. Sin destinos huérfanos | OK | Los 6 destinos de `nav_graph.xml` son alcanzables |
| 9. Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug`: BUILD SUCCESSFUL, sin warnings |
| 10. Módulos 1 a 4 existen en el código | OK | `ui/auth`, `ui/dashboard`, `ui/cliente`, `ui/jardin` |
| 10. Dashboard muestra lo que pide la referencia | FALLA | `fragment_dashboard.xml:37-146`: 3 de 6 indicadores. Faltan jardines pendientes, servicios próximos y actividades pendientes (`Proyecto_Jardineria_Referencia.md:72`) |
| 10. Alta de cliente cubre los datos de `Persona` | FALLA | `fragment_cliente_form.xml:34-64`: solo nombre y teléfono. La referencia pide nombre, apellidos, CURP, RFC, fecha de nacimiento, dirección, código postal, sexo y varios correos y teléfonos (`Proyecto_Jardineria_Referencia.md:40-45`) |

### Hallazgos con FALLA y propuesta (sin aplicar)

1. **IDs sin prefijo** (`loginRoot`, `dashboardRoot`).
   - Propuesta: renombrar a `scrollLogin` y `scrollDashboard`, o quitar el `id` si no se usa en Kotlin. Hoy ningún archivo los referencia.
2. **`DashboardViewModel` sin `state` público.**
   - Propuesta: agregar `val state: LiveData<DashboardUiState> get() = _state`.
   - El Fragment no lo necesita hoy. Es solo para cumplir el patrón, así que también puede esperar a la etapa lógica.
3. **`LoginViewModel` arranca en `Idle`.**
   - No es un error: el login no carga nada al abrir la pantalla, así que `Loading` mostraría el spinner sin motivo.
   - Propuesta: no tocar el código y anotar la excepción en `CLAUDE.md` ("pantallas que no cargan datos al iniciar arrancan en `Idle`").
4. **Dashboard incompleto respecto a la referencia.**
   - Propuesta: nueva tarea de diseño con 3 tarjetas más (jardines pendientes, servicios próximos, actividades pendientes), con valores `tools:text`. Sin propiedades nuevas en el ViewModel.
5. **Alta de cliente incompleta respecto a `Persona`.**
   - Propuesta: nueva tarea de diseño que amplíe el formulario: nombre, apellido paterno y materno, CURP, RFC, fecha de nacimiento, dirección, código postal, sexo, correo y teléfono.
   - Varios correos y teléfonos se pueden dejar para la etapa lógica.

### Observaciones (no son FALLA)
- **Strings sin uso:** `create_account` y `login_bienvenida` (`strings.xml:6-7`). Se pueden borrar o reservar para una pantalla de registro.
- **Prefijos que la lista no menciona:** `cardX` (`fragment_dashboard.xml:38,75,112`) e `ivLogo` (`fragment_login.xml:31`). Sí son prefijos por tipo. Propuesta: agregarlos a la lista de `CLAUDE.md`.
- **`dashboardFragment` sin `tools:layout`** en `nav_graph.xml:22-25`. Los demás destinos lo tienen; solo afecta la vista previa del editor.
- **Formularios solo alcanzables por accesos temporales:** `clienteFormFragment` y `jardinFormFragment`. Al borrar los accesos en la etapa lógica, hay que crear las acciones definitivas, o quedarán huérfanos.
- **Filas sin DataBinding:** `item_cliente.xml` e `item_jardin.xml` no usan `<layout>` y el adaptador usa `findViewById`. Coincide con la regla, que solo exige DataBinding en pantallas, pero conviene decidirlo en la etapa lógica.
- **Paquete `ui/auth` frente al nombre "Login y Roles" de la referencia.** No choca: las reglas UML aplican a los diagramas, no al código.
- **Compilación:** `compileDebugKotlin` salió UP-TO-DATE (no se recompiló Kotlin). La última compilación completa, en la tarea 14, tampoco tuvo avisos.

### Verificación manual (la hace el usuario)
Recorrer en este orden, en tema claro y oscuro y en una pantalla pequeña:
1. Login: campos vacíos → mensaje de error; luego entrar al Dashboard.
2. Dashboard: tres tarjetas, botón "Ver clientes".
3. Clientes: lista; tocar un cliente → Jardines.
4. Jardines: lista o mensaje de vacío; botón "Nuevo jardín" → formulario con teclado abierto, botón Guardar alcanzable.
5. Volver a Clientes → "Nuevo cliente" → formulario con teclado abierto, botón Guardar alcanzable.

### Archivos creados
- Ninguno.

### Archivos modificados
- `app/src/main/tareas/estados.md`

### Archivos eliminados
- Ninguno.

### Desviaciones / notas
- No se corrigió nada, según la tarea.
- Los puntos 4 y 5 de los hallazgos vienen del punto 10 (coherencia con la referencia) y van más allá de revisar nombres de módulos. Se incluyen porque afectan a la etapa visual, que es la prioridad 2.
- No se hizo commit.
