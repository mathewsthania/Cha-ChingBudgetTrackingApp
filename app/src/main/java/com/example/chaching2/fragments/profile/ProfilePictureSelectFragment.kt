package com.example.chaching2.fragments.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentTransaction
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.chaching2.R
import com.example.chaching2.data.AppDatabase
import com.example.chaching2.fragments.authentication.SessionManager
import kotlinx.coroutines.launch

class ProfilePictureSelectFragment : Fragment() {

    private val viewModel: ProfileViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile_picture_select, container, false)

        // Loop through all child views and find icons with tag = "profile_icon"
        val rootViewGroup = view as ViewGroup
        setClickListenersRecursively(rootViewGroup)


        // Find the arrow ImageView by its ID
        val arrowImageView = view.findViewById<ImageView>(R.id.imageView) // Assuming the arrow has the ID "imageView"

        // Set an OnClickListener to handle the arrow click
        arrowImageView.setOnClickListener {
            // When the arrow is clicked, replace the current fragment with ProfileFragment
            val fragmentTransaction: FragmentTransaction = parentFragmentManager.beginTransaction()
            val profileFragment = ProfileFragment()  // Your ProfileFragment
            fragmentTransaction.replace(
                R.id.fragment_container,
                profileFragment
            )  // Replace with your container ID
            fragmentTransaction.addToBackStack(null)  // Optionally, add to back stack if you want to allow going back to the previous fragment
            fragmentTransaction.commit()
        }
        return view
    }

    private fun setClickListenersRecursively(parent: ViewGroup) {
        for (i in 0 until parent.childCount) {
            val child = parent.getChildAt(i)

            if (child is ViewGroup) {
                setClickListenersRecursively(child)
            } else if (child is ImageView && child.tag == "profile_icon") {
                val iconRes = (child.drawable.constantState)?.let { state ->
                    // Try to reassign drawable to resource ID
                    getDrawableResourceIdFromImage(child)
                }
                if (iconRes != null) {
                    child.setOnClickListener {
                        viewModel.selectIcon(iconRes)
                        saveToPreferences(iconRes)
                        parentFragmentManager.popBackStack()
                    }
                }
            }
        }
    }

    private fun getDrawableResourceIdFromImage(imageView: ImageView): Int? {
        // Manually assign each imageView's drawable to its resource ID (safe mapping)
        return when (imageView.id) {
            R.id.imageView5 -> R.drawable.select_profile_icons
            R.id.imageView6 -> R.drawable.select_profile_icons1_0
            R.id.imageView7 -> R.drawable.select_profile_icons1_2
            R.id.imageView8 -> R.drawable.select_profile_icons1_3
            R.id.imageView10 -> R.drawable.select_profile_icons1_5
            R.id.imageView11 -> R.drawable.select_profile_icons1_4
            R.id.imageView12 -> R.drawable.select_profile_icons1_6
            R.id.imageView13 -> R.drawable.select_profile_icons1_7
            R.id.imageView14 -> R.drawable.select_profile_icons1_8
            R.id.imageView15 -> R.drawable.select_profile_icons1_9
            R.id.imageView16 -> R.drawable.select_profile_icons2_0
            R.id.imageView17 -> R.drawable.select_profile_icons2_2
            R.id.imageView18 -> R.drawable.select_profile_icons2_3
            R.id.imageView19 -> R.drawable.select_profile_icons2_4
            R.id.imageView20 -> R.drawable.select_profile_icons2_5
            R.id.imageView21 -> R.drawable.select_profile_icons2_6
            R.id.imageView22 -> R.drawable.select_profile_icons2_7
            R.id.imageView23 -> R.drawable.select_profile_icons2_8
            R.id.imageView24 -> R.drawable.select_profile_icons2_9
            R.id.imageView25 -> R.drawable.select_profile_icons3
            R.id.imageView26 -> R.drawable.select_default_profile_icons
            R.id.imageView27 -> R.drawable.select_profile_icons3_2
            R.id.imageView28 -> R.drawable.select_profile_icons4
            R.id.imageView29 -> R.drawable.select_profile_icons5
            R.id.imageView30 -> R.drawable.select_profile_icons5
            R.id.imageView31 -> R.drawable.select_profile_icons6
            R.id.imageView32 -> R.drawable.select_profile_icons7
            R.id.imageView33 -> R.drawable.select_profile_icons8
            R.id.imageView34 -> R.drawable.select_profile_icons9
            R.id.imageView35 -> R.drawable.select_profile_iconss
            else -> null
        }
    }

    private fun saveToPreferences(resId: Int) {
        val sharedPref = requireContext().getSharedPreferences("profile_prefs", 0)
        sharedPref.edit().putInt("profile_icon", resId).apply()

        // Also save to Room DB
        val sessionManager = SessionManager(requireContext())
        val db = AppDatabase.getDatabase(requireContext())
        val userDao = db.userDAO()
        val username = sessionManager.getUsername()

        if (username != null) {
            // Update user in coroutine
            lifecycleScope.launch {
                val user = userDao.getUserByUsername(username)
                if (user != null) {
                    val updatedUser = user.copy(profilePicture = resId.toString()) // store resId as String
                    userDao.updateUser(updatedUser)
                }
            }
        }
    }
}