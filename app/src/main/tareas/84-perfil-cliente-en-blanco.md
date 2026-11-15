# Tarea 84: Perfil del cliente con el estado derivado (rama `ligero`)

## Falla posible
`PerfilClienteViewModel` repite el patrón que dejó en blanco el Resumen del día (tarea 83). Guarda el estado a mano (`estado.value = ...`) dentro de `mostrarCliente`, que se ejecuta cuando el `MediatorLiveData` del cliente recibe la sesión. Ese `MediatorLiveData` se activa cuando el DataBinding se suscribe a `nombre`, pero `fragment_perfil_cliente.xml` lee antes `isLoading`, `hasError` y `hasCliente` (líneas 43, 54 y 64). Como el cambio de estado llega mientras el binding se suscribe a otro dato, `hasCliente` se puede quedar en `false` y el perfil, sin datos.

## Cambio
`vistamodelo/cliente/PerfilClienteViewModel.kt`: el estado se deriva del cliente (`cliente.map { if (it == null) ERROR else CON_DATOS }`) en vez de asignarse, igual que en `DashboardViewModel`. `mostrarCliente` solo guarda el cliente encontrado. No cambian el XML ni el comportamiento: con cliente se ve el perfil, con una cuenta sin cliente se ve el error y, sin sesión, se va al Login.

## Qué no se hace
- No se tocan los otros ViewModels que asignan el estado: llaman a `mostrarX(id)` desde el Fragment antes de que el binding se suscriba, así que no tienen esta falla. Reportes ya se probó (tarea 83).
- Sin cambios de XML.

## Archivos a modificar
- `vistamodelo/cliente/PerfilClienteViewModel.kt`
- `tareas/estados.md`

## Criterio de terminado
- `./gradlew :app:assembleDebug` compila.
- `PerfilClienteViewModel` ya no asigna `estado.value`.
- Sin `Long` ni `Double`; `vistamodelo/` no importa de `vista/`.
- Con `maria` / `CONTRASEÑA_EJEMPLO`, Mi perfil muestra el nombre, el correo, el teléfono, la dirección y los seis accesos (prueba en el emulador).
- Se reporta en `tareas/estados.md`.
