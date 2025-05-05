package com.example.chaching2.fragments.transactions

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.chaching2.R
import com.example.chaching2.data.model.Transaction

class TransactionAdapter(private val transactions: List<Transaction>) :
    RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    class TransactionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val amountText: TextView = itemView.findViewById(R.id.expenseAmount) // Correct ID for amount
        val dateText: TextView = itemView.findViewById(R.id.expenseDate) // Correct ID for date
        val categoryText: TextView = itemView.findViewById(R.id.expenseCategoryName) // Correct ID for category
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.searched_expense_item, parent, false)
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val transaction = transactions[position]
        holder.amountText.text = "Amount: ${transaction.amount}"
        holder.dateText.text = "Date: ${transaction.date}"
        holder.categoryText.text = "Category: ${transaction.categoryName}"
    }

    override fun getItemCount(): Int = transactions.size
}