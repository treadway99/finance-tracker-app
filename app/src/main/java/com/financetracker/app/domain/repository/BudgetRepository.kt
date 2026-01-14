package com.financetracker.app.domain.repository

import com.financetracker.app.domain.model.Budget
import kotlinx.coroutines.flow.Flow
import java.util.Date

interface BudgetRepository {
    
    fun getAllBudgets(userId: String): Flow<List<Budget>>
    
    suspend fun getBudgetById(id: String): Budget?
    
    suspend fun getBudgetByCategoryAndDate(
        userId: String,
        categoryId: String,
        date: Date
    ): Budget?
    
    fun getActiveBudgets(userId: String, date: Date): Flow<List<Budget>>
    
    suspend fun insertBudget(budget: Budget)
    
    suspend fun updateBudget(budget: Budget)
    
    suspend fun deleteBudget(budget: Budget)
    
    suspend fun syncBudgets(userId: String)
}
