package com.collection_app.ui.mock

import com.collection_app.ui.report.ReportInvoice
import com.collection_app.ui.report.ReportPaymentDetail

/**
 * Datos de presentación mock para la pantalla de reporte de pago.
 * PENDIENTE DE MIGRACIÓN: reemplazar por datos reales del flujo de cobranza
 * (facturas pagadas + medios de pago del paso anterior).
 */
object ReportMockData {

    val paidInvoices = listOf(
        ReportInvoice(
            invoiceNumber = "001-001-0079868",
            installment = "1",
            dueDate = "2024-12-04",
            amount = 924817.0
        )
    )

    val paymentDetails = listOf(
        ReportPaymentDetail(
            paymentMethod = "Efectivo Gs.",
            amount = 500000.0,
            isCheque = false
        ),
        ReportPaymentDetail(
            paymentMethod = "CHEQUE/S DIFERIDO/S",
            amount = 424817.0,
            isCheque = true,
            checkNumber = "99009-76",
            issueDate = "29/07/2025"
        )
    )
}
