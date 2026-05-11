package com.collection_app.ui.mock

import com.collection_app.R
import com.collection_app.ui.clients.detail.CollectionItemAmount
import com.collection_app.ui.clients.detail.CollectionMock

/**
 * Datos de presentación mock para la pantalla de detalle de cliente.
 * Los modelos CollectionMock y CollectionItemAmount están en ui/clients/detail/CollectionMock.kt
 * PENDIENTE DE MIGRACIÓN: reemplazar por GetCollectionsUseCase
 */
object CollectionMockData {

    val collections = listOf(
        CollectionMock(
            id = 1,
            title = "Banco Galicia",
            iconRes = R.drawable.ic_bank,
            iconTint = R.color.ficha_icon_blue,
            bgTint = R.color.ficha_icon_bg_blue,
            amounts = listOf(
                CollectionItemAmount("ARS", "450.000,00"),
                CollectionItemAmount("PEN", "1.950,00"),
                CollectionItemAmount("COP", "2.100.000,00")
            )
        ),
        CollectionMock(
            id = 2,
            title = "Visa Corporate",
            iconRes = R.drawable.ic_credit_card,
            iconTint = R.color.ficha_icon_purple,
            bgTint = R.color.ficha_icon_bg_purple,
            amounts = listOf(
                CollectionItemAmount("USD", "1,500.00")
            )
        ),
        CollectionMock(
            id = 3,
            title = "Proveedor Logistica",
            iconRes = R.drawable.ic_truck,
            iconTint = R.color.ficha_icon_green,
            bgTint = R.color.ficha_icon_bg_green,
            amounts = listOf(
                CollectionItemAmount("ARS", "89.900,00"),
                CollectionItemAmount("PEN", "390,00"),
                CollectionItemAmount("COP", "420.000,00")
            )
        ),
        CollectionMock(
            id = 4,
            title = "Seguros La Estrella",
            iconRes = R.drawable.ic_shield,
            iconTint = R.color.ficha_icon_orange,
            bgTint = R.color.ficha_icon_bg_orange,
            amounts = listOf(
                CollectionItemAmount("ARS", "53.000,00")
            )
        )
    )
}
