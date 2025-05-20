package com.example.chaching2.fragments.authentication

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import com.example.chaching2.R
import com.example.chaching2.activities.MainActivity
import com.example.chaching2.data.AppDatabase
import com.example.chaching2.data.dao.UserDAO
import com.example.chaching2.fragments.onboarding.TutorialPage1Fragment
import androidx.lifecycle.lifecycleScope
import com.example.chaching2.activities.NavBarTabs
import com.example.chaching2.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SignInFragment : Fragment() {

    private lateinit var userDao: UserDAO

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_sign_in, container, false)

        userDao = AppDatabase.getDatabase(requireContext()).userDAO()

        val usernameInput = view.findViewById<EditText>(R.id.username_Input)
        val passwordInput = view.findViewById<EditText>(R.id.password_Input)
        val signInButton = view.findViewById<LinearLayout>(R.id.logInButton)

        signInButton.setOnClickListener {
            val username = usernameInput.text.toString().trim()
            val password = passwordInput.text.toString()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter both username and password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val usersRef = FirebaseDatabase.getInstance().getReference("users")

            usersRef.orderByChild("username").equalTo(username)
                .addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        if (!snapshot.exists()) {
                            Toast.makeText(requireContext(), "Username not found", Toast.LENGTH_SHORT).show()
                            return
                        }

                        val userSnapshot = snapshot.children.first()
                        val user = userSnapshot.getValue(User::class.java)

                        if (user?.email.isNullOrBlank() || user.username.isNullOrBlank()) {
                            Toast.makeText(requireContext(), "User data is incomplete", Toast.LENGTH_SHORT).show()
                            return
                        }

                        val email = user.email!!

                        FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password)
                            .addOnCompleteListener { task ->
                                if (task.isSuccessful) {
                                    viewLifecycleOwner.lifecycleScope.launch {
                                        val userId = withContext(Dispatchers.IO) {
                                            val existingUser = userDao.getUserByUsername(user.username)
                                            if (existingUser == null) {
                                                userDao.insertUser(user)
                                            }
                                            userDao.getUserByUsername(user.username)?.userId ?: 0L
                                        }

                                        val session = SessionManager(requireContext())
                                        session.saveUsername(user.username)
                                        session.saveName(user.name)
                                        session.saveUserId(userId)

                                        val sharedPrefs = requireActivity().getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
                                        sharedPrefs.edit().putLong("userId", userId).apply()

                                        val prefs = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
                                        val isFirstTime = prefs.getBoolean("is_first_time", true)
                                        prefs.edit().putBoolean("is_logged_in", true).apply()

                                        if (isFirstTime) {
                                            parentFragmentManager.beginTransaction()
                                                .replace(R.id.fragment_container, TutorialPage1Fragment())
                                                .commit()
                                        } else {
                                            (requireActivity() as MainActivity).setUpNavigation()
                                            (requireActivity() as MainActivity).setSelectedTab(NavBarTabs.HOME)
                                        }
                                    }
                                } else {
                                    val message = when (val exception = task.exception) {
                                        is FirebaseAuthInvalidCredentialsException -> "Incorrect password"
                                        else -> "Authentication failed: ${exception?.localizedMessage}"
                                    }
                                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                                }
                            }
                    }

                    override fun onCancelled(error: DatabaseError) {
                        Toast.makeText(requireContext(), "Database error: ${error.message}", Toast.LENGTH_LONG).show()
                    }
                })
        }

        val signUpLinkButton = view.findViewById<Button>(R.id.signUpLink_Button)
        signUpLinkButton.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, SignUpFragment())
                .addToBackStack(null)
                .commit()
        }

        val backButton = view.findViewById<ImageView>(R.id.backButtonWelcome)
        backButton.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, WelcomePageFragment())
                .addToBackStack(null)
                .commit()
        }

        return view
    }
}
