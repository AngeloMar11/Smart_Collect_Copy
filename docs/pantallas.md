# Pantallas — Collection App (SmartCollect)

## Mapa de pantallas

| Pantalla | Clase | Datos | Estado mock |
|---|---|---|---|
| Splash | `SplashActivity` | — | N/A |
| Login | `LoginActivity` | Usuario / contraseña | Simulado |
| Dashboard | `DashboardFragment` | Actividades del día + resumen financiero | `ActividadMockData` |
| Clientes | `ClientesFragment` | Lista de clientes | `ClientesMockData` |
| Detalle de cliente | `ClienteDetalleFragment` | Ficha + cobranzas | `CobranzaMockData` |
| Pago de facturas | `PagoFacturasFragment` | Facturas pendientes | `FacturaMockData` |
| Registro de pagos | `PagosFragment` | Medios de pago + saldo | Dinámico en memoria |
| Reporte de pago | `ReportePagoFragment` | Facturas abonadas + firma | `ReporteMockData` |
| Acuses de pagarés | `AcusesPagaresFragment` | Lista de pagarés + búsqueda | `AcusePagareMockData` |
| Impresiones | `ImpresionesFragment` | Tipo de doc + fecha | Configurable |
| Vista previa | `VistaPreviaImpresionFragment` | Preview de impresión | Hardcodeado |
| Perfil de usuario | `PerfilUsuarioFragment` | Datos del usuario + contraseña | `PerfilMockData` |
| Productos (legacy) | `ProductFragment` | CRUD de productos | ObjectBox real |

---

## Flujos de navegación

### Flujo de cobranza (principal)
```
Dashboard
  └─▶ Clientes
        └─▶ Detalle de cliente
              └─▶ [Seleccionar facturas]
                    └─▶ Pago de facturas
                          └─▶ Registro de pagos
                                └─▶ Reporte de pago (con firma)
```

### Flujo de pagarés
```
Dashboard
  └─▶ Acuses de pagarés
        └─▶ [Buscar por destinatario / empresa / id]
        └─▶ [Registrar devolución]
```

### Flujo de impresiones
```
Dashboard
  └─▶ Impresiones
        └─▶ Vista previa de impresión
```

---

## Detalle por pantalla

### Dashboard
- Muestra meta del día vs. recaudado (barra de progreso + porcentaje)
- Lista de actividades pendientes con tipo e ícono
- Toggle de tema claro/oscuro (persiste entre sesiones)
- Avatar con `PerfilMenuBottomSheet` (ver perfil / cerrar sesión)
- **Conectar:** reemplazar `ActividadMockData` por `GetActividadesPendientesUseCase` y `GetResumenDiaUseCase`

### Clientes
- Listado con foto, nombre y botones "Ver detalle" / "Llamar"
- Imágenes cargadas con Coil
- **Conectar:** reemplazar `MockProvider.clientes` por `GetClientesUseCase`

### Detalle de cliente
- Tabs: Ficha (datos personales) / Gestión (cobranzas)
- Toggle Particular / Laboral en tab de gestión
- Tarjetas de cobranza con montos por moneda
- Selector de moneda (`MonedaPagoBottomSheet`): ARS, PEN, COP, USD
- **Conectar:** reemplazar `MockProvider.cobranzas` por `GetCobranzasUseCase`

### Pago de facturas
- Lista de facturas con checkbox de selección
- Edición inline de monto e interés
- Nota de crédito por factura (`NotaCreditoDialog`): 5%, 10%, 15%
- Total a pagar calculado en tiempo real
- **Conectar:** reemplazar `MockProvider.facturas` por `GetFacturasUseCase`

### Registro de pagos
- Dropdown de medio de pago: Efectivo / Cheque / Transferencia*
- Formulario dinámico según tipo (cheque agrega campos de banco/número)
- Lista de pagos agregados con botones editar y eliminar
- Saldo restante calculado en tiempo real
- *Transferencia: pendiente de implementación (stub documentado)

### Reporte de pago
- Tabla de facturas abonadas
- Detalle de pagos realizados
- `SignatureView` para captura de firma digital
- Botones de acción habilitados solo tras firmar

### Acuses de pagarés
- Búsqueda en tiempo real (por destinatario, empresa o ID)
- Registro de devolución con diálogo de confirmación
- **Conectar:** reemplazar `MockProvider.acusesPagares` por `GetAcusesUseCase`

### Perfil de usuario
- Edición de nombre, email, teléfono, empresa
- Cambio de contraseña con validación
- Detección de cambios sin guardar

---

## Componentes reutilizables

| Componente | Clase | Uso |
|---|---|---|
| Estado de UI | `UiState<T>` (sealed) | Todos los ViewModels de feature |
| Helper de render | `UiState<T>.render()` | Observación en Fragments |
| Firma digital | `SignatureView` | ReportePagoFragment |
| Selector de moneda | `MonedaPagoBottomSheet` | ClienteDetalleFragment |
| Selector de descuento | `NotaCreditoDialog` | PagoFacturasFragment |
| Menú de perfil | `PerfilMenuBottomSheet` | DashboardFragment |
| Toast | `Context.showToast()` | Cualquier Fragment/Activity |
| Formato moneda | `Double.toCurrency()` | Adapters y Fragments |
