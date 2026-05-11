package com.collection_app.ui.collections

import androidx.lifecycle.ViewModel
import com.collection_app.ui.mock.MockProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class InvoicePaymentViewModel : ViewModel() {
    private val _invoices = MutableStateFlow(MockProvider.invoices)
    val invoices: StateFlow<List<InvoiceUiModel>> = _invoices.asStateFlow()

    private val _totalDue = MutableStateFlow(0.0)
    val totalDue: StateFlow<Double> = _totalDue.asStateFlow()

    init {
        calculateTotal()
    }

    fun toggleCheck(id: String, isChecked: Boolean) {
        _invoices.update { list ->
            list.map { if (it.id == id) it.copy(isChecked = isChecked) else it }
        }
        calculateTotal()
    }

    fun setEditing(id: String, isEditing: Boolean) {
        _invoices.update { list ->
            list.map { if (it.id == id) it.copy(isEditing = isEditing) else it }
        }
        calculateTotal()
    }

    fun setCreditNote(id: String, ncPct: Int?) {
        _invoices.update { list ->
            list.map { if (it.id == id) it.copy(editCreditNotePct = ncPct) else it }
        }
        calculateTotal()
    }

    fun saveEdits(id: String, amount: Double, interest: Double, ncPct: Int?) {
        _invoices.update { list ->
            list.map {
                if (it.id == id) {
                    it.copy(
                        isEditing = false,
                        editAmountDue = amount,
                        editInterestDue = interest,
                        editCreditNotePct = ncPct,
                        isChecked = true // auto-check when explicitly editing and saving
                    )
                } else it
            }
        }
        calculateTotal()
    }

    private fun calculateTotal() {
        var total = 0.0
        _invoices.value.forEach { invoice ->
            if (invoice.isChecked) {
                var sum = invoice.totalDue

                // If there are explicit edits, use those instead
                if (invoice.editAmountDue != null) {
                    val base = invoice.editAmountDue ?: 0.0
                    val interest = invoice.editInterestDue ?: 0.0
                    sum = base + interest
                    if (invoice.editCreditNotePct != null) {
                        val discount = sum * (invoice.editCreditNotePct!! / 100.0)
                        sum -= discount
                    }
                }

                total += sum
            }
        }
        _totalDue.value = total
    }
}
