package com.collection_app.data.model

import io.objectbox.annotation.Entity
import io.objectbox.annotation.Id
import io.objectbox.annotation.Index

@Entity
data class CollectionAccount(
    @Id var id: Long = 0,
    var title: String = "",
    var type: String = "",
    @Index var clientId: Long = 0
)
