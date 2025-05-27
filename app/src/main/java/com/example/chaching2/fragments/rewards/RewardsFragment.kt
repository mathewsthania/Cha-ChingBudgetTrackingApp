package com.example.chaching2.fragments.rewards

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import com.example.chaching2.R
import java.util.Calendar

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [RewardsFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class RewardsFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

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

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment RewardsFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            RewardsFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}