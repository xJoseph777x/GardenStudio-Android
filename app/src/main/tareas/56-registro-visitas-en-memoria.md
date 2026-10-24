# Tarea 56: Módulo 8, Registro de visitas en memoria

## Objetivo
Fase 2. El jardinero registra una visita programada: tipo de servicio con su checklist, insumos utilizados (se descuentan del inventario), observaciones y fotos de antes y después. Al finalizar, la visita queda Realizada. Patrón de las tareas 51 a 55.

Decisiones de la usuaria (23/10/2026):
- **Tipos de servicio fijos en el código:** Poda, Riego, Fertilización, Mantenimiento general y Plantación, cada uno con sus actividades fijas. Un tipo por visita.
- **Acceso:** botón "Registrar" en cada fila de la Agenda. La tarjeta "Registro de visitas" del menú abre la Agenda con solo las visitas que se pueden registrar.
- **Qué se registra:** visitas programadas de hoy o atrasadas. La Agenda muestra también las atrasadas sin registrar, marcadas como "Atrasada" (cambia la decisión de la tarea 55, que solo mostraba de hoy en adelante).
- **Fotos:** solo de la galería (como el catálogo, tarea 53) y opcionales.

Decisiones de esta tarea (recomendación, cambiables):
- **Obligatorios:** el tipo de servicio y al menos una actividad marcada. Insumos, observaciones y fotos son opcionales.
- **Insumos:** se agregan en la misma pantalla (insumo y cantidad) y se pueden quitar. La cantidad no puede pasar la existencia. Si se agrega dos veces el mismo insumo, se suman.
- **Consumo:** al finalizar se descuenta del inventario y queda en su historial como Consumo, con la visita. Si algún insumo no alcanza, no se descuenta nada y la visita sigue programada.
- **Historial de mantenimiento del jardín** (tarea 38, módulo 4): muestra los registros de sus visitas, del más reciente al más antiguo.
- **Historial del inventario** (módulo 6): los consumos muestran el jardín de su visita.

## Archivos a crear
- java/.../domain/RegistroVisita.kt (`TipoServicio`, `Actividad`, `RegistroVisita`, `InsumoUtilizado`, `ExistenciaInsuficienteException`)
- java/.../domain/ValidacionRegistroVisita.kt
- java/.../data/repository/RegistroVisitaRepository.kt, InMemoryRegistroVisitaRepository.kt
- java/.../ui/registro/ServicioTexto.kt (texto de tipos de servicio y actividades)
- tareas/56-registro-visitas-en-memoria.md

## Archivos a modificar
- java/.../domain/Visita.kt (`sePuedeRegistrar`, `estaAtrasada`)
- java/.../ui/AppModule.kt
- java/.../ui/registro/RegistroVisitaViewModel.kt, RegistroVisitaFragment.kt
- res/layout/fragment_registro_visita.xml, item_insumo_utilizado.xml
- Módulo 7: java/.../data/repository/VisitaRepository.kt, InMemoryVisitaRepository.kt (`marcarRealizada`, visita atrasada de ejemplo); java/.../ui/visita/VisitaViewModel.kt, VisitaFragment.kt; res/layout/fragment_visita.xml, item_visita.xml
- Módulo 6: java/.../data/repository/InsumoRepository.kt, InMemoryInsumoRepository.kt (`registrarConsumo`); java/.../ui/insumo/HistorialInsumoViewModel.kt, HistorialInsumoFragment.kt; res/layout/item_movimiento_insumo.xml (solo el comentario)
- Módulo 4: java/.../ui/jardin/JardinDetalleViewModel.kt, JardinDetalleFragment.kt; res/layout/fragment_jardin_detalle.xml (historial de mantenimiento)
- res/navigation/nav_graph.xml
- res/values/strings.xml
- CLAUDE.md, tareas/estados.md

## Requisitos

### Dominio
- `TipoServicio` y `Actividad(tipo)`; `TipoServicio.actividades()`.
- `RegistroVisita(id, visitaId, tipoServicio, actividades, observaciones?, fotoAntesUri?, fotoDespuesUri?, fechaHora, insumos)`.
- `InsumoUtilizado(insumoId, cantidad)`.
- `Visita.sePuedeRegistrar(hoy)`: programada y con fecha de hoy o anterior. `Visita.estaAtrasada(hoy)`: programada y con fecha anterior a hoy.
- `DatosRegistro.validar()`: tipo de servicio obligatorio; al menos una actividad de ese tipo.

### Repositorios
- `InsumoRepository.registrarConsumo(consumos, visitaId)`: todo o nada; suma los repetidos; falla con `ExistenciaInsuficienteException` si alguno no alcanza. Cada consumo queda en el historial con la visita.
- `VisitaRepository.marcarRealizada(visitaId)`: solo programadas.
- `RegistroVisitaRepository`: `observarRegistros()`, `registrarVisita(registro)`.
- `InMemoryRegistroVisitaRepository`: revisa que la visita se pueda registrar y que no tenga registro; descuenta los insumos; marca la visita como Realizada; guarda el registro. Registro de ejemplo para la visita realizada de ejemplo, con la marca `DATOS-EJEMPLO`.
- Visita atrasada de ejemplo (ayer) con la marca `DATOS-EJEMPLO`.
- `AppModule`: una sola instancia.

### Agenda (módulo 7)
- Muestra todas las programadas: atrasadas (con "Atrasada") y de hoy en adelante.
- Botón "Registrar" solo en las que se pueden registrar.
- Argumento `soloPorRegistrar` (`boolean`, `false` por defecto): título "Visitas por registrar" y solo las que se pueden registrar. La tarjeta del menú lo abre con `true`.

### Registro (`RegistroVisitaFragment`)
- Recibe `visitaId`. Estados `Loading`, `Error` (si la visita no existe o ya no se puede registrar) y el formulario.
- Tarjeta con fecha y hora, jardín y cliente.
- Tipo de servicio con menú desplegable; al cambiarlo, el checklist muestra sus actividades y se desmarcan las del tipo anterior.
- Checklist con `ListAdapter`; cada casilla avisa al ViewModel.
- Insumos: menú de insumos ("Nombre · existencia"), cantidad y "Agregar"; lista con "Quitar".
- Observaciones con doble vía. Fotos de antes y después con el selector de fotos (permiso permanente, como el catálogo).
- "Finalizar visita" con `llamadaSegura`; existencia insuficiente con aviso; aviso al guardar y regreso a la Agenda.

### Jardín (módulo 4)
- Historial de mantenimiento: fecha, servicio, jardinero y observaciones de cada registro de sus visitas; texto si no hay ninguno.

### Inventario (módulo 6)
- En el historial, cada consumo muestra "Visita: jardín".

### Navegación
- `visitaFragment`: argumento `soloPorRegistrar`; `action_visita_to_registro_visita`.
- `registroVisitaFragment`: argumento `visitaId` (`long`).
- `action_menu_to_registro_visita` abre `visitaFragment` con `soloPorRegistrar = true`.

## Restricciones
- Sin cámara (solo galería). Sin editar ni ver un registro ya guardado (solo su resumen en el historial del jardín).
- Sin calificación del cliente al cerrar la visita (módulo 11) ni portafolio (módulo 12).
- Sin usuarios (fase 4): el registro no guarda quién lo hizo; se usa el jardinero de la visita.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos.
- En el emulador: la Agenda muestra la visita de ayer como "Atrasada" con "Registrar". Registrarla con Mantenimiento general, dos actividades y 2 bultos de tierra preparada: sale de la Agenda, el inventario baja de 6 a 4 bultos con un Consumo "Visita: Jardín Sur" y el historial del Jardín Sur muestra el registro. Con más cantidad que la existencia, el insumo no se agrega.
