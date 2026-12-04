package com.smartlife.app.data.repository

import com.google.firebase.firestore.Query
import com.smartlife.app.data.firebase.FirebaseManager
import com.smartlife.app.data.model.Contact
import kotlinx.coroutines.tasks.await

class ContactRepository {
    private val uid get() = FirebaseManager.currentUid ?: throw Exception("User not logged in")
    private val contactsCol get() = FirebaseManager.firestore.collection("users").document(uid).collection("contacts")

    suspend fun getContacts(): List<Contact> {
        val results = contactsCol
            .orderBy("name", Query.Direction.ASCENDING)
            .get()
            .await()
            .toObjects(Contact::class.java)
        return results
    }

    suspend fun addContact(contact: Contact): String {
        val docRef = contactsCol.document()
        val newContact = contact.copy(id = docRef.id)
        docRef.set(newContact).await()
        return docRef.id
    }

    suspend fun updateContact(contact: Contact) {
        contactsCol.document(contact.id).set(contact).await()
    }

    suspend fun deleteContact(contactId: String) {
        contactsCol.document(contactId).delete().await()
    }
}
