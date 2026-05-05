package com.example.smartbudget.data.repository


import com.example.smartbudget.data.local.dao.CategoryDao
import com.example.smartbudget.data.local.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow

class CategoryRepository(private val dao: CategoryDao) {

    // 🔹 Récupérer toutes les catégories
    fun getAllCategories(): Flow<List<CategoryEntity>> {
        return dao.getAllCategories()
    }

    // 🔹 Récupérer فقط les catégories actives
    fun getActiveCategories(): Flow<List<CategoryEntity>> {
        return dao.getActiveCategories()
    }

    // 🔹 Ajouter une catégorie
    suspend fun addCategory(category: CategoryEntity) {
        dao.insert(category)
    }

    // 🔹 Modifier une catégorie
    suspend fun updateCategory(category: CategoryEntity) {
        dao.update(category)
    }

    // 🔹 Supprimer une catégorie
    suspend fun deleteCategory(category: CategoryEntity) {
        dao.delete(category)
    }

    // 🔹 Chercher par ID
    suspend fun getById(id: Long): CategoryEntity? {
        return dao.getById(id)
    }
}