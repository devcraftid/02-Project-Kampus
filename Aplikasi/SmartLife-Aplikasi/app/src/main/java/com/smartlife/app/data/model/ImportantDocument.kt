package com.smartlife.app.data.model

import com.google.firebase.Timestamp

data class ImportantDocument(
    val id: String = "",
    val title: String = "",
    val type: String = "",          // KTP, SIM, STNK, Paspor, BPJS, Catatan
    val data: String = "",
    val notes: String = "",
    val imageUrl: String = "",      // Optional uploaded image URL
    val updatedAt: Timestamp = Timestamp.now()
)

