package com.breakdex.design

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Breakdex design tokens — the single source of truth for all visual decisions.
 *
 * iA Writer philosophy applied to UI:
 * - Typography is the primary design element
 * - Color is surgical, not decorative
 * - Surfaces have subtle layered depth (never flat)
 * - Whitespace is generous — let content breathe
 */

private val LightColorScheme = lightColorScheme(
    primary = BreakColors.accent,
    onPrimary = Color.White,
    primaryContainer = BreakColors.accent.copy(alpha = 0.10f),
    secondary = BreakColors.lightSecondary,
    onSecondary = BreakColors.lightText,
    background = BreakColors.lightBg,
    onBackground = BreakColors.lightText,
    surface = BreakColors.lightCard,
    onSurface = BreakColors.lightText,
    surfaceVariant = BreakColors.lightFill,
    onSurfaceVariant = BreakColors.lightSecondary,
    outline = BreakColors.lightSeparator,
    error = BreakColors.error,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = BreakColors.accent,
    onPrimary = Color.White,
    primaryContainer = BreakColors.accent.copy(alpha = 0.15f),
    secondary = BreakColors.darkSecondary,
    onSecondary = BreakColors.darkText,
    background = BreakColors.darkBg,
    onBackground = BreakColors.darkText,
    surface = BreakColors.darkCard,
    onSurface = BreakColors.darkText,
    surfaceVariant = BreakColors.darkFill,
    onSurfaceVariant = BreakColors.darkSecondary,
    outline = BreakColors.darkSeparator,
    error = BreakColors.error,
    onError = Color.White
)

object BreakShapes {
    val small = androidx.compose.foundation.shape.RoundedCornerShape(BreakRadius.sm.dp)
    val medium = androidx.compose.foundation.shape.RoundedCornerShape(BreakRadius.md.dp)
    val large = androidx.compose.foundation.shape.RoundedCornerShape(BreakRadius.lg.dp)
}

@Composable
fun BreakdexTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val type = typography(
        textColor = colorScheme.onBackground,
        secondaryColor = colorScheme.onSurfaceVariant
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = type,
        shapes = MaterialTheme.shapes.copy(
            extraSmall = BreakShapes.small,
            small = BreakShapes.small,
            medium = BreakShapes.medium,
            large = BreakShapes.large,
        ),
        content = content
    )
}

/** CVA-style variant enum for buttons — guarantees 1:1 design takeover. */
enum class ButtonVariant { PRIMARY, SECONDARY, GHOST, DESTRUCTIVE }

/** CVA-style variant for cards/surfaces. */
enum class SurfaceVariant { BASE, MUTED, EMPHASIS }

/** CVA-style variant for state pills. */
enum class StatePillVariant { NEW, LEARNING, MASTERY }

@Composable
fun buttonColors(variant: ButtonVariant): ButtonColors = when (variant) {
    ButtonVariant.PRIMARY -> ButtonDefaults.filledTonalButtonColors(
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
    )
    ButtonVariant.SECONDARY -> ButtonDefaults.outlinedButtonColors(
        contentColor = MaterialTheme.colorScheme.onSurface
    )
    ButtonVariant.GHOST -> ButtonDefaults.textButtonColors(
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
    )
    ButtonVariant.DESTRUCTIVE -> ButtonDefaults.filledTonalButtonColors(
        containerColor = MaterialTheme.colorScheme.error,
        contentColor = MaterialTheme.colorScheme.onError
    )
}

@Composable
fun surfaceColors(variant: SurfaceVariant): Color = when (variant) {
    SurfaceVariant.BASE -> MaterialTheme.colorScheme.surface
    SurfaceVariant.MUTED -> MaterialTheme.colorScheme.surfaceVariant
    SurfaceVariant.EMPHASIS -> MaterialTheme.colorScheme.primaryContainer
}

@Composable
fun statePillColor(variant: StatePillVariant): Color = when (variant) {
    StatePillVariant.NEW -> BreakColors.stateNew
    StatePillVariant.LEARNING -> BreakColors.stateLearning
    StatePillVariant.MASTERY -> BreakColors.stateMastery
}

@Composable
fun ratingColor(rating: com.breakdex.domain.model.ReviewRating): Color = when (rating) {
    com.breakdex.domain.model.ReviewRating.AGAIN -> BreakColors.actionAgain
    com.breakdex.domain.model.ReviewRating.HARD -> BreakColors.actionHard
    com.breakdex.domain.model.ReviewRating.GOOD -> BreakColors.actionGood
    com.breakdex.domain.model.ReviewRating.EASY -> BreakColors.actionEasy
}

object BreakContentPadding {
    val screen = PaddingValues(horizontal = BreakSpacing.screen.dp)
    val card = PaddingValues(BreakSpacing.md.dp)
    val tight = PaddingValues(BreakSpacing.sm.dp)
}
