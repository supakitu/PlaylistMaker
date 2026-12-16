package com.practicum.playlistmaker

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ITunesService {

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://itunes.apple.com")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    private val apiService = retrofit.create(ITunesApi::class.java)

    fun searchTracks(
        query: String,
        onResponse: (response: Response<TracksResponse>) -> Unit,
        onFailure: () -> Unit,
    ) {

        apiService
            .search(query)
            .enqueue(
                object : Callback<TracksResponse> {
                    override fun onResponse(call: Call<TracksResponse>, response: Response<TracksResponse>) {
                        onResponse(response)
                    }

                    override fun onFailure(call: Call<TracksResponse>, t: Throwable) {
                        onFailure()
                    }
                }
            )
    }
}