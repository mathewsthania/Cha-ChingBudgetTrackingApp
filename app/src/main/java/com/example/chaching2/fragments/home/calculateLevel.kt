package com.example.chaching2.fragments.home

fun calculateLevel(points: Long): Int {
    return when {
        points >= 1000 -> 8
        points >= 800 -> 7
        points >= 600 -> 6
        points >= 450 -> 5
        points >= 300 -> 4
        points >= 200 -> 3
        points >= 100 -> 2
        else -> 1
    }
}