package com.example.chaching2.data.viewmodel


import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chaching2.data.model.MonthlyBudget
import com.example.chaching2.data.model.Transaction
import com.example.chaching2.data.repository.MonthlyBudgetRepository
import com.example.chaching2.fragments.authentication.SessionManager
import kotlinx.coroutines.launch

/*class BudgetViewModel(application: Application, private val repository: MonthlyBudgetRepository)
    : AndroidViewModel(application) {

    private val sessionManager = SessionManager(application.applicationContext)

    private val _categories = MutableLiveData<List<Transaction>>()
    val categories: LiveData<List<Transaction>> get() = _categories

    fun getAllCategories() {
        val userId = getUserId()
        viewModelScope.launch {
            val result = repository.getAllCategoriesForUser(userId)
            _categories.postValue(result)
        }
    }

    fun getUserId(): Long {
        val id = sessionManager.getUsername()
        return id?.toLongOrNull() ?: throw IllegalStateException("User ID is null or invalid")
    }

    fun insertBudget(budget: MonthlyBudget) {
        viewModelScope.launch {
            repository.insertBudget(budget)
        }
    }
}*/