package com.example.chaching2.data.repository

import com.example.chaching2.data.dao.MonthlyBudgetDAO
import com.example.chaching2.data.model.MonthlyBudget


class MonthlyBudgetRepository(private val budgetDao: MonthlyBudgetDAO) {

    suspend fun insertBudget(budget: MonthlyBudget) = budgetDao.insertBudget(budget)

    suspend fun updateBudget(budget: MonthlyBudget) = budgetDao.updateBudget(budget)

    suspend fun deleteBudget(budget: MonthlyBudget) = budgetDao.deleteBudget(budget)
}