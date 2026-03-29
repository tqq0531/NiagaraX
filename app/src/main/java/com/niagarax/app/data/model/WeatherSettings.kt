package com.niagarax.app.data.model

/**
 * 天气数据来源
 */
enum class WeatherSource {
    /** 从系统天气服务读取（Android Phenotype Provider） */
    SYSTEM,
    /** 自定义 API，需提供 URL */
    CUSTOM
}

/**
 * 天气显示内容选项
 */
data class WeatherDisplayOptions(
    val showTemperature: Boolean = true,   // 显示温度
    val showCondition: Boolean = false,      // 显示天气状况文字（如"晴"）
    val showIcon: Boolean = false,           // 显示天气图标（emoji）
    val temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS
)

enum class TemperatureUnit {
    CELSIUS, FAHRENHEIT
}

/**
 * 天气设置
 */
data class WeatherSettings(
    val enabled: Boolean = true,
    val source: WeatherSource = WeatherSource.SYSTEM,
    /** 自定义 API 地址（仅 CUSTOM 模式使用） */
    val customApiUrl: String = "",
    val displayOptions: WeatherDisplayOptions = WeatherDisplayOptions()
)
