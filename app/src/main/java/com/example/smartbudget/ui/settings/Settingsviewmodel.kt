package com.example.smartbudget.ui.settings

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartbudget.data.local.dao.ExpenseDao
import com.example.smartbudget.data.local.entity.ExpenseEntity
import com.example.smartbudget.ui.expenses.getMonthName
import com.example.smartbudget.utils.Constants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

// ✅ Clé catégorie (locale à ce fichier)
private const val KEY_CAT_PREFIX = "cat_visible_"

data class CategoryPref(
    val id:        Long,
    val icon:      String,
    val name:      String,
    val isVisible: Boolean = true
)

val ALL_CATEGORIES: List<CategoryPref> = listOf(
    CategoryPref(1,  "\uD83C\uDF54",       "Alimentation"),
    CategoryPref(2,  "\uD83D\uDE8C",       "Transport"),
    CategoryPref(3,  "\uD83C\uDFE0",       "Logement"),
    CategoryPref(4,  "\uD83D\uDC8A",       "Santé"),
    CategoryPref(5,  "\uD83C\uDFAE",       "Loisirs"),
    CategoryPref(6,  "\uD83D\uDCDA",       "Études"),
    CategoryPref(7,  "\uD83D\uDED1",       "Shopping"),
    CategoryPref(8,  "\uD83D\uDCF1",       "Abonnements"),
    CategoryPref(9,  "\u2708\uFE0F",       "Voyage"),
    CategoryPref(10, "\uD83C\uDFCB\uFE0F", "Sport"),
    CategoryPref(11, "\uD83C\uDF7D\uFE0F", "Restaurant"),
    CategoryPref(12, "\uD83D\uDCE6",       "Autre"),
)

val SUPPORTED_CURRENCIES: List<String> = listOf("MAD", "EUR", "USD")

class SettingsViewModel(
    private val context: Context,
    private val expenseDao: ExpenseDao
) : ViewModel() {

    // ✅ Un seul fichier SharedPreferences via Constants
    private val prefs = context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE)

    private val _currency = MutableStateFlow<String>(
        prefs.getString(Constants.KEY_CURRENCY, "MAD") ?: "MAD"
    )
    val currency: StateFlow<String> = _currency

    private val _categories = MutableStateFlow<List<CategoryPref>>(loadCategories())
    val categories: StateFlow<List<CategoryPref>> = _categories

    private val _exportUri = MutableStateFlow<Uri?>(null)
    val exportUri: StateFlow<Uri?> = _exportUri

    private val _exportError = MutableStateFlow<String?>(null)
    val exportError: StateFlow<String?> = _exportError

    private fun loadCategories(): List<CategoryPref> =
        ALL_CATEGORIES.map { cat ->
            cat.copy(isVisible = prefs.getBoolean("$KEY_CAT_PREFIX${cat.id}", true))
        }

    fun setCurrency(newCurrency: String) {
        _currency.value = newCurrency
        prefs.edit().putString(Constants.KEY_CURRENCY, newCurrency).apply()
    }

    fun toggleCategory(id: Long) {
        _categories.value = _categories.value.map { cat ->
            if (cat.id == id) {
                val newVal = !cat.isVisible
                prefs.edit().putBoolean("$KEY_CAT_PREFIX${cat.id}", newVal).apply()
                cat.copy(isVisible = newVal)
            } else cat
        }
    }

    fun exportMonth(month: Int, year: Int) {
        viewModelScope.launch {
            try {
                val monthStr = month.toString().padStart(2, '0')
                val expenses: List<ExpenseEntity> =
                    expenseDao.getExpensesByMonth(monthStr, year.toString()).first()
                        .sortedBy { it.date }
                val csv = buildMonthBlock(
                    expenses = expenses,
                    label    = "${getMonthName(month)} $year",
                    currency = _currency.value,
                    withBom  = true
                )
                shareText(csv, "depenses_${getMonthName(month)}_$year.csv")
            } catch (e: Exception) {
                _exportError.value = "Erreur export : ${e.message}"
            }
        }
    }

    fun exportAll() {
        viewModelScope.launch {
            try {
                val all: List<ExpenseEntity> = expenseDao.getAllExpenses().first()
                if (all.isEmpty()) {
                    _exportError.value = "Aucune dépense à exporter."
                    return@launch
                }
                val currency = _currency.value
                val byMonth = all.sortedBy { it.date }.groupBy { expense ->
                    val cal = Calendar.getInstance().apply { timeInMillis = expense.date }
                    Pair(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
                }
                val sortedEntries = byMonth.entries
                    .sortedWith(compareBy({ it.key.first }, { it.key.second }))

                val sb = StringBuilder()
                sb.append('\uFEFF')
                sortedEntries.forEachIndexed { idx, entry ->
                    val (yr, mo) = entry.key
                    val expenses = entry.value
                    val label    = "${getMonthName(mo)} $yr"
                    val total    = expenses.sumOf { it.amount }
                    sb.appendLine("=== $label ===")
                    sb.appendLine("Date,Catégorie,Montant,Devise,Méthode,Note")
                    expenses.forEach { e -> sb.appendLine(buildCsvLine(e, currency)) }
                    sb.appendLine("TOTAL,$label,${String.format("%.2f", total)},$currency,,")
                    if (idx < sortedEntries.size - 1) sb.appendLine()
                }
                shareText(sb.toString(), "depenses_historique_complet.csv")
            } catch (e: Exception) {
                _exportError.value = "Erreur export : ${e.message}"
            }
        }
    }

    private fun buildMonthBlock(
        expenses: List<ExpenseEntity>,
        label:    String,
        currency: String,
        withBom:  Boolean = false
    ): String {
        val sb = StringBuilder()
        if (withBom) sb.append('\uFEFF')
        sb.appendLine("=== $label ===")
        sb.appendLine("Date,Catégorie,Montant,Devise,Méthode,Note")
        expenses.forEach { e -> sb.appendLine(buildCsvLine(e, currency)) }
        val total = expenses.sumOf { it.amount }
        sb.appendLine("TOTAL,$label,${String.format("%.2f", total)},$currency,,")
        return sb.toString()
    }

    private fun buildCsvLine(e: ExpenseEntity, currency: String): String {
        val catMap     = ALL_CATEGORIES.associate { it.id to it.name }
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.FRENCH)
        val date   = dateFormat.format(Date(e.date))
        val cat    = catMap[e.categoryId] ?: "Autre"
        val method = e.paymentMethod ?: ""
        val note   = (e.note ?: "").replace(",", ";")
        return "$date,$cat,${e.amount},$currency,$method,$note"
    }

    private fun shareText(content: String, filename: String) {
        val file = File(context.cacheDir, filename)
        file.writeText(content, Charsets.UTF_8)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            file
        )
        _exportUri.value = uri
    }

    fun clearExportUri()   { _exportUri.value   = null }
    fun clearExportError() { _exportError.value = null }
}