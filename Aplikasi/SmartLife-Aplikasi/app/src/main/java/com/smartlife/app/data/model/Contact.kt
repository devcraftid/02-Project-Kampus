package com.smartlife.app.data.model

import com.google.firebase.Timestamp

data class Contact(
    val id: String = "",
    val name: String = "",
    val phoneNumber: String = "",
    val relation: String = "",
    val createdAt: Timestamp = Timestamp.now()
)
