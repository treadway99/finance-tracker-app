package com.financetracker.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "bill_reminders")
data class BillReminderEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val amount: Double,
    val dueDate: Date,
    val recurringInterval: RecurringInterval? = null,
    val categoryId: String,
    val notes: String? = null,
    val reminderDaysBefore: Int = 3,
    val isPaid: Boolean = false,
    val userId: String,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date(),
    val isSynced: Boolean = false
)
