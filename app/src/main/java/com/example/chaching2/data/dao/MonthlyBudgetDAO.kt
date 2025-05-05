package com.example.chaching2.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.chaching2.data.model.MonthlyBudget

@Dao
interface MonthlyBudgetDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudget(budget: MonthlyBudget)

    @Update
    suspend fun updateBudget(budget: MonthlyBudget)

    @Delete
    suspend fun deleteBudget(budget: MonthlyBudget)

    @Query("SELECT * FROM monthly_budget WHERE userId = :userId")
    suspend fun getBudgetsForUser(userId: Long): List<MonthlyBudget>

    @Query("SELECT * FROM monthly_budget WHERE userId = :userId")
    fun observeBudgetsForUser(userId: Long): LiveData<List<MonthlyBudget>>

    @Query("SELECT * FROM monthly_budget WHERE userId = :userId AND month = :month")
    suspend fun getBudgetsForUserByMonth(userId: Long, month: String): List<MonthlyBudget>

    @Query("SELECT * FROM monthly_budget WHERE userId = :userId AND month = :month")
    fun observeBudgetsForUserByMonth(userId: Long, month: String): LiveData<List<MonthlyBudget>>

    @Query("SELECT * FROM monthly_budget WHERE userId = :userId AND month = :month")
    fun getBudgetsForUserAndMonth(userId: Long, month: String): LiveData<List<MonthlyBudget>>

    @Query("""
        SELECT * FROM monthly_budget 
        WHERE userId = :userId 
          AND category = :categoryId 
          AND month = :month 
        LIMIT 1
    """)
    suspend fun getBudgetForUserCategoryAndMonth(userId: Long, categoryId: Long, month: String): MonthlyBudget?

    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM monthly_budget 
            WHERE userId = :userId AND category = :category AND month = :month
        )
    """)
    suspend fun existsForUserAndCategory(userId: Long, category: String, month: String): Boolean
}