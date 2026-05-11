package com.collection_app.ui.mock

/**
 * Punto de acceso centralizado a todos los datos de presentación mock.
 *
 * Para conectar lógica real en cualquier feature: reemplazar la referencia
 * a MockProvider en el ViewModel correspondiente por la llamada al UseCase.
 * El Fragment no requiere cambios — el contrato StateFlow<UiState<T>> es estable.
 *
 * NOTA: Este objeto debe eliminarse progresivamente a medida que cada
 * feature se conecte a su fuente de datos real. Ver docs/guia_migracion_mock_a_real.md
 */
object MockProvider {
    val clients get() = ClientsMockData.clients
    val collections get() = CollectionMockData.collections
    val invoices get() = InvoiceMockData.invoices
    val promissoryNotes get() = PromissoryNoteMockData.notes
    val tasksDemo get() = TaskMockData.tasksDemo
    val profileDemo get() = ProfileMockData.profileDemo
    val reportInvoices get() = ReportMockData.paidInvoices
    val reportPayments get() = ReportMockData.paymentDetails
    val jmcCobros get() = JMCCobrosMockData.jmcCobros
}
