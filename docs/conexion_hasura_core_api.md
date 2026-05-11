# Conexión con Hasura y Core API — Guía de Configuración

> **Objetivo:** Documentar el flujo completo de conexión de `collection_app` con los servicios backend
> para que al apuntar a producción **solo sea necesario cambiar variables de entorno / constantes**.

---

## Tabla de Resumen de Variables

| Variable | Archivo | Valor Actual (UAT) | Qué cambiar para PROD |
|---|---|---|---|
| `LOGIN_BASE_URL` | [RetrofitClient.kt](file:///c:/Users/Angelo%20Martinez/Documents/GitHub/Collection_app/app/src/main/java/com/collection_app/network/RetrofitClient.kt#L13) | `https://api-test.lmtnavitrans.com.co/` | URL de Core API de producción |
| `HASURA_BASE_URL` | [HasuraClient.kt](file:///c:/Users/Angelo%20Martinez/Documents/GitHub/Collection_app/app/src/main/java/com/collection_app/network/HasuraClient.kt#L27) | `https://hasura-uat.lmtnavitrans.com.co/v1/graphql` | URL de Hasura de producción |
| JWT Secret (fallback) | [SecureStorageManager.kt](file:///c:/Users/Angelo%20Martinez/Documents/GitHub/Collection_app/app/src/main/java/com/collection_app/security/SecureStorageManager.kt#L64-L67) | `Alast12cc8234x_xdkjddd==50081234gX` | Secret HMAC-SHA256 de producción |
| Endpoint de login | [AuthApiService.kt](file:///c:/Users/Angelo%20Martinez/Documents/GitHub/Collection_app/app/src/main/java/com/collection_app/network/AuthApiService.kt#L18) | `/api/core-login` | Solo cambiar si el path varía en PROD |
| Logging level | HasuraClient.kt + RetrofitClient.kt | `Level.BODY` | Cambiar a `Level.NONE` en PROD |
| Schema GraphQL endpoint | [schema.graphqls](file:///c:/Users/Angelo%20Martinez/Documents/GitHub/Collection_app/app/src/main/graphql/schema.graphqls#L4) | `hasura-uat.lmtnavitrans.com.co` | Descargar schema desde endpoint PROD |

---

## Arquitectura de Conexiones

```mermaid
flowchart TD
    subgraph App["collection_app"]
        A[LoginActivity] --> B[AuthRepository]
        B --> C[RetrofitClient]
        C --> D[AuthApiService]

        E[PaymentRepository] --> F[HasuraClient]
        F --> G[ApolloClient]
        F --> H[JwtTokenManager]

        I[SecureStorageManager]
        B --> I
        F --> I
        H --> I
    end

    subgraph Backend["Servicios Backend"]
        J["Core API<br/>POST /api/core-login"]
        K["Hasura GraphQL<br/>/v1/graphql"]
    end

    D -->|"Retrofit HTTP"| J
    G -->|"Apollo GraphQL"| K
    H -.->|"JWT HMAC-SHA256"| K

    style J fill:#4CAF50,color:white
    style K fill:#1976D2,color:white
```

---

## Canal 1: Core API (Login vía Retrofit)

### Flujo

```
Usuario → LoginActivity → LoginViewModel → AuthRepository → RetrofitClient → AuthApiService
                                                                                    ↓
                                                              POST /api/core-login (Retrofit + OkHttp)
                                                                                    ↓
                                                              Core API Backend (api-test.lmtnavitrans.com.co)
```

### Archivos involucrados

| Archivo | Responsabilidad |
|---|---|
| [RetrofitClient.kt](file:///c:/Users/Angelo%20Martinez/Documents/GitHub/Collection_app/app/src/main/java/com/collection_app/network/RetrofitClient.kt) | Singleton que crea la instancia de Retrofit con la `LOGIN_BASE_URL` |
| [AuthApiService.kt](file:///c:/Users/Angelo%20Martinez/Documents/GitHub/Collection_app/app/src/main/java/com/collection_app/network/AuthApiService.kt) | Interface de Retrofit que define `POST /api/core-login` |
| [LoginModels.kt](file:///c:/Users/Angelo%20Martinez/Documents/GitHub/Collection_app/app/src/main/java/com/collection_app/network/model/LoginModels.kt) | Data classes `LoginRequest` y `LoginResponse` |
| [AuthRepository.kt](file:///c:/Users/Angelo%20Martinez/Documents/GitHub/Collection_app/app/src/main/java/com/collection_app/repository/AuthRepository.kt) | Lógica de negocio del login: maneja HTTP 200/202/4xx y guarda sesión |
| [SecureStorageManager.kt](file:///c:/Users/Angelo%20Martinez/Documents/GitHub/Collection_app/app/src/main/java/com/collection_app/security/SecureStorageManager.kt) | Almacena `userId`, `role` y `jwtSecret` en EncryptedSharedPreferences |

### Detalle técnico

- **URL base:** `https://api-test.lmtnavitrans.com.co/` → constante `LOGIN_BASE_URL` en `RetrofitClient.kt:13`
- **Endpoint:** `POST /api/core-login`
- **Request body:** `{ "email": "...", "password": "..." }`
- **Respuestas:**
  - **HTTP 200** → Login exitoso. Body contiene: `id`, `email`, `displayName`, `role`, `companyId`, etc.
  - **HTTP 202** → Credenciales inválidas. Body contiene: `{ "statusText": "..." }`
  - **HTTP 4xx/5xx** → Error del servidor
- **Post-login:** Se guardan `userId` y `role` en `SecureStorageManager` (EncryptedSharedPreferences con AES-256-GCM)

### Para migrar a producción

```diff
 // RetrofitClient.kt, línea 13
-private const val LOGIN_BASE_URL = "https://api-test.lmtnavitrans.com.co/"
```

---

## Canal 2: Hasura (GraphQL vía Apollo)

### Flujo

```
PaymentFragment → PaymentViewModel → PaymentRepository → HasuraClient.instance
                                                              ↓
                                                    ApolloClient (Apollo3 + OkHttp)
                                                              ↓
                                                    Interceptor inyecta JWT Header
                                                              ↓
                                      Hasura GraphQL (hasura-uat.lmtnavitrans.com.co/v1/graphql)
```

### Archivos involucrados

| Archivo | Responsabilidad |
|---|---|
| [HasuraClient.kt](file:///c:/Users/Angelo%20Martinez/Documents/GitHub/Collection_app/app/src/main/java/com/collection_app/network/HasuraClient.kt) | Singleton que crea ApolloClient con URL e interceptor JWT |
| [JwtTokenManager.kt](file:///c:/Users/Angelo%20Martinez/Documents/GitHub/Collection_app/app/src/main/java/com/collection_app/security/JwtTokenManager.kt) | Genera JWT HMAC-SHA256 con claims de Hasura (Opción B temporal) |
| [PaymentRepository.kt](file:///c:/Users/Angelo%20Martinez/Documents/GitHub/Collection_app/app/src/main/java/com/collection_app/repository/PaymentRepository.kt) | Ejecuta queries/mutations contra Hasura |
| [Payments.graphql](file:///c:/Users/Angelo%20Martinez/Documents/GitHub/Collection_app/app/src/main/graphql/Payments.graphql) | Query `GetPendingPayments` |
| [RegisterPayment.graphql](file:///c:/Users/Angelo%20Martinez/Documents/GitHub/Collection_app/app/src/main/graphql/RegisterPayment.graphql) | Mutation `RegisterPayment` |
| [schema.graphqls](file:///c:/Users/Angelo%20Martinez/Documents/GitHub/Collection_app/app/src/main/graphql/schema.graphqls) | Schema placeholder (validar contra el real de Hasura) |
| [SecureStorageManager.kt](file:///c:/Users/Angelo%20Martinez/Documents/GitHub/Collection_app/app/src/main/java/com/collection_app/security/SecureStorageManager.kt) | Provee `jwtSecret`, `userId`, `role` para generar el JWT |

### Autenticación con Hasura (Opción B — temporal)

La app **genera el JWT localmente** porque el backend aún no entrega un token firmado en el login:

```
SecureStorageManager.getJwtSecret()  →  secretKey HMAC-SHA256
SecureStorageManager.getUserId()     →  claim "x-hasura-user-id"
SecureStorageManager.getUserRole()   →  claim "x-hasura-default-role"
                    ↓
           JwtTokenManager.getOrGenerateToken(secret, userId, role)
                    ↓
           JWT con claims: {
             "https://hasura.io/jwt/claims": {
               "x-hasura-allowed-roles": ["cobrador"],
               "x-hasura-default-role": "cobrador",
               "x-hasura-user-id": "<UUID>"
             }
           }
                    ↓
           Header: Authorization: Bearer <JWT>
                    ↓
           Hasura valida con HASURA_GRAPHQL_JWT_SECRET
```

> [!WARNING]
> El JWT secret está **hardcodeado como fallback** en `SecureStorageManager.kt:66`.
> Esto es una **vulnerabilidad conocida** (Opción B temporal).
> Al migrar a producción, el backend debe entregar el JWT firmado en `/api/core-login`.

### Operaciones GraphQL actuales

**Query — Cobros pendientes:**
```graphql
query GetPendingPayments($userId: String!) {
  payments(
    where: { userId: { _eq: $userId }, status: { _eq: "pending" } }
    order_by: { createdAt: asc }
  ) {
    id, userId, clientId, clientName, amount,
    currency, status, method, createdAt, paidAt
  }
}
```

**Mutation — Registrar pago:**
```graphql
mutation RegisterPayment($paymentId: uuid!, $amount: numeric!, $method: String!, $paidAt: timestamptz) {
  update_payments_by_pk(
    pk_columns: { id: $paymentId }
    _set: { status: "paid", amount: $amount, method: $method, paidAt: $paidAt }
  ) {
    id, status, amount, method, paidAt
  }
}
```

### Para migrar a producción

```diff
 // HasuraClient.kt, línea 27
-private const val HASURA_BASE_URL = "https://hasura-uat.lmtnavitrans.com.co/v1/graphql"
```

```diff
 // SecureStorageManager.kt, líneas 64-67
 fun getJwtSecret(): String? = sharedPreferences.getString(
     "JWT_SECRET_KEY",
-    "Alast12cc8234x_xdkjddd==50081234gX"  // ← TEMPORAL: secret de UAT
+    "<SECRET_DE_PRODUCCION>"               // ← Secret HMAC-SHA256 de producción
 )
```

**Descargar schema de producción:**
```bash
npx apollo schema:download \
  --endpoint=https://hasura-prod.lmtnavitrans.com.co/v1/graphql \
  --header="x-hasura-admin-secret: <ADMIN_SECRET_PROD>" \
  schema.graphqls
```

---

## Dependencias en build.gradle.kts

```kotlin
// Retrofit + OkHttp — Canal 1 (Core API)
implementation("com.squareup.retrofit2:retrofit:2.9.0")
implementation("com.squareup.retrofit2:converter-gson:2.9.0")
implementation("com.squareup.okhttp3:okhttp:4.12.0")
implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

// Apollo — Canal 2 (Hasura GraphQL)
implementation("com.apollographql.apollo3:apollo-runtime:3.8.2")

// JJWT — Generación JWT local (Opción B temporal)
// ⚠️ ELIMINAR cuando el backend entregue JWT firmado
implementation("io.jsonwebtoken:jjwt-api:0.12.5")
runtimeOnly("io.jsonwebtoken:jjwt-impl:0.12.5")
runtimeOnly("io.jsonwebtoken:jjwt-gson:0.12.5")

// Security Crypto — EncryptedSharedPreferences
implementation("androidx.security:security-crypto:1.1.0-alpha06")
```

---

## Checklist de Migración UAT → Producción

- [ ] **1. Cambiar `LOGIN_BASE_URL`** en `RetrofitClient.kt:13` a la URL de producción
- [ ] **2. Cambiar `HASURA_BASE_URL`** en `HasuraClient.kt:27` a la URL de producción
- [ ] **3. Actualizar JWT Secret** en `SecureStorageManager.kt:66` con el secret de producción
- [ ] **4. Descargar `schema.graphqls`** desde el endpoint Hasura de producción
- [ ] **5. Validar campos del schema** — los nombres de columnas podrían diferir entre UAT y PROD
- [ ] **6. Cambiar logging a `Level.NONE`** en `HasuraClient.kt:59` y `RetrofitClient.kt:17`
- [ ] **7. Compilar y probar** — `./gradlew assembleRelease`

---

## Migración Futura: Opción A (Backend entrega JWT)

Cuando el backend implemente la entrega de JWT firmado en `/api/core-login`:

1. **En `AuthRepository.kt`** → descomentar línea 56: `body.token?.let { secureStorage.saveToken(it) }`
2. **En `HasuraClient.kt`** → reemplazar el interceptor para usar `secureStorage.getToken()` directamente
3. **Eliminar `JwtTokenManager.kt`** completamente
4. **Eliminar `getJwtSecret()` y `saveJwtSecret()`** de `SecureStorageManager.kt`
5. **Eliminar dependencias JJWT** de `build.gradle.kts` (líneas 88-90)

```diff
 // HasuraClient.kt — Interceptor Opción A
 val hasuraInterceptor = Interceptor { chain ->
     val requestBuilder = chain.request().newBuilder()
-    val secret = secureStorage.getJwtSecret()
-    val userId = secureStorage.getUserId()
-    val role   = secureStorage.getUserRole() ?: "cobrador"
-    if (secret != null && userId != null) {
-        try {
-            val token = JwtTokenManager.getOrGenerateToken(secret, userId, role)
-            requestBuilder.addHeader("Authorization", "Bearer $token")
-        } catch (e: Exception) {
-            Log.e(TAG, "Error al generar JWT para Hasura", e)
-        }
-    }
+    val token = secureStorage.getToken()
+    if (token != null) {
+        requestBuilder.addHeader("Authorization", "Bearer $token")
+    }
     chain.proceed(requestBuilder.build())
 }
```

---

## Mejora Recomendada: Build Flavors

Para evitar cambios manuales de constantes, se recomienda usar **Build Flavors** de Gradle:

```kotlin
// app/build.gradle.kts
android {
    flavorDimensions += "environment"
    productFlavors {
        create("uat") {
            dimension = "environment"
            buildConfigField("String", "LOGIN_BASE_URL", "\"https://api-test.lmtnavitrans.com.co/\"")
            buildConfigField("String", "HASURA_BASE_URL", "\"https://hasura-uat.lmtnavitrans.com.co/v1/graphql\"")
            buildConfigField("String", "JWT_SECRET_FALLBACK", "\"Alast12cc8234x_xdkjddd==50081234gX\"")
        }
        create("prod") {
            dimension = "environment"
            buildConfigField("String", "LOGIN_BASE_URL", "\"https://api-prod.lmtnavitrans.com.co/\"")
            buildConfigField("String", "HASURA_BASE_URL", "\"https://hasura-prod.lmtnavitrans.com.co/v1/graphql\"")
            buildConfigField("String", "JWT_SECRET_FALLBACK", "\"<SECRET_PROD>\"")
        }
    }
}
```

Luego en los clientes, reemplazar las constantes por:

```kotlin
// RetrofitClient.kt
private val LOGIN_BASE_URL = BuildConfig.LOGIN_BASE_URL

// HasuraClient.kt
private val HASURA_BASE_URL = BuildConfig.HASURA_BASE_URL
```

Esto permite compilar con: `./gradlew assembleUatDebug` o `./gradlew assembleProdRelease`
