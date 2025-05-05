package com.example.chaching2.fragments.overview

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.chaching2.R
import com.example.chaching2.data.model.MonthlyBudget
import com.example.chaching2.data.viewmodel.MonthlyBudgetViewModel
import com.example.chaching2.data.viewmodel.TransactionViewModel
import java.time.Month
import java.util.Calendar

class AddBudgetFragment : Fragment() {

    private lateinit var categorySpinner: Spinner
    private lateinit var etMinAmount: EditText
    private lateinit var etMaxAmount: EditText
    private lateinit var tvDeadline: TextView
    private lateinit var btnSave: Button

    private val monthlyBudgetViewModel: MonthlyBudgetViewModel by viewModels()
    private val transactionViewModel: TransactionViewModel by viewModels()

    private var selectedCategoryId: Long = -1L
    private var selectedCategoryName: String = ""
    private var selectedDeadlineMonth: Month? = null
    private val userId: Long = 1L // Replace with actual logic to fetch user ID

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_add_budget, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        categorySpinner = view.findViewById(R.id.spinnerCategory)
        etMinAmount = view.findViewById(R.id.etMinAmount)
        etMaxAmount = view.findViewById(R.id.etMaxAmount)
        tvDeadline = view.findViewById(R.id.tvDeadline)
        btnSave = view.findViewById(R.id.btnSaveBudget)

        setupCategorySpinner()  // Now this will be populated dynamically
        setupDeadlinePicker()

        btnSave.setOnClickListener {
            saveBudget()
        }
    }

    private fun setupCategorySpinner() {
        // Observe the categories from the Transaction table
        transactionViewModel.getDistinctCategories().observe(viewLifecycleOwner) { categories ->
            if (categories.isNotEmpty()) {
                val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categories)
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                categorySpinner.adapter = adapter

                categorySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(
                        parent: AdapterView<*>?, view: View?, position: Int, id: Long
                    ) {
                        selectedCategoryName = categories[position]
                        // Here, instead of using position.toLong(), fetch the actual category ID
                        // For example, you might need to query the Transaction table to get the ID of the selected category
                        selectedCategoryId = getCategoryIdByName(categories[position])
                    }

                    override fun onNothingSelected(parent: AdapterView<*>?) {}
                }
            }
        }
    }


    private fun setupDeadlinePicker() {
        tvDeadline.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(requireContext(), { _, year, month, _ ->
                // Convert the Month enum to Int (ordinal) before assigning it to month
                selectedDeadlineMonth = Month.values()[month]
                tvDeadline.text = selectedDeadlineMonth.toString()

                // Store the month as Int in the model (month.ordinal gives the position)
                // Month ordinal starts at 0 for January
                val monthInt = selectedDeadlineMonth?.ordinal ?: -1  // Handle null with a default value
                selectedDeadlineMonth = Month.of(monthInt + 1)  // Correct conversion, `Month` is 1-based
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }
    }


    private fun getCategoryIdsForCategories(categories: List<String>): List<Long> {
        // This function should return the category IDs corresponding to the category names
        val categoryIds = mutableListOf<Long>()
        // You may need to fetch the category IDs from your Transaction table here
        // This is just a placeholder; replace it with your actual logic
        for (category in categories) {
            val categoryId = getCategoryIdFromCategoryName(category) // Fetch category ID from DB based on category name
            categoryIds.add(categoryId)
        }
        return categoryIds
    }

    private fun getCategoryIdByName(categoryName: String): Long {
        // Replace this with your actual query logic
        // This is just a placeholder to demonstrate that you should retrieve the category ID
        return when (categoryName) {
            "Housing" -> 1L
            "Groceries" -> 2L
            "Transport" -> 3L
            "Entertainment" -> 4L
            else -> -1L  // Default or error case
        }
    }

    private fun getCategoryIdFromCategoryName(categoryName: String): Long {
        // Logic to fetch the category ID from the database based on category name
        // This is just a placeholder method; replace with your actual logic
        return 1L // Placeholder: Replace with your actual category ID lookup
    }

    private fun saveBudget() {
        val min = etMinAmount.text.toString().toDoubleOrNull()
        val max = etMaxAmount.text.toString().toDoubleOrNull()

        if (min == null || max == null || selectedDeadlineMonth == null) {
            Toast.makeText(requireContext(), "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return
        }

        // Convert selectedDeadlineMonth to an Int (ordinal)
        val monthInt = selectedDeadlineMonth?.ordinal ?: -1 // Default to -1 if null, handle accordingly

        val newBudget = MonthlyBudget(
            userId = userId,
            categoryId = selectedCategoryId,
            category = selectedCategoryName,
            minAmount = min,
            maxAmount = max,
            month = monthInt // Store the month as Int (ordinal)
        )

        monthlyBudgetViewModel.insertMonthlyBudget(newBudget)
        Toast.makeText(requireContext(), "Budget saved", Toast.LENGTH_SHORT).show()
    }
}