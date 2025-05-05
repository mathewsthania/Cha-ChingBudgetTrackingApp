package com.example.chaching2.fragments.onbaording

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import com.example.chaching2.R
import com.example.chaching2.activities.MainActivity
import com.example.chaching2.onboarding.TutorialPage2Fragment

class TutorialPage1Fragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_tutorial_page1, container, false)

        val btnNext1 = view.findViewById<LinearLayout>(R.id.nextButton1)

        btnNext1.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, TutorialPage2Fragment())
                .addToBackStack(null)
                .commit()
        }

        val skipButton = view.findViewById<TextView>(R.id.skipButton1)

        skipButton.setOnClickListener {
            goToHome()
        }

        return view
    }

    private fun goToHome() {
        val activity = requireActivity() as MainActivity
        activity.setUpNavigation()
        activity.setSelectedTab("home")
    }
}