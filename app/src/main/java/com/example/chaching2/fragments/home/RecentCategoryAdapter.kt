package com.example.chaching.fragments.home

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.chaching2.Category
import com.example.chaching2.R

class RecentCategoryAdapter(
    private val context: Context,
    private val recentCategories: List<Category>
) : RecyclerView.Adapter<RecentCategoryAdapter.CategoryViewHolder>() {

    private val mainCategoryColorMap = mapOf(
        "Housing" to Pair(R.drawable.category_item_background_housing, R.color.category_item_text_orange),
        "Groceries" to Pair(R.drawable.category_item_background_food_and_groceries, R.color.category_item_text_pink),
        "Healthcare" to Pair(R.drawable.category_item_background_healthcare, R.color.category_item_text_green),
        "Savings" to Pair(R.drawable.category_item_background_savings, R.color.category_item_text_pink),
        "Entertainment and Leisure" to Pair(R.drawable.category_item_background_housing, R.color.category_item_text_orange),
        "Transportation" to Pair(R.drawable.category_item_background_healthcare, R.color.category_item_text_green),
        "Lifestyle" to Pair(R.drawable.category_item_background_lifestyle, R.color.category_item_text_yellow),
        "Income" to Pair(R.drawable.category_item_background_housing, R.color.category_item_text_orange)
    )

    inner class CategoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.home_category_list_item, parent, false)
        return CategoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val category = recentCategories[position]

        val container = holder.itemView.findViewById<LinearLayout>(R.id.homeCategoryItem)
        val icon = holder.itemView.findViewById<ImageView>(R.id.categoryIcon)
        val text = holder.itemView.findViewById<TextView>(R.id.categoryName)

        if (mainCategoryColorMap.containsKey(category.categoryName)) {
            // Main category -> use main color and icon
            val (bgRes, textColorRes) = mainCategoryColorMap[category.categoryName]!!
            container.setBackgroundResource(bgRes)
            text.setTextColor(ContextCompat.getColor(context, textColorRes))
        } else {
            // Custom category -> always use default background and default text color
            container.setBackgroundResource(R.drawable.category_item_background_income)
            text.setTextColor(ContextCompat.getColor(context, R.color.category_item_text_default))
        }

        icon.setImageResource(category.iconResId)
        text.text = category.categoryName
    }

    override fun getItemCount(): Int {
        return recentCategories.size
    }
}