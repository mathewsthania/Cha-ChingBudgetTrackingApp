package com.example.chaching2.fragments.profile

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import com.example.chaching2.R
import java.io.File
import androidx.fragment.app.activityViewModels
import com.example.chaching2.utils.DarkModeUtil

import androidx.lifecycle.lifecycleScope
import com.example.chaching2.data.AppDatabase
import com.example.chaching2.data.dao.UserDAO
import com.example.chaching2.data.model.User
import com.example.chaching2.fragments.authentication.SessionManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProfileFragment : Fragment() {

    private lateinit var session: SessionManager
    private var currentUser: User? = null

    private lateinit var cameraLauncher: ActivityResultLauncher<Intent>
    private lateinit var galleryLauncher: ActivityResultLauncher<Intent>
    private var currentPhotoPath: String? = null
    private lateinit var profileImageView: ImageView
    private val viewModel: ProfileViewModel by activityViewModels()

    private val firestore = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        cameraLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    val profileImage = view?.findViewById<ImageView>(R.id.profileImage)
                    profileImage?.setImageBitmap(BitmapFactory.decodeFile(currentPhotoPath))

                    currentPhotoPath?.let { path ->
                        currentUser?.let { user ->
                            val updatedUser = user.copy(profilePicture = path)
                            currentUser = updatedUser
                            updateUserInFirebase(updatedUser)
                        }
                    }
                }
            }

        galleryLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    val uri = result.data?.data
                    uri?.let {
                        view?.findViewById<ImageView>(R.id.profileImage)?.setImageURI(it)
                        currentUser?.let { user ->
                            val updatedUser = user.copy(profilePicture = it.toString())
                            currentUser = updatedUser
                            updateUserInFirebase(updatedUser)
                        }
                    }
                }
            }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)
        session = SessionManager(requireContext())
        val uid = FirebaseAuth.getInstance().currentUser?.uid

        val profileImage = view.findViewById<ImageView>(R.id.profileImage)

        viewModel.selectedIcon.observe(viewLifecycleOwner) { iconResId ->
            iconResId?.let {
                profileImage.setImageResource(it)
            }
        }

        viewModel.loadIconFromFirestore()

        val nameTextView = view.findViewById<TextView>(R.id.name)
        val surnameTextView = view.findViewById<TextView>(R.id.surname)
        val usernameTextView = view.findViewById<TextView>(R.id.usersname)

        if (uid != null) {
            firestore.collection("users").document(uid).get()
                .addOnSuccessListener { doc ->
                    val user = doc.toObject(User::class.java)
                    if (user != null) {
                        currentUser = user
                        nameTextView.text = user.name
                        surnameTextView.text = user.surname
                        usernameTextView.text = user.username
                        view.findViewById<TextView>(R.id.gender).text = user.gender ?: "Not set"
                        view.findViewById<TextView>(R.id.birth).text = user.dateOfBirth ?: "Not set"
                        view.findViewById<TextView>(R.id.currency).text = user.currency ?: "ZAR"
                        view.findViewById<TextView>(R.id.profileName).text =
                            "${user.name} ${user.surname}"
                        loadProfilePicture(user.profilePicture, profileImage)
                    }
                }
        }

        view.findViewById<TextView>(R.id.editProfile).setOnClickListener {
            val dialog = ProfileImageDialogFragment()
            dialog.setGalleryLauncher(galleryLauncher)
            dialog.show(parentFragmentManager, "profile_image_dialog")
        }

        view.findViewById<TextView>(R.id.gender).setOnClickListener {
            val genderDialog = ProfileGenderDialogFragment()
            genderDialog.onGenderSelected = { gender ->
                view.findViewById<TextView>(R.id.gender).text = gender
                currentUser?.let {
                    val updatedUser = it.copy(gender = gender)
                    currentUser = updatedUser
                    updateUserInFirebase(updatedUser)
                }
            }
            genderDialog.show(parentFragmentManager, "gender_dialog")
        }

        view.findViewById<TextView>(R.id.birth).setOnClickListener {
            val calendarDialog =
                ProfileCalendarDialogFragment.newInstance("param1", "param2") { selectedDate ->
                    view.findViewById<TextView>(R.id.birth).text = selectedDate
                    currentUser?.let {
                        val updatedUser = it.copy(dateOfBirth = selectedDate)
                        currentUser = updatedUser
                        updateUserInFirebase(updatedUser)
                    }
                }
            calendarDialog.show(parentFragmentManager, "calendar_dialog")
        }

        view.findViewById<ImageButton>(R.id.cameraButton).setOnClickListener {
            val photoFile = createImageFile()
            photoFile?.let {
                val uri = FileProvider.getUriForFile(
                    requireContext(),
                    "com.example.chaching2.fileprovider",
                    it
                )
                val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, uri)
                cameraLauncher.launch(cameraIntent)
            }
        }

        view.findViewById<TextView>(R.id.currency).setOnClickListener {
            val currencies =
                arrayOf("ZAR (R)", "USD ($)", "EUR (€)", "GBP (£)", "JPY (¥)", "INR (₹)")
            AlertDialog.Builder(requireContext())
                .setTitle("Choose Currency")
                .setItems(currencies) { _, which ->
                    val selectedCurrencyCode = currencies[which].substringBefore(" ")
                    view.findViewById<TextView>(R.id.currency).text = currencies[which]
                    requireContext().getSharedPreferences("user_settings", Context.MODE_PRIVATE)
                        .edit().putString("currency", selectedCurrencyCode).apply()

                    currentUser?.let {
                        val updatedUser = it.copy(currency = selectedCurrencyCode)
                        currentUser = updatedUser
                        updateUserInFirebase(updatedUser)
                    }
                }.show()
        }

        val darkModeSwitch = view.findViewById<Switch>(R.id.switch_dark_mode)
        darkModeSwitch.isChecked = DarkModeUtil.isDarkModeEnabled(requireContext())
        darkModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            DarkModeUtil.setDarkMode(requireContext(), isChecked)
            requireActivity().recreate()
        }

        view.findViewById<TextView>(R.id.logout).setOnClickListener {
            LogoutDialogFragment().show(parentFragmentManager, "logout_dialog")
        }

        view.findViewById<TextView>(R.id.confirmPassword).setOnClickListener {
            ProfileChangePasswordDialogFragment().show(
                parentFragmentManager,
                "change_password_dialog"
            )
        }

        view.findViewById<ConstraintLayout>(R.id.profileShareButton).setOnClickListener {
            shareAppLink()
        }

        return view
    }

    private fun loadProfilePicture(profilePicture: String?, profileImage: ImageView) {
        if (viewModel.selectedIcon.value != null) return // already set by ViewModel

        if (!profilePicture.isNullOrEmpty()) {
            val resId = profilePicture.toIntOrNull()
            if (resId != null) {
                profileImage.setImageResource(resId)
            } else {
                profileImage.setImageURI(Uri.parse(profilePicture))
            }
        } else {
            profileImage.setImageResource(R.drawable.select_default_profile_icons)
        }
    }

    private fun createImageFile(): File? {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val storageDir = requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile("JPEG_${timestamp}_", ".jpg", storageDir).apply {
            currentPhotoPath = absolutePath
        }
    }

    private fun shareAppLink() {
        val appPackageName = requireContext().packageName
        val playStoreUrl = "https://play.google.com/store/apps/details?id=$appPackageName"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "Check out this app: $playStoreUrl")
        }
        startActivity(Intent.createChooser(intent, "Share via"))
    }

    private fun updateUserInFirebase(user: User) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            firestore.collection("users").document(uid)
                .set(user)
                .addOnSuccessListener {
                    Log.d("ProfileFragment", "User updated in Firebase")
                }
                .addOnFailureListener { e ->
                    Log.e("ProfileFragment", "Error updating user in Firebase", e)
                }
        }
    }
}