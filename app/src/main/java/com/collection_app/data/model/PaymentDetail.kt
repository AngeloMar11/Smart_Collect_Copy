package com.collection_app.data.model

import io.objectbox.annotation.Entity
import io.objectbox.annotation.Id
import io.objectbox.annotation.Index

@Entity
data class PaymentDetail(
    @Id var id: Long = 0,
    var paymentMethod: String = "",
    var amount: Double = 0.0,
    var isCheque: Boolean = false,
    var checkNumber: String = "",
    var issueDate: Long = 0L,
    @Index var paymentId: Long = 0
)
