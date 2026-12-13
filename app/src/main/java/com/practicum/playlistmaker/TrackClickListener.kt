package com.practicum.playlistmaker

import android.content.Context

fun interface TrackClickListener {
    fun onTrackClick(items: List<Track>, position: Int, context: Context)
}