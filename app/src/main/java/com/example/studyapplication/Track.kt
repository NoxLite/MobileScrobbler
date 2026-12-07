package com.example.studyapplication

import java.sql.Time

class Track {
    private val name: String
    private val artist: String
    private val album: String
    private val duration: Int
    private val time: Time

    constructor(name: String, artist: String, album: String, duration: Int, time: Time) {
        this.name = name
        this.artist = artist
        this.album = album
        this.duration = duration
        this.time = time
    }

    fun getName(): String {
        return name
    }

    fun getArtist(): String {
        return artist
    }

    fun getAlbum(): String {
        return album
    }

    fun getDuration(): Int {
        return duration
    }

    fun getTime(): Time {
        return time
    }
}