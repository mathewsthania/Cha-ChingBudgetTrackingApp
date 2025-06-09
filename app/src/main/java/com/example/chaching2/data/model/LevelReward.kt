package com.example.chaching2.data.model

data class LevelReward(
    val title: String,
    val iconResId: Int,
    val requiredLevel: Int,
    var isUnlocked: Boolean = false
)