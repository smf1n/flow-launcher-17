package com.flowlauncher17.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowlauncher17.data.AppInfo
import com.flowlauncher17.data.GridConfig
import com.flowlauncher17.ui.components.FloatingDock
import com.flowlauncher17.ui.components.FluidCloudCapsule
import com.flowlauncher17.ui.components.SpringAppIcon
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    apps: List<AppInfo>,
    gridConfig: GridConfig,
    lockServiceEnabled: Boolean,
    hasOverlayPermission: Boolean,
    onGridConfigChange: (GridConfig) -> Unit,
    onAppClick: (AppInfo) -> Unit,
    onOpenLockTest: () -> Unit,
    onToggleLockService: (Boolean) -> Unit,
    onRequestOverlay: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onOpenDefaultHomeSettings: () -> Unit
) {
    var clockText by remember { mutableStateOf(formatTime()) }
    var dateText by remember { mutableStateOf(formatDate()) }
    var showDrawer by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            clockText = formatTime()
            dateText = formatDate()
            delay(15_000L)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            FluidCloudCapsule(statusText = "Flow Launcher 17 · ${apps.size} apps")
            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = clockText,
                color = Color.White,
                fontSize = 56.sp,
                fontWeight = FontWeight.Light
            )
            Text(
                text = dateText,
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 15.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(gridConfig.columns),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 96.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(gridConfig.verticalSpacingDp.dp)
            ) {
                items(apps.take(gridConfig.homeAppLimit), key = { it.packageName }) { app ->
                    SpringAppIcon(
                        app = app,
                        gridConfig = gridConfig,
                        onClick = { onAppClick(app) }
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = !showDrawer && !showSettings,
            enter = fadeIn(spring(dampingRatio = 1f, stiffness = Spring.StiffnessMediumHigh)) +
                slideInVertically(spring(dampingRatio = 1f, stiffness = Spring.StiffnessMediumHigh)) { it / 2 },
            exit = fadeOut(spring(dampingRatio = 1f, stiffness = Spring.StiffnessHigh)) +
                slideOutVertically(spring(dampingRatio = 1f, stiffness = Spring.StiffnessHigh)) { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp)
        ) {
            FloatingDock(
                dockApps = apps,
                gridConfig = gridConfig,
                onAppClick = onAppClick,
                onOpenDrawer = { showDrawer = true },
                onOpenLockTest = onOpenLockTest,
                onOpenSettings = { showSettings = true }
            )
        }

        if (showDrawer) {
            ModalBottomSheet(
                onDismissRequest = { showDrawer = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = Color.Transparent,
                scrimColor = Color.Black.copy(alpha = 0.65f)
            ) {
                AppDrawerSheet(
                    apps = apps,
                    gridConfig = gridConfig,
                    onAppClick = {
                        showDrawer = false
                        onAppClick(it)
                    }
                )
            }
        }

        if (showSettings) {
            ModalBottomSheet(
                onDismissRequest = { showSettings = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = Color.Transparent,
                scrimColor = Color.Black.copy(alpha = 0.65f)
            ) {
                SettingsSheet(
                    gridConfig = gridConfig,
                    lockServiceEnabled = lockServiceEnabled,
                    hasOverlayPermission = hasOverlayPermission,
                    onGridConfigChange = onGridConfigChange,
                    onToggleLockService = onToggleLockService,
                    onRequestOverlay = onRequestOverlay,
                    onOpenNotificationAccess = onOpenNotificationAccess,
                    onOpenDefaultHomeSettings = onOpenDefaultHomeSettings
                )
            }
        }
    }
}

private fun formatTime(): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

private fun formatDate(): String =
    SimpleDateFormat("EEEE, d MMMM", Locale("ru")).format(Date())
