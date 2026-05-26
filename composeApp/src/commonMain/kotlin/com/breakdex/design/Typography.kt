package com.breakdex.design

import androidx.compose.material3.Typography
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * iA Writer typography: weight contrast over size contrast.
 *
 * Body is 16sp — no tiny text. Hierarchy comes from weight
 * (Bold → Medium → Regular) and spacing, not size jumps.
 * This is editorial-grade readability.
 */
object BreakType {
    val displayLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.5).sp
    )
    val headline = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.3).sp
    )
    val title = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.2).sp
    )
    val body = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    )
    val bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    )
    val caption = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp
    )
    val label = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
}

fun typography(
    textColor: Color,
    secondaryColor: Color
) = Typography(
    displayLarge = BreakType.displayLarge.copy(color = textColor),
    headlineLarge = BreakType.headline.copy(color = textColor),
    titleLarge = BreakType.title.copy(color = textColor),
    bodyLarge = BreakType.body.copy(color = textColor),
    bodyMedium = BreakType.bodySmall.copy(color = textColor),
    labelLarge = BreakType.label.copy(color = textColor),
    labelMedium = BreakType.caption.copy(color = secondaryColor),
    bodySmall = BreakType.caption.copy(color = secondaryColor),
)
