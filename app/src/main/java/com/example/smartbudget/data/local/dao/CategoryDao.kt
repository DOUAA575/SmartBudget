package com.example.smartbudget.data.local.dao

import androidx.room.*
import com.example.smartbudget.data.local.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    // 🔹 Toutes les catégories
    @Query("SELECT * FROM categories")
    fun getAllCategories(): Flow<List<CategoryEntity>>

    // 🔹 Catégories actives uniquement
    @Query("SELECT * FROM categories WHERE isActive = 1")
    fun getActiveCategories(): Flow<List<CategoryEntity>>

    // 🔹 Trouver par ID
    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getById(id: Long): CategoryEntity?

    // 🔹 Insert avec protection (évite crash)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: CategoryEntity)

    // 🔹 Insert multiple (TRÈS IMPORTANT pour init)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<CategoryEntity>)

    // 🔹 Update
    @Update
    suspend fun update(category: CategoryEntity)

    // 🔹 Delete
    @Delete
    suspend fun delete(category: CategoryEntity)
}