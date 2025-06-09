package com.example.chaching2.activities

import android.R.attr.action
import android.app.AlertDialog
import android.app.NotificationChannel
import android.app.NotificationManager
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.Toast
import androidx.core.content.ContentProviderCompat.requireContext
import com.bumptech.glide.Glide
import com.example.chaching2.R
import com.example.chaching2.data.model.UserStreak
import com.example.chaching2.fragments.overview.DashboardFragment
import com.example.chaching2.fragments.authentication.SignInFragment
import com.example.chaching2.fragments.authentication.WelcomePageFragment
import com.example.chaching2.fragments.home.DailySpinnerDialogFragment
import com.example.chaching2.fragments.home.HomeFragment
import com.example.chaching2.fragments.home.SpinnerWheelView
import com.example.chaching2.fragments.profile.ProfileFragment
import com.example.chaching2.fragments.rewards.RewardsFragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Date
import java.util.Locale
import android.os.Handler
import android.os.Looper



/** The MainActivity is the central and the only activity in the app.
 * It hosts all the fragments.
 * It also contains methods that detemerine whether to display onboarding, signin or homescreen based on the users state.
 */

class MainActivity : AppCompatActivity() {

    private var mediaPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        FirebaseFirestore.getInstance().clearPersistence()
            .addOnSuccessListener {
                Log.d("Firestore", "Local persistence cache cleared")
            }
            .addOnFailureListener { e ->
                Log.e("Firestore", "Failed to clear cache", e)
            }

        val prefs = getSharedPreferences("user_prefs", MODE_PRIVATE)
        val isFirstTime = prefs.getBoolean("is_first_time", true)
        val isLoggedIn = prefs.getBoolean("is_logged_in", false)

        if (isFirstTime) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, WelcomePageFragment())
                .commit()
        } else if (isLoggedIn) {
            val userId = FirebaseAuth.getInstance().currentUser?.uid
            if (userId != null) {
                // Initialize user data first
                initializeUserData(userId)

                // Delay to allow Firestore to create any missing documents
                Handler(Looper.getMainLooper()).postDelayed({
                    updateUserStreak(userId)
                    checkZeroSpendStreakChallenge(userId)
                    checkAndShowDailySpinner(userId)

                    // Then go to home
                    setUpNavigation()
                    setSelectedTab(NavBarTabs.HOME)
                    showNavigation(true)
                }, 700)
            }
        } else {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, SignInFragment())
                .commit()
            showNavigation(show = false)
        }
    }


    // method that controls the visibility of the bottom navigation bar
    fun showNavigation(show: Boolean) {
        val nav = findViewById<LinearLayout>(R.id.customBottomNav)
        nav.visibility = if (show) View.VISIBLE else View.GONE
    }

    // method that sets up the bottom navigation bar and clicks
    fun setUpNavigation() {
        val nav = findViewById<LinearLayout>(R.id.customBottomNav)
        nav.visibility = View.VISIBLE

        // if user clicks home icon -> redirected to the home page
        findViewById<LinearLayout>(R.id.nav_home).setOnClickListener {
            setSelectedTab(NavBarTabs.HOME)
        }

        // if user clicks overview icon -> redirected to the overview page
        findViewById<LinearLayout>(R.id.nav_overview).setOnClickListener {
            setSelectedTab(NavBarTabs.OVERVIEW)
        }

        // if user clicks rewards icon -> redirected to the rewards page
        findViewById<LinearLayout>(R.id.nav_rewards).setOnClickListener {
            setSelectedTab(NavBarTabs.REWARDS)
        }

        // if user clicks profile icon -> redirected to the profile page
        findViewById<LinearLayout>(R.id.nav_profile).setOnClickListener {
            setSelectedTab(NavBarTabs.PROFILE)
        }

        setSelectedTab(NavBarTabs.HOME) // setting the home page as the default page
    }

    // method that handles fragment switching and setting up the pages based on the selected tab
    fun setSelectedTab(tab: NavBarTabs) {
        resetNavItem(
            R.id.icon_home,
            R.drawable.navigation_bar_home_icon_black,
            R.id.text_home,
            R.id.nav_home
        )
        resetNavItem(
            R.id.icon_overview,
            R.drawable.navigation_bar_overview_icon_black,
            R.id.text_overview,
            R.id.nav_overview
        )
        resetNavItem(
            R.id.icon_rewards,
            R.drawable.navigation_bar_rewards_icon_black,
            R.id.text_rewards,
            R.id.nav_rewards
        )
        resetNavItem(
            R.id.icon_profile,
            R.drawable.navigation_bar_profile_icon_black,
            R.id.text_profile,
            R.id.nav_profile
        )

        // highlights the selected tab that is selected
        when (tab) {
            NavBarTabs.HOME -> {
                setSelectedNavItem(
                    R.id.icon_home,
                    R.drawable.navigation_bar_home_icon_purple,
                    R.id.text_home,
                    R.id.nav_home,
                    R.drawable.nav_bubble_purple,
                    R.color.purple_text
                )
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, HomeFragment())
                    .commit()
                showNavigation(true)
            }

            NavBarTabs.OVERVIEW -> {
                setSelectedNavItem(
                    R.id.icon_overview,
                    R.drawable.navigation_bar_overview_icon_pink,
                    R.id.text_overview,
                    R.id.nav_overview,
                    R.drawable.nav_bubble_pink,
                    R.color.pink_text
                )
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, DashboardFragment())
                    .commit()
                showNavigation(true)
            }

            NavBarTabs.REWARDS -> {
                setSelectedNavItem(
                    R.id.icon_rewards,
                    R.drawable.navigation_bar_rewards_icon_yellow,
                    R.id.text_rewards,
                    R.id.nav_rewards,
                    R.drawable.nav_bubble_orange,
                    R.color.orange_text
                )
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, RewardsFragment())
                    .commit()
                showNavigation(true)
            }

            NavBarTabs.PROFILE -> {
                setSelectedNavItem(
                    R.id.icon_profile,
                    R.drawable.navigation_bar_profile_icon_green,
                    R.id.text_profile,
                    R.id.nav_profile,
                    R.drawable.nav_bubble_green,
                    R.color.green_text
                )
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, ProfileFragment())
                    .commit()
                showNavigation(true)
            }
        }
    }

    // method that resets navigation item to unselected
    private fun resetNavItem(iconId: Int, iconRes: Int, textId: Int, containerId: Int) {
        findViewById<ImageView>(iconId).setImageResource(iconRes)
        findViewById<TextView>(textId).visibility = View.GONE // hides navigation text
        findViewById<LinearLayout>(containerId).background = null // removes background bubble
    }

    // method that highlights the navigation item, with the specific text and background
    private fun setSelectedNavItem(
        iconId: Int, iconRes: Int,
        textId: Int, containerId: Int,
        backgroundRes: Int, textColorRes: Int
    ) {
        findViewById<ImageView>(iconId).setImageResource(iconRes)
        val textView = findViewById<TextView>(textId)
        textView.visibility = View.VISIBLE
        textView.setTextColor(ContextCompat.getColor(this, textColorRes))
        findViewById<LinearLayout>(containerId).background =
            ContextCompat.getDrawable(this, backgroundRes)
    }

    private fun initializeUserData(uid: String) {
        val db = FirebaseFirestore.getInstance()
        val today = LocalDate.now().toString()

        val streakRef = db.collection("user_streaks").document(uid)
        val rewardsRef = db.collection("users").document(uid)
            .collection("rewards").document("progress")

        streakRef.get().addOnSuccessListener { doc ->
            if (!doc.exists()) {
                streakRef.set(mapOf(
                    "currentStreak" to 1,
                    "lastUpdated" to today
                ))
            }
        }

        rewardsRef.get().addOnSuccessListener { doc ->
            if (!doc.exists()) {
                rewardsRef.set(mapOf(
                    "points" to 0,
                    "level" to 1,
                    "last_spin_date" to ""  // forces spinner to show
                ))
            }
        }
    }



    private fun showStreakDialog(streakCount: Int) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.streak_dialog, null)
        val streakText = dialogView.findViewById<TextView>(R.id.streakText)
        val streakGif = dialogView.findViewById<ImageView>(R.id.streakGif)

        // Set GIF using Glide
        Glide.with(this)
            .asGif()
            .load(R.drawable.streak)
            .into(streakGif)

        streakText.text = "$streakCount DAY STREAK!🔥"

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        // Start sound
        mediaPlayer = MediaPlayer.create(this, R.raw.streak_sound)
        mediaPlayer?.isLooping = true
        mediaPlayer?.start()

        // Stop sound on dismiss
        dialog.setOnDismissListener {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.stop()
                    it.release()
                }
            }
            mediaPlayer = null
        }

        dialog.show()

        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.50).toInt(),
            WindowManager.LayoutParams.WRAP_CONTENT
        )
    }

    private fun updateUserStreak(userId: String) {
        val streakRef = FirebaseFirestore.getInstance()
            .collection("user_streaks")
            .document(userId)

        streakRef.get().addOnSuccessListener { document ->
            val today = LocalDate.now()
            val todayStr = today.toString()

            var currentStreak = 0
            var lastDateStr = ""

            if (document.exists()) {
                currentStreak = document.getLong("currentStreak")?.toInt() ?: 0
                lastDateStr = document.getString("lastUpdated") ?: ""
            }

            val yesterday = today.minusDays(1)
            val lastUpdated = if (lastDateStr.isNotEmpty()) LocalDate.parse(lastDateStr) else null

            if (lastUpdated != today) {
                currentStreak = if (lastUpdated == yesterday) {
                    currentStreak + 1
                } else {
                    1
                }

                val streakData = UserStreak(
                    currentStreak = currentStreak,
                    lastUpdated = todayStr
                )

                streakRef.set(streakData).addOnSuccessListener {
                    showStreakDialog(currentStreak)
                    val widgetPrefs = getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
                    widgetPrefs.edit().putInt("current_streak", currentStreak).apply()

                    val context = this@MainActivity.applicationContext

                    val intent = Intent(context, com.example.chaching2.fragments.overview.BudgetWidgetProvider::class.java).apply {
                        action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    }

                    val appWidgetManager = AppWidgetManager.getInstance(context)
                    val componentName = ComponentName(context, com.example.chaching2.fragments.overview.BudgetWidgetProvider::class.java)
                    val widgetIds = appWidgetManager.getAppWidgetIds(componentName)

                    intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, widgetIds)
                    context.sendBroadcast(intent)

                    if (currentStreak >= 7) {
                        checkSevenDayStreakChallenge(userId)
                    }
                    if (currentStreak >= 14) {
                        checkFourteenDayStreakChallenge(userId)
                    }
                }
            }
        }
    }

    private fun checkSevenDayStreakChallenge(uid: String) {
        val db = FirebaseFirestore.getInstance()
        val now = Calendar.getInstance()
        val yearMonth = "${now.get(Calendar.YEAR)}${String.format("%02d", now.get(Calendar.MONTH) + 1)}"
        val challengeKey = "completedChallenges.streak_7_days_$yearMonth"

        val rewardsRef = db.collection("users").document(uid)
            .collection("rewards").document("progress")

        rewardsRef.get().addOnSuccessListener { doc ->
            val data = doc.data ?: emptyMap<String, Any>()
            val alreadyCompleted = data[challengeKey] as? Boolean ?: false

            if (!alreadyCompleted) {
                val currentPoints = (data["points"] as? Long) ?: 0L
                val newPoints = currentPoints + 25
                val newLevel = com.example.chaching2.fragments.home.calculateLevel(newPoints)

                val updates = mapOf(
                    "points" to newPoints,
                    "level" to newLevel,
                    challengeKey to true
                )

                rewardsRef.set(updates, SetOptions.merge()).addOnSuccessListener {
                    if (!this@MainActivity.isFinishing) {
                        Toast.makeText(
                            this@MainActivity,
                            "🔥 7-day streak challenge completed! +25 points",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    private fun checkFourteenDayStreakChallenge(uid: String) {
        val db = FirebaseFirestore.getInstance()
        val now = Calendar.getInstance()
        val yearMonth = "${now.get(Calendar.YEAR)}${String.format("%02d", now.get(Calendar.MONTH) + 1)}"
        val challengeKey = "completedChallenges.streak_14_days_$yearMonth"

        val streakRef = db.collection("user_streaks").document(uid)
        val rewardsRef = db.collection("users").document(uid)
            .collection("rewards").document("progress")

        streakRef.get().addOnSuccessListener { streakDoc ->
            val currentStreak = streakDoc.getLong("currentStreak")?.toInt() ?: 0

            if (currentStreak >= 14) {
                rewardsRef.get().addOnSuccessListener { rewardDoc ->
                    val data = rewardDoc.data ?: emptyMap<String, Any>()
                    val alreadyCompleted = data[challengeKey] as? Boolean ?: false

                    if (!alreadyCompleted) {
                        val currentPoints = (data["points"] as? Long) ?: 0L
                        val newPoints = currentPoints + 25
                        val newLevel = com.example.chaching2.fragments.home.calculateLevel(newPoints)

                        val updates = mapOf(
                            "points" to newPoints,
                            "level" to newLevel,
                            challengeKey to true
                        )

                        rewardsRef.set(updates, SetOptions.merge()).addOnSuccessListener {
                            if (!this@MainActivity.isFinishing) {
                                Toast.makeText(
                                    this@MainActivity,
                                    "🔥 14-day streak challenge completed! +25 points",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                }
            }
        }
    }

    private fun checkZeroSpendStreakChallenge(uid: String) {
        val db = FirebaseFirestore.getInstance()
        val now = Calendar.getInstance()
        val year = now.get(Calendar.YEAR)
        val month = now.get(Calendar.MONTH)
        val challengeKey = "completedChallenges.zero_spend_streak_${year}${String.format("%02d", month + 1)}"

        val rewardsRef = db.collection("users").document(uid)
            .collection("rewards").document("progress")

        val expensesRef = db.collection("transactions")
            .document(uid)
            .collection("userTransactions")
            .whereEqualTo("type", "expense")

        expensesRef.get().addOnSuccessListener { snapshot ->
            val expenseDates = snapshot.documents.mapNotNull {
                val timestamp = it.getTimestamp("date")?.toDate()
                timestamp?.let { date ->
                    val cal = Calendar.getInstance().apply { time = date }
                    if (cal.get(Calendar.YEAR) == year && cal.get(Calendar.MONTH) == month) {
                        "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.MONTH)}-${cal.get(Calendar.DAY_OF_MONTH)}"
                    } else null
                }
            }.toSet()

            val daysInMonth = now.getActualMaximum(Calendar.DAY_OF_MONTH)
            var zeroStreak = 0
            var found = false

            for (day in 1..daysInMonth) {
                val dateKey = "$year-$month-$day"
                if (!expenseDates.contains(dateKey)) {
                    zeroStreak++
                    if (zeroStreak == 3) {
                        found = true
                        break
                    }
                } else {
                    zeroStreak = 0
                }
            }

            if (found) {
                rewardsRef.get().addOnSuccessListener { doc ->
                    val data = doc.data ?: emptyMap()
                    val alreadyCompleted = data[challengeKey] as? Boolean ?: false

                    if (!alreadyCompleted) {
                        val currentPoints = (data["points"] as? Long) ?: 0L
                        val newPoints = currentPoints + 25
                        val newLevel = com.example.chaching2.fragments.home.calculateLevel(newPoints)

                        val updates = mapOf(
                            "points" to newPoints,
                            "level" to newLevel,
                            challengeKey to true
                        )

                        rewardsRef.set(updates, SetOptions.merge()).addOnSuccessListener {
                            if (!this@MainActivity.isFinishing) {
                                Toast.makeText(
                                    this@MainActivity,
                                    "🧘 Zero-spend streak complete! +25 points",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                }
            }
        }
    }

    private fun showLevelUpDialog(newLevel: Int) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.level_up_dialog, null)
        val levelUpText = dialogView.findViewById<TextView>(R.id.levelUpText)
        val levelUpIcon = dialogView.findViewById<ImageView>(R.id.level_up)

        Glide.with(this)
            .asGif()
            .load(R.drawable.level_up)
            .into(levelUpIcon)

        levelUpText.text = "LEVEL UP $newLevel!⭐"

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.show()

        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.75).toInt(),
            WindowManager.LayoutParams.WRAP_CONTENT
        )
    }

    fun showDailySpinnerDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.fragment_daily_spinner_dialog, null)
        val spinnerView = dialogView.findViewById<SpinnerWheelView>(R.id.spinnerWheel)
        val spinButton = dialogView.findViewById<Button>(R.id.spinButton)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        spinButton.setOnClickListener {
            spinButton.isEnabled = false
            spinnerView.spinWheel { rewardPoints ->
                updateUserPoints(rewardPoints)
                Toast.makeText(this, "+$rewardPoints points earned!", Toast.LENGTH_LONG).show()
                dialog.dismiss()
            }
        }

        dialog.show()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
    }

    private fun checkAndShowDailySpinner(uid: String) {
        val today = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())

        val ref = FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .collection("rewards")
            .document("progress")

        ref.get().addOnSuccessListener { doc ->
            val lastDate = doc.getString("last_spin_date") ?: ""
            if (lastDate != today) {
                showDailySpinnerDialog()
                ref.update("last_spin_date", today)
            }
        }
    }

    private fun updateUserPoints(pointsToAdd: Int) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val rewardsRef = FirebaseFirestore.getInstance()
            .collection("users").document(uid)
            .collection("rewards").document("progress")

        rewardsRef.get().addOnSuccessListener { doc ->
            val data = doc.data ?: return@addOnSuccessListener
            val oldPoints = (data["points"] as? Long) ?: 0L
            val oldLevel = (data["level"] as? Long)?.toInt() ?: 1

            val newPoints = oldPoints + pointsToAdd
            val newLevel = com.example.chaching2.fragments.home.calculateLevel(newPoints)

            val updates = mapOf(
                "points" to newPoints,
                "level" to newLevel
            )

            rewardsRef.set(updates, SetOptions.merge()).addOnSuccessListener {
                if (newLevel > oldLevel) {
                    showLevelUpDialog(newLevel)
                }
            }
        }
    }

    private fun saveSpinnerDateToFirestore() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val today = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())

        val ref = FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .collection("rewards")
            .document("progress")

        ref.update("last_spin_date", today)
    }

    private fun maybeShowSpinner() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val today = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())

        val ref = FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .collection("rewards")
            .document("progress")

        ref.get().addOnSuccessListener { doc ->
            val lastDate = doc.getString("last_spin_date") ?: ""
            if (lastDate != today) {
                showDailySpinnerDialog()
            }
        }
    }
}

