package com.example.chaching2.fragments.overview

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.chaching2.fragments.profile.DeleteDialogFragmentDialogFragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*
import androidx.core.content.edit
import com.example.chaching2.R
import com.example.chaching2.data.model.MonthlyBudget
import com.example.chaching2.fragments.authentication.SessionManager
import com.example.chaching2.fragments.profile.CurrencyConverter


class BudgetFragment : Fragment(R.layout.fragment_budget) {

    private lateinit var recyclerView: RecyclerView
    private lateinit var totalBudgetAmountTextView: TextView
    private lateinit var BudgetAdapter: BudgetAdapter
    private lateinit var addBudgetButton: ConstraintLayout
    private val budgetList = mutableListOf<MonthlyBudget>()
    private var firebaseUid: String? = null
    private var budgetToDelete: MonthlyBudget? = null
    private lateinit var sessionManager : SessionManager

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())
        val currency = sessionManager.getCurrency()

        recyclerView = view.findViewById(R.id.BudgetCategory)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        addBudgetButton = view.findViewById(R.id.AddBudgetButton)

        totalBudgetAmountTextView = view.findViewById(R.id.TotalBudgetAmount)

        val userId = getUserIdFromPrefs()

        firebaseUid = getFirebaseUid()

        FirebaseFirestore.getInstance()
            .collection("monthly_budgets")
            .document(firebaseUid!!)
            .collection("budgets")
            .get()
            .addOnSuccessListener { result ->
                budgetList.clear()
                budgetList.addAll(result.documents.mapNotNull { doc ->
                    doc.toObject(MonthlyBudget::class.java)?.apply {
                        id = doc.id
                    }
                })

                val calendar = Calendar.getInstance()
                val currentMonthName = SimpleDateFormat("MMMM", Locale.getDefault()).format(calendar.time)
                val currentYear = calendar.get(Calendar.YEAR)

                // Filter budgets for current month and year
                val currentMonthBudgets = budgetList.filter { budget ->
                    budget.month.equals(currentMonthName, ignoreCase = true) &&
                            budget.year == currentYear.toString()
                }

                // Sum maxAmount only
                val totalMaxAmount = currentMonthBudgets.sumOf { it.maxAmount }

                // Format with currency converter
                totalBudgetAmountTextView.text = CurrencyConverter.format(totalMaxAmount, currency)

                val prefs = requireContext().getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)

                prefs.edit().putFloat("remaining_budget", totalMaxAmount.toFloat()).apply()
                val context = requireContext()
                val intent = Intent(context, BudgetWidgetProvider::class.java).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    val ids = AppWidgetManager.getInstance(context)
                        .getAppWidgetIds(ComponentName(context, BudgetWidgetProvider::class.java))
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }

                context.sendBroadcast(intent)
                BudgetAdapter = BudgetAdapter(budgetList.toMutableList(), { budget ->
                    showDeleteDialog(budget)
                }, currency)

                recyclerView.adapter = BudgetAdapter
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Failed to load budgets", Toast.LENGTH_SHORT).show()
            }

        addBudgetButton.setOnClickListener {
            val addBudgetFragment = AddMonthlyBudgetFragment()

            // Pass the userId to the fragment using arguments
            val bundle = Bundle()
            bundle.putString("USER_ID", userId.toString())
            addBudgetFragment.arguments = bundle

            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, AddMonthlyBudgetFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    private fun getUserIdFromPrefs(): Long {
        val sharedPrefs = requireContext().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        return sharedPrefs.getLong("user_id", -1L)
    }

    private fun getFirebaseUid(): String? {
        return FirebaseAuth.getInstance().currentUser?.uid
    }

    private fun deleteBudgetFromFirestore(budget: MonthlyBudget) {
        val userId = firebaseUid ?: return

        FirebaseFirestore.getInstance()
            .collection("monthly_budgets")
            .document(userId)
            .collection("budgets")
            .document(budget.id)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "Budget deleted", Toast.LENGTH_SHORT).show()
                fetchBudgetsFromFirestore() // refresh after delete
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Failed to delete", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showDeleteDialog(budget: MonthlyBudget) {
        budgetToDelete = budget

        val deleteDialog = DeleteDialogFragmentDialogFragment()
        deleteDialog.listener =
            object : DeleteDialogFragmentDialogFragment.DeleteConfirmationListener {
                override fun onConfirmDelete() {
                    budgetToDelete?.let {
                        deleteBudgetFromFirestore(it)
                        budgetToDelete = null
                    }
                }
            }
        deleteDialog.show(parentFragmentManager, "deleteDialog")
    }

        private fun fetchBudgetsFromFirestore() {
        val userId = firebaseUid ?: return

        FirebaseFirestore.getInstance()
            .collection("monthly_budgets")
            .document(userId)
            .collection("budgets")
            .get()
            .addOnSuccessListener { result ->
                budgetList.clear()
                budgetList.addAll(result.documents.mapNotNull { doc ->
                    doc.toObject(MonthlyBudget::class.java)?.apply {
                        id = doc.id
                    }
                })


                val currency = getCurrencySymbol()

                val total = budgetList.sumOf { it.minAmount + it.maxAmount }
                totalBudgetAmountTextView.text = CurrencyConverter.format(total, currency)

                val prefs = requireContext().getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
                prefs.edit() { putFloat("remaining_budget", total.toFloat()) }
                val context = requireContext()
                val intent = Intent(context, BudgetWidgetProvider::class.java).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    val ids = AppWidgetManager.getInstance(context)
                        .getAppWidgetIds(ComponentName(context, BudgetWidgetProvider::class.java))
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                context.sendBroadcast(intent)


                BudgetAdapter = BudgetAdapter(budgetList.toMutableList(), { budget ->
                    showDeleteDialog(budget)
                }, getCurrencySymbol())

                recyclerView.adapter = BudgetAdapter
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Failed to load budgets", Toast.LENGTH_SHORT).show()
            }
    }

    fun getCurrencySymbol(): String {
        val sharedPrefs = requireContext().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        return sharedPrefs.getString("currency", "R") ?: "R" // Default to "R"
    }
}

suspend fun getTotalExpensesThisMonth(firebaseUid: String): Double {
    val db = FirebaseFirestore.getInstance()
    val now = Calendar.getInstance()

    // Get start and end of current month
    now.set(Calendar.DAY_OF_MONTH, 1)
    val startOfMonth = now.time

    now.add(Calendar.MONTH, 1)
    now.set(Calendar.DAY_OF_MONTH, 1)
    val startOfNextMonth = now.time

    return try {
        val snapshot = db.collection("transactions")
            .document(firebaseUid)
            .collection("entries")
            .whereGreaterThanOrEqualTo("timestamp", startOfMonth)
            .whereLessThan("timestamp", startOfNextMonth)
            .get()
            .await()

        snapshot.documents.sumOf { it.getDouble("amount") ?: 0.0 }
    } catch (e: Exception) {
        0.0
    }
}

fun calculateAndStoreRemainingBudget(context: Context, firebaseUid: String, budgetList: List<MonthlyBudget>) {
    val totalBudget = budgetList.sumOf { it.maxAmount }

    val prefs = context.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)

// Coroutine scope required for Firestore
    (context as? FragmentActivity)?.lifecycleScope?.launch {
        val totalExpenses = getTotalExpensesThisMonth(firebaseUid)
        val remaining = totalBudget - totalExpenses

        prefs.edit().putFloat("remaining_budget", remaining.toFloat()).apply()
    }
}
