package com.example.chaching2.fragments.transactions

import android.app.Dialog
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.ViewGroup
import android.view.Window
import android.widget.CalendarView
import androidx.fragment.app.DialogFragment
import com.example.chaching2.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [AddTransactionCalendarDialogFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class AddTransactionCalendarDialogFragment(
    private val currentSelectedDate: String?,
    private val onDateSelected: (String) -> Unit
) : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.fragment_add_transaction_calendar_dialog)

        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.setCanceledOnTouchOutside(true)

        val calendarView = dialog.findViewById<CalendarView>(R.id.calendarView)

        if (!currentSelectedDate.isNullOrBlank()) {
            val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            try {
                val date = format.parse(currentSelectedDate)
                if (date != null) {
                    calendarView.date = date.time
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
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
        fun newInstance(currentSelectedDate: String?, onDateSelected: (String) -> Unit): AddTransactionCalendarDialogFragment {
            return AddTransactionCalendarDialogFragment(currentSelectedDate, onDateSelected)
        }
    }
}