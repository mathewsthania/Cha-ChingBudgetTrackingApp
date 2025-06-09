package com.example.chaching2.data.model

data class ChatMessage(
    val message: String,
    val isUser: Boolean // true = user, false = bot
)

