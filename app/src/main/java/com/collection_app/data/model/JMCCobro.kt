package com.collection_app.data.model

import io.objectbox.annotation.Entity
import io.objectbox.annotation.Id
import io.objectbox.annotation.Index

@Entity
data class JMCCobro(
    @Id var id: Long = 0,
    @Index var name: String = "",
    @Index var taxId: String = "",
    var contact: String = "",
    var phone: String = "",
    var imageUrl: String = "",
    var currencies: String = "GS",
    var active: Boolean = true,
    var timestamp: Long = System.currentTimeMillis()
)
