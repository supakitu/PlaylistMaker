package com.practicum.playlistmaker

import android.content.Context
import android.content.SharedPreferences
import android.util.TypedValue
import com.google.gson.Gson

fun Long.toMmSs(): String {
    val totalSeconds = this / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60

    return "%d:%02d".format(minutes, seconds)
}

fun Float.toPx(context: Context): Int {
    return TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        this,
        context.resources.displayMetrics
    ).toInt()
}

val gson = Gson()
lateinit var sharedPrefs: SharedPreferences