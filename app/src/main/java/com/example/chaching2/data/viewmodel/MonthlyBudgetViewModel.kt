package com.example.chaching2.data.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chaching2.data.model.MonthlyBudget
import com.example.chaching2.data.repository.MonthlyBudgetRepository
import kotlinx.coroutines.launch

class MonthlyBudgetViewModel(
    private val repository: MonthlyBudgetRepository
) : ViewModel() {

    fun insertMonthlyBudget(budget: MonthlyBudget) {
        viewModelScope.launch {
            repository.insertBudget(budget)
        }
    }

    fun updateBudget(budget: MonthlyBudget) {
        viewModelScope.launch {
            repository.updateBudget(budget)
        }
    }

    fun deleteBudget(budget: MonthlyBudget) {
        viewModelScope.launch {
            repository.deleteBudget(budget)
        }
    }
}