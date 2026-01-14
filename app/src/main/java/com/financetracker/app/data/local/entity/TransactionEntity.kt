package com.financetracker.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey
    val id: String,
    val type: TransactionType,
    val amount: Double,
    val categoryId: String,
    val date: Date,
    val notes: String? = null,
    val paymentMethod: String,
    val tags: List<String> = emptyList(),
    val isRecurring: Boolean = false,
    val recurringInterval: RecurringInterval? = null,
    val userId: String,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date(),
    val isSynced: Boolean = false
)

enum class TransactionType {
    INCOME,
    EXPENSE
}

enum class RecurringInterval {
    DAILY,
    WEEKLY,
    BIWEEKLY,
    MONTHLY,
    YEARLY
}
