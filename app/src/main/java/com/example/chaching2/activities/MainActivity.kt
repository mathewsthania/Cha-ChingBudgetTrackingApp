package com.example.chaching2.activities

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import android.view.View
import com.example.chaching2.R
import com.example.chaching2.fragments.overview.DashboardFragment
import com.example.chaching2.fragments.authentication.SignInFragment
import com.example.chaching2.fragments.authentication.WelcomePageFragment
import com.example.chaching2.fragments.home.HomeFragment
import com.example.chaching2.fragments.profile.ProfileFragment
import com.example.chaching2.fragments.rewards.RewardsFragment
import com.google.firebase.firestore.FirebaseFirestore

/** The MainActivity is the central and the only activity in the app.
 * It hosts all the fragments.
 * It also contains methods that detemerine whether to display onboarding, signin or homescreen based on the users state.
 */

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        //method used to clear local firestore cache
        FirebaseFirestore.getInstance().clearPersistence()
            .addOnSuccessListener {
                Log.d("Firestore", "Local persistence cache cleared")
            }
            .addOnFailureListener { e ->
                Log.e("Firestore", "Failed to clear cache", e)
            }

        // loads shared preferences to determine the users state
        val prefs = getSharedPreferences("user_prefs", MODE_PRIVATE)
        val isFirstTime = prefs.getBoolean("is_first_time", true) // if user is a first-time user
        val isLoggedIn = prefs.getBoolean("is_logged_in", false) // if user is logged in

        // this if else, decides which fragment to show based on the users state
        if (isFirstTime) {
            // shows welcome page for first time users
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, WelcomePageFragment())
                .commit()
        } else if (isLoggedIn) {
            // if user is just logging in, it shows the home page + the navigation bar
            setUpNavigation()
            setSelectedTab(NavBarTabs.HOME)
            showNavigation(show = true)
        } else {
            // if the user is not logged in, it will show the sign-in Page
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

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "ChaChing Reminders"
            val description = "Daily reminders for expenses, income, and rewards"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel("cha_ching_channel", name, importance).apply {
                this.description = description
            }

            val notificationManager: NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}