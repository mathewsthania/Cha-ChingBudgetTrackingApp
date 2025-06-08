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
import com.example.chaching2.fragments.home.calculateLevel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import java.util.Calendar
import kotlin.jvm.java

class AddMonthlyBudgetFragment : Fragment() {

    private lateinit var spinner: Spinner
    private lateinit var minInput: EditText
    private lateinit var maxInput: EditText

    private lateinit var monthSpinner: Spinner
    private var selectedMonthIndex: Int = -1

    private lateinit var backButton: ImageButton
    private lateinit var saveButton: Button


    private lateinit var viewModel: MonthlyBudgetViewModel
    private var selectedCategory: Pair<String?, String>? = null

    private var firebaseUid: String? = null
    private var localUserId: Long = -1L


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

        backButton = view.findViewById(R.id.BackToDashboardButton)
        saveButton = view.findViewById(R.id.btnSaveBudget)

        setupSpinner()
        loadCategories()

        monthSpinner = view.findViewById(R.id.monthSpinner)

        val months = listOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )

        val monthAdapter =
            ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, months)
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        monthSpinner.adapter = monthAdapter

        // Set current month as default
        val currentMonth = Calendar.getInstance().get(Calendar.MONTH)
        monthSpinner.setSelection(currentMonth)

        monthSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View?,
                position: Int,
                id: Long
            ) {
                selectedMonthIndex = position
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                selectedMonthIndex = -1
            }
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
        categoryAdapter =
            ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, mutableListOf())
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = categoryAdapter

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View?,
                position: Int,
                id: Long
            ) {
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
                Toast.makeText(
                    requireContext(),
                    "Failed to load user categories",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }


    private fun saveBudget() {
        val min = minInput.text.toString().toDoubleOrNull() ?: 0.0
        val max = maxInput.text.toString().toDoubleOrNull() ?: 0.0

        if (selectedCategory == null) {
            Toast.makeText(requireContext(), "Please select a category", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedMonthIndex == -1) {
            Toast.makeText(requireContext(), "Please select a month", Toast.LENGTH_SHORT).show()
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

        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val monthName = monthSpinner.selectedItem.toString()

        val sessionManager = SessionManager(requireContext())
        val currencyCode = sessionManager.getCurrency()

        val budget = MonthlyBudget(
            userId = localUserId,
            uid = firebaseUid ?: "",
            userCategoryId = selectedCategory?.first,
            categoryName = selectedCategory?.second,
            minAmount = min,
            maxAmount = max,
            month = monthName,
            year = year.toString(),
            currency = currencyCode
        )

        val db = FirebaseFirestore.getInstance()

        val budgetRef = db.collection("monthly_budgets")
            .document(firebaseUid!!)
            .collection("budgets")
            .document() // auto-ID

        budgetRef.set(budget)
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "Budget saved", Toast.LENGTH_SHORT).show()

                completeChallengeIfFirstBudgetAdded(firebaseUid!!)

                (requireActivity() as? MainActivity)?.apply {
                    setUpNavigation()
                    setSelectedTab(NavBarTabs.OVERVIEW)
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(
                    requireContext(),
                    "Failed to save budget: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun completeChallengeIfFirstBudgetAdded(uid: String) {
        val calendar = Calendar.getInstance()
        val yearMonth = "${calendar.get(Calendar.YEAR)}${String.format("%02d", calendar.get(Calendar.MONTH) + 1)}"
        val challengeKey = "completedChallenges.add_monthly_budget_$yearMonth"

        val rewardsRef = FirebaseFirestore.getInstance()
            .collection("users").document(uid)
            .collection("rewards").document("progress")

        rewardsRef.get().addOnSuccessListener { doc ->
            val data = doc.data ?: emptyMap<String, Any>()
            val alreadyDone = data[challengeKey] as? Boolean ?: false

            if (!alreadyDone) {
                val currentPoints = (data["points"] as? Long) ?: 0L
                val newPoints = currentPoints + 25
                val newLevel = calculateLevel(newPoints)

                val updates = mapOf(
                    "points" to newPoints,
                    "level" to newLevel,
                    challengeKey to true
                )

                rewardsRef.set(updates, SetOptions.merge()).addOnSuccessListener {
                    Toast.makeText(requireContext(), "🎯 Monthly budget challenge complete! +25 points", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}