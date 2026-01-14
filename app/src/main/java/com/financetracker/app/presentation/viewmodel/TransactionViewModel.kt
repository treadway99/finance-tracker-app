package com.financetracker.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financetracker.app.domain.model.Transaction
import com.financetracker.app.domain.model.TransactionType
import com.financetracker.app.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val repository: TransactionRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<TransactionUiState>(TransactionUiState.Loading)
    val uiState: StateFlow<TransactionUiState> = _uiState.asStateFlow()
    
    private val _currentUserId = MutableStateFlow("")
    
    init {
        loadTransactions()
    }
    
    fun setUserId(userId: String) {
        _currentUserId.value = userId
        syncTransactions(userId)
        loadTransactions()
    }
    
    private fun syncTransactions(userId: String) {
        viewModelScope.launch {
            try {
                repository.syncTransactions(userId)
            } catch (e: Exception) {
                // Silent fail - local data will still work
                e.printStackTrace()
            }
        }
    }
    
    private fun loadTransactions() {
        viewModelScope.launch {
            _currentUserId
                .filter { it.isNotEmpty() }
                .flatMapLatest { userId ->
                    repository.getAllTransactions(userId)
                }
                .catch { e ->
                    _uiState.value = TransactionUiState.Error(e.message ?: "Unknown error")
                }
                .collect { transactions ->
                    _uiState.value = TransactionUiState.Success(transactions)
                }
        }
    }
    
    fun addTransaction(transaction: Transaction) {
        viewModelScope.launch {
            try {
                repository.insertTransaction(transaction)
            } catch (e: Exception) {
                _uiState.value = TransactionUiState.Error(e.message ?: "Failed to add transaction")
            }
        }
    }
    
    fun updateTransaction(transaction: Transaction) {
        viewModelScope.launch {
            try {
                repository.updateTransaction(transaction)
            } catch (e: Exception) {
                _uiState.value = TransactionUiState.Error(e.message ?: "Failed to update transaction")
            }
        }
    }
    
    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            try {
                repository.deleteTransaction(transaction)
            } catch (e: Exception) {
                _uiState.value = TransactionUiState.Error(e.message ?: "Failed to delete transaction")
            }
        }
    }
    
    suspend fun getMonthlyTotal(type: TransactionType): Double {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        val startDate = calendar.time
        
        calendar.add(Calendar.MONTH, 1)
        val endDate = calendar.time
        
        return repository.getTotalByType(_currentUserId.value, type, startDate, endDate)
    }
}

sealed class TransactionUiState {
    object Loading : TransactionUiState()
    data class Success(val transactions: List<Transaction>) : TransactionUiState()
    data class Error(val message: String) : TransactionUiState()
}
