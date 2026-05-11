package com.collection_app.data.model

import io.objectbox.annotation.Entity
import io.objectbox.annotation.Id
import io.objectbox.annotation.Index

@Entity
data class PromissoryNote(
    @Id var id: Long = 0,
    @Index var code: String = "",
    var recipient: String = "",
    var company: String = "",
    var date: Long = 0L,
    var quantity: Int = 0,
    var assignedAmount: Double = 0.0,
    @Index var clientId: Long = 0
)
