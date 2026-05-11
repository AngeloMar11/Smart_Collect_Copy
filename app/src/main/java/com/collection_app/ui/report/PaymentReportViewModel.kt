package com.collection_app.ui.report

import androidx.lifecycle.ViewModel
import com.collection_app.ui.mock.MockProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ReportInvoice(
    val invoiceNumber: String,
    val installment: String,
    val dueDate: String,
    val amount: Double
)

data class ReportPaymentDetail(
    val paymentMethod: String,
    val amount: Double,
    val isCheque: Boolean = false,
    val checkNumber: String? = null,
    val issueDate: String? = null
)

class PaymentReportViewModel : ViewModel() {

    private val _paidInvoices = MutableStateFlow<List<ReportInvoice>>(emptyList())
    val paidInvoices: StateFlow<List<ReportInvoice>> = _paidInvoices.asStateFlow()

    private val _paymentDetails = MutableStateFlow<List<ReportPaymentDetail>>(emptyList())
    val paymentDetails: StateFlow<List<ReportPaymentDetail>> = _paymentDetails.asStateFlow()

    private val _totalPaid = MutableStateFlow(0.0)
    val totalPaid: StateFlow<Double> = _totalPaid.asStateFlow()

    init {
        loadMockData()
    }

    private fun loadMockData() {
        _paidInvoices.value = MockProvider.reportInvoices
        _paymentDetails.value = MockProvider.reportPayments
        _totalPaid.value = MockProvider.reportInvoices.sumOf { it.amount }
    }
}
