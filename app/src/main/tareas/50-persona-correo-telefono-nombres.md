# Tarea 50: Persona, Correo, Telefono y Nombres

## Objetivo
Fase 0, último paso. Crear en `domain/` la base compartida de la referencia (sección 1.4): `Persona` y sus clases aparte `Correo`, `Telefono` y `Nombres`. `Cliente` (módulo 3, fase 1) y `Usuario` (módulo 1, fase 4) la usarán al conectarse.

## Archivos a crear
- java/.../domain/Persona.kt
- java/.../domain/Nombres.kt
- java/.../domain/Correo.kt
- java/.../domain/Telefono.kt
- tareas/50-persona-correo-telefono-nombres.md

## Archivos a modificar
- CLAUDE.md (estado de la fase 0 y notas para el módulo 3)
- tareas/estados.md

## Requisitos

### Persona
- `sealed interface Persona`: una persona es `Cliente` o `Usuario`, nunca las dos (decisión del 23/10/2026). `sealed` hace que el compilador solo acepte esas clases dentro de `domain/`.
- Propiedades (referencia, sección 1.4): `id`, `tipoPersona`, `nombres`, `curp`, `rfc`, `fechaNacimiento`, `sexo`, `direccion`, `codigoPostal`, `correos` y `telefonos` (varios por persona).
- `enum class TipoPersona { CLIENTE, USUARIO }`: el `tipoPersona` de la referencia. Cada clase hija devuelve el suyo. En la versión 2 es la columna que distingue el registro en `TablaPersona`.
- `enum class Sexo { MASCULINO, FEMENINO }`: las dos opciones del alta de cliente (tarea 16).
- Opcionales (`null`): `curp`, `rfc`, `fechaNacimiento` y `sexo`. Cuáles son obligatorios se decide en el alta de cliente (módulo 3).
- `fechaNacimiento` con `LocalDate` (`java.time`, regla de datos).
- Reglas de formato en `Persona.Companion`: `curpValida` (18 caracteres con el formato oficial), `rfcValido` (12 para persona moral o 13 para persona física) y `codigoPostalValido` (5 dígitos).

### Nombres
- `data class Nombres(nombre, apellidoPaterno, apellidoMaterno)`; `apellidoMaterno` puede ir vacío.
- `nombreCompleto`: los tres unidos con espacios, sin espacios dobles si falta el materno.
- Sin `iD_Persona`: va dentro de la `Persona` a la que pertenece (en la versión 2 se guarda con ese id).

### Correo y Telefono
- `data class Correo(id, personaId, correoElectronico)` y `data class Telefono(id, personaId, numeroTelefono)`, como en la referencia (`iD_Correo`, `iD_Persona`, ...). Ids `Long` (regla de datos).
- `id = 0` y `personaId = 0` mientras no se hayan guardado; el repositorio asigna los ids.
- `Correo.esValido(texto)`: formato `usuario@dominio.ext` con una expresión regular propia (sin `android.util.Patterns`, para que `domain/` no dependa de Android).
- `Telefono.esValido(texto)`: 10 dígitos (México); se aceptan espacios y guiones al escribirlo. `Telefono.normalizar(texto)` deja solo los dígitos.
- Las operaciones de la referencia (`agregarCorreo`, `eliminarCorreo`, `consultarCorreo`, etc.) son del repositorio (`GestorCliente`/`GestorUsuario`), no de la entidad: se crean al conectar cada módulo.

## Restricciones
- No cambiar `Cliente` ni sus pantallas: `Cliente` implementa `Persona` en la tarea del módulo 3, junto con su repositorio en memoria y el alta.
- Sin dependencias de Android en `domain/`.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos.
- `domain/` no importa `android.*`.
