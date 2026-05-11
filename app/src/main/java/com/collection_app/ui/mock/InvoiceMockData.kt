package com.collection_app.ui.mock

import com.collection_app.ui.collections.InvoiceUiModel

/**
 * Datos de presentación mock para la pantalla de pago de facturas.
 * PENDIENTE DE MIGRACIÓN: reemplazar por GetPendingInvoicesUseCase
 */
object InvoiceMockData {
    val invoices = listOf(
        InvoiceUiModel(
            id = "1",
            number = "FAC-2023-1092",
            dueDate = "25/11/2023",
            documentType = "Factura Venta",
            notes = "Servicios Logísticos Mensuales",
            batch = "001",
            totalDue = 4250.00,
            isChecked = true
        ),
        InvoiceUiModel(
            id = "2",
            number = "FAC-2023-1098",
            dueDate = "30/11/2023",
            documentType = "Nota de Cargo",
            notes = "Mantenimiento de Flota #42",
            batch = "003",
            totalDue = 890.50
        ),
        InvoiceUiModel(
            id = "3",
            number = "FAC-2023-1105",
            dueDate = "05/12/2023",
            documentType = "Factura Venta",
            notes = "Insumos de Oficina y Papelería",
            batch = "002",
            totalDue = 155.00
        )
    )
}
