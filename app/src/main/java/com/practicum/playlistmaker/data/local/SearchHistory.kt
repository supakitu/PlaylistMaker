package com.practicum.playlistmaker.data.local

import androidx.core.content.edit
import com.practicum.playlistmaker.PrefsKey
import com.practicum.playlistmaker.domain.model.Track
import com.practicum.playlistmaker.gson
import com.practicum.playlistmaker.sharedPrefs

class SearchHistory : TrackStorage {

    override val recentTracks = mutableListOf<Track>()

    init {
        loadData()
    }

    override fun put(track: Track) {
        var isMatch = false

        if (recentTracks.isNotEmpty()) {
            for (item in recentTracks) {
                if (item.matches(track)) {
                    isMatch = true
                }
            }

            if (isMatch) {
                recentTracks.remove(track)
                recentTracks.add(0, track)
            } else {
                if (recentTracks.size < 10) {
                    recentTracks.add(0, track)
                } else {
                    recentTracks.removeAt(9)
                    recentTracks.add(0, track)
                }
            }
        } else {
            recentTracks.add(0, track)
        }

        saveTracksLocally()
    }

    private fun saveTracksLocally() {
        sharedPrefs.edit {
            putString(PrefsKey.RECENT_TRACKS.name, gson.toJson(recentTracks))
        }
    }

    private fun loadData() {
        val tracksJson = sharedPrefs.getString(PrefsKey.RECENT_TRACKS.name, null)

        if (tracksJson != null) {
            val tracks = gson.fromJson(tracksJson, Array<Track>::class.java)
            recentTracks.clear()
            recentTracks.addAll(tracks)
        }
    }
}