package com.example.chaching2.fragments.home

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.chaching2.R
import com.example.chaching2.activities.MainActivity
import com.example.chaching2.activities.NavBarTabs
import com.example.chaching2.data.viewmodel.TransactionViewModel
import com.example.chaching2.fragments.transactions.TransactionAdapter
import java.text.SimpleDateFormat
import java.util.*

class SearchFragment : Fragment() {

    private lateinit var fromDateTextView: TextView
    private lateinit var toDateTextView: TextView
    private lateinit var categoryDropdown: AutoCompleteTextView
    private lateinit var searchExpenseButton: LinearLayout
    private lateinit var resultsTextView: TextView
    private lateinit var recyclerView: RecyclerView

    private val transactionViewModel: TransactionViewModel by viewModels()
    private var userId: Long = 1L // Replace with actual logged-in user ID

    private val displayFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val parseFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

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

        val backButton = view.findViewById<LinearLayout>(R.id.backButton)

        backButton.setOnClickListener {
            (requireActivity() as? MainActivity)?.apply {
                setUpNavigation()
                setSelectedTab(NavBarTabs.HOME)
            }
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        transactionViewModel.getDistinctCategories().observe(viewLifecycleOwner) { categories ->
            try {
                if (categories.isNotEmpty()) {
                    val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, categories)
                    categoryDropdown.setAdapter(adapter)
                } else {
                    Log.e("SearchFragment", "No categories found")
                    Toast.makeText(requireContext(), "No categories found", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e("SearchFragment", "Error loading categories: ${e.message}")
            }
        }

        fromDateTextView.setOnClickListener { showDatePickerDialog(fromDateTextView) }
        toDateTextView.setOnClickListener { showDatePickerDialog(toDateTextView) }

        searchExpenseButton.setOnClickListener {
            val category = categoryDropdown.text.toString()
            val startDateStr = fromDateTextView.text.toString()
            val endDateStr = toDateTextView.text.toString()

            Log.e("SearchFragment", "Search initiated with category=$category, start=$startDateStr, end=$endDateStr")

            if (category.isNotEmpty() && startDateStr.isNotEmpty() && endDateStr.isNotEmpty()) {
                try {
                    val startMillis = parseFormat.parse(startDateStr)?.time ?: 0L
                    val endMillis = parseFormat.parse(endDateStr)?.time ?: 0L

                    transactionViewModel.getTransactionsByCategoryAndDateRange(
                        userId, category, startMillis.toString(), endMillis.toString()
                    ).observe(viewLifecycleOwner) { transactions ->
                        try {
                            if (transactions.isNotEmpty()) {
                                resultsTextView.visibility = View.GONE
                                recyclerView.adapter = TransactionAdapter(transactions)
                            } else {
                                resultsTextView.visibility = View.VISIBLE
                                resultsTextView.text = "No results found :("
                                recyclerView.adapter = TransactionAdapter(emptyList())
                            }
                        } catch (e: Exception) {
                            Log.e("SearchFragment", "Error processing transactions: ${e.message}")
                        }
                    }
                } catch (e: Exception) {
                    Log.e("SearchFragment", "Invalid date format: ${e.message}")
                    Toast.makeText(requireContext(), "Invalid date format", Toast.LENGTH_SHORT).show()
                }
            } else {
                Log.e("SearchFragment", "Search failed: Missing input fields")
                Toast.makeText(requireContext(), "Please fill in all fields", Toast.LENGTH_SHORT).show()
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
}