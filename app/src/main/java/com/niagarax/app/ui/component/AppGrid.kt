package com.niagarax.app.ui.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.niagarax.app.data.model.AppInfo
import com.niagarax.app.data.model.AppListPadding

@Composable
fun AppGrid(
    apps: List<AppInfo>,
    columns: Int = 4,
    onAppClick: (AppInfo) -> Unit,
    showLabels: Boolean = true,
    padding: AppListPadding = AppListPadding(),
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(
            start = padding.horizontal.dp,
            end = padding.horizontal.dp,
            top = padding.vertical.dp,
            bottom = padding.vertical.dp
        ),
        userScrollEnabled = true
    ) {
        items(apps, key = { it.componentName ?: it.packageName }) { app ->
            AppItem(
                icon = app.icon,
                label = app.name,
                onClick = { onAppClick(app) },
                showLabel = showLabels
            )
        }
    }
}
