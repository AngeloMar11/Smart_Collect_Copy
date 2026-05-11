package com.collection_app.data.model

import io.objectbox.annotation.Entity
import io.objectbox.annotation.Id

/**
 * Entidad que representa una actividad/tarea de cobro o visita.
 * Cada actividad tiene un tipo (industrial, persona, tienda, taller),
 * un monto asociado y un estado de seguimiento.
 */
@Entity
data class Task(
    @Id var id: Long = 0,
    var name: String = "",
    var detail: String = "",
    var amount: Double = 0.0,
    var status: String = STATUS_PENDING,
    var type: String = TYPE_GENERAL,
    var timestamp: Long = System.currentTimeMillis(),
    var clientId: Long = 0
) {
    companion object {
        const val STATUS_PENDING   = "PENDIENTE"
        const val STATUS_COMPLETED = "COMPLETADO"
        const val STATUS_CANCELLED = "CANCELADO"

        const val TYPE_GENERAL    = "general"
        const val TYPE_INDUSTRIAL = "industrial"
        const val TYPE_PERSON     = "persona"
        const val TYPE_STORE      = "tienda"
        const val TYPE_WORKSHOP   = "taller"
    }
}
