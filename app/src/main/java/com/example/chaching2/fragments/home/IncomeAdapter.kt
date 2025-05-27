package com.example.chaching2.fragments.home

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.chaching2.Category
import com.example.chaching2.R
import com.example.chaching2.data.model.Transaction
import com.example.chaching2.fragments.profile.CurrencyConverter
import com.example.chaching2.mapCategoryIconStringToResId

class IncomeAdapter(
    private val context: Context,
    private val incomes: List<Transaction>,
    private val userCategories: List<Category>
) : RecyclerView.Adapter<IncomeAdapter.IncomeViewHolder>() {

    inner class IncomeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val categoryIcon: ImageView = itemView.findViewById(R.id.incomeCategoryIcon)
        val categoryName: TextView = itemView.findViewById(R.id.incomeCategoryName)
        val currency: TextView = itemView.findViewById(R.id.incomeCurrency)
        val amount: TextView = itemView.findViewById(R.id.incomeAmount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IncomeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.home_income_item_list, parent, false)
        return IncomeViewHolder(view)
    }

    override fun onBindViewHolder(holder: IncomeViewHolder, position: Int) {
        val transaction = incomes[position]
        holder.categoryName.text = transaction.categoryName ?: "Unknown"

        val prefs = context.getSharedPreferences("user_settings", Context.MODE_PRIVATE)
        val selectedCurrency = prefs.getString("currency", "ZAR") ?: "ZAR"
        val formattedAmount = CurrencyConverter.format(transaction.amount, selectedCurrency)

        holder.amount.text = formattedAmount
        holder.currency.text = ""

        val userCategory = userCategories.find { it.categoryName == transaction.categoryName }

        val iconResId = userCategory?.iconResId
            ?: mapCategoryIconStringToResId(transaction.categoryName)
            ?: R.drawable.category_income // fallback to default income icon

        holder.categoryIcon.setImageResource(iconResId)
    }

    override fun getItemCount(): Int = incomes.size
}