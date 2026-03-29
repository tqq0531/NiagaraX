package com.niagarax.app.data.model

import android.graphics.drawable.Drawable

data class NotificationItem(
    val id: String,
    val packageName: String,
    val appName: String,
    val appIcon: Drawable?,
    val title: String,
    val content: String,
    val timestamp: Long,
    val isOngoing: Boolean = false
)
