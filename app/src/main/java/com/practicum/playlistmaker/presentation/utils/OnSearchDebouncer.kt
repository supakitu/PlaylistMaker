package com.practicum.playlistmaker.presentation.utils

import android.os.Handler
import android.os.Looper

class OnSearchDebouncer(private val searchRunnable: Runnable, private val debounceDelay: Long) {

    private val mainHandler = Handler(Looper.getMainLooper())

    fun searchDebounce() {
        mainHandler.removeCallbacks(searchRunnable)
        mainHandler.postDelayed(searchRunnable, debounceDelay)
    }

    fun removeCallbacks() {
        mainHandler.removeCallbacks(searchRunnable)
    }
}