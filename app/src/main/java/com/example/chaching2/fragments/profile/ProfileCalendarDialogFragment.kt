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
        val closeButton = dialog.findViewById<View>(R.id.imageView37)  // Red button (close)
        val confirmButton = dialog.findViewById<View>(R.id.imageView38)  // Green button (confirm)
        confirmButton.setOnClickListener {
            // If a date is selected, pass it to the callback (onDateSelected)
            val selectedDate = calendarView.date
            val formattedDate = java.text.SimpleDateFormat("dd/MM/yyyy").format(selectedDate)
            onDateSelected(formattedDate)
            dismiss()  // Close the dialog after confirming
        }
        // Red button (close): Dismiss the dialog when clicked
        closeButton.setOnClickListener {
            dismiss()
        }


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