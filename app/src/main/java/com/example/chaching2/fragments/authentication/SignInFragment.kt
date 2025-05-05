package com.example.chaching2.fragments.authentication


import android.content.Context
import android.os.Bundle
import android.util.Log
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
import com.example.chaching2.fragments.home.HomeFragment
import com.example.chaching2.fragments.onbaording.TutorialPage1Fragment
import androidx.lifecycle.lifecycleScope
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

            lifecycleScope.launch {
                try {
                    val user = withContext(Dispatchers.IO) {
                        userDao.getUserByUsernameAndPassword(username, password)
                    }

                    if (user != null) {
                        // Save session info
                        val session = SessionManager(requireContext())
                        session.saveUsername(user.username)
                        session.saveName(user.name)

                        // Save user ID
                        val sharedPrefs = requireActivity().getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
                        sharedPrefs.edit().putLong("userId", user.userId).apply()

                        val prefs = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
                        val isFirstTime = prefs.getBoolean("is_first_time", true)
                        prefs.edit().putBoolean("is_logged_in", true).apply()

                        if (isFirstTime) {
                            parentFragmentManager.beginTransaction()
                                .replace(R.id.fragment_container, TutorialPage1Fragment())
                                .commit()
                        } else {
                            (requireActivity() as MainActivity).setUpNavigation()
                            (requireActivity() as MainActivity).setSelectedTab("home")
                        }

                    } else {
                        // 👉 Clearer error message for incorrect login
                        Toast.makeText(requireContext(), "Username or password is incorrect", Toast.LENGTH_SHORT).show()
                    }

                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Sign-in failed: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                    Log.e("SignIn", "Error signing in", e)
                }
            }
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