package com.soundflux.data.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DownloadedPlaylistDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlaylist(playlist: DownloadedPlaylistEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlaylists(playlists: List<DownloadedPlaylistEntity>)

    @Query("SELECT * FROM downloaded_playlists WHERE userId = :userId ORDER BY downloadedAt DESC")
    fun observePlaylists(userId: String): Flow<List<DownloadedPlaylistEntity>>

    @Query("SELECT * FROM downloaded_playlists WHERE playlistId = :playlistId LIMIT 1")
    suspend fun getPlaylist(playlistId: String): DownloadedPlaylistEntity?

    @Query("DELETE FROM downloaded_playlists WHERE playlistId = :playlistId")
    suspend fun deletePlaylist(playlistId: String)

    @Query("DELETE FROM downloaded_playlists WHERE userId = :userId")
    suspend fun clearUserPlaylists(userId: String)
}

