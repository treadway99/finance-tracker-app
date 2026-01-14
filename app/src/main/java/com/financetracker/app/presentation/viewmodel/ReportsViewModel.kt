package com.financetracker.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financetracker.app.domain.model.Transaction
import com.financetracker.app.domain.model.TransactionType
import com.financetracker.app.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

data class CategoryData(
    val category: String,
    val amount: Double,
    val percentage: Float,
    val color: Long
)

data class MonthlyData(
    val month: String,
    val income: Double,
    val expense: Double
)

data class ReportsData(
    val totalIncome: Double,
    val totalExpense: Double,
    val netBalance: Double,
    val categoryBreakdown: List<CategoryData>,
    val monthlyTrend: List<MonthlyData>,
    val topCategories: List<CategoryData>
)

sealed class ReportsUiState {
    object Loading : ReportsUiState()
    data class Success(val data: ReportsData) : ReportsUiState()
    data class Error(val message: String) : ReportsUiState()
}

@HiltViewModel
class ReportsViewModel @Inject constructor(
    private val repository: TransactionRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<ReportsUiState>(ReportsUiState.Loading)
    val uiState: StateFlow<ReportsUiState> = _uiState.asStateFlow()
    
    private val _currentUserId = MutableStateFlow("")
    
    private val categoryColors = mapOf(
        "Housing" to 0xFFE57373L,
        "Food & Dining" to 0xFFF06292L,
        "Shopping" to 0xFFBA68C8L,
        "Transportation" to 0xFF9575CDL,
        "Bills & Utilities" to 0xFF7986CBL,
        "Entertainment" to 0xFF64B5F6L,
        "Healthcare" to 0xFF4FC3F7L,
        "Education" to 0xFF4DD0E1L,
        "Salary" to 0xFF4DB6ACL,
        "Freelance" to 0xFF81C784L,
        "Investments" to 0xFFAED581L,
        "Other" to 0xFFDCE775L
    )
    
    fun setUserId(userId: String) {
        _currentUserId.value = userId
        loadReports()
    }
    
    private fun loadReports() {
        viewModelScope.launch {
            _currentUserId
                .filter { it.isNotEmpty() }
                .flatMapLatest { userId ->
                    repository.getAllTransactions(userId)
                }
                .catch { e ->
                    _uiState.value = ReportsUiState.Error(e.message ?: "Unknown error")
                }
                .collect { transactions ->
                    _uiState.value = ReportsUiState.Success(generateReportsData(transactions))
                }
        }
    }
    
    private fun generateReportsData(transactions: List<Transaction>): ReportsData {
        val calendar = Calendar.getInstance()
        val currentMonth = calendar.get(Calendar.MONTH)
        val currentYear = calendar.get(Calendar.YEAR)
        
        // Filter transactions for current month
        val currentMonthTransactions = transactions.filter { transaction ->
            val transactionCalendar = Calendar.getInstance().apply { time = transaction.date }
            transactionCalendar.get(Calendar.MONTH) == currentMonth &&
            transactionCalendar.get(Calendar.YEAR) == currentYear
        }
        
        // Calculate totals
        val totalIncome = currentMonthTransactions
            .filter { it.type == TransactionType.INCOME }
            .sumOf { it.amount }
        
        val totalExpense = currentMonthTransactions
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amount }
        
        val netBalance = totalIncome - totalExpense
        
        // Category breakdown (expenses only)
        val categoryMap = currentMonthTransactions
            .filter { it.type == TransactionType.EXPENSE }
            .groupBy { it.categoryId }
            .mapValues { (_, transactions) -> transactions.sumOf { it.amount } }
        
        val categoryBreakdown = categoryMap.entries
            .sortedByDescending { it.value }
            .mapIndexed { index, entry ->
                CategoryData(
                    category = entry.key,
                    amount = entry.value,
                    percentage = if (totalExpense > 0) (entry.value / totalExpense * 100).toFloat() else 0f,
                    color = categoryColors[entry.key] ?: getColorForIndex(index)
                )
            }
        
        // Monthly trend (last 6 months)
        val monthlyTrend = generateMonthlyTrend(transactions)
        
        // Top 5 categories
        val topCategories = categoryBreakdown.take(5)
        
        return ReportsData(
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            netBalance = netBalance,
            categoryBreakdown = categoryBreakdown,
            monthlyTrend = monthlyTrend,
            topCategories = topCategories
        )
    }
    
    private fun generateMonthlyTrend(transactions: List<Transaction>): List<MonthlyData> {
        val calendar = Calendar.getInstance()
        val monthFormat = SimpleDateFormat("MMM", Locale.getDefault())
        
        return (0..5).reversed().map { monthsAgo ->
            calendar.time = Date()
            calendar.add(Calendar.MONTH, -monthsAgo)
            val month = calendar.get(Calendar.MONTH)
            val year = calendar.get(Calendar.YEAR)
            
            val monthTransactions = transactions.filter { transaction ->
                val transactionCalendar = Calendar.getInstance().apply { time = transaction.date }
                transactionCalendar.get(Calendar.MONTH) == month &&
                transactionCalendar.get(Calendar.YEAR) == year
            }
            
            MonthlyData(
                month = monthFormat.format(calendar.time),
                income = monthTransactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
                expense = monthTransactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
            )
        }
    }
    
    private fun getColorForIndex(index: Int): Long {
        val colors = listOf(
            0xFFE57373L, 0xFFF06292L, 0xFFBA68C8L, 0xFF9575CDL,
            0xFF7986CBL, 0xFF64B5F6L, 0xFF4FC3F7L, 0xFF4DD0E1L,
            0xFF4DB6ACL, 0xFF81C784L, 0xFFAED581L, 0xFFDCE775L
        )
        return colors[index % colors.size]
    }
}
