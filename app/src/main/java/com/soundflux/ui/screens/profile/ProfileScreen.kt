package com.soundflux.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.soundflux.ui.components.GlassCard
import com.soundflux.ui.components.NeonButton
import com.soundflux.ui.components.ScreenTopBar
import com.soundflux.ui.theme.SoundFluxThemeExtras

@Composable
fun ProfileRoute(
    userName: String = "",
    userEmail: String = "",
    userPhotoUrl: String? = null,
    followerCount: Int? = null,
    playlistCount: Int? = null,
    uploadsCount: Int? = null,
    onOpenDrawer: () -> Unit = {},
    onSignIn: () -> Unit = {},
    onLogout: () -> Unit = {},
    isGuest: Boolean = false,
    modifier: Modifier = Modifier
) {
    val palette = SoundFluxThemeExtras.neon
    if (isGuest) {
        GuestProfileScreen(
            onOpenDrawer = onOpenDrawer,
            onSignIn = onSignIn,
            modifier = modifier
        )
        return
    }
    var username by remember(userName) { mutableStateOf(userName.ifBlank { "SoundFlux user" }) }
    var selectedTheme by remember { mutableStateOf(0) }
    val themes = listOf("Aurora", "Midnight", "Sunset")
    val stats = remember(followerCount, playlistCount, uploadsCount) {
        buildList {
            followerCount?.let { add("Followers" to formatCount(it)) }
            playlistCount?.let { add("Playlists" to it.toString()) }
            uploadsCount?.let { add("Uploads" to it.toString()) }
        }.takeIf { it.isNotEmpty() }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(colors = palette.backgroundGradient)
            )
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        ScreenTopBar(
            title = "Profile",
            navigationIcon = Icons.Rounded.Menu,
            onNavigationClick = onOpenDrawer
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ProfileHeader(
                username = username,
                email = userEmail,
                onUsernameChange = { username = it },
                photoUrl = userPhotoUrl
            )
            stats?.let { StatsRow(it) }
            ThemeSwitcher(themes = themes, selected = selectedTheme, onThemeSelected = { selectedTheme = it })
            NeonButton(
                text = "Save changes",
                modifier = Modifier.fillMaxWidth()
            ) {
                // TODO persist profile changes
            }
            Spacer(modifier = Modifier.height(8.dp))
            NeonButton(
                text = "Log out",
                modifier = Modifier.fillMaxWidth(),
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.ExitToApp,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            ) {
                onLogout()
            }
        }
    }
}

@Composable
private fun GuestProfileScreen(
    onOpenDrawer: () -> Unit,
    onSignIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = SoundFluxThemeExtras.neon
    val limitations = listOf(
        "Favorites disabled" to "Save tracks once you sign in with a full account.",
        "Downloads unavailable" to "Offline caching is reserved for registered listeners.",
        "History resets" to "Your plays and preferences reset each time you relaunch demo mode."
    )
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(colors = palette.backgroundGradient)
            )
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        ScreenTopBar(
            title = "Guest mode",
            navigationIcon = Icons.Rounded.Menu,
            onNavigationClick = onOpenDrawer
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            GlassCard {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PersonAdd,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                            .padding(12.dp)
                    )
                    Text(
                        text = "Welcome, Guest",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                        color = Color.White
                    )
                    Text(
                        text = "Explore the SoundFlux demo catalog. Sign in to sync favorites, keep history, and unlock uploads.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
            GlassCard {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Demo limitations",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    limitations.forEach { (title, body) ->
                        GuestLimitationRow(title = title, body = body)
                    }
                }
            }
            GlassCard {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Need more?",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = "Create an account to unlock favorites, playlists, uploads, and offline playback.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    NeonButton(
                        text = "Sign in to unlock everything",
                        modifier = Modifier.fillMaxWidth(),
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.PersonAdd,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    ) {
                        onSignIn()
                    }
                }
            }
        }
    }
}

@Composable
private fun GuestLimitationRow(
    title: String,
    body: String
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Info,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.8f),
            modifier = Modifier.size(20.dp)
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun ProfileHeader(
    username: String,
    email: String,
    onUsernameChange: (String) -> Unit,
    photoUrl: String?
    ) {
    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
                    .clickable { /* TODO pick photo */ },
                contentAlignment = Alignment.Center
            ) {
                if (!photoUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = photoUrl,
                        contentDescription = "Profile photo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = "Profile photo placeholder",
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(48.dp)
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.CameraAlt,
                    contentDescription = "Edit photo",
                    tint = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(6.dp)
                )
            }
            TextField(
                value = username,
                onValueChange = onUsernameChange,
                singleLine = true,
                label = { Text("Display name") },
                leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White.copy(alpha = 0.08f),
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
            Text(
                text = email.ifBlank { "No email on file" },
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun StatsRow(stats: List<Pair<String, String>>) {
    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            stats.forEach { (label, value) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(value, style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.ExtraBold))
                    Text(label, color = Color.White.copy(alpha = 0.7f))
                }
            }
        }
    }
}

private fun formatCount(value: Int): String {
    return when {
        value >= 1_000_000 -> String.format("%.1fM", value / 1_000_000f).removeSuffix(".0") + "M"
        value >= 1_000 -> String.format("%.1fK", value / 1_000f).removeSuffix(".0") + "K"
        else -> value.toString()
    }
}

@Composable
private fun ThemeSwitcher(
    themes: List<String>,
    selected: Int,
    onThemeSelected: (Int) -> Unit
) {
    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Theme glow", color = Color.White, style = MaterialTheme.typography.titleMedium)
                Icon(imageVector = Icons.Rounded.BrightnessMedium, contentDescription = null, tint = Color.White)
            }
            themes.forEachIndexed { index, name ->
                val isSelected = index == selected
                Surface(
                    color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.04f),
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth().clickable { onThemeSelected(index) }
                ) {
                    Text(
                        text = name,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        color = Color.White,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}
