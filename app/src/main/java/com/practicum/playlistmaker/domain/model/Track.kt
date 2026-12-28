package com.practicum.playlistmaker.domain.model

data class Track(
    val trackId: Long,
    val trackName: String,
    val artistName: String,
    val trackTime: Long,
    val artworkUrl: String,
    val collectionName: String,
    val releaseDate: String,
    val country: String,
    val primaryGenreName: String,
    val previewUrl: String,
) {

    fun matches(track: Track): Boolean = trackId == track.trackId

    fun getArtworkUrl(ratio: Int): String = artworkUrl.replaceAfterLast('/', "${ratio}x${ratio}bb.jpg")
}