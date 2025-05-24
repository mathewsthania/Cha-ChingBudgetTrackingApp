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

/** Onboarding pages -> Welcomes user to the app and explains a bit about the app */

class TutorialPage1Fragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_tutorial_page1, container, false)

        val btnNext = view.findViewById<LinearLayout>(R.id.nextButton1)

        // button allows user to go to the next onboarding page
        btnNext.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, TutorialPage2Fragment())
                .addToBackStack(null)
                .commit()
        }

        val skipButton = view.findViewById<TextView>(R.id.skipButton1)

        // skip button allows user to go straight to the home page -> skipping all other onboarding pages
        skipButton.setOnClickListener {
            goToHome()
        }

        return view
    }

    // method that redirects the user to the Home page
    private fun goToHome() {
        val activity = requireActivity() as MainActivity
        activity.setUpNavigation()
        activity.setSelectedTab(NavBarTabs.HOME)
    }
}