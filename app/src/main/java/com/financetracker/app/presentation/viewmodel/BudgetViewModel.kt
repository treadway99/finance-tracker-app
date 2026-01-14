package com.financetracker.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financetracker.app.domain.model.Budget
import com.financetracker.app.domain.repository.BudgetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val repository: BudgetRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<BudgetUiState>(BudgetUiState.Loading)
    val uiState: StateFlow<BudgetUiState> = _uiState.asStateFlow()
    
    private val _currentUserId = MutableStateFlow("")
    
    init {
        loadBudgets()
    }
    
    fun setUserId(userId: String) {
        _currentUserId.value = userId
        syncBudgets(userId)
        loadBudgets()
    }
    
    private fun syncBudgets(userId: String) {
        viewModelScope.launch {
            try {
                repository.syncBudgets(userId)
            } catch (e: Exception) {
                // Silent fail - local data will still work
                e.printStackTrace()
            }
        }
    }
    
    private fun loadBudgets() {
        viewModelScope.launch {
            _currentUserId
                .filter { it.isNotEmpty() }
                .flatMapLatest { userId ->
                    repository.getAllBudgets(userId)
                }
                .catch { e ->
                    _uiState.value = BudgetUiState.Error(e.message ?: "Unknown error")
                }
                .collect { budgets ->
                    _uiState.value = BudgetUiState.Success(budgets)
                }
        }
    }
    
    fun addBudget(budget: Budget) {
        viewModelScope.launch {
            try {
                repository.insertBudget(budget)
            } catch (e: Exception) {
                _uiState.value = BudgetUiState.Error(e.message ?: "Failed to add budget")
            }
        }
    }
    
    fun updateBudget(budget: Budget) {
        viewModelScope.launch {
            try {
                repository.updateBudget(budget)
            } catch (e: Exception) {
                _uiState.value = BudgetUiState.Error(e.message ?: "Failed to update budget")
            }
        }
    }
    
    fun deleteBudget(budget: Budget) {
        viewModelScope.launch {
            try {
                repository.deleteBudget(budget)
            } catch (e: Exception) {
                _uiState.value = BudgetUiState.Error(e.message ?: "Failed to delete budget")
            }
        }
    }
}

sealed class BudgetUiState {
    object Loading : BudgetUiState()
    data class Success(val budgets: List<Budget>) : BudgetUiState()
    data class Error(val message: String) : BudgetUiState()
}
