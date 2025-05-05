package com.example.chaching2.fragments.transactions

import android.R.attr.name
import android.os.Bundle
import android.view.Gravity
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.constraintlayout.widget.ConstraintLayout
import com.example.chaching2.R
import com.example.chaching2.data.viewmodel.SharedCategoryViewModel
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.chaching2.Category
import com.example.chaching2.fragments.transactions.CategoryAdapter

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"


/**
 * A simple [Fragment] subclass.
 * Use the [select_category_fragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class SelectCategoryFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null
    private lateinit var adapter: CategoryAdapter
    private val categoryList = mutableListOf<Category>()
    private val viewModel: SharedCategoryViewModel by activityViewModels()

    private lateinit var icons: List<CardView>
    private val categoryText = listOf(
        "Housing",
        "Food & Groceries",
        "Transportation",
        "Healthcare",
        "Savings",
        "Lifestyle",
        "Entertainment",
        "Income"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_select_category, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val backButton = view.findViewById<ImageView>(R.id.backbutton)
        backButton.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        icons = listOf(
            view.findViewById<CardView>(R.id.housing_card),
            view.findViewById<CardView>(R.id.food_groc_card),
            view.findViewById<CardView>(R.id.transport_card),
            view.findViewById<CardView>(R.id.healthcare_card),
            view.findViewById<CardView>(R.id.savings_card),
            view.findViewById<CardView>(R.id.lifestyle_card),
            view.findViewById<CardView>(R.id.ent_leis_card),
            view.findViewById<CardView>(R.id.income_card)
        )

        icons.forEachIndexed { index, cardView ->
            cardView.setOnClickListener {
                val selectedCategory = categoryText[index]
                passTextToPreviousFragment(selectedCategory)

            }
        }

        val recyclerView = view.findViewById<RecyclerView>(R.id.categoryRecyclerView)
        val spanCount = 2 // number of columns
        val spacing = 32  // spacing in pixels
        val includeEdge = true

        adapter = CategoryAdapter(categoryList) { selectedCategoryName ->
            passTextToPreviousFragment(selectedCategoryName)
        }

        val layoutManager = GridLayoutManager(requireContext(), spanCount)
        recyclerView.layoutManager = layoutManager
        recyclerView.addItemDecoration(GridSpacingItem(spanCount, spacing, includeEdge))
        recyclerView.layoutManager = GridLayoutManager(requireContext(),2)
        recyclerView.adapter = adapter

        // Listen for new category
        parentFragmentManager.setFragmentResultListener("new_category_result", viewLifecycleOwner) { _, bundle ->
            val name = bundle.getString("category_name")
            val icon = bundle.getInt("category_icon")

            if (!name.isNullOrBlank()) {
                val newCategory = Category(name, icon)
                categoryList.add(newCategory)
                adapter.notifyItemInserted(categoryList.size - 1)
            }
        }

        val customCat = view.findViewById<ConstraintLayout>(R.id.addNewCategoryButton)
        customCat.setOnClickListener {
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(
                    R.id.fragment_container,
                    AddNewCategoryFragment()
                )
                .addToBackStack(null)
                .commit()

        }

    }

    fun passTextToPreviousFragment(text: String) {

        val result = Bundle().apply {
            putString("category", text)
        }
        parentFragmentManager.setFragmentResult("category_chosen", result)

        val addTransactionFragment = AddTransactionFragment()

        // Replace current fragment with AddTransactionFragment
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, addTransactionFragment)
            .addToBackStack(null)
            .commit()
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment select_category_fragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            SelectCategoryFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}