# Tarea 95: Las fotos se guardan en Firestore (rama `ligero`)

> **Estado: HECHA EN CÓDIGO (19/11/2026); falta la prueba en el emulador con las reglas publicadas.** La usuaria eligió guardar las fotos en Firestore (19/11/2026), en lugar de Firebase Storage, que pide el plan Blaze.

## Problema
- Las fotos del catálogo y del registro de visitas se guardan como URI del teléfono (`content://...`). Solo las puede leer el teléfono que las eligió: en los demás sale el logo.

## Cómo queda
| # | Tema | Decisión |
|---|---|---|
| 1 | Dónde | Colección nueva `fotos`. Cada documento tiene un solo campo `bytes` con la foto en JPEG |
| 2 | Tamaño | Al elegirla, la foto se reduce a 800 px por el lado más largo y se pasa a JPEG con calidad 80 (unos 100 a 250 KB). Firestore acepta hasta 1 MB por documento; las reglas piden 1,000,000 bytes o menos |
| 3 | Nombre del documento | `planta-<id>`, `registro-<id>-antes` y `registro-<id>-despues`. La planta guarda ese nombre en `foto` y el registro en `fotoAntes` y `fotoDespues` (antes `fotoUri`, `fotoAntesUri` y `fotoDespuesUri`) |
| 4 | Cuándo se guarda | En el mismo lote que su planta o su registro (todo o nada). Sin internet se guarda en la caché y Firestore la sube después, como lo demás |
| 5 | Cómo se lee | `FotoRepository` (`modelo/comun/`) no escucha la colección completa: lee cada foto la primera vez que una pantalla la pide, y la deja en `fotos` (`LiveData` de nombre a bytes). Los ViewModels arman sus filas con los bytes; mientras no llegan, se ve el logo |
| 6 | Fotos viejas | Las URI que ya estaban guardadas no se pueden pasar a Firestore. La planta con URI se ve con el logo. El registro con URI sigue contando como trabajo del portafolio (con el logo), como se veía en los otros teléfonos |
| 7 | Permiso de la foto | Ya no se pide el permiso permanente sobre la URI (`takePersistableUriPermission`): la foto se lee una sola vez, al elegirla |
| 8 | Quién | Las fotos las escribe el personal (como sus plantas y registros) y las lee cualquiera con sesión (no tienen datos personales) |

## Excepción a "mismo comportamiento que la base"
En la base las fotos solo se veían en el teléfono que las eligió. Ahora se ven en todos. Las pantallas no cambian: ningún XML se toca.

## Reglas (`firestore.rules`)
- `match /fotos/{nombre}`: leer con sesión; crear solo el personal, con el nombre de la tabla de arriba, solo el campo `bytes`, de tipo bytes y de 1,000,000 bytes o menos. No se cambian ni se borran.
- `plantas`: `fotoUri` pasa a `foto`. `registros`: `fotoAntesUri` y `fotoDespuesUri` pasan a `fotoAntes` y `fotoDespues`.
- La usuaria publica el archivo en la consola.

## Archivos
- **Crear:** esta tarea; `modelo/comun/FotoRepository.kt`.
- **Modificar:**
  - `modelo/AppModule.kt` (`provideFotoRepository`, se pasa a plantas y registros).
  - `modelo/planta/Planta.kt`, `PlantaRepository.kt`, `ValidacionPlanta.kt`.
  - `modelo/registro/RegistroVisita.kt`, `RegistroVisitaRepository.kt`, `ValidacionRegistroVisita.kt`.
  - `modelo/portafolio/Portafolio.kt`, `PortafolioRepository.kt` (solo un comentario que hablaba de URIs).
  - `vista/Fotos.kt` (reducir la foto elegida; mostrar los bytes).
  - ViewModels: `vistamodelo/planta/PlantaViewModel.kt`, `PlantaDetalleViewModel.kt`, `PlantaFormViewModel.kt`, `vistamodelo/registro/RegistroVisitaViewModel.kt`, `vistamodelo/portafolio/PortafolioViewModel.kt`, `PortafolioClienteViewModel.kt`.
  - Fragments: `vista/planta/PlantaFragment.kt`, `PlantaDetalleFragment.kt`, `PlantaFormFragment.kt`, `vista/registro/RegistroVisitaFragment.kt`, `vista/portafolio/PortafolioFragment.kt`, `PortafolioClienteFragment.kt`.
  - `firestore.rules`, `CLAUDE.md`, `tareas/manual-de-pruebas-ligero.md`, `tareas/estados.md`.

## Criterio de terminado
- Compila; sin `Long` ni `Double`; Firebase solo en `modelo/`.
- Una planta nueva con foto, creada como `admin` en un teléfono, se ve con su foto en el catálogo y en el detalle con otra cuenta (`maria`) y después de borrar los datos de la app.
- Un registro de visita con foto de antes y de después se ve en el Portafolio y en "Mi jardín" del cliente.
- Sin foto, todo sigue como antes (logo en las listas; tarjeta vacía en los formularios).
- Se reporta en `tareas/estados.md`.
