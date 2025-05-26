package com.example.chaching2.fragments.overview
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.chaching2.R
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.activityViewModels
import com.example.chaching2.fragments.authentication.SessionManager

class DashboardFragment : Fragment(R.layout.fragment_dashboard) {

    private val monthViewModel: SharedMonthViewModel by activityViewModels()

    private lateinit var bubbleBudget: TextView
    private lateinit var bubbleOverview: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize SessionManager and get user ID
        val sessionManager = SessionManager(requireContext())
        val userId = sessionManager.getUserId()

        // Initialize views
        bubbleBudget = view.findViewById(R.id.bubble_budget)
        bubbleOverview = view.findViewById(R.id.bubble_overview)

        val monthNames = arrayOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )

        // Initially show budget fragment and button
        highlightSelectedBubble(bubbleBudget)
        replaceFragment(BudgetFragment())

        bubbleBudget.setOnClickListener {
            highlightSelectedBubble(bubbleBudget)
            replaceFragment(BudgetFragment())
        }

        bubbleOverview.setOnClickListener {
            highlightSelectedBubble(bubbleOverview)
            replaceFragment(OverviewFragment())
        }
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
