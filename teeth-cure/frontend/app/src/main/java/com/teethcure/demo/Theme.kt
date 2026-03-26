package com.teethcure.demo

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

val NetmarbleFont = FontFamily(
    Font(R.font.netmarble_l, FontWeight.Light),
    Font(R.font.netmarble_m, FontWeight.Normal),
    Font(R.font.netmarble_m, FontWeight.Medium),
    Font(R.font.netmarble_b, FontWeight.SemiBold),
    Font(R.font.netmarble_b, FontWeight.Bold),
    Font(R.font.netmarble_b, FontWeight.ExtraBold),
)

private val AppTypography = Typography(
    displayLarge = TextStyle(fontFamily = NetmarbleFont),
    displayMedium = TextStyle(fontFamily = NetmarbleFont),
    displaySmall = TextStyle(fontFamily = NetmarbleFont),
    headlineLarge = TextStyle(fontFamily = NetmarbleFont),
    headlineMedium = TextStyle(fontFamily = NetmarbleFont),
    headlineSmall = TextStyle(fontFamily = NetmarbleFont),
    titleLarge = TextStyle(fontFamily = NetmarbleFont),
    titleMedium = TextStyle(fontFamily = NetmarbleFont),
    titleSmall = TextStyle(fontFamily = NetmarbleFont),
    bodyLarge = TextStyle(fontFamily = NetmarbleFont),
    bodyMedium = TextStyle(fontFamily = NetmarbleFont),
    bodySmall = TextStyle(fontFamily = NetmarbleFont),
    labelLarge = TextStyle(fontFamily = NetmarbleFont),
    labelMedium = TextStyle(fontFamily = NetmarbleFont),
    labelSmall = TextStyle(fontFamily = NetmarbleFont),
)

@Composable
fun TeethCureTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        typography = AppTypography,
        content = content,
    )
}