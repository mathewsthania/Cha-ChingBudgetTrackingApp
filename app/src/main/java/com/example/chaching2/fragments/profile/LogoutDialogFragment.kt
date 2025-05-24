package com.example.chaching2.fragments.profile

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.Fragment
import com.example.chaching2.R
import com.example.chaching2.activities.MainActivity
import com.example.chaching2.fragments.authentication.SignInFragment

class LogoutDialogFragment : DialogFragment() {
    // making the pop up transparent and so that it displays like a popup
    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)
    }
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_logout_dialog, container, false)

        // Initialize buttons
        val logoutButton = view.findViewById<Button>(R.id.button)  // Find the Log Out button
        val cancelButton = view.findViewById<Button>(R.id.button2)  // Find the Cancel button

        // Handle Log Out Button Click
        logoutButton.setOnClickListener {
            val prefs = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
            prefs.edit().putBoolean("is_logged_in", false).apply()

            // Hide bottom nav
            (activity as? MainActivity)?.showNavigation(false)

            // Navigate to SignInFragment
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, SignInFragment())
                .commit()

            dismiss()
        }

        // Handle Cancel Button Click
        cancelButton.setOnClickListener {
            // Dismiss the dialog when Cancel is clicked
            dismiss()  // Close the dialog
        }

        return view
    }
}