package com.niagarax.app.data.model

enum class AppLanguage(val code: String) {
    SYSTEM(""),
    ENGLISH("en"),
    CHINESE("zh");

    companion object {
        fun fromCode(code: String): AppLanguage {
            return entries.find { it.code == code } ?: SYSTEM
        }
    }
}

data class DockApp(
    val packageName: String,
    val position: Int
)

data class ClockMargins(
    val top: Int = 60,
    val bottom: Int = 12,
    val left: Int = 0,
    val right: Int = 0
)

enum class FontStyle {
    NORMAL, BOLD, LIGHT
}

enum class FontColor {
    WHITE, BLACK, GRAY, BLUE, CYAN, GREEN, YELLOW, ORANGE, RED, PINK, PURPLE
}

data class FontSettings(
    val size: Int = 16,        // 字体大小，默认 16sp
    val style: FontStyle = FontStyle.NORMAL,
    val color: FontColor = FontColor.WHITE
)

data class IconSettings(
    val size: Int = 48         // 图标大小，默认 48dp
)

data class AppListPadding(
    val horizontal: Int = 16,   // 左右边距，默认 16dp
    val vertical: Int = 8      // 上下边距，默认 8dp
)

data class UserPreferences(
    val darkMode: Boolean = false,
    /** 置顶应用包名列表（最多 8 个） */
    val pinnedApps: List<String> = emptyList(),
    val showLabels: Boolean = true,
    val gridColumns: Int = 4,
    val language: AppLanguage = AppLanguage.SYSTEM,
    /** content:// URI string for home wallpaper, or null for bundled default wallpaper */
    val wallpaperUri: String? = null,
    /** 时钟区域宽度（dp），默认 80 */
    val clockColumnWidth: Int = 80,
    /** 时钟区域边距配置 */
    val clockMargins: ClockMargins = ClockMargins(),
    /** 字体设置 */
    val fontSettings: FontSettings = FontSettings(),
    /** 图标设置 */
    val iconSettings: IconSettings = IconSettings(),
    /** APP 列表边距设置 */
    val appListPadding: AppListPadding = AppListPadding(),
    /** 天气设置 */
    val weatherSettings: WeatherSettings = WeatherSettings()
)
