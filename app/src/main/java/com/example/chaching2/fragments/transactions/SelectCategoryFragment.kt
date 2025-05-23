package com.example.chaching2.fragments.transactions

import android.R.attr.spacing
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.cardview.widget.CardView
import androidx.constraintlayout.widget.ConstraintLayout
import com.example.chaching2.R
import com.example.chaching2.data.viewmodel.SharedCategoryViewModel
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.chaching2.Category
import com.example.chaching2.activities.MainActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class SelectCategoryFragment : Fragment() {
    private lateinit var adapter: CategoryAdapter
    private val categoryList = mutableListOf<Category>()
    private val firestore = FirebaseFirestore.getInstance()
    private var categoryListener: ListenerRegistration? = null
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

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_select_category, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val backButton = view.findViewById<ImageView>(R.id.backbutton_transaction)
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

        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerViewUserCategories)
        val spanCount = 2 // number of columns
        val spacingDp = 14
        val edgeDp = 48
        val spacingPx = (spacingDp * resources.displayMetrics.density).toInt()
        val edgePx = (edgeDp * resources.displayMetrics.density).toInt()
        val bottomPaddingDp = 20
        val bottomPaddingPx = (bottomPaddingDp * resources.displayMetrics.density).toInt()

        recyclerView.addItemDecoration(GridSpacingItemDecoration(2, spacingPx, edgePx))
        recyclerView.setPadding(0, 0, 0, bottomPaddingPx)
        recyclerView.clipToPadding = false

        adapter = CategoryAdapter(categoryList) { selectedCategoryName ->
            passTextToPreviousFragment(selectedCategoryName.categoryName)
        }

        recyclerView.layoutManager = GridLayoutManager(requireContext(), spanCount)
        recyclerView.adapter = adapter

        // Listen for new category
        parentFragmentManager.setFragmentResultListener(
            "new_category_result",
            viewLifecycleOwner
        ) { _, bundle ->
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

        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId != null) {
            categoryListener = firestore.collection("user_categories")
                .document(userId)
                .collection("categories")
                .addSnapshotListener { snapshots, e ->
                    if (e != null) {
                        // Handle error (optional)
                        return@addSnapshotListener
                    }

                    categoryList.clear()
                    snapshots?.forEach { doc ->
                        val category = doc.toObject(Category::class.java)
                        categoryList.add(category)
                    }
                    adapter.notifyDataSetChanged()
                }
        }
    }

    fun passTextToPreviousFragment(text: String) {
        val result = Bundle().apply {
            putString("category", text)
        }
        parentFragmentManager.setFragmentResult("category_chosen", result)

        // Just pop the back stack to go back to existing AddTransactionFragment instance
        parentFragmentManager.popBackStack()
    }

    override fun onResume() {
        super.onResume()
        (activity as? MainActivity)?.showNavigation(false)
    }

    override fun onStop() {
        super.onStop()
        (activity as? MainActivity)?.showNavigation(true)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        categoryListener?.remove()
    }
}