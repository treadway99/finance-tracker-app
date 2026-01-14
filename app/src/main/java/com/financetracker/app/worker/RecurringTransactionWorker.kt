package com.financetracker.app.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.financetracker.app.domain.model.RecurringInterval
import com.financetracker.app.domain.model.Transaction
import com.financetracker.app.domain.repository.TransactionRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.util.*

@HiltWorker
class RecurringTransactionWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val transactionRepository: TransactionRepository,
    private val auth: FirebaseAuth
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val userId = auth.currentUser?.uid ?: return Result.failure()
            
            // Get all recurring transactions
            val recurringTransactions = transactionRepository
                .getRecurringTransactions(userId)
                .first()
            
            val today = Calendar.getInstance()
            
            recurringTransactions.forEach { transaction ->
                if (shouldCreateNewInstance(transaction, today)) {
                    createNewInstance(transaction)
                }
            }
            
            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }
    
    private fun shouldCreateNewInstance(transaction: Transaction, today: Calendar): Boolean {
        val lastDate = Calendar.getInstance().apply {
            time = transaction.date
        }
        
        val interval = transaction.recurringInterval ?: return false
        
        return when (interval) {
            RecurringInterval.DAILY -> {
                // Check if at least 1 day has passed
                today.get(Calendar.DAY_OF_YEAR) > lastDate.get(Calendar.DAY_OF_YEAR) ||
                today.get(Calendar.YEAR) > lastDate.get(Calendar.YEAR)
            }
            RecurringInterval.WEEKLY -> {
                // Check if at least 1 week has passed
                val daysSince = ((today.timeInMillis - lastDate.timeInMillis) / (1000 * 60 * 60 * 24)).toInt()
                daysSince >= 7
            }
            RecurringInterval.BIWEEKLY -> {
                // Check if at least 2 weeks have passed
                val daysSince = ((today.timeInMillis - lastDate.timeInMillis) / (1000 * 60 * 60 * 24)).toInt()
                daysSince >= 14
            }
            RecurringInterval.MONTHLY -> {
                // Check if we're in a new month
                val isNewMonth = today.get(Calendar.MONTH) > lastDate.get(Calendar.MONTH) ||
                               today.get(Calendar.YEAR) > lastDate.get(Calendar.YEAR)
                val isSameDayOrLater = today.get(Calendar.DAY_OF_MONTH) >= lastDate.get(Calendar.DAY_OF_MONTH)
                isNewMonth && isSameDayOrLater
            }
            RecurringInterval.YEARLY -> {
                // Check if we're in a new year
                val isNewYear = today.get(Calendar.YEAR) > lastDate.get(Calendar.YEAR)
                val isSameMonthOrLater = today.get(Calendar.MONTH) >= lastDate.get(Calendar.MONTH)
                val isSameDayOrLater = today.get(Calendar.DAY_OF_MONTH) >= lastDate.get(Calendar.DAY_OF_MONTH)
                isNewYear && isSameMonthOrLater && isSameDayOrLater
            }
        }
    }
    
    private suspend fun createNewInstance(originalTransaction: Transaction) {
        // Create a new transaction with today's date but keep the original as a template
        val newTransaction = originalTransaction.copy(
            id = UUID.randomUUID().toString(),
            date = Date(),
            createdAt = Date(),
            updatedAt = Date()
        )
        
        transactionRepository.insertTransaction(newTransaction)
    }
}
