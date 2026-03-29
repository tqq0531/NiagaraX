package com.niagarax.app.ui.theme

import androidx.compose.ui.graphics.Color

// ── 极简中性色 ──────────────────────────────────────────────────
// 主背景：黑 / 白 / 灰，无花哨配色
val SurfaceBlack = Color(0xFF000000)
val SurfaceWhite = Color(0xFFFFFFFF)
val SurfaceGray = Color(0xFFF5F5F5)
val SurfaceMidGray = Color(0xFF9E9E9E)
val SurfaceDarkGray = Color(0xFF1A1A1A)

// 文字层级
val TextPrimary = Color(0xFF212121)
val TextSecondary = Color(0xFF757575)
val TextTertiary = Color(0xFFBDBDBD)
val TextOnDark = Color(0xFFFFFFFF)
val TextOnDarkSecondary = Color(0xB3FFFFFF) // 70% 白

// 覆盖层
val OverlayLight = Color(0x1A000000) // 10% 黑
val OverlayDark = Color(0x80000000) // 50% 黑

// ── 暗色模式 ──────────────────────────────────────────────────
val DarkSurface = Color(0xFF0A0A0A)
val DarkCard = Color(0xFF1C1C1C)
val DarkTextPrimary = Color(0xFFFFFFFF)
val DarkTextSecondary = Color(0xFFB0B0B0)

// ── 深色壁纸用遮罩（保护文字可读性）──
val WallpaperScrimDark = Color(0x40000000) // 25% 黑
