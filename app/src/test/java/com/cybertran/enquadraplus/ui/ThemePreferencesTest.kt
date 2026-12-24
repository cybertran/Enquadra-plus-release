package com.cybertran.enquadraplus.ui

import com.cybertran.enquadraplus.ui.theme.AppThemePreference
import com.cybertran.enquadraplus.ui.theme.ThemePreferences
import org.junit.Assert.assertEquals
import org.junit.Test

class ThemePreferencesTest {
    @Test
    fun parsesAllUserSelectedModes() {
        AppThemePreference.entries.forEach { pref ->
            assertEquals(pref, ThemePreferences.fromStoredName(pref.name))
        }
    }

    @Test
    fun unknownOrAbsentPreferenceDefaultsToAndroidSystem() {
        assertEquals(
            AppThemePreference.SYSTEM,
            ThemePreferences.fromStoredName(null),
        )
        assertEquals(
            AppThemePreference.SYSTEM,
            ThemePreferences.fromStoredName("UNKNOWN"),
        )
    }
}
