package com.practicum.playlistmaker.presentation.utils

import android.os.Handler
import android.os.Looper

class OnClickDebouncer(private val debounceDelay: Long) {

    private val mainHandler = Handler(Looper.getMainLooper())
    private val clickRunnable = Runnable { isClickAllowed = true }
    private var isClickAllowed = true

    fun clickDebounce(callback: () -> Unit) {
        if (isClickAllowed) {
            isClickAllowed = false

            callback()

            mainHandler.postDelayed(clickRunnable, debounceDelay)
        }
    }

    fun removeCallbacks() {
        mainHandler.removeCallbacks(clickRunnable)
    }
}