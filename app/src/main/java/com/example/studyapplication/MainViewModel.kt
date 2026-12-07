package com.example.studyapplication

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.viewModelScope
import com.example.studyapplication.data.db.AlbumWithTracks
import com.example.studyapplication.data.db.AppDatabase
import com.example.studyapplication.data.db.ArtistWithTracks
import com.example.studyapplication.data.db.TrackWithArtists
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val trackDao = AppDatabase.getInstance(application).trackDao()

    private val _tracks = MediatorLiveData<List<Track>>(emptyList()).apply {
        addSource(trackDao.observeAllTracksFull()) { fullTracks ->
            value = fullTracks.map { it.toTrack() }
        }
    }
    val tracks: LiveData<List<Track>> = _tracks

    val albumsWithTracks: LiveData<List<AlbumWithTracks>> = trackDao.observeAlbumsWithTracks()
    val tracksWithArtists: LiveData<List<TrackWithArtists>> = trackDao.observeTracksWithArtists()
    val artistsWithTracks: LiveData<List<ArtistWithTracks>> = trackDao.observeArtistsWithTracks()

    fun addTrack(track: Track) {
        viewModelScope.launch(Dispatchers.IO) {
            val artists = track.getArtist()
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }

            trackDao.insertFullTrack(
                name = track.getName(),
                artistNames = artists,
                albumTitle = track.getAlbum(),
                durationSeconds = track.getDuration(),
                scrobbledAtMillis = track.getTime().time
            )
        }
    }

    fun getTrackList(): List<Track> {
        return tracks.value ?: emptyList()
    }

    fun getArtistList(): List<String> {
        return tracks.value
            ?.flatMap { track ->
                track.getArtist()
                    .split(",")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
            }
            ?: emptyList()
    }

    fun getAlbumList(): List<String> {
        return tracks.value
            ?.map { it.getAlbum() }
            ?.filter { it.isNotBlank() }
            ?: emptyList()
    }

    fun getCountMinutes(): Int {
        var result = 0
        for (elem in tracks.value ?: emptyList()) {
            result += elem.getDuration()
        }
        return result
    }
}