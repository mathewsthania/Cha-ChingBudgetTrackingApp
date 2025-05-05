package com.example.chaching2.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// Item Budget Table
@Entity(
    tableName = "item_budget",

    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId"])]
)

data class ItemBudget(
    @PrimaryKey(autoGenerate = true) val itemBudgetId: Long = 0,
    val userId: Long,
    val category: String,
    val minAmount: String,
    val maxAmount: String
)