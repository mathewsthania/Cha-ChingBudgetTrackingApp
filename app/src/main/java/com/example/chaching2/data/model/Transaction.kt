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
data class Transaction(

    @PrimaryKey(autoGenerate = true)
    var transactionId: Long = 0,

    var userId: Long = 0,
    var uid: String = "",
    var amount: Double = 0.0,
    var date: Long = 0L,
    var time: String = "",
    var type: String = "",

    var receiptImage: String? = null,
    var categoryName: String? = null,
    var categoryIcon: Int? = null,
    var categoryIconString: String? = null,
    var note: String? = null

) {
    // Required for Firebase deserialization
    constructor() : this(
        0, 0,"", 0.0, 0L, "", "",
        null, null, null, null, null
    )
}
