package com.practicum.playlistmaker.domain.usecase

import com.practicum.playlistmaker.domain.api.TracksInteractor
import com.practicum.playlistmaker.domain.api.TracksRepository
import com.practicum.playlistmaker.domain.model.Track
import java.util.concurrent.Executors

class TracksInteractorImpl(private val tracksRepository: TracksRepository) : TracksInteractor {

    override val recentTracks: MutableList<Track>
        get() = tracksRepository.recentTracks

    private val executor = Executors.newCachedThreadPool()

    override fun searchTracks(query: String, consumer: TracksInteractor.TracksConsumer) {
        executor.execute {
            consumer.consume(tracksRepository.searchTracks(query))
        }
    }

    override fun put(track: Track) {
        tracksRepository.put(track)
    }
}