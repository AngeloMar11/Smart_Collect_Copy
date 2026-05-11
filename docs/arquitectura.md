# Arquitectura — Collection App (SmartCollect)

## Stack tecnológico

| Categoría | Tecnología | Versión |
|---|---|---|
| Lenguaje | Kotlin | 1.9.23 |
| UI | Android Views + ViewBinding | — |
| Arquitectura | MVVM | — |
| Base de datos local | ObjectBox | 3.8.0 |
| Async / Reactivo | Kotlin Coroutines + StateFlow | 1.7.3 |
| Navegación | Navigation Component | 2.7.7 |
| Imágenes | Coil | 2.5.0 |
| UI Components | Material Design 3 | 1.11.0 |
| DI | Manual (ObjectBoxManager singleton) | — |

---

## Capas de la aplicación

```
┌─────────────────────────────────────────┐
│              UI Layer                    │
│  Fragment + ViewModel por pantalla       │
│  StateFlow<UiState<T>>                  │
│  ViewBinding (sin findViewById)          │
└────────────────┬────────────────────────┘
                 │ invoca
┌────────────────▼────────────────────────┐
│            Domain Layer                  │
│  UseCase con responsabilidad única       │
│  Validaciones de entrada                 │
└────────────────┬────────────────────────┘
                 │ invoca
┌────────────────▼────────────────────────┐
│             Data Layer                   │
│  Repository (async, Dispatchers.IO)      │
│  ObjectBox @Entity                       │
│  ObjectBoxManager (singleton)            │
└─────────────────────────────────────────┘
```

### Reglas de dependencia
- UI solo conoce Domain (vía ViewModel)
- Domain solo conoce Data (vía Repository interface)
- Data no conoce UI ni Domain
- Los ViewModels nunca acceden a ObjectBox directamente

---

## Flujo de datos (patrón estándar)

```
Fragment ──observe──▶ ViewModel.state: StateFlow<UiState<T>>
                             │
                     viewModelScope.launch
                             │
                       UseCase.invoke()
                             │
                    Repository.obtenerTodos()
                             │
                      ObjectBox Flow ──▶ emit automático en cambios
```

### Contrato de estado en ViewModel
```kotlin
private val _state = MutableStateFlow<UiState<List<T>>>(UiState.Loading)
val state: StateFlow<UiState<List<T>>> = _state.asStateFlow()
```

### Contrato de observación en Fragment
```kotlin
lifecycleScope.launch {
    repeatOnLifecycle(Lifecycle.State.STARTED) {
        viewModel.state.collect { uiState ->
            uiState.render(
                onLoading = { /* mostrar shimmer / progress */ },
                onSuccess = { data -> adapter.submitList(data) },
                onError = { msg -> showToast(msg) }
            )
        }
    }
}
```

---

## Entidades ObjectBox activas

| Entidad | Campos | Repositorio |
|---|---|---|
| `Product` | id, nombre, precio, timestamp | `ProductRepository` |
| `Actividad` | id, nombre, detalle, monto, estado, tipo, timestamp | `ActividadRepository` |

### Estados de Actividad
```
PENDIENTE → COMPLETADO
PENDIENTE → CANCELADO
```

### Tipos de Actividad
`industrial` | `persona` | `tienda` | `taller` | `general`

---

## Navegación

### nav_graph.xml (Splash / Login)
```
SplashFragment ──▶ LoginActivity ──▶ MainActivity
```

### main_nav_graph.xml (Post-login — bottom nav)
```
DashboardFragment (start)
ClientesFragment ──▶ ClienteDetalleFragment
PagoFacturasFragment ──▶ PagosFragment ──▶ ReportePagoFragment
AcusesPagaresFragment
ImpresionesFragment ──▶ VistaPreviaImpresionFragment
PerfilUsuarioFragment (global action desde cualquier pantalla)
```

---

## Convenciones de código

| Elemento | Convención | Ejemplo |
|---|---|---|
| Clases | PascalCase | `ClienteDetalleViewModel` |
| Variables / Funciones | camelCase | `cargarClientes()` |
| Constantes | UPPER_SNAKE_CASE | `ESTADO_PENDIENTE` |
| Layouts XML | snake_case | `fragment_cliente_detalle.xml` |
| IDs de vistas | camelCase con prefijo de tipo | `tvNombreCliente`, `btnGuardar` |

---

## Organización de mocks

Todos los datos de presentación hardcodeados viven en `ui/mock/`:

```
ui/mock/
├── MockProvider.kt         ← punto de acceso único
├── ClientesMockData.kt
├── CobranzaMockData.kt
├── FacturaMockData.kt
├── AcusePagareMockData.kt
├── ReporteMockData.kt
├── ActividadMockData.kt
└── PerfilMockData.kt
```

**Para conectar datos reales:** reemplazar `MockProvider.clientes` en el ViewModel por la llamada al UseCase correspondiente. El Fragment no requiere cambios.
