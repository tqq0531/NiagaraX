package com.niagarax.app.data.repository

import android.content.ContentResolver
import android.content.Context
import android.database.Cursor
import android.net.Uri
import com.niagarax.app.data.model.TemperatureUnit
import com.niagarax.app.data.model.WeatherInfo
import com.niagarax.app.data.model.WeatherSource
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 从系统/自定义来源获取天气数据
 *
 * 系统来源：通过系统 ContentProvider 读取天气（支持多种 Provider 格式），
 *          若所有 Provider 均无数据，则自动使用 Open-Meteo 免费 API（无需 API Key）
 * 自定义来源：通过用户配置的 HTTP API URL 获取（应返回 JSON，含 temperature / condition / icon 字段）
 */
@Singleton
class WeatherRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val tag = "WeatherRepo"

    /**
     * 获取天气数据
     * @param source 数据来源
     * @param customApiUrl 自定义 API 地址（仅 source == CUSTOM 时使用）
     * @return WeatherInfo 或 null（无数据/获取失败）
     */
    suspend fun getWeather(source: WeatherSource, customApiUrl: String): WeatherInfo? {
        return withContext(Dispatchers.IO) {
            when (source) {
                WeatherSource.SYSTEM -> getSystemWeather()
                WeatherSource.CUSTOM -> getCustomWeather(customApiUrl)
            }
        }
    }

    private fun getSystemWeather(): WeatherInfo? {
        val resolver: ContentResolver = context.contentResolver

        // Provider 列表，按优先级尝试
        val providers = listOf(
            // Google Phenotype（Pixel Launcher / Niagara / 一加等）
            Uri.parse("content://com.google.android.gms.phenotype/?provider=weather"),
            // Google Phenotype 备用格式
            Uri.parse("content://com.google.android.apps.phenotype.intent.WEATHER_DATA/"),
            // 三星天气
            Uri.parse("content://com.sec.android.provider.weather.provider/current"),
            // 华为天气
            Uri.parse("content://com.huawei.android.launcher.settings/weather"),
            Uri.parse("content://com.huawei.systemprovider/weather"),
            // 荣耀天气
            Uri.parse("content://com.hihonor.systemprovider/weather"),
            // 小米天气
            Uri.parse("content://com.miui.weather/current"),
            // OPPO/Realme 天气
            Uri.parse("content://com.coloros.weather/current"),
            Uri.parse("content://com.oplus.weather/current"),
            // Vivo 天气
            Uri.parse("content://com.vivo.weather.provider/current"),
            Uri.parse("content://com.vivo.weather/current"),
            // 腾讯天气（微信生态）
            Uri.parse("content://com.tencent.weather/weather"),
            // 联想天气
            Uri.parse("content://com.lenovo.weather/weather"),
        )

        Log.d(tag, "Trying ${providers.size} system weather providers...")
        for (uri in providers) {
            try {
                val cursor = resolver.query(uri, null, null, null, null)
                if (cursor != null) {
                    cursor.use {
                        if (it.moveToFirst()) {
                            val result = parseSystemWeatherCursor(it)
                            if (result != null) {
                                Log.i(tag, "Weather fetched from system provider: $uri")
                                return result
                            }
                        }
                    }
                    Log.d(tag, "Provider $uri query succeeded but no valid data")
                } else {
                    Log.d(tag, "Provider $uri returned null cursor")
                }
            } catch (e: SecurityException) {
                Log.d(tag, "Provider $uri SecurityException (permission denied): ${e.message}")
            } catch (e: Exception) {
                Log.d(tag, "Provider $uri failed: ${e.message}")
            }
        }

        Log.w(tag, "All system weather providers returned no data, trying Open-Meteo API...")
        // 系统 Provider 无数据，使用 Open-Meteo 免费 API 作为兜底
        return getOpenMeteoWeather()
    }

    private fun getOpenMeteoWeather(): WeatherInfo? {
        return try {
            // 尝试获取设备位置（最后已知位置）
            val location = getLastKnownLocation()
            if (location == null) {
                Log.w(tag, "Cannot get device location for Open-Meteo API")
                return null
            }

            val lat = location.first
            val lon = location.second
            Log.d(tag, "Using location for Open-Meteo: lat=$lat, lon=$lon")

            val apiUrl = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,weather_code&timezone=auto"
            val result = getCustomWeather(apiUrl)
            if (result != null) {
                Log.i(tag, "Weather fetched from Open-Meteo API")
            } else {
                Log.w(tag, "Open-Meteo API also returned no data")
            }
            result
        } catch (e: Exception) {
            Log.e(tag, "Open-Meteo fallback failed: ${e.message}")
            null
        }
    }

    private fun getLastKnownLocation(): Pair<Double, Double>? {
        return try {
            val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? android.location.LocationManager
            if (locationManager == null) {
                Log.d(tag, "LocationManager not available")
                return null
            }

            // 尝试从 GPS 获取最后已知位置
            val providers = listOf(android.location.LocationManager.GPS_PROVIDER, android.location.LocationManager.NETWORK_PROVIDER)
            for (provider in providers) {
                try {
                    if (locationManager.isProviderEnabled(provider)) {
                        @Suppress("MissingPermission")
                        val location = locationManager.getLastKnownLocation(provider)
                        if (location != null) {
                            Log.d(tag, "Got location from provider: $provider")
                            return Pair(location.latitude, location.longitude)
                        }
                    }
                } catch (e: SecurityException) {
                    Log.d(tag, "No location permission for $provider")
                } catch (e: Exception) {
                    Log.d(tag, "getLastKnownLocation($provider) failed: ${e.message}")
                }
            }
            Log.d(tag, "No last known location available")
            null
        } catch (e: Exception) {
            Log.d(tag, "getLastKnownLocation failed: ${e.message}")
            null
        }
    }

    private fun parseSystemWeatherCursor(cursor: Cursor): WeatherInfo? {
        // Google Phenotype 天气 Provider 的列名
        val colTemp = cursor.getColumnIndex("temperature").takeIf { it >= 0 }
            ?: cursor.getColumnIndex("temperature_f").takeIf { it >= 0 }
        val colCondition = cursor.getColumnIndex("weather_description").takeIf { it >= 0 }
            ?: cursor.getColumnIndex("condition").takeIf { it >= 0 }
            ?: cursor.getColumnIndex("weather_condition").takeIf { it >= 0 }
        val colIcon = cursor.getColumnIndex("weather_icon").takeIf { it >= 0 }
            ?: cursor.getColumnIndex("icon").takeIf { it >= 0 }
        val colCity = cursor.getColumnIndex("city_name").takeIf { it >= 0 }
            ?: cursor.getColumnIndex("city").takeIf { it >= 0 }
        val colTimestamp = cursor.getColumnIndex("last_update_time").takeIf { it >= 0 }
            ?: cursor.getColumnIndex("timestamp").takeIf { it >= 0 }

        val temp = colTemp?.let { cursor.getInt(it) }
        val condition = colCondition?.let { cursor.getString(it) }
        val icon = colIcon?.let { cursor.getString(it) }
        val city = colCity?.let { cursor.getString(it) }
        val timestamp = colTimestamp?.let { cursor.getLong(it) }

        // 如果温度字段为空，尝试 JSON blob 列
        if (temp == null || temp == 0) {
            val colData = cursor.getColumnIndex("data").takeIf { it >= 0 }
            if (colData != null) {
                val json = cursor.getString(colData)
                return parseWeatherFromJson(json, TemperatureUnit.CELSIUS)
            }
        }

        if (temp != null && temp != 0) {
            return WeatherInfo(
                temperature = temp,
                condition = condition ?: "",
                icon = icon ?: "",
                city = city ?: "",
                timestamp = timestamp ?: System.currentTimeMillis()
            )
        }
        return null
    }

    private fun getCustomWeather(apiUrl: String): WeatherInfo? {
        if (apiUrl.isBlank()) {
            Log.w(tag, "Custom API URL is empty")
            return null
        }
        return try {
            val url = URL(apiUrl)
            val connection = url.openConnection() as HttpURLConnection
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.setRequestProperty("Accept", "application/json")
            try {
                val responseCode = connection.responseCode
                if (responseCode != 200) {
                    Log.w(tag, "Custom API returned HTTP $responseCode")
                    return null
                }
                val response = connection.inputStream.bufferedReader().readText()
                if (response.isBlank()) {
                    Log.w(tag, "Custom API returned empty response")
                    return null
                }
                val result = parseWeatherFromJson(response, TemperatureUnit.CELSIUS)
                Log.d(tag, "Custom API weather result: $result")
                result
            } finally {
                connection.disconnect()
            }
        } catch (e: Exception) {
            Log.e(tag, "Custom API failed: ${e.message}")
            null
        }
    }

    /**
     * 解析自定义 API 返回的 JSON。
     * 支持以下常见字段名（不区分大小写匹配）：
     *   temperature / temp / main.temp / main.temp_f / current.temperature_2m
     *   condition / description / weather[0].description / current.weather_code
     *   icon / weather[0].icon
     *   city / city_name / name / location
     */
    private fun parseWeatherFromJson(json: String, defaultUnit: TemperatureUnit): WeatherInfo? {
        return try {
            val obj = JSONObject(json)

            fun findField(vararg keys: String): String? {
                for (key in keys) {
                    if (obj.has(key)) return obj.getString(key)
                    // 尝试不区分大小写
                    val lower = key.lowercase()
                    obj.keys().forEach { k ->
                        if (k.lowercase() == lower) return obj.getString(k)
                    }
                }
                // 嵌套对象支持（如 current.temperature_2m）
                for (key in keys) {
                    if (key.contains(".")) {
                        val parts = key.split(".")
                        var cur: Any? = obj
                        for (p in parts) {
                            if (cur is JSONObject && cur.has(p)) {
                                cur = cur.get(p)
                            } else {
                                cur = null
                                break
                            }
                        }
                        if (cur != null) return cur.toString()
                    }
                }
                return null
            }

            fun findDouble(vararg keys: String): Double? {
                val s = findField(*keys) ?: return null
                return s.replace("°", "").replace("C", "").replace("F", "").trim().toDoubleOrNull()
            }

            fun findInt(vararg keys: String): Int? {
                val s = findField(*keys) ?: return null
                return s.replace("°", "").replace("C", "").replace("F", "").trim().toIntOrNull()
            }

            // 温度：支持嵌套路径和普通字段
            val tempRaw = findDouble(
                "current.temperature_2m",
                "main.temp_c",
                "temperature",
                "temp",
                "main.temp",
                "main.temp_f"
            )
            if (tempRaw == null) {
                Log.w(tag, "No temperature field found in JSON response")
                return null
            }
            val temp = tempRaw.toInt()

            // 天气码（Open-Meteo WMO 标准）
            val weatherCodeStr = findField("current.weather_code", "weather_code", "weather[0].id")
            val condition = if (weatherCodeStr != null) {
                wmoWeatherCodeToCondition(weatherCodeStr.toIntOrNull() ?: 0)
            } else {
                findField(
                    "condition", "description", "weather.description",
                    "weather[0].description", "main.description"
                ) ?: ""
            }

            val icon = findField(
                "icon", "weather.icon", "weather[0].icon", "current.weather_icon"
            ) ?: if (weatherCodeStr != null) {
                wmoWeatherCodeToEmoji(weatherCodeStr.toIntOrNull() ?: 0)
            } else ""

            val city = findField("city", "city_name", "name", "location") ?: ""

            WeatherInfo(
                temperature = temp,
                condition = condition,
                icon = icon,
                city = city,
                timestamp = System.currentTimeMillis()
            )
        } catch (e: Exception) {
            Log.e(tag, "parseWeatherFromJson failed: ${e.message}")
            null
        }
    }

    /**
     * WMO 天气码转中文描述（Open-Meteo 使用）
     */
    private fun wmoWeatherCodeToCondition(code: Int): String {
        return when (code) {
            0 -> "Clear sky"
            1, 2, 3 -> "Partly cloudy"
            45, 48 -> "Foggy"
            51, 53, 55 -> "Drizzle"
            56, 57 -> "Freezing drizzle"
            61, 63, 65 -> "Rain"
            66, 67 -> "Freezing rain"
            71, 73, 75 -> "Snow"
            77 -> "Snow grains"
            80, 81, 82 -> "Rain showers"
            85, 86 -> "Snow showers"
            95 -> "Thunderstorm"
            96, 99 -> "Thunderstorm with hail"
            else -> ""
        }
    }

    /**
     * WMO 天气码转 emoji
     */
    private fun wmoWeatherCodeToEmoji(code: Int): String {
        return when (code) {
            0 -> "☀️"
            1 -> "🌤️"
            2 -> "⛅"
            3 -> "☁️"
            45, 48 -> "🌫️"
            51, 53, 55, 56, 57 -> "🌧️"
            61, 63, 65, 66, 67 -> "🌧️"
            71, 73, 75, 77 -> "❄️"
            80, 81, 82 -> "🌦️"
            85, 86 -> "🌨️"
            95, 96, 99 -> "⛈️"
            else -> ""
        }
    }
}
