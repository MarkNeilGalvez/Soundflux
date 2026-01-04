package com.soundflux.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.soundflux.ui.theme.SoundFluxThemeExtras
import androidx.compose.material3.rememberDrawerState
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.graphics.vector.ImageVector
import com.soundflux.player.SharedPlayerManager
import com.soundflux.ui.screens.auth.ForgotPasswordRoute
import com.soundflux.ui.screens.auth.LoginRoute
import com.soundflux.ui.screens.auth.RegisterRoute
import com.soundflux.ui.screens.ai.AiPlaylistRoute
import com.soundflux.ui.screens.equalizer.EqualizerRoute
import com.soundflux.ui.screens.favorites.FavoritesRoute
import com.soundflux.ui.screens.home.AllSongsRoute
import com.soundflux.ui.screens.home.HomeRoute
import com.soundflux.ui.screens.intro.IntroRoute
import com.soundflux.ui.screens.library.LibraryRoute
import com.soundflux.ui.screens.player.PlayerRoute
import com.soundflux.ui.screens.playlist.PlaylistRoute
import com.soundflux.ui.screens.profile.ProfileRoute
import com.soundflux.ui.screens.search.SearchRoute
import com.soundflux.ui.components.SoundFluxBottomNavigation
import com.soundflux.ui.components.BottomMiniPlayer
import com.soundflux.ui.components.MiniPlayerState
import com.soundflux.ui.media.MediaViewModel
import com.soundflux.ui.screens.splash.SplashRoute
import com.soundflux.ui.screens.upload.SongUploadRoute
import com.soundflux.ui.screens.vibe.VibeModeRoute
import com.soundflux.util.ServiceLocator
import kotlinx.coroutines.launch

sealed class SoundFluxDestination(val route: String) {
    data object Splash : SoundFluxDestination("splash")
    data object Intro : SoundFluxDestination("intro")
    data object Login : SoundFluxDestination("login")
    data object ForgotPassword : SoundFluxDestination("forgot_password")
    data object Register : SoundFluxDestination("register")
    data object Home : SoundFluxDestination("home")
    data object Player : SoundFluxDestination("player")
    data object AllSongs : SoundFluxDestination("all_songs")
    data object Search : SoundFluxDestination("search")
    data object Library : SoundFluxDestination("library")
    data object Playlist : SoundFluxDestination("playlist")
    data object SongUpload : SoundFluxDestination("song_upload")
    data object Favorites : SoundFluxDestination("favorites")
    data object Profile : SoundFluxDestination("profile")
    data object VibeMode : SoundFluxDestination("vibe_mode")
    data object Equalizer : SoundFluxDestination("equalizer")
    data object AiPlaylist : SoundFluxDestination("ai_playlist")
}

@Composable
fun SoundFluxNavHost(
    userId: String,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val drawerDestinations = remember {
        listOf(
            DrawerDestination("Home", "Dashboard", Icons.Rounded.Home, SoundFluxDestination.Home),
            DrawerDestination("Search", "Find songs", Icons.Rounded.Search, SoundFluxDestination.Search),
            DrawerDestination("Player", "Now playing", Icons.Rounded.PlayArrow, SoundFluxDestination.Player),
            DrawerDestination("Playlists", "Curated lists", Icons.Rounded.LibraryMusic, SoundFluxDestination.Playlist),
            DrawerDestination("Favorites", "Loved tracks", Icons.Rounded.Favorite, SoundFluxDestination.Favorites),
            DrawerDestination("AI Mix", "Personal blend", Icons.Rounded.AutoAwesome, SoundFluxDestination.AiPlaylist),
            DrawerDestination("Upload", "Share music", Icons.Rounded.Upload, SoundFluxDestination.SongUpload),
            DrawerDestination("Vibe Mode", "Immersive UI", Icons.Rounded.GraphicEq, SoundFluxDestination.VibeMode),
            DrawerDestination("Equalizer", "Tune audio", Icons.Rounded.Equalizer, SoundFluxDestination.Equalizer)
        )
    }
    val drawerEligibleRoutes = remember {
        drawerDestinations.map { it.destination.route }.toSet() + setOf(
            SoundFluxDestination.Profile.route,
            SoundFluxDestination.Library.route
        )
    }

    val userSessionViewModel: com.soundflux.ui.session.UserSessionViewModel = viewModel(factory = com.soundflux.ui.session.UserSessionViewModel.Factory)
    val currentUser by userSessionViewModel.user.collectAsStateWithLifecycle()
    val isLoggedIn = currentUser != null
    val introSeen by ServiceLocator.userPreferencesRepository.introSeenFlow
        .collectAsStateWithLifecycle(initialValue = false)

    val isGuestUser = ServiceLocator.isGuest(userId)

    val mediaViewModel: MediaViewModel = viewModel(
        factory = MediaViewModel.factory(
            userId = userId,
            repository = ServiceLocator.mediaRepository,
            isGuest = isGuestUser
        )
    )
    val playbackState by mediaViewModel.playbackState.collectAsStateWithLifecycle()
    val homeState by mediaViewModel.homeState.collectAsStateWithLifecycle()
    val allSongsCatalog by mediaViewModel.allSongs.collectAsStateWithLifecycle()
    val favoritesState by mediaViewModel.favorites.collectAsStateWithLifecycle()
    val libraryState by mediaViewModel.libraryState.collectAsStateWithLifecycle()
    val searchState by mediaViewModel.searchState.collectAsStateWithLifecycle()
    
    val shouldShowIntro = !introSeen && !isLoggedIn && isGuestUser
    val preferenceReady = true

    val isCurrentTrackLiked = playbackState.songId.isNotBlank() &&
        favoritesState.any { it.id == playbackState.songId }

    val authRoutes = remember {
        setOf(
            SoundFluxDestination.Splash.route,
            SoundFluxDestination.Intro.route,
            SoundFluxDestination.Login.route,
            SoundFluxDestination.Register.route,
            SoundFluxDestination.ForgotPassword.route
        )
    }

    LaunchedEffect(isLoggedIn, currentRoute) {
        if (isLoggedIn && currentRoute != null && currentRoute in authRoutes) {
            navController.navigate(SoundFluxDestination.Home.route) {
                popUpTo(SoundFluxDestination.Home.route) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    val navGraphContent: @Composable () -> Unit = {
        NavHost(
            navController = navController,
            startDestination = SoundFluxDestination.Splash.route,
            modifier = modifier
        ) {
        composable(SoundFluxDestination.Splash.route) {
            SplashRoute(
                shouldShowIntro = shouldShowIntro,
                isPreferenceLoaded = preferenceReady,
                isLoggedIn = isLoggedIn,
                onIntro = {
                    navController.navigate(SoundFluxDestination.Intro.route) {
                        popUpTo(SoundFluxDestination.Splash.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onLogin = {
                    navController.navigate(SoundFluxDestination.Login.route) {
                        popUpTo(SoundFluxDestination.Splash.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onHome = {
                    navController.navigate(SoundFluxDestination.Home.route) {
                        popUpTo(SoundFluxDestination.Splash.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(SoundFluxDestination.Intro.route) {
            if (isLoggedIn) {
                LaunchedEffect(Unit) {
                    navController.navigate(SoundFluxDestination.Home.route) {
                        popUpTo(SoundFluxDestination.Home.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            } else {
                IntroRoute(
                    onFinished = {
                        coroutineScope.launch {
                            ServiceLocator.userPreferencesRepository.setIntroSeen(true)
                            navController.navigate(SoundFluxDestination.Login.route) {
                                popUpTo(SoundFluxDestination.Splash.route) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        composable(SoundFluxDestination.Login.route) {
            LoginRoute(
                onLoginSuccess = {
                    navController.navigate(SoundFluxDestination.Home.route) {
                        popUpTo(SoundFluxDestination.Login.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onRegisterClick = {
                    navController.navigate(SoundFluxDestination.Register.route) {
                        launchSingleTop = true
                    }
                },
                onForgotPassword = {
                    navController.navigate(SoundFluxDestination.ForgotPassword.route) {
                        launchSingleTop = true
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(SoundFluxDestination.Register.route) {
            RegisterRoute(
                onRegisterSuccess = {
                    navController.navigate(SoundFluxDestination.Home.route) {
                        popUpTo(SoundFluxDestination.Login.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onBackToLogin = {
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(SoundFluxDestination.ForgotPassword.route) {
            ForgotPasswordRoute(
                onBack = { navController.popBackStack() },
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(SoundFluxDestination.Home.route) {
            HomeRoute(
                state = homeState,
                playbackState = playbackState,
                onTrackSelected = { trackId ->
                    mediaViewModel.playTrack(context, trackId)
                    navController.navigate(SoundFluxDestination.Player.route) {
                        launchSingleTop = true
                    }
                },
                onAllSongsClick = {
                    navController.navigate(SoundFluxDestination.AllSongs.route) {
                        launchSingleTop = true
                    }
                },
                onOpenDrawer = {
                    coroutineScope.launch {
                        drawerState.open()
                    }
                },
                onPlayerClick = {
                    val currentId = playbackState.songId
                    if (currentId.isNotBlank()) {
                        mediaViewModel.playTrack(context, currentId, forcePlay = false)
                    }
                    navController.navigate(SoundFluxDestination.Player.route) {
                        launchSingleTop = true
                    }
                },
                onSearchClick = {
                    navController.navigate(SoundFluxDestination.Search.route) {
                        launchSingleTop = true
                    }
                },
                onPlaylistClick = { _ ->
                    navController.navigate(SoundFluxDestination.Playlist.route) {
                        launchSingleTop = true
                    }
                },
                onUploadClick = {
                    navController.navigate(SoundFluxDestination.SongUpload.route) {
                        launchSingleTop = true
                    }
                },
                onFavoritesClick = {
                    navController.navigate(SoundFluxDestination.Favorites.route) {
                        launchSingleTop = true
                    }
                },
                onProfileClick = {
                    navController.navigate(SoundFluxDestination.Profile.route) {
                        launchSingleTop = true
                    }
                },
                onVibeModeClick = {
                    navController.navigate(SoundFluxDestination.VibeMode.route) {
                        launchSingleTop = true
                    }
                },
                onEqualizerClick = {
                    navController.navigate(SoundFluxDestination.Equalizer.route) {
                        launchSingleTop = true
                    }
                },
                onAiPlaylistClick = {
                    navController.navigate(SoundFluxDestination.AiPlaylist.route) {
                        launchSingleTop = true
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(SoundFluxDestination.AllSongs.route) {
            AllSongsRoute(
                tracks = allSongsCatalog,
                playbackState = playbackState,
                onBack = { navController.popBackStack() },
                onTrackSelected = { trackId ->
                    mediaViewModel.playTrack(context, trackId)
                    navController.navigate(SoundFluxDestination.Player.route) {
                        launchSingleTop = true
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(SoundFluxDestination.Player.route) {
            PlayerRoute(
                isLiked = isCurrentTrackLiked,
                onToggleLike = {
                    mediaViewModel.toggleFavorite(playbackState.songId)
                },
                onBack = { navController.popBackStack() },
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(SoundFluxDestination.Search.route) {
            SearchRoute(
                state = searchState,
                onQueryChange = mediaViewModel::updateSearchQuery,
                onClearQuery = mediaViewModel::clearSearchQuery,
                onFilterSelected = mediaViewModel::updateSearchFilter,
                onResultSelected = { trackId, label ->
                    mediaViewModel.playTrack(context, trackId)
                    mediaViewModel.handleSearchSelection(trackId, label)
                    navController.navigate(SoundFluxDestination.Player.route) {
                        launchSingleTop = true
                    }
                },
                onOpenDrawer = {
                    coroutineScope.launch {
                        drawerState.open()
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(SoundFluxDestination.Library.route) {
            LibraryRoute(
                state = libraryState,
                onOpenDrawer = {
                    coroutineScope.launch {
                        drawerState.open()
                    }
                },
                onPlaylistClick = {
                    navController.navigate(SoundFluxDestination.Playlist.route) {
                        launchSingleTop = true
                    }
                },
                onFavoritesClick = {
                    navController.navigate(SoundFluxDestination.Favorites.route) {
                        launchSingleTop = true
                    }
                },
                onSearchClick = {
                    navController.navigate(SoundFluxDestination.Search.route) {
                        launchSingleTop = true
                    }
                },
                onTrackSelected = { trackId ->
                    mediaViewModel.playTrack(context, trackId)
                    navController.navigate(SoundFluxDestination.Player.route) {
                        launchSingleTop = true
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(SoundFluxDestination.Playlist.route) {
            PlaylistRoute(
                userId = userId,
                onOpenDrawer = {
                    coroutineScope.launch {
                        drawerState.open()
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(SoundFluxDestination.SongUpload.route) {
            SongUploadRoute(
                userId = userId,
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(SoundFluxDestination.Favorites.route) {
            FavoritesRoute(
                favorites = favoritesState,
                onOpenDrawer = {
                    coroutineScope.launch {
                        drawerState.open()
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(SoundFluxDestination.Profile.route) {
            ProfileRoute(
                userName = currentUser?.name.orEmpty(),
                userEmail = currentUser?.email.orEmpty(),
                userPhotoUrl = currentUser?.photoUrl,
                followerCount = currentUser?.followerCount,
                playlistCount = currentUser?.playlistCount,
                uploadsCount = currentUser?.uploadsCount,
                isGuest = isGuestUser && !isLoggedIn,
                onOpenDrawer = {
                    coroutineScope.launch {
                        drawerState.open()
                    }
                },
                onSignIn = {
                    navController.navigate(SoundFluxDestination.Login.route) {
                        popUpTo(SoundFluxDestination.Splash.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onLogout = {
                    coroutineScope.launch {
                        ServiceLocator.authRepository.logout()
                        navController.navigate(SoundFluxDestination.Login.route) {
                            popUpTo(SoundFluxDestination.Splash.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(SoundFluxDestination.VibeMode.route) {
            VibeModeRoute(
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(SoundFluxDestination.Equalizer.route) {
            EqualizerRoute(
                modifier = Modifier.fillMaxSize()
            )
        }
        composable(SoundFluxDestination.AiPlaylist.route) {
            AiPlaylistRoute(
                userId = userId,
                onOpenDrawer = {
                    coroutineScope.launch {
                        drawerState.open()
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
        }
    }

    val bottomNavRoutes = setOf(
        SoundFluxDestination.Home.route,
        SoundFluxDestination.Search.route,
        SoundFluxDestination.Library.route
    )
    val showBottomNav = currentRoute in bottomNavRoutes
    
    LaunchedEffect(context) {
        SharedPlayerManager.ensureDefaultTrack(context)
    }

    // Routes where mini player should NOT be shown
    val excludedMiniPlayerRoutes = setOf(
        SoundFluxDestination.Splash.route,
        SoundFluxDestination.Intro.route,
        SoundFluxDestination.Login.route,
        SoundFluxDestination.Register.route,
        SoundFluxDestination.ForgotPassword.route,
        SoundFluxDestination.Player.route
    )
    
    val miniPlayerState = if (
        currentRoute != null &&
        currentRoute !in excludedMiniPlayerRoutes &&
        playbackState.isLoaded
    ) {
        MiniPlayerState(
            title = playbackState.title,
            artist = playbackState.artist,
            painter = painterResource(id = playbackState.artworkResId),
            isPlaying = playbackState.isPlaying
        )
    } else null

    val palette = SoundFluxThemeExtras.neon
    
    Box(modifier = Modifier.fillMaxSize()) {
        if (currentRoute in drawerEligibleRoutes) {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = palette.backgroundGradient.first()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.verticalGradient(palette.backgroundGradient))
                                .verticalScroll(rememberScrollState())
                        ) {
                            // User Profile Header / Guest banner
                            if (currentUser != null) {
                                val user = currentUser!!
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            navController.navigate(SoundFluxDestination.Profile.route) {
                                                launchSingleTop = true
                                            }
                                            coroutineScope.launch {
                                                drawerState.close()
                                            }
                                        },
                                    color = palette.glassBackground.copy(alpha = 0.3f)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp, vertical = 20.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        // Profile Picture
                                        Surface(
                                            modifier = Modifier.size(64.dp),
                                            shape = CircleShape,
                                            color = palette.accentGradient.first()
                                        ) {
                                            Box(
                                                modifier = Modifier.fillMaxSize(),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Person,
                                                    contentDescription = "Profile",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(36.dp)
                                                )
                                            }
                                        }
                                        // User Info
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = user.name,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = Color.White
                                            )
                                            if (user.email.isNotEmpty()) {
                                                Text(
                                                    text = user.email,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color.White.copy(alpha = 0.7f)
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            } else {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            navController.navigate(SoundFluxDestination.Login.route) {
                                                popUpTo(SoundFluxDestination.Splash.route) { inclusive = true }
                                                launchSingleTop = true
                                            }
                                            coroutineScope.launch { drawerState.close() }
                                        }
                                        .padding(horizontal = 20.dp, vertical = 20.dp),
                                    color = palette.glassBackground.copy(alpha = 0.3f)
                                ) {
                                    Column {
                                        Text(
                                            text = "Guest mode",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White
                                        )
                                        Text(
                                            text = "Tap to sign in for playlists & sync",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                            
                            // Navigation Items
                            drawerDestinations.forEach { item ->
                                NavigationDrawerItem(
                                    icon = { 
                                        Icon(
                                            imageVector = item.icon, 
                                            contentDescription = item.title,
                                            tint = if (currentRoute == item.destination.route) 
                                                palette.accentGradient.first() 
                                            else Color.White.copy(alpha = 0.7f)
                                        ) 
                                    },
                                    label = { 
                                        Text(
                                            text = item.title,
                                            color = if (currentRoute == item.destination.route) 
                                                Color.White 
                                            else Color.White.copy(alpha = 0.9f)
                                        ) 
                                    },
                                    selected = currentRoute == item.destination.route,
                                    onClick = {
                                        navController.navigate(item.destination.route) {
                                            launchSingleTop = true
                                        }
                                        coroutineScope.launch {
                                            drawerState.close()
                                        }
                                    },
                                    colors = NavigationDrawerItemDefaults.colors(
                                        selectedContainerColor = palette.glassBackground.copy(alpha = 0.2f),
                                        selectedIconColor = palette.accentGradient.first(),
                                        selectedTextColor = Color.White,
                                        unselectedContainerColor = Color.Transparent,
                                        unselectedIconColor = Color.White.copy(alpha = 0.7f),
                                        unselectedTextColor = Color.White.copy(alpha = 0.9f)
                                    ),
                                    badge = {
                                        Text(
                                            text = item.subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.6f)
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(1f)) {
                        navGraphContent()
                    }
                    // Bottom Mini Player (shows when music is playing, except on player screen)
                    if (miniPlayerState != null) {
                        BottomMiniPlayer(
                            state = miniPlayerState,
                            onPlayerClick = {
                                val currentId = playbackState.songId
                                if (currentId.isNotBlank()) {
                                    mediaViewModel.playTrack(context, currentId, forcePlay = false)
                                }
                                navController.navigate(SoundFluxDestination.Player.route) {
                                    launchSingleTop = true
                                }
                            },
                            onPlayPause = { SharedPlayerManager.togglePlayPause() },
                            onNext = { SharedPlayerManager.playNext(context) }
                        )
                    }
                    if (showBottomNav) {
                        SoundFluxBottomNavigation(
                            currentRoute = currentRoute ?: "",
                            onItemSelected = { route ->
                                when (route) {
                                    "home" -> navController.navigate(SoundFluxDestination.Home.route) {
                                        popUpTo(SoundFluxDestination.Home.route) { inclusive = true }
                                    }
                                    "search" -> navController.navigate(SoundFluxDestination.Search.route) {
                                        launchSingleTop = true
                                    }
                                    "library" -> navController.navigate(SoundFluxDestination.Library.route) {
                                        launchSingleTop = true
                                    }
                                }
                            }
                        )
                    }
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(1f)) {
                    navGraphContent()
                }
                // Bottom Mini Player (shows when music is playing, except on player screen)
                if (miniPlayerState != null) {
                    BottomMiniPlayer(
                        state = miniPlayerState,
                        onPlayerClick = {
                            val currentId = playbackState.songId
                            if (currentId.isNotBlank()) {
                                mediaViewModel.playTrack(context, currentId, forcePlay = false)
                            }
                            navController.navigate(SoundFluxDestination.Player.route) {
                                launchSingleTop = true
                            }
                        },
                        onPlayPause = { SharedPlayerManager.togglePlayPause() },
                        onNext = { SharedPlayerManager.playNext(context) }
                    )
                }
                if (showBottomNav) {
                    SoundFluxBottomNavigation(
                        currentRoute = currentRoute ?: "",
                        onItemSelected = { route ->
                            when (route) {
                                "home" -> navController.navigate(SoundFluxDestination.Home.route) {
                                    popUpTo(SoundFluxDestination.Home.route) { inclusive = true }
                                }
                                "search" -> navController.navigate(SoundFluxDestination.Search.route) {
                                    launchSingleTop = true
                                }
                                "library" -> navController.navigate(SoundFluxDestination.Library.route) {
                                    launchSingleTop = true
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

private data class DrawerDestination(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val destination: SoundFluxDestination
)

