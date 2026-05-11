package com.collection_app.ui.payments

import java.util.UUID

sealed class PaymentMethodType(val name: String) {
    object Efectivo : PaymentMethodType("Efectivo")
    object Cheque : PaymentMethodType("Cheque")
    object Transferencia : PaymentMethodType("Transferencia")
}

data class AddedPayment(
    val id: String = UUID.randomUUID().toString(),
    val type: PaymentMethodType,
    val amount: Double,
    // Cheque specific fields
    val bank: String? = null,
    val checkNumber: String? = null,
    val accountNumber: String? = null,
    val drawer: String? = null,
    val issueDate: String? = null,
    val expirationDate: String? = null
)
