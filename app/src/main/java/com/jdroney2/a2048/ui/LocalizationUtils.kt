package com.jdroney2.a2048.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import java.util.Locale

@Composable
fun formatNumber(value: Int): String {
    val configuration = LocalConfiguration.current
    val locale = configuration.locales[0]
    val isArabic = locale.language == "ar"
    
    if (!isArabic) return value.toString()

    // Force Arabic-Indic digits (٠١٢٣٤٥٦٧٨٩)
    val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return value.toString().map { char ->
        if (char in '0'..'9') arabicDigits[char - '0'] else char
    }.joinToString("")
}
