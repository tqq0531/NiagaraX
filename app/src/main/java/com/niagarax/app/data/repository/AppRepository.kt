package com.niagarax.app.data.repository

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.github.promeg.pinyinhelper.Pinyin
import com.niagarax.app.data.model.AppCategory
import com.niagarax.app.data.model.AppInfo
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val packageManager: PackageManager = context.packageManager

    private fun getPinyinInitial(name: String): String {
        return if (name.isNotEmpty()) {
            val firstChar = name[0]
            if (Pinyin.isChinese(firstChar)) {
                Pinyin.toPinyin(firstChar).first().uppercaseChar().toString()
            } else {
                firstChar.uppercaseChar().toString()
            }
        } else {
            "#"
        }
    }

    suspend fun getInstalledApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        packageManager.queryIntentActivities(intent, 0)
            .filter { it.activityInfo.packageName != context.packageName }
            .map { resolveInfo ->
                val appInfo = resolveInfo.activityInfo.applicationInfo
                val appName = appInfo.loadLabel(packageManager).toString()
                AppInfo(
                    packageName = appInfo.packageName,
                    name = appName,
                    icon = appInfo.loadIcon(packageManager),
                    isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0,
                    category = categorizeApp(appInfo.packageName),
                    pinyinInitial = getPinyinInitial(appName)
                )
            }
            // 同一包可能有多个 CATEGORY_LAUNCHER Activity，只保留一条，避免列表重复与 LazyColumn key 冲突
            .distinctBy { it.packageName }
            .sortedBy { it.pinyinInitial.ifEmpty { "#" } }
    }

    private fun categorizeApp(packageName: String): AppCategory {
        return when {
            packageName.contains("messaging", ignoreCase = true) ||
            packageName.contains("phone", ignoreCase = true) ||
            packageName.contains("dialer", ignoreCase = true) -> AppCategory.COMMUNICATION

            packageName.contains("social", ignoreCase = true) ||
            packageName.contains("twitter", ignoreCase = true) ||
            packageName.contains("instagram", ignoreCase = true) ||
            packageName.contains("facebook", ignoreCase = true) ||
            packageName.contains("telegram", ignoreCase = true) -> AppCategory.SOCIAL

            packageName.contains("youtube", ignoreCase = true) ||
            packageName.contains("music", ignoreCase = true) ||
            packageName.contains("video", ignoreCase = true) ||
            packageName.contains("game", ignoreCase = true) -> AppCategory.ENTERTAINMENT

            packageName.contains("office", ignoreCase = true) ||
            packageName.contains("document", ignoreCase = true) ||
            packageName.contains("calendar", ignoreCase = true) ||
            packageName.contains("mail", ignoreCase = true) -> AppCategory.PRODUCTIVITY

            packageName.contains("settings", ignoreCase = true) ||
            packageName.contains("calculator", ignoreCase = true) ||
            packageName.contains("clock", ignoreCase = true) ||
            packageName.contains("camera", ignoreCase = true) -> AppCategory.UTILITIES

            else -> AppCategory.OTHER
        }
    }

    fun launchApp(packageName: String) {
        val intent = packageManager.getLaunchIntentForPackage(packageName)
        intent?.let {
            it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(it)
        }
    }
}
