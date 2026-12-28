package com.practicum.playlistmaker

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate

class App : Application() {

    override fun onCreate() {
        super.onCreate()

        sharedPrefs = getSharedPreferences(PrefsKey.PLAYLIST_MAKER.name, MODE_PRIVATE)
        val isDarkTheme = sharedPrefs.getBoolean(PrefsKey.DARK_THEME.name, DARK_THEME_DEFAULT)

        switchTheme(isDarkTheme)
    }

    companion object {
        const val DARK_THEME_DEFAULT = false

        fun switchTheme(isDarkTheme: Boolean) {
            if (isDarkTheme) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
        }
    }
}