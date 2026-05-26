package com.breakdex.ui.component

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.breakdex.design.BreakRadius
import com.breakdex.design.BreakSpacing

enum class VideoSource { CAMERA, LIBRARY, FILES }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoPickerSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    onSourceSelected: (VideoSource) -> Unit
) {
    if (!visible) return

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Video", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(BreakSpacing.sm.dp)
            ) {
                VideoSourceOption(
                    icon = Icons.Default.CameraAlt,
                    title = "Camera",
                    subtitle = "Record a new video",
                    onClick = { onSourceSelected(VideoSource.CAMERA) }
                )
                VideoSourceOption(
                    icon = Icons.Default.VideoLibrary,
                    title = "Photo Library",
                    subtitle = "Choose from your library",
                    onClick = { onSourceSelected(VideoSource.LIBRARY) }
                )
                VideoSourceOption(
                    icon = Icons.Default.Folder,
                    title = "Files",
                    subtitle = "Browse from files app",
                    onClick = { onSourceSelected(VideoSource.FILES) }
                )
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun VideoSourceOption(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(BreakRadius.md.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(BreakSpacing.md.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.padding(end = BreakSpacing.sm.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
