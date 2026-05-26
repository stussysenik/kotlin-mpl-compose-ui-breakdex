package com.breakdex.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.breakdex.design.BreakColors
import com.breakdex.design.BreakRadius
import kotlinx.coroutines.delay

@Composable
fun CelebrationOverlay(
    visible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showOverlay by remember { mutableStateOf(false) }

    LaunchedEffect(visible) {
        if (visible) {
            showOverlay = true
            delay(2200L)
            showOverlay = false
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = showOverlay,
        enter = fadeIn(animationSpec = tween(300)),
        exit = fadeOut(animationSpec = tween(400))
    ) {
        Box(
            modifier = modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            CheckmarkView()
        }
    }
}

@Composable
private fun CheckmarkView() {
    val scale = remember { Animatable(0.3f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        alpha.animateTo(1f, tween(200))
        scale.animateTo(1.2f, spring(dampingRatio = 0.5f, stiffness = 300f))
        scale.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = 250f))
    }

    Box(
        modifier = Modifier
            .size(120.dp)
            .scale(scale.value)
            .alpha(alpha.value)
            .background(
                color = BreakColors.success.copy(alpha = 0.9f),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(BreakRadius.xl.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Check,
            contentDescription = "Success",
            modifier = Modifier.size(64.dp),
            tint = Color.White
        )
    }
}
