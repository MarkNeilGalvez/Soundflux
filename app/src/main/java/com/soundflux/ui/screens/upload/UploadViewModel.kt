package com.soundflux.ui.screens.upload

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.firebase.Timestamp
import com.soundflux.data.model.Song
import com.soundflux.data.repository.SongRepository
import com.soundflux.data.repository.StorageRepository
import com.soundflux.util.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class UploadUiState(
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val genre: String = "",
    val audioUri: Uri? = null,
    val audioFileName: String? = null,
    val coverUri: Uri? = null,
    val coverFileName: String? = null,
    val isUploading: Boolean = false,
    val uploadProgress: Float = 0f,
    val error: String? = null,
    val isSuccess: Boolean = false
)

class UploadViewModel(
    private val userId: String,
    private val contentResolver: ContentResolver,
    private val storageRepository: StorageRepository = ServiceLocator.storageRepository,
    private val songRepository: SongRepository = ServiceLocator.songRepository
) : ViewModel() {

    private val _state = MutableStateFlow(UploadUiState())
    val state = _state.asStateFlow()

    fun updateTitle(title: String) {
        _state.update { it.copy(title = title) }
    }

    fun updateArtist(artist: String) {
        _state.update { it.copy(artist = artist) }
    }

    fun updateAlbum(album: String) {
        _state.update { it.copy(album = album) }
    }

    fun updateGenre(genre: String) {
        _state.update { it.copy(genre = genre) }
    }

    fun setAudioUri(uri: Uri, fileName: String) {
        _state.update { 
            it.copy(
                audioUri = uri,
                audioFileName = fileName,
                error = null
            ) 
        }
    }

    fun setCoverUri(uri: Uri, fileName: String) {
        _state.update { 
            it.copy(
                coverUri = uri,
                coverFileName = fileName,
                error = null
            ) 
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    fun reset() {
        _state.value = UploadUiState()
    }

    fun uploadSong() {
        val currentState = _state.value

        // Validation
        if (currentState.title.isBlank()) {
            _state.update { it.copy(error = "Title is required") }
            return
        }
        if (currentState.artist.isBlank()) {
            _state.update { it.copy(error = "Artist is required") }
            return
        }
        if (currentState.audioUri == null) {
            _state.update { it.copy(error = "Please select an audio file") }
            return
        }
        if (currentState.coverUri == null) {
            _state.update { it.copy(error = "Please select a cover image") }
            return
        }

        viewModelScope.launch {
            _state.update { 
                it.copy(
                    isUploading = true,
                    uploadProgress = 0f,
                    error = null,
                    isSuccess = false
                ) 
            }

            try {
                // Read audio file bytes
                val audioBytes = readUriBytes(currentState.audioUri!!)
                if (audioBytes == null) {
                    _state.update { 
                        it.copy(
                            isUploading = false,
                            error = "Failed to read audio file"
                        ) 
                    }
                    return@launch
                }

                _state.update { it.copy(uploadProgress = 0.2f) }

                // Upload audio
                val audioContentType = getContentType(currentState.audioFileName ?: "audio.mp3")
                val audioUrlResult = storageRepository.uploadSongAudio(audioBytes, audioContentType)
                
                if (audioUrlResult.isFailure) {
                    _state.update { 
                        it.copy(
                            isUploading = false,
                            error = audioUrlResult.exceptionOrNull()?.message ?: "Failed to upload audio"
                        ) 
                    }
                    return@launch
                }

                val audioUrl = audioUrlResult.getOrNull()!!
                _state.update { it.copy(uploadProgress = 0.5f) }

                // Read cover image bytes
                val coverBytes = readUriBytes(currentState.coverUri!!)
                if (coverBytes == null) {
                    _state.update { 
                        it.copy(
                            isUploading = false,
                            error = "Failed to read cover image"
                        ) 
                    }
                    return@launch
                }

                _state.update { it.copy(uploadProgress = 0.7f) }

                // Upload cover
                val coverContentType = getContentType(currentState.coverFileName ?: "image.jpg")
                val coverUrlResult = storageRepository.uploadCoverImage(coverBytes, coverContentType)
                
                if (coverUrlResult.isFailure) {
                    _state.update { 
                        it.copy(
                            isUploading = false,
                            error = coverUrlResult.exceptionOrNull()?.message ?: "Failed to upload cover image"
                        ) 
                    }
                    return@launch
                }

                val coverUrl = coverUrlResult.getOrNull()!!
                _state.update { it.copy(uploadProgress = 0.9f) }

                // Create song document
                val song = Song(
                    id = UUID.randomUUID().toString(),
                    title = currentState.title.trim(),
                    artist = currentState.artist.trim(),
                    album = currentState.album.trim(),
                    genre = currentState.genre.trim(),
                    audioUrl = audioUrl,
                    coverUrl = coverUrl,
                    uploaderId = userId,
                    createdAt = Timestamp.now()
                )

                val createResult = songRepository.createSong(song)
                
                if (createResult.isFailure) {
                    _state.update { 
                        it.copy(
                            isUploading = false,
                            error = createResult.exceptionOrNull()?.message ?: "Failed to create song record"
                        ) 
                    }
                    return@launch
                }

                _state.update { 
                    it.copy(
                        isUploading = false,
                        uploadProgress = 1f,
                        isSuccess = true
                    ) 
                }

            } catch (e: Exception) {
                _state.update { 
                    it.copy(
                        isUploading = false,
                        error = e.message ?: "Upload failed"
                    ) 
                }
            }
        }
    }

    private fun readUriBytes(uri: Uri): ByteArray? {
        return try {
            contentResolver.openInputStream(uri)?.use { inputStream ->
                inputStream.readBytes()
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun getContentType(fileName: String): String {
        return when {
            fileName.endsWith(".mp3", ignoreCase = true) -> "audio/mpeg"
            fileName.endsWith(".m4a", ignoreCase = true) -> "audio/mp4"
            fileName.endsWith(".wav", ignoreCase = true) -> "audio/wav"
            fileName.endsWith(".png", ignoreCase = true) -> "image/png"
            fileName.endsWith(".jpg", ignoreCase = true) || fileName.endsWith(".jpeg", ignoreCase = true) -> "image/jpeg"
            else -> "application/octet-stream"
        }
    }
}

@Suppress("UNCHECKED_CAST")
class UploadViewModelFactory(
    private val userId: String,
    private val contentResolver: ContentResolver
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return UploadViewModel(userId, contentResolver) as T
    }
}

