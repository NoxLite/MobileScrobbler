package com.example.studyapplication

import java.sql.Time

data class Scrobble(
    val id: Int,
    val name: String,
    val artist: String,
    val time: Time
)