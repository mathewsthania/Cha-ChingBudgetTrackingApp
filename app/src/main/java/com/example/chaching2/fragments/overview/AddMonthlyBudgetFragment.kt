package com.example.chaching2.fragments.overview

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.chaching2.R
import com.example.chaching2.activities.MainActivity
import com.example.chaching2.activities.NavBarTabs
import com.example.chaching2.data.AppDatabase
import com.example.chaching2.data.model.MonthlyBudget
import com.example.chaching2.data.model.UserCategory
import com.example.chaching2.data.repository.MonthlyBudgetRepository
import com.example.chaching2.data.viewmodel.MonthlyBudgetViewModel
import com.example.chaching2.data.viewmodel.MonthlyBudgetViewModelFactory
import com.example.chaching2.fragments.authentication.SessionManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar
import kotlin.jvm.java

class AddMonthlyBudgetFragment : Fragment() {

    private lateinit var spinner: Spinner
    private lateinit var minInput: EditText
    private lateinit var maxInput: EditText
    private lateinit var startDateTextView: TextView
    private lateinit var endDateTextView: TextView
    private lateinit var backButton: ImageButton
    private lateinit var saveButton: Button

    private var selectedStartDate: Long? = null
    private var selectedEndDate: Long? = null

    private lateinit var viewModel: MonthlyBudgetViewModel
    private var selectedCategory: Pair<String?, String>? = null

    private var firebaseUid: String? = null
    private var localUserId: Long = -1L

    private var selectedDeadline: Long? = null

    private val userCategories = mutableListOf<Pair<String?, String>>()
    private lateinit var categoryAdapter: ArrayAdapter<String>

    private val defaultCategories: List<Pair<String?, String>> = listOf(
        "Housing" to "Housing",
        "Food & Groceries" to "Food & Groceries",
        "Transportation" to "Transportation",
        "Healthcare" to "Healthcare",
        "Savings" to "Savings",
        "Lifestyle" to "Lifestyle",
        "Entertainment" to "Entertainment",
        "Income" to "Income"
    )

    override fun onResume() {
        super.onResume()
        (activity as? MainActivity)?.showNavigation(false)
    }

    override fun onStop() {
        super.onStop()
        (activity as? MainActivity)?.showNavigation(true)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_add_monthly_budget, container, false)

        val sessionManager = SessionManager(requireContext())
        val currencyCode = sessionManager.getCurrency()

        val currencySymbol = when (currencyCode) {
            "USD" -> "$"
            "EUR" -> "€"
            "GBP" -> "£"
            "JPY" -> "¥"
            "INR" -> "₹"
            else -> "R"
        }

        minInput = view.findViewById(R.id.minAmount)
        maxInput = view.findViewById(R.id.maxAmount)

        minInput.hint = "Min Amount ($currencySymbol)"
        maxInput.hint = "Max Amount ($currencySymbol)"

        localUserId = sessionManager.getUserId()
        firebaseUid = FirebaseAuth.getInstance().currentUser?.uid

        spinner = view.findViewById(R.id.spinnerCategory)

        startDateTextView = view.findViewById(R.id.selectStartDate)
        endDateTextView = view.findViewById(R.id.selectEndDate)

        backButton = view.findViewById(R.id.BackToDashboardButton)
        saveButton = view.findViewById(R.id.btnSaveBudget)

        setupSpinner()
        loadCategories()

        startDateTextView.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    val selectedCalendar = Calendar.getInstance()
                    selectedCalendar.set(year, month, dayOfMonth, 0, 0, 0)
                    selectedCalendar.set(Calendar.MILLISECOND, 0)
                    selectedCalendar.set(Calendar.HOUR_OF_DAY, 0)
                    selectedCalendar.set(Calendar.MINUTE, 0)
                    selectedCalendar.set(Calendar.SECOND, 0)
                    selectedCalendar.set(Calendar.MILLISECOND, 0)
                    selectedStartDate = selectedCalendar.timeInMillis

                    startDateTextView.text = "$dayOfMonth/${month + 1}/$year"
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        endDateTextView.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    val selectedCalendar = Calendar.getInstance()
                    selectedCalendar.set(year, month, dayOfMonth, 0, 0, 0)
                    selectedCalendar.set(Calendar.MILLISECOND, 0)
                    selectedCalendar.set(Calendar.HOUR_OF_DAY, 0)
                    selectedCalendar.set(Calendar.MINUTE, 0)
                    selectedCalendar.set(Calendar.SECOND, 0)
                    selectedCalendar.set(Calendar.MILLISECOND, 0)
                    selectedEndDate = selectedCalendar.timeInMillis

                    endDateTextView.text = "$dayOfMonth/${month + 1}/$year"
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        saveButton.setOnClickListener {
            saveBudget()
        }

        backButton.setOnClickListener {
            (requireActivity() as? MainActivity)?.apply {
                setUpNavigation()
                setSelectedTab(NavBarTabs.OVERVIEW)
            }
        }

        return view
    }

    private fun setupSpinner() {
        categoryAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, mutableListOf())
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = categoryAdapter

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                selectedCategory = userCategories[position]
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                selectedCategory = null
            }
        }
    }

    private fun loadCategories() {
        if (firebaseUid == null) {
            Toast.makeText(requireContext(), "User not found", Toast.LENGTH_SHORT).show()
            return
        }

        userCategories.clear()
        userCategories.addAll(defaultCategories)
        categoryAdapter.clear()
        categoryAdapter.addAll(userCategories.map { it.second })
        categoryAdapter.notifyDataSetChanged()

        val db = FirebaseFirestore.getInstance()
        db.collection("user_categories")
            .document(firebaseUid!!)
            .collection("categories")
            .get()
            .addOnSuccessListener { result ->
                val customCategories = result.documents.mapNotNull { doc ->
                    val userCategory = doc.toObject(UserCategory::class.java)
                    if (!userCategory?.categoryName.isNullOrEmpty()) {
                        Log.d("Firestore", "Custom Category: ${userCategory!!.categoryName}")
                        userCategory.categoryId to userCategory.categoryName!!
                    } else {
                        null
                    }
                }

                userCategories.addAll(customCategories)
                categoryAdapter.clear()
                categoryAdapter.addAll(userCategories.map { it.second })
                categoryAdapter.notifyDataSetChanged()

                Log.d("Firestore", "Total categories loaded: ${userCategories.size}")
            }
            .addOnFailureListener { e ->
                Log.e("Firestore", "Failed to load categories: ", e)
                Toast.makeText(requireContext(), "Failed to load user categories", Toast.LENGTH_SHORT).show()
            }
    }

    private fun saveBudget() {
        val min = minInput.text.toString().toDoubleOrNull() ?: 0.0
        val max = maxInput.text.toString().toDoubleOrNull() ?: 0.0

        val startDate = selectedStartDate
        val endDate = selectedEndDate

        if (startDate == null || endDate == null) {
            Toast.makeText(requireContext(), "Please select both start and end dates", Toast.LENGTH_SHORT).show()
            return
        }

        if (endDate < startDate) {
            Toast.makeText(requireContext(), "End date cannot be before start date", Toast.LENGTH_SHORT).show()
            return
        }

        val diffDays = ((endDate - startDate) / (1000 * 60 * 60 * 24)) + 1
        Log.d("BudgetPeriod", "Start: $startDate, End: $endDate, Days: $diffDays")
        if (diffDays != 30L) {
            Toast.makeText(requireContext(), "Budget period must be exactly 30 days", Toast.LENGTH_SHORT).show()
            return
        }

        if (firebaseUid == null) {
            Toast.makeText(requireContext(), "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        if (localUserId == 0L) {
            Toast.makeText(requireContext(), "Local user ID not found", Toast.LENGTH_SHORT).show()
            return
        }

        val budget = MonthlyBudget(
            userId = localUserId,
            uid = firebaseUid ?: "",
            userCategoryId = selectedCategory?.first,
            categoryName = selectedCategory?.second,
            minAmount = min,
            maxAmount = max,
            startDate = startDate,
            endDate = endDate
        )

        val db = FirebaseFirestore.getInstance()

        firebaseUid?.let { uid ->
            val budgetRef = db.collection("monthly_budgets")
                .document(uid)
                .collection("budgets")
                .document() // auto-generate ID

            budgetRef.set(budget)
                .addOnSuccessListener {
                    Toast.makeText(requireContext(), "Budget saved", Toast.LENGTH_SHORT).show()
                    (requireActivity() as? MainActivity)?.apply {
                        setUpNavigation()
                        setSelectedTab(NavBarTabs.OVERVIEW)
                    }
                }
                .addOnFailureListener { e ->
                    Toast.makeText(requireContext(), "Failed to save budget: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }
}