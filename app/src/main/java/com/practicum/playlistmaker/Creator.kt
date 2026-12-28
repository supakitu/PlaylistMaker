package com.practicum.playlistmaker

import com.practicum.playlistmaker.data.TracksRepositoryImpl
import com.practicum.playlistmaker.data.local.SearchHistory
import com.practicum.playlistmaker.data.network.RetrofitNetworkClient
import com.practicum.playlistmaker.domain.api.TracksInteractor
import com.practicum.playlistmaker.domain.api.TracksRepository
import com.practicum.playlistmaker.domain.usecase.TracksInteractorImpl

object Creator {
    private fun getMoviesRepository(): TracksRepository {
        return TracksRepositoryImpl(RetrofitNetworkClient(), SearchHistory())
    }

    fun provideTracksInteractor(): TracksInteractor {
        return TracksInteractorImpl(getMoviesRepository())
    }
}