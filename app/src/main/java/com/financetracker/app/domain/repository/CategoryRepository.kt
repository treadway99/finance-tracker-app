package com.financetracker.app.domain.repository

import com.financetracker.app.domain.model.Category
import com.financetracker.app.domain.model.CategoryType
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    
    fun getAllCategories(userId: String): Flow<List<Category>>
    
    suspend fun getCategoryById(id: String): Category?
    
    fun getCategoriesByType(userId: String, types: List<CategoryType>): Flow<List<Category>>
    
    suspend fun insertCategory(category: Category)
    
    suspend fun updateCategory(category: Category)
    
    suspend fun deleteCategory(category: Category)
    
    suspend fun initializeDefaultCategories(userId: String)
    
    suspend fun syncCategories(userId: String)
}
