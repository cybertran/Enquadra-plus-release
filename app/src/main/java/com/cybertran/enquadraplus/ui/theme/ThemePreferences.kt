package com.cybertran.enquadraplus.ui.theme

import android.content.Context

/** A local UI preference, independent of legal datasets or app permissions. */
object ThemePreferences {
    private const val PREFERENCES_FILE = "enquadra_ui_preferences"
    private const val THEME_KEY = "appearance_theme"
    private const val LAUNCH_ANIMATION_SEEN_KEY = "launch_framing_animation_seen_v1"

    fun get(context: Context): AppThemePreference {
        val name = context.getSharedPreferences(PREFERENCES_FILE, Context.MODE_PRIVATE)
            .getString(THEME_KEY, AppThemePreference.SYSTEM.name)
        return fromStoredName(name)
    }

    fun fromStoredName(name: String?): AppThemePreference =
        AppThemePreference.entries.firstOrNull { it.name == name }
            ?: AppThemePreference.SYSTEM

    fun set(context: Context, preference: AppThemePreference) {
        context.getSharedPreferences(PREFERENCES_FILE, Context.MODE_PRIVATE)
            .edit()
            .putString(THEME_KEY, preference.name)
            .apply()
    }

    fun hasSeenLaunchAnimation(context: Context): Boolean =
        context.getSharedPreferences(PREFERENCES_FILE, Context.MODE_PRIVATE)
            .getBoolean(LAUNCH_ANIMATION_SEEN_KEY, false)

    fun markLaunchAnimationSeen(context: Context) {
        context.getSharedPreferences(PREFERENCES_FILE, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(LAUNCH_ANIMATION_SEEN_KEY, true)
            .apply()
    }
}
