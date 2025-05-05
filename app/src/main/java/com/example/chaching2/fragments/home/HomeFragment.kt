package com.example.chaching2.fragments.home

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.chaching.fragments.home.RecentCategoryAdapter
import com.example.chaching2.Category
import com.example.chaching2.R
import com.example.chaching2.activities.MainActivity
import com.example.chaching2.databinding.FragmentHomeBinding
import com.example.chaching2.fragments.authentication.SessionManager
import com.example.chaching2.fragments.transactions.AddTransactionFragment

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

        if (name != null) {
            binding.name.text = "Hi, $name \uD83D\uDC4B"
        } else {
            binding.name.text = "Hi, there 👋"
        }


        // Setup the Search Button
        binding.searchbarButton.setOnClickListener {
            val fragment = SearchFragment()
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit()
            (activity as? MainActivity)?.showNavigation(false)
        }

        // Setup the Transaction Button
        binding.addTransactionsButton.setOnClickListener {
            val fragment = AddTransactionFragment()
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit()
        }

        /*// Setup the Search Category Button
        binding.ViewCategoriesButton.setOnClickListener {
            val fragment = SearchCategoriesFragment()
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit()
        }*/

        // Dummy Category List (for testing)
        val categoriesList = listOf(
            Category("Housing", R.drawable.category_housing),
            Category("Groceries", R.drawable.category_food_and_groceries),
            Category("My Custom DefaultCategory", R.drawable.category_choose_icon1_2)
        )

        // Step 1: Setup RecyclerView
        recentCategoryRecyclerView = binding.recentCategoryRecyclerView
        recentCategoryRecyclerView.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)

        // Step 2: Setup Adapter
        recentCategoryAdapter = RecentCategoryAdapter(requireContext(), categoriesList)
        recentCategoryRecyclerView.adapter = recentCategoryAdapter


        val recyclerView = view.findViewById<RecyclerView>(R.id.AddedExpensesList)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())


        return view
    }
}