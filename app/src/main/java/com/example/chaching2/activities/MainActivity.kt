package com.example.chaching2.activities

import android.os.Bundle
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


class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        /*FirebaseApp.initializeApp(this)

        val firebaseAppCheck = FirebaseAppCheck.getInstance()
        firebaseAppCheck.installAppCheckProviderFactory(
            DebugAppCheckProviderFactory.getInstance()
        )*/


        val prefs = getSharedPreferences("user_prefs", MODE_PRIVATE)
        val isFirstTime = prefs.getBoolean("is_first_time", true)
        val isLoggedIn = prefs.getBoolean("is_logged_in", false)

        if (isFirstTime) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, WelcomePageFragment())
                .commit()
        } else if (isLoggedIn) {
            setUpNavigation()
            setSelectedTab(NavBarTabs.HOME)
            showNavigation(show = true)
        } else {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, SignInFragment())
                .commit()
            showNavigation(show = false)
        }
    }

    fun showNavigation(show: Boolean) {
        val nav = findViewById<LinearLayout>(R.id.customBottomNav)
        nav.visibility = if (show) View.VISIBLE else View.GONE
    }

    fun setUpNavigation() {
        val nav = findViewById<LinearLayout>(R.id.customBottomNav)
        nav.visibility = View.VISIBLE

        findViewById<LinearLayout>(R.id.nav_home).setOnClickListener {
            setSelectedTab(NavBarTabs.HOME)
        }

        findViewById<LinearLayout>(R.id.nav_overview).setOnClickListener {
            setSelectedTab(NavBarTabs.OVERVIEW)
        }

        findViewById<LinearLayout>(R.id.nav_rewards).setOnClickListener {
            setSelectedTab(NavBarTabs.REWARDS)
        }

        findViewById<LinearLayout>(R.id.nav_profile).setOnClickListener {
            setSelectedTab(NavBarTabs.PROFILE)
        }

        setSelectedTab(NavBarTabs.HOME)
    }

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

    private fun resetNavItem(iconId: Int, iconRes: Int, textId: Int, containerId: Int) {
        findViewById<ImageView>(iconId).setImageResource(iconRes)
        findViewById<TextView>(textId).visibility = View.GONE
        findViewById<LinearLayout>(containerId).background = null
    }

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
}