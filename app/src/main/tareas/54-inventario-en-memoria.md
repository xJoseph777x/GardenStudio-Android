# Tarea 54: Módulo 6, Inventario en memoria

## Objetivo
Fase 1. La lista de insumos, el alta, el registro de movimientos y el historial funcionan con datos en memoria. La disponibilidad de las plantas del catálogo se calcula con el inventario. Patrón de las tareas 51 a 53.

Decisiones de la usuaria (recomendación de `estados.md`, confirmadas el 23/10/2026):
- **Tipos de insumo fijos:** planta, maceta, tierra, herramienta, fertilizante y otro.
- **Unidad por insumo:** pieza, kg, litro o bulto. Cantidades enteras.
- **Movimientos:** al tocar un insumo se abre una ventana para registrar una **entrada** (compra) o un **ajuste** (merma o corrección). Cada uno queda en el historial. La existencia inicial del alta también cuenta como entrada.
- **Usuario del movimiento:** "Sin usuario" hasta la fase 4.
- **Insumo de tipo planta:** se liga a una planta del catálogo. La planta sale "Disponible" con existencia mayor que 0 y "Agotada" con 0.

Decisiones de esta tarea (recomendación, cambiables):
- **Ajuste:** se escribe la existencia contada; el movimiento guarda la diferencia (negativa si es merma, positiva si es corrección). Así no hace falta escribir números negativos.
- **Obligatorios del alta:** nombre, tipo y unidad; la planta, si el tipo es planta. Existencia inicial y nivel mínimo vacíos cuentan como 0.
- **Stock bajo:** existencia menor que el nivel mínimo (texto de la maqueta: "cuando la existencia baje del nivel mínimo").
- **Planta sin insumo ligado:** sale "Agotada" (existencia 0). Si varios insumos se ligan a la misma planta, se suman.
- **Historial general:** todos los insumos, del más reciente al más antiguo, con el filtro por tipo de movimiento ya funcional. Se abre con el botón definitivo "Ver movimientos" de la lista.
- **Consumo:** el tipo existe en el historial y en el filtro, pero solo lo generará el registro de visitas (módulo 8).

## Archivos a crear
- java/.../domain/Insumo.kt (`Insumo`, `TipoInsumo`, `UnidadInsumo`, `MovimientoInsumo`, `TipoMovimiento`, `Disponibilidad`)
- java/.../domain/ValidacionInsumo.kt (alta de insumo y movimiento)
- java/.../data/repository/InsumoRepository.kt
- java/.../data/repository/InMemoryInsumoRepository.kt
- java/.../ui/insumo/InsumoTexto.kt (texto de tipos, unidades y movimientos)
- java/.../ui/planta/DisponibilidadTexto.kt (texto y color de "Disponible" y "Agotada")
- java/.../ui/insumo/MovimientoInsumoFragment.kt (ventana inferior, `BottomSheetDialogFragment`)
- java/.../ui/insumo/MovimientoInsumoViewModel.kt
- res/layout/fragment_movimiento_insumo.xml
- tareas/54-inventario-en-memoria.md

## Archivos a modificar
- java/.../ui/AppModule.kt
- java/.../ui/insumo/InsumoViewModel.kt, InsumoFragment.kt
- java/.../ui/insumo/InsumoFormViewModel.kt, InsumoFormFragment.kt
- java/.../ui/insumo/HistorialInsumoViewModel.kt, HistorialInsumoFragment.kt
- res/layout/fragment_insumo.xml, item_insumo.xml, fragment_insumo_form.xml, fragment_historial_insumo.xml, item_movimiento_insumo.xml
- Módulo 5 (disponibilidad): java/.../ui/planta/PlantaViewModel.kt, PlantaFragment.kt, PlantaDetalleViewModel.kt, PlantaDetalleFragment.kt; res/layout/item_planta.xml, fragment_planta_detalle.xml
- res/navigation/nav_graph.xml
- res/values/strings.xml
- CLAUDE.md, tareas/estados.md

## Requisitos

### Dominio
- `Insumo(id: Long, nombre, tipo: TipoInsumo, unidad: UnidadInsumo, existencia: Int, minimo: Int, plantaId: Long?)` con `stockBajo`.
- `MovimientoInsumo(id: Long, insumoId, tipo: TipoMovimiento, cantidad: Int con signo, fechaHora: LocalDateTime, usuarioId: Long?, visitaId: Long?)`.
- `TipoMovimiento`: entrada, consumo y ajuste.
- `Disponibilidad.de(existencia)`: disponible si es mayor que 0; agotada si no.
- `DatosInsumo.validar()` y `aInsumo()`; `DatosMovimiento.validar()`. Cantidades enteras de hasta 6 dígitos, sin signo.

### Repositorio en memoria
- `InsumoRepository`: `observarInsumos()`, `observarMovimientos()`, `observarExistenciaPorPlanta()` (`Flow`), `obtenerInsumo(id)`, `agregarInsumo(insumo)`, `registrarEntrada(insumoId, cantidad)`, `registrarAjuste(insumoId, existenciaContada)` (`suspend` + `Result`).
- `InMemoryInsumoRepository`:
  - `MutableStateFlow` y `Mutex`; ids por contador; insumos ordenados por nombre; movimientos del más reciente al más antiguo.
  - El alta guarda la existencia inicial como entrada (si es mayor que 0). Revisa que la planta ligada exista en el catálogo.
  - Cada operación valida todo antes de cambiar algo (insumo y movimiento en una sola operación).
  - Datos de ejemplo con la marca `DATOS-EJEMPLO`: 4 plantas ligadas a las del catálogo, maceta, tierra, fertilizante y herramienta, con sus movimientos.
- `AppModule`: una sola instancia, con el repositorio de plantas.

### Lista (`InsumoFragment`)
- Barra de progreso, error y lista vacía. `Flow` con `.catch`; `ListAdapter` con `DiffUtil`.
- Cada fila: nombre, tipo, existencia con unidad y mínimo; "Stock bajo" solo si aplica.
- Clic en un insumo: ventana de movimiento. Botones definitivos `btnHistorial` y `btnNuevoInsumo`. Se borran `btnDevHistorial` y `btnDevNuevoInsumo`.

### Movimiento (`MovimientoInsumoFragment`)
- Recibe `insumoId`. Muestra el nombre y la existencia actual.
- Entrada o ajuste con `RadioButton` (`checked` enlazado y `onClick`). La pista del campo cambia según el tipo.
- Entrada: cantidad mayor que 0. Ajuste: existencia contada (0 o más) distinta de la actual.
- Guarda con `llamadaSegura`, avisa y se cierra. La lista se actualiza sola.

### Alta (`InsumoFormFragment`)
- Tipo, unidad y planta con menús desplegables (`setSimpleItems`). El campo de planta solo se ve con el tipo planta.
- Se agrega el campo de unidad (no estaba en la maqueta).
- Campos con doble vía; `*` en los obligatorios; errores por campo; aviso al guardar y regreso a la lista.

### Historial (`HistorialInsumoFragment`)
- Barra de progreso, error y lista vacía. Filtro: todos, entrada, consumo o ajuste.
- Cada fila: insumo, cantidad con signo y unidad (verde si suma, rojo si resta), tipo, "Sin usuario" y fecha. La visita se oculta mientras no exista (módulo 8).

### Catálogo (módulo 5)
- Fila y detalle de la planta muestran "Disponible" o "Agotada" con la existencia del inventario. Se actualizan solos al registrar un movimiento.

### Navegación
- `insumoFragment`: `action_insumo_to_historial_insumo`, `action_insumo_to_insumo_form` y `action_insumo_to_movimiento_insumo`; se borran las dos acciones `dev`.
- `movimientoInsumoFragment` (`<dialog>`): argumento `insumoId` (`long`).

## Restricciones
- Sin edición ni borrado de insumos (solo alta). Sin revisar nombres repetidos.
- Sin consumo por visita (módulo 8) ni descuento por pedido (módulo 9).
- Sin usuario en los movimientos hasta la fase 4.
- El Dashboard ("Insumos bajos") sigue con datos temporales hasta la fase 3.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos.
- Se borran 2 accesos temporales; se tachan en "Pendientes de borrado".
- En el emulador: 8 insumos de ejemplo; Lavanda, Crisantemo y Tierra preparada con "Stock bajo". Crisantemo sale "Agotada" en el catálogo. Al registrar una entrada de Crisantemo, el catálogo la muestra "Disponible" y el historial muestra el movimiento arriba.
