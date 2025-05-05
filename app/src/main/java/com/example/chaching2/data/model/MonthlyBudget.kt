package com.example.chaching2.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Month

@Entity(
    tableName = "monthly_budget",
    foreignKeys = [
        ForeignKey(entity = User::class, parentColumns = ["userId"], childColumns = ["userId"])
    ])

data class MonthlyBudget (
    @PrimaryKey(autoGenerate = true) val budgetId: Long = 0,
    val userId: Long,
    val categoryId: Long,
    val category: String,
    val minAmount: Double,
    val maxAmount: Double,
    val month: Int
)