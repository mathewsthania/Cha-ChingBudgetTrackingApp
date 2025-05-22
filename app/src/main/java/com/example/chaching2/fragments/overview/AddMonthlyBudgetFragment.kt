package com.example.chaching2.fragments.overview

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.chaching2.R
import com.example.chaching2.activities.MainActivity
import com.example.chaching2.activities.NavBarTabs
import com.example.chaching2.data.model.MonthlyBudget
import com.example.chaching2.data.viewmodel.MonthlyBudgetViewModel
import com.example.chaching2.data.viewmodel.TransactionViewModel
import java.util.Calendar

class AddMonthlyBudgetFragment : Fragment(R.layout.fragment_add_monthly_budget) {

    private lateinit var categorySpinner: Spinner
    private lateinit var etMinAmount: EditText
    private lateinit var etMaxAmount: EditText
    private lateinit var tvDeadline: TextView
    private lateinit var backButton: ImageButton
    private lateinit var btnSave: Button

    private val monthlyBudgetViewModel: MonthlyBudgetViewModel by viewModels()
    private val transactionViewModel: TransactionViewModel by viewModels()

    private var selectedCategoryId: Long = -1L
    private var selectedCategoryName: String = ""
    private var selectedMonthInt: Int = -1 // 0-based index for months (0 = January)
    private val userId: Long = 1L // Replace with actual logic to fetch user ID

    override fun onResume() {
        super.onResume()
        (activity as? MainActivity)?.showNavigation(false)
    }

    override fun onStop() {
        super.onStop()
        (activity as? MainActivity)?.showNavigation(true)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        categorySpinner = view.findViewById(R.id.spinnerCategory)
        etMinAmount = view.findViewById(R.id.etMinAmount)
        etMaxAmount = view.findViewById(R.id.etMaxAmount)
        tvDeadline = view.findViewById(R.id.tvDeadline)
        backButton = view.findViewById(R.id.BackToDashboardButton)
        btnSave = view.findViewById(R.id.btnSaveBudget)

        setupCategorySpinner()
        setupDeadlinePicker()

        btnSave.setOnClickListener {
            saveBudget()
        }

        backButton.setOnClickListener {
            (requireActivity() as? MainActivity)?.apply {
                setUpNavigation()
                setSelectedTab(NavBarTabs.OVERVIEW)
            }
        }
    }

    private fun setupCategorySpinner() {
        transactionViewModel.getDistinctCategories().observe(viewLifecycleOwner) { categories ->
            if (categories.isNotEmpty()) {
                val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categories)
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                categorySpinner.adapter = adapter

                categorySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                        selectedCategoryName = categories[position]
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
                val monthNames = arrayOf(
                    "January", "February", "March", "April", "May", "June",
                    "July", "August", "September", "October", "November", "December"
                )

                selectedMonthInt = month // Save for storage
                tvDeadline.text = monthNames[month] // Display readable month
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }
    }

    private fun saveBudget() {
        val min = etMinAmount.text.toString().toDoubleOrNull()
        val max = etMaxAmount.text.toString().toDoubleOrNull()

        if (min == null || max == null || selectedMonthInt == -1) {
            Toast.makeText(requireContext(), "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val newBudget = MonthlyBudget(
            userId = userId,
            categoryId = selectedCategoryId,
            category = selectedCategoryName,
            minAmount = min,
            maxAmount = max,
            month = selectedMonthInt // Store 0-based index
        )

        monthlyBudgetViewModel.insertMonthlyBudget(newBudget)
        Toast.makeText(requireContext(), "Budget saved", Toast.LENGTH_SHORT).show()
    }

    private fun getCategoryIdByName(categoryName: String): Long {
        return when (categoryName) {
            "Housing" -> 1L
            "Groceries" -> 2L
            "Transport" -> 3L
            "Entertainment" -> 4L
            else -> -1L
        }
    }

    private fun getCategoryIdFromCategoryName(categoryName: String): Long {
        // Placeholder for real DB lookup
        return 1L
    }

    private fun getCategoryIdsForCategories(categories: List<String>): List<Long> {
        val categoryIds = mutableListOf<Long>()
        for (category in categories) {
            val categoryId = getCategoryIdFromCategoryName(category)
            categoryIds.add(categoryId)
        }
        return categoryIds
    }
}
