package com.example.smartbudget.ui.setup

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import com.example.smartbudget.ui.expenses.ExpensesActivity
import com.example.smartbudget.ui.welcome.WelcomeActivity
import com.example.smartbudget.utils.Constants

import com.example.smartbudget.ui.theme.SmartBudgetTheme

class SetupActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            SetupScreen(
                onFinish = {
                    startActivity(Intent(this, ExpensesActivity::class.java))
                    finish()
                }
            )
        }
    }
}