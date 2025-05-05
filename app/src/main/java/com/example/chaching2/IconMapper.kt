package com.example.chaching2.utils

import com.example.chaching2.R

fun mapCategoryIconStringToResId(name: String?): Int? {
    return when (name) {
        "ic_food_and_groceries" -> R.drawable.category_food_and_groceries
        "ic_housing" -> R.drawable.category_housing
        "ic_transportation" -> R.drawable.category_transportation
        "ic_lifestyle" -> R.drawable.category_lifestyle
        "ic_entertainment_and_leisure" -> R.drawable.category_entertainment_and_leisure
        "ic_savings" -> R.drawable.category_savings_image
        "ic_healthcare" -> R.drawable.category_healthcare
        "ic_income" -> R.drawable.category_income
        else -> null
    }
}
