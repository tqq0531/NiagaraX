package com.niagarax.app.data.model

/**
 * 天气信息数据
 *
 * @param temperature 温度（摄氏度）
 * @param condition 天气状况文字（如"晴""多云"）
 * @param icon 天气图标标识或 emoji
 * @param city 城市名称
 * @param timestamp 数据获取时间（毫秒）
 */
data class WeatherInfo(
    val temperature: Int,
    val condition: String = "",
    val icon: String = "",
    val city: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
