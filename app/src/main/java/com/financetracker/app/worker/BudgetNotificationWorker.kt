package com.financetracker.app.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.financetracker.app.domain.repository.BudgetRepository
import com.financetracker.app.util.NotificationUtil
import com.google.firebase.auth.FirebaseAuth
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.util.*

@HiltWorker
class BudgetNotificationWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val budgetRepository: BudgetRepository,
    private val auth: FirebaseAuth
) : CoroutineWorker(context, workerParams) {

    private val notificationUtil = NotificationUtil(context)

    override suspend fun doWork(): Result {
        return try {
            val userId = auth.currentUser?.uid ?: return Result.success()
            
            // Get active budgets for current date
            val activeBudgets = budgetRepository
                .getActiveBudgets(userId, Date())
                .first()
            
            // Check each budget and send notification if threshold exceeded
            activeBudgets.forEach { budget ->
                val percentage = ((budget.spent / budget.amount) * 100).toInt()
                val threshold = (budget.alertThreshold * 100).toInt()
                
                // Send notification if spending is at or above threshold
                if (percentage >= threshold && percentage < 100) {
                    notificationUtil.showBudgetAlert(budget.categoryId, percentage)
                } else if (percentage >= 100) {
                    // Budget exceeded
                    notificationUtil.showBudgetAlert(budget.categoryId, percentage)
                }
            }
            
            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }
}
