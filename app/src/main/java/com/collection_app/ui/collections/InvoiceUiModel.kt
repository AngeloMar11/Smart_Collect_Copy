package com.collection_app.ui.collections

/**
 * Modelo de estado de UI para una factura en la pantalla de cobros.
 * Contiene tanto los datos de presentación como el estado de edición.
 * PENDIENTE DE MIGRACIÓN: separar datos (@Entity Invoice) de estado de UI
 * cuando se conecte a ObjectBox.
 */
data class InvoiceUiModel(
    val id: String,
    val number: String,
    val dueDate: String,
    val documentType: String,
    val notes: String,
    val batch: String,
    val totalDue: Double,
    var isChecked: Boolean = false,
    var isEditing: Boolean = false,
    var editAmountDue: Double? = null,
    var editInterestDue: Double? = null,
    var editCreditNotePct: Int? = null
)
