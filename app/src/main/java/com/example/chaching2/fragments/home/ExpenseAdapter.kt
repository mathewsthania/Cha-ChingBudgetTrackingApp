package com.example.chaching2.fragments.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.chaching2.Category
import com.example.chaching2.R
import com.example.chaching2.data.model.Transaction
import com.example.chaching2.mapCategoryIconStringToResId

class ExpenseAdapter(
    private val context: android.content.Context,
    private val expenses: List<Transaction>,
    private val userCategories: List<Category>
) :
    RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder>() {

    inner class ExpenseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val categoryIcon: ImageView = itemView.findViewById(R.id.expenseCategoryIcon)
        val categoryName: TextView = itemView.findViewById(R.id.expenseCategoryName)
        val currency: TextView = itemView.findViewById(R.id.expenseCurrency)
        val amount: TextView = itemView.findViewById(R.id.expenseAmount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.home_expense_item_list, parent, false)
        return ExpenseViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        val transaction = expenses[position]
        holder.categoryName.text = transaction.categoryName ?: "Unknown"
        val prefs = context.getSharedPreferences("user_settings", android.content.Context.MODE_PRIVATE)
        val selectedCurrency = prefs.getString("currency", "ZAR") ?: "ZAR"
        val formattedAmount = com.example.chaching2.fragments.profile.CurrencyConverter.format(transaction.amount, selectedCurrency)

        holder.amount.text = formattedAmount
        holder.currency.text = ""

        val userCategory = userCategories.find { it.categoryName == transaction.categoryName }

        val iconResId = userCategory?.iconResId
            ?: mapCategoryIconStringToResId(transaction.categoryName)  // fallback to default icons
            ?: R.drawable.category_choose_icon2

        holder.categoryIcon.setImageResource(iconResId)
    }

    override fun getItemCount(): Int = expenses.size
}