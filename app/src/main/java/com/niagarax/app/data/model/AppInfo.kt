package com.niagarax.app.data.model

import android.graphics.drawable.Drawable
import android.content.ComponentName

data class AppInfo(
    val packageName: String,
    val name: String,
    val icon: Drawable?,
    val isSystemApp: Boolean = false,
    val category: AppCategory = AppCategory.OTHER,
    val pinyinInitial: String = "", // 拼音首字母，如 "W" 表示微信
    val componentName: ComponentName? = null, // 用于区分同一包名的不同启动项（如分身）
    val isClone: Boolean = false // 是否为应用分身
)

enum class AppCategory {
    COMMUNICATION,
    SOCIAL,
    ENTERTAINMENT,
    PRODUCTIVITY,
    UTILITIES,
    OTHER
}
