package com.example.chaching2.fragments.onboarding


import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import com.example.chaching2.R
import com.example.chaching2.activities.MainActivity
import com.example.chaching2.activities.NavBarTabs

class TutorialPage2Fragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_tutorial_page2, container, false)

        val btnNext1 = view.findViewById<LinearLayout>(R.id.nextButton2)

        btnNext1.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, TutorialPage3Fragment())
                .addToBackStack(null)
                .commit()
        }
        val skipButton = view.findViewById<TextView>(R.id.skipButton2)

        skipButton.setOnClickListener {
            goToHome()
        }

        return view
    }

    private fun goToHome() {
        val activity = requireActivity() as MainActivity
        activity.setUpNavigation()
        activity.setSelectedTab(NavBarTabs.HOME)
    }
}