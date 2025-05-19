package com.example.chaching2.fragments.authentication

import android.content.Context

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("user_session", Context.MODE_PRIVATE)

    fun saveUsername(username: String) {
        prefs.edit().putString("username", username).apply()
    }

    fun getUsername(): String? {
        return prefs.getString("username", null)
    }

    fun saveName(name: String) {
        prefs.edit().putString("name", name).apply()
    }

    fun getName(): String? {
        return prefs.getString("name", null)
    }

    fun saveUserId(id: Long) {
        prefs.edit().putLong("USER_ID", id).apply()
    }

    /*fun saveUserId(userId: String) {
        prefs.edit().putString("userId", userId).apply()
    }*/

    /*fun getUserId(): String? {
        return prefs.getString("userId", null)
    }*/

    fun logout() {
        prefs.edit().clear().apply()
    }

    fun getUserId(): Long {
        return prefs.getLong("USER_ID", -1L)
    }
}