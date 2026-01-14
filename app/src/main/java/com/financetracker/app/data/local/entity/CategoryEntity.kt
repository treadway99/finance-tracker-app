package com.financetracker.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val icon: String,
    val color: String,
    val type: CategoryType,
    val isDefault: Boolean = false,
    val userId: String,
    val createdAt: Date = Date(),
    val isSynced: Boolean = false
)

enum class CategoryType {
    INCOME,
    EXPENSE,
    BOTH
}
