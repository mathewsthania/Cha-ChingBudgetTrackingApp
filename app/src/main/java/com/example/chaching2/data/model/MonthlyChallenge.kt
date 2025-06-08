package com.example.chaching2.data.model

data class MonthlyChallenge(
    val name: String,
    val keyPrefix: String,
    var isCompleted: Boolean = false
)