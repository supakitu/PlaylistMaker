package com.practicum.playlistmaker

import androidx.core.content.edit

class SearchHistory {

    val recentTracks = mutableListOf<Track>()

    init {
        loadData()
    }

    private fun loadData() {
        val tracksJson = sharedPrefs.getString(PrefsKey.RECENT_TRACKS.name, null)

        if (tracksJson != null) {
            val tracks = gson.fromJson(tracksJson, Array<Track>::class.java)
            recentTracks.clear()
            recentTracks.addAll(tracks)
        }
    }

    fun put(track: Track) {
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

        sharedPrefs.edit {
            putString(PrefsKey.RECENT_TRACKS.name, gson.toJson(recentTracks))
        }
    }
}