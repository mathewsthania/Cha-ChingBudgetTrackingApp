package com.example.chaching2.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.chaching2.data.model.ItemBudget
import com.example.chaching2.data.model.MonthlyBudget

@Dao
interface ItemBudgetDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItemBudget(itemBudget: ItemBudget)
}