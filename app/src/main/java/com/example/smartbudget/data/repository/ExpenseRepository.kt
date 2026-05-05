package com.example.smartbudget.data.repository


import com.example.smartbudget.data.local.dao.ExpenseDao
import com.example.smartbudget.data.local.entity.ExpenseEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.YearMonth

class ExpenseRepository(private val dao: ExpenseDao) {

    fun getAll() = dao.getAllExpenses()

    suspend fun getById(id: Long) = dao.getById(id)

    fun getExpensesByMonth(month: String, year: String) =
        dao.getExpensesByMonth(month, year)

    fun getTotalForMonth(month: String, year: String) =
        dao.getTotalForMonth(month, year)

    fun getCategoryTotals(month: String, year: String) =
        dao.getCategoryTotals(month, year)

    suspend fun insert(expense: ExpenseEntity) = dao.insert(expense)

    suspend fun update(expense: ExpenseEntity) = dao.update(expense)

    suspend fun delete(expense: ExpenseEntity) = dao.delete(expense)
}