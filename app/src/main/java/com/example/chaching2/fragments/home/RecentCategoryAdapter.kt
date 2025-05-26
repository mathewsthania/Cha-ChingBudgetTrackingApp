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
        "Food & Groceries" to Pair(R.drawable.category_item_background_food_and_groceries, R.color.searched_expense_item_text_food),
        "Savings" to Pair(R.drawable.category_item_background_savings, R.color.searched_expense_item_text_savings),
        "Housing" to Pair(R.drawable.category_item_background_housing, R.color.searched_expense_item_text_housing),
        "Healthcare" to Pair(R.drawable.category_item_background_healthcare, R.color.searched_expense_item_text_healthcare),
        "Entertainment and Leisure" to Pair(R.drawable.category_item_background_entertainment_and_leisure, R.color.searched_expense_item_text_entertainment),
        "Transportation" to Pair(R.drawable.category_item_background_transport, R.color.searched_expense_item_text_transport),
        "Lifestyle" to Pair(R.drawable.category_item_background_lifestyle, R.color.searched_expense_item_text_lifestyle),
        "Income" to Pair(R.drawable.category_item_background_income, R.color.searched_expense_item_text_income)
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
            container.setBackgroundResource(R.drawable.category_item_background_default)
            text.setTextColor(ContextCompat.getColor(context, R.color.searched_expense_item_text_default))
        }

        icon.setImageResource(category.iconResId)
        text.text = category.categoryName
    }

    override fun getItemCount(): Int {
        return recentCategories.size
    }
}