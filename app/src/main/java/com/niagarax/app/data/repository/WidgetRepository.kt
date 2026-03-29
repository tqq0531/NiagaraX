package com.niagarax.app.data.repository

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import com.niagarax.app.data.model.WidgetItem
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WidgetRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val widgetManager: AppWidgetManager by lazy {
        AppWidgetManager.getInstance(context)
    }

    fun getAvailableWidgets(): List<WidgetItem> {
        val widgets = mutableListOf<WidgetItem>()

        @Suppress("DEPRECATION")
        val providerInfo = widgetManager.installedProviders

        providerInfo.forEach { provider ->
            widgets.add(
                WidgetItem(
                    id = 0,
                    packageName = provider.provider.packageName,
                    label = provider.loadLabel(context.packageManager),
                    minWidth = provider.minWidth,
                    minHeight = provider.minHeight
                )
            )
        }

        return widgets.sortedBy { it.label.lowercase() }
    }

    fun configureWidget(widgetId: Int, packageName: String) {
        val intent = Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE).apply {
            component = ComponentName(packageName, "$packageName.widget")
        }
        context.startActivity(intent)
    }
}
