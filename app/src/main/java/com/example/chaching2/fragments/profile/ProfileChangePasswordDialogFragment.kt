package com.example.chaching2.fragments.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.example.chaching2.R

class ProfileChangePasswordDialogFragment : DialogFragment() {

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
        // Inflate the layout for this dialog fragment
        val view = inflater.inflate(R.layout.fragment_profile_change_password_dialog, container, false)

        // Find the EditTexts for old, new, and confirm new passwords
        val oldPasswordEditText = view.findViewById<EditText>(R.id.oldPasswordEditText)
        val newPasswordEditText = view.findViewById<EditText>(R.id.newPasswordEditText)
        val confirmPasswordEditText = view.findViewById<EditText>(R.id.confirmPasswordEditText)

        // Find the buttons for "Save" and "Cancel"
        val saveButton = view.findViewById<LinearLayout>(R.id.confirm_Button)  // Save button
        val cancelButton = view.findViewById<LinearLayout>(R.id.exit_Button)  // Cancel button

        // Handle Save button click
        saveButton.setOnClickListener {
            val oldPassword = oldPasswordEditText.text.toString()
            val newPassword = newPasswordEditText.text.toString()
            val confirmPassword = confirmPasswordEditText.text.toString()

            // Validate the passwords
            if (newPassword == confirmPassword) {
                // Implement your logic to save the new password
                // For example, you can call an API to update the password

                // Simulate successful password change with a Toast
                Toast.makeText(requireContext(), "Password successfully changed!", Toast.LENGTH_SHORT).show()

                // Dismiss the dialog after saving
                dismiss()
            } else {
                // Show a Toast if the passwords do not match
                Toast.makeText(requireContext(), "Passwords do not match. Please try again.", Toast.LENGTH_SHORT).show()
            }
        }

        // Handle Cancel button click
        cancelButton.setOnClickListener {
            dismiss()  // Dismiss the dialog when Cancel is clicked
        }

        return view
    }
}