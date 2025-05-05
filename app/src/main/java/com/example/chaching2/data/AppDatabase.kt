package com.example.chaching2.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
            CREATE TABLE transactions_new (
                transactionId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                userId INTEGER NOT NULL,
                amount REAL NOT NULL,
                date INTEGER NOT NULL,
                time TEXT NOT NULL,
                type TEXT NOT NULL,
                receiptImage TEXT,
                categoryName TEXT,
                categoryIcon INTEGER,
                categoryIconString TEXT,
                note TEXT
            )
        """.trimIndent())

                database.execSQL("""
            INSERT INTO transactions_new (
                transactionId, userId, amount, date, time, type,
                receiptImage, categoryName, categoryIcon, categoryIconString, note
            )
            SELECT 
                transactionId, userId, amount, date, time, type,
                receiptImage, categoryName, NULL, categoryIcon, note
            FROM transactions
        """.trimIndent())

                database.execSQL("DROP TABLE transactions")
                database.execSQL("ALTER TABLE transactions_new RENAME TO transactions")
            }
        }
    }
}