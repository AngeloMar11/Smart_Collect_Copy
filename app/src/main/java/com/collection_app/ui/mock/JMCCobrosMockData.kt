package com.collection_app.ui.mock

import com.collection_app.ui.jmccobros.JMCCobroMock

object JMCCobrosMockData {
    val jmcCobros = listOf(
        JMCCobroMock(
            id = 1,
            name = "Distribuidora JMC Norte",
            taxId = "800.234.567-1",
            contact = "Jorge Manuel Castillo",
            phone = "+57 310 234 5678",
            imageUrl = "https://picsum.photos/seed/jmc1/400/200",
            currencies = listOf("GS")
        ),
        JMCCobroMock(
            id = 2,
            name = "Servicios JMC Centro",
            taxId = "900.456.789-2",
            contact = "María Elena Torres",
            phone = "+57 321 876 5432",
            imageUrl = "https://picsum.photos/seed/jmc2/400/200",
            currencies = listOf("GS", "USD")
        ),
        JMCCobroMock(
            id = 3,
            name = "Logística JMC Sur",
            taxId = "700.321.123-0",
            contact = "Pedro Ramírez Vega",
            phone = "+57 316 543 2109",
            imageUrl = "https://picsum.photos/seed/jmc3/400/200",
            currencies = listOf("USD")
        )
    )
}
