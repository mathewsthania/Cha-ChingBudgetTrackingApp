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
    suspend fun getBudgetsByUser(userId: Long): List<MonthlyBudget>

    @Query("SELECT * FROM monthly_budget WHERE userCategoryId = :categoryId")
    suspend fun getBudgetByCategory(categoryId: String): MonthlyBudget?
}
