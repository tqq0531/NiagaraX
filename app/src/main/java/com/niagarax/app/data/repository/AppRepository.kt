package com.niagarax.app.data.repository

import android.content.ComponentName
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
                val activityName = resolveInfo.activityInfo.name
                val isClone = isAppClone(resolveInfo.activityInfo)
                val displayName = if (isClone) {
                    // 分身应用使用原应用名称，显示时会在旁边标注
                    "$appName [${getCloneSuffix(activityName)}]"
                } else {
                    appName
                }
                AppInfo(
                    packageName = appInfo.packageName,
                    name = displayName,
                    icon = appInfo.loadIcon(packageManager),
                    isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0,
                    category = categorizeApp(appInfo.packageName),
                    pinyinInitial = getPinyinInitial(displayName),
                    componentName = ComponentName(appInfo.packageName, activityName),
                    isClone = isClone
                )
            }
            // 使用 componentName 唯一标识每个启动项，保留所有分身和独立应用
            .distinctBy { it.componentName }
            // 按拼音首字母排序，分身应用（包含 [] 的）与原应用混合在一起
            .sortedWith(compareBy({ it.pinyinInitial.ifEmpty { "#" } }, { it.name }))
    }

    /**
     * 检测是否为应用分身
     * 通过检查 Activity 名称来判断是否为双开/分身应用
     */
    private fun isAppClone(activityInfo: android.content.pm.ActivityInfo): Boolean {
        val packageName = activityInfo.packageName.lowercase()
        val activityName = activityInfo.name.lowercase()

        // 双开/分身应用常见的包名关键词
        val cloneKeywords = listOf(
            "parallel", "clone", "dual", "second", "分身", "双开",
            "multi", "secondspace", "work", "profile", "user"
        )

        // 如果 Activity 名称包含这些关键词，很可能是分身
        for (keyword in cloneKeywords) {
            if (activityName.contains(keyword)) {
                return true
            }
        }

        // 如果包名包含特定的双开框架标识
        val clonePackages = listOf(
            "com.exceliance", "com.ludong", "com.bodong", // 常见双开框架
            "com.zhuxindong", "com.ittx", "com.bbk", "com.vivo",
            "com.samsung.android.forest", // 三星应用分身
            ".clone.", ".dual.", ".parallel.", ".second.", ".dualapp."
        )

        for (clonePkg in clonePackages) {
            if (packageName.contains(clonePkg)) {
                return true
            }
        }

        // 检查是否包含数字后缀（常见的分身命名方式）
        // 例如: com.example.app2, com.example.app_2
        val regex = Regex("\\.[a-z]+(\\d+)$|\\.[a-z]+[_-]?clone|\\.[a-z]+[_-]?dual|\\.[a-z]+[_-]?parallel")
        if (regex.containsMatchIn(packageName)) {
            return true
        }

        return false
    }

    /**
     * 获取分身的显示名称
     */
    private fun getCloneDisplayName(packageName: String, activityName: String, originalName: String): String {
        val activityNameLower = activityName.lowercase()

        // 尝试从 Activity 名称中提取分身标识
        return when {
            activityNameLower.contains("parallel") -> "$originalName (Parallel)"
            activityNameLower.contains("clone") -> "$originalName (Clone)"
            activityNameLower.contains("dual") -> "$originalName (Dual)"
            activityNameLower.contains("second") -> "$originalName (Second)"
            activityNameLower.contains("work") -> "$originalName (Work)"
            activityNameLower.contains("profile") -> "$originalName (Profile)"
            else -> "$originalName (Clone)"
        }
    }

    /**
     * 获取分身的简短后缀标识
     */
    private fun getCloneSuffix(activityName: String): String {
        val name = activityName.lowercase()
        return when {
            name.contains("parallel") -> "Parallel"
            name.contains("clone") -> "Clone"
            name.contains("dual") -> "Dual"
            name.contains("second") -> "Second"
            name.contains("work") -> "Work"
            name.contains("profile") -> "Profile"
            else -> "App"
        }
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

    fun launchApp(packageName: String, componentName: ComponentName? = null) {
        val intent = if (componentName != null) {
            Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                setComponent(componentName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        } else {
            packageManager.getLaunchIntentForPackage(packageName)?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        intent?.let {
            context.startActivity(it)
        }
    }
}
