package com.example.chaching2.fragments.home

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.chaching.fragments.home.RecentCategoryAdapter
import com.example.chaching2.Category
import com.example.chaching2.R
import com.example.chaching2.activities.MainActivity
import com.example.chaching2.data.AppDatabase
import com.example.chaching2.databinding.FragmentHomeBinding
import com.example.chaching2.fragments.authentication.SessionManager
import com.example.chaching2.fragments.transactions.AddTransactionFragment
import com.example.chaching2.utils.mapCategoryIconStringToResId
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var recentCategoryRecyclerView: RecyclerView
    private lateinit var recentCategoryAdapter: RecentCategoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        val view = binding.root

        val sessionManager = SessionManager(requireContext())
        val name = sessionManager.getName()

        binding.name.text = "Hi, ${name ?: "there"} 👋"

        // Setup the Search Button
        binding.searchbarButton.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, SearchFragment())
                .commit()
            (activity as? MainActivity)?.showNavigation(false)
        }

        // Setup the Transaction Button
        binding.addTransactionsButton.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, AddTransactionFragment())
                .commit()
        }

        // Dummy Category List (for testing)
        val categoriesList = listOf(
            Category("Housing", R.drawable.category_housing),
            Category("Groceries", R.drawable.category_food_and_groceries),
            Category("My Custom DefaultCategory", R.drawable.category_choose_icon1_2)
        )

        // Setup RecyclerView for recent categories
        recentCategoryRecyclerView = binding.recentCategoryRecyclerView
        recentCategoryRecyclerView.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        recentCategoryAdapter = RecentCategoryAdapter(requireContext(), categoriesList)
        recentCategoryRecyclerView.adapter = recentCategoryAdapter

        // Setup Expenses RecyclerView
        binding.AddedExpensesList.layoutManager = LinearLayoutManager(requireContext())

        updateCategoryIcons()

        return view
    }

    private fun updateCategoryIcons() {
        viewLifecycleOwner.lifecycleScope.launch {
            val db = AppDatabase.getDatabase(requireContext().applicationContext)
            val dao = db.transactionDAO()

            val transactions = dao.getAllTransactions()
            transactions.forEach { tx ->
                val mappedIcon = mapCategoryIconStringToResId(tx.categoryIconString)
                if (mappedIcon != null) {
                    dao.updateCategoryIcon(tx.transactionId, mappedIcon)
                }
            }

            // Optionally: update the UI with the updated transactions
            // e.g., setupAdapter(transactions)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}