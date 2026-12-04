package com.smartlife.app.data.repository

import com.google.firebase.firestore.Query
import com.smartlife.app.data.firebase.FirebaseManager
import com.smartlife.app.data.model.Note
import kotlinx.coroutines.tasks.await

class NotesRepository {

    private val uid get() = FirebaseManager.currentUid ?: throw Exception("User not logged in")
    private val collection get() = FirebaseManager.notesCollection(uid)

    suspend fun getAllNotes(): List<Note> {
        return collection
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .get()
            .await()
            .toObjects(Note::class.java)
    }

    suspend fun searchNotes(query: String): List<Note> {
        // Firestore doesn't support full-text search natively; filter client-side
        return getAllNotes().filter {
            it.title.contains(query, ignoreCase = true) ||
                it.content.contains(query, ignoreCase = true)
        }
    }

    suspend fun addNote(note: Note): String {
        val docRef = collection.document()
        val newNote = note.copy(id = docRef.id)
        docRef.set(newNote).await()
        return docRef.id
    }

    suspend fun updateNote(note: Note) {
        collection.document(note.id).set(note).await()
    }

    suspend fun deleteNote(noteId: String) {
        collection.document(noteId).delete().await()
    }
}
