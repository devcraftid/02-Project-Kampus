package com.smartlife.app.ui.finance

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartlife.app.data.model.Transaction
import com.smartlife.app.data.repository.FinanceRepository
import kotlinx.coroutines.launch
import java.util.Calendar

class FinanceViewModel : ViewModel() {
    private val repository = FinanceRepository()

    private val _transactions = MutableLiveData<List<Transaction>>()
    val transactions: LiveData<List<Transaction>> = _transactions

    private val _balance = MutableLiveData<Double>()
    val balance: LiveData<Double> = _balance

    private val _monthlyIncome = MutableLiveData<Double>()
    val monthlyIncome: LiveData<Double> = _monthlyIncome

    private val _monthlyExpense = MutableLiveData<Double>()
    val monthlyExpense: LiveData<Double> = _monthlyExpense

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val cal = Calendar.getInstance()
                val year = cal.get(Calendar.YEAR); val month = cal.get(Calendar.MONTH) + 1
                _transactions.value = repository.getMonthlyTransactions(year, month)
                _balance.value = repository.getTotalBalance()
                _monthlyIncome.value = repository.getMonthlyIncome(year, month)
                _monthlyExpense.value = repository.getMonthlyExpense(year, month)
            } catch (e: Exception) { } finally { _isLoading.value = false }
        }
    }

    fun addTransaction(transaction: Transaction) {
        viewModelScope.launch { try { repository.addTransaction(transaction); loadData() } catch (_: Exception) {} }
    }

    fun updateTransaction(transaction: Transaction) {
        viewModelScope.launch { try { repository.updateTransaction(transaction); loadData() } catch (_: Exception) {} }
    }

    fun deleteTransaction(id: String) {
        viewModelScope.launch { try { repository.deleteTransaction(id); loadData() } catch (_: Exception) {} }
    }
}
