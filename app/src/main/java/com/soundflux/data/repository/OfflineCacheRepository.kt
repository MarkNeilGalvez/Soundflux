package com.soundflux.data.repository

import com.soundflux.data.room.DownloadedPlaylistDao
import com.soundflux.data.room.DownloadedPlaylistEntity
import com.soundflux.data.room.OfflineSongDao
import com.soundflux.data.room.OfflineSongEntity
import kotlinx.coroutines.flow.Flow

class OfflineCacheRepository(
    private val offlineSongDao: OfflineSongDao,
    private val downloadedPlaylistDao: DownloadedPlaylistDao
) {

    fun observeOfflineSongs(userId: String): Flow<List<OfflineSongEntity>> =
        offlineSongDao.observeSongs(userId)

    suspend fun saveOfflineSong(entity: OfflineSongEntity) =
        offlineSongDao.upsertSong(entity)

    suspend fun saveOfflineSongs(entities: List<OfflineSongEntity>) =
        offlineSongDao.upsertSongs(entities)

    suspend fun getOfflineSong(songId: String): OfflineSongEntity? =
        offlineSongDao.getSong(songId)

    suspend fun updateLyrics(songId: String, lyrics: String?) =
        offlineSongDao.updateLyrics(songId, lyrics)

    suspend fun deleteOfflineSong(songId: String) =
        offlineSongDao.deleteSong(songId)

    suspend fun clearOfflineSongs(userId: String) =
        offlineSongDao.clearUserSongs(userId)

    fun observeDownloadedPlaylists(userId: String): Flow<List<DownloadedPlaylistEntity>> =
        downloadedPlaylistDao.observePlaylists(userId)

    suspend fun saveDownloadedPlaylist(entity: DownloadedPlaylistEntity) =
        downloadedPlaylistDao.upsertPlaylist(entity)

    suspend fun saveDownloadedPlaylists(entities: List<DownloadedPlaylistEntity>) =
        downloadedPlaylistDao.upsertPlaylists(entities)

    suspend fun getDownloadedPlaylist(playlistId: String): DownloadedPlaylistEntity? =
        downloadedPlaylistDao.getPlaylist(playlistId)

    suspend fun deleteDownloadedPlaylist(playlistId: String) =
        downloadedPlaylistDao.deletePlaylist(playlistId)

    suspend fun clearDownloadedPlaylists(userId: String) =
        downloadedPlaylistDao.clearUserPlaylists(userId)
}

