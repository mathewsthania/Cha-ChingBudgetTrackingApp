package com.example.chaching2.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transactions",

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

// Transaction Model
data class Transaction (
    // Transaction Properties

    // Transaction Primary Key
    @PrimaryKey(autoGenerate = true) val transactionId: Long = 0,

    // Required: user id, amount, date, time, and email
    val userId: Long,
    val amount: Double,
    val date: Long,
    val time: String,
    val type: String,

    // Nullable: receipt image, category id, and description
    val receiptImage: String? = null,
    val categoryName: String? = null,
    val categoryIcon: Int?,
    val categoryIconString: String? = null,
    val note: String? = null
)