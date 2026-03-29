package com.niagarax.app.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.niagarax.app.data.model.TemperatureUnit
import com.niagarax.app.data.model.WeatherDisplayOptions
import com.niagarax.app.data.model.WeatherSettings
import com.niagarax.app.data.model.WeatherSource

@Composable
fun WeatherSettingsDialog(
    settings: WeatherSettings,
    onDismiss: () -> Unit,
    onSave: (WeatherSettings) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val primary = scheme.primary
    val onSurface = scheme.onSurface
    val onSurfaceVariant = scheme.onSurfaceVariant
    val outline = scheme.outline

    var enabled by remember { mutableStateOf(settings.enabled) }
    var source by remember { mutableStateOf(settings.source) }
    var customApiUrl by remember { mutableStateOf(settings.customApiUrl) }
    var showTemperature by remember { mutableStateOf(settings.displayOptions.showTemperature) }
    var showCondition by remember { mutableStateOf(settings.displayOptions.showCondition) }
    var showIcon by remember { mutableStateOf(settings.displayOptions.showIcon) }
    var tempUnit by remember { mutableStateOf(settings.displayOptions.temperatureUnit) }

    val currentSettings = WeatherSettings(
        enabled = enabled,
        source = source,
        customApiUrl = customApiUrl,
        displayOptions = WeatherDisplayOptions(
            showTemperature = showTemperature,
            showCondition = showCondition,
            showIcon = showIcon,
            temperatureUnit = tempUnit
        )
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "天气设置",
                style = MaterialTheme.typography.titleLarge,
                color = onSurface
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("显示天气", color = onSurface)
                    Switch(
                        checked = enabled,
                        onCheckedChange = { enabled = it },
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = primary,
                            checkedThumbColor = scheme.onPrimary
                        )
                    )
                }

                if (enabled) {
                    Text(
                        "数据来源",
                        color = onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium
                    )
                    WeatherSource.entries.forEach { src ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { source = src }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = source == src,
                                onClick = { source = src },
                                colors = RadioButtonDefaults.colors(selectedColor = primary)
                            )
                            Text(
                                text = when (src) {
                                    WeatherSource.SYSTEM -> "系统天气（Google）"
                                    WeatherSource.CUSTOM -> "自定义 API"
                                },
                                color = onSurface,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }

                    if (source == WeatherSource.CUSTOM) {
                        OutlinedTextField(
                            value = customApiUrl,
                            onValueChange = { customApiUrl = it },
                            label = { Text("API 地址") },
                            placeholder = { Text("https://api.example.com/weather") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = onSurface,
                                unfocusedTextColor = onSurface,
                                focusedLabelColor = onSurfaceVariant,
                                unfocusedLabelColor = onSurfaceVariant,
                                focusedBorderColor = primary,
                                unfocusedBorderColor = outline,
                                cursorColor = primary,
                                focusedPlaceholderColor = onSurfaceVariant.copy(alpha = 0.6f),
                                unfocusedPlaceholderColor = onSurfaceVariant.copy(alpha = 0.6f)
                            )
                        )
                    }

                    Text(
                        "显示内容",
                        color = onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = showTemperature,
                            onCheckedChange = { showTemperature = it },
                            colors = CheckboxDefaults.colors(checkedColor = primary)
                        )
                        Text("温度", color = onSurface)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = showCondition,
                            onCheckedChange = { showCondition = it },
                            colors = CheckboxDefaults.colors(checkedColor = primary)
                        )
                        Text("天气状况", color = onSurface)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = showIcon,
                            onCheckedChange = { showIcon = it },
                            colors = CheckboxDefaults.colors(checkedColor = primary)
                        )
                        Text("图标", color = onSurface)
                    }

                    Text(
                        "温度单位",
                        color = onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium
                    )
                    Row {
                        TemperatureUnit.entries.forEach { unit ->
                            Row(
                                modifier = Modifier
                                    .clickable { tempUnit = unit }
                                    .padding(end = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = tempUnit == unit,
                                    onClick = { tempUnit = unit },
                                    colors = RadioButtonDefaults.colors(selectedColor = primary)
                                )
                                Text(
                                    text = when (unit) {
                                        TemperatureUnit.CELSIUS -> "°C"
                                        TemperatureUnit.FAHRENHEIT -> "°F"
                                    },
                                    color = onSurface
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(currentSettings) }) {
                Text("保存", color = primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = onSurfaceVariant)
            }
        },
        containerColor = scheme.surfaceVariant,
        titleContentColor = onSurface,
        textContentColor = onSurface
    )
}
