package com.example.chaching2.fragments.home

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.Dialog
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.chaching2.R
import com.example.chaching2.activities.MainActivity
import com.example.chaching2.activities.NavBarTabs
import com.example.chaching2.data.model.Transaction
import com.example.chaching2.data.model.UserCategory
import com.example.chaching2.fragments.transactions.TransactionAdapter
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.*
import android.util.Base64
import com.google.firebase.firestore.FirebaseFirestore
import android.content.Context
import com.example.chaching2.fragments.profile.CurrencyConverter

class SearchFragment : Fragment() {

    private fun getUserCurrency(): String {
        val prefs = requireContext().getSharedPreferences("user_settings", Context.MODE_PRIVATE)
        return prefs.getString("currency", "ZAR") ?: "ZAR"
    }

    private lateinit var fromDateTextView: TextView
    private lateinit var toDateTextView: TextView
    private lateinit var categoryDropdown: AutoCompleteTextView
    private lateinit var searchExpenseButton: LinearLayout
    private lateinit var resultsTextView: TextView
    private lateinit var recyclerView: RecyclerView

    private lateinit var loadingAnimation: ImageView

    private lateinit var viewTotalsButton: Button

    private val userCategoryIconMap = mutableMapOf<String, Int>()

    private val userId: String
        get() = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    private val displayFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val parseFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    // Use a mutable list so we can add new categories dynamically
    private val allCategories = mutableListOf<String>()
    private val defaultCategories = listOf("Food & Groceries", "Housing", "Transportation", "Healthcare", "Savings", "Lifestyle", "Entertainment","Income")
    private val userAddedCategories = mutableListOf<String>()

    private lateinit var categoryAdapter: ArrayAdapter<String>

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_search, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        fromDateTextView = view.findViewById(R.id.fromDateTextView)
        toDateTextView = view.findViewById(R.id.toDateTextView)
        categoryDropdown = view.findViewById(R.id.category_dropdown)
        searchExpenseButton = view.findViewById(R.id.searchExpenseButton)
        resultsTextView = view.findViewById(R.id.results_tv)
        recyclerView = view.findViewById(R.id.searchedExpensesRecyclerView)

        viewTotalsButton = view.findViewById(R.id.viewTotalsButton)

        loadingAnimation = view.findViewById(R.id.loadingAnimation)
        Glide.with(this).asGif().load(R.drawable.loading).into(loadingAnimation)

        loadingAnimation.visibility = View.GONE

        // viewing category totals
        viewTotalsButton.setOnClickListener {
            val start = fromDateTextView.text.toString()
            val end = toDateTextView.text.toString()

            if (start.isEmpty() || end.isEmpty()) {
                Toast.makeText(requireContext(), "Please select a date range", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            try {
                val startMillis = parseFormat.parse(start)?.time ?: 0L
                val endMillis = parseFormat.parse(end)?.time ?: 0L

                fetchCategoryTotals(startMillis, endMillis)

            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Invalid date format", Toast.LENGTH_SHORT).show()
            }
        }

        val backButton = view.findViewById<LinearLayout>(R.id.backButton)

        backButton.setOnClickListener {
            (requireActivity() as? MainActivity)?.apply {
                setUpNavigation()
                setSelectedTab(NavBarTabs.HOME)
            }
        }

        categoryDropdown.setOnClickListener { categoryDropdown.showDropDown() }

        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        loadUserAddedCategories {
            // Build allCategories list: "All" + default + userAdded
            allCategories.clear()
            allCategories.add("All")
            allCategories.addAll(defaultCategories)
            allCategories.addAll(userAddedCategories)

            // Setup adapter with combined list
            categoryAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, allCategories)
            categoryDropdown.setAdapter(categoryAdapter)
            categoryDropdown.setText("All", false)
        }

        fromDateTextView.setOnClickListener { showDatePickerDialog(fromDateTextView) }
        toDateTextView.setOnClickListener { showDatePickerDialog(toDateTextView) }

        searchExpenseButton.setOnClickListener {
            val selectedCategory = categoryDropdown.text.toString().trim()
            val categoryForQuery = if (selectedCategory.isEmpty() || selectedCategory.equals("All", ignoreCase = true)) null else selectedCategory

            val startDateStr = fromDateTextView.text.toString()
            val endDateStr = toDateTextView.text.toString()

            // Validate dates only (category is optional)
            if (startDateStr.isEmpty() || endDateStr.isEmpty()) {
                Toast.makeText(requireContext(), "Please select both From and To dates", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            try {
                val startMillis = parseFormat.parse(startDateStr)?.time ?: 0L
                val endMillis = parseFormat.parse(endDateStr)?.time ?: 0L

                // Query Firebase with optional category filter
                queryTransactionsFromFirebase(
                    category = categoryForQuery,
                    startMillis = startMillis,
                    endMillis = endMillis
                )

            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Invalid date format", Toast.LENGTH_SHORT).show()
                Log.e("SearchFragment", "Date parsing error: ${e.message}")
            }
        }
    }

    private fun showDatePickerDialog(targetView: TextView) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePicker = DatePickerDialog(requireContext(), { _, selectedYear, selectedMonth, selectedDay ->
            val selectedDate = Calendar.getInstance()
            selectedDate.set(selectedYear, selectedMonth, selectedDay)
            targetView.text = displayFormat.format(selectedDate.time)
        }, year, month, day)

        datePicker.show()
    }

    private fun fetchCategoryTotals(startMillis: Long, endMillis: Long) {
        loadingAnimation.visibility = View.VISIBLE

        val db = FirebaseFirestore.getInstance()
        db.collection("transactions")
            .document(userId)
            .collection("user_transactions")
            .whereGreaterThanOrEqualTo("date", startMillis)
            .whereLessThanOrEqualTo("date", endMillis)
            .get()
            .addOnSuccessListener { documents ->
                loadingAnimation.visibility = View.GONE
                val categoryTotals = mutableMapOf<String, Double>()

                for (doc in documents) {
                    val txn = doc.toObject(Transaction::class.java)
                    if (txn.type == "Expense") {
                        val category = txn.categoryName ?: "Unknown"
                        val amount = txn.amount ?: 0.0
                        categoryTotals[category] = categoryTotals.getOrDefault(category, 0.0) + amount
                    }
                }

                if (categoryTotals.isNotEmpty()) {
                    showCategoryTotalsDialog(categoryTotals)
                } else {
                    Toast.makeText(requireContext(), "No transactions found", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { error ->
                loadingAnimation.visibility = View.GONE
                Toast.makeText(requireContext(), "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showCategoryTotalsDialog(categoryTotals: Map<String, Double>) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_category_totals, null)

        val totalsTextView = dialogView.findViewById<TextView>(R.id.totalsText)
        val okButton = dialogView.findViewById<Button>(R.id.okButton)

        val userCurrency = getUserCurrency()
        val message = categoryTotals.entries.joinToString("\n") { (category, total) ->
            "$category: ${CurrencyConverter.format(total, userCurrency)}"
        }
        totalsTextView.text = message

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        okButton.setOnClickListener {
            dialog.dismiss()
        }

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
    }

    private fun queryTransactionsFromFirebase(category: String?, startMillis: Long, endMillis: Long) {
        loadingAnimation.visibility = View.VISIBLE

        val db = FirebaseFirestore.getInstance()
        db.collection("transactions")
            .document(userId)
            .collection("user_transactions")
            .whereGreaterThanOrEqualTo("date", startMillis)
            .whereLessThanOrEqualTo("date", endMillis)
            .get()
            .addOnSuccessListener { documents ->
                val transactionList = mutableListOf<Transaction>()
                for (doc in documents) {
                    val transaction = doc.toObject(Transaction::class.java)
                    if (category == null || transaction.categoryName.equals(category, ignoreCase = true)) {
                        transactionList.add(transaction)
                    }
                }

                loadingAnimation.visibility = View.GONE

                val userCurrency = getUserCurrency()

                val adapter = TransactionAdapter(
                    transactionList,
                    userCategoryIconMap,
                    object : TransactionAdapter.OnReceiptClickListener {
                        override fun onReceiptClick(transaction: Transaction) {
                            if (!transaction.receiptImage.isNullOrEmpty()) {
                                showCustomReceiptDialog(transaction.receiptImage!!)
                            } else {
                                Toast.makeText(requireContext(), "No receipt attached", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    userCurrency // 👈 pass the currency here
                )

                if (transactionList.isNotEmpty()) {
                    resultsTextView.visibility = View.GONE
                    recyclerView.adapter = adapter
                } else {
                    resultsTextView.visibility = View.VISIBLE
                    resultsTextView.text = "No results found :("
                    recyclerView.adapter = adapter
                }
            }
            .addOnFailureListener { error ->
                loadingAnimation.visibility = View.GONE
                Toast.makeText(requireContext(), "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                Log.e("SearchFragment", "Firestore query failed: ${error.message}")
            }
    }

    private fun loadUserAddedCategories(onComplete: () -> Unit) {
        val db = FirebaseFirestore.getInstance()
        db.collection("user_categories")
            .document(userId)
            .collection("categories")
            .get()
            .addOnSuccessListener { documents ->
                userAddedCategories.clear()
                userCategoryIconMap.clear()

                for (document in documents) {
                    val category = document.toObject(UserCategory::class.java)
                    if (!category.categoryName.isNullOrEmpty()) {
                        userAddedCategories.add(category.categoryName!!)
                        userCategoryIconMap[category.categoryName!!] = category.iconResId
                    }
                }

                onComplete()
            }
            .addOnFailureListener {
                onComplete()
                Toast.makeText(requireContext(), "Failed to load user categories", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showCustomReceiptDialog(receiptImageBase64: String) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_receipt_image, null)

        val imageView = dialogView.findViewById<ImageView>(R.id.receiptImageView)

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        if (receiptImageBase64.isNotEmpty()) {
            val imageBytes = Base64.decode(receiptImageBase64, Base64.DEFAULT)
            val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
            imageView.setImageBitmap(bitmap)
            imageView.visibility = View.VISIBLE

        } else {
            imageView.visibility = View.GONE
        }
        dialog.show()
    }
}