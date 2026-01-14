package com.financetracker.app.data.local.dao

import androidx.room.*
import com.financetracker.app.data.local.entity.SavingsGoalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavingsGoalDao {
    
    @Query("SELECT * FROM savings_goals WHERE userId = :userId ORDER BY deadline ASC")
    fun getAllGoals(userId: String): Flow<List<SavingsGoalEntity>>
    
    @Query("SELECT * FROM savings_goals WHERE id = :id")
    suspend fun getGoalById(id: String): SavingsGoalEntity?
    
    @Query("SELECT * FROM savings_goals WHERE userId = :userId AND isSynced = 0")
    suspend fun getUnsyncedGoals(userId: String): List<SavingsGoalEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: SavingsGoalEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoals(goals: List<SavingsGoalEntity>)
    
    @Update
    suspend fun updateGoal(goal: SavingsGoalEntity)
    
    @Delete
    suspend fun deleteGoal(goal: SavingsGoalEntity)
    
    @Query("DELETE FROM savings_goals WHERE userId = :userId")
    suspend fun deleteAllUserGoals(userId: String)
    
    @Query("UPDATE savings_goals SET isSynced = 1 WHERE id IN (:ids)")
    suspend fun markAsSynced(ids: List<String>)
}
