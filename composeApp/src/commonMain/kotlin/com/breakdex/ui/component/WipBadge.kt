package com.breakdex.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.breakdex.design.BreakRadius

private val WipYellow = Color(0xFFE8B830)

@Composable
fun WipBadge(modifier: Modifier = Modifier) {
    Text(
        text = "WIP",
        modifier = modifier
            .clip(RoundedCornerShape(BreakRadius.sm.dp))
            .background(WipYellow.copy(alpha = 0.2f))
            .padding(horizontal = 8.dp, vertical = 2.dp),
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            color = WipYellow
        )
    )
}
