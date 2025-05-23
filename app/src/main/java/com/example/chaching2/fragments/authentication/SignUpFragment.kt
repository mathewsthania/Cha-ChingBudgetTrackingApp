package com.example.chaching2.fragments.authentication


import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class SignUpFragment : Fragment() {

    private var _binding: FragmentSignUpBinding? = null
    private val binding get() = _binding!!

    private lateinit var userDao: UserDAO
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSignUpBinding.inflate(inflater, container, false)
        val view = binding.root

        val database = AppDatabase.getDatabase(requireContext())
        userDao = database.userDAO()
        auth = FirebaseAuth.getInstance()
        val firestore = Firebase.firestore // firestore added
        binding.signUpButton.setOnClickListener {
            handleSignUp()
        }

        binding.backButtonSignIn.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, SignInFragment())
                .addToBackStack(null)
                .commit()
        }

        return view
    }

    private fun handleSignUp() {
        val firestore = Firebase.firestore

        val name = binding.name.text.toString().trim()
        val surname = binding.surname.text.toString().trim()
        val email = binding.email.text.toString().trim()
        val username = binding.username.text.toString().trim()
        val password = binding.password.text.toString().trim()

        if (name.isEmpty() || surname.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(requireContext(), "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return
        }

        if (!email.contains("@")) {
            Toast.makeText(requireContext(), "Email must contain '@'", Toast.LENGTH_SHORT).show()
            return
        }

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

        // Check if username already exists in Firebase Realtime DB
        firestore.collection("users").whereEqualTo("username", username).get()
            .addOnSuccessListener { documents ->
                if (!documents.isEmpty) {
                    showLoading(false)
                    Toast.makeText(requireContext(), "Username already exists", Toast.LENGTH_SHORT).show()
                } else {
                    createFirebaseUser(name, surname, email, username, password)
                }
            }
            .addOnFailureListener {
                showLoading(false)
                Toast.makeText(requireContext(), "Error checking username: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun createFirebaseUser(name: String, surname: String, email: String, username: String, password: String) {
        val firestore = Firebase.firestore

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

                    firestore.collection("users").document(firebaseUid).set(newUser)
                        .addOnSuccessListener {
                            lifecycleScope.launch {
                                val userId = withContext(Dispatchers.IO) {
                                    userDao.insertUser(newUser)
                                }

                                val session = SessionManager(requireContext())
                                session.saveUsername(username)
                                session.saveName(name)
                                session.saveUserId(userId)

                                val sharedPref = requireContext().getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
                                sharedPref.edit().putLong("userId", userId).apply()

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

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.signUpButton.isEnabled = !isLoading
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}