package com.financetracker.app.data.local

import androidx.room.TypeConverter
import com.financetracker.app.data.local.entity.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.Date

class Converters {
    
    private val gson = Gson()
    
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }
    
    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
    
    @TypeConverter
    fun fromTransactionType(value: TransactionType): String {
        return value.name
    }
    
    @TypeConverter
    fun toTransactionType(value: String): TransactionType {
        return TransactionType.valueOf(value)
    }
    
    @TypeConverter
    fun fromRecurringInterval(value: RecurringInterval?): String? {
        return value?.name
    }
    
    @TypeConverter
    fun toRecurringInterval(value: String?): RecurringInterval? {
        return value?.let { RecurringInterval.valueOf(it) }
    }
    
    @TypeConverter
    fun fromCategoryType(value: CategoryType): String {
        return value.name
    }
    
    @TypeConverter
    fun toCategoryType(value: String): CategoryType {
        return CategoryType.valueOf(value)
    }
    
    @TypeConverter
    fun fromBudgetPeriod(value: BudgetPeriod): String {
        return value.name
    }
    
    @TypeConverter
    fun toBudgetPeriod(value: String): BudgetPeriod {
        return BudgetPeriod.valueOf(value)
    }
    
    @TypeConverter
    fun fromDebtType(value: DebtType): String {
        return value.name
    }
    
    @TypeConverter
    fun toDebtType(value: String): DebtType {
        return DebtType.valueOf(value)
    }
    
    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return gson.toJson(value)
    }
    
    @TypeConverter
    fun toStringList(value: String): List<String> {
        val listType = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, listType)
    }
}
