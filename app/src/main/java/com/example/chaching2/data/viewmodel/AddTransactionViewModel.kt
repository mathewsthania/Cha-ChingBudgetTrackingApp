package com.example.chaching2.data.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel

data class CategoryItem(val text: String, val iconResId: Int)

class AddTransactionViewModel : ViewModel() {
    var selectedUri: Uri? = null
}

class SharedCategoryViewModel : ViewModel() {
    val categories = mutableListOf<CategoryItem>()
}
