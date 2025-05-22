package com.example.chaching2.fragments.transactions

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import com.example.chaching2.R
import com.example.chaching2.activities.MainActivity
import com.google.android.material.textfield.TextInputEditText
import androidx.fragment.app.activityViewModels
import com.example.chaching2.data.viewmodel.SharedCategoryViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import android.widget.Toast
import com.example.chaching2.data.model.UserCategory

private var selectedIconRes:Int = R.drawable.category_choose_icon1_8

class AddNewCategoryFragment : Fragment() {

    private val viewModel: SharedCategoryViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        parentFragmentManager.setFragmentResultListener("iconRequestKey", this) { _, bundle ->
            val iconResId = bundle.getInt("selectedIcon")
            // Do something with it, like show it in an ImageView
            view?.findViewById<ImageView>(R.id.iconPlaceHolder)?.setImageResource(iconResId)
            selectedIconRes = iconResId
        }
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_add_new_category, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as? MainActivity)?.showNavigation(false)

        // Back Button
        val backButton = view.findViewById<ImageView>(R.id.backbutton_transaction)
        backButton.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // Choose Icon
        val chooseIcon = view.findViewById<androidx.cardview.widget.CardView>(R.id.choose_icon)
        chooseIcon.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, SelectIconFragment())
                .addToBackStack(null)
                .commit()
        }

        // Save Button
        val saveButton = view.findViewById<Button>(R.id.save_button1)
        saveButton.setOnClickListener {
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
            val databaseRef = FirebaseDatabase.getInstance().getReference("user_categories").child(userId)
            val newCategoryId = databaseRef.push().key

            if (newCategoryId == null) {
                Toast.makeText(requireContext(), "Error generating category ID", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val newCategory = UserCategory(
                categoryId = newCategoryId,
                categoryName = categoryName,
                iconResId = selectedIconRes
            )

            databaseRef.child(newCategoryId).setValue(newCategory)
                .addOnSuccessListener {
                    Toast.makeText(requireContext(), "Category saved!", Toast.LENGTH_SHORT).show()
                    if (parentFragmentManager.backStackEntryCount > 0) {
                        parentFragmentManager.popBackStack()
                    } else {
                        Log.w("AddCategoryFragment", "Back stack empty, cannot pop")
                    }
                }
                .addOnFailureListener { e ->
                    Toast.makeText(requireContext(), "Error saving category: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }
}