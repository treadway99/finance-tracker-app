package com.financetracker.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financetracker.app.domain.model.Category
import com.financetracker.app.domain.model.CategoryType
import com.financetracker.app.domain.repository.CategoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoryViewModel @Inject constructor(
    private val repository: CategoryRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<CategoryUiState>(CategoryUiState.Loading)
    val uiState: StateFlow<CategoryUiState> = _uiState.asStateFlow()
    
    private val _currentUserId = MutableStateFlow("")
    
    fun setUserId(userId: String) {
        _currentUserId.value = userId
        loadCategories()
        initializeDefaults()
    }
    
    private fun loadCategories() {
        viewModelScope.launch {
            _currentUserId
                .filter { it.isNotEmpty() }
                .flatMapLatest { userId ->
                    repository.getAllCategories(userId)
                }
                .catch { e ->
                    _uiState.value = CategoryUiState.Error(e.message ?: "Unknown error")
                }
                .collect { categories ->
                    _uiState.value = CategoryUiState.Success(categories)
                }
        }
    }
    
    private fun initializeDefaults() {
        viewModelScope.launch {
            if (_currentUserId.value.isNotEmpty()) {
                repository.initializeDefaultCategories(_currentUserId.value)
            }
        }
    }
    
    fun addCategory(category: Category) {
        viewModelScope.launch {
            try {
                repository.insertCategory(category)
            } catch (e: Exception) {
                _uiState.value = CategoryUiState.Error(e.message ?: "Failed to add category")
            }
        }
    }
    
    fun updateCategory(category: Category) {
        viewModelScope.launch {
            try {
                repository.updateCategory(category)
            } catch (e: Exception) {
                _uiState.value = CategoryUiState.Error(e.message ?: "Failed to update category")
            }
        }
    }
    
    fun deleteCategory(category: Category) {
        viewModelScope.launch {
            try {
                repository.deleteCategory(category)
            } catch (e: Exception) {
                _uiState.value = CategoryUiState.Error(e.message ?: "Failed to delete category")
            }
        }
    }
}

sealed class CategoryUiState {
    object Loading : CategoryUiState()
    data class Success(val categories: List<Category>) : CategoryUiState()
    data class Error(val message: String) : CategoryUiState()
}
