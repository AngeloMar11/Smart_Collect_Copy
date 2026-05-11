package com.collection_app.data.model

import io.objectbox.annotation.Entity
import io.objectbox.annotation.Id

/**
 * Entidad principal de producto para ObjectBox.
 * Representa un artículo de colección con nombre, precio y marca de tiempo.
 */
@Entity
data class Product(
    @Id var id: Long = 0,
    var nombre: String = "",
    var precio: Double = 0.0,
    var timestamp: Long = System.currentTimeMillis()
)
