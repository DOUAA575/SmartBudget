package com.example.smartbudget.ui.expenses

import android.content.Context
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartbudget.data.local.dao.CategoryDao
import com.example.smartbudget.data.local.dao.ExpenseDao
import com.example.smartbudget.data.local.entity.ExpenseEntity
import com.example.smartbudget.utils.Constants
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class SortOption { DATE_DESC, DATE_ASC, AMOUNT_DESC, AMOUNT_ASC }

class ExpensesViewModel(
    private val expenseDao:  ExpenseDao,
    private val categoryDao: CategoryDao,
    private val context:     Context
) : ViewModel() {

    private val _state = mutableStateOf(ExpensesState(
        currency = readCurrency(),
        budget   = readBudget()
    ))
    val state: State<ExpensesState> = _state

    private val _navigateToEdit = mutableStateOf<Long?>(null)
    val navigateToEdit: State<Long?> = _navigateToEdit

    init { loadData() }

    // ✅ Lecture depuis le seul fichier prefs unifié
    private fun readCurrency(): String =
        context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE)
            .getString(Constants.KEY_CURRENCY, "MAD") ?: "MAD"

    private fun readBudget(): Double =
        context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE)
            .getFloat(Constants.KEY_BUDGET, 0f).toDouble()

    fun refreshCurrency() {
        _state.value = _state.value.copy(
            currency = readCurrency(),
            budget   = readBudget()
        )
    }

    private fun loadData() {
        val month = _state.value.month
        val year  = _state.value.year

        val monthStr = month.toString().padStart(2, '0')
        val yearStr  = year.toString()

        val prevMonth    = if (month == 1) 12 else month - 1
        val prevYear     = if (month == 1) year - 1 else year
        val prevMonthStr = prevMonth.toString().padStart(2, '0')
        val prevYearStr  = prevYear.toString()

        combine(
            expenseDao.getExpensesByMonth(monthStr, yearStr),
            expenseDao.getTotalForMonth(monthStr, yearStr),
            expenseDao.getTotalForMonth(prevMonthStr, prevYearStr)
        ) { expenses, total, prevTotal ->
            _state.value = _state.value.copy(
                allExpenses      = expenses,
                filteredExpenses = applyFilters(expenses),
                totalMonth       = total     ?: 0.0,
                totalPrevMonth   = prevTotal ?: 0.0,
                currency         = readCurrency(),
                budget           = readBudget()
            )
        }.launchIn(viewModelScope)
    }

    fun setMonth(month: Int, year: Int) {
        var m = month; var y = year
        if (m > 12) { m = 1;  y++ }
        if (m < 1)  { m = 12; y-- }
        _state.value = _state.value.copy(month = m, year = y)
        loadData()
    }

    fun setFilterCategory(id: Long?) {
        _state.value = _state.value.copy(filterCategoryId = id)
        _state.value = _state.value.copy(
            filteredExpenses = applyFilters(_state.value.allExpenses)
        )
    }

    fun setSort(option: SortOption) {
        _state.value = _state.value.copy(sortOption = option)
        _state.value = _state.value.copy(
            filteredExpenses = applyFilters(_state.value.allExpenses)
        )
    }

    private fun applyFilters(list: List<ExpenseEntity>): List<ExpenseEntity> {
        var result = list
        _state.value.filterCategoryId?.let { catId ->
            result = result.filter { it.categoryId == catId }
        }
        result = when (_state.value.sortOption) {
            SortOption.DATE_DESC   -> result.sortedByDescending { it.date }
            SortOption.DATE_ASC    -> result.sortedBy { it.date }
            SortOption.AMOUNT_DESC -> result.sortedByDescending { it.amount }
            SortOption.AMOUNT_ASC  -> result.sortedBy { it.amount }
        }
        return result
    }

    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch { expenseDao.delete(expense) }
    }

    fun selectExpenseForEdit(expenseId: Long) {
        _navigateToEdit.value = expenseId
    }

    fun onEditNavigated() {
        _navigateToEdit.value = null
    }
}