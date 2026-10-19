# Estados de verificación

## Tarea 25: Contratos (maqueta visual)

### Verificación

| Punto | Estado | Evidencia |
|---|---|---|
| `ContratoViewModel : ViewModel()`, sin constructor, propiedades ni funciones | OK | `ui/contrato/ContratoViewModel.kt:6` |
| Comentario de maqueta en el ViewModel | OK | `ui/contrato/ContratoViewModel.kt:5` |
| `ContratoViewModel` sin imports de `android.*` | OK | `ui/contrato/ContratoViewModel.kt:3` |
| `ContratoFragment`: `FragmentContratoBinding.inflate` | OK | `ui/contrato/ContratoFragment.kt:23` |
| Asigna `binding.viewModel` y `binding.lifecycleOwner = viewLifecycleOwner` | OK | `ui/contrato/ContratoFragment.kt:29-30` |
| `by viewModels()` sin `Factory` | OK | `ui/contrato/ContratoFragment.kt:16` |
| `onDestroyView` libera `_binding` | OK | `ui/contrato/ContratoFragment.kt:33-36` |
| Sin adaptador, navegación ni lógica | OK | `ui/contrato/ContratoFragment.kt:1-37` |
| `fragment_contrato.xml`: `<layout>` con `<data>` y `viewModel` de tipo `ContratoViewModel` | OK | `res/layout/fragment_contrato.xml:2-11` |
| Raíz `LinearLayout` vertical, `?attr/colorSurface`, padding 24dp, `tools:context` | OK | `res/layout/fragment_contrato.xml:13-19` |
| `tvTitulo` con `contrato_titulo` y `HeadlineSmall` | OK | `res/layout/fragment_contrato.xml:21-27` |
| `tilEstado` (`ExposedDropdownMenu`, hint `contrato_filtro_estado`) con `etEstado` (`inputType="none"`) y comentario | OK | `res/layout/fragment_contrato.xml:29-44` |
| `rvContratos` (`0dp`, `weight=1`, `marginTop=16dp`, `tools:listitem`, `tools:itemCount="4"`) | OK | `res/layout/fragment_contrato.xml:46-53` |
| `item_contrato.xml`: `MaterialCardView` `Filled`, `LinearLayout` vertical con padding 16dp | OK | `res/layout/item_contrato.xml:2-13` |
| Fila superior: `tvCliente` (peso 1) y `tvEstado` (`LabelLarge`, `colorPrimary`) con comentario | OK | `res/layout/item_contrato.xml:15-38` |
| `tvServicio` y `tvVigencia` (`BodyMedium`, `colorOnSurfaceVariant`) con `tools:text` | OK | `res/layout/item_contrato.xml:40-56` |
| Fila inferior: `tvMensualidadEtiqueta` (peso 1, `contrato_mensualidad`) y `tvMensualidad` (`TitleSmall`) | OK | `res/layout/item_contrato.xml:58-82` |
| Layouts nuevos sin textos fijos ni `@{...}` | OK | `grep` en `fragment_contrato.xml` e `item_contrato.xml`: sin resultados |
| `btnDevContratos` después de `rvPagos`, con comentario TEMPORAL-DISEÑO | OK | `res/layout/fragment_pago.xml:90-98` |
| Listener temporal en `PagoFragment` con comentario TEMPORAL-DISEÑO e imports | OK | `ui/pago/PagoFragment.kt:9-10`, `ui/pago/PagoFragment.kt:34-37` |
| Destino `contratoFragment` al final de `nav_graph.xml` | OK | `res/navigation/nav_graph.xml:179-183` |
| Acción `action_dev_pago_to_contrato` en `pagoFragment` con comentario TEMPORAL-DISEÑO | OK | `res/navigation/nav_graph.xml:172-175` |
| IDs, acciones y argumentos existentes intactos | OK | `git diff` de `nav_graph.xml`: 15 inserciones, 1 cambio (cierre de `pagoFragment` para alojar la acción) |
| Strings nuevos (`contrato_titulo`, `contrato_filtro_estado`, `contrato_mensualidad`, `dev_btn_contratos`) | OK | `res/values/strings.xml:118-122` |
| Strings existentes sin modificar | OK | `git diff` de `strings.xml`: 5 inserciones, 0 borrados |
| `grep TEMPORAL-DISEÑO` (sin `.md`): de 44 a 48 marcas | OK | `PagoFragment.kt:34`, `fragment_pago.xml:90`, `nav_graph.xml:172`, `strings.xml:121` |
| `grep dev_`: 3 elementos temporales nuevos | OK | `btnDevContratos`, `action_dev_pago_to_contrato`, `dev_btn_contratos` |
| Pendiente de borrado agregado a `CLAUDE.md` | OK | `CLAUDE.md:79` |
| Fila del módulo 10 actualizada | OK | `CLAUDE.md:94` |
| Archivos no listados sin tocar | OK | `git status`: solo los archivos de la tarea |
| Compila sin errores ni avisos | OK | `./gradlew :app:assembleDebug`: BUILD SUCCESSFUL, sin warnings |

### Archivos creados
- `app/src/main/java/com/example/triplejardines7/ui/contrato/ContratoViewModel.kt`
- `app/src/main/java/com/example/triplejardines7/ui/contrato/ContratoFragment.kt`
- `app/src/main/res/layout/fragment_contrato.xml`
- `app/src/main/res/layout/item_contrato.xml`
- `app/src/main/tareas/25-contratos-maqueta.md`

### Archivos modificados
- `app/src/main/java/com/example/triplejardines7/ui/pago/PagoFragment.kt`
- `app/src/main/res/layout/fragment_pago.xml`
- `app/src/main/res/navigation/nav_graph.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/CLAUDE.md`
- `app/src/main/tareas/estados.md`

### Archivos eliminados
- Ninguno.

### Desviaciones / notas
- **Acceso desde Pagos:** el botón temporal va en la lista de Pagos y no en el Dashboard, porque contratos y pagos son del mismo módulo (`UI_Contrato` y `UI_Pago`).
- **Paquete propio `ui/contrato`:** se separó de `ui/pago` porque la referencia los define como dos UI y dos gestores distintos (`GestorContrato` y `GestorPago`).
- **Datos del contrato sin definir en la referencia:** servicio, vigencia y mensualidad se tomaron de "contratos de servicio mensual". Si el contrato lleva más datos (frecuencia de visitas, jardines incluidos), se agregan en el alta de contrato.
- **Pendiente de revisión manual:** el botón "Contratos" abre la pantalla con el título y el filtro; la lista se verá vacía en el dispositivo. Las filas de ejemplo solo aparecen en la vista previa del editor.
- No se hizo commit.
