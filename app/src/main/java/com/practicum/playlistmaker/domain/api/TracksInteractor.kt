package com.practicum.playlistmaker.domain.api

import com.practicum.playlistmaker.domain.model.Track

interface TracksInteractor {

    val recentTracks: MutableList<Track>

    fun searchTracks(query: String, consumer: TracksConsumer)

    fun put(track: Track)

    fun interface TracksConsumer {
        fun consume(foundTracks: List<Track>)
    }
}