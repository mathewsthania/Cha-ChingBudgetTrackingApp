package com.example.chaching2.data.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.chaching2.data.repository.MonthlyBudgetRepository

class MonthlyBudgetViewModelFactory(
    private val repository: MonthlyBudgetRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MonthlyBudgetViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MonthlyBudgetViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}