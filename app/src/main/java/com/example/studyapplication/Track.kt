package com.example.studyapplication

class Track {
    private val name: String
    private val artist: String
    private val album: String
    private val duration: Int

    constructor(name: String, artist: String, album: String, duration: Int) {
        this.name = name;
        this.artist = artist;
        this.album = album;
        this.duration = duration;
    }

    public fun getName(): String {
        return name;
    }

    public fun getArtist(): String {
        return artist;
    }

    public fun getAlbum(): String {
        return album;
    }

    public fun getDuration(): Int {
        return duration;
    }

}