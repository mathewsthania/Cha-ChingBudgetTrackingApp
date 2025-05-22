package com.example.chaching2.fragments.overview

import android.icu.util.Calendar
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class SharedMonthViewModel : ViewModel() {
    private val _monthIndex = MutableLiveData(Calendar.getInstance().get(Calendar.MONTH))
    val monthIndex: LiveData<Int> = _monthIndex

    fun incrementMonth() {
        val next = (_monthIndex.value ?: 0) + 1
        _monthIndex.value = if (next > 11) 0 else next
    }

    fun decrementMonth() {
        val prev = (_monthIndex.value ?: 0) - 1
        _monthIndex.value = if (prev < 0) 11 else prev
    }
}