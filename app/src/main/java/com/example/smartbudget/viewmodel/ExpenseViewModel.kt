package com.example.smartbudget.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartbudget.data.local.entity.ExpenseEntity
import com.example.smartbudget.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.YearMonth

class ExpenseViewModel(
    private val repository: ExpenseRepository
) : ViewModel() {

    // 📅 mois courant
    private val _currentMonth = MutableStateFlow(YearMonth.now())
    val currentMonth: StateFlow<YearMonth> = _currentMonth

    // 📋 dépenses du mois (auto update)
    val expenses: StateFlow<List<ExpenseEntity>> =
        _currentMonth.flatMapLatest { month ->
            repository.getExpensesByMonth(
                month.monthValue.toString().padStart(2, '0'),
                month.year.toString()
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 💰 total du mois
    val totalForMonth: StateFlow<Double?> =
        _currentMonth.flatMapLatest { month ->
            repository.getTotalForMonth(
                month.monthValue.toString().padStart(2, '0'),
                month.year.toString()
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // 🔄 changer mois
    fun nextMonth() {
        _currentMonth.value = _currentMonth.value.plusMonths(1)
    }

    fun prevMonth() {
        _currentMonth.value = _currentMonth.value.minusMonths(1)
    }

    // ➕ ajouter
    fun addExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.insert(expense)
        }
    }

    // ✏️ modifier
    fun updateExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.update(expense)
        }
    }

    // ❌ supprimer
    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.delete(expense)
        }
    }

    // 🔍 get by id
    suspend fun getById(id: Long): ExpenseEntity? {
        return repository.getById(id)
    }
}