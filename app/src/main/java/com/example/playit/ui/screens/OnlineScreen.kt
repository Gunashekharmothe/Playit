package com.example.playit.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.luminance
import androidx.compose.material3.*
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.compose.ui.res.painterResource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import coil.compose.AsyncImage
import com.example.playit.R
import com.example.playit.data.model.Song
import com.example.playit.domain.model.Track
import com.example.playit.viewmodel.OnlineViewModel
import com.example.playit.ui.components.PlayItTopBar
import com.example.playit.ui.components.SearchBarPill

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnlineScreen(
    viewModel: OnlineViewModel = hiltViewModel(),
    navController: NavController? = null,
    onPlayTracks: (List<Song>, Int) -> Unit = { _, _ -> }
) {
    val tracks by viewModel.tracks.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val loadingMore by viewModel.loadingMore.collectAsState()
    val error by viewModel.error.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var showFavoritesOnly by remember { mutableStateOf(false) }
    var favoriteTracks by remember { mutableStateOf(setOf<String>()) }

    LaunchedEffect(Unit) { viewModel.refresh() }

    val listState = rememberLazyListState()

    // Filter tracks based on search and favorites
    val filteredTracks = remember(tracks, searchQuery, showFavoritesOnly, favoriteTracks) {
        tracks.filter { track ->
            val matchesSearch = track.title.contains(searchQuery, ignoreCase = true) ||
                    track.artist.contains(searchQuery, ignoreCase = true)
            val matchesFavorites = !showFavoritesOnly || favoriteTracks.contains(track.id)
            matchesSearch && matchesFavorites
        }
    }

    val songsForPlayback = remember(filteredTracks, favoriteTracks) {
        filteredTracks.map { track ->
            Song(
                id = track.id,
                title = track.title,
                artist = track.artist,
                artwork = track.coverUrl,
                url = track.streamUrl.orEmpty(),
                isFavorite = favoriteTracks.contains(track.id),
                isLocal = false
            )
        }
    }
    val playableSongs = remember(songsForPlayback) {
        songsForPlayback.filter { song -> song.url.isNotBlank() }
    }
    val playableIndexMap = remember(playableSongs) {
        playableSongs.mapIndexed { index, song -> song.id to index }.toMap()
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            // Top Bar with PlayIt title and Profile icon
            PlayItTopBar(
                navController = navController,
                showProfileIcon = true
            )

            // Search and Filter Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SearchBarPill(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.weight(1f),
                    placeholder = "Search tracks..."
                )
                IconButton(
                    onClick = { showFavoritesOnly = !showFavoritesOnly },
                    modifier = Modifier
                        .background(
                            color = if (showFavoritesOnly)
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                            else MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp),
                            shape = CircleShape
                        )
                ) {
                    Icon(
                        imageVector = if (showFavoritesOnly) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Favorites",
                        tint = if (showFavoritesOnly) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (tracks.isEmpty() && loading) {
                Box(modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)) {
                    CircularProgressIndicator(modifier = Modifier.padding(24.dp).align(Alignment.Center))
                }
            } else if (tracks.isEmpty()) {
                Box(modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)) {
                    Column(
                        modifier = Modifier.padding(24.dp).align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = error ?: "No tracks found.",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { viewModel.refresh() }) { Text("Retry") }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    state = listState
                ) {
                    if (filteredTracks.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (showFavoritesOnly)
                                        "No favorite tracks found"
                                    else
                                        "No tracks match your search",
                                    style = MaterialTheme.typography.bodyLarge,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        itemsIndexed(filteredTracks) { index, track ->
                            val song = songsForPlayback.getOrNull(index)
                            TrackRow(
                                track = track,
                                isFavorite = favoriteTracks.contains(track.id),
                                onClick = {
                                    song?.let {
                                        playableIndexMap[it.id]?.let { startIndex ->
                                            onPlayTracks(playableSongs, startIndex)
                                        }
                                    }
                                },
                                onToggleFavorite = {
                                    favoriteTracks = if (favoriteTracks.contains(track.id)) {
                                        favoriteTracks - track.id
                                    } else {
                                        favoriteTracks + track.id
                                    }
                                }
                            )
                        }
                        item {
                            if (loadingMore) {
                                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.Center) {
                                    CircularProgressIndicator()
                                }
                            }
                        }
                    }
                }
            }

            val shouldLoadMore by remember {
                derivedStateOf {
                    if (filteredTracks.isEmpty()) return@derivedStateOf false
                    val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                    lastVisible >= filteredTracks.lastIndex - 5
                }
            }
            LaunchedEffect(shouldLoadMore, loadingMore, filteredTracks.size) {
                if (shouldLoadMore && !loadingMore && filteredTracks.isNotEmpty() && !showFavoritesOnly) {
                    viewModel.loadMore()
                }
            }
        }
    }
}

@Composable
private fun TrackRow(
    track: Track,
    isFavorite: Boolean = false,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit = {}
) {
    val isLightMode = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val cardColor = if (isLightMode) {
        MaterialTheme.colorScheme.surface
    } else {
        MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
    }
    
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isLightMode) 1.dp else 3.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = track.coverUrl,
                contentDescription = "Album Art",
                placeholder = painterResource(id = R.drawable.default_album_art),
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = track.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        color = if (isFavorite) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                        else MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
                        shape = CircleShape
                    )
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Toggle Favorite",
                    tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}


