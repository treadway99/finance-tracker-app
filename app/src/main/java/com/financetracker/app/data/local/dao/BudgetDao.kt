package com.financetracker.app.data.local.dao

import androidx.room.*
import com.financetracker.app.data.local.entity.BudgetEntity
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Dao
interface BudgetDao {
    
    @Query("SELECT * FROM budgets WHERE userId = :userId ORDER BY startDate DESC")
    fun getAllBudgets(userId: String): Flow<List<BudgetEntity>>
    
    @Query("SELECT * FROM budgets WHERE id = :id")
    suspend fun getBudgetById(id: String): BudgetEntity?
    
    @Query("SELECT * FROM budgets WHERE userId = :userId AND categoryId = :categoryId AND :date BETWEEN startDate AND endDate")
    suspend fun getBudgetByCategoryAndDate(
        userId: String,
        categoryId: String,
        date: Date
    ): BudgetEntity?
    
    @Query("SELECT * FROM budgets WHERE userId = :userId AND :date BETWEEN startDate AND endDate")
    fun getActiveBudgets(userId: String, date: Date): Flow<List<BudgetEntity>>
    
    @Query("SELECT * FROM budgets WHERE userId = :userId AND isSynced = 0")
    suspend fun getUnsyncedBudgets(userId: String): List<BudgetEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudget(budget: BudgetEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudgets(budgets: List<BudgetEntity>)
    
    @Update
    suspend fun updateBudget(budget: BudgetEntity)
    
    @Delete
    suspend fun deleteBudget(budget: BudgetEntity)
    
    @Query("DELETE FROM budgets WHERE userId = :userId")
    suspend fun deleteAllUserBudgets(userId: String)
    
    @Query("UPDATE budgets SET isSynced = 1 WHERE id IN (:ids)")
    suspend fun markAsSynced(ids: List<String>)
}
