package com.example.chaching2.data.repository

import android.util.Log
import com.example.chaching2.data.dao.MonthlyBudgetDAO
import com.example.chaching2.data.model.MonthlyBudget
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


class MonthlyBudgetRepository(private val budgetDao: MonthlyBudgetDAO) {

    fun saveBudget(budget: MonthlyBudget) {
        CoroutineScope(Dispatchers.IO).launch {
            budgetDao.insertBudget(budget)

            uploadBudgetToFirestore(budget)
        }
    }

    private fun uploadBudgetToFirestore(budget: MonthlyBudget) {
        val db = FirebaseFirestore.getInstance()
        db.collection("monthly_budgets")
            .document("${budget.uid}_${budget.categoryName}")
            .set(budget)
            .addOnSuccessListener {
                Log.d("Firestore", "Budget uploaded successfully")
            }
            .addOnFailureListener {
                Log.e("Firestore", "Error uploading budget", it)
            }
    }
}
