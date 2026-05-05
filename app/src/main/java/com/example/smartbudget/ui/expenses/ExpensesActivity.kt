package com.example.smartbudget.ui.expenses

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartbudget.data.local.AppDatabase
import com.example.smartbudget.ui.add_edit.AddEditExpenseActivity
import com.example.smartbudget.ui.settings.SettingsViewModel
import com.example.smartbudget.utils.Constants

class ExpensesActivity : AppCompatActivity() {

    // Référence au ViewModel pour pouvoir appeler refreshCurrency() dans onResume
    private var expensesVm: ExpensesViewModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs  = getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
        val prenom = prefs.getString(Constants.KEY_NAME, "Utilisateur") ?: "Utilisateur"

        val database    = AppDatabase.getInstance(this)
        val expenseDao  = database.expenseDao()
        val categoryDao = database.categoryDao()
        val appContext  = applicationContext

        setContent {

            // ── ViewModel dépenses (reçoit le context) ────
            val vm: ExpensesViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T =
                        ExpensesViewModel(expenseDao, categoryDao, appContext) as T
                }
            )
            expensesVm = vm   // ✅ on garde une référence pour onResume

            val settingsVm: SettingsViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T =
                        SettingsViewModel(appContext, expenseDao) as T
                }
            )

            // ── Navigation vers édition ───────────────────
            val editId = vm.navigateToEdit.value
            if (editId != null) {
                val intent = Intent(this@ExpensesActivity, AddEditExpenseActivity::class.java)
                intent.putExtra("EXPENSE_ID", editId)
                startActivity(intent)
                vm.onEditNavigated()
            }

            ExpensesScreen(
                viewModel         = vm,
                prenom            = prenom,
                settingsViewModel = settingsVm,
                onAddClick        = {
                    startActivity(Intent(this@ExpensesActivity, AddEditExpenseActivity::class.java))
                },
                onEditClick = { expenseId -> vm.selectExpenseForEdit(expenseId) }
            )
        }
    }

    /**
     * ✅ Quand on revient de AddEditExpenseActivity (après avoir ajouté/modifié),
     * ou après avoir changé la devise dans Paramètres, on rafraîchit la devise
     * pour que les totaux (pas les items individuels) soient à jour.
     */
    override fun onResume() {
        super.onResume()
        expensesVm?.refreshCurrency()
    }
}