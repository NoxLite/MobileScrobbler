package com.example.studyapplication

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.findNavController
import com.google.android.material.button.MaterialButton

class HomeFragment : Fragment(R.layout.fragment_home) {
    private lateinit var viewModel: MainViewModel

    lateinit var playedTracksCounter: TextView
    lateinit var playedMinutesCounter: TextView
    lateinit var playedArtistsCounter: TextView
    lateinit var playedAlbumsCounter: TextView

    lateinit var historyButton: MaterialButton

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(requireActivity()).get(MainViewModel::class.java)
        playedTracksCounter = view.findViewById(R.id.played_tracks_counter)!!
        playedMinutesCounter = view.findViewById(R.id.played_minutes_counter)!!
        playedArtistsCounter = view.findViewById(R.id.played_artists_counter)!!
        playedAlbumsCounter = view.findViewById(R.id.played_albums_counter)!!

        historyButton = view.findViewById(R.id.history_button)
        historyButton.setOnClickListener { v ->
            v?.findNavController()?.navigate(R.id.action_nav_home_to_nav_history)
        }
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
