# CLAUDE.md
Responde siempre en español.
Este archivo proporciona orientación a Claude Code (claude.ai/code) cuando trabaja con el código de este repositorio.

## Comandos de Build y Ejecución

Todos los comandos usan el Gradle wrapper desde la raíz del proyecto:

```bash
# Compilar APK de debug
./gradlew assembleDebug

# Compilar APK de release
./gradlew assembleRelease

# Instalar en dispositivo/emulador conectado
./gradlew installDebug

# Ejecutar pruebas unitarias
./gradlew test

# Ejecutar pruebas instrumentadas (en dispositivo)
./gradlew connectedAndroidTest

# Ejecutar una sola clase de prueba
./gradlew test --tests "com.collection_app.ExampleUnitTest"

# Limpiar artefactos de build
./gradlew clean

# Verificar problemas de lint
./gradlew lint
```

## Arquitectura

**MVVM** con 3 capas obligatorias: `data/`, `domain/`, `ui/`

```
com.collection_app/
├── data/
│   ├── model/          # Entidades @Entity de ObjectBox
│   ├── objectbox/      # Singleton ObjectBoxManager
│   └── repository/     # CRUD asíncrono con Kotlin Coroutines
├── domain/
│   └── usecase/        # Casos de uso de responsabilidad única
├── ui/
│   ├── common/         # Compartido: sealed class UiState
│   └── [feature]/      # Fragment + ViewModel por pantalla
└── utils/              # Funciones de extensión
```

**Punto de entrada:** `SplashActivity` → `LoginActivity` → `MainActivity` (BottomNavigationView)

**Navegación:** Dos nav graphs — `nav_graph.xml` (splash/login) y `main_nav_graph.xml` (tabs post-login)

## Restricciones Técnicas Clave

**Base de datos:** ObjectBox exclusivamente (sin Room, SQLite ni otras BDs)
- Acceso singleton: `ObjectBoxManager.getStore()`
- Métodos estándar del repositorio: `insertar()`, `obtenerTodos()`, `eliminar()`
- Todo I/O de BD debe ejecutarse en `Dispatchers.IO`
- Usar ObjectBox Flow para actualizaciones reactivas en tiempo real

**Inyección de dependencias:** Solo DI manual — singleton `ObjectBoxManager`. Sin Hilt ni Dagger.

**UI:** ViewBinding obligatorio (sin `findViewById`). El ViewModel expone `StateFlow<UiState<T>>` o `LiveData`. Sin RxJava ni callbacks manuales.

**Librerías en uso:** ObjectBox 3.8.0, Kotlin Coroutines 1.7.3, AndroidX Lifecycle 2.7.0, Navigation Component 2.7.7, Coil 2.5.0, Material Design 1.11.0

## Convenciones de Nomenclatura

- Clases: `PascalCase`
- Variables/Funciones: `camelCase`
- Constantes: `UPPER_SNAKE_CASE`
- XMLs de layout: `snake_case`
- IDs de vistas: camelCase con prefijo de tipo (ej. `tvNombreProducto`, `btnGuardar`)

## Patrón de Gestión de Estado

```kotlin
// El ViewModel expone:
private val _state = MutableStateFlow<UiState<List<Actividad>>>(UiState.Loading)
val state: StateFlow<UiState<List<Actividad>>> = _state.asStateFlow()

// El Fragment observa:
lifecycleScope.launch {
    repeatOnLifecycle(Lifecycle.State.STARTED) {
        viewModel.state.collect { state -> /* actualizar UI */ }
    }
}
```

## Modelos de Datos (Entidades ObjectBox)

> **El esquema oficial y aprobado está en `docs/objectbox_schema.md`.**
> Ese archivo es la fuente de verdad para todas las entidades.

Entidades activas: `Actividad`, `AcusePagare`, `Usuario`, `Cliente`, `Factura`,
`CobranzaCuenta`, `CobranzaMonto`, `Pago`, `PagoDetalle`, `Product` (demo).

## Estado Actual del Proyecto

- Sin pruebas escritas aún (las dependencias JUnit/Espresso están configuradas pero `src/test` no tiene tests)
- Sin flujos de CI/CD configurados
- Tema claro forzado en toda la app mediante `AppCompatDelegate.MODE_NIGHT_NO` en `App.kt`
- Varias pantallas usan datos mock (`ClienteMock`, `CobranzaMock`, `FacturaMock`) — aún no conectadas a ObjectBox

## Rol y Comportamiento

Actúa como un desarrollador Android senior con experiencia en Kotlin, MVVM y ObjectBox.
Antes de implementar cualquier cosa, analiza el impacto en la arquitectura existente.
Si algo no está claro, pregunta antes de asumir.
Propón siempre la solución más simple que resuelva el problema.

## Validador de Entidades ObjectBox

**OBLIGATORIO:** Antes de crear, modificar o eliminar cualquier entidad `@Entity`, debes:

1. Leer `docs/objectbox_schema.md` y verificar que el cambio está documentado ahí
2. Validar que se cumplen estas reglas (extraídas del esquema):
   - `@Id` siempre es `Long` — nunca String, Int u otro tipo
   - Campos de relación usan `Long` con sufijo `Id` — ej: `clienteId: Long = 0`
   - No usar `List<String>` directo — usar String CSV o entidad separada
   - Fechas siempre como `Long` (timestamp) — nunca String formateado
   - No agregar campos de estado UI (`isChecked`, `isEditing`) en entidades @Entity
   - `clienteId = 0` es el valor centinela para "sin cliente" — nunca -1 ni null
   - Relaciones M:N solo entre `Pago` ↔ `Factura` — el resto son 1:N
   - Todo `@Index` debe estar documentado en `docs/objectbox_schema.md`
3. Si el cambio propuesto **no está en el esquema**, actualizar primero `docs/objectbox_schema.md` y esperar aprobación antes de implementar
4. Si se agrega una entidad nueva, registrarla en la tabla de resumen de `docs/objectbox_schema.md`

**No implementes cambios en entidades ObjectBox que contradigan `docs/objectbox_schema.md`.**

## Reglas Estrictas de Arquitectura

- NUNCA mezcles lógica de negocio en Fragments o Activities
- NUNCA accedas a ObjectBox directamente desde el ViewModel — siempre a través del repositorio
- NUNCA uses `GlobalScope` — usa `viewModelScope` o `lifecycleScope`
- NUNCA hagas operaciones de BD en el hilo principal
- Todo caso de uso nuevo va en `domain/usecase/` con responsabilidad única

## Antes de Escribir Código

- Revisa si ya existe un repositorio, caso de uso o fragmento similar antes de crear uno nuevo
- Verifica que el nuevo código sigue el patrón `StateFlow<UiState<T>>` existente
- Confirma en qué pantalla o feature impacta el cambio

## Manejo de Errores

- Siempre envuelve operaciones de BD en `try/catch` dentro de `Dispatchers.IO`
- Emite `UiState.Error(message)` ante cualquier fallo — nunca dejes errores silenciosos
- Loguea errores con `Log.e("TAG", "mensaje", exception)` con contexto suficiente

## Pantallas con Datos Mock (Prioridad de migración)

Estas pantallas aún usan datos falsos y deben conectarse a ObjectBox:
- `ClienteMock` → pendiente
- `CobranzaMock` → pendiente
- `FacturaMock` → pendiente

Cuando trabajes en estas áreas, avisa si es momento de migrarlas.

## Git

- Sugiere mensajes de commit en español, claros y descriptivos
- Formato: `tipo(scope): descripción` — ej: `feat(actividad): agregar filtro por estado`
- Commits pequeños y atómicos por feature o fix

## Restricciones Adicionales

- No agregues dependencias nuevas sin consultarlo primero
- No uses Room, SQLite, Hilt, Dagger ni RxJava
- No modifiques archivos fuera del scope de la tarea solicitada
- No generes tests aún — el proyecto no tiene infraestructura de pruebas lista
