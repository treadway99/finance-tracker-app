package com.financetracker.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey
    val id: String,
    val categoryId: String,
    val amount: Double,
    val period: BudgetPeriod,
    val startDate: Date,
    val endDate: Date,
    val alertThreshold: Double = 0.8, // 80% threshold for alerts
    val userId: String,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date(),
    val isSynced: Boolean = false
)

enum class BudgetPeriod {
    WEEKLY,
    MONTHLY,
    YEARLY
}
