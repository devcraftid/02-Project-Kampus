package com.smartlife.app.data.model

import com.google.firebase.Timestamp

data class VaultAlbum(
    val id: String = "",
    val name: String = "",
    val coverImageFileName: String? = null,
    val createdAt: Timestamp = Timestamp.now()
)
