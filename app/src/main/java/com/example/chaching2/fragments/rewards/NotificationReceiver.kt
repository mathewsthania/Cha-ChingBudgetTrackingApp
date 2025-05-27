package com.example.chaching2.fragments.rewards

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.chaching2.R

class NotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val message = intent.getStringExtra("message") ?: return

        val notification = NotificationCompat.Builder(context, "cha_ching_channel")
            .setSmallIcon(R.drawable.notification_icon_black) // Use your bell icon
            .setContentTitle("ChaChing Reminder")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        with(NotificationManagerCompat.from(context)) {
            notify(message.hashCode(), notification)
        }
    }
}