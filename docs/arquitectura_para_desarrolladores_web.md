# SmartCollect — Guía de Arquitectura para Desarrolladores sin Experiencia Móvil

> Si vienes del mundo web (React, Vue, Node, Laravel, Django) y nunca tocaste Android,
> esta guía te explica cómo funciona todo usando analogías que ya conoces.

---

## 1. ¿Qué es Android y en qué se diferencia de web?

| Concepto Web                   | Equivalente Android              | Diferencia clave                                      |
|--------------------------------|----------------------------------|-------------------------------------------------------|
| Página HTML                    | Activity / Fragment              | No hay URL, la navegación es en memoria               |
| Componente React/Vue           | Fragment                         | Tiene ciclo de vida propio (onCreate, onResume, etc.) |
| Router (React Router, Vue Router) | Navigation Component          | Un XML define las rutas, no código JS                 |
| Estado global (Redux, Vuex)    | ViewModel + StateFlow            | Sobrevive rotación de pantalla, no recarga de página  |
| `fetch()` / axios              | Coroutines + Repository          | Async/await de Kotlin, no Promises                    |
| LocalStorage / IndexedDB       | ObjectBox (base de datos local)  | BD embebida, sin servidor, sin SQL                    |
| CSS / Tailwind                 | XML de layouts + Material Design | Diseño declarativo pero con sistema de constraints    |
| `npm install`                  | `implementation(...)` en Gradle  | Gradle es el gestor de dependencias                   |
| `npm run build`                | `./gradlew assembleDebug`        | Genera un APK, no un bundle de JS                     |

---

## 2. ¿Qué hace esta app?

**SmartCollect** es una app de cobranzas para agentes de campo. El flujo principal:

```
Login → Dashboard (tareas del día)
      → Lista de Clientes
        → Detalle de Cliente
          → Cobrar Facturas
            → Registrar Pago (efectivo/cheque)
              → Generar Reporte con firma digital
                → Imprimir documento
```

También tiene módulos secundarios:
- **Pagarés** — buscar y registrar devoluciones de pagarés
- **Impresiones** — reimprimir comprobantes
- **Perfil** — editar datos del usuario

---

## 3. Arquitectura: MVVM en 3 capas

La arquitectura es **MVVM** (Model-View-ViewModel). Es el patrón estándar de Android.
Si conoces el patrón MVC o Clean Architecture de web, esto te resultará familiar.

```
┌─────────────────────────────────────────────────────┐
│  UI (Vista)                                          │
│  Fragment + XML Layout                               │
│  → Solo renderiza, no lógica de negocio              │
├─────────────────────────────────────────────────────┤
│  ViewModel (Presentador)                             │
│  → Expone estado. No sabe nada de Views              │
│  → Sobrevive cambios de configuración (rotación)     │
├─────────────────────────────────────────────────────┤
│  Domain (Lógica de negocio)                          │
│  UseCase — una clase, una responsabilidad            │
├─────────────────────────────────────────────────────┤
│  Data (Acceso a datos)                               │
│  Repository → ObjectBox (BD local embebida)          │
└─────────────────────────────────────────────────────┘
```

### Regla de dependencias (nunca al revés)

```
Fragment → ViewModel → UseCase → Repository → ObjectBox
```

- Un Fragment **nunca** habla con el Repository directamente.
- Un ViewModel **nunca** accede a ObjectBox directamente.
- Un UseCase **no sabe** que existe un Fragment.

---

## 4. Estructura de carpetas

```
app/src/main/java/com/collection_app/
│
├── data/                        # Capa de datos
│   ├── model/                   # Entidades de la BD (como clases @Entity de JPA/Hibernate)
│   │   ├── Actividad.kt
│   │   ├── Product.kt
│   │   └── AcusePagare.kt
│   ├── objectbox/
│   │   └── ObjectBoxManager.kt  # Singleton de conexión a la BD (como DataSource en Java)
│   └── repository/              # CRUD — acceso a datos async
│       ├── ActividadRepository.kt
│       └── ProductRepository.kt
│
├── domain/                      # Lógica de negocio pura
│   └── usecase/                 # Una clase = un caso de uso
│       ├── ActividadUseCases.kt
│       ├── GetProductsUseCase.kt
│       ├── InsertProductUseCase.kt
│       └── DeleteProductUseCase.kt
│
├── ui/                          # Capa de presentación
│   ├── common/
│   │   └── UiState.kt           # Estado genérico: Loading | Success | Error
│   ├── dashboard/               # Cada feature tiene su propia carpeta
│   │   ├── DashboardFragment.kt
│   │   ├── DashboardViewModel.kt
│   │   └── ActividadAdapter.kt
│   ├── clientes/
│   ├── cobros/
│   ├── pagos/
│   ├── reporte/
│   ├── pagares/
│   ├── impresiones/
│   ├── perfil/
│   ├── login/
│   ├── splash/
│   └── mock/                    # Datos falsos mientras se migra a ObjectBox
│
└── utils/                       # Helpers y extensiones de Kotlin
```

---

## 5. La pantalla en Android: Activity y Fragment

### ¿Qué es una Activity?

Piensa en una **Activity** como una ventana del SO. Maneja la barra de notificaciones, el botón de atrás, los permisos, etc. Esta app tiene 3 Activities:

| Activity          | Función                                                              |
|-------------------|----------------------------------------------------------------------|
| `SplashActivity`  | Pantalla inicial (logo mientras se inicia la app)                    |
| `LoginActivity`   | Formulario de login                                                  |
| `MainActivity`    | Contenedor principal — tiene la barra de navegación inferior (tabs) |

### ¿Qué es un Fragment?

Un **Fragment** es como un componente de React: un pedazo de UI reutilizable con su propio ciclo de vida. Dentro de `MainActivity` viven todos los fragments de la app. Cada tab de la barra inferior carga un Fragment diferente.

**Analogía web:**
- `MainActivity` = `<App>` con `<Router>`
- `DashboardFragment` = `<DashboardPage>`
- `ClientesFragment` = `<ClientesPage>`

### Ciclo de vida (lo más importante para no arruinar nada)

```
Fragment:
onCreate → onCreateView → onViewCreated → onStart → onResume
                                                         ↓ (usuario navega atrás)
                                          onPause → onStop → onDestroyView → onDestroy
```

> **Regla práctica:** Siempre inicializa vistas en `onViewCreated()`, nunca en `onCreate()`.
> Observa el ViewModel en `onViewCreated()` usando `viewLifecycleOwner`, no `this`.

---

## 6. El ViewModel: el corazón del patrón

El **ViewModel** es equivalente al "store" de Vuex/Redux o al "estado" de un hook de React.

```kotlin
// ViewModel — no sabe que existe un Fragment
class DashboardViewModel(
    private val getActividadesPendientes: GetActividadesPendientesUseCase
) : ViewModel() {

    // Como useState en React, pero reactivo y thread-safe
    private val _state = MutableStateFlow<UiState<List<Actividad>>>(UiState.Loading)
    val state: StateFlow<UiState<List<Actividad>>> = _state.asStateFlow()

    fun cargarDatos() {
        viewModelScope.launch {           // corrutina ligada al ViewModel
            _state.value = UiState.Loading
            try {
                val datos = getActividadesPendientes()
                _state.value = UiState.Success(datos)
            } catch (e: Exception) {
                _state.value = UiState.Error(e.message ?: "Error desconocido")
            }
        }
    }
}
```

### UiState — el contrato de estado

```kotlin
// Sealed class = union type de TypeScript
sealed class UiState<out T> {
    object Loading : UiState<Nothing>()          // Mostrando spinner
    data class Success<T>(val data: T) : UiState<T>()   // Datos listos
    data class Error(val message: String) : UiState<Nothing>() // Error
}
```

**Equivalente en TypeScript:**
```typescript
type UiState<T> =
  | { type: 'loading' }
  | { type: 'success'; data: T }
  | { type: 'error'; message: string }
```

---

## 7. El Fragment observa el estado

```kotlin
// Fragment — solo renderiza, no lógica
class DashboardFragment : Fragment() {

    private val viewModel: DashboardViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Como useEffect + subscribe en React
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    when (state) {
                        is UiState.Loading -> mostrarSpinner()
                        is UiState.Success -> mostrarDatos(state.data)
                        is UiState.Error   -> mostrarError(state.message)
                    }
                }
            }
        }

        viewModel.cargarDatos()
    }
}
```

> **¿Por qué `repeatOnLifecycle`?** Para no consumir recursos cuando la pantalla no está visible.
> Es como un `useEffect` con cleanup que se activa/desactiva automáticamente.

---

## 8. ViewBinding: sin `getElementById`

En Android antiguo se usaba `findViewById<Button>(R.id.btnGuardar)`. Ahora usamos **ViewBinding**, que genera una clase tipada por cada XML:

```kotlin
// En Fragment
private var _binding: FragmentDashboardBinding? = null
private val binding get() = _binding!!

override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, ...) =
    FragmentDashboardBinding.inflate(inflater, container, false)
        .also { _binding = it }.root

override fun onDestroyView() {
    super.onDestroyView()
    _binding = null  // Previene memory leaks
}

// Uso:
binding.tvNombreCliente.text = "Juan Pérez"
binding.btnGuardar.setOnClickListener { ... }
```

**Analogía:** Es como tener tipos TypeScript auto-generados para los elementos del DOM.

---

## 9. ObjectBox: la base de datos

**ObjectBox** es una BD NoSQL embebida. No hay servidor, no hay SQL, todo queda en el dispositivo.

**Analogía:** Es como si tuvieras MongoDB corriendo dentro del browser en `localStorage`, pero rápido y tipado.

### Cómo se define una entidad

```kotlin
@Entity
data class Actividad(
    @Id var id: Long = 0,
    var nombre: String = "",
    var monto: Double = 0.0,
    var estado: String = "PENDIENTE",  // PENDIENTE | COMPLETADO | CANCELADO
    var tipo: String = "persona",       // industrial | persona | tienda | taller
    var timestamp: Long = System.currentTimeMillis()
)
```

**Analogía con SQL:**
```sql
CREATE TABLE actividad (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR,
    monto DECIMAL,
    estado VARCHAR DEFAULT 'PENDIENTE',
    tipo VARCHAR DEFAULT 'persona',
    timestamp BIGINT
);
```

### Cómo se hace CRUD

```kotlin
class ActividadRepository(private val store: BoxStore) {
    private val box = store.boxFor(Actividad::class.java)

    // INSERT / UPDATE
    suspend fun insertar(actividad: Actividad): Long =
        withContext(Dispatchers.IO) { box.put(actividad) }

    // SELECT *
    suspend fun obtenerTodos(): List<Actividad> =
        withContext(Dispatchers.IO) { box.all }

    // SELECT WHERE estado = 'PENDIENTE'
    suspend fun obtenerPendientes(): List<Actividad> =
        withContext(Dispatchers.IO) {
            box.query(Actividad_.estado.equal("PENDIENTE")).build().find()
        }

    // DELETE
    suspend fun eliminar(id: Long) =
        withContext(Dispatchers.IO) { box.remove(id) }
}
```

> **Regla de oro:** Todo acceso a ObjectBox debe correr en `Dispatchers.IO` (equivalente a un worker thread), nunca en el hilo principal.

---

## 10. Coroutines: el async/await de Kotlin

Las **coroutines** son la forma de hacer código asíncrono en Kotlin. Si conoces `async/await` de JavaScript, es prácticamente lo mismo.

| JavaScript                          | Kotlin Coroutines                          |
|-------------------------------------|--------------------------------------------|
| `async function fetchData()`        | `suspend fun fetchData()`                  |
| `await fetch('/api/clientes')`      | `withContext(Dispatchers.IO) { ... }`      |
| `Promise.all([a(), b()])`           | `async { } + async { } + awaitAll()`       |
| `useEffect(() => { fetchData() })` | `viewModelScope.launch { cargarDatos() }`  |
| `try/catch` en async               | `try/catch` en suspend                     |

```kotlin
// Kotlin
viewModelScope.launch {
    try {
        val resultado = withContext(Dispatchers.IO) {
            repository.obtenerTodos()  // Corre en hilo background
        }
        _state.value = UiState.Success(resultado)  // Vuelve al hilo principal
    } catch (e: Exception) {
        _state.value = UiState.Error(e.message ?: "Error")
    }
}
```

### Dispatchers (contextos de ejecución)

| Dispatcher              | Equivalente                           | Cuándo usarlo                            |
|-------------------------|---------------------------------------|------------------------------------------|
| `Dispatchers.Main`      | Hilo principal / UI thread            | Actualizar vistas                        |
| `Dispatchers.IO`        | Worker thread para I/O                | BD, archivos, red                        |
| `Dispatchers.Default`   | Worker thread para CPU                | Cálculos pesados                         |
| `viewModelScope`        | Contexto del ViewModel                | Lanza coroutines que se cancelan al cerrar pantalla |

---

## 11. Navegación entre pantallas

La navegación se declara en XML (no en código). Hay dos grafos de navegación:

### nav_graph.xml — Antes del login

```
SplashActivity ──► LoginActivity ──► MainActivity
```

### main_nav_graph.xml — Post login (dentro de MainActivity)

```
Dashboard (inicio)
    │
    ├── Clientes
    │     └── Detalle de Cliente
    │           └── Cobrar Facturas
    │                 └── Registrar Pago
    │                       └── Reporte con Firma
    │
    ├── Impresiones
    │     └── Vista Previa
    │
    └── Pagarés
```

**Navegar desde código:**
```kotlin
// Como history.push('/clientes/123') en React Router
findNavController().navigate(
    ClientesFragmentDirections.actionNavClientesToNavClienteDetalle(clienteId = 42)
)
```

**Recibir argumentos en el destino:**
```kotlin
// Como useParams() en React Router
val args by navArgs<ClienteDetalleFragmentArgs>()
val clienteId = args.clienteId
```

---

## 12. Layouts XML: el "HTML" de Android

Los layouts XML definen la UI. No hay HTML, sino vistas propias de Android.

```xml
<!-- fragment_dashboard.xml -->
<androidx.constraintlayout.widget.ConstraintLayout
    android:layout_width="match_parent"
    android:layout_height="match_parent">

    <!-- Como <h2> -->
    <TextView
        android:id="@+id/tvTitulo"
        android:text="Dashboard"
        android:textSize="20sp" />

    <!-- Como <ul> con scroll, items generados dinámicamente -->
    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/rvActividades"
        android:layout_width="match_parent"
        android:layout_height="wrap_content" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

### Layouts más usados en este proyecto

| Layout                    | Equivalente HTML/CSS          | Uso                                     |
|---------------------------|-------------------------------|-----------------------------------------|
| `ConstraintLayout`        | `position: relative` + anchors | Layout principal flexible               |
| `LinearLayout`            | `display: flex; flex-direction: column` | Listas simples verticales      |
| `ScrollView`              | `overflow-y: scroll`          | Contenido scrolleable                   |
| `RecyclerView`            | `<ul>` con virtualización     | Listas largas eficientes                |
| `MaterialCardView`        | `<div class="card">`          | Tarjetas con sombra y bordes redondeados|
| `TextInputLayout`         | `<div class="form-group">`    | Input con label flotante y validación   |
| `BottomNavigationView`    | Tabs inferiores               | Navegación principal de la app          |

### Unidades de medida

| Unidad | Descripción                        | Equivalente web      |
|--------|------------------------------------|----------------------|
| `dp`   | Density-independent pixels         | `rem` / `em`         |
| `sp`   | Scale-independent pixels           | `em` para texto      |
| `px`   | Pixels físicos (NO usar)           | `px`                 |
| `match_parent` | Ocupa todo el espacio disponible | `width: 100%`      |
| `wrap_content` | Solo el espacio necesario      | `width: fit-content` |

---

## 13. RecyclerView + Adapter: las listas

Una **RecyclerView** es como una lista virtualizada (similar a `react-window` o `vue-virtual-scroller`). Necesita un **Adapter** para funcionar.

```kotlin
// El Adapter es como el .map() de React para renderizar items
class ActividadAdapter(
    private val onItemClick: (Actividad) -> Unit
) : RecyclerView.Adapter<ActividadAdapter.ViewHolder>() {

    private var items: List<Actividad> = emptyList()

    // Crea el "molde" del item (infla el XML)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemActividadBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    // Llena el molde con datos reales
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    // Actualiza la lista (como setState en React)
    fun submitList(newItems: List<Actividad>) {
        items = newItems
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: ItemActividadBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(actividad: Actividad) {
            binding.tvNombre.text = actividad.nombre
            binding.tvMonto.text = "$ ${actividad.monto}"
            binding.root.setOnClickListener { onItemClick(actividad) }
        }
    }
}
```

**En el Fragment, se conecta así:**
```kotlin
val adapter = ActividadAdapter { actividad ->
    // onClick — como onClick en React
    viewModel.seleccionar(actividad)
}
binding.rvActividades.adapter = adapter
binding.rvActividades.layoutManager = LinearLayoutManager(requireContext())
```

---

## 14. Gradle: el gestor de dependencias y build

**Gradle** es el equivalente de `npm`/`pip`/`maven` combinados con el `webpack` de la app.

### Archivos clave

```
build.gradle.kts      → Build del proyecto raíz (versiones de plugins)
app/build.gradle.kts  → Build del módulo app (dependencias, configuración)
gradle.properties     → Variables globales (memoria, flags)
```

### Agregar una dependencia

```kotlin
// En app/build.gradle.kts:
dependencies {
    implementation("io.coil-kt:coil:2.5.0")  // Como npm install coil
}
```

Luego ejecutar: `./gradlew build` (sincroniza automáticamente al abrir en Android Studio).

### Comandos importantes

```bash
./gradlew assembleDebug    # Build para desarrollo (APK de debug)
./gradlew assembleRelease  # Build para producción (APK firmado)
./gradlew installDebug     # Instalar en dispositivo conectado
./gradlew clean            # Limpiar cache de build
./gradlew lint             # Análisis estático del código
```

---

## 15. Temas y estilos: el "CSS" de Android

Los temas se definen en `res/values/themes.xml`.

```xml
<!-- themes.xml — como variables CSS globales -->
<style name="Theme.CollectionApp" parent="Theme.Material3.Light.NoActionBar">
    <item name="colorPrimary">@color/primary</item>
    <item name="colorSurface">@color/surface</item>
    <item name="android:windowBackground">@drawable/bg_login_gradient</item>
    <item name="android:statusBarColor">@color/transparent</item>
</style>
```

**Soporte de modo oscuro:**
- `res/values/themes.xml` → tema claro (día)
- `res/values-night/themes.xml` → tema oscuro (noche)
- `res/drawable/bg_login_gradient.xml` → gradiente día
- `res/drawable-night/bg_login_gradient.xml` → gradiente noche

El sistema selecciona automáticamente el recurso correcto según la configuración del dispositivo.

---

## 16. Estado actual del proyecto

| Módulo          | Estado actual                     | Prioridad de migración |
|-----------------|------------------------------------|------------------------|
| Actividades     | ✅ Conectado a ObjectBox           | —                      |
| Productos       | ✅ Conectado a ObjectBox           | —                      |
| Clientes        | ⚠️ Datos mock (`ClienteMock.kt`)  | Alta                   |
| Cobranzas       | ⚠️ Datos mock (`CobranzaMock.kt`) | Alta                   |
| Facturas        | ⚠️ Datos mock (`FacturaMock.kt`)  | Alta                   |
| Pagarés         | ⚠️ Datos mock                     | Media                  |
| Perfil          | ⚠️ Datos mock                     | Baja                   |
| Tests unitarios | ❌ Sin tests implementados         | Pendiente              |
| CI/CD           | ❌ Sin pipeline configurado        | Pendiente              |

---

## 17. Flujo completo de un dato: de la BD a la pantalla

Ejemplo real: cargar actividades pendientes en el Dashboard.

```
1. Fragment llama:
   viewModel.cargarDatos()

2. ViewModel lanza coroutine:
   viewModelScope.launch {
       _state.value = UiState.Loading
       val datos = getActividadesPendientes()  // UseCase
       _state.value = UiState.Success(datos)
   }

3. UseCase delega al Repository:
   class GetActividadesPendientesUseCase(private val repo: ActividadRepository) {
       suspend operator fun invoke() = repo.obtenerPendientes()
   }

4. Repository consulta ObjectBox:
   withContext(Dispatchers.IO) {
       box.query(Actividad_.estado.equal("PENDIENTE")).build().find()
   }

5. Resultado sube por la cadena hasta el Fragment:
   state.collect { state ->
       when (state) {
           is UiState.Success -> adapter.submitList(state.data)
           is UiState.Loading -> binding.progressBar.show()
           is UiState.Error   -> Snackbar.make(view, state.message, ...).show()
       }
   }
```

---

## 18. ¿Por dónde empezar si eres nuevo?

### Ruta de aprendizaje recomendada

1. **Leer** `data/model/Actividad.kt` — entiende una entidad ObjectBox
2. **Leer** `data/repository/ActividadRepository.kt` — entiende el CRUD
3. **Leer** `domain/usecase/ActividadUseCases.kt` — entiende los casos de uso
4. **Leer** `ui/common/UiState.kt` — entiende el contrato de estado
5. **Leer** `ui/dashboard/DashboardViewModel.kt` — entiende el flujo completo
6. **Leer** `ui/dashboard/DashboardFragment.kt` — entiende cómo se observa

### Primera tarea recomendada

Implementa un nuevo campo en `Actividad` y muéstralo en el Dashboard. Esto te obliga a tocar las 3 capas y entender el flujo completo.

### Recursos externos útiles

- [Android Developers — MVVM Guide](https://developer.android.com/topic/architecture)
- [Kotlin Coroutines — Guía oficial](https://kotlinlang.org/docs/coroutines-overview.html)
- [ObjectBox — Documentación](https://docs.objectbox.io/)
- [Navigation Component](https://developer.android.com/guide/navigation)
- [Material Design 3](https://m3.material.io/)

---

## 19. Errores comunes al llegar de web

| Error                                             | Solución                                                    |
|---------------------------------------------------|-------------------------------------------------------------|
| Actualizar la UI desde un hilo background         | Usa `withContext(Dispatchers.Main)` o StateFlow (auto)      |
| Hacer queries de BD en el hilo principal          | Siempre usa `withContext(Dispatchers.IO)`                   |
| Guardar referencia a una View en el ViewModel     | El ViewModel no debe tener referencias a Views              |
| Usar `GlobalScope` para coroutines                | Usa `viewModelScope` o `lifecycleScope`                     |
| Olvidar limpiar `_binding = null` en onDestroyView | Causa memory leaks en navegación                          |
| Observar LiveData/StateFlow en `onCreate()`        | Observa en `onViewCreated()` con `viewLifecycleOwner`      |
| Tocar la UI sin haber "inflado" el layout         | Las vistas solo existen después de `onCreateView()`         |

---

*Generado el 2026-03-19. Para dudas sobre migración de mocks, ver `docs/guia_migracion_mock_a_real.md`.*
