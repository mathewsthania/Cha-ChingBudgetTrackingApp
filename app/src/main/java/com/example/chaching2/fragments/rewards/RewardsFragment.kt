package com.example.chaching2.fragments.rewards

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.bumptech.glide.Glide
import com.example.chaching2.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

class RewardsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_rewards, container, false)

        // Making the "Challenges" and "Rewards" options on the Rewards Page Clickable

        // Finding the Challenges Container Layout and set an Onclick Listener to it so that it can redirect to the Challenges Page
        val challengesLayout = view.findViewById<LinearLayout>(R.id.challengesContainer)
        challengesLayout.setOnClickListener {

            // Navigate to Challenges Fragment
            val fragment = ChallengesFragment()
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit()
        }

        // notifications button
        val notfications = view.findViewById<LinearLayout>(R.id.notificationButton)
        notfications.setOnClickListener {
            val dialog = ConfirmNotificationDialog()
            dialog.listener = object : ConfirmNotificationDialog.ConfirmNotificationListener {
                override fun onConfirmNotifcation() {
                    enableNotifications()
                }
            }
            dialog.show(parentFragmentManager, "ConfirmNotificationDialog")
        }


        // Rewards popup logic
        val rewardsLayout = view.findViewById<LinearLayout>(R.id.rewardsContainer)
        rewardsLayout.setOnClickListener {
            val dialog = RewardsDialogFragment()
            dialog.show(parentFragmentManager, "RewardsDialog")
        }


        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val levelLabel = view.findViewById<TextView>(R.id.levelLabel)
        val nextLevelText = view.findViewById<TextView>(R.id.tvNextLevel)
        val pointsLabel = view.findViewById<TextView>(R.id.levelPointsLabel)
        val levelView = view.findViewById<View>(R.id.progressLevel)
        val progressBarBackground = view.findViewById<FrameLayout>(R.id.progressBarBackground)

        view.post {
            progressBarBackground.viewTreeObserver.addOnGlobalLayoutListener {
                val uid =
                    FirebaseAuth.getInstance().currentUser?.uid ?: return@addOnGlobalLayoutListener

                val rewardsRef = FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(uid)
                    .collection("rewards")
                    .document("progress")

                rewardsRef.get().addOnSuccessListener { snapshot ->

                    if (!isAdded) return@addOnSuccessListener

                    val prefs = requireContext().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
                    val prevLevel = prefs.getInt("cached_level", 1)
                    val points = snapshot.getLong("points") ?: 0
                    val level = snapshot.getLong("level")?.toInt() ?: 1

                    if (level > prevLevel) {
                        showLevelUpDialog(level) // 🔥 Show the level-up popup
                        prefs.edit().putInt("cached_level", level).apply()
                    }

                    levelLabel.text = "Level $level"
                    nextLevelText.text = "Next: Level ${level + 1}"

                    val base = getLevelBase(level)
                    val next = getNextLevelThreshold(level)

                    val progressValue = (points - base).toInt()
                    val progressMax = next - base

                    val backgroundWidth = progressBarBackground.width
                    val calculatedWidth =
                        ((progressValue.toFloat() / progressMax) * backgroundWidth).toInt()

                    levelView.layoutParams.width = calculatedWidth
                    levelView.requestLayout()

                    pointsLabel.text = "$progressValue / $progressMax points"
                }
            }
        }


            val streakIcon = view.findViewById<ImageView>(R.id.streakIcon)
        val streakText = view.findViewById<TextView>(R.id.streakText)

        // Load the fire gif
        Glide.with(this)
            .asGif()
            .load(R.drawable.fire_streak)
            .into(streakIcon)

        // Get current user ID
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        // Load streak from Firestore
        val streakRef = FirebaseFirestore.getInstance()
            .collection("user_streaks")
            .document(uid)

        streakRef.get().addOnSuccessListener { document ->
            val currentStreak = document.getLong("currentStreak")?.toInt() ?: 0
            if (currentStreak > 0) {
                streakText.text = "$currentStreak Day Streak!"
            } else {
                streakText.text = "Start your streak!"
            }
        }.addOnFailureListener {
            streakText.text = "Streak unavailable"
        }

    }

    private fun enableNotifications() {
        scheduleNotification("Don't forget to add your expenses for today!", 20, 0) // 8 PM daily
        scheduleNotification("Don't forget to add your income this week!", 10, 0, repeatWeekly = true)
        scheduleNotification("You have rewards waiting for you!", 12, 0) // Noon daily
    }

    private fun scheduleNotification(message: String, hour: Int, minute: Int, repeatWeekly: Boolean = false) {
        val intent = Intent(requireContext(), NotificationReceiver::class.java).apply {
            putExtra("message", message)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(), message.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        /*val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (before(Calendar.getInstance())) add(Calendar.DAY_OF_MONTH, 1)
        }*/

        val calendar = Calendar.getInstance().apply {
            add(Calendar.SECOND, 10) // set to trigger in 1 minute
        }

        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        if (repeatWeekly) {
            alarmManager.setRepeating(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                AlarmManager.INTERVAL_DAY * 7,
                pendingIntent
            )
        } else {
            alarmManager.setRepeating(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pendingIntent
            )
        }
    }

    fun getLevelBase(level: Int): Int {
        return when (level) {
            1 -> 0
            2 -> 100
            3 -> 200
            4 -> 300
            5 -> 450
            6 -> 600
            7 -> 800
            else -> 1000
        }
    }

    fun getNextLevelThreshold(level: Int): Int {
        return when (level) {
            1 -> 100
            2 -> 200
            3 -> 300
            4 -> 450
            5 -> 600
            6 -> 800
            7 -> 1000
            else -> 1200
        }
    }

    private fun showLevelUpDialog(newLevel: Int) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.level_up_dialog, null)
        val levelUpText = dialogView.findViewById<TextView>(R.id.levelUpText)
        val levelUpImage = dialogView.findViewById<ImageView>(R.id.level_up)

        Glide.with(requireContext())
            .asGif()
            .load(R.drawable.level_up)
            .into(levelUpImage)

        levelUpText.text = "LEVEL UP $newLevel! ⭐"

        val dialog = androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setCancelable(true)
            .create()

        dialog.window?.setBackgroundDrawable(ColorDrawable(android.graphics.Color.TRANSPARENT))
        dialog.show()

        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.75).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }
}