package com.example.studyapplication

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider

class HomeActivity: Fragment(R.layout.activity_home) {
    private lateinit var viewModel: MainViewModel

    lateinit var playedTracksCounter: TextView
    lateinit var playedMinutesCounter: TextView
    lateinit var playedArtistsCounter: TextView
    lateinit var playedAlbumsCounter: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(requireActivity()).get(MainViewModel::class.java)
        playedTracksCounter = view.findViewById(R.id.played_tracks_counter)!!
        playedMinutesCounter = view.findViewById(R.id.played_minutes_counter)!!
        playedArtistsCounter = view.findViewById(R.id.played_artists_counter)!!
        playedAlbumsCounter = view.findViewById(R.id.played_albums_counter)!!

        observe()
    }

    fun observe() {
        viewModel.tracks.observe(viewLifecycleOwner) {
            playedTracksCounter.text = it.size.toString()
            playedMinutesCounter.text = (viewModel.getCountMinutes() / 60).toString()
            playedArtistsCounter.text = viewModel.getArtistList().distinct().size.toString()
            playedAlbumsCounter.text = viewModel.getAlbumList().distinct().size.toString()
        }
    }
}