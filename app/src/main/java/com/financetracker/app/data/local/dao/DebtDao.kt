package com.financetracker.app.data.local.dao

import androidx.room.*
import com.financetracker.app.data.local.entity.DebtEntity
import com.financetracker.app.data.local.entity.DebtType
import kotlinx.coroutines.flow.Flow

@Dao
interface DebtDao {
    
    @Query("SELECT * FROM debts WHERE userId = :userId ORDER BY dueDate ASC")
    fun getAllDebts(userId: String): Flow<List<DebtEntity>>
    
    @Query("SELECT * FROM debts WHERE id = :id")
    suspend fun getDebtById(id: String): DebtEntity?
    
    @Query("SELECT * FROM debts WHERE userId = :userId AND type = :type ORDER BY dueDate ASC")
    fun getDebtsByType(userId: String, type: DebtType): Flow<List<DebtEntity>>
    
    @Query("SELECT * FROM debts WHERE userId = :userId AND isSynced = 0")
    suspend fun getUnsyncedDebts(userId: String): List<DebtEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDebt(debt: DebtEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDebts(debts: List<DebtEntity>)
    
    @Update
    suspend fun updateDebt(debt: DebtEntity)
    
    @Delete
    suspend fun deleteDebt(debt: DebtEntity)
    
    @Query("DELETE FROM debts WHERE userId = :userId")
    suspend fun deleteAllUserDebts(userId: String)
    
    @Query("UPDATE debts SET isSynced = 1 WHERE id IN (:ids)")
    suspend fun markAsSynced(ids: List<String>)
}
