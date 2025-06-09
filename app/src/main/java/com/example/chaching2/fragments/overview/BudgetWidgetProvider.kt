package com.example.chaching2.fragments.overview

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.util.Log
import android.widget.RemoteViews
import com.example.chaching2.R

class BudgetWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val prefs = context.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
        val sharedPrefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)

        val remaining = prefs.getFloat("remaining_budget", 0.0f)
        val showBudget = prefs.getBoolean("show_budget", true)
        val streakCount = prefs.getInt("current_streak", 0)
        val currency = sharedPrefs.getString("currency", "R") ?: "R"

        val displayText = if (showBudget) {
            "$currency %.2f".format(remaining)
        } else {
            "••••"
        }

        val streakText = "${streakCount} Day Streak! 🔥"

        val eyeIconRes = if (showBudget) {
            R.drawable.ic_eye_open
        } else {
            R.drawable.ic_eye_closed
        }

        for (widgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_budget_overview)

            views.setTextViewText(R.id.widget_amount, displayText)
            views.setImageViewResource(R.id.visibilityToggle, eyeIconRes)
            views.setTextViewText(R.id.widget_streak, streakText) // 🔥

            val toggleIntent = Intent(context, BudgetWidgetProvider::class.java).apply {
                action = "com.example.chaching2.ACTION_TOGGLE_VISIBILITY"
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                0,
                toggleIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            views.setOnClickPendingIntent(R.id.visibilityToggle, pendingIntent)
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)

        if (intent.action == "com.example.chaching2.ACTION_TOGGLE_VISIBILITY") {
            val prefs = context.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
            val current = prefs.getBoolean("show_budget", true)
            prefs.edit().putBoolean("show_budget", !current).apply()

            val manager = AppWidgetManager.getInstance(context)
            val thisWidget = ComponentName(context, BudgetWidgetProvider::class.java)
            val widgetIds = manager.getAppWidgetIds(thisWidget)
            onUpdate(context, manager, widgetIds)
        }
    }
}