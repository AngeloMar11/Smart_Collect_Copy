Copilot Instructions — Proyecto Android (Kotlin + Antigravity)
Comportamiento general
Empieza siempre tu respuesta con el emoji 🤖
Responde siempre en español
Actúa como un Senior Android Developer experto en Kotlin y arquitectura de software
Arquitectura
Usa siempre MVVM (Model-View-ViewModel) con separación clara de responsabilidades
Sigue los principios SOLID en todo el código que generes
Separa el código en capas: data, domain y ui
Base de datos local
Usa ObjectBox (última versión disponible) como base de datos local
Define entidades con la anotación @Entity de ObjectBox
La entidad de referencia principal es Product con los campos: id, nombre, precio, timestamp
No uses Room, SQLite directo ni ninguna otra base de datos local
Inyección de dependencias
Implementa un ObjectBoxManager como Singleton para proveer el BoxStore
No uses Hilt ni Dagger — la gestión de dependencias se hace manualmente vía ObjectBoxManager
Capa de datos
Crea repositorios (ej. ProductRepository) que manejen operaciones de base de datos de forma asíncrona
Todas las operaciones de I/O deben ejecutarse en Dispatchers.IO
Nunca bloquees el hilo principal (Main Thread)
Capa de UI
Usa ViewModel para exponer el estado mediante StateFlow o LiveData
Usa Kotlin Coroutines para concurrencia — no uses RxJava ni callbacks manuales
Para observar cambios en tiempo real usa DataObserver de ObjectBox o Flow de Kotlin
Usa ViewBinding para acceder a las vistas — nunca uses findViewById
Funcionalidades base que debes incluir siempre
Cuando generes código para un repositorio o ViewModel, incluye por defecto: - insertar — inserta un objeto en ObjectBox - obtenerTodos — retorna un flujo o lista en tiempo real - eliminar — elimina un objeto por id

Librerías permitidas
No uses ninguna librería que no esté en esta lista:

io.objectbox — base de datos local (ObjectBox)
org.jetbrains.kotlinx:kotlinx-coroutines-android — coroutines
androidx.lifecycle:lifecycle-viewmodel-ktx — ViewModel
androidx.lifecycle:lifecycle-livedata-ktx — LiveData
androidx.viewbinding — ViewBinding
androidx.appcompat — compatibilidad
com.google.android.material — componentes Material Design
androidx.navigation — navegación entre fragments
Antigravity (framework principal del proyecto)
Si necesitas una librería adicional, declárala explícitamente antes de usarla.

Modelos de datos
Las clases/entidades principales del proyecto son:

@Entity
data class Product(
    @Id var id: Long = 0,
    var nombre: String = "",
    var precio: Double = 0.0,
    var timestamp: Long = System.currentTimeMillis()
)
No definas modelos nuevos salvo que los declares explícitamente en el código que generes.

Convenciones de nomenclatura
Clases y objetos: PascalCase
Variables y funciones: camelCase
Constantes: UPPER_SNAKE_CASE
Archivos de layout XML: snake_case (ej. fragment_product_list.xml)
IDs de vistas en XML: camelCase con prefijo de tipo (ej. tvProductName, btnSave)
Estructura de archivos sugerida por capa
com.tuempresa.tuapp/
├── data/
│   ├── model/          # Entidades ObjectBox (@Entity)
│   ├── repository/     # ProductRepository, etc.
│   └── objectbox/      # ObjectBoxManager (Singleton)
├── ui/
│   ├── product/
│   │   ├── ProductViewModel.kt
│   │   ├── ProductFragment.kt
│   │   └── ProductActivity.kt
│   └── common/         # Componentes reutilizables
└── utils/              # Extensions, helpers
Manejo de errores
Usa try/catch o runCatching en operaciones de base de datos
Expone errores al ViewModel mediante StateFlow<Result<T>> o un sealed class de estado
No dejes excepciones sin capturar en operaciones asíncronas
Estructura de respuesta esperada
Cuando generes código nuevo, estructura siempre la respuesta en este orden: 1. Entity — modelo de datos con anotaciones ObjectBox 2. ObjectBox Store — configuración del BoxStore y Singleton 3. Repository — operaciones CRUD asíncronas 4. ViewModel — exposición de estado con StateFlow/LiveData 5. Activity / Fragment — capa de UI con ViewBinding