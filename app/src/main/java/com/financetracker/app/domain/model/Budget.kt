package com.financetracker.app.domain.model

import java.util.Date

data class Budget(
    val id: String,
    val categoryId: String,
    val amount: Double,
    val period: BudgetPeriod,
    val startDate: Date,
    val endDate: Date,
    val alertThreshold: Double = 0.8,
    val spent: Double = 0.0
)

enum class BudgetPeriod {
    WEEKLY,
    MONTHLY,
    YEARLY
}
