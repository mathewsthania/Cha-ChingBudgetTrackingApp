package com.example.chaching2.data.model

data class Challenge(
    val name: String,
    val coinResId: Int,
    val progress: Int, // e.g., 50 for 50%
    val goal: Int // max value for the challenge
)
