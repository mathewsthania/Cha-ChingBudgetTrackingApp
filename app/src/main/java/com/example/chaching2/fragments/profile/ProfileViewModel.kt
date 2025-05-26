package com.example.chaching2.fragments.profile

import android.app.Application
import androidx.lifecycle.*
import com.example.chaching2.fragments.authentication.SessionManager
import com.google.firebase.firestore.FirebaseFirestore

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val _selectedIcon = MutableLiveData<Int>()
    val selectedIcon: LiveData<Int> get() = _selectedIcon

    private val firestore = FirebaseFirestore.getInstance()
    private val context = application.applicationContext
    private val sessionManager = SessionManager(context)

    fun selectIcon(iconResId: Int) {
        _selectedIcon.value = iconResId
    }

    fun loadIconFromFirestore() {
        val username = sessionManager.getUsername()
        if (username != null) {
            firestore.collection("users").document(username).get()
                .addOnSuccessListener { doc ->
                    val iconString = doc.getString("profilePicture")
                    val iconResId = iconString?.toIntOrNull()
                    if (iconResId != null) {
                        _selectedIcon.value = iconResId
                    }
                }
        }
    }
}