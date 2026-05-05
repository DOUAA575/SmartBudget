package com.example.smartbudget.data.model

import java.time.LocalDate

data class Expense(
    val id: Long = 0,
    val amount: Double,
    val note: String,
    val date: LocalDate,
    val categoryId: Long
)