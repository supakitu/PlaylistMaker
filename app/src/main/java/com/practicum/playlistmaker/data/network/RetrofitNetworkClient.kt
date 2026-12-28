package com.practicum.playlistmaker.data.network

import com.practicum.playlistmaker.data.ITunesNetworkClient
import com.practicum.playlistmaker.data.dto.TracksResponse
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class RetrofitNetworkClient : ITunesNetworkClient {

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://itunes.apple.com")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    private val apiService = retrofit.create(ITunesApiService::class.java)

    override fun searchTracks(query: String): Response<TracksResponse> = apiService.search(query).execute()
}