package com.example.playit.core.extensions

import androidx.media3.common.MediaItem
import com.example.playit.data.model.Song

/**
 * Extension function to convert MediaItem to Song
 */
fun MediaItem.toSong(): Song? {
    return try {
        Song(
            id = mediaId,
            title = mediaMetadata.title?.toString() ?: "",
            artist = mediaMetadata.artist?.toString() ?: "",
            url = localConfiguration?.uri.toString(),
            artwork = mediaMetadata.artworkUri?.toString()
        )
    } catch (e: Exception) {
        null
    }
}

