# Contexto del proyecto: Triple Jardines

## Stack
- Kotlin, Android, minSdk 28, targetSdk 36
- Arquitectura MVVM con tres carpetas: ui/, data/, domain/
- Navegación: Navigation Component con un solo NavHostFragment en MainActivity
- UI: XML con DataBinding estricto (dataBinding = true)
- Librerías: Material 1.10.0, Fragment KTX, Navigation KTX, Lifecycle (LiveData/ViewModel)

## Regla principal
Las pantallas se diseñan en XML con DataBinding. La lógica de negocio y el estado van en Kotlin.
- res/layout: estructura visual y enlaces con @{...} hacia el ViewModel. Sin lógica de negocio.
- ui/<modulo>/: Fragment (infla el layout, asigna binding.viewModel y lifecycleOwner, gestiona navegación) y ViewModel (estado en LiveData y lógica de presentación).
- data/: Repository (única fuente para el ViewModel), dao/ (acceso a Room), database/ (AppDatabase).
- domain/: entidades puras, sin dependencias de Android.

## Dependencias entre capas
UI → ViewModel → Repository → DAO → AppDatabase
- La UI nunca llama a un DAO directamente.
- Los ViewModels reciben sus dependencias por constructor.
- Las factories de ViewModel viven dentro del Fragment de su módulo (clase anidada Factory).
- ui/AppModule.kt es el único lugar que instancia repositorios.

## DataBinding
- Solo se enlazan propiedades del ViewModel (LiveData o StateFlow convertido) y listeners simples.
- No se escriben cálculos complejos ni consultas en el XML.
- Cada layout tiene su variable `viewModel` declarada en `<data>`.
- Los eventos de un solo uso (navegación, mensajes) se manejan en el Fragment, no en el XML.
- Excepción: los textos de error se traducen en el Fragment mientras no exista un BindingAdapter aprobado.

## Convenciones de nombres
- Fragment: <Nombre>Fragment.kt, en ui/<modulo>/
- ViewModel: <Nombre>ViewModel.kt, en ui/<modulo>/
- Layout: fragment_<nombre>.xml, en res/layout/ (snake_case)
- IDs de vistas: prefijo por tipo (tvTitulo, etUsuario, btnIngresar, tilUsuario, progressLogin)
- Textos visibles: en res/values/strings.xml, nunca hardcodeados
- Colores: en res/values/colors.xml, referenciados desde el tema

## Reglas de código
- Evento de un solo uso para navegación (clase Event en ui/).
- Sin Context dentro de ViewModels.
- Sin pruebas ni librerías extra sin aprobación.