package com.niagarax.app.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.niagarax.app.data.model.AppInfo
import com.niagarax.app.data.model.AppLanguage
import com.niagarax.app.data.model.AppListPadding
import com.niagarax.app.data.model.ClockMargins
import com.niagarax.app.data.model.FontColor
import com.niagarax.app.data.model.FontSettings
import com.niagarax.app.data.model.FontStyle
import com.niagarax.app.data.model.IconSettings
import com.niagarax.app.data.model.NotificationItem
import com.niagarax.app.data.model.UserPreferences
import com.niagarax.app.data.model.WeatherInfo
import com.niagarax.app.data.model.WeatherSettings
import com.niagarax.app.data.repository.AppRepository
import com.niagarax.app.data.repository.PreferencesRepository
import com.niagarax.app.data.repository.WeatherRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import android.util.Log

data class HomeUiState(
    val apps: List<AppInfo> = emptyList(),
    val filteredApps: List<AppInfo> = emptyList(),
    /** 置顶应用（最多 8 个） */
    val pinnedApps: List<AppInfo> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val preferences: UserPreferences = UserPreferences(),
    /** 实时通知列表 */
    val notifications: List<NotificationItem> = emptyList(),
    /** 当前天气数据 */
    val weatherInfo: WeatherInfo? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val appRepository: AppRepository,
    private val preferencesRepository: PreferencesRepository,
    private val weatherRepository: WeatherRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _apps = MutableStateFlow<List<AppInfo>>(emptyList())
    private val _isLoading = MutableStateFlow(true)
    private val _weatherInfo = MutableStateFlow<WeatherInfo?>(null)

    private val _uiState = combine(
        _apps,
        _searchQuery,
        preferencesRepository.userPreferences,
        _isLoading,
        _weatherInfo
    ) { apps, query, prefs, loading, weather ->
        val filteredApps = if (query.isBlank()) apps
        else apps.filter {
            it.name.contains(query, ignoreCase = true) ||
            it.packageName.contains(query, ignoreCase = true) ||
            it.pinyinInitial.contains(query, ignoreCase = true)
        }

        val pinnedApps = prefs.pinnedApps.mapNotNull { pkg ->
            apps.find { it.packageName == pkg }
        }

        HomeUiState(
            apps = apps,
            filteredApps = filteredApps,
            pinnedApps = pinnedApps,
            searchQuery = query,
            isLoading = loading,
            preferences = prefs,
            weatherInfo = weather
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    val uiState: StateFlow<HomeUiState> = _uiState

    init {
        loadApps()
        // 只取首次加载的 preferences，避免每次 preferences 变化都重复刷新
        viewModelScope.launch {
            val prefs = preferencesRepository.userPreferences.first()
            refreshWeatherInternal(prefs.weatherSettings)
        }
    }

    private fun loadApps() {
        viewModelScope.launch {
            _isLoading.value = true
            val apps = appRepository.getInstalledApps()
            _apps.value = apps
            _isLoading.value = false
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onAppClick(app: AppInfo) {
        appRepository.launchApp(app.packageName, app.componentName)
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setDarkMode(enabled)
        }
    }

    /** 置顶 / 取消置顶一个应用（最多 8 个） */
    fun togglePinnedApp(app: AppInfo) {
        viewModelScope.launch {
            val current = uiState.value.preferences.pinnedApps.toMutableList()
            if (current.contains(app.packageName)) {
                current.remove(app.packageName)
            } else if (current.size < 8) {
                current.add(app.packageName)
            }
            preferencesRepository.setPinnedApps(current)
        }
    }

    fun removeFromPinned(app: AppInfo) {
        viewModelScope.launch {
            val current = uiState.value.preferences.pinnedApps.toMutableList()
            current.remove(app.packageName)
            preferencesRepository.setPinnedApps(current)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesRepository.setLanguage(language)
        }
    }

    fun setWallpaperUri(uri: String?) {
        viewModelScope.launch {
            preferencesRepository.setWallpaperUri(uri)
        }
    }

    fun setClockColumnWidth(widthDp: Int) {
        viewModelScope.launch {
            preferencesRepository.setClockColumnWidth(widthDp)
        }
    }

    fun setClockMarginTop(marginDp: Int) {
        viewModelScope.launch {
            preferencesRepository.setClockMarginTop(marginDp)
        }
    }

    fun setClockMarginBottom(marginDp: Int) {
        viewModelScope.launch {
            preferencesRepository.setClockMarginBottom(marginDp)
        }
    }

    fun setClockMarginLeft(marginDp: Int) {
        viewModelScope.launch {
            preferencesRepository.setClockMarginLeft(marginDp)
        }
    }

    fun setClockMarginRight(marginDp: Int) {
        viewModelScope.launch {
            preferencesRepository.setClockMarginRight(marginDp)
        }
    }

    fun setClockMargins(margins: ClockMargins) {
        viewModelScope.launch {
            preferencesRepository.setClockMargins(margins)
        }
    }

    // 字体大小设置
    fun setFontSize(size: Int) {
        viewModelScope.launch {
            preferencesRepository.setFontSize(size)
        }
    }

    // 字体样式设置
    fun setFontStyle(style: FontStyle) {
        viewModelScope.launch {
            preferencesRepository.setFontStyle(style)
        }
    }

    // 字体颜色设置
    fun setFontColor(color: FontColor) {
        viewModelScope.launch {
            preferencesRepository.setFontColor(color)
        }
    }

    // 字体设置（一次性更新所有）
    fun setFontSettings(settings: FontSettings) {
        viewModelScope.launch {
            preferencesRepository.setFontSettings(settings)
        }
    }

    // 图标大小设置
    fun setIconSize(size: Int) {
        viewModelScope.launch {
            preferencesRepository.setIconSize(size)
        }
    }

    // APP 列表边距设置
    fun setAppListPaddingHorizontal(padding: Int) {
        viewModelScope.launch {
            preferencesRepository.setAppListPaddingHorizontal(padding)
        }
    }

    fun setAppListPaddingVertical(padding: Int) {
        viewModelScope.launch {
            preferencesRepository.setAppListPaddingVertical(padding)
        }
    }

    fun setAppListPadding(padding: AppListPadding) {
        viewModelScope.launch {
            preferencesRepository.setAppListPadding(padding)
        }
    }

    // ── 天气 ────────────────────────────────────────────────────
    private fun refreshWeatherInternal(settings: WeatherSettings) {
        val tag = "WeatherRepo"
        viewModelScope.launch {
            Log.d(tag, "refreshWeatherInternal called, source=${settings.source}, enabled=${settings.enabled}")
            val weather = weatherRepository.getWeather(
                source = settings.source,
                customApiUrl = settings.customApiUrl
            )
            Log.d(tag, "Weather result: $weather")
            _weatherInfo.value = weather
        }
    }

    /** 刷新天气（使用当前已保存的设置） */
    fun refreshWeather() {
        refreshWeatherInternal(uiState.value.preferences.weatherSettings)
    }

    fun setWeatherSettings(settings: WeatherSettings) {
        viewModelScope.launch {
            preferencesRepository.setWeatherSettings(settings)
            refreshWeatherInternal(settings)
        }
    }
}
