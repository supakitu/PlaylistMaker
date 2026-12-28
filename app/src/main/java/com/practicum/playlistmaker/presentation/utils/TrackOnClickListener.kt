package com.practicum.playlistmaker.presentation.utils

import android.content.Context
import com.practicum.playlistmaker.domain.model.Track

fun interface TrackOnClickListener {
    fun onTrackClick(items: List<Track>, position: Int, context: Context)
}