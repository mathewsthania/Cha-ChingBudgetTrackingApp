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
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth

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
        val saveButton = view.findViewById<LinearLayout>(R.id.saveButton)  // Save button
        val cancelButton = view.findViewById<LinearLayout>(R.id.exit_Button)  // Cancel button

        // Handle Save button click
        saveButton.setOnClickListener {
            val oldPassword = oldPasswordEditText.text.toString()
            val newPassword = newPasswordEditText.text.toString()
            val confirmPassword = confirmPasswordEditText.text.toString()

            val user = FirebaseAuth.getInstance().currentUser

            if (newPassword != confirmPassword) {
                Toast.makeText(requireContext(), "Passwords do not match.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (user != null && user.email != null) {
                // Re-authenticate the user
                val credential = EmailAuthProvider.getCredential(user.email!!, oldPassword)
                user.reauthenticate(credential)
                    .addOnSuccessListener {
                        // Now update the password
                        user.updatePassword(newPassword)
                            .addOnSuccessListener {
                                Toast.makeText(requireContext(), "Password successfully changed!", Toast.LENGTH_SHORT).show()
                                dismiss()
                            }
                            .addOnFailureListener { e ->
                                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_LONG).show()
                            }
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(requireContext(), "Authentication failed: ${e.message}", Toast.LENGTH_LONG).show()
                    }
            } else {
                Toast.makeText(requireContext(), "User not authenticated.", Toast.LENGTH_SHORT).show()
            }
        }

        // Handle Cancel button click
        cancelButton.setOnClickListener {
            dismiss()  // Dismiss the dialog when Cancel is clicked
        }

        return view
    }
}