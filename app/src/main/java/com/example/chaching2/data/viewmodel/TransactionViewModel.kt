package com.example.chaching2.data.viewmodel


import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.chaching2.data.AppDatabase
import com.example.chaching2.data.model.Transaction
import com.example.chaching2.data.repository.TransactionRepository
import kotlinx.coroutines.launch

class TransactionViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TransactionRepository

    init {
        val db = AppDatabase.getDatabase(application)
        repository = TransactionRepository(db.transactionDAO())
    }

    fun getTransactionsForUser(userId: Long): LiveData<List<Transaction>> {
        return repository.getTransactionsByUser(userId)
    }

    // Expose the getDistinctCategories method
    fun getDistinctCategories(): LiveData<List<String>> {
        return repository.getDistinctCategories()
    }
    fun getTransactionsByCategoryAndDateRange(
        userId: Long,
        categoryName: String,
        startDate: String,
        endDate: String
    ): LiveData<List<Transaction>> {
        val result = MutableLiveData<List<Transaction>>()
        viewModelScope.launch {
            result.postValue(
                repository.getTransactionsByCategoryAndDateRange(
                    userId, categoryName, startDate, endDate
                )
            )
        }
        return result
    }

}