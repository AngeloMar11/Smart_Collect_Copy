package com.collection_app.data.model

import io.objectbox.annotation.Entity
import io.objectbox.annotation.Id
import io.objectbox.annotation.Index

@Entity
data class User(
    @Id var id: Long = 0,
    var name: String = "",
    @Index var email: String = "",
    var phone: String = "",
    var company: String = ""
)
