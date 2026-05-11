# Esquema de Base de Datos ObjectBox — Collection App

> **Documento aprobado.** Toda creación, modificación o eliminación de entidades ObjectBox debe validarse contra este archivo antes de implementarse.
>
> Última actualización: 2026-03-19

---

## Resumen de Entidades

| Entidad | Estado | Archivo destino |
|---|---|---|
| `Actividad` | Modificar (agregar `clienteId`) | `data/model/Actividad.kt` |
| `AcusePagare` | Completar a @Entity | `data/model/AcusePagare.kt` |
| `Usuario` | Crear nueva | `data/model/Usuario.kt` |
| `Cliente` | Crear nueva | `data/model/Cliente.kt` |
| `Factura` | Crear nueva | `data/model/Factura.kt` |
| `CobranzaCuenta` | Crear nueva | `data/model/CobranzaCuenta.kt` |
| `CobranzaMonto` | Crear nueva | `data/model/CobranzaMonto.kt` |
| `Pago` | Crear nueva | `data/model/Pago.kt` |
| `PagoDetalle` | Crear nueva | `data/model/PagoDetalle.kt` |
| `Product` | Mantener sin cambios (demo) | `data/model/Product.kt` |
| `JMCCobro` | Crear nueva | `data/model/JMCCobro.kt` |

---

## Definición de Entidades

### 1. `Actividad` *(modificar)*

```kotlin
@Entity
data class Actividad(
    @Id var id: Long = 0,
    var nombre: String = "",
    var detalle: String = "",
    var monto: Double = 0.0,
    var estado: String = ESTADO_PENDIENTE,
    var tipo: String = TIPO_GENERAL,
    var timestamp: Long = System.currentTimeMillis(),
    var clienteId: Long = 0         // NUEVO — 0 = sin cliente asignado
) {
    companion object {
        const val ESTADO_PENDIENTE  = "PENDIENTE"
        const val ESTADO_COMPLETADO = "COMPLETADO"
        const val ESTADO_CANCELADO  = "CANCELADO"

        const val TIPO_GENERAL      = "general"
        const val TIPO_INDUSTRIAL   = "industrial"
        const val TIPO_PERSONA      = "persona"
        const val TIPO_TIENDA       = "tienda"
        const val TIPO_TALLER       = "taller"
    }
}
```

**Relaciones:**
- `clienteId` → `@ToOne` hacia `Cliente` (join property)

**Índices:**
- `estado` — filtro de pendientes del día
- `clienteId` — actividades de un cliente

---

### 2. `AcusePagare` *(completar a @Entity)*

```kotlin
@Entity
data class AcusePagare(
    @Id var id: Long = 0,
    @Index var codigo: String = "",     // Ej: "#AC-2023-891"
    var destinatario: String = "",
    var empresa: String = "",
    var fecha: Long = 0L,               // timestamp (era String)
    var cantidad: Int = 0,
    var montoAsignado: Double = 0.0,
    var clienteId: Long = 0
)
```

**Cambios respecto al modelo anterior:**
- `id`: era `String`, ahora `Long @Id`
- `codigo`: nuevo campo que guarda el código original
- `fecha`: era `String`, ahora `Long` (timestamp)
- `clienteId`: nuevo campo de relación

**Relaciones:**
- `clienteId` → `@ToOne` hacia `Cliente`

**Índices:**
- `codigo` — búsqueda por código
- `clienteId` — pagarés de un cliente

---

### 3. `Usuario` *(nuevo)*

```kotlin
@Entity
data class Usuario(
    @Id var id: Long = 0,
    var nombre: String = "",
    @Index var email: String = "",
    var telefono: String = "",
    var empresa: String = ""
)
```

**Notas:**
- Entidad singleton — la app solo tendrá 1 registro activo
- No tiene relaciones @ToMany por diseño

**Índices:**
- `email` — clave única de búsqueda

---

### 4. `Cliente` *(nuevo)*

```kotlin
@Entity
data class Cliente(
    @Id var id: Long = 0,
    @Index var nombre: String = "",
    @Index var nit: String = "",
    var contacto: String = "",
    var telefono: String = "",
    var imageUrl: String = "",
    var divisas: String = "GS",         // Separado por comas: "GS,USD,ARS"
    var activo: Boolean = true,
    var timestamp: Long = System.currentTimeMillis()
)
```

**Relaciones (@ToMany, declaradas en la entidad):**
- `clienteId` en `Actividad` → lista de actividades
- `clienteId` en `Factura` → lista de facturas
- `clienteId` en `CobranzaCuenta` → lista de cuentas/instrumentos
- `clienteId` en `AcusePagare` → lista de pagarés
- `clienteId` en `Pago` → historial de cobros

**Notas:**
- `divisas` se almacena como String separado por comas. Usar extensión `fun Cliente.listaDivisas() = divisas.split(",")` para convertir

**Índices:**
- `nombre` — búsqueda en lista de clientes
- `nit` — búsqueda por identificador fiscal

---

### 5. `Factura` *(nuevo)*

```kotlin
@Entity
data class Factura(
    @Id var id: Long = 0,
    @Index var numero: String = "",
    var vencimiento: Long = 0L,         // timestamp (no String)
    var tipoDocumento: String = "",     // "Factura Venta", "Nota de Cargo"
    var observaciones: String = "",
    var partida: String = "",
    var totalPagar: Double = 0.0,
    var montoPagado: Double = 0.0,
    var estado: String = ESTADO_PENDIENTE,
    @Index var clienteId: Long = 0,
    var timestamp: Long = System.currentTimeMillis()
) {
    companion object {
        const val ESTADO_PENDIENTE = "PENDIENTE"
        const val ESTADO_ABONADA   = "ABONADA"      // pago parcial
        const val ESTADO_PAGADA    = "PAGADA"
        const val ESTADO_VENCIDA   = "VENCIDA"
    }
}
```

**Relaciones:**
- `clienteId` → `@ToOne` hacia `Cliente`
- Participa en relación M:N con `Pago` (relación standalone de ObjectBox)

**Índices:**
- `numero` — búsqueda de factura específica
- `clienteId` — facturas de un cliente (query más frecuente)
- `estado` — filtrar PENDIENTE / VENCIDA

---

### 6. `CobranzaCuenta` *(nuevo)*

Representa un instrumento de pago del cliente (banco, tarjeta, proveedor, seguro).

```kotlin
@Entity
data class CobranzaCuenta(
    @Id var id: Long = 0,
    var titulo: String = "",            // "Banco Galicia", "Visa Corporate"
    var tipo: String = "",              // "banco" | "tarjeta" | "proveedor" | "seguro"
    @Index var clienteId: Long = 0
)
```

**Relaciones:**
- `clienteId` → `@ToOne` hacia `Cliente`
- `cuentaId` en `CobranzaMonto` → `@ToMany` lista de montos por moneda

**Índices:**
- `clienteId` — cuentas de un cliente

---

### 7. `CobranzaMonto` *(nuevo)*

Saldo en una moneda específica dentro de una `CobranzaCuenta`.

```kotlin
@Entity
data class CobranzaMonto(
    @Id var id: Long = 0,
    @Index var moneda: String = "",     // "ARS" | "USD" | "GS" | "PEN" | "COP"
    var monto: Double = 0.0,
    @Index var cuentaId: Long = 0
)
```

**Relaciones:**
- `cuentaId` → `@ToOne` hacia `CobranzaCuenta`

**Índices:**
- `moneda` — filtrar por divisa
- `cuentaId` — montos de una cuenta

---

### 8. `Pago` *(nuevo)*

Registro de un cobro realizado. Puede cubrir múltiples facturas.

```kotlin
@Entity
data class Pago(
    @Id var id: Long = 0,
    @Index var clienteId: Long = 0,
    var totalCobrado: Double = 0.0,
    var moneda: String = "GS",
    var firmaPng: ByteArray? = null,    // firma capturada por SignatureView
    var timestamp: Long = System.currentTimeMillis()
)
```

**Relaciones:**
- `clienteId` → `@ToOne` hacia `Cliente`
- `pagoId` en `PagoDetalle` → `@ToMany` lista de formas de pago
- Relación M:N standalone con `Factura` (ObjectBox gestiona internamente)

**Índices:**
- `clienteId` — historial de cobros de un cliente

---

### 9. `PagoDetalle` *(nuevo)*

Forma de pago individual dentro de un `Pago` (efectivo, cheque, transferencia).

```kotlin
@Entity
data class PagoDetalle(
    @Id var id: Long = 0,
    var formaPago: String = "",         // "Efectivo Gs." | "CHEQUE/S DIFERIDO/S" | "Transferencia"
    var importe: Double = 0.0,
    var isCheque: Boolean = false,
    var nroCheque: String = "",
    var fechaEmision: Long = 0L,        // timestamp, 0 si no aplica
    @Index var pagoId: Long = 0
)
```

**Relaciones:**
- `pagoId` → `@ToOne` hacia `Pago`

**Índices:**
- `pagoId` — detalles de un pago

---

## Diagrama de Relaciones

```
┌──────────┐
│ Usuario  │  (singleton — 1 registro activo)
└──────────┘

┌───────────────────────────────────────────────────┐
│                     Cliente                        │
│  id, nombre*, nit*, contacto, telefono,           │
│  imageUrl, divisas (CSV), activo, timestamp       │
└───┬───────────┬──────────┬────────────┬───────────┘
    │ 1:N       │ 1:N      │ 1:N        │ 1:N
    ▼           ▼          ▼            ▼
┌─────────┐ ┌────────┐ ┌──────────┐ ┌──────────────┐
│Actividad│ │Factura │ │AcusePag. │ │CobranzaCuenta│
│         │ │        │ └──────────┘ │              │
│clienteId│ │clienteId│             │  clienteId   │
└─────────┘ └───┬────┘             └──────┬───────┘
                │ M:N                     │ 1:N
                │                         ▼
           ┌────┴─────┐           ┌───────────────┐
           │   Pago   │           │ CobranzaMonto │
           │          │           │  cuentaId     │
           │ clienteId│           └───────────────┘
           └────┬─────┘
                │ 1:N
                ▼
          ┌───────────┐
          │PagoDetalle│
          │  pagoId   │
          └───────────┘

* = campo con @Index
```

---

### 10. `JMCCobro` *(nuevo)*

```kotlin
@Entity
data class JMCCobro(
    @Id var id: Long = 0,
    @Index var name: String = "",
    @Index var taxId: String = "",
    var contact: String = "",
    var phone: String = "",
    var imageUrl: String = "",
    var currencies: String = "GS",
    var active: Boolean = true,
    var timestamp: Long = System.currentTimeMillis()
)
```

**Notas:**
- Misma estructura que `Client` — módulo paralelo para cobros JMC
- `currencies` almacenado como CSV. Extensión: `fun JMCCobro.currencyList() = currencies.split(",")`

**Índices:**
- `name` — búsqueda por nombre
- `taxId` — búsqueda por identificador fiscal

---

## Reglas de Validación

Antes de crear o modificar cualquier entidad ObjectBox, verifica:

1. **@Id siempre es `Long`** — nunca String, Int u otro tipo
2. **Campos de relación usan `Long` con sufijo `Id`** — ej: `clienteId: Long = 0`
3. **No hay `List<String>` directo** — usar String CSV o entidad separada
4. **`ByteArray` solo para `firmaPng`** — no agregar binarios sin justificación
5. **Fechas siempre como `Long` (timestamp)** — nunca String formateado
6. **Todo índice declarado aquí debe estar en el código** — no agregar @Index no documentados
7. **Relaciones M:N** solo entre `Pago` ↔ `Factura` — el resto son 1:N
8. **No agregar campos de estado UI** (`isChecked`, `isEditing`) en entidades @Entity — esos van en el modelo de UI de la capa de presentación
9. **`clienteId = 0`** es el valor centinela para "sin cliente asignado" — no usar -1 ni null
10. **Nuevas entidades deben registrarse en este documento** antes de implementarse
