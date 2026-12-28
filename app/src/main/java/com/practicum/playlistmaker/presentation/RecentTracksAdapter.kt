package com.practicum.playlistmaker.presentation

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.presentation.utils.TrackOnClickListener
import com.practicum.playlistmaker.domain.model.Track

class RecentTracksAdapter(
    private val recentTracks: List<Track>,
    private val clickListener: TrackOnClickListener,
) : RecyclerView.Adapter<TrackViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrackViewHolder {
        val itemView = LayoutInflater
            .from(parent.context)
            .inflate(R.layout.item_track, parent, false)

        return TrackViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: TrackViewHolder, position: Int) {
        holder.bind(recentTracks[position])

        holder.itemView.setOnClickListener { clickListener.onTrackClick(recentTracks, position, holder.itemView.context) }
    }

    override fun getItemCount(): Int = recentTracks.size
}