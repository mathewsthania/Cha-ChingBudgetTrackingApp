package com.example.chaching2.data.repository

import androidx.lifecycle.LiveData
import com.example.chaching2.data.model.Transaction
import com.example.chaching2.data.dao.TransactionDAO

class TransactionRepository(private val transactionDao: TransactionDAO) {

    suspend fun insert(transaction: Transaction) {
        transactionDao.insertTransaction(transaction)
    }

    fun getTransactionsByUser(userId: Long): LiveData<List<Transaction>> {
        return transactionDao.getTransactionsForUser(userId)
    }

    suspend fun getTransactionsByCategoryAndDateRange(
        userId: Long,
        categoryName: String,
        startDate: String,
        endDate: String
    ): List<Transaction> {
        return transactionDao.getTransactionsByCategoryAndDateRange(userId, categoryName, startDate, endDate)
    }

    // Fetch distinct categories from transactions table
    fun getDistinctCategories(): LiveData<List<String>> {
        return transactionDao.getDistinctCategories()
    }
}