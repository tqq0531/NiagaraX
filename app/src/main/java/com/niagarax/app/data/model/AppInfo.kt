package com.niagarax.app.data.model

import android.graphics.drawable.Drawable

data class AppInfo(
    val packageName: String,
    val name: String,
    val icon: Drawable?,
    val isSystemApp: Boolean = false,
    val category: AppCategory = AppCategory.OTHER,
    val pinyinInitial: String = "" // 拼音首字母，如 "W" 表示微信
)

enum class AppCategory {
    COMMUNICATION,
    SOCIAL,
    ENTERTAINMENT,
    PRODUCTIVITY,
    UTILITIES,
    OTHER
}
