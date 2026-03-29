package com.niagarax.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.niagarax.app.data.model.AppLanguage
import com.niagarax.app.data.model.AppListPadding
import com.niagarax.app.data.model.ClockMargins
import com.niagarax.app.data.model.FontColor
import com.niagarax.app.data.model.FontSettings
import com.niagarax.app.data.model.FontStyle
import com.niagarax.app.data.model.IconSettings
import com.niagarax.app.data.model.TemperatureUnit
import com.niagarax.app.data.model.UserPreferences
import com.niagarax.app.data.model.WeatherDisplayOptions
import com.niagarax.app.data.model.WeatherSettings
import com.niagarax.app.data.model.WeatherSource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Singleton
class PreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object PreferencesKeys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val PINNED_APPS = stringPreferencesKey("pinned_apps")
        val SHOW_LABELS = booleanPreferencesKey("show_labels")
        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val LANGUAGE = stringPreferencesKey("language")
        val WALLPAPER_URI = stringPreferencesKey("wallpaper_uri")
        val CLOCK_COLUMN_WIDTH = intPreferencesKey("clock_column_width")
        val CLOCK_MARGIN_TOP = intPreferencesKey("clock_margin_top")
        val CLOCK_MARGIN_BOTTOM = intPreferencesKey("clock_margin_bottom")
        val CLOCK_MARGIN_LEFT = intPreferencesKey("clock_margin_left")
        val CLOCK_MARGIN_RIGHT = intPreferencesKey("clock_margin_right")
        // 字体设置
        val FONT_SIZE = intPreferencesKey("font_size")
        val FONT_STYLE = stringPreferencesKey("font_style")
        val FONT_COLOR = stringPreferencesKey("font_color")
        // 图标设置
        val ICON_SIZE = intPreferencesKey("icon_size")
        // APP 列表边距设置
        val APP_LIST_PADDING_HORIZONTAL = intPreferencesKey("app_list_padding_horizontal")
        val APP_LIST_PADDING_VERTICAL = intPreferencesKey("app_list_padding_vertical")
        // 天气设置
        val WEATHER_ENABLED = booleanPreferencesKey("weather_enabled")
        val WEATHER_SOURCE = stringPreferencesKey("weather_source")
        val WEATHER_CUSTOM_API_URL = stringPreferencesKey("weather_custom_api_url")
        val WEATHER_SHOW_TEMPERATURE = booleanPreferencesKey("weather_show_temperature")
        val WEATHER_SHOW_CONDITION = booleanPreferencesKey("weather_show_condition")
        val WEATHER_SHOW_ICON = booleanPreferencesKey("weather_show_icon")
        val WEATHER_TEMPERATURE_UNIT = stringPreferencesKey("weather_temperature_unit")
    }

    val userPreferences: Flow<UserPreferences> = context.dataStore.data.map { preferences ->
        UserPreferences(
            darkMode = preferences[PreferencesKeys.DARK_MODE] ?: false,
            pinnedApps = preferences[PreferencesKeys.PINNED_APPS]?.split(",")?.filter { it.isNotEmpty() } ?: emptyList(),
            showLabels = preferences[PreferencesKeys.SHOW_LABELS] ?: true,
            gridColumns = preferences[PreferencesKeys.GRID_COLUMNS] ?: 4,
            language = AppLanguage.fromCode(preferences[PreferencesKeys.LANGUAGE] ?: ""),
            wallpaperUri = preferences[PreferencesKeys.WALLPAPER_URI],
            clockColumnWidth = preferences[PreferencesKeys.CLOCK_COLUMN_WIDTH] ?: 80,
            clockMargins = ClockMargins(
                top = preferences[PreferencesKeys.CLOCK_MARGIN_TOP] ?: 60,
                bottom = preferences[PreferencesKeys.CLOCK_MARGIN_BOTTOM] ?: 12,
                left = preferences[PreferencesKeys.CLOCK_MARGIN_LEFT] ?: 0,
                right = preferences[PreferencesKeys.CLOCK_MARGIN_RIGHT] ?: 0
            ),
            fontSettings = FontSettings(
                size = preferences[PreferencesKeys.FONT_SIZE] ?: 16,
                style = FontStyle.entries.find { it.name == preferences[PreferencesKeys.FONT_STYLE] } ?: FontStyle.NORMAL,
                color = FontColor.entries.find { it.name == preferences[PreferencesKeys.FONT_COLOR] } ?: FontColor.WHITE
            ),
            iconSettings = IconSettings(
                size = preferences[PreferencesKeys.ICON_SIZE] ?: 48
            ),
            appListPadding = AppListPadding(
                horizontal = preferences[PreferencesKeys.APP_LIST_PADDING_HORIZONTAL] ?: 8,
                vertical = preferences[PreferencesKeys.APP_LIST_PADDING_VERTICAL] ?: 8
            ),
            weatherSettings = WeatherSettings(
                enabled = preferences[PreferencesKeys.WEATHER_ENABLED] ?: true,
                source = WeatherSource.entries.find { it.name == preferences[PreferencesKeys.WEATHER_SOURCE] } ?: WeatherSource.SYSTEM,
                customApiUrl = preferences[PreferencesKeys.WEATHER_CUSTOM_API_URL] ?: "",
                displayOptions = WeatherDisplayOptions(
                    showTemperature = preferences[PreferencesKeys.WEATHER_SHOW_TEMPERATURE] ?: true,
                    showCondition = preferences[PreferencesKeys.WEATHER_SHOW_CONDITION] ?: false,
                    showIcon = preferences[PreferencesKeys.WEATHER_SHOW_ICON] ?: false,
                    temperatureUnit = TemperatureUnit.entries.find { it.name == preferences[PreferencesKeys.WEATHER_TEMPERATURE_UNIT] } ?: TemperatureUnit.CELSIUS
                )
            )
        )
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.DARK_MODE] = enabled
        }
    }

    suspend fun setPinnedApps(apps: List<String>) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.PINNED_APPS] = apps.joinToString(",")
        }
    }

    suspend fun setShowLabels(show: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SHOW_LABELS] = show
        }
    }

    suspend fun setGridColumns(columns: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.GRID_COLUMNS] = columns
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.LANGUAGE] = language.code
        }
    }

    suspend fun setWallpaperUri(uri: String?) {
        context.dataStore.edit { preferences ->
            if (uri.isNullOrBlank()) {
                preferences.remove(PreferencesKeys.WALLPAPER_URI)
            } else {
                preferences[PreferencesKeys.WALLPAPER_URI] = uri
            }
        }
    }

    suspend fun setClockColumnWidth(widthDp: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.CLOCK_COLUMN_WIDTH] = widthDp.coerceIn(40, 200)
        }
    }

    suspend fun setClockMarginTop(marginDp: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.CLOCK_MARGIN_TOP] = marginDp.coerceIn(0, 200)
        }
    }

    suspend fun setClockMarginBottom(marginDp: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.CLOCK_MARGIN_BOTTOM] = marginDp.coerceIn(0, 100)
        }
    }

    suspend fun setClockMarginLeft(marginDp: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.CLOCK_MARGIN_LEFT] = marginDp.coerceIn(0, 200)
        }
    }

    suspend fun setClockMarginRight(marginDp: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.CLOCK_MARGIN_RIGHT] = marginDp.coerceIn(0, 200)
        }
    }

    suspend fun setClockMargins(margins: ClockMargins) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.CLOCK_MARGIN_TOP] = margins.top.coerceIn(0, 200)
            preferences[PreferencesKeys.CLOCK_MARGIN_BOTTOM] = margins.bottom.coerceIn(0, 100)
            preferences[PreferencesKeys.CLOCK_MARGIN_LEFT] = margins.left.coerceIn(0, 200)
            preferences[PreferencesKeys.CLOCK_MARGIN_RIGHT] = margins.right.coerceIn(0, 200)
        }
    }

    // 字体大小设置
    suspend fun setFontSize(size: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.FONT_SIZE] = size.coerceIn(12, 24)
        }
    }

    // 字体样式设置
    suspend fun setFontStyle(style: FontStyle) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.FONT_STYLE] = style.name
        }
    }

    // 字体颜色设置
    suspend fun setFontColor(color: FontColor) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.FONT_COLOR] = color.name
        }
    }

    // 字体设置（一次性更新所有）
    suspend fun setFontSettings(settings: FontSettings) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.FONT_SIZE] = settings.size.coerceIn(12, 24)
            preferences[PreferencesKeys.FONT_STYLE] = settings.style.name
            preferences[PreferencesKeys.FONT_COLOR] = settings.color.name
        }
    }

    // 图标大小设置
    suspend fun setIconSize(size: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ICON_SIZE] = size.coerceIn(36, 72)
        }
    }

    // APP 列表边距设置
    suspend fun setAppListPaddingHorizontal(padding: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.APP_LIST_PADDING_HORIZONTAL] = padding.coerceIn(0, 200)
        }
    }

    suspend fun setAppListPaddingVertical(padding: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.APP_LIST_PADDING_VERTICAL] = padding.coerceIn(0, 200)
        }
    }

    suspend fun setAppListPadding(padding: AppListPadding) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.APP_LIST_PADDING_HORIZONTAL] = padding.horizontal.coerceIn(0, 200)
            preferences[PreferencesKeys.APP_LIST_PADDING_VERTICAL] = padding.vertical.coerceIn(0, 200)
        }
    }

    // ── 天气设置 ───────────────────────────────────────────────
    suspend fun setWeatherEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.WEATHER_ENABLED] = enabled
        }
    }

    suspend fun setWeatherSource(source: WeatherSource) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.WEATHER_SOURCE] = source.name
        }
    }

    suspend fun setWeatherCustomApiUrl(url: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.WEATHER_CUSTOM_API_URL] = url
        }
    }

    suspend fun setWeatherDisplayOptions(options: WeatherDisplayOptions) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.WEATHER_SHOW_TEMPERATURE] = options.showTemperature
            preferences[PreferencesKeys.WEATHER_SHOW_CONDITION] = options.showCondition
            preferences[PreferencesKeys.WEATHER_SHOW_ICON] = options.showIcon
            preferences[PreferencesKeys.WEATHER_TEMPERATURE_UNIT] = options.temperatureUnit.name
        }
    }

    suspend fun setWeatherSettings(settings: WeatherSettings) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.WEATHER_ENABLED] = settings.enabled
            preferences[PreferencesKeys.WEATHER_SOURCE] = settings.source.name
            preferences[PreferencesKeys.WEATHER_CUSTOM_API_URL] = settings.customApiUrl
            preferences[PreferencesKeys.WEATHER_SHOW_TEMPERATURE] = settings.displayOptions.showTemperature
            preferences[PreferencesKeys.WEATHER_SHOW_CONDITION] = settings.displayOptions.showCondition
            preferences[PreferencesKeys.WEATHER_SHOW_ICON] = settings.displayOptions.showIcon
            preferences[PreferencesKeys.WEATHER_TEMPERATURE_UNIT] = settings.displayOptions.temperatureUnit.name
        }
    }
}
