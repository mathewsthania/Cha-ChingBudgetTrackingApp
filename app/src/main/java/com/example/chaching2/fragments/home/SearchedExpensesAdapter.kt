package com.example.chaching2.fragments.home

import android.app.AlertDialog
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.chaching2.R
import com.example.chaching2.data.model.Transaction
import java.text.SimpleDateFormat
import java.util.*
import android.util.Base64
import androidx.core.content.ContentProviderCompat.requireContext

class SearchedExpensesAdapter(
    private val context: Context,
    private val transactions: List<Transaction>
) : RecyclerView.Adapter<SearchedExpensesAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val amountText: TextView = itemView.findViewById(R.id.expenseAmount)
        val categoryText: TextView = itemView.findViewById(R.id.expenseCategoryName)
        val dateText: TextView = itemView.findViewById(R.id.expenseDate)

        val attachedImage = itemView.findViewById<LinearLayout>(R.id.attachedReceiptBox)
        val receiptImageView: LinearLayout = itemView.findViewById(R.id.attachedReceiptBox)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.searched_expense_item, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = transactions.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val transaction = transactions[position]

        holder.attachedImage.setOnClickListener {
            Toast.makeText(context, "Clicked!", Toast.LENGTH_SHORT).show()
        }

        /*holder.receiptImageView.setOnClickListener {
            Log.d("Adapter", "Receipt box clicked at position $position")
            val base64 = transaction.receiptImage
            Log.d("Adapter", "Base64 string: $base64")
            Toast.makeText(context, "Clicked receipt at position $position", Toast.LENGTH_SHORT).show()

            if (base64.isNullOrEmpty()) {
                Log.d("Adapter", "No image found")
                Toast.makeText(context, "No image attached.", Toast.LENGTH_SHORT).show()
            } else {
                Log.d("Adapter", "Opening image dialog")
                showReceiptImageDialog(base64, holder.itemView.context)
            }
        }*/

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

    private fun showReceiptImageDialog(base64Image: String, viewContext: Context) {
        try {
            // Decode base64 image string
            val decodedBytes = Base64.decode(base64Image, Base64.DEFAULT)
            val bitmap = android.graphics.BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)

            // Create an ImageView to show in dialog
            val imageView = ImageView(viewContext).apply {
                setImageBitmap(bitmap)
                adjustViewBounds = true
                scaleType = ImageView.ScaleType.FIT_CENTER
            }

            // Show in AlertDialog
            AlertDialog.Builder(viewContext)
                .setTitle("Attached Receipt")
                .setView(imageView)
                .setPositiveButton("Close") { dialog, _ -> dialog.dismiss() }
                .show()
        } catch (e: Exception) {
            Toast.makeText(viewContext, "Failed to decode image.", Toast.LENGTH_SHORT).show()
            Log.e("Base64Decode", "Error decoding base64 image", e)
        }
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