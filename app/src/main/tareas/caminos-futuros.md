# Caminos futuros (rama `ligero`)

> Anotado el 15/11/2026, al cerrar la sesión de las tareas 93 y 94. **No son tareas aprobadas**: son opciones para elegir después. Cuando la usuaria elija una, se escribe su tarea con el número que siga (95 en adelante) y se realiza.

Estado al anotarlas: tareas 86 a 94 hechas, en commit y en `origin/ligero` (`619aa52`). Reglas de Firestore publicadas.

| # | Camino | Por qué | Tamaño | Qué toca |
|---|---|---|---|---|
| 1 | **Pasar el manual de pruebas** (161 puntos) contra la rama base | La app ya está completa. Con las tareas 86 a 94 cambió mucho por dentro; una pasada completa confirma que se ve y funciona igual antes de presentarla. Lo pasa la usuaria y se corrigen las fallas que salgan | Lo hace la usuaria | `tareas/manual-de-pruebas-ligero.md` |
| 2 | **Reglas por rol para el personal** | Hoy cualquier Jardinero o Vendedor puede escribir en todos los módulos desde fuera de la app; solo el alta de usuarios está limitada al Administrador. Se puede limitar cada rol a lo que tiene en su menú (por ejemplo, que el Jardinero no cree pagos ni clientes y el Vendedor no registre visitas) | Mediano | Solo `firestore.rules` y pruebas desde fuera; la app ya oculta las tarjetas por rol |
| 3 | **Cerrar lo que el Cliente todavía lee** | `visitas`, `registros`, `calificaciones`, `movimientos` y `destacados` no tienen datos personales (solo ids, fechas, estados y comentarios), pero un Cliente puede leer los de otros clientes | Grande | Guardar `clienteId` en cada documento, migrar los que ya existen, filtrar las consultas del Cliente (`consultaDelCliente`) y ajustar las reglas |
| 4 | **"¿Olvidaste tu contraseña?"** | El botón del Login no hace nada desde la rama base. Los correos son inventados (`nombre@gardenstudio.app`), así que Firebase no puede mandar el correo de recuperación | Mediano | Pide una decisión de la usuaria antes: por ejemplo, que el Administrador cambie la contraseña, o pedir un correo real |

## Recomendación al anotarlas
- Primero la **1**: es lo que más vale antes de presentar la app.
- Si se sigue con código, la **2**: es la siguiente en seguridad y la más acotada.

## Otros pendientes anotados en las tareas
- **Datos de prueba en Firestore** (tarea 94): Pedro, Rosa Díaz (`clientes/4`), Luz Vega (`clientes/5`), Hugo Ruiz (`clientes/6`), la visita 1 registrada con su calificación 2 y la visita 6 cancelada. Se borran en la consola si no se quieren (y los contadores se dejan como están: nunca deben bajar).
