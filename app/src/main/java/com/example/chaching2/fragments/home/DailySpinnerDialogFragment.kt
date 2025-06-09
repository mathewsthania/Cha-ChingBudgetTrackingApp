package com.example.chaching2.fragments.home

import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.icu.text.SimpleDateFormat
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import com.example.chaching2.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Date
import java.util.Locale

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [DailySpinnerDialogFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class DailySpinnerDialogFragment : DialogFragment() {

    private val pointOptions = listOf(10, 20, 25, 50, 5, 15)
    private val db = FirebaseFirestore.getInstance()
    private val uid = FirebaseAuth.getInstance().currentUser?.uid

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val view = LayoutInflater.from(context).inflate(R.layout.fragment_daily_spinner_dialog, null)
        val spinButton = view.findViewById<Button>(R.id.spinButton)
        val wheel = view.findViewById<SpinnerWheelView>(R.id.spinnerWheel)

        spinButton.setOnClickListener {
            val reward = pointOptions.random()
            val rotation = (360 * 5) + (reward * 6) // Simulated spin
            wheel.animate().rotationBy(rotation.toFloat()).setDuration(2000).start()

            spinButton.isEnabled = false
            addPointsToUser(reward)
            saveSpinnerDate()
        }

        return AlertDialog.Builder(requireContext())
            .setView(view)
            .setCancelable(false)
            .create()
    }

    private fun addPointsToUser(points: Int) {
        if (uid == null) return
        val ref = db.collection("users").document(uid)
            .collection("rewards").document("progress")

        ref.get().addOnSuccessListener { doc ->
            val currentPoints = doc.getLong("points") ?: 0L
            val newPoints = currentPoints + points
            val newLevel = calculateLevel(newPoints)

            ref.update("points", newPoints, "level", newLevel)
        }
    }

    private fun saveSpinnerDate() {
        val prefs = requireContext().getSharedPreferences("spinner_prefs", Context.MODE_PRIVATE)
        val today = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
        prefs.edit().putString("last_spin_date", today).apply()
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)
    }
}
