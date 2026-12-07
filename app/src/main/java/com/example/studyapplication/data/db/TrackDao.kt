package com.example.studyapplication.data.db

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface TrackDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAlbum(album: AlbumEntity): Long

    @Query("SELECT * FROM albums WHERE title = :title LIMIT 1")
    suspend fun findAlbumByTitle(title: String): AlbumEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertArtist(artist: ArtistEntity): Long

    @Query("SELECT * FROM artists WHERE name = :name LIMIT 1")
    suspend fun findArtistByName(name: String): ArtistEntity?

    @Insert
    suspend fun insertTrack(track: TrackEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrackDetails(details: TrackDetailsEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTrackArtistCrossRef(crossRef: TrackArtistCrossRef)

    @Transaction
    suspend fun insertFullTrack(
        name: String,
        artistNames: List<String>,
        albumTitle: String,
        durationSeconds: Int,
        scrobbledAtMillis: Long
    ): Long {
        val normalizedAlbum = albumTitle.trim()
        val albumId = if (normalizedAlbum.isNotEmpty()) {
            val insertedId = insertAlbum(AlbumEntity(title = normalizedAlbum))
            if (insertedId != -1L) {
                insertedId
            } else {
                findAlbumByTitle(normalizedAlbum)?.id
            }
        } else {
            null
        }

        val trackId = insertTrack(TrackEntity(name = name.trim(), albumId = albumId))

        insertTrackDetails(
            TrackDetailsEntity(
                trackId = trackId,
                durationSeconds = durationSeconds,
                scrobbledAtMillis = scrobbledAtMillis
            )
        )

        artistNames
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .forEach { artistName ->
                val insertedArtistId = insertArtist(ArtistEntity(name = artistName))
                val artistId = if (insertedArtistId != -1L) {
                    insertedArtistId
                } else {
                    findArtistByName(artistName)?.id ?: return@forEach
                }
                insertTrackArtistCrossRef(
                    TrackArtistCrossRef(trackId = trackId, artistId = artistId)
                )
            }

        return trackId
    }

    /** Все треки со всеми связями (для списка истории и статистики). */
    @Transaction
    @Query("SELECT * FROM tracks ORDER BY id DESC")
    fun observeAllTracksFull(): LiveData<List<TrackFull>>

    /** Связь 1:1 — трек и его детали. */
    @Transaction
    @Query("SELECT * FROM tracks WHERE id = :trackId")
    suspend fun getTrackWithDetails(trackId: Long): TrackWithDetails?

    /** Связь 1:N — все альбомы со списком их треков. */
    @Transaction
    @Query("SELECT * FROM albums ORDER BY title ASC")
    fun observeAlbumsWithTracks(): LiveData<List<AlbumWithTracks>>

    /** Связь M:N — треки и их исполнители. */
    @Transaction
    @Query("SELECT * FROM tracks ORDER BY id DESC")
    fun observeTracksWithArtists(): LiveData<List<TrackWithArtists>>

    /** Связь M:N — исполнители и их треки. */
    @Transaction
    @Query("SELECT * FROM artists ORDER BY name ASC")
    fun observeArtistsWithTracks(): LiveData<List<ArtistWithTracks>>

    @Query("DELETE FROM tracks WHERE id = :trackId")
    suspend fun deleteTrack(trackId: Long)
}
