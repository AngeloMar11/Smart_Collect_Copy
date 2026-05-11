package com.collection_app.ui.clients

/**
 * Modelo de UI para un cliente.
 * Los datos de demostración viven en ui/mock/ClientsMockData.kt
 * PENDIENTE DE MIGRACIÓN: reemplazar por entidad @Entity Cliente en data/model/
 */
data class ClientMock(
    val id: String,
    val name: String,
    val taxId: String,
    val contact: String,
    val phone: String = "",
    val imageUrl: String,
    val currencies: List<String> = listOf("GS")
)
