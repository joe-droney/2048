package com.jdroney2.a2048.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jdroney2.a2048.R
import com.jdroney2.a2048.ui.theme.LocalAppColors
import com.jdroney2.a2048.viewmodel.SettingsViewModel
import com.jdroney2.a2048.viewmodel.ThemeMode

@Composable
fun SettingsOverlay(
    onDismiss: () -> Unit,
    settingsVm: SettingsViewModel = viewModel()
) {
    val colors = LocalAppColors.current
    val currentTheme by settingsVm.themeMode.collectAsState()
    val currentLocale by settingsVm.currentLocale.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(300.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(colors.surface)
                .clickable(enabled = false) { }
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                stringResource(R.string.settings_title),
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colors.scoreText
            )

            HorizontalDivider(color = colors.scoreBox.copy(alpha = 0.5f))

            // Theme Selection
            SettingSection(stringResource(R.string.theme_section))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ThemeOption(stringResource(R.string.theme_system), ThemeMode.SYSTEM, currentTheme, Modifier.weight(1f)) { settingsVm.setThemeMode(it) }
                ThemeOption(stringResource(R.string.theme_light), ThemeMode.LIGHT, currentTheme, Modifier.weight(1f)) { settingsVm.setThemeMode(it) }
                ThemeOption(stringResource(R.string.theme_dark), ThemeMode.DARK, currentTheme, Modifier.weight(1f)) { settingsVm.setThemeMode(it) }
            }

            // Language Selection
            SettingSection(stringResource(R.string.language_section))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LanguageOption(stringResource(R.string.language_english), "en", currentLocale, Modifier.weight(1f)) { settingsVm.setLocale(it) }
                LanguageOption(stringResource(R.string.language_arabic), "ar", currentLocale, Modifier.weight(1f)) { settingsVm.setLocale(it) }
            }

            Spacer(Modifier.height(8.dp))

            PillButton(stringResource(R.string.close_button), filled = true, onClick = onDismiss)
        }
    }
}

@Composable
private fun SettingSection(title: String) {
    val colors = LocalAppColors.current
    Text(
        title,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = colors.scoreLabel,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun ThemeOption(
    label: String,
    mode: ThemeMode,
    current: ThemeMode,
    modifier: Modifier = Modifier,
    onClick: (ThemeMode) -> Unit
) {
    val colors = LocalAppColors.current
    val isSelected = mode == current
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) colors.buttonFilled else colors.scoreBox)
            .clickable { onClick(mode) }
    ) {
        Text(
            label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) colors.buttonFilledText else colors.scoreText
        )
    }
}

@Composable
private fun LanguageOption(
    label: String,
    code: String,
    current: String,
    modifier: Modifier = Modifier,
    onClick: (String) -> Unit
) {
    val colors = LocalAppColors.current
    val isSelected = code == current
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) colors.buttonFilled else colors.scoreBox)
            .clickable { onClick(code) }
    ) {
        Text(
            label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) colors.buttonFilledText else colors.scoreText
        )
    }
}
