package com.example.chaching2.fragments.home

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.chaching2.R
import com.example.chaching2.databinding.FragmentHomeBinding
import com.example.chaching2.databinding.FragmentSearchCategoriesBinding

class SearchCategoriesFragment : Fragment() {

    private var _binding: FragmentSearchCategoriesBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        _binding = FragmentSearchCategoriesBinding.inflate(inflater, container, false)
        val view = binding.root

        // Setup the Search Categories Button
        binding.CategoriesArrowButton.setOnClickListener {
            val fragment = HomeFragment()
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit()
        }

        // RecyclerView setup
        val recyclerView = binding.searchedExpensesCategoryRecyclerView
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        return view
    }
}