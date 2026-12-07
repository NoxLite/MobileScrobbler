package com.example.studyapplication

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider

class StatsFragment: Fragment(R.layout.fragment_stats) {
    private lateinit var viewModel: MainViewModel
    lateinit var playedTracksCounter: TextView
    lateinit var playedMinutesCounter: TextView
    lateinit var playedArtistsCounter: TextView
    lateinit var playedAlbumsCounter: TextView
    lateinit var bestArtistText: TextView
    lateinit var bestTrackText: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(requireActivity()).get(MainViewModel::class.java)
        playedTracksCounter = view.findViewById(R.id.played_tracks_counter)!!
        playedMinutesCounter = view.findViewById(R.id.played_minutes_counter)!!
        playedArtistsCounter = view.findViewById(R.id.played_artists_counter)!!
        playedAlbumsCounter = view.findViewById(R.id.played_albums_counter)!!

        bestTrackText = view.findViewById(R.id.favorite_track_text)
        bestArtistText = view.findViewById(R.id.favorite_artist_text)

        observe()
    }

    fun observe() {
        viewModel.tracks.observe(viewLifecycleOwner) { tracks ->
            playedTracksCounter.text = tracks.size.toString()
            playedMinutesCounter.text = (viewModel.getCountMinutes() / 60).toString()
            playedArtistsCounter.text = viewModel.getArtistList().distinct().size.toString()
            playedAlbumsCounter.text = viewModel.getAlbumList().distinct().size.toString()

            bestArtistText.text = tracks
                .groupingBy { it.getArtist() }
                .eachCount()
                .maxByOrNull { it.value }
                ?.key ?: "Нет данных"

            bestTrackText.text = tracks
                .groupingBy { it.getName() to it.getArtist() }
                .eachCount()
                .maxByOrNull { it.value }
                ?.key
                ?.first ?: "Нет данных"
        }
    }
}