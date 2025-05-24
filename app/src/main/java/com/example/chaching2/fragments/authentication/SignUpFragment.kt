package com.example.chaching2.fragments.authentication

import android.content.Context
import android.os.Bundle
import android.text.InputType
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.example.chaching2.R
import com.example.chaching2.data.AppDatabase
import com.example.chaching2.data.dao.UserDAO
import com.example.chaching2.data.model.User
import com.example.chaching2.databinding.FragmentSignUpBinding
import com.example.chaching2.fragments.onboarding.TutorialPage1Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * SignUpFragment handles user registration.
 * This page allows user to enter/ input their name, surname, email, username, and password.
 * This data is also validated - checking whether the username exists already, email etc.
 * Account is created through FirebaseAuth - if successful, user is directed to the onboarding pages
 */

class SignUpFragment : Fragment() {

    // view binding which allows us to access User interface components
    private var _binding: FragmentSignUpBinding? = null
    private val binding get() = _binding!!

    private lateinit var userDao: UserDAO
    private lateinit var auth: FirebaseAuth

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSignUpBinding.inflate(inflater, container, false)
        val view = binding.root // inflates view using view binding

        val togglePassword = view.findViewById<TextView>(R.id.togglePasswordText)

        // handles the show/hide toggle password logic
        togglePassword.setOnClickListener {
            val currentTypeface = binding.password.typeface

            val isPasswordHidden = binding.password.inputType ==
                    (InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)

            if (isPasswordHidden) {
                // Hide password
                binding.password.inputType =
                    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                togglePassword.text = "Hide"
            } else {
                // Show password
                binding.password.inputType =
                    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                togglePassword.text = "Show"
            }

            // restoring typeface - font of the actual text field (fredoka)
            binding.password.typeface = currentTypeface

            // Move cursor to the end after toggling
            binding.password.setSelection(binding.password.text?.length ?: 0)
        }

        val database = AppDatabase.getDatabase(requireContext())
        userDao = database.userDAO()
        auth = FirebaseAuth.getInstance()
        val firestore = Firebase.firestore // firestore added
        binding.signUpButton.setOnClickListener {
            handleSignUp()
        }

        // backButton navigates back to the signIn page
        binding.backButtonSignIn.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, SignInFragment())
                .addToBackStack(null)
                .commit()
        }

        return view
    }

    // method that handles signing up
    private fun handleSignUp() {
        val firestore = Firebase.firestore

        // gets all the users inputted values
        val name = binding.name.text.toString().trim()
        val surname = binding.surname.text.toString().trim()
        val email = binding.email.text.toString().trim()
        val username = binding.username.text.toString().trim()
        val password = binding.password.text.toString().trim()

        // exception handling to validate that there are no empty fields
        if (name.isEmpty() || surname.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(requireContext(), "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return
        }

        // exception handling to validate that the email is in the correct format
        if (!email.contains("@")) {
            Toast.makeText(requireContext(), "Email must contain '@'", Toast.LENGTH_SHORT).show()
            return
        }

        // exception handling to validate that the password strength is correct (contains Uppercase, number and symbol)
        val passwordPattern = Regex("^(?=.*[A-Z])(?=.*[!*#\$*&@]).{6,}$")
        if (!password.matches(passwordPattern)) {
            Toast.makeText(
                requireContext(),
                "Password must be at least 6 characters, include an uppercase letter and a symbol (!*#\$*&@)",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        showLoading(true)

        // exception handling to check if username already exists in Firestore
        firestore.collection("users").whereEqualTo("username", username).get()
            .addOnSuccessListener { documents ->
                // if it does already exist
                if (!documents.isEmpty) {
                    showLoading(false)
                    Toast.makeText(requireContext(), "Username already exists", Toast.LENGTH_SHORT).show()
                // if it does not exist, create users account
                } else {
                    createFirebaseUser(name, surname, email, username, password)
                }
            }
            .addOnFailureListener {
                showLoading(false)
                Toast.makeText(requireContext(), "Error checking username: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    // method to register user with FirebaseAuth and store user in firestore
    private fun createFirebaseUser(name: String, surname: String, email: String, username: String, password: String) {
        val firestore = Firebase.firestore

        // creates firebase user with email and password
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val firebaseUser = auth.currentUser
                    val firebaseUid = firebaseUser?.uid ?: ""

                    val newUser = User(
                        uid = firebaseUid,
                        name = name,
                        surname = surname,
                        username = username,
                        email = email
                    )

                    // saves user to firestore
                    firestore.collection("users").document(firebaseUid).set(newUser)
                        .addOnSuccessListener {
                            lifecycleScope.launch {
                                val userId = withContext(Dispatchers.IO) {
                                    userDao.insertUser(newUser)
                                }

                                // saves session - using session manager
                                val session = SessionManager(requireContext())
                                session.saveUsername(username)
                                session.saveName(name)
                                session.saveUserId(userId)

                                val sharedPref = requireContext().getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
                                sharedPref.edit().putLong("userId", userId).apply()

                                // hide loading - and take user to the onboarding pages
                                showLoading(false)

                                parentFragmentManager.beginTransaction()
                                    .replace(R.id.fragment_container, TutorialPage1Fragment())
                                    .commit()
                            }
                        }
                        .addOnFailureListener { e ->
                            showLoading(false)
                            Toast.makeText(requireContext(), "Failed to save user: ${e.message}", Toast.LENGTH_LONG).show()
                        }

                } else {
                    showLoading(false)
                    // if inputs are incorrect - show specific error messages
                    val errorMsg = when (val exception = task.exception) {
                        is FirebaseAuthUserCollisionException -> "Email already in use"
                        is FirebaseAuthWeakPasswordException -> "Weak password"
                        is FirebaseAuthInvalidCredentialsException -> "Invalid email"
                        else -> exception?.localizedMessage ?: "Sign-up failed"
                    }

                    Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_LONG).show()
                }
            }
    }

    // method to show loading
    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.signUpButton.isEnabled = !isLoading
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}