package com.example.smartbudget.data.model


data class Category(
    val id: Long = 0,
    val name: String,
    val icon: String? = null,   // optionnel (emoji ou icône)
    val color: String? = null   // optionnel (#FF5733 par exemple)
)