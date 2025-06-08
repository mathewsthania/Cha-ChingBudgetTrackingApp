package com.example.chaching2.fragments.transactions

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.chaching2.R
import com.example.chaching2.activities.MainActivity
import com.example.chaching2.data.model.UserCategory
import com.example.chaching2.data.viewmodel.SharedCategoryViewModel
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import java.util.*

private var selectedIconRes: Int = R.drawable.category_choose_icon1_8

class AddNewCategoryFragment : Fragment() {

    private val viewModel: SharedCategoryViewModel by activityViewModels()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        parentFragmentManager.setFragmentResultListener("iconRequestKey", this) { _, bundle ->
            val iconResId = bundle.getInt("selectedIcon")
            view?.findViewById<ImageView>(R.id.iconPlaceHolder)?.setImageResource(iconResId)
            selectedIconRes = iconResId
        }

        return inflater.inflate(R.layout.fragment_add_new_category, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as? MainActivity)?.showNavigation(false)

        view.findViewById<ImageView>(R.id.backbutton_transaction).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        view.findViewById<androidx.cardview.widget.CardView>(R.id.choose_icon).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, SelectIconFragment())
                .addToBackStack(null)
                .commit()
        }

        view.findViewById<Button>(R.id.save_button1).setOnClickListener {
            val categoryName = view.findViewById<TextInputEditText>(R.id.catNameInput)?.text.toString().trim()
            if (categoryName.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter a category name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val currentUser = FirebaseAuth.getInstance().currentUser
            if (currentUser == null) {
                Toast.makeText(requireContext(), "User not logged in", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val userId = currentUser.uid
            val newCategoryId = UUID.randomUUID().toString()

            val newCategory = UserCategory(
                categoryId = newCategoryId,
                categoryName = categoryName,
                iconResId = selectedIconRes
            )

            db.collection("user_categories")
                .document(userId)
                .collection("categories")
                .document(newCategoryId)
                .set(newCategory)
                .addOnSuccessListener {
                    Toast.makeText(requireContext(), "Category saved!", Toast.LENGTH_SHORT).show()
                    checkCustomCategoryChallenge(userId, requireContext())
                    parentFragmentManager.popBackStack()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(requireContext(), "Error saving category: ${e.message}", Toast.LENGTH_SHORT).show()
                    Log.e("AddNewCategoryFragment", "Firestore error", e)
                }
        }
    }

    fun checkCustomCategoryChallenge(uid: String, context: Context) {
        val db = FirebaseFirestore.getInstance()
        val calendar = Calendar.getInstance()
        val yearMonth = "${calendar.get(Calendar.YEAR)}${String.format("%02d", calendar.get(Calendar.MONTH) + 1)}"
        val challengeKey = "completedChallenges.custom_category_added_$yearMonth"

        val rewardsRef = db.collection("users").document(uid)
            .collection("rewards").document("progress")

        rewardsRef.get().addOnSuccessListener { doc ->
            val data = doc.data ?: emptyMap<String, Any>()
            val alreadyCompleted = data[challengeKey] as? Boolean ?: false

            if (!alreadyCompleted) {
                val currentPoints = (data["points"] as? Long) ?: 0L
                val newPoints = currentPoints + 25
                val newLevel = com.example.chaching2.fragments.home.calculateLevel(newPoints)

                val updates = mapOf(
                    "points" to newPoints,
                    "level" to newLevel,
                    challengeKey to true
                )

                rewardsRef.set(updates, SetOptions.merge()).addOnSuccessListener {
                    Toast.makeText(context, "✅ Custom Category Challenge Completed! +25 points", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}