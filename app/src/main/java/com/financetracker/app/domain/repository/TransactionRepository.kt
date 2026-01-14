package com.financetracker.app.domain.repository

import com.financetracker.app.data.local.entity.TransactionEntity
import com.financetracker.app.domain.model.Transaction
import com.financetracker.app.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow
import java.util.Date

interface TransactionRepository {
    
    fun getAllTransactions(userId: String): Flow<List<Transaction>>
    
    suspend fun getTransactionById(id: String): Transaction?
    
    fun getTransactionsByType(userId: String, type: TransactionType): Flow<List<Transaction>>
    
    fun getTransactionsByCategory(userId: String, categoryId: String): Flow<List<Transaction>>
    
    fun getTransactionsByDateRange(
        userId: String,
        startDate: Date,
        endDate: Date
    ): Flow<List<Transaction>>
    
    fun getRecurringTransactions(userId: String): Flow<List<Transaction>>
    
    suspend fun getTotalByType(
        userId: String,
        type: TransactionType,
        startDate: Date,
        endDate: Date
    ): Double
    
    suspend fun insertTransaction(transaction: Transaction)
    
    suspend fun updateTransaction(transaction: Transaction)
    
    suspend fun deleteTransaction(transaction: Transaction)
    
    suspend fun syncTransactions(userId: String)
}
