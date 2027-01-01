package com.example.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import com.example.model.MusicTrack
import com.example.model.Playlist
import com.example.model.TrackAccentStyle
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "tracks")
data class TrackEntity(
    @PrimaryKey val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val formatBadge: String,
    val sizeLabel: String,
    val sourceLabel: String,
    val uriString: String,
    val rawResId: Int?,
    val accentStyle: String,
    val isFavorite: Boolean,
    val lastPlayedAt: Long
) {
    fun toDomain(): MusicTrack = MusicTrack(
        id = id,
        title = title,
        artist = artist,
        album = album,
        durationMs = durationMs,
        formatBadge = formatBadge,
        sizeLabel = sizeLabel,
        sourceLabel = sourceLabel,
        uriString = uriString,
        rawResId = rawResId,
        accentStyle = if (accentStyle == TrackAccentStyle.ORANGE.name) {
            TrackAccentStyle.ORANGE
        } else {
            TrackAccentStyle.GREEN
        },
        isFavorite = isFavorite,
        lastPlayedAt = lastPlayedAt
    )

    companion object {
        fun fromDomain(track: MusicTrack): TrackEntity = TrackEntity(
            id = track.id,
            title = track.title,
            artist = track.artist,
            album = track.album,
            durationMs = track.durationMs,
            formatBadge = track.formatBadge,
            sizeLabel = track.sizeLabel,
            sourceLabel = track.sourceLabel,
            uriString = track.uriString,
            rawResId = track.rawResId,
            accentStyle = track.accentStyle.name,
            isFavorite = track.isFavorite,
            lastPlayedAt = track.lastPlayedAt
        )
    }
}

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val serializedTrackIds: String,
    val isOrange: Boolean
) {
    fun toDomain(): Playlist = Playlist(
        id = id,
        name = name,
        description = description,
        trackIds = serializedTrackIds.split("|").filter { it.isNotBlank() },
        isOrange = isOrange
    )

    companion object {
        fun fromDomain(playlist: Playlist): PlaylistEntity = PlaylistEntity(
            id = playlist.id,
            name = playlist.name,
            description = playlist.description,
            serializedTrackIds = playlist.trackIds.joinToString("|"),
            isOrange = playlist.isOrange
        )
    }
}

@Dao
interface TrackDao {
    @Query("SELECT * FROM tracks ORDER BY CASE WHEN lastPlayedAt > 0 THEN 0 ELSE 1 END, lastPlayedAt DESC, title ASC")
    fun observeAllTracks(): Flow<List<TrackEntity>>

    @Query("SELECT * FROM tracks WHERE lastPlayedAt > 0 ORDER BY lastPlayedAt DESC LIMIT 20")
    fun observeRecentTracks(): Flow<List<TrackEntity>>

    @Query("SELECT * FROM tracks ORDER BY CASE WHEN lastPlayedAt > 0 THEN 0 ELSE 1 END, lastPlayedAt DESC, title ASC")
    suspend fun getAllTracksOnce(): List<TrackEntity>

    @Query("SELECT COUNT(*) FROM tracks")
    suspend fun countTracks(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(tracks: List<TrackEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(track: TrackEntity)

    @Query("UPDATE tracks SET lastPlayedAt = :timestamp WHERE id = :trackId")
    suspend fun markPlayed(trackId: String, timestamp: Long)

    @Query("UPDATE tracks SET isFavorite = :isFavorite WHERE id = :trackId")
    suspend fun setFavorite(trackId: String, isFavorite: Boolean)

    @Query("UPDATE tracks SET lastPlayedAt = 0")
    suspend fun clearRecentHistory()

    @Query("DELETE FROM tracks WHERE id = :trackId")
    suspend fun deleteTrack(trackId: String)
}

@Dao
interface PlaylistDao {
    @Query("SELECT * FROM playlists ORDER BY name ASC")
    fun observePlaylists(): Flow<List<PlaylistEntity>>

    @Query("SELECT * FROM playlists ORDER BY name ASC")
    suspend fun getAllPlaylistsOnce(): List<PlaylistEntity>

    @Query("SELECT COUNT(*) FROM playlists")
    suspend fun countPlaylists(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(playlists: List<PlaylistEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(playlist: PlaylistEntity)

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deletePlaylist(playlistId: String)
}

@Database(
    entities = [TrackEntity::class, PlaylistEntity::class],
    version = 1,
    exportSchema = false
)
abstract class BrisaDatabase : RoomDatabase() {
    abstract fun trackDao(): TrackDao
    abstract fun playlistDao(): PlaylistDao
}
