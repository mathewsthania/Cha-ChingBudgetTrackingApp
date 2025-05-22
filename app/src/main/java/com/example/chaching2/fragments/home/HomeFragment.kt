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
import com.google.firebase.database.*
import java.text.SimpleDateFormat
import java.util.*
import android.os.Handler

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var recentCategoryAdapter: RecentCategoryAdapter
    private lateinit var expenseAdapter: ExpenseAdapter
    private lateinit var expenseList: MutableList<Transaction>
    private var userCategoryList: MutableList<Category> = mutableListOf()

    private lateinit var databaseRef: DatabaseReference
    private val currentUserUid: String? get() = FirebaseAuth.getInstance().currentUser?.uid

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        val view = binding.root

        val sessionManager = SessionManager(requireContext())
        val name = sessionManager.getName()
        binding.name.text = "Hi, ${name ?: "there"} 👋"

        setupButtons()
        setupRecentCategoryRecyclerView()
        setupExpenseRecyclerView()

        fetchCurrentMonthExpenses()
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

                // Hide confetti after 2 seconds
                Handler(Looper.getMainLooper()).postDelayed({
                    confettiGif.visibility = View.GONE
                }, 3000)
            }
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
        expenseAdapter = ExpenseAdapter(expenseList, userCategoryList)
        binding.AddedExpensesList.layoutManager = LinearLayoutManager(requireContext())
        binding.AddedExpensesList.adapter = expenseAdapter
    }

    private fun fetchCurrentMonthExpenses() {
        currentUserUid?.let { uid ->
            databaseRef = FirebaseDatabase.getInstance().getReference("transactions").child(uid)

            val calendar = Calendar.getInstance()
            calendar.set(Calendar.DAY_OF_MONTH, 1)
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            val startOfMonthMillis = calendar.timeInMillis

            calendar.add(Calendar.MONTH, 1)
            val startOfNextMonthMillis = calendar.timeInMillis

            val query = databaseRef.orderByChild("date")
                .startAt(startOfMonthMillis.toDouble())
                .endBefore(startOfNextMonthMillis.toDouble())

            query.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    expenseList.clear()
                    for (transactionSnap in snapshot.children) {
                        val transaction = transactionSnap.getValue(Transaction::class.java)
                        transaction?.let {
                            expenseList.add(it)
                        }
                    }
                    expenseAdapter.notifyDataSetChanged()
                }

                override fun onCancelled(error: DatabaseError) {
                    // Handle database error if needed
                }
            })
        }
    }

    private fun fetchUserCategories() {
        currentUserUid?.let { uid ->
            val databaseRef = FirebaseDatabase.getInstance().getReference("user_categories").child(uid)
            databaseRef.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (_binding == null) return  // ✅ Prevent crash if fragment is destroyed

                    userCategoryList.clear()
                    for (categorySnap in snapshot.children) {
                        val category = categorySnap.getValue(Category::class.java)
                        if (category != null) {
                            userCategoryList.add(category)
                        }
                    }

                    // Recreate adapter only if binding still exists
                    expenseAdapter = ExpenseAdapter(expenseList, userCategoryList)
                    binding.AddedExpensesList.adapter = expenseAdapter
                    expenseAdapter.notifyDataSetChanged()
                }

                override fun onCancelled(error: DatabaseError) {
                    // Optional: Log or handle error
                }
            })
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}