package com.smartlife.app.data.repository

import com.smartlife.app.data.firebase.FirebaseManager
import com.smartlife.app.data.model.VaultAlbum
import com.smartlife.app.data.model.VaultMedia
import kotlinx.coroutines.tasks.await

class VaultRepository {

    private val uid get() = FirebaseManager.currentUid ?: throw Exception("User not logged in")
    
    private val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
    private val albumsCollection get() = db.collection("users").document(uid).collection("vaultAlbums")
    private val mediaCollection get() = db.collection("users").document(uid).collection("vaultMedia")

    // --- ALBUMS ---
    
    suspend fun getAlbums(): List<VaultAlbum> {
        val results = albumsCollection
            .get()
            .await()
            .toObjects(VaultAlbum::class.java)
        return results.sortedByDescending { it.createdAt.seconds }
    }

    suspend fun saveAlbum(album: VaultAlbum) {
        if (album.id.isEmpty()) {
            val docRef = albumsCollection.document()
            docRef.set(album.copy(id = docRef.id)).await()
        } else {
            albumsCollection.document(album.id).set(album).await()
        }
    }

    suspend fun deleteAlbum(albumId: String) {
        albumsCollection.document(albumId).delete().await()
    }

    // --- MEDIA ---

    suspend fun getMediaByAlbum(albumId: String): List<VaultMedia> {
        val results = mediaCollection
            .whereEqualTo("albumId", albumId)
            .get()
            .await()
            .toObjects(VaultMedia::class.java)
        return results.sortedByDescending { it.createdAt.seconds }
    }

    suspend fun getMediaByType(type: String): List<VaultMedia> {
        val results = mediaCollection
            .whereEqualTo("type", type)
            .get()
            .await()
            .toObjects(VaultMedia::class.java)
        return results.sortedByDescending { it.createdAt.seconds }
    }

    suspend fun saveMedia(media: VaultMedia) {
        if (media.id.isEmpty()) {
            val docRef = mediaCollection.document()
            docRef.set(media.copy(id = docRef.id)).await()
        } else {
            mediaCollection.document(media.id).set(media).await()
        }
    }

    suspend fun deleteMedia(mediaId: String) {
        mediaCollection.document(mediaId).delete().await()
    }
}
