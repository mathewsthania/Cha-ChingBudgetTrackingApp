package com.example.chaching2.fragments.overview
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.chaching2.R
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.activityViewModels

class DashboardFragment : Fragment(R.layout.fragment_dashboard) {

    private val monthViewModel : SharedMonthViewModel by activityViewModels()

    //  BUBBLE ICONS
    private lateinit var editIcon: ImageView
    private lateinit var bubbleBudget: TextView
    private lateinit var bubbleRemaining: TextView
    private lateinit var bubbleOverview: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Correctly initialize views using the root view passed to onViewCreated
        bubbleBudget = view.findViewById<TextView>(R.id.bubble_budget)
        bubbleOverview = view.findViewById<TextView>(R.id.bubble_overview)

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

        // Initially hide the edit icon (you can show it for certain fragments later)
        editIcon.visibility = View.GONE

        highlightSelectedBubble(bubbleBudget)

        // Set up listeners for bubbles
        bubbleBudget.setOnClickListener {
            highlightSelectedBubble(bubbleBudget)
            replaceFragment(BudgetFragment())
        }

        bubbleRemaining.setOnClickListener {
            highlightSelectedBubble(bubbleRemaining)
            replaceFragment(RemainingFragment())        }

        bubbleOverview.setOnClickListener {
            highlightSelectedBubble(bubbleOverview)
            replaceFragment(OverviewFragment())        }
    }

    private fun loadFragment(fragment: Fragment) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.dashboard_content_container, fragment)
            .commit()
    }

    private fun highlightSelectedBubble(selectedBubble: TextView) {
        // Reset all bubbles first
        bubbleBudget.setBackgroundResource(R.drawable.dashboard_bubble_unselected)
        bubbleRemaining.setBackgroundResource(R.drawable.dashboard_bubble_unselected)
        bubbleOverview.setBackgroundResource(R.drawable.dashboard_bubble_unselected)


        // Highlight the selected one
        selectedBubble.setBackgroundResource(R.drawable.dashboard_bubble_selected)
        selectedBubble.setTextColor(resources.getColor(android.R.color.white))

        when (selectedBubble) {
            bubbleBudget, bubbleRemaining -> editIcon.visibility = View.VISIBLE
            bubbleOverview -> editIcon.visibility = View.GONE
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        val transaction = parentFragmentManager.beginTransaction()
        transaction.replace(R.id.dashboard_content_container, fragment)
        transaction.addToBackStack(null) // Optional: Add to back stack to allow navigation back
        transaction.commit()
    }
}