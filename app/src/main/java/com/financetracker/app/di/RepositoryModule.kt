package com.financetracker.app.di

import com.financetracker.app.data.repository.BudgetRepositoryImpl
import com.financetracker.app.data.repository.CategoryRepositoryImpl
import com.financetracker.app.data.repository.TransactionRepositoryImpl
import com.financetracker.app.domain.repository.BudgetRepository
import com.financetracker.app.domain.repository.CategoryRepository
import com.financetracker.app.domain.repository.TransactionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    
    @Binds
    @Singleton
    abstract fun bindTransactionRepository(
        impl: TransactionRepositoryImpl
    ): TransactionRepository
    
    @Binds
    @Singleton
    abstract fun bindCategoryRepository(
        impl: CategoryRepositoryImpl
    ): CategoryRepository
    
    @Binds
    @Singleton
    abstract fun bindBudgetRepository(
        impl: BudgetRepositoryImpl
    ): BudgetRepository
}
