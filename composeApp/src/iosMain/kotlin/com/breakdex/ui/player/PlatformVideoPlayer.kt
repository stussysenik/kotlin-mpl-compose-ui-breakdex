package com.breakdex.ui.player

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
actual fun PlatformVideoPlayer(
    videoPath: String?,
    isPlaying: Boolean,
    playbackSpeed: Float,
    loopEnabled: Boolean,
    modifier: Modifier,
    onError: (String) -> Unit
) {
    // Placeholder — full UIViewRepresentable + AVPlayer integration
    // would go here with UIKitView embedding.
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Icon(
            Icons.Rounded.VideocamOff, null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
            modifier = Modifier.size(48.dp)
        )
    }
}
