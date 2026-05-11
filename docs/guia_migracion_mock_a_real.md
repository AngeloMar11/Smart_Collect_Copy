# Guía de migración: Mock → Datos reales

Esta guía explica cómo conectar cada pantalla a su fuente de datos real cuando sea el momento.
La arquitectura actual está diseñada para que el Fragment **nunca cambie** durante esta migración.

---

## Patrón general

Cada feature sigue exactamente este flujo de migración:

```
1. Crear @Entity en data/model/
2. Crear Repository en data/repository/
3. Crear UseCase en domain/usecase/
4. En el ViewModel: reemplazar MockProvider.xxx por UseCase.invoke()
5. En MockProvider: eliminar la entrada migrada
6. Eliminar el archivo MockData correspondiente cuando ya no se use
```

---

## Checklist por feature

### Clientes
- [ ] Crear `data/model/Cliente.kt` con `@Entity`
- [ ] Crear `data/repository/ClienteRepository.kt`
  - `obtenerTodos(): Flow<List<Cliente>>`
- [ ] Crear `domain/usecase/GetClientesUseCase.kt`
- [ ] En `ClientesViewModel.cargarClientes()`:
  ```kotlin
  // Reemplazar:
  _state.value = UiState.Success(MockProvider.clientes)
  // Con:
  getClientesUseCase()
      .catch { _state.value = UiState.Error(it.message ?: "Error") }
      .collect { _state.value = UiState.Success(it) }
  ```
- [ ] Eliminar `MockProvider.clientes` y `ClientesMockData.kt`

---

### Cobranzas (detalle de cliente)
- [ ] Crear `data/model/Cobranza.kt` con `@Entity`
- [ ] Crear `data/repository/CobranzaRepository.kt`
  - `obtenerPorCliente(clienteId: Long): Flow<List<Cobranza>>`
- [ ] Crear `domain/usecase/GetCobranzasUseCase.kt`
- [ ] En `ClienteDetalleViewModel.cargarCobranzas()`:
  ```kotlin
  // Reemplazar el delay + MockProvider por:
  getCobranzasUseCase(clienteId)
      .catch { _cobranzasState.value = UiState.Error(it.message ?: "Error") }
      .collect { _cobranzasState.value = UiState.Success(it) }
  ```
- [ ] Eliminar `MockProvider.cobranzas` y `CobranzaMockData.kt`

---

### Facturas (pago de facturas)
- [ ] Crear `data/model/Factura.kt` con `@Entity`
  - Nota: el `data class Factura` actual en `ui/cobros/FacturaMock.kt` tiene campos de estado UI
    (`isChecked`, `isEditing`). Al migrar, separar modelo de datos del estado de UI.
- [ ] Crear `data/repository/FacturaRepository.kt`
  - `obtenerPendientes(): Flow<List<Factura>>`
- [ ] Crear `domain/usecase/GetFacturasPendientesUseCase.kt`
- [ ] En `PagoFacturasViewModel`:
  ```kotlin
  // Reemplazar MockProvider.facturas por:
  getFacturasUseCase()
      .catch { /* emit error */ }
      .collect { facturas -> _facturas.value = facturas.map { it.toUiModel() } }
  ```
- [ ] Eliminar `MockProvider.facturas` y `FacturaMockData.kt`

---

### Acuses de pagarés
- [ ] Convertir `AcusePagare` a `@Entity` en `data/model/AcusePagare.kt`
  - Agregar `@Entity` y `@Id var id: Long = 0` (el campo `id` actual es `String`, convertir a `Long`)
- [ ] Crear `data/repository/AcusePagareRepository.kt`
  - `obtenerTodos(): Flow<List<AcusePagare>>`
  - `marcarDevuelto(id: Long): suspend`
- [ ] Crear `domain/usecase/GetAcusesUseCase.kt`
- [ ] En `AcusesPagaresViewModel.cargarDatos()`:
  ```kotlin
  // Reemplazar MockProvider.acusesPagares por:
  allAcuses = getAcusesUseCase().first()
  ```
- [ ] Eliminar `MockProvider.acusesPagares` y `AcusePagareMockData.kt`

---

### Actividades del dashboard
Las actividades **ya tienen** repositorio y use cases reales (`ActividadRepository`, `GetActividadesPendientesUseCase`).
El `DashboardViewModel` ya conecta con ObjectBox. `ActividadMockData` se usa solo para el seed inicial
en bases de datos vacías.

- [ ] Cuando el backend provea datos reales, eliminar `insertarDatosDemo()` de `DashboardViewModel`
- [ ] Eliminar `MockProvider.actividadesDemo` y `ActividadMockData.kt`

---

### Perfil de usuario
- [ ] Definir fuente de datos del perfil (API, BD local, SharedPreferences)
- [ ] Crear repository/usecase correspondiente
- [ ] En `PerfilViewModel`: reemplazar `MockProvider.perfilDemo` por la fuente real
- [ ] Eliminar `MockProvider.perfilDemo` y `PerfilMockData.kt`

---

### Reporte de pago
El reporte se construye con datos del flujo de cobranza (facturas pagadas + medios de pago).
Una vez que Facturas y Pagos tengan persistencia real:

- [ ] `ReportePagoViewModel` recibe los datos desde `PagosViewModel` (vía Navigation args o SharedViewModel)
- [ ] Eliminar `MockProvider` del reporte y `ReporteMockData.kt`

---

## Eliminación final de MockProvider

Cuando todas las features estén migradas:

1. `MockProvider.kt` debe estar vacío de entradas
2. Eliminar `MockProvider.kt`
3. Eliminar el directorio `ui/mock/` completo
4. Verificar que no queden imports de `com.collection_app.ui.mock` en ningún archivo

---

## Notas importantes

- **El Fragment nunca cambia durante la migración.** El contrato `StateFlow<UiState<T>>` es la interfaz estable entre ViewModel y Fragment.
- **Migrar de a una feature por vez.** El sistema de mocks centralizado permite hacer esto sin romper el resto de la app.
- **No agregar Hilt/Dagger** sin consultar. La DI manual funciona para este proyecto.
- **Toda operación de BD en `Dispatchers.IO`.** Los Flows de ObjectBox ya lo manejan internamente.
