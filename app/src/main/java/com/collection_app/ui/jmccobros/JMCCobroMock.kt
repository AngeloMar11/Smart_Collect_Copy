package com.collection_app.ui.jmccobros

data class JMCCobroMock(
    val id: Int,
    val name: String,
    val taxId: String,
    val contact: String,
    val phone: String = "",
    val imageUrl: String,
    val currencies: List<String> = listOf("GS")
)
