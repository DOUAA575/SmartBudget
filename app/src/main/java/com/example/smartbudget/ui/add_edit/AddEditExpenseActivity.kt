package com.example.smartbudget.ui.add_edit

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartbudget.data.local.AppDatabase

class AddEditExpenseActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database    = AppDatabase.getInstance(this)
        val expenseDao  = database.expenseDao()
        val categoryDao = database.categoryDao()

        val expenseId: Long? = intent.getLongExtra("EXPENSE_ID", -1L)
            .takeIf { it != -1L }

        val appContext = applicationContext   // référence stable pour le ViewModel

        setContent {
            val viewModel: AddEditExpenseViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return AddEditExpenseViewModel(expenseDao, categoryDao, appContext) as T
                    }
                }
            )

            if (expenseId != null) {
                androidx.compose.runtime.LaunchedEffect(expenseId) {
                    viewModel.loadExpense(expenseId)
                }
            }

            AddEditExpenseScreen(
                viewModel  = viewModel,
                isEditMode = expenseId != null,
                onSave     = { finish() }
            )
        }
    }
}