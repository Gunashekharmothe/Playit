package com.example.playit.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.blur
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.playit.R
import com.example.playit.utils.TimeUtils
import com.example.playit.viewmodel.MediaPlayerViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.filled.Close
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.playit.features.equalizer.EqualizerViewModel
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.rememberCoroutineScope
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    viewModel: MediaPlayerViewModel,
    onNavigateUp: () -> Unit,
    equalizerViewModel: EqualizerViewModel = hiltViewModel(),
    navController: androidx.navigation.NavController? = null
) {
    val currentSong by viewModel.currentSong.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val currentPosition by viewModel.currentPosition.collectAsState()
    val duration by viewModel.duration.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isShuffleEnabled by viewModel.isShuffleEnabled.collectAsState(initial = false)
    val isRepeatEnabled by viewModel.isRepeatEnabled.collectAsState(initial = false)

    var sliderPosition by remember { mutableFloatStateOf(0f) }
    var isSliding by remember { mutableStateOf(false) }
    var displayTime by remember { mutableLongStateOf(0L) }
    var showEqualizerSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetScope = rememberCoroutineScope()

    // Update display time and slider position
    LaunchedEffect(currentPosition, isSliding, isPlaying) {
        if (!isSliding) {
            displayTime = currentPosition
            sliderPosition = currentPosition.toFloat()
        }
        
        while (isPlaying && !isSliding) {
            displayTime = viewModel.getCurrentPosition()
            sliderPosition = displayTime.toFloat()
            delay(1000) // Update every second
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Blurred artwork background with scrim
        val isLightMode = MaterialTheme.colorScheme.background.luminance() > 0.5f
        val logoColor = if (isLightMode) Color.Black else Color.White
        val bgPainter = if (currentSong?.artwork.isNullOrBlank()) {
            painterResource(id = R.drawable.songs)
        } else {
            rememberAsyncImagePainter(currentSong?.artwork)
        }
        Image(
            painter = bgPainter,
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .blur(40.dp),
            contentScale = ContentScale.Crop,
            alpha = if (currentSong == null) 0.35f else 0.6f,
            colorFilter = if (currentSong?.artwork.isNullOrBlank()) {
                ColorFilter.tint(logoColor.copy(alpha = if (currentSong == null) 0.35f else 0.6f))
            } else {
                null
            }
        )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                    Brush.verticalGradient(
                    colors = listOf(
                            MaterialTheme.colorScheme.background.copy(alpha = 0.8f),
                            MaterialTheme.colorScheme.background.copy(alpha = 0.9f)
                        )
                    )
                )
            )

        Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar with PlayIt title
            com.example.playit.ui.components.PlayItTopBar(
                navController = navController,
                showProfileIcon = true
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                // Artwork Card (with placeholder when idle)
                val cardPainter = if (currentSong?.artwork.isNullOrBlank()) {
                    painterResource(id = R.drawable.songs)
                } else {
                    rememberAsyncImagePainter(currentSong?.artwork)
                }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(4.dp)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = cardPainter,
                            contentDescription = "Album artwork",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                            colorFilter = if (currentSong?.artwork.isNullOrBlank()) {
                                ColorFilter.tint(logoColor)
                            } else {
                                null
                            }
                        )
                        if (currentSong == null) {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.68f), RoundedCornerShape(16.dp))
                                    .padding(horizontal = 24.dp, vertical = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.songs),
                                    contentDescription = null,
                                    modifier = Modifier.size(64.dp),
                                    contentScale = ContentScale.Fit,
                                    colorFilter = ColorFilter.tint(logoColor)
                                )
                                Text(
                                    text = "Nothing playing yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Choose a song to start listening",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Song Details
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val titleText = currentSong?.title ?: "Nothing playing yet"
                    val subtitleText = currentSong?.artist ?: "Select a song to begin"
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.headlineSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Playback Controls
                Column(
                        modifier = Modifier
                            .fillMaxWidth()
                        .weight(1f, fill = false)
                    ) {
                    // Custom Slider
                    // Custom pill slider with halo and buffered progress
                    com.example.playit.ui.components.PlayItSliderPro(
                            value = sliderPosition,
                            onValueChange = { newPosition ->
                                isSliding = true
                                sliderPosition = newPosition
                            },
                            onValueChangeFinished = {
                                isSliding = false
                            if (duration > 0) {
                                viewModel.seekTo(sliderPosition.toLong())
                            }
                            },
                            valueRange = 0f..duration.toFloat().coerceAtLeast(1f),
                        bufferedFraction = null,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = duration > 0,
                        trackHeight = 6.dp
                        )

                    // Time indicators
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = TimeUtils.formatTime(if (isSliding) sliderPosition.toLong() else displayTime),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = TimeUtils.formatTime(duration),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Playback Controls Section
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Shuffle, Repeat, and Equalizer Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Equalizer Button
                            IconButton(
                                onClick = { showEqualizerSheet = true },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.GraphicEq,
                                    contentDescription = "Open Equalizer",
                                    tint = if (showEqualizerSheet)
                                        MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }

                            // Shuffle Button
                            IconButton(
                                onClick = { viewModel.toggleShuffle() },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = if (isShuffleEnabled) 
                                        Icons.Filled.Shuffle else Icons.Outlined.Shuffle,
                                    contentDescription = "Toggle Shuffle",
                                    tint = if (isShuffleEnabled) 
                                        MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }

                            // Repeat Button
                            IconButton(
                                onClick = { viewModel.toggleRepeatOne() },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = if (isRepeatEnabled) 
                                        Icons.Filled.RepeatOne else Icons.Outlined.Repeat,
                                    contentDescription = "Toggle Repeat",
                                    tint = if (isRepeatEnabled) 
                                        MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(26.dp))

                        // Main Playback Controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Previous Button
                            IconButton(
                                onClick = { viewModel.skipToPrevious() },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_skip_previous),
                                    contentDescription = "Previous",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(32.dp)
                                )
                            }

                            // Play/Pause Button
                            FloatingActionButton(
                                    onClick = { viewModel.togglePlayPause() },
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                                ) {
                                    Icon(
                                        painter = painterResource(
                                        if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play
                                        ),
                                        contentDescription = if (isPlaying) "Pause" else "Play",
                                        modifier = Modifier.size(32.dp)
                                    )
                            }

                            // Next Button
                            IconButton(
                                onClick = { viewModel.skipToNext() },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_skip_next),
                                    contentDescription = "Next",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
            }
        }

        if (showEqualizerSheet) {
            ModalBottomSheet(
                onDismissRequest = { showEqualizerSheet = false },
                sheetState = sheetState,
                containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(8.dp)
            ) {
                EqualizerSheet(
                    viewModel = equalizerViewModel,
                    onClose = {
                        sheetScope.launch {
                            sheetState.hide()
                        }.invokeOnCompletion {
                            showEqualizerSheet = false
                        }
                    }
                )
            }
        }

        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier
                    .size(64.dp)
                    .align(Alignment.Center),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun EqualizerSheet(
    viewModel: EqualizerViewModel,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val enabled by viewModel.enabled.collectAsState()
    val presets = remember { viewModel.presets() }
    val bandCount = remember { viewModel.bandCount() }
    val (minLevel, maxLevel) = remember { viewModel.bandLevelRange() }

        Column(
        modifier = modifier
                .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Equalizer",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Close equalizer",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Enabled",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )
            Switch(
                checked = enabled,
                onCheckedChange = viewModel::setEnabled,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                    uncheckedThumbColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp),
                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        }

        if (presets.isNotEmpty() && enabled) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Presets",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    presets.forEachIndexed { index, name ->
                        FilterChip(
                            selected = false,
                            onClick = { viewModel.applyPresetIndex(index) },
                            label = {
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Medium
                                )
                            },
                            shape = RoundedCornerShape(24.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                labelColor = MaterialTheme.colorScheme.onSurface,
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
            }
        }

        if (enabled && bandCount > 0) {
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                Text(
                    text = "Frequency bands",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
                val displayBands = minOf(bandCount, 6)
                        repeat(displayBands) { band ->
                    val currentLevel = viewModel.getBandLevel(band)
                    val normalizedValue = remember(currentLevel, minLevel, maxLevel) {
                        if (maxLevel != minLevel) {
                            ((currentLevel - minLevel).toFloat() / (maxLevel - minLevel).toFloat()).coerceIn(0f, 1f)
                        } else {
                            0.5f
                        }
                    }
                    var sliderState by remember(band) { mutableFloatStateOf(normalizedValue) }
                    
                    LaunchedEffect(currentLevel) {
                        sliderState = normalizedValue
                    }
                    
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                                ) {
                            Text(
                                text = "Band ${band + 1}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (currentLevel > 0) "+$currentLevel dB" else "$currentLevel dB",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Medium
                            )
                                }
                        com.example.playit.ui.components.PlayItSliderPro(
                            value = sliderState,
                                    onValueChange = { value ->
                                sliderState = value
                                val level = (minLevel + (maxLevel - minLevel) * value).toInt()
                                        viewModel.setBandLevel(band, level)
                                    },
                                    valueRange = 0f..1f,
                            bufferedFraction = null,
                            trackHeight = 6.dp,
                            showCenterTick = true,
                            activeColor = MaterialTheme.colorScheme.primary,
                            inactiveColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            thumbColor = MaterialTheme.colorScheme.primary
                                )
                        }
                    }
                }

            Divider(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                thickness = 1.dp,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                Text(
                    text = "Audio effects",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Bass boost",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                        val bassStrength = viewModel.getBassBoostStrength()
                        val bassValue = remember(bassStrength) { (bassStrength / 1000f).coerceIn(0f, 1f) }
                        var bassState by remember { mutableFloatStateOf(bassValue) }
                        
                        LaunchedEffect(bassStrength) {
                            bassState = bassValue
                        }
                        
                        com.example.playit.ui.components.PlayItSliderPro(
                            value = bassState,
                                onValueChange = { value ->
                                bassState = value
                                    viewModel.setBassBoost((value * 1000).toInt())
                                },
                                valueRange = 0f..1f,
                            bufferedFraction = null,
                            trackHeight = 6.dp,
                            activeColor = MaterialTheme.colorScheme.secondary,
                            inactiveColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            thumbColor = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Virtualizer",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                        val virtStrength = viewModel.getVirtualizerStrength()
                        val virtValue = remember(virtStrength) { (virtStrength / 1000f).coerceIn(0f, 1f) }
                        var virtState by remember { mutableFloatStateOf(virtValue) }
                        
                        LaunchedEffect(virtStrength) {
                            virtState = virtValue
                        }
                        
                        com.example.playit.ui.components.PlayItSliderPro(
                            value = virtState,
                                onValueChange = { value ->
                                virtState = value
                                    viewModel.setVirtualizer((value * 1000).toInt())
                                },
                                valueRange = 0f..1f,
                            bufferedFraction = null,
                            trackHeight = 6.dp,
                            activeColor = MaterialTheme.colorScheme.tertiary,
                            inactiveColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            thumbColor = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }
            } else if (!enabled) {
                Text(
                    text = "Enable the equalizer to adjust audio",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium
                )
            } else {
                Text(
                    text = "Equalizer not available on this device",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium
                )
            }
    }
}
    