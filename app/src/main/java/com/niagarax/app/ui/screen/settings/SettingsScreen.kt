package com.niagarax.app.ui.screen.settings

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.filled.Settings as SettingsIcon
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.github.skydoves.colorpicker.compose.HsvColorPicker
import com.github.skydoves.colorpicker.compose.rememberColorPickerController
import com.niagarax.app.R
import com.niagarax.app.data.model.AppLanguage
import com.niagarax.app.data.model.AppListPadding
import com.niagarax.app.data.model.FontColor
import com.niagarax.app.data.model.FontStyle
import com.niagarax.app.ui.component.WeatherSettingsDialog
import com.niagarax.app.ui.screen.home.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showMarginDialog by remember { mutableStateOf(false) }
    var showFontSizeDialog by remember { mutableStateOf(false) }
    var showFontStyleDialog by remember { mutableStateOf(false) }
    var showFontColorDialog by remember { mutableStateOf(false) }
    var showIconSizeDialog by remember { mutableStateOf(false) }
    var showClockWidthDialog by remember { mutableStateOf(false) }
    var showAppListPaddingDialog by remember { mutableStateOf(false) }
    var showWeatherSettings by remember { mutableStateOf(false) }

    val wallpaperLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.setWallpaperUri(it.toString()) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cancel)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            item {
                Text(
                    text = stringResource(R.string.launcher),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            item {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.set_as_default_launcher)) },
                    supportingContent = { Text(stringResource(R.string.set_as_default_launcher_desc)) },
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier.clickable {
                        val intent = Intent(Settings.ACTION_HOME_SETTINGS)
                        context.startActivity(intent)
                    }
                )
            }

            item {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.remove_default_launcher)) },
                    supportingContent = { Text(stringResource(R.string.remove_default_launcher_desc)) },
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier.clickable {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = android.net.Uri.parse("package:${context.packageName}")
                        }
                        context.startActivity(intent)
                    }
                )
            }

            item {
                Text(
                    text = stringResource(R.string.appearance),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            item {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.theme)) },
                    supportingContent = {
                        Text(
                            when {
                                uiState.preferences.darkMode -> stringResource(R.string.theme_dark)
                                else -> stringResource(R.string.theme_light)
                            }
                        )
                    },
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Default.DarkMode,
                            contentDescription = null
                        )
                    },
                    trailingContent = {
                        Switch(
                            checked = uiState.preferences.darkMode,
                            onCheckedChange = { viewModel.setDarkMode(it) }
                        )
                    }
                )
            }

            item {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.language)) },
                    supportingContent = {
                        Text(
                            when (uiState.preferences.language) {
                                AppLanguage.SYSTEM -> stringResource(R.string.language_system)
                                AppLanguage.ENGLISH -> stringResource(R.string.language_en)
                                AppLanguage.CHINESE -> stringResource(R.string.language_zh)
                            }
                        )
                    },
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier.clickable { showLanguageDialog = true }
                )
            }

            item {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.clock_position)) },
                    supportingContent = {
                        val margins = uiState.preferences.clockMargins
                        Text("上: ${margins.top}dp | 下: ${margins.bottom}dp | 左: ${margins.left}dp | 右: ${margins.right}dp")
                    },
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Default.OpenWith,
                            contentDescription = null
                        )
                    },
                    trailingContent = {
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier.clickable { showMarginDialog = true }
                )
            }

            item {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.adjust_clock_width)) },
                    supportingContent = {
                        Text("${uiState.preferences.clockColumnWidth}dp")
                    },
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Default.OpenWith,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier.clickable { showClockWidthDialog = true }
                )
            }

            item {
                ListItem(
                    headlineContent = { Text("天气设置") },
                    supportingContent = {
                        val ws = uiState.preferences.weatherSettings
                        val sourceName = when (ws.source) {
                            com.niagarax.app.data.model.WeatherSource.SYSTEM -> "系统天气"
                            com.niagarax.app.data.model.WeatherSource.CUSTOM -> "自定义 API"
                        }
                        val contentParts = buildList {
                            if (ws.enabled) {
                                add("来源: $sourceName")
                                if (ws.displayOptions.showTemperature) add("温度")
                                if (ws.displayOptions.showCondition) add("状况")
                                if (ws.displayOptions.showIcon) add("图标")
                            } else {
                                add("已关闭")
                            }
                        }
                        Text(contentParts.joinToString(" · "))
                    },
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Default.Cloud,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier.clickable { showWeatherSettings = true }
                )
            }

            item {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.show_labels)) },
                    supportingContent = { Text(stringResource(R.string.show_labels_desc)) },
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Default.SettingsIcon,
                            contentDescription = null
                        )
                    },
                    trailingContent = {
                        Switch(
                            checked = uiState.preferences.showLabels,
                            onCheckedChange = { }
                        )
                    }
                )
            }

            item {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.font_size)) },
                    supportingContent = {
                        Text("${uiState.preferences.fontSettings.size}sp")
                    },
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Default.FormatSize,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier.clickable { showFontSizeDialog = true }
                )
            }

            item {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.font_style)) },
                    supportingContent = {
                        Text(
                            when (uiState.preferences.fontSettings.style) {
                                FontStyle.NORMAL -> stringResource(R.string.font_style_normal)
                                FontStyle.BOLD -> stringResource(R.string.font_style_bold)
                                FontStyle.LIGHT -> stringResource(R.string.font_style_light)
                            }
                        )
                    },
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Default.TextFields,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier.clickable { showFontStyleDialog = true }
                )
            }

            item {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.font_color)) },
                    supportingContent = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ColorDot(
                                color = when (uiState.preferences.fontSettings.color) {
                                    FontColor.WHITE -> Color.White
                                    FontColor.BLACK -> Color.Black
                                    FontColor.GRAY -> Color.Gray
                                    FontColor.BLUE -> Color(0xFF2196F3)
                                    FontColor.CYAN -> Color(0xFF00BCD4)
                                    FontColor.GREEN -> Color(0xFF4CAF50)
                                    FontColor.YELLOW -> Color(0xFFFFEB3B)
                                    FontColor.ORANGE -> Color(0xFFFF9800)
                                    FontColor.RED -> Color(0xFFF44336)
                                    FontColor.PINK -> Color(0xFFE91E63)
                                    FontColor.PURPLE -> Color(0xFF9C27B0)
                                },
                                selected = true
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                when (uiState.preferences.fontSettings.color) {
                                    FontColor.WHITE -> stringResource(R.string.font_color_white)
                                    FontColor.BLACK -> stringResource(R.string.font_color_black)
                                    FontColor.GRAY -> stringResource(R.string.font_color_gray)
                                    FontColor.BLUE -> stringResource(R.string.font_color_blue)
                                    FontColor.CYAN -> stringResource(R.string.font_color_cyan)
                                    FontColor.GREEN -> stringResource(R.string.font_color_green)
                                    FontColor.YELLOW -> stringResource(R.string.font_color_yellow)
                                    FontColor.ORANGE -> stringResource(R.string.font_color_orange)
                                    FontColor.RED -> stringResource(R.string.font_color_red)
                                    FontColor.PINK -> stringResource(R.string.font_color_pink)
                                    FontColor.PURPLE -> stringResource(R.string.font_color_purple)
                                }
                            )
                        }
                    },
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Default.TextFields,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier.clickable { showFontColorDialog = true }
                )
            }

            item {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.icon_size)) },
                    supportingContent = {
                        Text("${uiState.preferences.iconSettings.size}dp")
                    },
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Default.Widgets,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier.clickable { showIconSizeDialog = true }
                )
            }

            item {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.app_list_padding)) },
                    supportingContent = {
                        val padding = uiState.preferences.appListPadding
                        Text("左右: ${padding.horizontal}dp | 上下: ${padding.vertical}dp")
                    },
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Default.OpenWith,
                            contentDescription = null
                        )
                    },
                    trailingContent = {
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier.clickable { showAppListPaddingDialog = true }
                )
            }

            item {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.change_wallpaper)) },
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Outlined.Wallpaper,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier.clickable { wallpaperLauncher.launch("image/*") }
                )
            }

            item {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.clear_wallpaper)) },
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier.clickable { viewModel.setWallpaperUri(null) }
                )
            }

            item {
                Text(
                    text = stringResource(R.string.widgets),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            item {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.add_widget)) },
                    supportingContent = { Text(stringResource(R.string.add_widget_desc)) },
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Default.Widgets,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier.clickable { }
                )
            }

            item {
                Text(
                    text = stringResource(R.string.about),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            item {
                ListItem(
                    headlineContent = { Text(stringResource(R.string.app_name)) },
                    supportingContent = { Text("${stringResource(R.string.version)} 1.0.0") },
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier.clickable {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = android.net.Uri.parse("package:${context.packageName}")
                        }
                        context.startActivity(intent)
                    }
                )
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = stringResource(R.string.app_description),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (showLanguageDialog) {
            LanguageSelectionDialog(
                currentLanguage = uiState.preferences.language,
                onLanguageSelected = { language ->
                    viewModel.setLanguage(language)
                    showLanguageDialog = false
                },
                onDismiss = { showLanguageDialog = false }
            )
        }

        if (showMarginDialog) {
            ClockMarginDialog(
                currentMargins = uiState.preferences.clockMargins,
                onMarginsChanged = { margins ->
                    viewModel.setClockMargins(margins)
                },
                onDismiss = { showMarginDialog = false }
            )
        }

        if (showFontSizeDialog) {
            FontSizeDialog(
                currentSize = uiState.preferences.fontSettings.size,
                onSizeChanged = { size ->
                    viewModel.setFontSize(size)
                },
                onDismiss = { showFontSizeDialog = false }
            )
        }

        if (showFontStyleDialog) {
            FontStyleDialog(
                currentStyle = uiState.preferences.fontSettings.style,
                onStyleChanged = { style ->
                    viewModel.setFontStyle(style)
                },
                onDismiss = { showFontStyleDialog = false }
            )
        }

        if (showFontColorDialog) {
            FontColorDialog(
                currentColor = uiState.preferences.fontSettings.color,
                onColorChanged = { color ->
                    viewModel.setFontColor(color)
                },
                onDismiss = { showFontColorDialog = false }
            )
        }

        if (showIconSizeDialog) {
            IconSizeDialog(
                currentSize = uiState.preferences.iconSettings.size,
                onSizeChanged = { size ->
                    viewModel.setIconSize(size)
                },
                onDismiss = { showIconSizeDialog = false }
            )
        }

        if (showClockWidthDialog) {
            ClockWidthDialog(
                currentWidth = uiState.preferences.clockColumnWidth,
                onWidthChanged = { width ->
                    viewModel.setClockColumnWidth(width)
                },
                onDismiss = { showClockWidthDialog = false }
            )
        }

        if (showAppListPaddingDialog) {
            AppListPaddingDialog(
                currentPadding = uiState.preferences.appListPadding,
                onPaddingChanged = { padding ->
                    viewModel.setAppListPadding(padding)
                },
                onDismiss = { showAppListPaddingDialog = false }
            )
        }
        if (showWeatherSettings) {
            WeatherSettingsDialog(
                settings = uiState.preferences.weatherSettings,
                onDismiss = { showWeatherSettings = false },
                onSave = { settings ->
                    viewModel.setWeatherSettings(settings)
                    showWeatherSettings = false
                }
            )
        }
    }
}

@Composable
private fun LanguageSelectionDialog(
    currentLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.language)) },
        text = {
            Column {
                AppLanguage.entries.forEach { language ->
                    ListItem(
                        headlineContent = {
                            Text(
                                when (language) {
                                    AppLanguage.SYSTEM -> stringResource(R.string.language_system)
                                    AppLanguage.ENGLISH -> stringResource(R.string.language_en)
                                    AppLanguage.CHINESE -> stringResource(R.string.language_zh)
                                }
                            )
                        },
                        leadingContent = {
                            RadioButton(
                                selected = language == currentLanguage,
                                onClick = { onLanguageSelected(language) }
                            )
                        },
                        modifier = Modifier.clickable { onLanguageSelected(language) }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
private fun ClockMarginDialog(
    currentMargins: com.niagarax.app.data.model.ClockMargins,
    onMarginsChanged: (com.niagarax.app.data.model.ClockMargins) -> Unit,
    onDismiss: () -> Unit
) {
    var topMargin by remember { mutableStateOf(currentMargins.top.toFloat()) }
    var bottomMargin by remember { mutableStateOf(currentMargins.bottom.toFloat()) }
    var leftMargin by remember { mutableStateOf(currentMargins.left.toFloat()) }
    var rightMargin by remember { mutableStateOf(currentMargins.right.toFloat()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.clock_position)) },
        text = {
            Column {
                Text(
                    text = "上边距: ${topMargin.toInt()}dp",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Slider(
                    value = topMargin,
                    onValueChange = { topMargin = it },
                    valueRange = 0f..200f,
                    steps = 19,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "下边距: ${bottomMargin.toInt()}dp",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Slider(
                    value = bottomMargin,
                    onValueChange = { bottomMargin = it },
                    valueRange = 0f..100f,
                    steps = 9,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "左边距: ${leftMargin.toInt()}dp",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Slider(
                    value = leftMargin,
                    onValueChange = { leftMargin = it },
                    valueRange = 0f..200f,
                    steps = 19,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "右边距: ${rightMargin.toInt()}dp",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Slider(
                    value = rightMargin,
                    onValueChange = { rightMargin = it },
                    valueRange = 0f..200f,
                    steps = 19,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onMarginsChanged(
                        com.niagarax.app.data.model.ClockMargins(
                            top = topMargin.toInt(),
                            bottom = bottomMargin.toInt(),
                            left = leftMargin.toInt(),
                            right = rightMargin.toInt()
                        )
                    )
                    onDismiss()
                }
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
private fun ClockWidthDialog(
    currentWidth: Int,
    onWidthChanged: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var sliderValue by remember { mutableFloatStateOf(currentWidth.toFloat()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.adjust_clock_width)) },
        text = {
            Column {
                Text(
                    text = "时钟宽度：${sliderValue.toInt()}dp",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Slider(
                    value = sliderValue,
                    onValueChange = { sliderValue = it },
                    valueRange = 40f..200f,
                    steps = 15,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onWidthChanged(sliderValue.toInt())
                    onDismiss()
                }
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
private fun ColorDot(
    color: Color,
    selected: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(color)
            .then(
                if (selected) {
                    Modifier.border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                } else {
                    Modifier
                }
            )
    )
}

@Composable
private fun FontSizeDialog(
    currentSize: Int,
    onSizeChanged: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var sliderValue by remember { mutableStateOf(currentSize.toFloat()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.font_size)) },
        text = {
            Column {
                Text(
                    text = stringResource(R.string.font_preview),
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(modifier = Modifier.height(16.dp))
                // 实时预览
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            shape = MaterialTheme.shapes.medium
                        )
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "应用名称示例 App",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = sliderValue.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Slider(
                    value = sliderValue,
                    onValueChange = { sliderValue = it },
                    valueRange = 12f..24f,
                    steps = 11,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("12sp", style = MaterialTheme.typography.bodySmall)
                    Text("${sliderValue.toInt()}sp", style = MaterialTheme.typography.bodyMedium)
                    Text("24sp", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSizeChanged(sliderValue.toInt())
                    onDismiss()
                }
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
private fun FontStyleDialog(
    currentStyle: FontStyle,
    onStyleChanged: (FontStyle) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.font_style)) },
        text = {
            Column {
                FontStyle.entries.forEach { style ->
                    ListItem(
                        headlineContent = {
                            Text(
                                when (style) {
                                    FontStyle.NORMAL -> stringResource(R.string.font_style_normal)
                                    FontStyle.BOLD -> stringResource(R.string.font_style_bold)
                                    FontStyle.LIGHT -> stringResource(R.string.font_style_light)
                                },
                                fontWeight = when (style) {
                                    FontStyle.BOLD -> FontWeight.Bold
                                    FontStyle.LIGHT -> FontWeight.Light
                                    else -> FontWeight.Normal
                                }
                            )
                        },
                        leadingContent = {
                            RadioButton(
                                selected = style == currentStyle,
                                onClick = { onStyleChanged(style) }
                            )
                        },
                        modifier = Modifier.clickable { onStyleChanged(style) }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.done))
            }
        }
    )
}

@Composable
private fun FontColorDialog(
    currentColor: FontColor,
    onColorChanged: (FontColor) -> Unit,
    onDismiss: () -> Unit
) {
    // 将预设颜色映射到 Color
    val presetColors = listOf(
        FontColor.WHITE to Color.White,
        FontColor.BLACK to Color.Black,
        FontColor.GRAY to Color.Gray,
        FontColor.RED to Color.Red,
        FontColor.ORANGE to Color(0xFFFF9800),
        FontColor.YELLOW to Color.Yellow,
        FontColor.GREEN to Color.Green,
        FontColor.CYAN to Color.Cyan,
        FontColor.BLUE to Color.Blue,
        FontColor.PURPLE to Color(0xFF9C27B0),
        FontColor.PINK to Color(0xFFE91E63)
    )

    // 从 currentColor 获取初始颜色
    val initialColor = presetColors.find { it.first == currentColor }?.second ?: Color.White

    val controller = rememberColorPickerController()
    // 控制器内的最终颜色（含亮度条），与色盘同步
    val pickedColor by controller.selectedColor
    // 本地亮度状态（内部 MutableState 无法从库外直接读取）
    var brightness by remember { mutableFloatStateOf(1f) }

    // 用户拖动亮度条时同时写控制器和本地状态，控制器会同步更新 pickedColor
    fun onBrightnessChange(value: Float) {
        val v = value.coerceIn(0f, 1f)
        brightness = v
        controller.setBrightness(v, fromUser = true)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.font_color)) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // 颜色预览
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            shape = MaterialTheme.shapes.medium
                        )
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "应用名称示例",
                        style = MaterialTheme.typography.bodyLarge,
                        // 首帧控制器可能仍为 Transparent，回退到 initialColor
                        color = if (pickedColor.alpha > 0.01f) pickedColor else initialColor
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // HSV 色盘（色相×饱和度）；中心为白，边缘为纯色
                HsvColorPicker(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .padding(horizontal = 16.dp),
                    controller = controller,
                    onColorChanged = {},
                    initialColor = initialColor
                )

                // 亮度：拖到最左为黑（HSV 色盘本身不含低明度）；0=黑，1=原色
                Slider(
                    value = brightness,
                    onValueChange = { onBrightnessChange(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )

            }
        },
        confirmButton = {
            TextButton(onClick = {
                val effective = if (pickedColor.alpha > 0.01f) pickedColor else initialColor
                onColorChanged(findNearestFontColor(effective, presetColors))
                onDismiss()
            }) {
                Text(stringResource(R.string.done))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

private fun findNearestFontColor(color: Color, presetColors: List<Pair<FontColor, Color>>): FontColor {
    // 使用 Compose Color 的线性 sRGB 分量，避免对 ULong 做有符号移位导致 ARGB 解析错误
    return presetColors.minByOrNull { (_, presetColor) ->
        kotlin.math.abs(color.red - presetColor.red) +
            kotlin.math.abs(color.green - presetColor.green) +
            kotlin.math.abs(color.blue - presetColor.blue)
    }?.first ?: FontColor.WHITE
}

@Composable
private fun IconSizeDialog(
    currentSize: Int,
    onSizeChanged: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var sliderValue by remember { mutableStateOf(currentSize.toFloat()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.icon_size)) },
        text = {
            Column {
                Text(
                    text = "${sliderValue.toInt()}dp",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Slider(
                    value = sliderValue,
                    onValueChange = { sliderValue = it },
                    valueRange = 36f..72f,
                    steps = 11,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("36dp", style = MaterialTheme.typography.bodySmall)
                    Text("72dp", style = MaterialTheme.typography.bodySmall)
                }
                Spacer(modifier = Modifier.height(16.dp))
                // 预览
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant,
                            shape = MaterialTheme.shapes.medium
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(sliderValue.dp)
                            .background(
                                MaterialTheme.colorScheme.primary,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "A",
                            color = Color.White,
                            fontSize = (sliderValue / 2).sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSizeChanged(sliderValue.toInt())
                    onDismiss()
                }
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
private fun AppListPaddingDialog(
    currentPadding: AppListPadding,
    onPaddingChanged: (AppListPadding) -> Unit,
    onDismiss: () -> Unit
) {
    var horizontalPadding by remember { mutableStateOf(currentPadding.horizontal.toFloat()) }
    var verticalPadding by remember { mutableStateOf(currentPadding.vertical.toFloat()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.app_list_padding)) },
        text = {
            Column {
                Text(
                    text = "左右边距: ${horizontalPadding.toInt()}dp",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Slider(
                    value = horizontalPadding,
                    onValueChange = { horizontalPadding = it },
                    valueRange = 0f..50f,
                    steps = 9,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("0dp", style = MaterialTheme.typography.bodySmall)
                    Text("50dp", style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "上下边距: ${verticalPadding.toInt()}dp",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Slider(
                    value = verticalPadding,
                    onValueChange = { verticalPadding = it },
                    valueRange = 0f..50f,
                    steps = 9,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("0dp", style = MaterialTheme.typography.bodySmall)
                    Text("50dp", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onPaddingChanged(
                        AppListPadding(
                            horizontal = horizontalPadding.toInt(),
                            vertical = verticalPadding.toInt()
                        )
                    )
                    onDismiss()
                }
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
