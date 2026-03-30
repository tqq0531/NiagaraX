package com.niagarax.app.ui.screen.home

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Vibrator
import android.os.VibrationEffect
import android.os.VibratorManager
import android.provider.Settings
import android.util.Log
import com.github.promeg.pinyinhelper.Pinyin
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.draw.scale
import kotlinx.coroutines.delay
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.rememberAsyncImagePainter
import com.niagarax.app.R
import com.niagarax.app.data.model.AppInfo
import com.niagarax.app.data.model.AppLanguage
import com.niagarax.app.data.model.NotificationItem
import com.niagarax.app.ui.component.LauncherListAppIcon
import com.niagarax.app.ui.component.WeatherSettingsDialog
import com.niagarax.app.ui.theme.SurfaceBlack
import com.niagarax.app.ui.theme.TextOnDark
import com.niagarax.app.ui.theme.TextOnDarkSecondary
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

private const val SIDEBAR_STAR = "☆"
/** 底部圆圈：点击打开 NiagaraX 设置（与点字母筛选列表的交互一致，仅占位为 ○） */
private const val SIDEBAR_END = "○"

/** 与触摸命中、yToIndex 一致；需略大于纯文字行高，避免放大时上下被裁切 */
private val SidebarLetterRowHeight = 22.dp

private fun Context.touchLog(msg: String) {
    try {
        val f = File(cacheDir, "niagara_touch.log")
        FileOutputStream(f, true).bufferedWriter().use { it.write("${System.currentTimeMillis()} $msg\n") }
    } catch (_: Exception) {}
}

/** 侧边栏调试：操作后把此文件 pull 出来分析（cacheDir/niagara_sidebar_debug.log） */
private fun Context.sidebarDebugLog(msg: String) {
    try {
        val f = File(cacheDir, "niagara_sidebar_debug.log")
        FileOutputStream(f, true).bufferedWriter().use { it.write("${System.currentTimeMillis()} $msg\n") }
    } catch (_: Exception) {}
}

private fun Context.logYToIndexBreakdown(
    tag: String,
    y: Float,
    totalItems: Int,
    containerHeight: Float,
    rowHeightPx: Float,
    allItems: List<String>
): Int {
    if (totalItems <= 1) {
        sidebarDebugLog("$tag y=$y H=$containerHeight n=$totalItems -> idx=0")
        return 0
    }
    val n = totalItems
    val H = containerHeight.coerceAtLeast(1f)
    val h = rowHeightPx.coerceAtLeast(1f)
    val yy = y.coerceIn(0f, H)
    val extra = H - n * h
    val gap = if (extra > 0f) extra / (n + 1) else 0f
    val centers = buildString {
        for (i in 0 until n) {
            if (extra > 0f) {
                val top = (i + 1) * gap + i * h
                val center = top + h / 2f
                append("${i}:${allItems.getOrNull(i)}@c=${"%.1f".format(center)} ")
            } else {
                val slot = H / n
                val center = (i + 0.5f) * slot
                append("${i}:${allItems.getOrNull(i)}@c=${"%.1f".format(center)} ")
            }
        }
    }
    val idx = yToIndex(y, totalItems, containerHeight, rowHeightPx, this)
    val picked = allItems.getOrNull(idx) ?: "?"
    sidebarDebugLog("$tag y=$yy H=$H n=$n h=$h gap=$gap extra=$extra -> idx=$idx letter=$picked | $centers")
    return idx
}

private const val DEFAULT_CLOCK_WIDTH_DP = 80
private const val CLOCK_WIDTH_MIN = 40
private const val CLOCK_WIDTH_MAX = 200

// 数字到拼音首字母的映射
private val NUMBER_TO_PINYIN = mapOf(
    '0' to "L",  // ling -> L
    '1' to "Y",  // yi -> Y
    '2' to "E",  // er -> E
    '3' to "S",  // san -> S
    '4' to "S",  // si -> S
    '5' to "W",  // wu -> W
    '6' to "L",  // liu -> L
    '7' to "Q",  // qi -> Q
    '8' to "B",  // ba -> B
    '9' to "J"   // jiu -> J
)

// 中文字符到拼音首字母的映射（使用 tinypinyin 库处理所有字符）
private fun getPinyinInitial(char: Char): String {
    return when {
        Pinyin.isChinese(char) -> Pinyin.toPinyin(char).first().uppercaseChar().toString()
        char.isLetter() -> char.uppercaseChar().toString()
        else -> "#"
    }
}

@Composable
fun HomeScreen(
    onNavigateToSettings: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var selectedLetter by remember { mutableStateOf("") }
    var contextMenuApp by remember { mutableStateOf<AppInfo?>(null) }
    var contextMenuPosition by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    var editingClockWidth by remember { mutableStateOf(false) }
    var showWeatherSettings by remember { mutableStateOf(false) }
    // 悬浮字母提示
    var showLetterHint by remember { mutableStateOf(false) }
    var hintLetter by remember { mutableStateOf("") }

    val wallpaperLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.setWallpaperUri(it.toString()) }
    }

    val clockWidthDp = uiState.preferences.clockColumnWidth

    // 添加协程作用域用于滚动
    val scrollScope = rememberCoroutineScope()

    val pinnedApps = uiState.pinnedApps
    val pinnedPkgs = remember(pinnedApps) { pinnedApps.map { it.packageName }.toSet() }

    // 使用数字拼音映射分组应用
    val groupedApps by remember(uiState.apps, pinnedPkgs) {
        derivedStateOf {
            uiState.apps
                .filter { it.packageName !in pinnedPkgs }
                .sortedBy { app ->
                    val initial = getAppPinyinInitial(app.name)
                    if (initial == "#") "ZZZ" else initial
                }
                .groupBy { app -> getAppPinyinInitial(app.name) }
        }
    }

    val usedLetters by remember(groupedApps) {
        derivedStateOf {
            groupedApps.keys
                .filter { it != "#" && it.isNotEmpty() }
                .sorted()
        }
    }

    val listState = rememberLazyListState()

    // 根据选中字母过滤应用（底部 ○ 为 NiagaraX 设置页，不占字母表）
    val isFilteredMode = selectedLetter.isNotEmpty() &&
        selectedLetter != SIDEBAR_STAR &&
        selectedLetter != SIDEBAR_END

    val isNiagaraSettingsList = selectedLetter == SIDEBAR_END

    val displayGroups by remember(groupedApps, selectedLetter, isFilteredMode, pinnedApps, pinnedPkgs, uiState.apps.size) {
        derivedStateOf {
            when {
                selectedLetter == SIDEBAR_END -> emptyMap<String, List<AppInfo>>() to 0
                isFilteredMode -> {
                    val appsInLetter = groupedApps[selectedLetter].orEmpty()
                    mapOf(selectedLetter to appsInLetter) to appsInLetter.size
                }
                selectedLetter == SIDEBAR_STAR -> groupedApps to uiState.apps.size
                else -> groupedApps to groupedApps.values.sumOf { it.size }
            }
        }
    }

    val totalListItems = remember(displayGroups) {
        displayGroups.second + pinnedApps.size
    }

    LaunchedEffect(selectedLetter, pinnedApps.size, groupedApps) {
        val currentUsedLetters = groupedApps.keys.filter { it != "#" && it.isNotEmpty() }.sorted()
        android.util.Log.d("NiagaraSidebar", "LaunchedEffect triggered: selectedLetter=$selectedLetter, usedLetters=$currentUsedLetters")

        when (selectedLetter) {
            SIDEBAR_STAR -> {
                android.util.Log.d("NiagaraSidebar", "Scrolling to STAR")
                listState.animateScrollToItem(0)
            }
            SIDEBAR_END -> {
                android.util.Log.d("NiagaraSidebar", "Scrolling to END")
                listState.animateScrollToItem(1 + pinnedApps.size)
            }
            "" -> {
                android.util.Log.d("NiagaraSidebar", "Empty letter, no scroll")
            }
            else -> {
                val letterIdx = currentUsedLetters.indexOf(selectedLetter)
                android.util.Log.d("NiagaraSidebar", "Looking for letter $selectedLetter, index=$letterIdx")
                if (letterIdx >= 0) {
                    var idx = 1 + pinnedApps.size
                    // 累加前面所有字母的 header + apps
                    for (i in 0 until letterIdx) {
                        val letter = currentUsedLetters[i]
                        idx += 1 + (groupedApps[letter]?.size ?: 0)
                    }
                    android.util.Log.d("NiagaraSidebar", "Scrolling to idx=$idx")
                    listState.animateScrollToItem(idx)
                } else {
                    android.util.Log.d("NiagaraSidebar", "Letter $selectedLetter not found in currentUsedLetters!")
                }
            }
        }
    }

    // 监听列表滚动，当用户滑动足够距离时退出筛选模式
    LaunchedEffect(listState.firstVisibleItemIndex, listState.isScrollInProgress) {
        if (isFilteredMode && !listState.isScrollInProgress) {
            val itemCount = displayGroups.second
            if (itemCount == 0 || (listState.firstVisibleItemIndex >= pinnedApps.size + itemCount - 1)) {
                // 已经滑到底了，退出筛选模式
                selectedLetter = ""
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (uiState.preferences.wallpaperUri != null) {
            Image(
                painter = rememberAsyncImagePainter(uiState.preferences.wallpaperUri),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Image(
                painter = painterResource(R.drawable.default_wallpaper),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            // 编辑模式下的透明遮罩，点击可退出
            if (editingClockWidth) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onTap = { editingClockWidth = false }
                            )
                        }
                )
            }

            // ── 列表区（左侧与时钟对齐，右侧留.sidebar） ──────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .graphicsLayer { clip = false }
            ) {
                if (uiState.isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = TextOnDark.copy(alpha = 0.5f))
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (isFilteredMode) {
                                    Modifier.pointerInput(Unit) {
                                        detectVerticalDragGestures(
                                            onDragEnd = {
                                                // 滑动结束时检查是否需要退出筛选模式
                                            }
                                        ) { _, dragAmount ->
                                            if (dragAmount > 300 || dragAmount < -300) {
                                                // 大幅度滑动，退出筛选模式
                                            }
                                        }
                                    }
                                } else Modifier
                            ),
                        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        // ── 时钟：作为列表第一个 item，随列表滚动（满宽居中） ──────
                        item(key = "clock_header") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        horizontal = 30.dp + uiState.preferences.appListPadding.horizontal.dp
                                    ),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                NiagaraClockColumn(
                                    language = uiState.preferences.language,
                                    clockWidthDp = clockWidthDp,
                                    clockMargins = uiState.preferences.clockMargins,
                                    weatherInfo = uiState.weatherInfo,
                                    weatherSettings = uiState.preferences.weatherSettings,
                                    onLongPress = { editingClockWidth = true },
                                    onMarginChange = { top, bottom ->
                                        viewModel.setClockMargins(
                                            com.niagarax.app.data.model.ClockMargins(
                                                top = top ?: uiState.preferences.clockMargins.top,
                                                bottom = bottom ?: uiState.preferences.clockMargins.bottom,
                                                left = uiState.preferences.clockMargins.left,
                                                right = uiState.preferences.clockMargins.right
                                            )
                                        )
                                    },
                                    onWeatherLongPress = { showWeatherSettings = true },
                                    onExitEdit = { editingClockWidth = false },
                                    isEditing = editingClockWidth
                                )
                            }
                        }

                        if (pinnedApps.isNotEmpty()) {
                            item(key = "hdr_star") {
                                LetterSectionHeader(
                                    letter = SIDEBAR_STAR,
                                    iconSizeDp = uiState.preferences.iconSettings.size,
                                    modifier = Modifier.padding(
                                        start = 42.dp + uiState.preferences.appListPadding.horizontal.dp,
                                        end = 30.dp + uiState.preferences.appListPadding.horizontal.dp
                                    )
                                )
                            }
                        }

                        items(
                            items = pinnedApps,
                            key = { "pinned_${it.componentName ?: it.packageName}" }
                        ) { app ->
                            AppListItem(
                                app = app,
                                fontSize = uiState.preferences.fontSettings.size,
                                fontStyle = uiState.preferences.fontSettings.style,
                                fontColor = uiState.preferences.fontSettings.color,
                                iconSize = uiState.preferences.iconSettings.size,
                                modifier = Modifier.padding(
                                    start = 42.dp + uiState.preferences.appListPadding.horizontal.dp,
                                    end = 30.dp + uiState.preferences.appListPadding.horizontal.dp
                                ),
                                onClick = { viewModel.onAppClick(app) },
                                onLongClick = { x, y ->
                                    contextMenuApp = app
                                    contextMenuPosition = androidx.compose.ui.geometry.Offset(x, y)
                                }
                            )
                        }

                        if (isNiagaraSettingsList) {
                            // 与 Niagara Launcher 一致：主列表区展示 NiagaraX 入口（点右侧 ○ 进入）
                            item(key = "niagara_brand_header") {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = TextStyle(
                                        color = TextOnDarkSecondary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    modifier = Modifier.padding(
                                        start = 42.dp + uiState.preferences.appListPadding.horizontal.dp + 16.dp,
                                        end = 30.dp + uiState.preferences.appListPadding.horizontal.dp,
                                        top = 12.dp,
                                        bottom = 6.dp
                                    )
                                )
                            }
                            item(key = "niagara_row_settings") {
                                NiagaraSettingsRow(
                                    title = stringResource(R.string.niagara_settings),
                                    icon = Icons.Filled.Settings,
                                    modifier = Modifier.padding(
                                        start = 42.dp + uiState.preferences.appListPadding.horizontal.dp,
                                        end = 30.dp + uiState.preferences.appListPadding.horizontal.dp
                                    ),
                                    onClick = {
                                        selectedLetter = ""
                                        onNavigateToSettings()
                                    }
                                )
                            }
                        } else {
                            // sectionIndex + 行 index 保证 key 唯一（同一字母下可能出现重复包名等数据异常）
                            displayGroups.first.toList().forEachIndexed { sectionIndex, (letter, apps) ->
                                val letterApps = apps
                                item(key = "hdr_${sectionIndex}_$letter") {
                                    LetterSectionHeader(
                                        letter = letter,
                                        iconSizeDp = uiState.preferences.iconSettings.size,
                                        modifier = Modifier.padding(
                                            start = 42.dp + uiState.preferences.appListPadding.horizontal.dp,
                                            end = 30.dp + uiState.preferences.appListPadding.horizontal.dp
                                        )
                                    )
                                }
                                itemsIndexed(
                                    items = letterApps,
                                    key = { index, app ->
                                        "${sectionIndex}_${letter}_${index}_${app.componentName ?: app.packageName}"
                                    }
                                ) { _, app ->
                                    AppListItem(
                                        app = app,
                                        fontSize = uiState.preferences.fontSettings.size,
                                        fontStyle = uiState.preferences.fontSettings.style,
                                        fontColor = uiState.preferences.fontSettings.color,
                                        iconSize = uiState.preferences.iconSettings.size,
                                        modifier = Modifier.padding(
                                            start = 42.dp + uiState.preferences.appListPadding.horizontal.dp,
                                            end = 30.dp + uiState.preferences.appListPadding.horizontal.dp
                                        ),
                                        onClick = { viewModel.onAppClick(app) },
                                        onLongClick = { x, y ->
                                            contextMenuApp = app
                                            contextMenuPosition = androidx.compose.ui.geometry.Offset(x, y)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    TouchableLetterSidebar(
                        context = context,
                        usedLetters = usedLetters,
                        selectedLetter = selectedLetter,
                        listState = listState,
                        totalListItems = totalListItems,
                        pinnedCount = pinnedApps.size,
                        groupedApps = groupedApps,
                        onStarClick = { selectedLetter = if (selectedLetter == SIDEBAR_STAR) "" else SIDEBAR_STAR },
                        onCircleClick = {
                            selectedLetter = if (selectedLetter == SIDEBAR_END) "" else SIDEBAR_END
                        },
                        onLetterSelect = { letter ->
                            val prev = selectedLetter
                            // 点击字母：切换筛选状态
                            // 如果点击的是同一个字母，则取消筛选；否则切换到该字母
                            android.util.Log.d("NiagaraSidebar", "onLetterSelect called: letter=$letter prev=$prev")

                            if (letter == prev) {
                                selectedLetter = ""
                                android.util.Log.d("NiagaraSidebar", "onLetterSelect: cleared")
                            } else {
                                selectedLetter = letter
                                android.util.Log.d("NiagaraSidebar", "onLetterSelect: set to $letter")

                                // 直接计算并滚动到目标位置
                                val currentUsedLetters = groupedApps.keys.filter { it != "#" && it.isNotEmpty() }.sorted()
                                val letterIdx = currentUsedLetters.indexOf(letter)
                                if (letterIdx >= 0) {
                                    var targetIdx = 1 + pinnedApps.size
                                    for (i in 0 until letterIdx) {
                                        val l = currentUsedLetters[i]
                                        targetIdx += 1 + (groupedApps[l]?.size ?: 0)
                                    }
                                    android.util.Log.d("NiagaraSidebar", "Direct scroll to idx=$targetIdx")
                                    // 在协程中执行滚动
                                    scrollScope.launch {
                                        listState.scrollToItem(targetIdx)
                                    }
                                }
                            }
                        },
                        onLetterSet = { letter ->
                            // 直接设置字母，不做 toggle（用于拖拽结束时保持筛选状态）
                            selectedLetter = letter
                            context.sidebarDebugLog("onLetterSet letter=$letter")
                        },
                        onLetterHover = { letter ->
                            // hover 时显示提示
                            hintLetter = letter
                            // 当悬停字母与当前选中字母不同时，更新 selectedLetter 并触发震动反馈
                            if (letter.isNotEmpty() && letter != SIDEBAR_STAR && letter != SIDEBAR_END) {
                                if (letter != selectedLetter) {
                                    selectedLetter = letter
                                    // 触发短震动反馈（适配 Android 26+）
                                    try {
                                        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                                        if (vibrator != null) {
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                                                if (vibratorManager?.defaultVibrator != null) {
                                                    vibratorManager.defaultVibrator.vibrate(
                                                        VibrationEffect.createOneShot(10, VibrationEffect.DEFAULT_AMPLITUDE)
                                                    )
                                                }
                                            } else {
                                                @Suppress("DEPRECATION")
                                                vibrator.vibrate(10)
                                            }
                                        }
                                    } catch (_: Exception) {
                                        // 震动失败不影响主功能
                                    }
                                }
                            }
                        },
                        onHoverStart = { showLetterHint = true },
                        onHoverEnd = {
                            showLetterHint = false
                            // 保持 selectedLetter 不变，维持筛选模式
                        },
                        modifier = Modifier.align(Alignment.CenterEnd)
                    )
                }
            }

            NotificationSection(
                notifications = uiState.notifications,
                onNotificationClick = { },
                onNotificationDismiss = { }
            )
        }

        // 悬浮字母提示 - 居中显示
        FloatingLetterHint(
            letter = hintLetter,
            visible = showLetterHint,
            modifier = Modifier.align(Alignment.Center)
        )

        contextMenuApp?.let { app ->
            AppContextMenu(
                app = app,
                isPinned = uiState.pinnedApps.any { it.packageName == app.packageName },
                anchorOffset = contextMenuPosition,
                onPinToggle = {
                    viewModel.togglePinnedApp(app)
                    contextMenuApp = null
                },
                onAppInfo = {
                    contextMenuApp = null
                    context.startActivity(
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", app.packageName, null)
                        }
                    )
                },
                onUninstall = {
                    contextMenuApp = null
                    context.startActivity(
                        Intent(Intent.ACTION_DELETE, Uri.fromParts("package", app.packageName, null))
                    )
                },
                onDismiss = { contextMenuApp = null }
            )
        }

        // 天气设置弹窗
        if (showWeatherSettings) {
            WeatherSettingsDialog(
                settings = uiState.preferences.weatherSettings,
                onDismiss = { showWeatherSettings = false },
                onSave = { settings ->
                    viewModel.setWeatherSettings(settings)
                    showWeatherSettings = false
                }
            )
        }

        // 主屏拦截返回键，不做任何操作
        BackHandler(enabled = true) { /* intercepted */ }
    }
}

// 获取应用的拼音首字母，支持数字
private fun getAppPinyinInitial(name: String): String {
    if (name.isEmpty()) return "#"
    val firstChar = name[0]
    return when {
        firstChar.isDigit() -> NUMBER_TO_PINYIN[firstChar] ?: "#"
        firstChar in 'A'..'Z' || firstChar in 'a'..'z' -> firstChar.uppercaseChar().toString()
        else -> getPinyinInitial(firstChar)
    }
}

@Composable
private fun NiagaraClockColumn(
    language: AppLanguage,
    clockWidthDp: Int,
    clockMargins: com.niagarax.app.data.model.ClockMargins,
    weatherInfo: com.niagarax.app.data.model.WeatherInfo?,
    weatherSettings: com.niagarax.app.data.model.WeatherSettings,
    onLongPress: () -> Unit,
    onMarginChange: (top: Int?, bottom: Int?) -> Unit,
    onWeatherLongPress: () -> Unit,
    onExitEdit: () -> Unit = {},
    isEditing: Boolean = false
) {
    var clockTick by remember { mutableIntStateOf(0) }
    var isResizing by remember { mutableStateOf(false) }
    var dragHandle by remember { mutableStateOf<DragHandle?>(null) }

    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(30_000)
            clockTick++
        }
    }

    val locale = when (language) {
        AppLanguage.CHINESE -> Locale.CHINA
        AppLanguage.ENGLISH -> Locale.US
        AppLanguage.SYSTEM -> Locale.getDefault()
    }
    val timeStr = remember(locale) { SimpleDateFormat("HH:mm", locale) }
    val dateStr = remember(locale, language) {
        when (language) {
            AppLanguage.CHINESE -> SimpleDateFormat("M月d日EEE", locale)
            else -> SimpleDateFormat("EEE, MMM d", locale)
        }
    }

    val now = remember(clockTick) { Date() }

    Column(
        modifier = Modifier
            .widthIn(min = maxOf(clockWidthDp, 96).dp)
            .wrapContentWidth(align = Alignment.CenterHorizontally)
            .padding(
                top = if (isEditing) 0.dp else clockMargins.top.dp,
                bottom = if (isEditing) 0.dp else clockMargins.bottom.dp,
                start = clockMargins.left.dp,
                end = clockMargins.right.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 编辑模式下的上边距调整区域
        if (isEditing) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .background(
                        color = SurfaceBlack.copy(alpha = 0.2f),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(60.dp)
                        .height(6.dp)
                        .background(
                            color = TextOnDark.copy(alpha = 0.5f),
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(3.dp)
                        )
                        .pointerInput(Unit) {
                            detectVerticalDragGestures(
                                onDragStart = {
                                    isResizing = true
                                    dragHandle = DragHandle.TOP
                                },
                                onDragEnd = {
                                    isResizing = false
                                    dragHandle = null
                                },
                                onDragCancel = {
                                    isResizing = false
                                    dragHandle = null
                                },
                                onVerticalDrag = { change, dragAmount ->
                                    change.consume()
                                    val newTop = maxOf(0, clockMargins.top - dragAmount.toInt())
                                    onMarginChange(newTop, null)
                                }
                            )
                        }
                )
            }
        }

        // 时钟内容
        Column(
            modifier = Modifier
                .then(
                    if (isEditing) {
                        Modifier
                            .background(
                                color = SurfaceBlack.copy(alpha = 0.3f),
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = TextOnDark.copy(alpha = 0.5f),
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                            )
                            .padding(8.dp)
                    } else {
                        Modifier.padding(top = clockMargins.top.dp, bottom = clockMargins.bottom.dp)
                    }
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 时间横向一行
            Text(
                text = timeStr.format(now),
                style = TextStyle(
                    color = TextOnDark,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-1.2).sp,
                    textAlign = TextAlign.Center
                ),
                maxLines = 1,
                softWrap = false
            )
            Spacer(modifier = Modifier.height(2.dp))
            // 日期单行
            Text(
                text = dateStr.format(now),
                style = TextStyle(
                    color = TextOnDark.copy(alpha = 0.88f),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Normal,
                    textAlign = TextAlign.Center
                ),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))
            // 天气显示
            if (weatherSettings.enabled && weatherInfo != null) {
                val displayTemp = if (weatherSettings.displayOptions.temperatureUnit == com.niagarax.app.data.model.TemperatureUnit.FAHRENHEIT) {
                    (weatherInfo.temperature * 9 / 5 + 32).toString() + "°F"
                } else {
                    weatherInfo.temperature.toString() + "°C"
                }

                val parts = buildList {
                    if (weatherSettings.displayOptions.showIcon && weatherInfo.icon.isNotBlank()) {
                        add(weatherInfo.icon)
                    }
                    if (weatherSettings.displayOptions.showTemperature) {
                        add(displayTemp)
                    }
                    if (weatherSettings.displayOptions.showCondition && weatherInfo.condition.isNotBlank()) {
                        add(weatherInfo.condition)
                    }
                }

                val weatherText = parts.joinToString(" ")

                if (weatherText.isNotBlank()) {
                    Text(
                        text = weatherText,
                        style = TextStyle(
                            color = TextOnDark.copy(alpha = 0.7f),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Light
                        ),
                        modifier = Modifier.pointerInput(Unit) {
                            detectTapGestures(
                                onLongPress = { onWeatherLongPress() }
                            )
                        }
                    )
                }
            } else if (weatherSettings.enabled) {
                // 天气已开启但数据为空：提示长按刷新
                Text(
                    text = "--°C",
                    style = TextStyle(
                        color = TextOnDark.copy(alpha = 0.3f),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Light
                    ),
                    modifier = Modifier.pointerInput(Unit) {
                        detectTapGestures(
                            onLongPress = { onWeatherLongPress() }
                        )
                    }
                )
            }
        }

        // 编辑模式下的下边距调整区域
        if (isEditing) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .background(
                        color = SurfaceBlack.copy(alpha = 0.2f),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(60.dp)
                        .height(6.dp)
                        .background(
                            color = TextOnDark.copy(alpha = 0.5f),
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(3.dp)
                        )
                        .pointerInput(Unit) {
                            detectVerticalDragGestures(
                                onDragStart = {
                                    isResizing = true
                                    dragHandle = DragHandle.BOTTOM
                                },
                                onDragEnd = {
                                    isResizing = false
                                    dragHandle = null
                                },
                                onDragCancel = {
                                    isResizing = false
                                    dragHandle = null
                                },
                                onVerticalDrag = { change, dragAmount ->
                                    change.consume()
                                    val newBottom = maxOf(0, clockMargins.bottom + dragAmount.toInt())
                                    onMarginChange(null, newBottom)
                                }
                            )
                        }
                )
            }
        }
    }
}

private enum class DragHandle {
    TOP, BOTTOM
}

@Composable
private fun NiagaraSettingsRow(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(48.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = TextOnDark,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            style = TextStyle(
                color = TextOnDark,
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AppListItem(
    app: AppInfo,
    fontSize: Int,
    fontStyle: com.niagarax.app.data.model.FontStyle,
    fontColor: com.niagarax.app.data.model.FontColor,
    iconSize: Int,
    onClick: () -> Unit,
    onLongClick: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var pressed by remember { mutableStateOf(false) }
    var rowBounds by remember { mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "scale"
    )

    val fontWeight = when (fontStyle) {
        com.niagarax.app.data.model.FontStyle.BOLD -> FontWeight.Bold
        com.niagarax.app.data.model.FontStyle.LIGHT -> FontWeight.Light
        else -> FontWeight.Normal
    }

    val textColor = when (fontColor) {
        com.niagarax.app.data.model.FontColor.WHITE -> TextOnDark
        com.niagarax.app.data.model.FontColor.BLACK -> Color.Black
        com.niagarax.app.data.model.FontColor.GRAY -> TextOnDarkSecondary
        com.niagarax.app.data.model.FontColor.BLUE -> Color(0xFF2196F3)
        com.niagarax.app.data.model.FontColor.CYAN -> Color(0xFF00BCD4)
        com.niagarax.app.data.model.FontColor.GREEN -> Color(0xFF4CAF50)
        com.niagarax.app.data.model.FontColor.YELLOW -> Color(0xFFFFEB3B)
        com.niagarax.app.data.model.FontColor.ORANGE -> Color(0xFFFF9800)
        com.niagarax.app.data.model.FontColor.RED -> Color(0xFFF44336)
        com.niagarax.app.data.model.FontColor.PINK -> Color(0xFFE91E63)
        com.niagarax.app.data.model.FontColor.PURPLE -> Color(0xFF9C27B0)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .onGloballyPositioned { coordinates ->
                rowBounds = coordinates.boundsInRoot()
            }
            .pointerInput(app.packageName) {
                detectTapGestures(
                    onTap = { onClick() },
                    onLongPress = { offset ->
                        val bounds = rowBounds
                        if (bounds != null) {
                            val menuX = bounds.left + offset.x
                            val menuY = bounds.top + offset.y
                            onLongClick(menuX, menuY)
                        } else {
                            onLongClick(offset.x, offset.y)
                        }
                    }
                )
            }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(iconSize.dp)
        ) {
            Box(
                modifier = Modifier
                    .size((iconSize - 4).dp)
                    .background(
                        color = Color.White,
                        shape = RoundedCornerShape(14.dp)
                    )
            )
            LauncherListAppIcon(icon = app.icon, sizeDp = iconSize)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = app.name,
            style = TextStyle(
                color = textColor,
                fontSize = fontSize.sp,
                fontWeight = fontWeight
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LetterSectionHeader(
    letter: String,
    iconSizeDp: Int,
    modifier: Modifier = Modifier
) {
    Text(
        text = letter,
        style = TextStyle(
            color = TextOnDark.copy(alpha = 0.7f),
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        ),
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 4.dp)
    )
}

/**
 * 悬浮字母提示框 - 居中显示跟随手指的字母
 */
@Composable
private fun FloatingLetterHint(
    letter: String,
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "hint")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(120)) + scaleIn(
            initialScale = 0.6f,
            animationSpec = tween(180, easing = FastOutSlowInEasing)
        ),
        exit = fadeOut(animationSpec = tween(250)) + scaleOut(
            targetScale = 0.6f,
            animationSpec = tween(250, easing = FastOutSlowInEasing)
        ),
        modifier = modifier,
        label = "letterHint"
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .graphicsLayer {
                    scaleX = pulseScale
                    scaleY = pulseScale
                }
                .background(
                    color = TextOnDark.copy(alpha = 0.98f),
                    shape = androidx.compose.foundation.shape.CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (letter == SIDEBAR_END) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = null,
                    modifier = Modifier.size(36.dp),
                    tint = SurfaceBlack
                )
            } else {
                Text(
                    text = letter,
                    style = TextStyle(
                        color = SurfaceBlack,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

/**
 * 字母侧边栏 — 仿 Niagara Launcher 波浪效果
 *
 * 架构要点：
 * 1. 波浪动画：触摸时选中字母及相邻字母呈现高斯曲线波浪效果
 * 2. 手势：支持点击和拖拽，拖拽时字母列表跟随手指移动
 * 3. yToIndex 计算与字母布局一致
 */
@Composable
private fun TouchableLetterSidebar(
    context: Context,
    usedLetters: List<String>,
    selectedLetter: String,
    listState: androidx.compose.foundation.lazy.LazyListState,
    totalListItems: Int,
    pinnedCount: Int,
    groupedApps: Map<String, List<AppInfo>>,
    onStarClick: () -> Unit,
    onCircleClick: () -> Unit,
    onLetterSelect: (String) -> Unit,
    onLetterSet: (String) -> Unit,
    onLetterHover: (String) -> Unit,
    onHoverStart: () -> Unit,
    onHoverEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    // 没有置顶 App 时不显示星号
    val allItems = if (pinnedCount > 0) {
        listOf(SIDEBAR_STAR) + usedLetters + SIDEBAR_END
    } else {
        usedLetters + SIDEBAR_END
    }
    val letterRowHeightPx = with(LocalDensity.current) { SidebarLetterRowHeight.toPx() }
    val scope = rememberCoroutineScope()

    // 手势状态
    var isDragging by remember { mutableStateOf(false) }
    var isSidebarTouching by remember { mutableStateOf(false) }
    var hoveredIndex by remember { mutableIntStateOf(-1) }
    // 记录拖拽结束时手指的 Y 坐标
    var lastDragY by remember { mutableFloatStateOf(0f) }
    // 记录水平拖拽距离（用于波浪幅度）
    var dragOffsetX by remember { mutableFloatStateOf(0f) }

    // 动态定位状态：sidebar 跟随手指移动
    var sidebarTopOffset by remember { mutableFloatStateOf(0f) }
    var isSidebarFollowing by remember { mutableStateOf(false) }

    // 容器高度状态（用于波浪计算）
    var containerHeightPx by remember { mutableFloatStateOf(0f) }

    // 用 Row 分割：左侧空白透明不拦截触摸，右侧字母区拦截
    Row(
        modifier = modifier
            .width(100.dp)
            .fillMaxHeight()
            // 避免底部 ○ 等被系统手势条/导航区裁掉一半
            .windowInsetsPadding(WindowInsets.navigationBars)
            // 稍微往下移一点，避免顶部太挤
            .padding(top = 28.dp, end = 2.dp)
    ) {
        // 左侧空白：完全不拦截触摸，让其透传到下层 App 列表
        Spacer(modifier = Modifier.width(36.dp))

        // 右侧字母导航区
        Box(
            modifier = Modifier
                .width(64.dp)
                .fillMaxHeight()
                .graphicsLayer { clip = false }
                .onGloballyPositioned { coordinates ->
                    containerHeightPx = coordinates.size.height.toFloat().coerceAtLeast(100f)
                }
                .pointerInput(pinnedCount, usedLetters.size, letterRowHeightPx) {
                    // Density receiver 可用，dp → px 转换
                    val letterColumnWidthPx = 28.dp.toPx()
                    val sidebarBoxWidthPx = 100.dp.toPx()
                    val leftBlankWidthPx = (sidebarBoxWidthPx - letterColumnWidthPx) / 2f
                    val letterAreaStart = leftBlankWidthPx
                    val touchSlop = viewConfiguration.touchSlop
                    var hasDragged = false
                    var dragStartY = 0f
                    // 记录上次滚动到的字母，避免重复滚动
                    var lastScrolledLetter = ""

                    // 计算列表中指定字母对应的 item index（基于完整列表，clamp 防止越界）
                    fun letterToListIndex(letter: String): Int {
                        if (totalListItems <= 0) return 0
                        when (letter) {
                            SIDEBAR_STAR -> return 0 // 顶部（时钟）
                            SIDEBAR_END -> return 1 + pinnedCount // NiagaraX 设置
                        }
                        // 找到字母在 usedLetters 中的位置
                        val letterIdx = usedLetters.indexOf(letter)
                        if (letterIdx < 0) return 0
                        // 计算该字母在列表中的位置
                        // 列表结构: [Clock, Padding, Pinned*, LetterHdr(letter)*, apps under letter*]
                        var idx = 1 + pinnedCount // 跳过时钟和 padding
                        for (i in 0 until letterIdx) {
                            val l = usedLetters[i]
                            idx += 1 + (groupedApps[l]?.size ?: 0) // LetterHdr + apps
                        }
                        return idx.coerceIn(0, (totalListItems - 1).coerceAtLeast(0))
                    }

                    awaitEachGesture {
                        val down = awaitFirstDown()
                        // 触摸消费，防止穿透到下层列表
                        down.consume()

                        val boxH = containerHeightPx.coerceAtLeast(48f)
                        val rowH = letterRowHeightPx.coerceAtLeast(1f)
                        val downIndex = yToIndex(down.position.y, allItems.size, boxH, rowH, context)

                    dragStartY = down.position.y
                    val dragStartX = down.position.x
                    lastDragY = down.position.y
                    lastScrolledLetter = ""
                    isDragging = true
                    isSidebarTouching = true
                    onHoverStart()

                    if (downIndex in allItems.indices) {
                        val capturedLetter = allItems[downIndex]
                        hoveredIndex = downIndex
                        dragOffsetX = -60f
                        onLetterHover(capturedLetter)

                        val targetIndex = letterToListIndex(capturedLetter)
                        if (targetIndex in 0 until totalListItems) {
                            lastScrolledLetter = capturedLetter
                            scope.launch {
                                listState.scrollToItem(targetIndex)
                            }
                        }
                    }

                    do {
                        val event = awaitPointerEvent()
                        val dragEvent = event.changes.firstOrNull() ?: break
                        if (dragEvent.isConsumed) break

                        val dragY = dragEvent.position.y
                        lastDragY = dragY
                        dragOffsetX = dragEvent.position.x - dragStartX
                        val currentIndex = yToIndex(dragY, allItems.size, boxH, rowH, context)

                        if (currentIndex in allItems.indices) {
                            val letter = allItems[currentIndex]
                            if (currentIndex != hoveredIndex) {
                                hoveredIndex = currentIndex
                                onLetterHover(letter)
                            }
                            if (letter != lastScrolledLetter && letter.isNotEmpty()) {
                                lastScrolledLetter = letter
                                val targetIndex = letterToListIndex(letter)
                                if (targetIndex in 0 until totalListItems) {
                                    scope.launch {
                                        listState.scrollToItem(targetIndex)
                                    }
                                }
                            }
                        }

                        if (kotlin.math.abs(dragY - dragStartY) > touchSlop) {
                            hasDragged = true
                            if (isSidebarFollowing || dragY < 0f || dragY > boxH) {
                                isSidebarFollowing = true
                                val safeIdx = currentIndex.coerceIn(0, (allItems.size - 1).coerceAtLeast(0))
                                val targetOffset = indexToCenterY(safeIdx, allItems.size, boxH, rowH) - dragY
                                sidebarTopOffset = sidebarTopOffset + (targetOffset - sidebarTopOffset) * 0.3f
                            }
                        }
                    } while (event.changes.any { it.pressed })

                    val tapIndex = yToIndex(lastDragY, allItems.size, boxH, rowH, context)
                    val liftedLetter = if (tapIndex in allItems.indices) allItems[tapIndex] else ""
                    context.sidebarDebugLog("TAP_END hasDragged=$hasDragged idx=$tapIndex total=${allItems.size} letter=$liftedLetter")

                    if (!hasDragged) {
                        context.sidebarDebugLog("TAP detected: letter=$liftedLetter")
                        when (liftedLetter) {
                            SIDEBAR_STAR -> onStarClick()
                            SIDEBAR_END -> onCircleClick()
                            else -> if (liftedLetter.isNotEmpty()) {
                                context.sidebarDebugLog("Calling onLetterSelect($liftedLetter)")
                                onLetterSelect(liftedLetter)
                            } else {
                                context.sidebarDebugLog("TAP but liftedLetter is empty!")
                            }
                        }
                    } else {
                        // 拖拽模式：松手时选择该字母
                        context.sidebarDebugLog("DRAG_END: letter=$liftedLetter")
                        when (liftedLetter) {
                            SIDEBAR_STAR -> onStarClick()
                            SIDEBAR_END -> onCircleClick()
                            else -> if (liftedLetter.isNotEmpty()) {
                                context.sidebarDebugLog("Calling onLetterSelect from drag: $liftedLetter")
                                onLetterSelect(liftedLetter)
                            }
                        }
                    }

                    hoveredIndex = -1
                    isDragging = false
                    isSidebarTouching = false
                    isSidebarFollowing = false
                    sidebarTopOffset = 0f
                    lastDragY = 0f
                    dragOffsetX = 0f
                    hasDragged = false
                    lastScrolledLetter = ""
                    onHoverEnd()
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // 字母列表 — 紧密排列，每个字母高度固定为 SidebarLetterRowHeight
        // 带有波浪动画效果，向手指拖拽方向凸出，无上限
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .offset(y = with(LocalDensity.current) { sidebarTopOffset.toDp() })
                .graphicsLayer { clip = false },
            verticalArrangement = Arrangement.spacedBy(0.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            allItems.forEachIndexed { index, item ->
                val isThisHovered = isDragging && index == hoveredIndex
                // 波浪偏移：amplitude 直接用 dragOffsetX 保留正负方向，无 abs，无上限
                val waveOffset = if ((isDragging || isSidebarTouching) && hoveredIndex >= 0) {
                    calculateWaveOffset(
                        index = index,
                        selectedIndex = hoveredIndex,
                        totalItems = allItems.size,
                        containerHeight = containerHeightPx,
                        amplitude = dragOffsetX
                    )
                } else {
                    0f
                }

                LetterItem(
                    letter = item,
                    isSelected = !isDragging && item == selectedLetter,
                    isHovered = isThisHovered,
                    index = index,
                    totalItems = allItems.size,
                    waveOffset = waveOffset
                )
            }
        }

        // 涟漪高亮背景
        if (isDragging && hoveredIndex >= 0) {
            SidebarRippleHighlight(
                hoveredIndex = hoveredIndex,
                totalItems = allItems.size,
                modifier = Modifier.fillMaxHeight()
            )
        }
    }
    }
}


/**
 * 计算波浪偏移量 - 使用高斯函数创建平滑的波浪效果
 * 缩小 divisor 使波浪更集中在当前字母附近，更加紧凑
 *
 * @param index 当前字母索引
 * @param selectedIndex 被选中字母的索引
 * @param totalItems 字母总数
 * @param containerHeight 容器高度（像素）
 * @param amplitude 最大偏移量（像素）
 * @param divisor 高斯函数的除数，控制波浪曲线的宽度（值越小越集中）
 * @return 当前字母的水平位移量（正值表示向右偏移，向列表方向凸出）
 */
private fun calculateWaveOffset(
    index: Int,
    selectedIndex: Int,
    totalItems: Int,
    containerHeight: Float,
    amplitude: Float,
    divisor: Float = 6f  // 缩小 divisor，让波浪更集中在当前字母附近
): Float {
    if (selectedIndex < 0 || totalItems <= 1) return 0f

    val distance = kotlin.math.abs(index - selectedIndex)
    // 使用高斯函数 exp(-distance² / divisor)，幅度由水平拖拽距离控制
    val gaussian = kotlin.math.exp(-(distance * distance) / divisor)
    // 向右凸出
    return amplitude * gaussian
}

/**
 * 将触摸 Y 转为字母索引，与字母的紧密排列布局一致（无间隙）。
 * 字母总数占据的高度居中放置，每个字母高度为 rowHeightPx。
 */
private fun yToIndex(
    y: Float,
    totalItems: Int,
    containerHeight: Float,
    rowHeightPx: Float,
    context: Context
): Int {
    if (totalItems <= 1) return 0
    val n = totalItems
    val H = containerHeight.coerceAtLeast(1f)
    val h = rowHeightPx.coerceAtLeast(1f)
    val yy = y.coerceIn(0f, H)

    // 字母区域居中：计算起始偏移
    val totalLettersHeight = n * h
    val startOffset = (H - totalLettersHeight) / 2f

    // 计算触摸点相对于字母区域的索引
    val relativeY = yy - startOffset
    val idx = (relativeY / h).toInt().coerceIn(0, n - 1)
    context.touchLog("[yToIndex packed] y=$yy H=$H n=$n start=$startOffset idx=$idx")
    return idx
}

/**
 * 将字母索引转为 Box 内的 Y 中心坐标（像素），与字母的紧密排列布局一致。
 * 字母居中放置，每个字母高度为 rowHeightPx。
 */
private fun indexToCenterY(
    index: Int,
    totalItems: Int,
    containerHeight: Float,
    rowHeightPx: Float
): Float {
    if (totalItems <= 1) return containerHeight / 2f
    val H = containerHeight.coerceAtLeast(1f)
    val h = rowHeightPx.coerceAtLeast(1f)
    val totalLettersHeight = totalItems * h
    val startOffset = (H - totalLettersHeight) / 2f
    // 确保索引在有效范围内
    val safeIndex = index.coerceIn(0, totalItems - 1)
    return startOffset + (safeIndex + 0.5f) * h
}

/**
 * 侧边栏涟漪高亮背景 — 触摸时在 hovered 字母位置显示白色圆形
 * 与字母的紧密排列布局一致，使用 [SidebarLetterRowHeight] 作为固定行高
 */
@Composable
private fun SidebarRippleHighlight(
    hoveredIndex: Int,
    totalItems: Int,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val rowHeightPx = with(density) { SidebarLetterRowHeight.toPx() }

    Canvas(modifier = modifier.width(100.dp)) {
        val H = size.height.coerceAtLeast(1f)
        val h = rowHeightPx.coerceAtLeast(1f)
        val totalLettersHeight = totalItems * h
        // 与 Column 的 Arrangement.CenterVertically + padding(top=28dp) 对齐
        val topPaddingPx = with(density) { 28.dp.toPx() }
        val startOffset = topPaddingPx + (H - topPaddingPx - totalLettersHeight) / 2f
        val safeIndex = hoveredIndex.coerceIn(0, totalItems - 1)
        val centerY = startOffset + (safeIndex + 0.5f) * h
        // 涟漪半径与字母高度一致，使高亮更紧凑
        drawCircle(
            color = Color.White.copy(alpha = 0.15f),
            radius = h * 0.5f,
            center = Offset(size.width / 2, centerY)
        )
    }
}

/**
 * 单个字母项
 */
@Composable
private fun LetterItem(
    letter: String,
    isSelected: Boolean,
    isHovered: Boolean,
    index: Int,
    totalItems: Int,
    waveOffset: Float = 0f
) {
    // 选中字母有更强的缩放效果
    val scale by animateFloatAsState(
        targetValue = when {
            isHovered -> 1.6f
            isSelected -> 1.4f
            else -> 1f
        },
        animationSpec = tween(80),
        label = "letterScale"
    )

    val alpha by animateFloatAsState(
        targetValue = when {
            isHovered -> 1f
            isSelected -> 0.9f
            else -> 0.5f
        },
        animationSpec = tween(80),
        label = "letterAlpha"
    )

    val isCircle = letter == "○"
    val isStar = letter == "☆"

    Box(
        modifier = Modifier
            .width(28.dp)
            // 星号放大时 glyph 向下溢出，bottom 多给空间；齿轮 glyph 较大，上下各留余量
            .height(
                when {
                    isStar -> SidebarLetterRowHeight + 12.dp
                    isCircle -> SidebarLetterRowHeight + 10.dp
                    else -> SidebarLetterRowHeight
                }
            )
            // 星号视觉偏上一点，防止选中放大时底部被截断
            .padding(top = if (isStar) 4.dp else 0.dp)
            .graphicsLayer { clip = false },
        contentAlignment = Alignment.Center
    ) {
        if (isCircle) {
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = null,
                modifier = Modifier
                    .size((16 + (scale - 1f) * 8).dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = waveOffset
                    },
                tint = TextOnDark.copy(alpha = alpha)
            )
        } else {
            Text(
                text = letter,
                style = TextStyle(
                    color = TextOnDark.copy(alpha = alpha),
                    fontSize = (16 + (scale - 1f) * 8).sp,
                    fontWeight = when {
                        isHovered -> FontWeight.Bold
                        isSelected -> FontWeight.Bold
                        else -> FontWeight.Normal
                    }
                ),
                modifier = Modifier.graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = waveOffset
                }
            )
        }
    }
}

@Composable
private fun NotificationSection(
    notifications: List<NotificationItem>,
    onNotificationClick: (NotificationItem) -> Unit,
    onNotificationDismiss: (NotificationItem) -> Unit
) {
    if (notifications.isEmpty()) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .background(SurfaceBlack.copy(alpha = 0.45f))
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        notifications.take(5).forEach { notification ->
            NotificationItemRow(
                notification = notification,
                onClick = { onNotificationClick(notification) },
                onDismiss = { onNotificationDismiss(notification) }
            )
        }
    }
}

@Composable
private fun NotificationItemRow(
    notification: NotificationItem,
    onClick: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onDismiss: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LauncherListAppIcon(icon = notification.appIcon, sizeDp = 28)
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = notification.appName,
                style = TextStyle(
                    color = TextOnDarkSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            )
            Text(
                text = notification.content,
                style = TextStyle(
                    color = TextOnDark.copy(alpha = 0.85f),
                    fontSize = 13.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = formatTime(notification.timestamp),
            style = TextStyle(
                color = TextOnDarkSecondary.copy(alpha = 0.5f),
                fontSize = 10.sp
            )
        )
    }
}

private fun formatTime(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    return when {
        diff < 60_000 -> "now"
        diff < 3_600_000 -> "${diff / 60_000}m"
        diff < 86_400_000 -> "${diff / 3_600_000}h"
        else -> "${diff / 86_400_000}d"
    }
}

@Composable
private fun AppContextMenu(
    app: AppInfo,
    isPinned: Boolean,
    anchorOffset: androidx.compose.ui.geometry.Offset,
    onPinToggle: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        DropdownMenu(
            expanded = true,
            onDismissRequest = onDismiss,
            offset = androidx.compose.ui.unit.DpOffset(
                x = (anchorOffset.x / LocalDensity.current.density).coerceAtLeast(0f).dp,
                y = (anchorOffset.y / LocalDensity.current.density).coerceAtLeast(0f).dp
            )
        ) {
            DropdownMenuItem(
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LauncherListAppIcon(icon = app.icon, sizeDp = 24)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(if (isPinned) "取消置顶" else "置顶应用")
                    }
                },
                onClick = onPinToggle
            )
            DropdownMenuItem(
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("应用信息")
                    }
                },
                onClick = onAppInfo
            )
            if (!app.isSystemApp) {
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("卸载")
                        }
                    },
                    onClick = onUninstall
                )
            }
        }
    }
}
