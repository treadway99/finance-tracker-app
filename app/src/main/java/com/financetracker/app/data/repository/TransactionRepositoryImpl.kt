package com.financetracker.app.data.repository

import com.financetracker.app.data.local.dao.TransactionDao
import com.financetracker.app.data.local.entity.TransactionEntity
import com.financetracker.app.domain.model.Transaction
import com.financetracker.app.domain.model.TransactionType
import com.financetracker.app.domain.repository.TransactionRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Date
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao,
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : TransactionRepository {
    
    override fun getAllTransactions(userId: String): Flow<List<Transaction>> {
        return transactionDao.getAllTransactions(userId).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override suspend fun getTransactionById(id: String): Transaction? {
        return transactionDao.getTransactionById(id)?.toDomain()
    }
    
    override fun getTransactionsByType(
        userId: String,
        type: TransactionType
    ): Flow<List<Transaction>> {
        val entityType = com.financetracker.app.data.local.entity.TransactionType.valueOf(type.name)
        return transactionDao.getTransactionsByType(userId, entityType).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override fun getTransactionsByCategory(
        userId: String,
        categoryId: String
    ): Flow<List<Transaction>> {
        return transactionDao.getTransactionsByCategory(userId, categoryId).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override fun getTransactionsByDateRange(
        userId: String,
        startDate: Date,
        endDate: Date
    ): Flow<List<Transaction>> {
        return transactionDao.getTransactionsByDateRange(userId, startDate, endDate)
            .map { entities -> entities.map { it.toDomain() } }
    }
    
    override fun getRecurringTransactions(userId: String): Flow<List<Transaction>> {
        return transactionDao.getRecurringTransactions(userId).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override suspend fun getTotalByType(
        userId: String,
        type: TransactionType,
        startDate: Date,
        endDate: Date
    ): Double {
        val entityType = com.financetracker.app.data.local.entity.TransactionType.valueOf(type.name)
        return transactionDao.getTotalByType(userId, entityType, startDate, endDate) ?: 0.0
    }
    
    override suspend fun insertTransaction(transaction: Transaction) {
        val entity = transaction.toEntity(auth.currentUser?.uid ?: "")
        transactionDao.insertTransaction(entity)
        
        // Sync to Firestore if user is logged in
        auth.currentUser?.let { user ->
            firestore.collection("users")
                .document(user.uid)
                .collection("transactions")
                .document(entity.id)
                .set(entity.toMap())
                .await()
            
            transactionDao.markAsSynced(listOf(entity.id))
        }
    }
    
    override suspend fun updateTransaction(transaction: Transaction) {
        val entity = transaction.toEntity(auth.currentUser?.uid ?: "")
            .copy(updatedAt = Date(), isSynced = false)
        transactionDao.updateTransaction(entity)
        
        // Sync to Firestore
        auth.currentUser?.let { user ->
            firestore.collection("users")
                .document(user.uid)
                .collection("transactions")
                .document(entity.id)
                .set(entity.toMap())
                .await()
            
            transactionDao.markAsSynced(listOf(entity.id))
        }
    }
    
    override suspend fun deleteTransaction(transaction: Transaction) {
        val entity = transaction.toEntity(auth.currentUser?.uid ?: "")
        transactionDao.deleteTransaction(entity)
        
        // Delete from Firestore
        auth.currentUser?.let { user ->
            firestore.collection("users")
                .document(user.uid)
                .collection("transactions")
                .document(entity.id)
                .delete()
                .await()
        }
    }
    
    override suspend fun syncTransactions(userId: String) {
        try {
            // Upload unsynced transactions
            val unsyncedTransactions = transactionDao.getUnsyncedTransactions(userId)
            unsyncedTransactions.forEach { transaction ->
                firestore.collection("users")
                    .document(userId)
                    .collection("transactions")
                    .document(transaction.id)
                    .set(transaction.toMap())
                    .await()
            }
            
            if (unsyncedTransactions.isNotEmpty()) {
                transactionDao.markAsSynced(unsyncedTransactions.map { it.id })
            }
            
            // Download transactions from Firestore
            val snapshot = firestore.collection("users")
                .document(userId)
                .collection("transactions")
                .get()
                .await()
            
            val remoteTransactions = snapshot.documents.mapNotNull { doc ->
                doc.toObject(TransactionEntity::class.java)
            }
            
            if (remoteTransactions.isNotEmpty()) {
                transactionDao.insertTransactions(remoteTransactions)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    private fun TransactionEntity.toDomain(): Transaction {
        return Transaction(
            id = id,
            type = TransactionType.valueOf(type.name),
            amount = amount,
            categoryId = categoryId,
            date = date,
            notes = notes,
            paymentMethod = paymentMethod,
            tags = tags,
            isRecurring = isRecurring,
            recurringInterval = recurringInterval?.let { 
                com.financetracker.app.domain.model.RecurringInterval.valueOf(it.name)
            },
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }
    
    private fun Transaction.toEntity(userId: String): TransactionEntity {
        return TransactionEntity(
            id = id,
            type = com.financetracker.app.data.local.entity.TransactionType.valueOf(type.name),
            amount = amount,
            categoryId = categoryId,
            date = date,
            notes = notes,
            paymentMethod = paymentMethod,
            tags = tags,
            isRecurring = isRecurring,
            recurringInterval = recurringInterval?.let {
                com.financetracker.app.data.local.entity.RecurringInterval.valueOf(it.name)
            },
            userId = userId,
            createdAt = createdAt,
            updatedAt = updatedAt,
            isSynced = false
        )
    }
    
    private fun TransactionEntity.toMap(): Map<String, Any?> {
        return hashMapOf(
            "id" to id,
            "type" to type.name,
            "amount" to amount,
            "categoryId" to categoryId,
            "date" to date.time,
            "notes" to notes,
            "paymentMethod" to paymentMethod,
            "tags" to tags,
            "isRecurring" to isRecurring,
            "recurringInterval" to recurringInterval?.name,
            "userId" to userId,
            "createdAt" to createdAt.time,
            "updatedAt" to updatedAt.time
        )
    }
}
