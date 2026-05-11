package com.collection_app.ui.mock

import com.collection_app.R
import com.collection_app.ui.jmccobros.detail.JMCCobroCollectionItemAmount
import com.collection_app.ui.jmccobros.detail.JMCCobroCollectionMock

object JMCCobroCollectionMockData {

    val collections = listOf(
        JMCCobroCollectionMock(
            id = 1,
            title = "Banco Nacional JMC",
            iconRes = R.drawable.ic_bank,
            iconTint = R.color.ficha_icon_blue,
            bgTint = R.color.ficha_icon_bg_blue,
            amounts = listOf(
                JMCCobroCollectionItemAmount("GS", "₲ 4.500.000"),
                JMCCobroCollectionItemAmount("USD", "1.200,00")
            )
        ),
        JMCCobroCollectionMock(
            id = 2,
            title = "Tarjeta JMC Plus",
            iconRes = R.drawable.ic_credit_card,
            iconTint = R.color.ficha_icon_purple,
            bgTint = R.color.ficha_icon_bg_purple,
            amounts = listOf(
                JMCCobroCollectionItemAmount("USD", "850,00")
            )
        ),
        JMCCobroCollectionMock(
            id = 3,
            title = "Proveedor JMC Norte",
            iconRes = R.drawable.ic_truck,
            iconTint = R.color.ficha_icon_green,
            bgTint = R.color.ficha_icon_bg_green,
            amounts = listOf(
                JMCCobroCollectionItemAmount("GS", "₲ 2.100.000")
            )
        )
    )
}
