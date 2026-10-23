# Tarea 48: Nombre y logo oficiales (Garden Studio)

## Objetivo
La app se llama oficialmente **Garden Studio** (decisión de la usuaria, 23/10/2026). Se cambian los títulos visibles en la app y se aplica el logo oficial (`res/drawable/logo.jpg`) donde la app usaba el icono de la plantilla.

**No cambia:** el repositorio (`TripleJardines7`), la carpeta del proyecto, `rootProject.name`, el paquete `com.example.triplejardines7`, el `applicationId` ni el nombre del tema (`Theme.TripleJardines7`). Son nombres internos y cambiarlos rompería el historial y la instalación.

## Archivos a modificar
- res/values/strings.xml (`app_name`, `login_titulo`, `login_bienvenida`, `login_subtitulo`)
- res/values/colors.xml (color de fondo del logo)
- res/layout/fragment_login.xml (`ivLogo`)
- res/layout/item_planta.xml (`ivFoto`, imagen provisional)
- res/mipmap-anydpi/ic_launcher.xml
- res/mipmap-anydpi/ic_launcher_round.xml
- res/drawable/ic_launcher_foreground.xml (el logo con margen para el icono adaptable)
- CLAUDE.md (nombre de la app)
- tareas/estados.md

## Archivos a crear
- tareas/48-nombre-y-logo-garden-studio.md

## Archivos a eliminar
- res/drawable/logo.xml: vector de la plantilla inicial, sin uso. Tiene el mismo nombre de recurso que `logo.jpg` (`@drawable/logo`) y Android no compila con dos recursos iguales.
- res/drawable/ic_launcher_background.xml: fondo de la plantilla; se cambia por un color.
- res/mipmap-*dpi/ic_launcher.webp e ic_launcher_round.webp (10 archivos): iconos de la plantilla para Android 7 o anterior. Con `minSdk 28` nunca se usan; el icono sale de `mipmap-anydpi`.

## Requisitos
- Textos: `app_name` = "Garden Studio"; `login_titulo` = "Garden Studio"; `login_bienvenida` y `login_subtitulo` = "Bienvenido a Garden Studio".
- Icono de la app (adaptable):
  - Fondo: color `logo_fondo` (#F9F9F7, el blanco del fondo del logo, medido en sus esquinas).
  - Frente: `logo.jpg` con 18dp de margen por lado (72dp de 108dp). El círculo del logo (80% de la imagen, unos 58dp) queda dentro de la zona segura de 66dp que ningún launcher recorta.
  - Sin capa `monochrome`: un JPG no tiene transparencia y en los iconos temáticos de Android 13 saldría un cuadro sólido. Sin esa capa, el launcher muestra el icono a color.
- Login: `ivLogo` con `@drawable/logo`.
- Catálogo: `ivFoto` de cada fila con `@drawable/logo` como imagen provisional, hasta que el módulo 5 cargue la foto de la planta. Después queda como imagen para las plantas sin foto.

## Restricciones
- No cambiar los colores del tema: el diseño se afina después de la lógica v1.
- No hacer commits.

## Criterio de terminado
- Compila sin errores ni avisos nuevos.
- `grep "ic_launcher"` en `res/layout` no encuentra nada.
- En el emulador: el icono y el nombre bajo el icono son los de Garden Studio, y el Login muestra el logo.
