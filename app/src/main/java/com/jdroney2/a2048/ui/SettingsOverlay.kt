package com.jdroney2.a2048.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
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
    val currentTheme by settingsVm.themeMode.collectAsState()
    val currentLocale by settingsVm.currentLocale.collectAsState()
    val appColors = LocalAppColors.current

    // Background color matching the screenshot
    val backgroundColor = if (appColors.isDark) Color(0xFF1C1B1F) else Color(0xFFF7F2FA)
    val textColor = if (appColors.isDark) Color.White else Color.Black
    val secondaryTextColor = if (appColors.isDark) Color(0xFFCCC2DC) else Color(0xFF49454F)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = backgroundColor
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, start = 8.dp, end = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = textColor
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.settings_title),
                    fontSize = 22.sp,
                    color = textColor
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Spacer(Modifier.height(16.dp))

                // Theme Section
                Text(
                    text = stringResource(R.string.theme_section),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = secondaryTextColor,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Column(Modifier.selectableGroup()) {
                    SettingsRadioButtonRow(
                        label = stringResource(R.string.theme_system),
                        selected = currentTheme == ThemeMode.SYSTEM,
                        textColor = textColor,
                        onClick = { settingsVm.setThemeMode(ThemeMode.SYSTEM) }
                    )
                    SettingsRadioButtonRow(
                        label = stringResource(R.string.theme_light),
                        selected = currentTheme == ThemeMode.LIGHT,
                        textColor = textColor,
                        onClick = { settingsVm.setThemeMode(ThemeMode.LIGHT) }
                    )
                    SettingsRadioButtonRow(
                        label = stringResource(R.string.theme_dark),
                        selected = currentTheme == ThemeMode.DARK,
                        textColor = textColor,
                        onClick = { settingsVm.setThemeMode(ThemeMode.DARK) }
                    )
                }

                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = secondaryTextColor.copy(alpha = 0.5f), thickness = 0.5.dp)
                Spacer(Modifier.height(16.dp))

                // Language Section
                Text(
                    text = "Language (Dev Facility)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = secondaryTextColor,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Column(Modifier.selectableGroup()) {
                    SettingsRadioButtonRow(
                        label = "English",
                        selected = currentLocale == "en",
                        textColor = textColor,
                        onClick = { settingsVm.setLocale("en") }
                    )
                    SettingsRadioButtonRow(
                        label = "Arabic (العربية)",
                        selected = currentLocale == "ar",
                        textColor = textColor,
                        onClick = { settingsVm.setLocale("ar") }
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsRadioButtonRow(
    label: String,
    selected: Boolean,
    textColor: Color,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(48.dp)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl) {
            Text(
                text = label,
                fontSize = 16.sp,
                color = textColor,
                modifier = Modifier.weight(1f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Start
            )
            Spacer(Modifier.width(16.dp))
            RadioButton(
                selected = selected,
                onClick = null,
                colors = RadioButtonDefaults.colors(
                    selectedColor = textColor,
                    unselectedColor = textColor
                )
            )
        } else {
            RadioButton(
                selected = selected,
                onClick = null,
                colors = RadioButtonDefaults.colors(
                    selectedColor = textColor,
                    unselectedColor = textColor
                )
            )
            Spacer(Modifier.width(16.dp))
            Text(
                text = label,
                fontSize = 16.sp,
                color = textColor
            )
        }
    }
}
