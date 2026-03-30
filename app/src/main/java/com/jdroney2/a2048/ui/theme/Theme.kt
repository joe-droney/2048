package com.jdroney2.a2048.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class AppColors(
    val background: Color,
    val surface: Color,
    val title: Color,
    val scoreBox: Color,
    val scoreText: Color,
    val scoreLabel: Color,
    val buttonOutline: Color,
    val buttonFilled: Color,
    val buttonFilledText: Color,
    val isDark: Boolean
)

val LocalAppColors = staticCompositionLocalOf {
    AppColors(
        background = LightBackground, surface = LightSurface,
        title = LightTitle, scoreBox = LightScoreBox,
        scoreText = LightScoreText, scoreLabel = LightScoreLabel,
        buttonOutline = LightButtonOutline, buttonFilled = LightButtonFilled,
        buttonFilledText = Color.White, isDark = false
    )
}

@Composable
fun A2048Theme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val appColors = if (darkTheme) AppColors(
        background = DarkBackground, surface = DarkSurface,
        title = DarkTitle, scoreBox = DarkScoreBox,
        scoreText = DarkScoreText, scoreLabel = DarkScoreLabel,
        buttonOutline = DarkButtonOutline, buttonFilled = DarkButtonFilled,
        buttonFilledText = Color.White, isDark = true
    ) else AppColors(
        background = LightBackground, surface = LightSurface,
        title = LightTitle, scoreBox = LightScoreBox,
        scoreText = LightScoreText, scoreLabel = LightScoreLabel,
        buttonOutline = LightButtonOutline, buttonFilled = LightButtonFilled,
        buttonFilledText = Color.White, isDark = false
    )

    val colorScheme = if (darkTheme) darkColorScheme(
        background = DarkBackground, surface = DarkSurface, primary = DarkTitle
    ) else lightColorScheme(
        background = LightBackground, surface = LightSurface, primary = LightTitle
    )

    CompositionLocalProvider(LocalAppColors provides appColors) {
        MaterialTheme(colorScheme = colorScheme, content = content)
    }
}