package com.example.chaching2.fragments.overview

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.chaching2.R
import com.example.chaching2.data.model.MonthlyBudget



class MonthlyBudgetAdapter(private val budgets: List<MonthlyBudget>) : RecyclerView.Adapter<MonthlyBudgetAdapter.MonthlyBudgetViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MonthlyBudgetViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.fragment_item_budget, parent, false)
        return MonthlyBudgetViewHolder(view)
    }

    override fun onBindViewHolder(holder: MonthlyBudgetViewHolder, position: Int) {
        val budget = budgets[position]
        /*holder.categoryTextView.text = "Category: ${budget.category}" // Replace with category name
        holder.minSpendTextView.text = "Min Spend: ${budget.minAmount}"*/


        /*holder.deadlineTextView.text = "Deadline: ${Date(budget.deadline).toString()}"*/
    }

    override fun getItemCount(): Int = budgets.size

    inner class MonthlyBudgetViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        /*val categoryTextView: TextView = view.findViewById(R.id.tvCategory)
        val minSpendTextView: TextView = view.findViewById(R.id.tvMinMax)*/

        val deadlineTextView: TextView = view.findViewById(R.id.tvDeadline)
    }
}
