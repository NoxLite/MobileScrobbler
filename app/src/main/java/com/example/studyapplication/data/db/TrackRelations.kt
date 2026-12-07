package com.example.studyapplication.data.db

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.example.studyapplication.Track
import java.sql.Time

/** Связь 1:1 — один трек и его детали прослушивания. */
data class TrackWithDetails(
    @Embedded
    val track: TrackEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "track_id"
    )
    val details: TrackDetailsEntity?
)

/** Связь 1:N — один альбом содержит много треков. */
data class AlbumWithTracks(
    @Embedded
    val album: AlbumEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "album_id"
    )
    val tracks: List<TrackEntity>
)

/** Связь M:N — у трека может быть несколько исполнителей. */
data class TrackWithArtists(
    @Embedded
    val track: TrackEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = TrackArtistCrossRef::class,
            parentColumn = "track_id",
            entityColumn = "artist_id"
        )
    )
    val artists: List<ArtistEntity>
)

/** Обратная связь M:N — у исполнителя может быть много треков. */
data class ArtistWithTracks(
    @Embedded
    val artist: ArtistEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = TrackArtistCrossRef::class,
            parentColumn = "artist_id",
            entityColumn = "track_id"
        )
    )
    val tracks: List<TrackEntity>
)

/** Полное представление трека со всеми связями для UI. */
data class TrackFull(
    @Embedded
    val track: TrackEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "track_id"
    )
    val details: TrackDetailsEntity?,
    @Relation(
        parentColumn = "album_id",
        entityColumn = "id"
    )
    val album: AlbumEntity?,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = TrackArtistCrossRef::class,
            parentColumn = "track_id",
            entityColumn = "artist_id"
        )
    )
    val artists: List<ArtistEntity>
) {
    fun toTrack(): Track {
        val artistText = artists.joinToString(", ") { it.name }
        val albumText = album?.title.orEmpty()
        val duration = details?.durationSeconds ?: 0
        val time = Time(details?.scrobbledAtMillis ?: 0L)
        return Track(
            name = track.name,
            artist = artistText,
            album = albumText,
            duration = duration,
            time = time
        )
    }
}
