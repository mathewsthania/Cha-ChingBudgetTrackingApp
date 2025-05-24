package com.example.chaching2.fragments.authentication

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.chaching2.R
import android.content.Context
import android.widget.Button

/** WelcomePageFragment - page that opens for when the user first opens the app (First Time users)
 * If the user is not new - page wont show */

class WelcomePageFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_welcome_page, container, false)

        // referencing getStarted button from xml
        val getStartedButton = view.findViewById<Button>(R.id.getStarted_button)

        // getStartedButton takes the user to the Sign In fragment
        getStartedButton.setOnClickListener {
            // Set first-time flag to false
            requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
                .edit().putBoolean("is_first_time", false).apply()

            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, SignInFragment())
                .addToBackStack(null)
                .commit()
        }
        return view
    }
}