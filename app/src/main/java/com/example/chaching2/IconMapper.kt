package com.example.chaching2

fun mapCategoryIconStringToResId(name: String?): Int? {
    return when (name) {
        "Food & Groceries" -> R.drawable.category_food_and_groceries
        "Housing" -> R.drawable.category_housing
        "Transportation" -> R.drawable.category_transportation
        "Lifestyle" -> R.drawable.category_lifestyle
        "Entertainment" -> R.drawable.category_entertainment_and_leisure
        "Savings" -> R.drawable.category_savings_image
        "Healthcare" -> R.drawable.category_healthcare
        "Income" -> R.drawable.category_income
        else -> null
    }
}
