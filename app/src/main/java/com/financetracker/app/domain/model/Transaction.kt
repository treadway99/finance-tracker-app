package com.financetracker.app.domain.model

import java.util.Date

data class Transaction(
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
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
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
