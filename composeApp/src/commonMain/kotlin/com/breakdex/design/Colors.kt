package com.breakdex.design

import androidx.compose.ui.graphics.Color

/**
 * iA Writer-inspired color system.
 *
 * Base: warm monochrome. Color is surgical — used only on interactive
 * states, semantic indicators, and the accent pulse. Everything else
 * stays in the gray scale to let typography and spacing do the work.
 *
 * 60/30/10 rule: 60% surface, 30% fill, 10% accent.
 */
object BreakColors {
    // Light — warm paper tones (not cold gray)
    val lightBg = Color(0xFFF8F7F4)
    val lightCard = Color(0xFFFFFFFF)
    val lightFill = Color(0xFFF1EFEB)
    val lightText = Color(0xFF1A1A1A)
    val lightSecondary = Color(0xFF8C8C8C)
    val lightSeparator = Color(0xFFE8E6E1)

    // Dark — ink tones
    val darkBg = Color(0xFF0D0D0D)
    val darkCard = Color(0xFF171717)
    val darkFill = Color(0xFF1F1F1F)
    val darkText = Color(0xFFF0F0F0)
    val darkSecondary = Color(0xFF999999)
    val darkSeparator = Color(0xFF2A2A2A)

    // Accent — a single electric blue used surgically
    val accent = Color(0xFF1F5EFF)

    // Learning states — tiny color hits
    val stateNew = Color(0xFFE06D7A)
    val stateLearning = Color(0xFF4B8BFF)
    val stateMastery = Color(0xFF2D9F78)

    // Review actions — gradient of urgency
    val actionAgain = Color(0xFFC9443A)
    val actionHard = Color(0xFFC4841D)
    val actionGood = Color(0xFF2D824D)
    val actionEasy = Color(0xFF1A9E9A)

    // Semantic — only when meaning is necessary
    val error = Color(0xFFC9443A)
    val success = Color(0xFF2D824D)
}

object BreakRadius {
    const val sm = 6.0
    const val md = 10.0
    const val lg = 16.0
    const val xl = 24.0
}

object BreakSpacing {
    const val xxs = 4.0
    const val xs = 8.0
    const val sm = 12.0
    const val md = 16.0
    const val lg = 24.0
    const val xl = 32.0
    const val xxl = 48.0
    const val screen = 20.0
}
