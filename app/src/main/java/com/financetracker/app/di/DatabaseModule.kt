package com.financetracker.app.di

import android.content.Context
import androidx.room.Room
import com.financetracker.app.data.local.FinanceDatabase
import com.financetracker.app.data.local.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    @Provides
    @Singleton
    fun provideFinanceDatabase(
        @ApplicationContext context: Context
    ): FinanceDatabase {
        return Room.databaseBuilder(
            context,
            FinanceDatabase::class.java,
            FinanceDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }
    
    @Provides
    fun provideTransactionDao(database: FinanceDatabase): TransactionDao {
        return database.transactionDao()
    }
    
    @Provides
    fun provideCategoryDao(database: FinanceDatabase): CategoryDao {
        return database.categoryDao()
    }
    
    @Provides
    fun provideBudgetDao(database: FinanceDatabase): BudgetDao {
        return database.budgetDao()
    }
    
    @Provides
    fun provideDebtDao(database: FinanceDatabase): DebtDao {
        return database.debtDao()
    }
    
    @Provides
    fun provideSavingsGoalDao(database: FinanceDatabase): SavingsGoalDao {
        return database.savingsGoalDao()
    }
    
    @Provides
    fun provideBillReminderDao(database: FinanceDatabase): BillReminderDao {
        return database.billReminderDao()
    }
    
    @Provides
    fun provideUserDao(database: FinanceDatabase): UserDao {
        return database.userDao()
    }
}
