package com.example.chaching2.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Month

@Entity(
    tableName = "monthly_budget",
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
data class MonthlyBudget(

    @PrimaryKey(autoGenerate = true)
    var budgetId: Long = 0,

    var userId: Long = 0,
    var id: String = "",
    var uid: String = "",

    var userCategoryId: String? = null,
    var categoryName: String? = null,

    var minAmount: Double = 0.0,
    var maxAmount: Double = 0.0,

    var startDate: Long = 0L, // Store as timestamp
    var endDate: Long  = 0L,
    val currency: String? = null
) {
    // Firebase requires a no-arg constructor
    constructor() : this(0, 0, "","", null, null, 0.0, 0.0, 0L, 0L, null)
}
