package com.example.chaching2.fragments.authentication

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.text.InputType
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.example.chaching2.R
import com.example.chaching2.activities.MainActivity
import com.example.chaching2.fragments.onboarding.TutorialPage1Fragment
import com.example.chaching2.activities.NavBarTabs
import com.example.chaching2.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import androidx.core.content.res.ResourcesCompat

/**
 * SignInFragment handles user authentication.
 * Allows users to log in using their username and password.
 * Username and password is verified via Firestore and FirebaseAuth
 * Firestore also supports password reset functionality.
 */

class SignInFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_sign_in, container, false)

        // User interface references
        val forgotPasswordButton = view.findViewById<Button>(R.id.forgotPassword_Button)
        val usernameInput = view.findViewById<EditText>(R.id.username_Input)
        val passwordInput = view.findViewById<EditText>(R.id.password_Input)
        val signInButton = view.findViewById<LinearLayout>(R.id.logInButton)
        val togglePassword = view.findViewById<TextView>(R.id.togglePasswordText)

        // toggle password logic - show/ hide password
        val fredokaTypeface = ResourcesCompat.getFont(requireContext(), R.font.fredoka)

        togglePassword.setOnClickListener {
            val isPasswordHidden = passwordInput.inputType == InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD

            // password is hidden automatically
            if (isPasswordHidden) {
                passwordInput.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                togglePassword.text = "Hide"
                // show password
            } else {
                passwordInput.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                togglePassword.text = "Show"
            }

            passwordInput.typeface = fredokaTypeface
            // maintain cursor position at the end
            passwordInput.setSelection(passwordInput.text.length)
        }

        // forgot password button - click logic (if user cant remember password, it will direct them to showForgotPassword dialog)
        forgotPasswordButton.setOnClickListener {
            showForgotPasswordDialog()
        }

        // sign in logic  - if user clicks sign in button - will check username and password against data in firestore
        signInButton.setOnClickListener {
            // input username and password
            val username = usernameInput.text.toString().trim()
            val password = passwordInput.text.toString()

            // exception handling to validate that both fields are filled in
            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter both username and password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val firestore = Firebase.firestore
            // looks up user by username in firestore database
            firestore.collection("users")
                .whereEqualTo("username", username)
                .get()
                .addOnSuccessListener { documents ->
                    if (documents.isEmpty) {
                        // if username is not found it will display >
                        Toast.makeText(requireContext(), "Username not found", Toast.LENGTH_SHORT).show()
                        return@addOnSuccessListener
                    }

                    // gets user document details from firestore
                    val userDoc = documents.first()
                    val user = userDoc.toObject(User::class.java)
                    val email = user.email ?: ""

                    FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                // Save session data
                                val session = SessionManager(requireContext())
                                session.saveUsername(user.username)
                                session.saveName(user.name)

                                // Save Firestore user doc ID or hash
                                val userId = userDoc.id.hashCode().toLong()
                                session.saveUserId(userId)

                                val sharedPrefs = requireActivity().getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
                                sharedPrefs.edit().putLong("userId", userId).apply()

                                val prefs = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
                                val isFirstTime = prefs.getBoolean("is_first_time", true)
                                prefs.edit().putBoolean("is_logged_in", true).apply()

                                // if the user is new user - will redirect them to the first tutorial page - onboarding page
                                if (isFirstTime) {
                                    parentFragmentManager.beginTransaction()
                                        .replace(R.id.fragment_container, TutorialPage1Fragment())
                                        .commit()
                                } else {
                                    // if the user is not a new user - will direct them to the home page
                                    (requireActivity() as MainActivity).setUpNavigation()
                                    (requireActivity() as MainActivity).setSelectedTab(NavBarTabs.HOME)
                                }
                            } else {
                                // if sign-in fails >
                                val message = when (val exception = task.exception) {
                                    is FirebaseAuthInvalidCredentialsException -> "Incorrect password"
                                    else -> "Authentication failed: ${exception?.localizedMessage}"
                                }
                                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                            }
                        }
                }
                .addOnFailureListener {
                    Toast.makeText(requireContext(), "Sign-in failed: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        }

        // signUpLinkButton takes the user to the sign up page
        view.findViewById<Button>(R.id.signUpLink_Button).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, SignUpFragment())
                .addToBackStack(null)
                .commit()
        }

        // backButton takes the user back to the getStarted page
        view.findViewById<ImageView>(R.id.backButtonWelcome).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, WelcomePageFragment())
                .addToBackStack(null)
                .commit()
        }

        return view
    }

    // method that shows the reset password dialog - brings up field to enter email
    private fun showForgotPasswordDialog() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Reset Password")

        // field where user enters email address
        val input = EditText(requireContext())
        input.hint = "Enter your email"
        input.inputType = InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        input.setPadding(50, 40, 50, 40)
        builder.setView(input)

        builder.setPositiveButton("Send") { dialog, _ ->
            val email = input.text.toString().trim()
            if (email.isNotEmpty() && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                sendPasswordResetEmail(email)
            } else {
                Toast.makeText(requireContext(), "Please enter a valid email", Toast.LENGTH_SHORT).show()
            }
            dialog.dismiss()
        }

        builder.setNegativeButton("Cancel") { dialog, _ -> dialog.cancel() }
        builder.show()
    }

    // method that uses firebaseAuth to send an email to reset password.
    private fun sendPasswordResetEmail(email: String) {
        FirebaseAuth.getInstance().sendPasswordResetEmail(email)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(requireContext(), "Reset email sent to $email", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(requireContext(), "Failed to send reset email: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }
}