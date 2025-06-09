package com.example.chaching2.fragments.home

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.chaching2.Category
import com.example.chaching2.R
import com.example.chaching2.activities.MainActivity
import com.example.chaching2.activities.NavBarTabs
import com.example.chaching2.data.model.Transaction
import com.example.chaching2.data.model.UserCategory
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.util.Calendar

class AllExpensesFragment : Fragment() {

    private lateinit var expenseAdapter: ExpenseAdapter
    private lateinit var expenseList: MutableList<Transaction>
    private var userCategoryList: MutableList<Category> = mutableListOf()
    private lateinit var expenseRecyclerView: RecyclerView

    private val db = FirebaseFirestore.getInstance()
    private val currentUserUid: String? get() = FirebaseAuth.getInstance().currentUser?.uid

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_all_expenses, container, false)

        expenseRecyclerView = view.findViewById(R.id.RecyclerViewAllExpenses)

        setupExpenseRecyclerView()
        fetchUserCategories()

        view.findViewById<ImageView>(R.id.BackButton).setOnClickListener {
            (requireActivity() as? MainActivity)?.apply {
                setUpNavigation()
                setSelectedTab(NavBarTabs.HOME)
            }
        }

        return view
    }

    private fun setupExpenseRecyclerView() {
        expenseList = mutableListOf()
        expenseAdapter = ExpenseAdapter(requireContext(), expenseList, userCategoryList)
        expenseRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        expenseRecyclerView.adapter = expenseAdapter
    }

    private fun fetchUserCategories() {
        currentUserUid?.let { uid ->
            db.collection("user_categories").document(uid).collection("categories")
                .get()
                .addOnSuccessListener { snapshot ->
                    userCategoryList.clear()
                    for (document in snapshot.documents) {
                        val category = document.toObject(Category::class.java)
                        category?.let { userCategoryList.add(it) }
                    }

                    // Update adapter with categories
                    expenseAdapter = ExpenseAdapter(requireContext(), expenseList, userCategoryList)
                    expenseRecyclerView.adapter = expenseAdapter

                    // After categories are loaded, load expenses
                    fetchCurrentMonthExpenses()
                }
        }
    }

    private fun fetchCurrentMonthExpenses() {
        val uid = currentUserUid ?: return

        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        val monthStart = calendar.timeInMillis

        calendar.add(Calendar.MONTH, 1)
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        val monthEnd = calendar.timeInMillis

        db.collection("transactions")
            .document(uid)
            .collection("user_transactions")
            .whereGreaterThanOrEqualTo("date", monthStart)
            .whereLessThan("date", monthEnd)
            .orderBy("date", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { querySnapshot ->
                expenseList.clear()
                for (document in querySnapshot.documents) {
                    val transaction = document.toObject(Transaction::class.java)
                    if (transaction != null && transaction.type == "Expense") {
                        expenseList.add(transaction)
                    }
                }
                expenseAdapter.notifyDataSetChanged()
            }
            .addOnFailureListener { e ->
                Log.e("AllExpensesFragment", "Failed to fetch expenses: ${e.message}")
            }
    }
}