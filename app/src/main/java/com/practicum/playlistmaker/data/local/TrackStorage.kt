package com.practicum.playlistmaker.data.local

import com.practicum.playlistmaker.domain.model.Track

interface TrackStorage {

    val recentTracks: MutableList<Track>

    fun put(track: Track)
}