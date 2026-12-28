package com.practicum.playlistmaker.domain.api

import com.practicum.playlistmaker.domain.model.Track

interface TracksRepository {

    val recentTracks: MutableList<Track>

    fun searchTracks(query: String): List<Track>

    fun put(track: Track)
}