package com.example.chaching2.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.chaching2.data.dao.UserDAO
import com.example.chaching2.data.model.User
import com.example.chaching2.data.dao.TransactionDAO
import com.example.chaching2.data.model.Transaction
import com.example.chaching2.data.dao.ItemBudgetDAO
import com.example.chaching2.data.dao.MonthlyBudgetDAO
import com.example.chaching2.data.model.ItemBudget
import com.example.chaching2.data.model.MonthlyBudget


@Database(
    entities = [
        User::class,
        Transaction::class,
        ItemBudget::class,
        MonthlyBudget::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDAO(): UserDAO
    abstract fun transactionDAO(): TransactionDAO
    abstract fun itemBudgetDAO(): ItemBudgetDAO
    abstract fun monthlyBudgetDAO(): MonthlyBudgetDAO

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "chaching_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}