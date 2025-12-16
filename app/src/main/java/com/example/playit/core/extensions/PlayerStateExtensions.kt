package com.example.playit.core.extensions

import androidx.media3.common.Player
import com.example.playit.media.PlayerState

/**
 * Extension function to convert Player playback state to PlayerState
 */
fun Int.toPlayerState(isPlaying: Boolean): PlayerState = when (this) {
    Player.STATE_IDLE -> PlayerState.Stopped
    Player.STATE_ENDED -> PlayerState.Stopped
    Player.STATE_BUFFERING -> PlayerState.Loading
    else -> if (isPlaying) PlayerState.Playing else PlayerState.Paused
}

