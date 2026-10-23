# Tarea 53: Módulo 5, Catálogo de plantas en memoria

## Objetivo
Fase 1. La lista, el alta y el detalle de plantas funcionan con datos en memoria, con foto elegida de la galería. Patrón de las tareas 51 y 52.

Decisiones de la usuaria (23/10/2026):
- **Temporada:** las estaciones del año (primavera, verano, otoño, invierno) o todo el año.
- **Disponibilidad:** no se muestra hasta conectar Inventario (módulo 6); se calculará con el stock.
- **Foto:** se elige de la galería con el selector de fotos de Android (`PickVisualMedia`). No necesita librerías ni permisos nuevos.

Decisiones de esta tarea (recomendación, cambiables):
- **Obligatorios:** nombre y precio (mayor que 0, hasta 2 decimales). La temporada arranca en "Todo el año". La guía de cuidado (cuidados, riego, poda, fertilización) y la foto son opcionales.

## Archivos a crear
- java/.../domain/Planta.kt (`Planta` y `Temporada`)
- java/.../domain/Dinero.kt (leer pesos a centavos y formatear centavos; lo usarán Pedidos y Pagos)
- java/.../domain/ValidacionPlanta.kt
- java/.../data/repository/PlantaRepository.kt
- java/.../data/repository/InMemoryPlantaRepository.kt
- java/.../ui/Fotos.kt (cargar una foto reducida fuera del hilo principal y mostrarla en un `ImageView`)
- java/.../ui/planta/TemporadaTexto.kt (texto de cada temporada)
- tareas/53-catalogo-en-memoria.md

## Archivos a modificar
- java/.../ui/AppModule.kt
- java/.../ui/planta/PlantaViewModel.kt, PlantaFragment.kt
- java/.../ui/planta/PlantaFormViewModel.kt, PlantaFormFragment.kt
- java/.../ui/planta/PlantaDetalleViewModel.kt, PlantaDetalleFragment.kt
- res/layout/fragment_planta.xml, item_planta.xml, fragment_planta_form.xml, fragment_planta_detalle.xml
- res/navigation/nav_graph.xml
- res/values/strings.xml
- CLAUDE.md, tareas/estados.md

## Requisitos

### Dominio
- `Planta(id: Long, nombre, precioCentavos: Long, temporada: Temporada, cuidados?, riego?, poda?, fertilizacion?, fotoUri: String?)`.
- `Dinero`:
  - `leerPesos(texto)`: centavos o `null`. Acepta punto o coma decimal, hasta 2 decimales, sin negativos.
  - `formatear(centavos)`: `$1,234.50`, formato de México.
- `DatosPlanta.validar()` y `aPlanta()`.

### Repositorio en memoria
- `PlantaRepository`: `observarPlantas(): Flow`, `obtenerPlanta(id)`, `agregarPlanta(planta)`.
- `InMemoryPlantaRepository`:
  - `MutableStateFlow` y `Mutex`; ids por contador; ordena por nombre.
  - Falla si faltan obligatorios.
  - Carga 4 plantas de ejemplo sin foto, con la marca `DATOS-EJEMPLO`.
- `AppModule`: una sola instancia.

### Fotos
- `cargarFoto(context, uri, tamanoPx)`: decodifica con `ImageDecoder` (Android 9+) reducida al tamaño de la vista, en `Dispatchers.IO`. Si falla devuelve `null`; deja pasar la cancelación.
- `ImageView.mostrarFoto(uri, scope)`: sin foto o si falla, muestra el logo (imagen provisional, tarea 48). Comprueba que la vista no se haya reciclado antes de poner la imagen.
- El alta pide permiso de lectura permanente sobre la foto elegida (`takePersistableUriPermission`), para que siga visible en la versión 2.

### Lista (`PlantaFragment`)
- Barra de progreso, error y lista vacía.
- `Flow` con `.catch`; `ListAdapter` con `DiffUtil`.
- Cada fila muestra foto, nombre, precio y temporada. La disponibilidad queda oculta.
- Clic en una planta: detalle. Botón definitivo `btnNuevaPlanta`. Se borran `btnDevDetallePlanta` y `btnDevNuevaPlanta`.

### Alta (`PlantaFormFragment`)
- Tocar la tarjeta de la foto abre el selector. La foto elegida se ve en la tarjeta, y el texto cambia a "Cambiar foto".
- Temporada con 5 `RadioButton`: `checked` enlazado a la temporada del ViewModel y `onClick` para cambiarla.
- Campos con doble vía; `*` en los obligatorios; errores por campo; aviso al guardar y regreso a la lista.

### Detalle (`PlantaDetalleFragment`)
- Recibe `plantaId`. Estados `Loading`, `Success` y `Error`.
- Foto, nombre, precio, temporada y guía de cuidado. Cada dato de la guía que falta se oculta con su etiqueta; si no hay ninguno, se oculta la sección.
- La disponibilidad queda oculta hasta el módulo 6.

### Navegación
- `plantaFragment`: `action_planta_to_planta_detalle` y `action_planta_to_planta_form`; se borran las dos acciones `dev`.
- `plantaDetalleFragment`: argumento `plantaId` (`long`).

## Restricciones
- Sin edición de plantas (solo alta). Sin revisar nombres repetidos.
- Sin cámara (solo galería).
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos.
- Se borran 2 accesos temporales; se tachan en "Pendientes de borrado".
- En el emulador: 4 plantas de ejemplo con el logo. Al dar de alta una con foto de la galería, aparece en la lista con su foto. El detalle muestra los datos.
