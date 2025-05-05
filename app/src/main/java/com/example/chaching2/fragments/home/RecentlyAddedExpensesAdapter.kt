package com.example.chaching2.fragments.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.chaching2.R
import com.example.chaching2.data.model.Transaction

class RecentlyAddedExpensesAdapter(
    private val expenseList: List<Transaction>
) : RecyclerView.Adapter<RecentlyAddedExpensesAdapter.ExpenseViewHolder>()
{

    class ExpenseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val categoryIcon: ImageView = itemView.findViewById(R.id.expenseCategoryIcon)
        val categoryName: TextView = itemView.findViewById(R.id.expenseCategoryName)
        val currencySymbol: TextView = itemView.findViewById(R.id.expenseCurrency)
        val amount: TextView = itemView.findViewById(R.id.expenseAmount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.home_expense_item_list, parent, false)
        return ExpenseViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        val expense = expenseList[position]

        /*holder.categoryName.text = expense.categoryName
        holder.amount.text = String.format("%.2f", expense.amount)

        // Set icon based on category
        val iconResId = when (expense.categoryName.lowercase()) {
            "housing" -> R.drawable.category_housing
            "food" -> R.drawable.category_food_and_groceries
            "transport" -> R.drawable.category_transportation
            else -> R.drawable.category_choose_icon
        }
        holder.categoryIcon.setImageResource(iconResId)*/
    }

    override fun getItemCount(): Int {
        return expenseList.size
    }
}