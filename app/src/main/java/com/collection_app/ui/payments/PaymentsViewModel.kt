package com.collection_app.ui.payments

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class PaymentsViewModel : ViewModel() {

    private val _totalDue = MutableStateFlow(0.0)
    val totalDue: StateFlow<Double> = _totalDue.asStateFlow()

    private val _addedPayments = MutableStateFlow<List<AddedPayment>>(emptyList())
    val addedPayments: StateFlow<List<AddedPayment>> = _addedPayments.asStateFlow()

    private val _remainingBalance = MutableStateFlow(0.0)
    val remainingBalance: StateFlow<Double> = _remainingBalance.asStateFlow()

    // Active draft form handling
    private val _selectedPaymentMethod = MutableStateFlow<PaymentMethodType?>(null)
    val selectedPaymentMethod: StateFlow<PaymentMethodType?> = _selectedPaymentMethod.asStateFlow()

    // Pass the initial total from Invoices screen
    fun initTotal(total: Double) {
        _totalDue.value = total
        recalculateBalance()
    }

    fun selectPaymentMethod(type: PaymentMethodType?) {
        _selectedPaymentMethod.value = type
    }

    fun addPayment(payment: AddedPayment) {
        _addedPayments.update { current ->
            // If editing an existing one, replace it, else add new
            val existing = current.find { it.id == payment.id }
            if (existing != null) {
                current.map { if (it.id == payment.id) payment else it }
            } else {
                current + payment
            }
        }
        _selectedPaymentMethod.value = null // Close the form
        recalculateBalance()
    }

    fun deletePayment(id: String) {
        _addedPayments.update { current ->
            current.filterNot { it.id == id }
        }
        recalculateBalance()
    }

    private fun recalculateBalance() {
        val totalAdded = _addedPayments.value.sumOf { it.amount }
        val remaining = _totalDue.value - totalAdded
        _remainingBalance.value = remaining
    }
}
