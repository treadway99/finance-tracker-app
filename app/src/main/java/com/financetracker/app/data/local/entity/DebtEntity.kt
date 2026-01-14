package com.financetracker.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "debts")
data class DebtEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val type: DebtType,
    val totalAmount: Double,
    val paidAmount: Double = 0.0,
    val interestRate: Double? = null,
    val personName: String,
    val dueDate: Date? = null,
    val notes: String? = null,
    val userId: String,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date(),
    val isSynced: Boolean = false
)

enum class DebtType {
    BORROWED, // You owe someone
    LENT      // Someone owes you
}
