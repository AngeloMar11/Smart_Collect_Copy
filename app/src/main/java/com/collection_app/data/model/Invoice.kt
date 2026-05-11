package com.collection_app.data.model

import io.objectbox.annotation.Entity
import io.objectbox.annotation.Id
import io.objectbox.annotation.Index

@Entity
data class Invoice(
    @Id var id: Long = 0,
    @Index var number: String = "",
    var dueDate: Long = 0L,
    var documentType: String = "",
    var notes: String = "",
    var batch: String = "",
    var totalDue: Double = 0.0,
    var amountPaid: Double = 0.0,
    var status: String = STATUS_PENDING,
    @Index var clientId: Long = 0,
    var timestamp: Long = System.currentTimeMillis()
) {
    companion object {
        const val STATUS_PENDING  = "PENDIENTE"
        const val STATUS_PARTIAL  = "ABONADA"
        const val STATUS_PAID     = "PAGADA"
        const val STATUS_OVERDUE  = "VENCIDA"
    }
}
