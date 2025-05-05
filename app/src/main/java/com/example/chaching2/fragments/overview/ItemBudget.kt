package com.example.chaching2.fragments.overview

import android.R.attr.category
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.chaching2.R
import com.example.chaching2.data.model.ItemBudget

class ItemBudget : Fragment(R.layout.fragment_item_budget) {

    /*private lateinit var category: TextView
    private lateinit var minAmount: TextView
    private lateinit var maxAmount: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_item_budget, container, false)

        // Initialize views
        category = view.findViewById<TextView>(R.id.categoryName)
        minAmount = view.findViewById<TextView>(R.id.minAmount)
        maxAmount = view.findViewById<TextView>(R.id.maxAmount)

        // Example: Setting up a sample budget. You can pass the actual data through arguments or ViewModel
        val budget = arguments?.getParcelable<ItemBudget>("")

        if (budget != null)
            category.text = budget.category
            minAmount.text = "Min Amount: R${budget.minAmount}" // Adjust based on how you store min/max
            maxAmount.text = "Max Amount: R${budget.maxAmount}"
        }
        return view
    }

    companion object {
        // A method to create a new instance of ItemBudgetFragment with data
        fun newInstance(budget: ItemBudget): ItemBudget {
            val fragment = ItemBudget()
            val bundle = Bundle()
            bundle.putParcelable("budget", budget)  // Pass the budget as an argument
            fragment.arguments = bundle
            return fragment
        }
    }*/
}