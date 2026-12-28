package com.practicum.playlistmaker.presentation

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.domain.model.Track
import com.practicum.playlistmaker.toMmSs
import com.practicum.playlistmaker.toPx

class TrackViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

    private val trackName = itemView.findViewById<TextView>(R.id.tv_track_name)
    private val artistName = itemView.findViewById<TextView>(R.id.tv_artist_name)
    private val trackTime = itemView.findViewById<TextView>(R.id.tv_track_time)
    private val artwork = itemView.findViewById<ImageView>(R.id.image_artwork)

    private val radiusPx = 2f.toPx(itemView.context)

    fun bind(model: Track) {
        trackName.text = model.trackName
        artistName.text = model.artistName
        trackTime.text = model.trackTime.toMmSs()

        Glide.with(itemView)
            .load(model.artworkUrl)
            .placeholder(R.drawable.placeholder_track)
            .transform(RoundedCorners(radiusPx))
            .into(artwork)
    }
}