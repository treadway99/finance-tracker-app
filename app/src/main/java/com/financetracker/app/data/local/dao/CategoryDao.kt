package com.financetracker.app.data.local.dao

import androidx.room.*
import com.financetracker.app.data.local.entity.CategoryEntity
import com.financetracker.app.data.local.entity.CategoryType
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    
    @Query("SELECT * FROM categories WHERE userId = :userId OR isDefault = 1 ORDER BY name ASC")
    fun getAllCategories(userId: String): Flow<List<CategoryEntity>>
    
    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getCategoryById(id: String): CategoryEntity?
    
    @Query("SELECT * FROM categories WHERE (userId = :userId OR isDefault = 1) AND type IN (:types)")
    fun getCategoriesByType(userId: String, types: List<CategoryType>): Flow<List<CategoryEntity>>
    
    @Query("SELECT * FROM categories WHERE userId = :userId AND isSynced = 0")
    suspend fun getUnsyncedCategories(userId: String): List<CategoryEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: CategoryEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<CategoryEntity>)
    
    @Update
    suspend fun updateCategory(category: CategoryEntity)
    
    @Delete
    suspend fun deleteCategory(category: CategoryEntity)
    
    @Query("DELETE FROM categories WHERE userId = :userId AND isDefault = 0")
    suspend fun deleteUserCategories(userId: String)
    
    @Query("UPDATE categories SET isSynced = 1 WHERE id IN (:ids)")
    suspend fun markAsSynced(ids: List<String>)
}
