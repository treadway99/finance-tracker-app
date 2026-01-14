package com.financetracker.app.data.repository

import com.financetracker.app.data.local.dao.BudgetDao
import com.financetracker.app.data.local.dao.TransactionDao
import com.financetracker.app.data.local.entity.BudgetEntity
import com.financetracker.app.domain.model.Budget
import com.financetracker.app.domain.model.TransactionType
import com.financetracker.app.domain.repository.BudgetRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BudgetRepositoryImpl @Inject constructor(
    private val budgetDao: BudgetDao,
    private val transactionDao: TransactionDao,
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : BudgetRepository {
    
    override fun getAllBudgets(userId: String): Flow<List<Budget>> {
        return budgetDao.getAllBudgets(userId).map { entities ->
            entities.map { entity -> 
                val spent = calculateSpentAmount(userId, entity.categoryId, entity.startDate, entity.endDate)
                entity.toDomain().copy(spent = spent)
            }
        }
    }
    
    override suspend fun getBudgetById(id: String): Budget? {
        val entity = budgetDao.getBudgetById(id) ?: return null
        val userId = auth.currentUser?.uid ?: return null
        val spent = calculateSpentAmount(userId, entity.categoryId, entity.startDate, entity.endDate)
        return entity.toDomain().copy(spent = spent)
    }
    
    override suspend fun getBudgetByCategoryAndDate(
        userId: String,
        categoryId: String,
        date: Date
    ): Budget? {
        val entity = budgetDao.getBudgetByCategoryAndDate(userId, categoryId, date) ?: return null
        val spent = calculateSpentAmount(userId, entity.categoryId, entity.startDate, entity.endDate)
        return entity.toDomain().copy(spent = spent)
    }
    
    override fun getActiveBudgets(userId: String, date: Date): Flow<List<Budget>> {
        return budgetDao.getActiveBudgets(userId, date).map { entities ->
            entities.map { entity ->
                val spent = calculateSpentAmount(userId, entity.categoryId, entity.startDate, entity.endDate)
                entity.toDomain().copy(spent = spent)
            }
        }
    }
    
    override suspend fun insertBudget(budget: Budget) {
        val entity = budget.toEntity(auth.currentUser?.uid ?: "")
        budgetDao.insertBudget(entity)
        
        // Sync to Firestore if user is logged in
        auth.currentUser?.let { user ->
            firestore.collection("users")
                .document(user.uid)
                .collection("budgets")
                .document(entity.id)
                .set(entity.toMap())
                .await()
        }
    }
    
    override suspend fun updateBudget(budget: Budget) {
        val entity = budget.toEntity(auth.currentUser?.uid ?: "")
            .copy(updatedAt = Date(), isSynced = false)
        budgetDao.updateBudget(entity)
        
        // Sync to Firestore
        auth.currentUser?.let { user ->
            firestore.collection("users")
                .document(user.uid)
                .collection("budgets")
                .document(entity.id)
                .set(entity.toMap())
                .await()
        }
    }
    
    override suspend fun deleteBudget(budget: Budget) {
        val entity = budget.toEntity(auth.currentUser?.uid ?: "")
        budgetDao.deleteBudget(entity)
        
        // Delete from Firestore
        auth.currentUser?.let { user ->
            firestore.collection("users")
                .document(user.uid)
                .collection("budgets")
                .document(entity.id)
                .delete()
                .await()
        }
    }
    
    override suspend fun syncBudgets(userId: String) {
        try {
            // Get budgets from Firestore
            val snapshot = firestore.collection("users")
                .document(userId)
                .collection("budgets")
                .get()
                .await()
            
            val budgets = snapshot.documents.mapNotNull { doc ->
                doc.toObject(BudgetEntity::class.java)?.copy(isSynced = true)
            }
            
            budgetDao.insertBudgets(budgets)
            
            // Upload unsynced budgets
            val unsyncedBudgets = budgetDao.getUnsyncedBudgets(userId)
            unsyncedBudgets.forEach { budget ->
                firestore.collection("users")
                    .document(userId)
                    .collection("budgets")
                    .document(budget.id)
                    .set(budget.toMap())
                    .await()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    private suspend fun calculateSpentAmount(
        userId: String,
        categoryId: String,
        startDate: Date,
        endDate: Date
    ): Double {
        return try {
            transactionDao.getTotalByTypeAndCategory(
                userId = userId,
                type = com.financetracker.app.data.local.entity.TransactionType.EXPENSE,
                categoryId = categoryId,
                startDate = startDate,
                endDate = endDate
            ) ?: 0.0
        } catch (e: Exception) {
            0.0
        }
    }
    
    private fun BudgetEntity.toDomain(): Budget {
        return Budget(
            id = id,
            categoryId = categoryId,
            amount = amount,
            period = com.financetracker.app.domain.model.BudgetPeriod.valueOf(period.name),
            startDate = startDate,
            endDate = endDate,
            alertThreshold = alertThreshold,
            spent = 0.0 // This would need to be calculated from transactions
        )
    }
    
    private fun Budget.toEntity(userId: String): BudgetEntity {
        return BudgetEntity(
            id = id,
            categoryId = categoryId,
            amount = amount,
            period = com.financetracker.app.data.local.entity.BudgetPeriod.valueOf(period.name),
            startDate = startDate,
            endDate = endDate,
            alertThreshold = alertThreshold,
            userId = userId,
            createdAt = Date(),
            updatedAt = Date(),
            isSynced = false
        )
    }
    
    private fun BudgetEntity.toMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "categoryId" to categoryId,
            "amount" to amount,
            "period" to period.name,
            "startDate" to startDate,
            "endDate" to endDate,
            "alertThreshold" to alertThreshold,
            "userId" to userId,
            "createdAt" to createdAt,
            "updatedAt" to updatedAt
        )
    }
}
