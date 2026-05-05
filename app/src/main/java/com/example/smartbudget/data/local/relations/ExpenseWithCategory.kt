package com.example.smartbudget.data.local.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.example.smartbudget.data.local.entity.CategoryEntity
import com.example.smartbudget.data.local.entity.ExpenseEntity

data class ExpenseWithCategory(
    @Embedded
    val expense: ExpenseEntity,

    @Relation(
        parentColumn = "category_id",   // ✅ nom réel de la colonne Room
        entityColumn = "id"
    )
    val category: CategoryEntity
)