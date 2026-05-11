package com.collection_app.ui.mock

import com.collection_app.ui.clients.ClientMock

/**
 * Datos de presentación mock para la pantalla de clientes.
 * El modelo ClientMock está definido en ui/clients/ClientMock.kt
 * PENDIENTE DE MIGRACIÓN: reemplazar por GetClientsUseCase
 */
object ClientsMockData {
    val clients = listOf(
        ClientMock(
            id = "1",
            name = "Inversiones Bogotá S.A.S.",
            taxId = "900.123.456-1",
            contact = "Carlos Mario Restrepo",
            phone = "+57 310 123 4567",
            imageUrl = "https://picsum.photos/seed/client1/400/200",
            currencies = listOf("GS")
        ),
        ClientMock(
            id = "2",
            name = "Constructora El Cóndor",
            taxId = "890.321.654-2",
            contact = "Lucía Méndez Giraldo",
            phone = "+57 320 987 6543",
            imageUrl = "https://picsum.photos/seed/client2/400/200",
            currencies = listOf("GS", "USD")
        ),
        ClientMock(
            id = "3",
            name = "Transportes Unidos LTDA",
            taxId = "800.555.999-0",
            contact = "Andrés Felipe Soto",
            phone = "+57 315 456 7890",
            imageUrl = "https://picsum.photos/seed/client3/400/200",
            currencies = listOf("USD")
        )
    )
}
