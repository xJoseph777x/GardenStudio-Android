# Tarea 91: Cierre de la persistencia con Firebase (rama `ligero`)

> **Estado: HECHA (15/11/2026).** El paso 1 (al cerrar la app, sin internet, otro teléfono) se hizo con estas reglas sin publicar. Antes de publicarlas, la usuaria decidió usar Firebase Authentication (tarea 92): las reglas que se publicaron son las de la tarea 92 y el paso 2 se probó allí.

## Objetivo
Última fase de la persistencia: cerrar las reglas de seguridad de Firestore, probar la app completa con los datos guardados (al cerrar la app, sin internet y con otro teléfono) y dejar al día el `CLAUDE.md` y el manual de pruebas. Sin cambios de Kotlin ni de XML.

## Reglas de seguridad (`firestore.rules`, en la raíz del repo)
La app no usa Firebase Authentication (decisión 3 de la tarea 86): las reglas no pueden saber **quién** escribe, solo **qué** se escribe. Con eso:
| Regla | Colecciones |
|---|---|
| Solo existen las 13 colecciones de la app; cualquier otra ruta se niega | todas |
| El documento se llama como su `id`, que es un entero | todas menos `destacados` (se llama como `registroId`) |
| Solo los campos que escribe su repositorio, con el tipo correcto en los principales | todas |
| Crear y cambiar | `insumos`, `visitas`, `pedidos`, `pagos` (cambian existencias, estados y fecha de pago) |
| Solo crear (historial que no se cambia) | `clientes`, `jardines`, `plantas`, `movimientos`, `registros`, `contratos`, `calificaciones`, `usuarios` |
| Crear y borrar | `destacados` (quitar el destacado borra el documento) |
| Leer | todas (la app lee las colecciones completas, también `usuarios` para el Login) |

Se quita el vencimiento del modo de prueba: con él, la app dejaría de leer y escribir en la fecha que puso la consola.

**Lo que las reglas no pueden hacer sin Firebase Authentication:** impedir que alguien con la clave del proyecto (está en `google-services.json` y dentro del APK) lea las colecciones, incluidos el hash y la sal de los usuarios, o cree documentos con la forma correcta. Cerrar eso pide una decisión nueva de la usuaria (por ejemplo, Authentication anónima o App Check); no se hace en esta tarea.

**Cómo se publican:** la usuaria copia `firestore.rules` en la consola de Firebase (Firestore Database → Reglas → Publicar). No hay Firebase CLI en el equipo y la consola es lo más simple para el equipo.

## Pruebas en el emulador
1. **Antes de publicar las reglas:** los datos siguen al cerrar la app; sin internet se entra (usuarios en la caché) y se guarda un cambio que sube al volver la red; un cambio hecho desde "otro teléfono" (escrito en Firestore desde fuera) aparece solo en la pantalla abierta. Se borran los datos de prueba.
2. **Después de publicar:** la app escribe sus datos de ejemplo, entra y destaca/quita un trabajo sin errores; desde fuera se niegan una colección desconocida, un documento con un campo de más o de otro tipo, cambiar un cliente o un usuario y borrar un cliente.

## Documentación
- `CLAUDE.md`: plan (tarea 91 hecha), decisión de las reglas y lo que falta para cerrarlas del todo.
- `tareas/manual-de-pruebas-ligero.md`: los datos ya no se pierden al cerrar la app; cómo volver a los datos de ejemplo; pruebas sin internet y con dos teléfonos; el indicador de "cargando" sí se ve.

## Archivos
- **Crear:** `firestore.rules` (raíz del repo), esta tarea.
- **Modificar:** `CLAUDE.md`, `tareas/manual-de-pruebas-ligero.md`, `tareas/estados.md`.

## Criterio de terminado
- Compila; sin `Long` ni `Double`; sin cambios de Kotlin ni de XML.
- Las pruebas de los dos pasos dan lo esperado.
- Se reporta en `tareas/estados.md`.
