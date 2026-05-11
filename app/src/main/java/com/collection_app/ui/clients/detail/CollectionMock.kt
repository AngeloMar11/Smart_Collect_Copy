package com.collection_app.ui.clients.detail

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes

/**
 * Representa cada moneda con su respectivo total.
 */
data class CollectionItemAmount(
    val currency: String,
    val formattedAmount: String
)

/**
 * Modelo de UI para una tarjeta de cobranza (banco, tarjeta, proveedor, seguro).
 * Los datos de demostración viven en ui/mock/CollectionMockData.kt
 * PENDIENTE DE MIGRACIÓN: reemplazar por entidad @Entity Cobranza en data/model/
 */
data class CollectionMock(
    val id: Int,
    val title: String,
    @DrawableRes val iconRes: Int,
    @ColorRes val iconTint: Int,
    @ColorRes val bgTint: Int,
    val amounts: List<CollectionItemAmount>
)
