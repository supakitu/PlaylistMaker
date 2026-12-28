package com.practicum.playlistmaker.data

import com.practicum.playlistmaker.data.dto.TracksResponse
import retrofit2.Response

interface ITunesNetworkClient {
    fun searchTracks(query: String): Response<TracksResponse>
}