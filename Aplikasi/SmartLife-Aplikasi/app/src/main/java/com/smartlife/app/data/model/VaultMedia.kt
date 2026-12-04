package com.smartlife.app.data.model

import com.google.firebase.Timestamp

data class VaultMedia(
    val id: String = "",
    val albumId: String? = null,
    val type: String = "", // "image", "video", "file"
    val fileName: String = "", // e.g. "vault_img_12345.jpg"
    val originalName: String = "",
    val createdAt: Timestamp = Timestamp.now()
)
