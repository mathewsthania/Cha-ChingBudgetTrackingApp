package com.example.chaching2.fragments.home

import android.os.Bundle
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.chaching.fragments.home.RecentCategoryAdapter
import com.example.chaching2.Category
import com.example.chaching2.R
import com.example.chaching2.activities.MainActivity
import com.example.chaching2.databinding.FragmentHomeBinding
import com.example.chaching2.fragments.authentication.SessionManager
import com.example.chaching2.fragments.transactions.AddTransactionFragment
import com.example.chaching2.data.model.Transaction
import com.google.firebase.auth.FirebaseAuth
import java.util.*
import android.os.Handler
import android.util.Log
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var recentCategoryAdapter: RecentCategoryAdapter

    private lateinit var incomeAdapter: IncomeAdapter
    private lateinit var AddedIncomeList : RecyclerView

    private val incomeList = mutableListOf<Transaction>()
    private lateinit var expenseAdapter: ExpenseAdapter
    private lateinit var expenseList: MutableList<Transaction>
    private var userCategoryList: MutableList<Category> = mutableListOf()
    private lateinit var recently_added_loading: ImageView

    private val db = FirebaseFirestore.getInstance()
    private val currentUserUid: String? get() = FirebaseAuth.getInstance().currentUser?.uid

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        val view = binding.root

        recently_added_loading = binding.recentlyAddedLoading
        val sessionManager = SessionManager(requireContext())
        val name = sessionManager.getName()
        binding.name.text = "Hi, ${name ?: "there"} 👋"

        setupButtons()
        setupRecentCategoryRecyclerView()
        setupExpenseRecyclerView()
        setupIncomeRecyclerView()

        fetchCurrentMonthExpenses()
        fetchCurrentMonthIncome()
        fetchUserCategories()

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        val confettiGif = binding.confettiGif

        parentFragmentManager.setFragmentResultListener("transaction_added", viewLifecycleOwner) { _, bundle ->
            val showConfetti = bundle.getBoolean("showConfetti", false)
            if (showConfetti) {
                confettiGif.visibility = View.VISIBLE
                Glide.with(this).asGif().load(R.drawable.confetti).into(confettiGif)

                Handler(Looper.getMainLooper()).postDelayed({
                    confettiGif.visibility = View.GONE
                }, 3000)
            }
            fetchCurrentMonthExpenses()
        }
    }


    private fun setupButtons() {
        binding.searchbarButton.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, SearchFragment())
                .commit()
            (activity as? MainActivity)?.showNavigation(false)
        }

        binding.addTransactionsButton.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, AddTransactionFragment())
                .commit()
        }
    }

    private fun setupRecentCategoryRecyclerView() {
        val categoriesList = listOf(
            Category("Housing", R.drawable.category_housing),
            Category("Food & Groceries", R.drawable.category_food_and_groceries),
            Category("Transportation", R.drawable.category_transportation),
            Category("Healthcare", R.drawable.category_healthcare),
            Category("Savings", R.drawable.category_savings_image),
            Category("Lifestyle", R.drawable.category_lifestyle),
            Category("Entertainment & Leisure", R.drawable.category_entertainment_and_leisure),
            Category("Income", R.drawable.category_income),
            Category("My Custom DefaultCategory", R.drawable.category_choose_icon1_2)
        )
        recentCategoryAdapter = RecentCategoryAdapter(requireContext(), categoriesList)
        binding.recentCategoryRecyclerView.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.recentCategoryRecyclerView.adapter = recentCategoryAdapter
    }

    private fun setupExpenseRecyclerView() {
        expenseList = mutableListOf()
        expenseAdapter = ExpenseAdapter(requireContext(), expenseList, userCategoryList)
        binding.AddedExpensesList.layoutManager = LinearLayoutManager(requireContext())
        binding.AddedExpensesList.adapter = expenseAdapter
    }

    private fun setupIncomeRecyclerView() {
        incomeAdapter = IncomeAdapter(requireContext(), incomeList, userCategoryList)
        binding.AddedIncomeList.layoutManager = LinearLayoutManager(requireContext())
        binding.AddedIncomeList.adapter = incomeAdapter
    }

    private fun fetchCurrentMonthExpenses() {
        val uid = currentUserUid ?: return

        recently_added_loading.visibility = View.VISIBLE
        Glide.with(this).asGif().load(R.drawable.recently_added_loading).into(recently_added_loading)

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

                // Hide loading gif when done
                recently_added_loading.visibility = View.GONE
            }
            .addOnFailureListener { e ->
                Log.e("HomeFragment", "Failed to fetch expenses: ${e.message}")

                recently_added_loading.visibility = View.GONE
            }
    }

    private fun fetchCurrentMonthIncome() {
        val uid = currentUserUid ?: return

        recently_added_loading.visibility = View.VISIBLE
        Glide.with(this).asGif().load(R.drawable.recently_added_loading).into(recently_added_loading)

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
                incomeList.clear()
                for (document in querySnapshot.documents) {
                    val transaction = document.toObject(Transaction::class.java)
                    if (transaction != null && transaction.type == "Income") {
                        incomeList.add(transaction)
                    }
                }
                incomeAdapter.notifyDataSetChanged()

                recently_added_loading.visibility = View.GONE
            }
            .addOnFailureListener { e ->
                Log.e("HomeFragment", "Failed to fetch income: ${e.message}")
                recently_added_loading.visibility = View.GONE
            }
    }

    private fun fetchUserCategories() {
        currentUserUid?.let { uid ->
            db.collection("user_categories").document(uid).collection("categories")
                .get()
                .addOnSuccessListener { snapshot ->
                    if (_binding == null) return@addOnSuccessListener

                    userCategoryList.clear()
                    for (document in snapshot.documents) {
                        val category = document.toObject(Category::class.java)
                        category?.let { userCategoryList.add(it) }
                    }

                    // Re-initialize adapter with updated category list
                    expenseAdapter = ExpenseAdapter(requireContext(), expenseList, userCategoryList)
                    binding.AddedExpensesList.adapter = expenseAdapter
                    expenseAdapter.notifyDataSetChanged()

                    fetchCurrentMonthExpenses()
                }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}