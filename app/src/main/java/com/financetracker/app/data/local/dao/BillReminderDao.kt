package com.financetracker.app.data.local.dao

import androidx.room.*
import com.financetracker.app.data.local.entity.BillReminderEntity
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Dao
interface BillReminderDao {
    
    @Query("SELECT * FROM bill_reminders WHERE userId = :userId ORDER BY dueDate ASC")
    fun getAllReminders(userId: String): Flow<List<BillReminderEntity>>
    
    @Query("SELECT * FROM bill_reminders WHERE id = :id")
    suspend fun getReminderById(id: String): BillReminderEntity?
    
    @Query("SELECT * FROM bill_reminders WHERE userId = :userId AND isPaid = 0 AND dueDate >= :today ORDER BY dueDate ASC")
    fun getUpcomingReminders(userId: String, today: Date): Flow<List<BillReminderEntity>>
    
    @Query("SELECT * FROM bill_reminders WHERE userId = :userId AND isSynced = 0")
    suspend fun getUnsyncedReminders(userId: String): List<BillReminderEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: BillReminderEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminders(reminders: List<BillReminderEntity>)
    
    @Update
    suspend fun updateReminder(reminder: BillReminderEntity)
    
    @Delete
    suspend fun deleteReminder(reminder: BillReminderEntity)
    
    @Query("DELETE FROM bill_reminders WHERE userId = :userId")
    suspend fun deleteAllUserReminders(userId: String)
    
    @Query("UPDATE bill_reminders SET isSynced = 1 WHERE id IN (:ids)")
    suspend fun markAsSynced(ids: List<String>)
}
