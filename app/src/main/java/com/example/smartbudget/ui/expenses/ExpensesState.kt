package com.example.smartbudget.ui.expenses

import com.example.smartbudget.data.local.entity.ExpenseEntity
import java.util.Calendar

data class ExpensesState(
    val allExpenses:      List<ExpenseEntity> = emptyList(),
    val filteredExpenses: List<ExpenseEntity> = emptyList(),
    val totalMonth:       Double              = 0.0,
    val totalPrevMonth:   Double              = 0.0,
    val month:            Int                 = Calendar.getInstance().get(Calendar.MONTH) + 1,
    val year:             Int                 = Calendar.getInstance().get(Calendar.YEAR),
    val filterCategoryId: Long?               = null,
    val sortOption:       SortOption          = SortOption.DATE_DESC,
    val currency:         String              = "MAD",
    // ✅ Budget mensuel saisi au setup — affiché comme barre de progression
    val budget:           Double              = 0.0
)