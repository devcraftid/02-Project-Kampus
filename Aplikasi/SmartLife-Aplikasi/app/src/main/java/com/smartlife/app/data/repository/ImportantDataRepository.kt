package com.smartlife.app.data.repository

import com.smartlife.app.data.firebase.FirebaseManager
import com.smartlife.app.data.model.ImportantDocument
import com.google.firebase.Timestamp
import kotlinx.coroutines.tasks.await

class ImportantDataRepository {

    private val uid get() = FirebaseManager.currentUid ?: throw Exception("User not logged in")
    private val collection get() = FirebaseManager.importantDataCollection(uid)

    suspend fun getAllDocuments(): List<ImportantDocument> {
        return collection
            .orderBy("updatedAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .get()
            .await()
            .toObjects(ImportantDocument::class.java)
    }

    suspend fun saveDocument(document: ImportantDocument) {
        val docWithTimestamp = document.copy(updatedAt = Timestamp.now())
        if (document.id.isEmpty()) {
            // New document
            val docRef = collection.document()
            docRef.set(docWithTimestamp.copy(id = docRef.id)).await()
        } else {
            // Update existing
            collection.document(document.id).set(docWithTimestamp).await()
        }
    }

    suspend fun deleteDocument(documentId: String) {
        collection.document(documentId).delete().await()
    }
}
