package com.flowlauncher17

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.flowlauncher17.data.AppInfo
import com.flowlauncher17.data.AppRepository
import com.flowlauncher17.data.GridConfig
import com.flowlauncher17.data.GridPrefs
import com.flowlauncher17.lockscreen.LockScreenActivity
import com.flowlauncher17.lockscreen.LockScreenService
import com.flowlauncher17.ui.HomeScreen

class MainActivity : ComponentActivity() {

    private var appsState by mutableStateOf<List<AppInfo>>(emptyList())
    private var gridConfigState by mutableStateOf(GridConfig())
    private var lockServiceEnabled by mutableStateOf(false)
    private var hasOverlayPermission by mutableStateOf(false)

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            startLockService()
        }

    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            refreshApps()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        gridConfigState = GridPrefs.load(this)
        refreshStates()
        registerPackageReceiver()

        setContent {
            HomeScreen(
                apps = appsState,
                gridConfig = gridConfigState,
                lockServiceEnabled = lockServiceEnabled,
                hasOverlayPermission = hasOverlayPermission,
                onGridConfigChange = { updated ->
                    gridConfigState = updated
                    GridPrefs.save(this, updated)
                },
                onAppClick = ::launchApp,
                onOpenLockTest = {
                    startActivity(Intent(this, LockScreenActivity::class.java))
                },
                onToggleLockService = { enabled ->
                    if (enabled) requestAndStartLockService() else stopLockService()
                },
                onRequestOverlay = {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    startActivity(intent)
                },
                onOpenNotificationAccess = {
                    startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                },
                onOpenDefaultHomeSettings = {
                    startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
                }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        refreshStates()
    }

    override fun onDestroy() {
        unregisterReceiver(packageReceiver)
        super.onDestroy()
    }

    private fun refreshStates() {
        appsState = AppRepository.loadApps(this)
        hasOverlayPermission = Settings.canDrawOverlays(this)
    }

    private fun refreshApps() {
        appsState = AppRepository.loadApps(this)
    }

    private fun requestAndStartLockService() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        startLockService()
    }

    private fun startLockService() {
        val intent = Intent(this, LockScreenService::class.java)
        ContextCompat.startForegroundService(this, intent)
        lockServiceEnabled = true
    }

    private fun stopLockService() {
        stopService(Intent(this, LockScreenService::class.java))
        lockServiceEnabled = false
    }

    private fun launchApp(app: AppInfo) {
        val intent = packageManager.getLaunchIntentForPackage(app.packageName) ?: return
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
    }

    private fun registerPackageReceiver() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        registerReceiver(packageReceiver, filter)
    }
}
