package com.financetracker.app.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.work.*
import com.financetracker.app.presentation.navigation.AppNavigation
import com.financetracker.app.presentation.theme.FinanceTrackerTheme
import com.financetracker.app.presentation.viewmodel.SettingsViewModel
import com.financetracker.app.worker.RecurringTransactionWorker
import com.financetracker.app.worker.SyncWorker
import com.financetracker.app.worker.BudgetNotificationWorker
import dagger.hilt.android.AndroidEntryPoint
import java.util.concurrent.TimeUnit

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    private val settingsViewModel: SettingsViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Schedule recurring transaction worker
        scheduleRecurringTransactionWorker()
        
        // Schedule cloud sync worker
        scheduleSyncWorker()
        
        // Schedule budget notification worker
        scheduleBudgetNotificationWorker()
        
        setContent {
            val theme by settingsViewModel.theme.collectAsState()
            val isSystemInDarkTheme = isSystemInDarkTheme()
            
            val darkTheme = when (theme) {
                "Dark" -> true
                "Light" -> false
                else -> isSystemInDarkTheme // "System" or default
            }
            
            FinanceTrackerTheme(darkTheme = darkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
    
    private fun scheduleRecurringTransactionWorker() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .build()
        
        val recurringWork = PeriodicWorkRequestBuilder<RecurringTransactionWorker>(
            1, TimeUnit.DAYS,
            15, TimeUnit.MINUTES // Flex interval
        )
            .setConstraints(constraints)
            .build()
        
        WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
            "RecurringTransactionWorker",
            ExistingPeriodicWorkPolicy.KEEP,
            recurringWork
        )
    }
    
    private fun scheduleSyncWorker() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED) // Requires internet
            .build()
        
        val syncWork = PeriodicWorkRequestBuilder<SyncWorker>(
            6, TimeUnit.HOURS, // Sync every 6 hours
            1, TimeUnit.HOURS   // Flex interval
        )
            .setConstraints(constraints)
            .build()
        
        WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
            "CloudSyncWorker",
            ExistingPeriodicWorkPolicy.KEEP,
            syncWork
        )
    }
    
    private fun scheduleBudgetNotificationWorker() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .build()
        
        // Check budgets every 4 hours
        val budgetCheckWork = PeriodicWorkRequestBuilder<BudgetNotificationWorker>(
            4, TimeUnit.HOURS,
            30, TimeUnit.MINUTES
        )
            .setConstraints(constraints)
            .build()
        
        WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
            "BudgetNotificationWorker",
            ExistingPeriodicWorkPolicy.KEEP,
            budgetCheckWork
        )
    }
}
