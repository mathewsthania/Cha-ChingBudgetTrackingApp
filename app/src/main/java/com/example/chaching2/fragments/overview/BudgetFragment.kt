package com.example.chaching2.fragments.overview

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.chaching2.R
import com.example.chaching2.data.AppDatabase
import com.example.chaching2.data.dao.MonthlyBudgetDAO
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class BudgetFragment : Fragment(R.layout.fragment_budget) {

    private lateinit var recyclerView: RecyclerView
    private lateinit var totalBudgetAmountTextView: TextView
    private lateinit var budgetDao: MonthlyBudgetDAO
    private lateinit var monthlyBudgetAdapter: MonthlyBudgetAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.BudgetCategory)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        totalBudgetAmountTextView = view.findViewById(R.id.TotalBudgetAmount)

        // Initialize DB and DAO
        val db = AppDatabase.getDatabase(requireContext())
        budgetDao = db.monthlyBudgetDAO()

        val userId = getUserIdFromPrefs()
        val currentMonth = getCurrentMonth()

        // Load and observe monthly budgets for this user & month
        lifecycleScope.launch {
            /*budgetDao.getBudgetsForUserAndMonth(userId, currentMonth)
                .observe(viewLifecycleOwner) { budgets ->
                    val total = budgets.sumOf { it.minAmount + it.maxAmount }
                    totalBudgetAmountTextView.text = "R$total"

                    monthlyBudgetAdapter = MonthlyBudgetAdapter(budgets)
                    recyclerView.adapter = monthlyBudgetAdapter
                }*/
        }
    }

    private fun getUserIdFromPrefs(): Long {
        val sharedPrefs = requireContext().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        return sharedPrefs.getLong("user_id", -1L)
    }

    private fun getCurrentMonth(): String {
        val formatter = SimpleDateFormat("MM-yyyy", Locale.getDefault())
        return formatter.format(Date())
    }
}
