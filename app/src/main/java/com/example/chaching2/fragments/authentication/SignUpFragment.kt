package com.example.chaching2.fragments.authentication


import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.example.chaching2.R
import com.example.chaching2.data.AppDatabase
import com.example.chaching2.data.model.User
import com.example.chaching2.fragments.onbaording.TutorialPage1Fragment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class SignUpFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_sign_up, container, false)

        val signUpButton = view.findViewById<LinearLayout>(R.id.signUp_Button)

        val etname = view.findViewById<EditText>(R.id.name)
        val etsurname = view.findViewById<EditText>(R.id.surname)
        val etEmail = view.findViewById<EditText>(R.id.email)
        val etUsername = view.findViewById<EditText>(R.id.username)
        val etPassword = view.findViewById<EditText>(R.id.password)

        val database = AppDatabase.getDatabase(requireContext())
        val userDao = database.userDAO()

        signUpButton.setOnClickListener {
            val name = etname.text.toString().trim()
            val surname = etsurname.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (name.isEmpty() || surname.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill in all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Email must contain "@"
            if (!email.contains("@")) {
                Toast.makeText(requireContext(), "Email must contain '@'", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Password rules: minimum 6 chars, one uppercase, one special symbol
            val specialCharPattern = "[!*#\$*&@]".toRegex()
            val hasUppercase = password.any { it.isUpperCase() }
            val hasSpecialChar = specialCharPattern.containsMatchIn(password)

            if (password.length < 6 || !hasUppercase || !hasSpecialChar) {
                Toast.makeText(
                    requireContext(),
                    "Password must be at least 6 characters and include an uppercase letter and a symbol (!*#\$*&@)",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                try {
                    val existingEmailUser = withContext(Dispatchers.IO) {
                        userDao.getUserByEmail(email)
                    }
                    val existingUsernameUser = withContext(Dispatchers.IO) {
                        userDao.getUserByUsername(username)
                    }

                    if (existingEmailUser != null) {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(requireContext(), "Email already registered", Toast.LENGTH_SHORT).show()
                        }
                    } else if (existingUsernameUser != null) {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(requireContext(), "Username already taken", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        val newUser = User(
                            name = name,
                            surname = surname,
                            username = username,
                            email = email,
                            password = password
                        )

                        val userId = withContext(Dispatchers.IO) {
                            userDao.insertUser(newUser)
                        }

                        withContext(Dispatchers.Main) {
                            val prefs = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
                            prefs.edit()
                                .putBoolean("is_logged_in", true)
                                .putLong("USER_ID", userId)
                                .apply()

                            val session = SessionManager(requireContext())
                            session.saveUsername(username)
                            session.saveName(name)

                            parentFragmentManager.beginTransaction()
                                .replace(R.id.fragment_container, TutorialPage1Fragment())
                                .commit()
                        }
                    }

                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(requireContext(), "An error occurred: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                        Log.e("SignUp", "Error during sign up", e)
                    }
                }
            }
        }

        val backButton = view.findViewById<ImageView>(R.id.backButtonSignIn)
        backButton.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, SignInFragment())
                .addToBackStack(null)
                .commit()
        }

        return view
    }
}