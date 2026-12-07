package com.example.studyapplication

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit

object AppPreferences {
    private const val PREFS_NAME = "app_preferences"
    private const val KEY_NIGHT_MODE = "night_mode"
    private const val KEY_ACCOUNT_NAME = "account_name"
    private const val KEY_ACCOUNT_AVATAR_PATH = "account_avatar_path"

    fun getNightMode(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_NIGHT_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
    }

    fun setNightMode(context: Context, mode: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putInt(KEY_NIGHT_MODE, mode) }
    }

    fun getAccountName(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_ACCOUNT_NAME, null)
    }

    fun setAccountName(context: Context, name: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putString(KEY_ACCOUNT_NAME, name) }
    }

    fun getAccountAvatarPath(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_ACCOUNT_AVATAR_PATH, null)
    }

    fun setAccountAvatarPath(context: Context, path: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putString(KEY_ACCOUNT_AVATAR_PATH, path) }
    }
}
