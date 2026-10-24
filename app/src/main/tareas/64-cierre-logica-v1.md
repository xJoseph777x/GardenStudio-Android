# Tarea 64: Fase 5, cierre de la lógica v1

## Objetivo
Fase 5 de la etapa lógica: limpieza final. Revisar que no queden accesos ni marcas temporales y quitar lo que sobró de las etapas anteriores, sin cambiar el comportamiento de la app. Con esta tarea la etapa lógica v1 queda cerrada; sigue la versión 2 (Room y diseño final).

Hallazgos de la revisión (23/10/2026):
- `grep "TEMPORAL\|dev_\|action_dev\|btnDev"` en `java/` y `res/`: **0**. No quedan accesos TEMPORAL-DISEÑO ni repositorios temporales.
- Lint (`./gradlew :app:lintDebug`): 0 errores y 37 avisos:
  - 10 recursos sin uso: 8 colores de la plantilla de Android Studio o de la etapa de diseño, y los textos `create_account` y `login_bienvenida`.
  - `contrato_servicio` debería ser plural: con 1 visita al mes dice "1 visitas al mes".
  - `Uri.parse` en `ui/Fotos.kt`: lint sugiere `String.toUri()` de KTX.
  - Los demás avisos (versiones de dependencias y de Gradle, `targetSdk`, ícono monocromo, alineación de líneas base, pesos anidados, sobredibujo) son de configuración o de diseño: no se tocan aquí.
- Comentarios que ya no son ciertos después de la fase 4 (dicen "hasta la fase 4" o "en la fase 4 se abrirá").

## Archivos a crear
- tareas/64-cierre-logica-v1.md

## Archivos a modificar
- res/values/colors.xml (quitar `purple_200`, `purple_500`, `teal_700`, `red_200`, `red_500`, `green_500`, `background_color` y `error_color`)
- res/values/strings.xml (quitar `create_account` y `login_bienvenida`; `contrato_servicio` pasa a `<plurals>`)
- Módulo 10: java/.../ui/contrato/ContratoFragment.kt (plural del servicio)
- Módulo 3: java/.../ui/cliente/ClienteDetalleFragment.kt (plural del servicio), ClienteDetalleViewModel.kt (comentario); res/layout/fragment_cliente_detalle.xml (comentario)
- java/.../ui/Fotos.kt (`toUri()`)
- Comentarios: java/.../domain/Insumo.kt, Jardinero.kt, RegistroVisita.kt; java/.../ui/portafolio/PortafolioClienteViewModel.kt
- CLAUDE.md, tareas/estados.md

## Requisitos
- Sin cambios de comportamiento, salvo el texto de 1 visita al mes ("1 visita al mes").
- Después de quitar los recursos, compilar y volver a correr lint: 0 errores y sin `UnusedResources` ni `PluralsCandidate`.
- `CLAUDE.md`: fase 5 terminada; etapa lógica v1 cerrada; siguiente, la versión 2.

## Restricciones
- No se tocan versiones de librerías, Gradle ni `targetSdk` (requieren aprobación).
- No se borran los datos de ejemplo (`DATOS-EJEMPLO`): se borran antes de publicar.
- Los permisos dentro de cada pantalla y la confirmación de los roles siguen pendientes (decisiones abiertas de `CLAUDE.md`).
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos.
- Lint: 0 errores; sin avisos de recursos sin uso ni de plurales.
- En el emulador: un contrato con 1 visita al mes dice "1 visita al mes"; el resto de la app se ve igual.
