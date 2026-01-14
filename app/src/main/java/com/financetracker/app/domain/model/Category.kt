package com.financetracker.app.domain.model

import java.util.Date

data class Category(
    val id: String,
    val name: String,
    val icon: String,
    val color: String,
    val type: CategoryType,
    val isDefault: Boolean = false
)

enum class CategoryType {
    INCOME,
    EXPENSE,
    BOTH
}
