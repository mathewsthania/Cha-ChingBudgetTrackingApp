package com.example.chaching2.fragments.home

import android.app.AlertDialog
import android.content.Context
import android.util.Log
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
import android.widget.Toast

class SearchedExpensesAdapter(
    private val context: Context,
    private val transactions: List<Transaction>
) : RecyclerView.Adapter<SearchedExpensesAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val amountText: TextView = itemView.findViewById(R.id.expenseAmount)
        val categoryText: TextView = itemView.findViewById(R.id.expenseCategoryName)
        val dateText: TextView = itemView.findViewById(R.id.expenseDate)

        val attachedReceiptButton: LinearLayout = itemView.findViewById(R.id.attachedReceiptButton)
        val attatchedRecieptBox: LinearLayout = itemView.findViewById(R.id.attatchedRecieptBox)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.searched_expense_item, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = transactions.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val transaction = transactions[position]

        holder.attatchedRecieptBox.isClickable = true
        holder.attatchedRecieptBox.isFocusable = false
        holder.attatchedRecieptBox.setOnClickListener {
            AlertDialog.Builder(context)
                .setTitle("Test Dialog")
                .setMessage("Button clicked successfully!")
                .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
                .show()
        }

        // Format the amount
        holder.amountText.text = "R${transaction.amount}"

        // Format the category (use a fallback value if the category is null)
        holder.categoryText.text = transaction.categoryName ?: "Unknown"

        // Format the date (assuming 'transaction.date' is a Long timestamp)
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val formattedDate = dateFormat.format(Date(transaction.date)) // convert the date to a string format
        holder.dateText.text = formattedDate

        // Apply styles to the item based on the category (Optional, depending on your design)
        val categoryKey = transaction.categoryName ?: "default"

        val (bgColorRes, textColorRes) = categoryColorMap[categoryKey] ?: categoryColorMap["default"]!!
        val iconRes = categoryIconMap[categoryKey] ?: categoryIconMap["default"]!!

        // Apply background color and text color
        val itemView = holder.itemView
        itemView.findViewById<LinearLayout>(R.id.searchedExpenseItemContainer)
            .setBackgroundResource(bgColorRes)

        itemView.findViewById<TextView>(R.id.expenseCategoryName)
            .setTextColor(ContextCompat.getColor(context, textColorRes))

        itemView.findViewById<TextView>(R.id.expenseAmount)
            .setTextColor(ContextCompat.getColor(context, textColorRes))

        itemView.findViewById<LinearLayout>(R.id.expenseCategoryIcon)
            .setBackgroundResource(iconRes)
    }

    private fun showImageDialog(context: Context, imageUrl: String) {
        val dialog = android.app.Dialog(context)
        dialog.setContentView(R.layout.dialog_image_viewer)

        val imageView = dialog.findViewById<android.widget.ImageView>(R.id.dialogImageView)

        // Use your preferred image loading lib, e.g. Glide or Picasso
        // Here, Glide example:
        com.bumptech.glide.Glide.with(context)
            .load(imageUrl)
            .into(imageView)

        dialog.show()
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
}