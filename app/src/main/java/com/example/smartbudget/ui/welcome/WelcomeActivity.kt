package com.example.smartbudget.ui.welcome

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import com.example.smartbudget.ui.setup.SetupActivity
import com.example.smartbudget.ui.expenses.ExpensesActivity
import com.example.smartbudget.ui.theme.SmartBudgetTheme
import com.example.smartbudget.utils.Constants

class WelcomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)

        val isFirstRun = prefs.getBoolean(Constants.KEY_FIRST_RUN, true)
        val userName = prefs.getString(Constants.KEY_NAME, "") ?: ""

        setContent {
            SmartBudgetTheme {
                WelcomeScreen(
                    onStartClick = {
                        if (isFirstRun || userName.isBlank()) {
                            startActivity(Intent(this, SetupActivity::class.java))
                        } else {
                            startActivity(Intent(this, ExpensesActivity::class.java))
                        }
                        finish()
                    }
                )
            }
        }
    }
}