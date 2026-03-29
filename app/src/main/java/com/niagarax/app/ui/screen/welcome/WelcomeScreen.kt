package com.niagarax.app.ui.screen.welcome

import android.app.Activity
import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.niagarax.app.MainActivity
import com.niagarax.app.R

@Composable
fun WelcomeScreen(
    onSetupComplete: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    var hasLaunchedHomeSettings by remember { mutableStateOf(false) }

    // 使用 ActivityResultLauncher 监听设置返回
    val homeSettingsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        // 用户从设置返回后，标记设置完成
        activity?.let {
            it.getSharedPreferences("niagara_prefs", android.content.Context.MODE_PRIVATE)
                .edit()
                .putBoolean("is_first_launch", false)
                .apply()
        }
        onSetupComplete()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Home,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = stringResource(R.string.welcome_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.welcome_description),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = {
                if (!hasLaunchedHomeSettings && activity != null) {
                    hasLaunchedHomeSettings = true
                    // 标记已设置过，下次不再显示欢迎页
                    activity.getSharedPreferences("niagara_prefs", android.content.Context.MODE_PRIVATE)
                        .edit()
                        .putBoolean("is_first_launch", false)
                        .apply()

                    // 打开选择默认启动器设置
                    val intent = Intent(Settings.ACTION_HOME_SETTINGS)
                    homeSettingsLauncher.launch(intent)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = stringResource(R.string.set_as_default_launcher),
                style = MaterialTheme.typography.titleMedium
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = {
                activity?.let {
                    // 标记已设置过，下次不再显示欢迎页
                    it.getSharedPreferences("niagara_prefs", android.content.Context.MODE_PRIVATE)
                        .edit()
                        .putBoolean("is_first_launch", false)
                        .apply()
                    onSetupComplete()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = stringResource(R.string.skip_for_now),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}
