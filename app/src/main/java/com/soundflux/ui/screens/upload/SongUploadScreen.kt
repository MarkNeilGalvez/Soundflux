package com.soundflux.ui.screens.upload

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.soundflux.ui.components.CenteredButtonText
import com.soundflux.ui.components.GlassCard
import com.soundflux.ui.components.NeonButton
import com.soundflux.ui.theme.SoundFluxThemeExtras
import com.soundflux.util.ServiceLocator

@Composable
fun SongUploadRoute(
    userId: String = ServiceLocator.currentUserIdOrGuest(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val viewModel: UploadViewModel = viewModel(
        factory = UploadViewModelFactory(userId, context.contentResolver)
    )
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.error) {
        state.error?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearError()
        }
    }

    // File pickers
    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val fileName = it.lastPathSegment ?: "audio.mp3"
            viewModel.setAudioUri(it, fileName)
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val fileName = it.lastPathSegment ?: "image.jpg"
            viewModel.setCoverUri(it, fileName)
        }
    }

    // Success dialog
    if (state.isSuccess) {
        AlertDialog(
            onDismissRequest = { viewModel.reset() },
            title = { Text("Upload Successful!", color = Color.White) },
            text = { Text("Your song has been uploaded successfully.", color = Color.White) },
            confirmButton = {
                TextButton(onClick = { viewModel.reset() }) {
                    CenteredButtonText(text = "OK", color = Color.White)
                }
            },
            containerColor = SoundFluxThemeExtras.neon.backgroundGradient.first(),
            titleContentColor = Color.White,
            textContentColor = Color.White
        )
    }

    val palette = SoundFluxThemeExtras.neon

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent
    ) { paddingValues ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(palette.backgroundGradient))
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(paddingValues)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            item {
                Text(
                    text = "Upload a new track",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White
                )
            }

            if (state.isUploading) {
                item {
                    GlassCard {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Uploading... ${(state.uploadProgress * 100).toInt()}%",
                                color = Color.White,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            LinearProgressIndicator(
                                progress = state.uploadProgress,
                                modifier = Modifier.fillMaxWidth(),
                                color = palette.accentGradient.first()
                            )
                        }
                    }
                }
            }

            item {
                UploadCard(
                    title = "Upload MP3 file",
                    description = state.audioFileName ?: "Choose a high-quality MP3 file.",
                    icon = Icons.Rounded.CloudUpload,
                    isSelected = state.audioUri != null
                ) {
                    audioPickerLauncher.launch("audio/*")
                }
            }

            item {
                UploadCard(
                    title = "Upload cover art",
                    description = state.coverFileName ?: "PNG/JPEG, at least 1500x1500.",
                    icon = Icons.Rounded.Image,
                    isSelected = state.coverUri != null
                ) {
                    imagePickerLauncher.launch("image/*")
                }
            }

            item {
                GlassCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Metadata",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        TextField(
                            value = state.title,
                            onValueChange = { viewModel.updateTitle(it) },
                            label = { Text("Title", color = Color.White.copy(alpha = 0.7f)) },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.White.copy(alpha = 0.1f),
                                unfocusedContainerColor = Color.White.copy(alpha = 0.05f),
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedLabelColor = Color.White,
                                unfocusedLabelColor = Color.White.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        TextField(
                            value = state.artist,
                            onValueChange = { viewModel.updateArtist(it) },
                            label = { Text("Artist", color = Color.White.copy(alpha = 0.7f)) },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.White.copy(alpha = 0.1f),
                                unfocusedContainerColor = Color.White.copy(alpha = 0.05f),
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedLabelColor = Color.White,
                                unfocusedLabelColor = Color.White.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        TextField(
                            value = state.album,
                            onValueChange = { viewModel.updateAlbum(it) },
                            label = { Text("Album", color = Color.White.copy(alpha = 0.7f)) },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.White.copy(alpha = 0.1f),
                                unfocusedContainerColor = Color.White.copy(alpha = 0.05f),
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedLabelColor = Color.White,
                                unfocusedLabelColor = Color.White.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        TextField(
                            value = state.genre,
                            onValueChange = { viewModel.updateGenre(it) },
                            label = { Text("Genre", color = Color.White.copy(alpha = 0.7f)) },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.White.copy(alpha = 0.1f),
                                unfocusedContainerColor = Color.White.copy(alpha = 0.05f),
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedLabelColor = Color.White,
                                unfocusedLabelColor = Color.White.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            item {
                ValidationMessage(
                    isMp3Ready = state.audioUri != null,
                    isCoverReady = state.coverUri != null,
                    isTitleReady = state.title.isNotBlank(),
                    isArtistReady = state.artist.isNotBlank()
                )
            }

            item {
                NeonButton(
                    text = if (state.isUploading) "Uploading..." else "Upload to Firebase Storage",
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isUploading && state.audioUri != null && state.coverUri != null &&
                            state.title.isNotBlank() && state.artist.isNotBlank(),
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.CloudUpload,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                ) {
                    viewModel.uploadSong()
                }
            }
        }
    }
}

@Composable
private fun UploadCard(
    title: String,
    description: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val palette = SoundFluxThemeExtras.neon
    GlassCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() }
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) palette.accentGradient.first() else Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.padding(8.dp)
                )
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Text(
                        text = description,
                        color = Color.White.copy(alpha = 0.7f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            // Gradient indicator bar on the right
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(
                        Brush.verticalGradient(
                            if (isSelected) palette.accentGradient else palette.primaryGradient
                        )
                    )
            )
        }
    }
}

@Composable
private fun ValidationMessage(
    isMp3Ready: Boolean,
    isCoverReady: Boolean,
    isTitleReady: Boolean,
    isArtistReady: Boolean
) {
    val valid = isMp3Ready && isCoverReady && isTitleReady && isArtistReady
    val message = when {
        !isTitleReady -> "Please enter a title"
        !isArtistReady -> "Please enter an artist"
        !isMp3Ready -> "Please add an MP3 file"
        !isCoverReady -> "Please add a cover image"
        else -> "Ready to upload"
    }
    
    GlassCard {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = if (valid) Color(0xFF4EFFB4) else Color(0xFFFFD24E)
            )
            Text(
                text = message,
                color = Color.White
            )
        }
    }
}
