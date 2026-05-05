package com.example.smartbudget

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.smartbudget.data.local.AppDatabase
import com.example.smartbudget.ui.welcome.WelcomeActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // juste init DB
        AppDatabase.getInstance(this)

        startActivity(Intent(this, WelcomeActivity::class.java))
        finish()
    }
}