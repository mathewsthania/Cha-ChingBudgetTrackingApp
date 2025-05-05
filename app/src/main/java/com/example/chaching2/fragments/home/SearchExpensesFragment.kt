package com.example.chaching2.fragments.home

import android.content.DialogInterface
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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
 * Use the [SearchExpensesFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class SearchExpensesFragment : DialogFragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    private var listener: OnDateSelectedListener? = null
    private var isFromDate: Boolean = true // default


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            isFromDate = it.getBoolean(ARG_IS_FROM_DATE, true)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_search_expenses, container, false)

        val calendarView = view.findViewById<CalendarView>(R.id.calendarView) // use your actual ID

        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val calendar = Calendar.getInstance()
            calendar.set(year, month, dayOfMonth)

            val sdf = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())
            val selectedDate = sdf.format(calendar.time)

            listener?.onDateSelected(selectedDate, isFromDate)
            dismiss()
        }

        return view
    }


    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)
    }

    interface OnDateSelectedListener {
        fun onDateSelected(date: String, isFromDate: Boolean)
    }

    fun setOnDateSelectedListener(listener: OnDateSelectedListener) {
        this.listener = listener
    }

    interface OnDialogDismissListener {
        fun onDialogDismissed(isFromDate: Boolean)
    }

    private var dismissListener: OnDialogDismissListener? = null

    fun setOnDialogDismissListener(listener: OnDialogDismissListener) {
        dismissListener = listener
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        // Notify the listener when the dialog is dismissed
        dismissListener?.onDialogDismissed(param1 == "true")
    }


    companion object {
        private const val ARG_IS_FROM_DATE = "isFromDate"

        @JvmStatic
        fun newInstance(isFromDate: Boolean): SearchExpensesFragment {
            val fragment = SearchExpensesFragment()
            fragment.arguments = Bundle().apply {
                putBoolean(ARG_IS_FROM_DATE, isFromDate)
            }
            return fragment
        }
    }
}