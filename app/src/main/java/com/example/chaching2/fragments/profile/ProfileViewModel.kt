package com.example.chaching2.fragments.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class ProfileViewModel : ViewModel() {
    private val _selectedIcon = MutableLiveData<Int>()
    val selectedIcon: LiveData<Int> get() = _selectedIcon

    fun selectIcon(iconResId: Int) {
        _selectedIcon.value = iconResId
        // Also save it to preferences here if needed
    }
}