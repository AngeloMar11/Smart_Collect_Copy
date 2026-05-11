package com.collection_app.ui.jmccobros.detail

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes

data class JMCCobroCollectionItemAmount(
    val currency: String,
    val formattedAmount: String
)

data class JMCCobroCollectionMock(
    val id: Int,
    val title: String,
    @DrawableRes val iconRes: Int,
    @ColorRes val iconTint: Int,
    @ColorRes val bgTint: Int,
    val amounts: List<JMCCobroCollectionItemAmount>
)
