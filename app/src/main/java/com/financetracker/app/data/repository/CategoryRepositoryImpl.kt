package com.financetracker.app.data.repository

import com.financetracker.app.data.local.dao.CategoryDao
import com.financetracker.app.data.local.entity.CategoryEntity
import com.financetracker.app.domain.model.Category
import com.financetracker.app.domain.model.CategoryType
import com.financetracker.app.domain.repository.CategoryRepository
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
class CategoryRepositoryImpl @Inject constructor(
    private val categoryDao: CategoryDao,
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : CategoryRepository {
    
    override fun getAllCategories(userId: String): Flow<List<Category>> {
        return categoryDao.getAllCategories(userId).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override suspend fun getCategoryById(id: String): Category? {
        return categoryDao.getCategoryById(id)?.toDomain()
    }
    
    override fun getCategoriesByType(
        userId: String,
        types: List<CategoryType>
    ): Flow<List<Category>> {
        val entityTypes = types.map {
            com.financetracker.app.data.local.entity.CategoryType.valueOf(it.name)
        }
        return categoryDao.getCategoriesByType(userId, entityTypes).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override suspend fun insertCategory(category: Category) {
        val entity = category.toEntity(auth.currentUser?.uid ?: "")
        categoryDao.insertCategory(entity)
        
        if (!category.isDefault) {
            auth.currentUser?.let { user ->
                firestore.collection("users")
                    .document(user.uid)
                    .collection("categories")
                    .document(entity.id)
                    .set(entity.toMap())
                    .await()
                
                categoryDao.markAsSynced(listOf(entity.id))
            }
        }
    }
    
    override suspend fun updateCategory(category: Category) {
        val entity = category.toEntity(auth.currentUser?.uid ?: "")
            .copy(isSynced = false)
        categoryDao.updateCategory(entity)
        
        if (!category.isDefault) {
            auth.currentUser?.let { user ->
                firestore.collection("users")
                    .document(user.uid)
                    .collection("categories")
                    .document(entity.id)
                    .set(entity.toMap())
                    .await()
                
                categoryDao.markAsSynced(listOf(entity.id))
            }
        }
    }
    
    override suspend fun deleteCategory(category: Category) {
        val entity = category.toEntity(auth.currentUser?.uid ?: "")
        categoryDao.deleteCategory(entity)
        
        if (!category.isDefault) {
            auth.currentUser?.let { user ->
                firestore.collection("users")
                    .document(user.uid)
                    .collection("categories")
                    .document(entity.id)
                    .delete()
                    .await()
            }
        }
    }
    
    override suspend fun initializeDefaultCategories(userId: String) {
        val defaultCategories = getDefaultCategories(userId)
        categoryDao.insertCategories(defaultCategories)
    }
    
    override suspend fun syncCategories(userId: String) {
        try {
            val unsyncedCategories = categoryDao.getUnsyncedCategories(userId)
            unsyncedCategories.forEach { category ->
                if (!category.isDefault) {
                    firestore.collection("users")
                        .document(userId)
                        .collection("categories")
                        .document(category.id)
                        .set(category.toMap())
                        .await()
                }
            }
            
            if (unsyncedCategories.isNotEmpty()) {
                categoryDao.markAsSynced(unsyncedCategories.map { it.id })
            }
            
            val snapshot = firestore.collection("users")
                .document(userId)
                .collection("categories")
                .get()
                .await()
            
            val remoteCategories = snapshot.documents.mapNotNull { doc ->
                doc.toObject(CategoryEntity::class.java)
            }
            
            if (remoteCategories.isNotEmpty()) {
                categoryDao.insertCategories(remoteCategories)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    private fun getDefaultCategories(userId: String): List<CategoryEntity> {
        return listOf(
            // Expense categories
            CategoryEntity(
                id = UUID.randomUUID().toString(),
                name = "Food & Dining",
                icon = "restaurant",
                color = "#FF6B6B",
                type = com.financetracker.app.data.local.entity.CategoryType.EXPENSE,
                isDefault = true,
                userId = userId
            ),
            CategoryEntity(
                id = UUID.randomUUID().toString(),
                name = "Transportation",
                icon = "directions_car",
                color = "#4ECDC4",
                type = com.financetracker.app.data.local.entity.CategoryType.EXPENSE,
                isDefault = true,
                userId = userId
            ),
            CategoryEntity(
                id = UUID.randomUUID().toString(),
                name = "Shopping",
                icon = "shopping_cart",
                color = "#FFE66D",
                type = com.financetracker.app.data.local.entity.CategoryType.EXPENSE,
                isDefault = true,
                userId = userId
            ),
            CategoryEntity(
                id = UUID.randomUUID().toString(),
                name = "Entertainment",
                icon = "movie",
                color = "#A8E6CF",
                type = com.financetracker.app.data.local.entity.CategoryType.EXPENSE,
                isDefault = true,
                userId = userId
            ),
            CategoryEntity(
                id = UUID.randomUUID().toString(),
                name = "Bills & Utilities",
                icon = "receipt",
                color = "#FF8B94",
                type = com.financetracker.app.data.local.entity.CategoryType.EXPENSE,
                isDefault = true,
                userId = userId
            ),
            CategoryEntity(
                id = UUID.randomUUID().toString(),
                name = "Health & Fitness",
                icon = "fitness_center",
                color = "#FFD3B6",
                type = com.financetracker.app.data.local.entity.CategoryType.EXPENSE,
                isDefault = true,
                userId = userId
            ),
            // Income categories
            CategoryEntity(
                id = UUID.randomUUID().toString(),
                name = "Salary",
                icon = "payments",
                color = "#4CAF50",
                type = com.financetracker.app.data.local.entity.CategoryType.INCOME,
                isDefault = true,
                userId = userId
            ),
            CategoryEntity(
                id = UUID.randomUUID().toString(),
                name = "Business",
                icon = "business",
                color = "#2196F3",
                type = com.financetracker.app.data.local.entity.CategoryType.INCOME,
                isDefault = true,
                userId = userId
            ),
            CategoryEntity(
                id = UUID.randomUUID().toString(),
                name = "Investments",
                icon = "trending_up",
                color = "#9C27B0",
                type = com.financetracker.app.data.local.entity.CategoryType.INCOME,
                isDefault = true,
                userId = userId
            ),
            CategoryEntity(
                id = UUID.randomUUID().toString(),
                name = "Other",
                icon = "more_horiz",
                color = "#9E9E9E",
                type = com.financetracker.app.data.local.entity.CategoryType.BOTH,
                isDefault = true,
                userId = userId
            )
        )
    }
    
    private fun CategoryEntity.toDomain(): Category {
        return Category(
            id = id,
            name = name,
            icon = icon,
            color = color,
            type = CategoryType.valueOf(type.name),
            isDefault = isDefault
        )
    }
    
    private fun Category.toEntity(userId: String): CategoryEntity {
        return CategoryEntity(
            id = id,
            name = name,
            icon = icon,
            color = color,
            type = com.financetracker.app.data.local.entity.CategoryType.valueOf(type.name),
            isDefault = isDefault,
            userId = userId,
            isSynced = false
        )
    }
    
    private fun CategoryEntity.toMap(): Map<String, Any?> {
        return hashMapOf(
            "id" to id,
            "name" to name,
            "icon" to icon,
            "color" to color,
            "type" to type.name,
            "isDefault" to isDefault,
            "userId" to userId,
            "createdAt" to createdAt.time
        )
    }
}
