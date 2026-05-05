package com.example.smartbudget.ui.add_edit

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartbudget.data.local.dao.CategoryDao
import com.example.smartbudget.data.local.dao.ExpenseDao
import com.example.smartbudget.data.local.entity.ExpenseEntity
import com.example.smartbudget.utils.Constants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

private const val KEY_CAT_PREFIX = "cat_visible_"

class AddEditExpenseViewModel(
    private val expenseDao:  ExpenseDao,
    private val categoryDao: CategoryDao,
    private val context:     Context
) : ViewModel() {

    private var editingId: Long? = null

    // On mémorise le createdAt original pour ne pas l'écraser lors d'un update
    private var originalCreatedAt: Long = 0L

    var amount            = ""
    var note              = ""
    var selectedCategoryId: Long = 1L
    var paymentMethod     = "Espèces"
    var date: Long        = System.currentTimeMillis()

    private val _currency = MutableStateFlow(readCurrency())
    val currency: StateFlow<String> = _currency

    private val _visibleCategoryIds = MutableStateFlow(readVisibleIds())
    val visibleCategoryIds: StateFlow<Set<Long>> = _visibleCategoryIds

    private fun readCurrency(): String =
        context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE)
            .getString(Constants.KEY_CURRENCY, "MAD") ?: "MAD"

    private fun readVisibleIds(): Set<Long> {
        val prefs = context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE)
        return (1L..12L).filter { id ->
            prefs.getBoolean("$KEY_CAT_PREFIX$id", true)
        }.toSet()
    }

    fun refreshPrefs() {
        _currency.value           = readCurrency()
        _visibleCategoryIds.value = readVisibleIds()
    }

    private val _loadedExpense = MutableStateFlow<ExpenseEntity?>(null)
    val loadedExpense: StateFlow<ExpenseEntity?> = _loadedExpense

    fun loadExpense(id: Long) {
        editingId = id
        viewModelScope.launch {
            val expense = expenseDao.getById(id) ?: return@launch
            amount             = expense.amount.toString()
            note               = expense.note ?: ""
            selectedCategoryId = expense.categoryId
            paymentMethod      = expense.paymentMethod ?: "Espèces"
            date               = expense.date
            _currency.value    = expense.currency
            // On sauvegarde le createdAt d'origine pour le conserver à l'update
            originalCreatedAt  = expense.createdAt
            _loadedExpense.value = expense
        }
    }

    fun saveExpense(onDone: () -> Unit) {
        viewModelScope.launch {
            val cur = _currency.value
            val now = System.currentTimeMillis()
            val id  = editingId

            if (id != null) {
                // Modification : on conserve createdAt original, on met à jour updatedAt
                val updated = ExpenseEntity(
                    id            = id,
                    amount        = amount.toDoubleOrNull() ?: 0.0,
                    note          = note,
                    date          = date,
                    categoryId    = selectedCategoryId,
                    paymentMethod = paymentMethod,
                    currency      = cur,
                    createdAt     = originalCreatedAt,  // ← inchangé
                    updatedAt     = now                  // ← timestamp de la modification
                )
                expenseDao.update(updated)
            } else {
                // Création : createdAt = updatedAt = maintenant
                val expense = ExpenseEntity(
                    amount        = amount.toDoubleOrNull() ?: 0.0,
                    note          = note,
                    date          = date,
                    categoryId    = selectedCategoryId,
                    paymentMethod = paymentMethod,
                    currency      = cur,
                    createdAt     = now,   // ← date de création
                    updatedAt     = now    // ← identique à createdAt lors de l'insert
                )
                expenseDao.insert(expense)
            }
            onDone()
        }
    }
}