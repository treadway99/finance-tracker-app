package com.financetracker.app.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.financetracker.app.domain.repository.BudgetRepository
import com.financetracker.app.domain.repository.TransactionRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val transactionRepository: TransactionRepository,
    private val budgetRepository: BudgetRepository,
    private val auth: FirebaseAuth
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val userId = auth.currentUser?.uid
            
            if (userId != null) {
                // Sync transactions
                transactionRepository.syncTransactions(userId)
                
                // Sync budgets
                budgetRepository.syncBudgets(userId)
                
                Result.success()
            } else {
                // User not logged in, skip sync
                Result.success()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }
}
