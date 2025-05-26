package com.example.chaching2.fragments.transactions

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.chaching2.R
import java.text.SimpleDateFormat
import com.example.chaching2.data.model.Transaction
import com.example.chaching2.fragments.profile.CurrencyConverter
import com.example.chaching2.mapCategoryIconStringToResId
import java.util.Date
import java.util.Locale

class TransactionAdapter(
    private val transactions: List<Transaction>,
    private val userCategoryIconMap: Map<String, Int>,
    private val listener: OnReceiptClickListener,
    private val currencyCode: String // <-- NEW
) : RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    interface OnReceiptClickListener {
        fun onReceiptClick(transaction: Transaction)
    }

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    class TransactionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val amountText: TextView = itemView.findViewById(R.id.expenseAmount) // Correct ID for amount
        val dateText: TextView = itemView.findViewById(R.id.expenseDate) // Correct ID for date
        val categoryText: TextView = itemView.findViewById(R.id.expenseCategoryName) // Correct ID for category
        val categoryIcon: View = itemView.findViewById(R.id.expenseCategoryIcon)
        val attachedReceiptBox: View = itemView.findViewById(R.id.attachedReceiptBox)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.searched_expense_item, parent, false)
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val transaction = transactions[position]
        val formattedDate = dateFormat.format(Date(transaction.date))

        holder.amountText.text = CurrencyConverter.format(transaction.amount ?: 0.0, currencyCode)
        holder.dateText.text = "Date: $formattedDate"
        holder.categoryText.text = "${transaction.categoryName}"

        val iconResId = mapCategoryIconStringToResId(transaction.categoryName)
            ?: userCategoryIconMap[transaction.categoryName] // check user-defined ones
            ?: R.drawable.category_choose_icon2

        holder.categoryIcon.setBackgroundResource(iconResId)

        // Set click listener on the attachedReceiptBox
        holder.attachedReceiptBox.setOnClickListener {
            listener.onReceiptClick(transaction)
        }
    }

    override fun getItemCount(): Int = transactions.size
}