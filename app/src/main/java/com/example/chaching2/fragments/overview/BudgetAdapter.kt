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
        val category: TextView = itemView.findViewById(R.id.tvCategory)
        val minAmount: TextView = itemView.findViewById(R.id.tvMinAmount)
        val maxAmount: TextView = itemView.findViewById(R.id.tvMaxAmount)
        val deadline: TextView = itemView.findViewById(R.id.tvDeadline)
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

        holder.deadline.text = "Deadline: " +
                SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(budget.deadline))

        holder.btnDelete.setOnClickListener {
            onDeleteClicked(budget)
        }

        val overlay = holder.itemView.findViewById<View>(R.id.backgroundOverlay)
        val context = holder.itemView.context
        val currentTime = System.currentTimeMillis()

        if (budget.deadline < currentTime) {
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