package com.breakdex.ui.player

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Platform video player interface.
 *
 * Compose doesn't have a built-in cross-platform video player.
 * We use expect/actual to embed the native player (AVPlayer on iOS,
 * ExoPlayer/Media3 on Android) inside a Compose `Box`.
 *
 * The controls (play/pause, seek, speed) are Compose overlays.
 */
@Composable
expect fun PlatformVideoPlayer(
    videoPath: String?,
    isPlaying: Boolean,
    playbackSpeed: Float,
    loopEnabled: Boolean,
    modifier: Modifier,
    onError: (String) -> Unit
)
