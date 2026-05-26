package com.breakdex.ui.component

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.breakdex.design.BreakRadius
import com.breakdex.design.BreakSpacing
import com.breakdex.domain.state.LoadingState

@Composable
fun LoadingStateWidget(
    state: LoadingState,
    onRetry: (() -> Unit)? = null,
    onCancel: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition()
    val shimmerAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(BreakSpacing.xl.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when (state) {
            is LoadingState.Idle -> {
                Text(
                    text = "Ready",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            is LoadingState.Loading -> {
                CircularProgressIndicator(
                    progress = { state.progress },
                    modifier = Modifier.size(48.dp),
                    strokeWidth = 3.dp
                )
                Spacer(Modifier.height(BreakSpacing.md.dp))
                Text(
                    text = if (state.progress > 0f) "${(state.progress * 100).toInt()}%" else "Loading...",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    modifier = Modifier.alpha(shimmerAlpha)
                )
            }
            is LoadingState.Downloading -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    LinearProgressIndicator(
                        progress = { state.progress },
                        modifier = Modifier.fillMaxWidth(0.7f).height(6.dp),
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Spacer(Modifier.height(BreakSpacing.sm.dp))
                    Text(
                        text = "Downloading... ${(state.progress * 100).toInt()}%",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (state.totalBytes > 0) {
                        Text(
                            text = formatBytes(state.bytesDownloaded) + " / " + formatBytes(state.totalBytes),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                }
            }
            is LoadingState.Ready -> {
                Text(
                    text = "Complete",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
            }
            is LoadingState.Timeout -> {
                Text(
                    text = "Request timed out",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(BreakSpacing.md.dp))
                if (onRetry != null) {
                    TextButton(onClick = onRetry) { Text("Try Again") }
                }
            }
            is LoadingState.Error -> {
                Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(BreakSpacing.md.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(BreakSpacing.sm.dp)) {
                    if (onRetry != null) {
                        OutlinedButton(onClick = onRetry) { Text("Retry") }
                    }
                    if (onCancel != null) {
                        TextButton(onClick = onCancel) { Text("Cancel") }
                    }
                }
            }
            is LoadingState.Retrying -> {
                CircularProgressIndicator(
                    modifier = Modifier.size(36.dp),
                    strokeWidth = 2.dp
                )
                Spacer(Modifier.height(BreakSpacing.sm.dp))
                Text(
                    text = "Retrying (${state.attempt}/${state.maxAttempts})...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun formatBytes(bytes: Long): String = when {
    bytes < 1024 -> "$bytes B"
    bytes < 1024 * 1024 -> "${bytes / 1024} KB"
    else -> {
        val mb = bytes.toDouble() / (1024 * 1024)
        val intPart = mb.toLong()
        val decPart = ((mb - intPart) * 10).toLong()
        "$intPart.$decPart MB"
    }
}
