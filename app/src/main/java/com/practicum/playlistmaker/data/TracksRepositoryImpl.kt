package com.practicum.playlistmaker.data

import com.practicum.playlistmaker.data.local.TrackStorage
import com.practicum.playlistmaker.domain.api.TracksRepository
import com.practicum.playlistmaker.domain.model.Track

class TracksRepositoryImpl(
    val iTunesNetworkClient: ITunesNetworkClient,
    val trackStorage: TrackStorage,
) : TracksRepository {

    override val recentTracks: MutableList<Track>
        get() = trackStorage.recentTracks

    override fun searchTracks(query: String): List<Track> {
        val resp = iTunesNetworkClient.searchTracks(query)
        val respBody = resp.body()

        return if (resp.code() == 200 && respBody != null) {
            respBody.results.map {
                Track(
                    it.trackId,
                    it.trackName,
                    it.artistName,
                    it.trackTime,
                    it.artworkUrl,
                    it.collectionName,
                    it.releaseDate,
                    it.country,
                    it.primaryGenreName,
                    it.previewUrl,
                )
            }
        } else {
            emptyList()
        }
    }

    override fun put(track: Track) {
        trackStorage.put(track)
    }
}