package com.niagarax.app

import android.content.Context
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.niagarax.app.ui.screen.home.HomeScreen
import com.niagarax.app.ui.screen.home.HomeViewModel
import com.niagarax.app.ui.screen.settings.SettingsScreen
import com.niagarax.app.ui.screen.welcome.WelcomeScreen
import com.niagarax.app.ui.theme.NiagaraXTheme
import com.niagarax.app.util.LocaleHelper
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        val language = LocaleHelper.getPersistedLanguage(newBase)
        val context = LocaleHelper.setLocale(newBase, language)
        super.attachBaseContext(context)
    }

    private fun setupTransparentSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isStatusBarContrastEnforced = false
            window.isNavigationBarContrastEnforced = false
        }

        // 深色壁纸/渐变：状态栏图标用浅色（不要浅色背景条）
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setupTransparentSystemBars()

        val prefs = getSharedPreferences("niagara_prefs", Context.MODE_PRIVATE)
        val isFirstLaunch = prefs.getBoolean("is_first_launch", true)

        // 首次启动时，将当前壁纸设为默认
        if (isFirstLaunch) {
            val hasSetDefaultWallpaper = prefs.getBoolean("has_set_default_wallpaper", false)
            if (!hasSetDefaultWallpaper) {
                // 获取当前壁纸并保存
                try {
                    val wallpaperManager = android.app.WallpaperManager.getInstance(this)
                    // 由于无法直接获取壁纸URI，我们使用默认黑色背景
                    // 用户可以长按时钟手动更换壁纸
                    prefs.edit().putBoolean("has_set_default_wallpaper", true).apply()
                } catch (e: Exception) {
                    // 忽略错误
                    prefs.edit().putBoolean("has_set_default_wallpaper", true).apply()
                }
            }
        }

        setContent {
            val viewModel: HomeViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsState()
            var showWelcome by remember { mutableStateOf(isFirstLaunch) }

            LaunchedEffect(uiState.preferences.language) {
                val currentLocale = LocaleHelper.getPersistedLanguage(this@MainActivity)
                val prefsLocale = uiState.preferences.language.code

                if (currentLocale != prefsLocale) {
                    LocaleHelper.persistLanguage(this@MainActivity, prefsLocale)
                    recreate()
                }
            }

            NiagaraXTheme(darkTheme = uiState.preferences.darkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = androidx.compose.ui.graphics.Color.Transparent
                ) {
                    if (showWelcome) {
                        WelcomeScreen(
                            onSetupComplete = {
                                prefs.edit().putBoolean("is_first_launch", false).apply()
                                showWelcome = false
                            }
                        )
                    } else {
                        val navController = rememberNavController()

                        NavHost(
                            navController = navController,
                            startDestination = "home",
                            enterTransition = {
                                fadeIn(animationSpec = tween(200))
                            },
                            exitTransition = {
                                fadeOut(animationSpec = tween(200)) + slideOutHorizontally(
                                    targetOffsetX = { -it / 3 },
                                    animationSpec = tween(300)
                                )
                            },
                            popEnterTransition = {
                                fadeIn(animationSpec = tween(200))
                            },
                            popExitTransition = {
                                fadeOut(animationSpec = tween(200)) + slideOutHorizontally(
                                    targetOffsetX = { it / 3 },
                                    animationSpec = tween(300)
                                )
                            }
                        ) {
                            composable("home") {
                                HomeScreen(
                                    onNavigateToSettings = {
                                        navController.navigate("settings")
                                    },
                                    viewModel = viewModel
                                )
                            }
                            composable(
                                route = "settings",
                                enterTransition = {
                                    slideInHorizontally(
                                        initialOffsetX = { it / 3 },
                                        animationSpec = tween(300)
                                    ) + fadeIn(animationSpec = tween(200))
                                },
                                exitTransition = {
                                    fadeOut(animationSpec = tween(200))
                                },
                                popExitTransition = {
                                    slideOutHorizontally(
                                        targetOffsetX = { it / 3 },
                                        animationSpec = tween(300)
                                    ) + fadeOut(animationSpec = tween(200))
                                }
                            ) {
                                SettingsScreen(
                                    onNavigateBack = {
                                        navController.popBackStack()
                                    },
                                    viewModel = viewModel
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        setupTransparentSystemBars()
    }
}
