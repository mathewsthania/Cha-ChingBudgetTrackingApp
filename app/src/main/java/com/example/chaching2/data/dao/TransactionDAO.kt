package com.example.chaching2.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.chaching2.data.model.Transaction

@Dao
interface TransactionDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction)

    @Query("SELECT * FROM transactions WHERE userId = :userId ORDER BY date DESC, time DESC")
    suspend fun getAllTransactionsForUser(userId: Long): List<Transaction>

    @Query("SELECT * FROM transactions WHERE userId = :userId ORDER BY userId DESC")
    fun getTransactionsForUser(userId: Long): LiveData<List<Transaction>>

    @Query("SELECT * FROM transactions")
    suspend fun getAllTransactions(): List<Transaction>

    @Query("UPDATE transactions SET categoryIcon = :icon WHERE transactionId = :id")
    suspend fun updateCategoryIcon(id: Long, icon: Int)


    /*@Query("""
        SELECT * FROM transactions
        WHERE userId = :userId
          AND categoryId = :categoryId
          AND date BETWEEN :startDate AND :endDate
    """)
    suspend fun getTransactionsForCategoryInRange(
        userId: Long,
        categoryId: Long,
        startDate: String,
        endDate: String
    ): List<Transaction>*/

    @Query("""
    SELECT * FROM transactions 
    WHERE userId = :userId 
      AND categoryName = :categoryName 
      AND date BETWEEN :startDate AND :endDate
    ORDER BY date DESC, time DESC
""")
    suspend fun getTransactionsByCategoryAndDateRange(
        userId: Long,
        categoryName: String,
        startDate: String,
        endDate: String
    ): List<Transaction>

    @Query("SELECT DISTINCT categoryName FROM transactions")
    fun getDistinctCategories(): LiveData<List<String>>

    @Update
    suspend fun updateTransaction(transaction: Transaction)

    @Delete
    suspend fun deleteTransaction(transaction: Transaction)
}