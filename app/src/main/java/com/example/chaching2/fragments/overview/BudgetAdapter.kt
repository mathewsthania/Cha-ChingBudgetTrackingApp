package com.example.chaching2.fragments.overview

import com.example.chaching2.R
import java.text.SimpleDateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.chaching2.data.model.MonthlyBudget
import com.example.chaching2.fragments.profile.CurrencyConverter
import java.util.Date
import java.util.Locale

class BudgetAdapter(private val budgets: List<MonthlyBudget>,
                    private val onDeleteClicked: (MonthlyBudget) -> Unit,
                    private val currency: String
): RecyclerView.Adapter<BudgetAdapter.BudgetViewHolder>() {

    inner class BudgetViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val category: TextView = itemView.findViewById(R.id.budgetCategory)
        val minAmount: TextView = itemView.findViewById(R.id.budgetMinAmount)
        val maxAmount: TextView = itemView.findViewById(R.id.budgetMaxAmount)
        val startDate: TextView = itemView.findViewById(R.id.budgetStartDate)
        val endDate : TextView = itemView.findViewById(R.id.budgetEndDate)
        val btnDelete: ImageView = itemView.findViewById<ImageView>(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BudgetViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_budget, parent, false)
        return BudgetViewHolder(view)
    }

    override fun onBindViewHolder(holder: BudgetViewHolder, position: Int) {
        val budget = budgets[position]
        holder.category.text = budget.categoryName

        val symbol = getCurrencySymbol(currency)
        holder.minAmount.text = "Min: ${CurrencyConverter.format(budget.minAmount, currency)}"
        holder.maxAmount.text = "Max: ${CurrencyConverter.format(budget.maxAmount, currency)}"

        val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

        holder.startDate.text = "Start: ${dateFormat.format(Date(budget.startDate))}"
        holder.endDate.text = "End: ${dateFormat.format(Date(budget.endDate))}"

        holder.btnDelete.setOnClickListener {
            onDeleteClicked(budget)
        }

        val overlay = holder.itemView.findViewById<View>(R.id.backgroundOverlay)
        val context = holder.itemView.context
        val currentTime = System.currentTimeMillis()

        if (budget.endDate < currentTime) {
            overlay.setBackgroundColor(ContextCompat.getColor(context, R.color.budget_expired))
            overlay.alpha = 0.6f // Optional: make the red overlay semi-transparent
        } else {
            overlay.setBackgroundColor(ContextCompat.getColor(context, android.R.color.transparent))
        }
    }

    private fun getCurrencySymbol(code: String): String {
        return when (code) {
            "USD" -> "$"
            "INR" -> "₹"
            "EUR" -> "€"
            "GBP" -> "£"
            else -> "$" // Default fallback
        }
    }

    override fun getItemCount(): Int = budgets.size
}