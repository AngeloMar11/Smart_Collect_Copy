package com.collection_app.data.model

import io.objectbox.annotation.Entity
import io.objectbox.annotation.Id
import io.objectbox.annotation.Index

@Entity
data class CollectionAmount(
    @Id var id: Long = 0,
    @Index var currency: String = "",
    var amount: Double = 0.0,
    @Index var accountId: Long = 0
)
