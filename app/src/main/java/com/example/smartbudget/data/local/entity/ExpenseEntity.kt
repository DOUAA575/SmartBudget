package com.example.smartbudget.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val amount: Double,

    val note: String? = null,

    val date: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "category_id")
    val categoryId: Long = 1L,

    @ColumnInfo(name = "payment_method")
    val paymentMethod: String? = null,

    // Devise au moment de la saisie — reste figée même si on change la devise dans Paramètres
    @ColumnInfo(name = "currency", defaultValue = "MAD")
    val currency: String = "MAD",

    // Date de création de l'enregistrement (remplie automatiquement à l'insert)
    @ColumnInfo(name = "created_at", defaultValue = "0")
    val createdAt: Long = System.currentTimeMillis(),

    // Date de dernière modification (mise à jour à chaque update)
    @ColumnInfo(name = "updated_at", defaultValue = "0")
    val updatedAt: Long = System.currentTimeMillis()
)