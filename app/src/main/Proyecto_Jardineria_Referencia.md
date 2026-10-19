# Proyecto App Jardinería y Viveros — Referencia Completa

> Documento maestro del proyecto. Contiene toda la información definida hasta ahora: estructura del sistema, módulos, reglas de modelado UML (diagrama de clases y casos de uso). Usar como fuente única de verdad en cada sesión de trabajo.

---

## PARTE 1 — ESTRUCTURA DEL SISTEMA

### 1.1 Descripción general

Aplicación móvil para centralizar la administración y operación de empresas de jardinería y viveros. Organiza el trabajo en módulos y roles de usuario, de modo que cada persona solo ve y usa las funciones que le corresponden.

### 1.2 Arquitectura: 3 capas

El sistema sigue una arquitectura de 3 capas reflejada en el diagrama de clases UML:

| Capa | Color en canvas | Contenido |
|---|---|---|
| UI (Interfaz de usuario) | Amarillo | Clases `MainMenu` y `UI_X`. Solo muestran pantallas y capturan datos. Sin lógica de negocio. |
| Lógica de negocio | Rosa / salmón | Entidades, Gestores, Clases de asociación. Contienen las reglas del negocio. |
| Persistencia | Azul claro | Clases `TablaX` y `ConexionBD`. Solo acceso a base de datos. |

**Regla de dependencia:** UI → Lógica de negocio → Persistencia. La UI nunca llama directamente a una TablaX.

### 1.3 Roles de usuario

Solo existen 4 roles. No se crearán roles nuevos. Dentro de cada módulo se subdividen por función para los diagramas de casos de uso.

| Rol | Descripción |
|---|---|
| Administrador | Control total: usuarios, catálogo, inventario, agenda, contratos, reportes. |
| Jardinero | Trabajo de campo: consulta agenda, registra visitas, actividades, insumos y fotos. |
| Vendedor | Atención a clientes: alta de clientes, pedidos, contratos y pagos. |
| Cliente | Consumo del servicio: catálogo, pedidos, historial, calificaciones, portafolio propio. |

### 1.4 Estructura de Persona (base compartida)

La clase `Persona` no maneja correo, teléfono y nombres como atributos simples. Se usan clases independientes:

- `Persona` → atributos base: `- iD_Persona`, `- curp`, `- rfc`, `- fechaNacimiento`, `- direccion`, `- codigoPostal`, `- sexo`, `- tipoPersona`. Referencias en negrita: `tablaPersona : TablaPersona()`, `tablaCorreo : TablaCorreo()`, `tablaTelefono : TablaTelefono()`
- `Correo` → `- iD_Correo`, `- iD_Persona`, `- correoElectronico`. Métodos: `agregarCorreo(iD_Persona)`, `eliminarCorreo(iD_Persona)`, `consultarCorreo(iD_Persona)`, `set()`, `get()`
- `Telefono` → `- iD_Telefono`, `- iD_Persona`, `- numeroTelefono`. Métodos: `agregarTelefono(iD_Persona)`, `eliminarTelefono(iD_Persona)`, `consultarTelefono(iD_Persona)`, `set()`, `get()`
- `Nombres` → `- iD_Persona`, `- nombre`, `- apellidoPaterno`, `- materno`. Métodos: `actualizarNombre(iD_Persona)`, `consultarNombre(iD_Persona)`, `set()`, `get()`

Cada una tiene su propia `TablaX` en la capa de persistencia. Esto permite múltiples correos y teléfonos por persona.

Las clases que representan un rol de persona (`Cliente`, `Usuario`) heredan de `Persona` mediante generalización.

---

## PARTE 2 — MÓDULOS DEL SISTEMA

El número exacto de módulos puede variar durante el desarrollo. Los siguientes están definidos hasta ahora junto con las mejoras aprobadas.

### Módulo 1 — Login y Roles

Controla el acceso al sistema. Valida credenciales y determina qué pantallas y funciones puede ver cada usuario según su rol.

**Clases:**
- UI: `UI_Login`
- Lógica: `GestorAutenticacion`, `Usuario`, `Rol`
- Persistencia: `TablaUsuario`, `TablaRol`

**Relaciones con otros módulos:** con todos, ya que sin autenticación no se accede a ningún módulo. El rol del usuario determina qué módulos son visibles.

---

### Módulo 2 — Dashboard

Panel de resumen operativo que muestra en tiempo real el estado general de la empresa.

**Muestra:** visitas del día, jardines pendientes, pagos vencidos, inventario con niveles bajos, servicios próximos, actividades pendientes.

**Mejora aprobada:** accesos directos (shortcuts) desde cada alerta hacia el módulo correspondiente. Ejemplo: si hay pago vencido, botón directo al estado de cuenta de ese cliente.

**Clases:**
- UI: `UI_Dashboard`
- Lógica: `GestorDashboard`
- Persistencia: no tiene tabla propia, consulta tablas de otros módulos.

**Relaciones con otros módulos:** Agenda de Visitas, Pagos y Contratos, Inventario. No genera datos propios, solo los consulta.

---

### Módulo 3 — Gestión de Clientes

Registro y administración de datos de cada cliente, sus jardines asociados, contratos activos y estado de cuenta.

**Clases:**
- UI: `UI_Cliente`
- Lógica: `GestorCliente`, `Cliente` (hereda de `Persona`)
- Persistencia: `TablaCliente`

**Relaciones con otros módulos:** Gestión de Jardines (un cliente tiene uno o más jardines), Pagos y Contratos (un cliente tiene contratos), Pedidos (un cliente hace pedidos).

---

### Módulo 4 — Gestión de Jardines

Registra las características físicas de cada jardín y guarda el historial completo de mantenimiento.

**Clases:**
- UI: `UI_Jardin`
- Lógica: `GestorJardin`, `Jardin`
- Persistencia: `TablaJardin`

**Relaciones con otros módulos:** Gestión de Clientes (cada jardín pertenece a un cliente), Agenda de Visitas (las visitas se programan sobre un jardín), Registro de Visitas (cada visita genera historial en el jardín), Portafolio (las fotos del jardín alimentan el portafolio).

---

### Módulo 5 — Catálogo de Plantas

Administra el catálogo de especies disponibles con toda su información: nombre, foto, precio, disponibilidad, cuidados, riego, poda y fertilización.

**Mejora pendiente de decisión:** campo de temporada o estacionalidad por planta.

**Clases:**
- UI: `UI_Planta`
- Lógica: `GestorCatalogo`, `Planta`
- Persistencia: `TablaPlanta`

**Relaciones con otros módulos:** Inventario (disponibilidad de planta depende del stock), Pedidos (los clientes piden plantas del catálogo).

---

### Módulo 6 — Inventario

Controla existencias de todos los insumos: plantas, macetas, tierra, herramientas y fertilizantes. Genera alertas automáticas cuando un producto baja de su nivel mínimo.

**Mejora aprobada:** historial de movimientos de inventario. No solo el stock actual, sino quién consumió qué, cuándo y en qué visita. Útil para detectar mermas o usos excesivos.

**Clases:**
- UI: `UI_Inventario`
- Lógica: `GestorInventario`, `Insumo`, `TipoInsumo`
- Persistencia: `TablaInsumo`, `TablaTipoInsumo`

**Relaciones con otros módulos:** Catálogo de Plantas (disponibilidad), Registro de Visitas (cada visita consume insumos y descuenta del inventario automáticamente), Reportes.

---

### Módulo 7 — Agenda de Visitas

Organiza y programa las visitas de mantenimiento asignando jardinero, jardín, fecha, hora y zona. Permite filtrar por zona y reasignar visitas.

**Clases:**
- UI: `UI_Visita`
- Lógica: `GestorAgenda`, `Visita`
- Persistencia: `TablaVisita`

**Relaciones con otros módulos:** Gestión de Jardines (la visita es sobre un jardín), Gestión de Clientes (indirectamente a través del jardín), Registro de Visitas (la agenda genera la visita que luego el jardinero registra), Valoración de Jardineros (al concluir una visita agendada se dispara la calificación).

---

### Módulo 8 — Registro de Visitas

M�dulo que usa el jardinero en campo. Desde su dispositivo registra actividades realizadas, insumos utilizados, observaciones y fotografías antes/después del servicio.

**Mejora aprobada:** checklist configurable por tipo de servicio (poda, riego, fertilización, etc.) en lugar de solo campo de texto libre. Estandariza el trabajo y facilita reportes.

**Clases:**
- UI: `UI_RegistroVisita`
- Lógica: `GestorRegistroVisita`, `RegistroVisita`, `InsumoUtilizado` (clase de asociación), `Fotografia`
- Persistencia: `TablaRegistroVisita`, `TablaInsumoUtilizado`, `TablaFotografia`

**Relaciones con otros módulos:** Agenda de Visitas (cada registro corresponde a una visita agendada), Inventario (descuenta automáticamente los insumos utilizados), Portafolio (las fotos quedan vinculadas al jardín), Valoración de Jardineros (al cerrar el registro se notifica al cliente para calificar).

---

### Módulo 9 — Pedidos

Gestiona los pedidos de plantas que hacen los clientes. Registra qué plantas piden, en qué cantidad y hace seguimiento del estado del pedido.

**Clases:**
- UI: `UI_Pedido`
- Lógica: `GestorPedido`, `Pedido`, `DetallePedido` (clase de asociación)
- Persistencia: `TablaPedido`, `TablaDetallePedido`

**Relaciones con otros módulos:** Catálogo de Plantas (se piden plantas del catálogo), Gestión de Clientes (el pedido pertenece a un cliente), Inventario (un pedido despachado descuenta stock), Pagos y Contratos (un pedido genera un pago).

---

### Módulo 10 — Pagos y Contratos

Administra los contratos de servicio mensual de cada cliente y el registro de todos los pagos: mensualidades, servicios adicionales y compras de plantas. Controla adeudos.

**Clases:**
- UI: `UI_Contrato`, `UI_Pago`
- Lógica: `GestorContrato`, `GestorPago`, `Contrato`, `Pago`
- Persistencia: `TablaContrato`, `TablaPago`

**Relaciones con otros módulos:** Gestión de Clientes (contrato y pagos son de un cliente), Pedidos (una compra de plantas genera un pago), Reportes (ingresos y adeudos).

---

### Módulo 11 — Valoración de Jardineros

Al concluir cada visita el cliente recibe una notificación para calificar el servicio (1 a 5 con comentario opcional). El administrador consulta el ranking y el historial de cada jardinero.

**Clases:**
- UI: `UI_Calificacion`
- Lógica: `GestorCalificacion`, `Calificacion`
- Persistencia: `TablaCalificacion`

**Relaciones con otros módulos:** Registro de Visitas (la calificación se dispara al cerrar una visita), Agenda de Visitas (la calificación está vinculada a una visita específica), Reportes (el ranking de jardineros puede aparecer en reportes de desempeño).

---

### Módulo 12 — Portafolio de Trabajos

Organiza visualmente las fotografías antes/después agrupadas por jardín y tipo de servicio. El administrador puede destacar trabajos para mostrar a clientes potenciales.

**Mejora aprobada:** el cliente puede consultar el portafolio de su propio jardín desde su perfil, no solo el catálogo general. Da transparencia y valor al servicio.

**Clases:**
- UI: `UI_Portafolio`
- Lógica: `GestorPortafolio`, `Portafolio`
- Persistencia: `TablaPortafolio`

**Relaciones con otros módulos:** Registro de Visitas (las fotos vienen de ahí), Gestión de Jardines (el portafolio se organiza por jardín).

---

### Módulo 13 — Reportes

Genera consultas consolidadas sobre la operación: jardines atendidos, visitas realizadas, ingresos, inventario, actividad de jardineros y servicios pendientes. No genera datos propios.

**Clases:**
- UI: `UI_Reportes`
- Lógica: `GestorReportes`
- Persistencia: no tiene tabla propia. Consulta directamente `TablaJardin`, `TablaVisita`, `TablaPago`, `TablaInsumo`, `TablaUsuario`.

**Relaciones con otros módulos:** con todos los módulos de datos.

---

## PARTE 3 — REGLAS DE MODELADO UML

### 3.1 Relaciones permitidas

Solo existen dos tipos de relaciones. Todo lo demás (dependencia, realización, agregación, composición) está prohibido.

| Tipo | Notación | Cuándo usarla |
|---|---|---|
| Asociación | Línea sólida sin flecha | Cuando una clase referencia a otra. Siempre bidireccional visualmente. |
| Generalización | Línea sólida con triángulo hueco apuntando a la superclase | Solo para herencia real. En este proyecto: `Cliente` y `Usuario` heredan de `Persona`. |

---

### 3.2 Diagrama de clases — Estructura de una clase (tabla UML)

Tres secciones obligatorias en este orden:

1. **Nombre** — singular, encabezado turquesa/cyan en todas las capas
2. **Atributos**
3. **Métodos**

Si una sección no tiene contenido, se deja en blanco pero nunca se omite.

Todas las clases deben tener atributos Y métodos completos. Ninguna clase puede tener una sección vacía salvo `MainMenu` en atributos.

---

### 3.3 Reglas de atributos

- **Datos simples** → con guion, sin tipo primitivo. Ejemplo: `- iD_Cliente`, `- fechaRegistro`, `- estadoCliente`
- **Referencias a objetos** → en negrita, sin guion, con tipo instanciado. Ejemplo: `tablaCliente : TablaCliente()`
- Nunca se escriben tipos primitivos (String, int, boolean, etc.) junto a los atributos simples.

---

### 3.4 Reglas de métodos

- Sin tipo de retorno, solo nombre y paréntesis. Ejemplo: `registrarCliente()`
- Parámetros solo cuando son necesarios para identificar la operación. Ejemplo: `consultarCliente(iD_Cliente)`
- Todos en camelCase
- `set()` y `get()` van al final, solo en clases entidad de la capa lógica
- Gestores y clases UI no llevan `set()` ni `get()`

---

### 3.5 Reglas por tipo de clase

#### MainMenu (UI)
- Atributos: sección vacía (única excepción permitida)
- Métodos: `main()` con llaves `{}` e indentación interna listando los `navegarModuloX()`

#### UI_X (UI)
- Atributos: solo la referencia al objeto lógico correspondiente, sin guion, sin negrita. Ejemplo: `cliente : Cliente()`
- Métodos: `mostrarFormularioX()`, `capturarX()`, `mostrarListaX()`. Sin `set()`/`get()`

#### Entidades (capa lógica)
- Atributos: datos simples con guion y sin tipo. Referencias a tablas en negrita con paréntesis.
- Métodos: operaciones propias del dominio + `set()` y `get()` al final
- Si representa un rol de persona → generalización hacia `Persona`

#### Gestores (capa lógica)
- Atributos en negrita: referencia al objeto entidad y a su tabla. Ejemplo: `cliente : Cliente()` y `tablaCliente : TablaCliente()`
- Métodos: registrar, consultar, actualizar, eliminar y específicos del módulo. Sin `set()`/`get()`

#### TablaX (capa de persistencia)
- Atributos: solo `conexionBD : ConexionBD` en negrita, sin guion
- Métodos: insertar, actualizar, eliminar, consultar + especializados si aplica. Sin negrita. Sin `set()`/`get()`

#### ConexionBD (capa de persistencia)
- Atributos: `url`, `usuario`, `contraseña`, `conexion`. Todos en negrita, sin guion
- Métodos: `abrirConexion()`, `cerrarConexion()`, `getConexion()`. Todos en negrita
- Única clase sin prefijo de módulo. Una sola instancia en todo el diagrama

---

### 3.6 Relaciones entre módulos en el diagrama de clases

- Una línea de asociación entre módulos existe cuando una clase tiene en sus atributos (en negrita) una referencia a una clase de otro módulo.
- Las líneas se dibujan en la capa de lógica de negocio, entre las entidades involucradas.
- En la capa UI no existen líneas entre módulos.
- En la capa de persistencia todas las `TablaX` se asocian únicamente hacia `ConexionBD`, sin ninguna línea entre tablas.
- La generalización ocurre cuando una clase representa un rol de persona: apunta con triángulo hueco hacia `Persona`.

---

### 3.7 Diagrama de casos de uso — Elementos

| Elemento | Regla |
|---|---|
| Actor | Figura de persona (palito). Nombre del rol debajo. Fuera del recuadro del sistema. |
| Caso de uso | Óvalo con texto en infinitivo siempre (verbo + objeto). Ejemplo: `Registrar Cliente`, `Consultar Catálogo` |
| Sistema | Recuadro redondeado que contiene todos los óvalos. |
| Relación | Línea simple sin flecha entre actor y óvalo. Sin `<<include>>` ni `<<extend>>`. |
| Nomenclatura | Siempre infinitivo. Correcto: `Registrar Cliente`. Incorrecto: `Registro Cliente`, `Reporta Siniestro` |

---

### 3.8 Diagrama de casos de uso — Organización

- Un diagrama de casos de uso por módulo funcional, no uno general con todos los actores.
- Los 4 roles base son: Administrador, Jardinero, Vendedor, Cliente. No se crean roles nuevos.
- Dentro de cada módulo solo aparecen los actores que tienen acción en ese módulo.
- Los actores se subdividen por función dentro del módulo para dejar claro qué hace cada parte de la app.
- El número de módulos no está fijo; puede variar durante el desarrollo.
- Cada diagrama debe ser simple y legible: una función por óvalo, sin saturar el recuadro del sistema.

---

## PARTE 4 — RESUMEN DE REGLAS CRÍTICAS

| Correcto | Incorrecto |
|---|---|
| `tablaCliente : TablaCliente()` en negrita | `- tablaCliente : TablaCliente()` con guion y sin negrita |
| `- iD_Cliente` sin tipo | `- iD_Cliente : String` con tipo primitivo |
| `conexionBD : ConexionBD` en negrita sin guion | `- conexionBD : ConexionBD` con guion |
| `Registrar Cliente` en infinitivo | `Registro Cliente` en sustantivo |
| Línea sin flecha en asociación | Línea con flecha en asociación |
| Triángulo hueco en generalización | Flecha abierta en generalización |
| `set()` y `get()` solo en entidades | `set()` y `get()` en gestores o UI |
| Un diagrama de casos de uso por módulo | Un solo diagrama con todo |
| Todas las clases con atributos Y métodos completos | Clase con métodos pero sin atributos o viceversa |
| `GestorX` con referencia a entidad y tabla en negrita | `GestorX` sin atributos |
| `main(){}` con navegarModuloX() indentados dentro | `main()` como método simple sin llaves |

---

## PARTE 5 — ESTADO ACTUAL DEL TRABAJO EN CANVA

**Diseño activo:** "Diagrama de clases" (ID: DAHVH8Ep7cY)

**Módulo 1 — Login y Roles: EN PROGRESO**
- Clases colocadas: `UI_Login`, `GestorAutenticacion`, `Usuario`, `Rol`, `TablaUsuario`, `TablaRol`
- Pendiente: ajuste de posiciones, líneas de asociación entre clases y líneas de asociación hacia `ConexionBD`
- `ConexionBD` aún no colocada en canvas

**Módulos 2 al 13: PENDIENTES**

**Persona y clases auxiliares (Correo, Telefono, Nombres): PENDIENTES**
