package com.smartlife.app.data.repository

import com.google.firebase.firestore.Query
import com.smartlife.app.data.firebase.FirebaseManager
import com.smartlife.app.data.model.Transaction
import kotlinx.coroutines.tasks.await
import java.util.Calendar

class FinanceRepository {

    private val uid get() = FirebaseManager.currentUid ?: throw Exception("User not logged in")
    private val collection get() = FirebaseManager.transactionsCollection(uid)

    suspend fun getAllTransactions(): List<Transaction> {
        return collection
            .orderBy("date", Query.Direction.DESCENDING)
            .get()
            .await()
            .toObjects(Transaction::class.java)
    }

    suspend fun getMonthlyTransactions(year: Int, month: Int): List<Transaction> {
        val cal = Calendar.getInstance()
        cal.set(year, month - 1, 1, 0, 0, 0)
        val startOfMonth = com.google.firebase.Timestamp(cal.time)

        cal.set(year, month - 1, cal.getActualMaximum(Calendar.DAY_OF_MONTH), 23, 59, 59)
        val endOfMonth = com.google.firebase.Timestamp(cal.time)

        return collection
            .whereGreaterThanOrEqualTo("date", startOfMonth)
            .whereLessThanOrEqualTo("date", endOfMonth)
            .orderBy("date", Query.Direction.DESCENDING)
            .get()
            .await()
            .toObjects(Transaction::class.java)
    }

    suspend fun getTotalBalance(): Double {
        val all = getAllTransactions()
        return all.sumOf { if (it.type == "Pemasukan") it.amount else -it.amount }
    }

    suspend fun getMonthlyIncome(year: Int, month: Int): Double {
        return getMonthlyTransactions(year, month)
            .filter { it.type == "Pemasukan" }
            .sumOf { it.amount }
    }

    suspend fun getMonthlyExpense(year: Int, month: Int): Double {
        return getMonthlyTransactions(year, month)
            .filter { it.type == "Pengeluaran" }
            .sumOf { it.amount }
    }

    suspend fun addTransaction(transaction: Transaction): String {
        val docRef = collection.document()
        val newTransaction = transaction.copy(id = docRef.id)
        docRef.set(newTransaction).await()
        return docRef.id
    }

    suspend fun updateTransaction(transaction: Transaction) {
        collection.document(transaction.id).set(transaction).await()
    }

    suspend fun deleteTransaction(transactionId: String) {
        collection.document(transactionId).delete().await()
    }
}
