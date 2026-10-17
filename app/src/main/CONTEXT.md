# Contexto del proyecto: Triple Jardines

## Stack
- Kotlin, Android, minSdk 28, targetSdk 36
- Arquitectura MVVM: UI (Fragment + ViewModel) → Repository → DAO → Room
- Navegación: Navigation Component con un solo NavHostFragment en MainActivity
- Solo XML para las pantallas (sin Jetpack Compose)
- Librerías: Material 1.10.0, Fragment KTX, Navigation KTX

## Regla principal
Las pantallas se diseñan solo en XML. La lógica va en Kotlin.
- res/layout: solo estructura visual, sin lógica.
- ui/<modulo>/: Fragment (infla el XML, captura eventos) y ViewModel (estado y lógica de presentación).
- domain/: entidades puras, sin dependencias de Android.
- data/: DAO (acceso a Room), Repository (única fuente para el ViewModel), database/ (AppDatabase).

## Dependencias entre capas
UI → ViewModel → Repository → DAO → AppDatabase
La UI nunca llama a un DAO directamente.

## Convenciones de nombres
- Fragment: <Nombre>Fragment.kt, en ui/<modulo>/
- ViewModel: <Nombre>ViewModel.kt, en ui/<modulo>/
- Layout: fragment_<nombre>.xml, en res/layout/ (snake_case)
- IDs de vistas: prefijo por tipo (tvTitulo, etField, btnIngresar, tilUsuario, progressLogin)
- Strings visibles: en res/values/strings.xml, no hardcodeados (cuando se migren)
- Colores: en res/values/colors.xml, referenciados desde el tema

## Estructura de carpetas (ya creada)
app/src/main/java/com/example/triplejardines7/
├── data/database/, data/dao/, data/repository/
├── domain/
├── ui/<modulo>/
└── utils/