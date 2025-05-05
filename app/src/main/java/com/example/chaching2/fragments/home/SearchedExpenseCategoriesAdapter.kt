package com.example.chaching2.fragments.home

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.chaching2.R
import com.example.chaching2.data.model.Transaction
import java.text.SimpleDateFormat
import java.util.*

class SearchedExpenseCategoriesAdapter(
    private val context: Context,
    private val expenses: List<Transaction>
) : RecyclerView.Adapter<SearchedExpenseCategoriesAdapter.ExpenseViewHolder>() {

    class ExpenseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.searched_expense_category_item, parent, false)
        return ExpenseViewHolder(view)
    }

    override fun getItemCount(): Int = expenses.size

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        val expense = expenses[position]
        val categoryKey = if (categoryColorMap.containsKey(expense.categoryName)) expense.categoryName else "default"

        val (bgColorRes, textColorRes) = categoryColorMap[categoryKey]!!
        val iconRes = categoryIconMap[categoryKey] ?: categoryIconMap["default"]!!
        val paperclipIconRes = receiptIconMap[categoryKey] ?: receiptIconMap["default"]!!

        val itemView = holder.itemView

        // Convert the Long date to a formatted string
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val formattedDate = dateFormat.format(Date(expense.date))

        // Set the formatted date in the TextView
        itemView.findViewById<TextView>(R.id.expenseDate).text = formattedDate
        itemView.findViewById<TextView>(R.id.expenseCategoryName).text = expense.categoryName
        itemView.findViewById<TextView>(R.id.expenseAmount).text = expense.amount.toString()

        // Apply styles
        itemView.findViewById<LinearLayout>(R.id.searchedExpenseItemContainer)
            .setBackgroundResource(bgColorRes)

        itemView.findViewById<LinearLayout>(R.id.expenseLine)
            .setBackgroundColor(ContextCompat.getColor(context, textColorRes))

        itemView.findViewById<TextView>(R.id.expenseCategoryName)
            .setTextColor(ContextCompat.getColor(context, textColorRes))

        itemView.findViewById<TextView>(R.id.expenseAmount)
            .setTextColor(ContextCompat.getColor(context, textColorRes))

        itemView.findViewById<TextView>(R.id.expenseCurrency)
            .setTextColor(ContextCompat.getColor(context, textColorRes))

        itemView.findViewById<LinearLayout>(R.id.expenseCategoryIcon)
            .setBackgroundResource(iconRes)
    }

    // Category-to-style mappings (can be moved elsewhere)
    private val categoryColorMap = mapOf(
        "Housing" to Pair(R.drawable.category_item_background_housing, R.color.category_item_text_orange),
        "Groceries" to Pair(R.drawable.category_item_background_food_and_groceries, R.color.category_item_text_pink),
        "Transport" to Pair(R.drawable.category_item_background_healthcare, R.color.category_item_text_green),
        "default" to Pair(R.drawable.category_item_background_income, R.color.category_item_text_default)
    )

    private val categoryIconMap = mapOf(
        "Housing" to R.drawable.category_housing,
        "Groceries" to R.drawable.category_food_and_groceries,
        "Transport" to R.drawable.category_transportation,
        "default" to R.drawable.category_entertainment_and_leisure
    )

    private val receiptIconMap = mapOf(
        "Housing" to R.drawable.paperclip_icon_orange,
        "Groceries" to R.drawable.paperclip_icon_pink,
        "Transport" to R.drawable.paperclip_icon_green,
        "default" to R.drawable.paperclip_icon_blue
    )
}