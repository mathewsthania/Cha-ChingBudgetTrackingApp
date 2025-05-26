package com.example.chaching2.fragments.profile

import android.app.Dialog
import android.os.Bundle
import android.view.*
import android.widget.CalendarView
import androidx.fragment.app.DialogFragment
import com.example.chaching2.R
import java.text.SimpleDateFormat
import java.util.*

class ProfileCalendarDialogFragment(
    private val onDateSelected: (String) -> Unit
) : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.fragment_profile_calendar_dialog)
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.setCanceledOnTouchOutside(true)

        // cancel and confirm button
        val calendarView = dialog.findViewById<CalendarView>(R.id.calendarView)

        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val cal = Calendar.getInstance()
            cal.set(year, month, dayOfMonth)
            val formattedDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(cal.time)
            onDateSelected(formattedDate)
            dismiss()
        }

        return dialog
    }

    companion object {
        fun newInstance(param1: String, param2: String, onDateSelected: (String) -> Unit): ProfileCalendarDialogFragment {
            val fragment = ProfileCalendarDialogFragment(onDateSelected)
            fragment.arguments = Bundle().apply {
                putString("param1", param1)
                putString("param2", param2)
            }
            return fragment
        }
    }
}