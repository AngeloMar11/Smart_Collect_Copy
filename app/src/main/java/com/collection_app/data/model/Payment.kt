package com.collection_app.data.model

import io.objectbox.annotation.Entity
import io.objectbox.annotation.Id
import io.objectbox.annotation.Index

@Entity
data class Payment(
    @Id var id: Long = 0,
    @Index var clientId: Long = 0,
    var totalCollected: Double = 0.0,
    var currency: String = "GS",
    var signaturePng: ByteArray? = null,
    var timestamp: Long = System.currentTimeMillis()
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Payment) return false
        return id == other.id
    }

    override fun hashCode(): Int = id.hashCode()
}
