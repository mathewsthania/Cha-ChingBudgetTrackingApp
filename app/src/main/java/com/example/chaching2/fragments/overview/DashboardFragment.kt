package com.example.chaching2.fragments.overview
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.chaching2.R
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.activityViewModels

class DashboardFragment : Fragment(R.layout.fragment_dashboard) {

    private val monthViewModel: SharedMonthViewModel by activityViewModels()

    // Only the currently visible bubbles in the layout
    private lateinit var bubbleBudget: TextView
    private lateinit var bubbleOverview: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize views
        bubbleBudget = view.findViewById(R.id.bubble_budget)
        bubbleOverview = view.findViewById(R.id.bubble_overview)

        val monthText: TextView = view.findViewById(R.id.month_Header)
        val leftArrow: ImageView = view.findViewById(R.id.leftArrow)
        val rightArrow: ImageView = view.findViewById(R.id.rightArrow)

        val monthNames = arrayOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )

        // Observe the current month
        monthViewModel.monthIndex.observe(viewLifecycleOwner) { index ->
            monthText.text = monthNames[index]
        }

        leftArrow.setOnClickListener { monthViewModel.decrementMonth() }
        rightArrow.setOnClickListener { monthViewModel.incrementMonth() }

        // Initially highlight the Budget bubble
        highlightSelectedBubble(bubbleBudget)
        replaceFragment(BudgetFragment())
        /*showAddBudgetButton(true)*/

        // Set up listeners for bubbles
        bubbleBudget.setOnClickListener {
            highlightSelectedBubble(bubbleBudget)
            replaceFragment(BudgetFragment())
            /*showAddBudgetButton(true)*/
        }

        bubbleOverview.setOnClickListener {
            highlightSelectedBubble(bubbleOverview)
            replaceFragment(OverviewFragment())
            showAddBudgetButton(false)
        }

        // Floating button setup
        val addBudgetButton = view.findViewById<ConstraintLayout>(R.id.AddBudgetButton)
        addBudgetButton.setOnClickListener {
            // Replace the current fragment with Add Budget Fragment
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, AddBudgetFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    // Setting the Add Budget Button Visible only on the Budget Page
    private fun showAddBudgetButton(show: Boolean) {
        val button = requireActivity().findViewById<ConstraintLayout>(R.id.AddBudgetButton)
        button.visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun highlightSelectedBubble(selectedBubble: TextView) {
        // Reset all bubbles first
        bubbleBudget.setBackgroundResource(R.drawable.dashboard_bubble_unselected)
        bubbleOverview.setBackgroundResource(R.drawable.dashboard_bubble_unselected)

        bubbleBudget.setTextColor(resources.getColor(R.color.dashboard_blue, null))
        bubbleOverview.setTextColor(resources.getColor(R.color.dashboard_blue, null))

        // Highlight the selected one
        selectedBubble.setBackgroundResource(R.drawable.dashboard_bubble_selected)
        selectedBubble.setTextColor(resources.getColor(android.R.color.white, null))
    }

    private fun replaceFragment(fragment: Fragment) {
        childFragmentManager.beginTransaction()
            .replace(R.id.dashboard_content_container, fragment)
            .commit()
    }
}