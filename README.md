# Garden Studio

App Android nativa en Kotlin para gestionar servicios de jardinería y viveros: clientes, jardines, catálogo de plantas, inventario, agenda y registro de visitas, pedidos, pagos y contratos, valoración de jardineros, portafolio, reportes, mensajes y avisos. Tiene 4 roles: **Administrador, Jardinero, Vendedor y Cliente**, y cada rol ve solo lo que le corresponde.

> **Estado:** versión terminada (rama principal). Las funciones de las tareas 95 a 98 (fotos en Firestore, visitas automáticas del contrato, mensajes y avisos) están implementadas; sus pruebas en el emulador con las reglas publicadas quedaron pendientes según `tareas/estados.md`.

## Cómo se trabajó: desarrollo dirigido con un agente de IA

El proyecto se construyó con **Claude Code** como agente de programación, de forma ordenada y bajo especificación de las autoras y autores, no improvisada:

- **Documento maestro del dominio:** [`app/src/main/Proyecto_Jardineria_Referencia.md`](app/src/main/Proyecto_Jardineria_Referencia.md). Roles, módulos, clases y reglas del UML; es la fuente de verdad.
- **Reglas permanentes del agente:** [`app/src/main/CLAUDE.md`](app/src/main/CLAUDE.md). Prioridad numerada entre reglas, arquitectura, tipos de datos permitidos, decisiones aprobadas con fecha y reglas de trabajo (por ejemplo: "hacer solo lo que indica la tarea", "no tocar archivos fuera de la lista", "no hacer commits ni push sin que se pida").
- **Una tarea por cambio:** [`app/src/main/tareas/`](app/src/main/tareas). Más de 90 tareas numeradas, cada una con problema, decisiones, archivos y verificación.
- **Bitácora de estado:** `tareas/estados.md` registra, tarea por tarea, qué archivos se crearon, modificaron o eliminaron, las decisiones y las desviaciones; `manual-de-pruebas-ligero.md` guía las pruebas manuales en el emulador.
- **Etapas:** diseño de pantallas (maquetas), lógica en memoria, reescritura de la arquitectura (rama `ligero`), persistencia con Firebase y uso real.
- **Las autoras y autores deciden y prueban:** definen el dominio y aprueban cada decisión, y el agente implementa dentro de esas reglas.

`CLAUDE.md` y `tareas/` se dejan en el repositorio a propósito, para que se vea el proceso.

## Tecnologías

| Área | Detalle |
|------|---------|
| Lenguaje | Kotlin 2.2 |
| Plataforma | Android (minSdk 28, targetSdk 36), AGP 9.2 |
| Interfaz | Layouts XML con **DataBinding** (sin lógica en el XML), Material 3 |
| Arquitectura | MVVM con carpetas `vista`, `vistamodelo` y `modelo` |
| Navegación | Navigation Component |
| Datos | **Cloud Firestore** con caché local |
| Autenticación | **Firebase Authentication** (correo y contraseña) con reglas de seguridad por rol (`firestore.rules`) |
| Estado | LiveData / ViewModel |

## Seguridad

- Las reglas de Firestore (`firestore.rules`) restringen la lectura y escritura según el rol. Quien crea una cuenta desde el Login siempre es **Cliente**, y el Cliente solo lee sus propios datos.
- Las contraseñas las guarda Firebase Authentication; la app no las almacena.
- El archivo `google-services.json` de cada proyecto de Firebase **no se incluye** en el repositorio.

## Cómo ejecutarlo

Necesitas Android Studio y un proyecto propio de Firebase:

1. Crea un proyecto en [Firebase Console](https://console.firebase.google.com/) y registra una app Android con el paquete `com.example.triplejardines7`.
2. Activa **Cloud Firestore** y **Authentication** (proveedor correo y contraseña).
3. Descarga `google-services.json` y colócalo en `app/` (hay un ejemplo en `app/google-services.json.example`).
4. Publica las reglas de `firestore.rules`.
5. Compila:

```bash
./gradlew :app:assembleDebug
```

Para crear el primer usuario administrador hay que crear su cuenta y su documento `usuarios/<uid>` con rol `ADMINISTRADOR` desde la consola de Firebase; después el resto se gestiona desde la app.

## Módulos

1. Login y roles · 2. Dashboard · 3. Clientes · 4. Jardines · 5. Catálogo de plantas · 6. Inventario · 7. Agenda de visitas · 8. Registro de visitas · 9. Pedidos · 10. Pagos y contratos · 11. Valoración de jardineros · 12. Portafolio · 13. Reportes. Además: mensajes entre el Cliente y el personal, y avisos del sistema.

## Autores

- **Joseph** ([@xJoseph777x](https://github.com/xJoseph777x))
- **[@yare-por15](https://github.com/yare-por15)**
