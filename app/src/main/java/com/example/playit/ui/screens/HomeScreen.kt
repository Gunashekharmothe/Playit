package com.example.playit.ui.screens

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.util.Log
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.playit.R
import com.example.playit.data.model.Song
import com.example.playit.ui.navigation.Destinations
import com.example.playit.viewmodel.HomeScreenViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeScreen(
    navController: NavController,
    onSongClick: (Song) -> Unit,
    viewModel: HomeScreenViewModel = hiltViewModel()
) {
    val isLoading by viewModel.isLoading.collectAsState()
    val isNewUser by viewModel.isNewUser.collectAsState()
    val localSongs by viewModel.localSongs.collectAsState()
    val context = LocalContext.current
    var downloadingIds by remember { mutableStateOf(setOf<Long>()) }
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var showFavoritesOnly by remember { mutableStateOf(false) }

    // Filter songs based on search query and favorites toggle
    val filteredLocalSongs by remember(localSongs, searchQuery, showFavoritesOnly) {
        derivedStateOf {
            localSongs.filter { song ->
                val matchesSearch = song.title.contains(searchQuery, ignoreCase = true) ||
                        song.artist.contains(searchQuery, ignoreCase = true)
                val matchesFavorites = !showFavoritesOnly || song.isFavorite
                matchesSearch && matchesFavorites
            }
        }
    }

    // Download receiver implementation remains the same...
//    val downloadReceiver = remember {
//        object : BroadcastReceiver() {
//            override fun onReceive(context: Context?, intent: Intent?) {
//                if (intent?.action == DownloadManager.ACTION_DOWNLOAD_COMPLETE) {
//                    val downloadId = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1)
//                    if (downloadId == -1L) return
//
//                    downloadingIds = downloadingIds - downloadId
//
//                    val downloadManager = context?.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
//                        ?: return
//
//                    val query = DownloadManager.Query().setFilterById(downloadId)
//                    val cursor = downloadManager.query(query)
//
//                    try {
//                        if (cursor.moveToFirst()) {
//                            val statusIndex = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
//                            val reasonIndex = cursor.getColumnIndex(DownloadManager.COLUMN_REASON)
//
//                            when (cursor.getInt(statusIndex)) {
//                                DownloadManager.STATUS_SUCCESSFUL -> {
//                                    Toast.makeText(context, "Download completed successfully!", Toast.LENGTH_SHORT).show()
//                                }
//                                DownloadManager.STATUS_FAILED -> {
//                                    val reason = if (reasonIndex != -1) cursor.getInt(reasonIndex) else 0
//                                    val errorMessage = when (reason) {
//                                        DownloadManager.ERROR_CANNOT_RESUME -> "Cannot resume download"
//                                        DownloadManager.ERROR_DEVICE_NOT_FOUND -> "Storage device not found"
//                                        DownloadManager.ERROR_FILE_ERROR -> "File error"
//                                        DownloadManager.ERROR_HTTP_DATA_ERROR -> "Network error"
//                                        DownloadManager.ERROR_INSUFFICIENT_SPACE -> "Insufficient storage space"
//                                        DownloadManager.ERROR_TOO_MANY_REDIRECTS -> "Too many redirects"
//                                        DownloadManager.ERROR_UNHANDLED_HTTP_CODE -> "Unhandled HTTP code"
//                                        DownloadManager.ERROR_UNKNOWN -> "Unknown error"
//                                        else -> "Download failed"
//                                    }
//                                    Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
//                                }
//                            }
//                        }
//                    } finally {
//                        cursor.close()
//                    }
//                }
//            }
//        }
//    }
//
//    // Register download receiver
//    DisposableEffect(Unit) {
//        val filter = IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE)
//        context.registerReceiver(downloadReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
//        onDispose {
//            try {
//                context.unregisterReceiver(downloadReceiver)
//            } catch (e: Exception) {
//                Log.e("HomeScreen", "Error unregistering receiver", e)
//            }
//        }
//    }

    // Check storage permission function remains the same...
    fun checkStoragePermission(onGranted: () -> Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            onGranted()
        } else {
            if (ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.WRITE_EXTERNAL_STORAGE
                ) == PackageManager.PERMISSION_GRANTED) {
                onGranted()
            } else {
                Toast.makeText(
                    context,
                    "Storage permission required to download songs",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // Download handler function remains the same...
//    val handleDownload = { song: Song ->
//        checkStoragePermission {
//            try {
//                val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
//                val uri = Uri.parse(song.url)
//                val filename = "${song.title}_${song.artist}.mp3".replace(Regex("[^a-zA-Z0-9._-]"), "_")
//
//                val request = DownloadManager.Request(uri).apply {
//                    setTitle("Downloading ${song.title}")
//                    setDescription("Downloading song by ${song.artist}")
//                    setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
//                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
//                        setDestinationInExternalPublicDir(Environment.DIRECTORY_MUSIC, filename)
//                    } else {
//                        val path = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC)
//                        setDestinationUri(Uri.withAppendedPath(Uri.fromFile(path), filename))
//                    }
//                }
//
//                val downloadId = downloadManager.enqueue(request)
//                downloadingIds = downloadingIds + downloadId
//
//                Toast.makeText(context, "Starting download: ${song.title}", Toast.LENGTH_SHORT).show()
//
//                scope.launch(Dispatchers.IO) {
//                    var downloading = true
//                    var lastProgressUpdate = 0
//
//                    while (downloading) {
//                        val query = DownloadManager.Query().setFilterById(downloadId)
//                        val cursor = downloadManager.query(query)
//
//                        try {
//                            if (cursor.moveToFirst()) {
//                                val bytesDownloaded = cursor.getLong(
//                                    cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
//                                )
//                                val bytesTotal = cursor.getLong(
//                                    cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
//                                )
//
//                                when (cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))) {
//                                    DownloadManager.STATUS_FAILED -> {
//                                        downloading = false
//                                    }
//                                    DownloadManager.STATUS_SUCCESSFUL -> {
//                                        downloading = false
//                                    }
//                                    DownloadManager.STATUS_RUNNING -> {
//                                        if (bytesTotal > 0) {
//                                            val progress = (bytesDownloaded * 100L / bytesTotal).toInt()
//                                            if (progress >= lastProgressUpdate + 20) {
//                                                withContext(Dispatchers.Main) {
//                                                    Toast.makeText(
//                                                        context,
//                                                        "Downloading ${song.title}: $progress%",
//                                                        Toast.LENGTH_SHORT
//                                                    ).show()
//                                                }
//                                                lastProgressUpdate = progress
//                                            }
//                                        }
//                                    }
//                                }
//                            } else {
//                                downloading = false
//                            }
//                        } finally {
//                            cursor.close()
//                        }
//                        delay(1000)
//                    }
//                }
//            } catch (e: Exception) {
//                Log.e("HomeScreen", "Download error", e)
//                Toast.makeText(context, "Error starting download: ${e.message}", Toast.LENGTH_LONG).show()
//            }
//        }
//    }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            isNewUser -> {
                NewUserScreen(navController)
            }
            localSongs.isEmpty() -> {
                Text(
                    text = "No songs available",
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            else -> {
                Column {
                    // Top Bar with PlayIt title and Profile icon
                    com.example.playit.ui.components.PlayItTopBar(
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
                        com.example.playit.ui.components.SearchBarPill(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.weight(1f),
                            placeholder = "Search songs..."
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
                                imageVector = if (showFavoritesOnly)
                                    Icons.Filled.Favorite
                                else
                                    Icons.Outlined.FavoriteBorder,
                                contentDescription = "Favorites",
                                tint = if (showFavoritesOnly)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        if (filteredLocalSongs.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (showFavoritesOnly)
                                            "No favorite local songs found"
                                        else
                                            "No local songs match your search",
                                        style = MaterialTheme.typography.bodyLarge,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        } else {
                            items(filteredLocalSongs.size) { index ->
                                val song = filteredLocalSongs[index]
                                MusicItem(
                                    song = song,
                                    onSongClick = { onSongClick(song) },
                                    onToggleFavorite = { viewModel.toggleFavorite(song) },
                                    showDownload = false
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MusicItem(
    song: Song,
    onSongClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    showDownload: Boolean,
    onDownload: (() -> Unit)? = null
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
            .clickable(onClick = onSongClick),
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
                model = song.artwork ?: R.drawable.default_album_art,
                contentDescription = "Album Art",
                placeholder = painterResource(id = R.drawable.default_album_art),
                error = painterResource(id = R.drawable.default_album_art),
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
                    text = song.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = song.artist,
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
                        color = if (song.isFavorite) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        else MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
                        shape = CircleShape
                    )
            ) {
                Icon(
                    imageVector = if (song.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Toggle Favorite",
                    tint = if (song.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }

            if (showDownload && onDownload != null) {
                IconButton(onClick = onDownload) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = "Download Song",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}



@Composable
private fun NewUserScreen(navController: NavController) {
    val isLightMode = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val colorScheme = MaterialTheme.colorScheme
    
    // Theme-aware gradient colors
    val gradientColors = if (isLightMode) {
        listOf(
            colorScheme.background,
            colorScheme.surfaceVariant,
            colorScheme.surface
        )
    } else {
        listOf(
            colorScheme.background,
            colorScheme.surface.copy(alpha = 0.8f),
            colorScheme.surfaceVariant.copy(alpha = 0.6f)
        )
    }
    
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = gradientColors
                    )
                )
        ) {
            Spacer(modifier = Modifier.height(20.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(300.dp)
                    .align(Alignment.Center),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colorScheme.surface
                ),
                elevation = CardDefaults.elevatedCardElevation(
                    defaultElevation = if (isLightMode) 4.dp else 8.dp
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceEvenly,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val logoColor = if (isLightMode) colorScheme.primary else colorScheme.onSurface
                    Image(
                        painter = painterResource(id = R.drawable.songs),
                        contentDescription = "Welcome Logo",
                        modifier = Modifier.size(120.dp),
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(logoColor)
                    )

                    Text(
                        text = "Welcome to PlayIt!",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Your ultimate music companion.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Button(
                        onClick = { navController.navigate(Destinations.PROFILE) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorScheme.primary,
                            contentColor = colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(0.8f)
                    ) {
                        Text(
                            text = "Get Started",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }
    }
}


