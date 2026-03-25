package com.teethcure.demo

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

val HakgyoansimFont = FontFamily(
    Font(R.font.hakgyoansim_r, FontWeight.Normal),
    Font(R.font.hakgyoansim_b, FontWeight.Bold),
    Font(R.font.hakgyoansim_b, FontWeight.ExtraBold),
    Font(R.font.hakgyoansim_b, FontWeight.SemiBold),
    Font(R.font.hakgyoansim_b, FontWeight.Medium),
)

private val AppTypography = Typography(
    displayLarge = TextStyle(fontFamily = HakgyoansimFont),
    displayMedium = TextStyle(fontFamily = HakgyoansimFont),
    displaySmall = TextStyle(fontFamily = HakgyoansimFont),
    headlineLarge = TextStyle(fontFamily = HakgyoansimFont),
    headlineMedium = TextStyle(fontFamily = HakgyoansimFont),
    headlineSmall = TextStyle(fontFamily = HakgyoansimFont),
    titleLarge = TextStyle(fontFamily = HakgyoansimFont),
    titleMedium = TextStyle(fontFamily = HakgyoansimFont),
    titleSmall = TextStyle(fontFamily = HakgyoansimFont),
    bodyLarge = TextStyle(fontFamily = HakgyoansimFont),
    bodyMedium = TextStyle(fontFamily = HakgyoansimFont),
    bodySmall = TextStyle(fontFamily = HakgyoansimFont),
    labelLarge = TextStyle(fontFamily = HakgyoansimFont),
    labelMedium = TextStyle(fontFamily = HakgyoansimFont),
    labelSmall = TextStyle(fontFamily = HakgyoansimFont),
)

@Composable
fun TeethCureTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        typography = AppTypography,
        content = content,
    )
}