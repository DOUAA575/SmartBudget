package com.example.smartbudget.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartbudget.data.local.dao.CategoryTotal
import com.example.smartbudget.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.*
import java.time.YearMonth
import kotlin.collections.emptyList


class StatsViewModel(
    private val repository: ExpenseRepository
) : ViewModel() {

    private val _currentMonth = MutableStateFlow(YearMonth.now())
    val currentMonth: StateFlow<YearMonth> = _currentMonth

    val categoryTotals = _currentMonth.flatMapLatest { month ->
        repository.getCategoryTotals(
            month.monthValue.toString().padStart(2, '0'),
            month.year.toString()
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList<CategoryTotal>()   // ✅ correction ici
    )

    val total = _currentMonth.flatMapLatest { month ->
        repository.getTotalForMonth(
            month.monthValue.toString().padStart(2, '0'),
            month.year.toString()
        ).map { it ?: 0.0 }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    fun nextMonth() {
        _currentMonth.value = _currentMonth.value.plusMonths(1)
    }

    fun prevMonth() {
        _currentMonth.value = _currentMonth.value.minusMonths(1)
    }
}
