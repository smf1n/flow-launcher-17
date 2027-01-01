package com.flowlauncher17

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.flowlauncher17.data.AppInfo
import com.flowlauncher17.data.AppRepository
import com.flowlauncher17.lockscreen.LockScreenActivity
import com.flowlauncher17.lockscreen.LockScreenService
import com.flowlauncher17.ui.HomeScreen

class MainActivity : ComponentActivity() {

    private var appsState by mutableStateOf<List<AppInfo>>(emptyList())

    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            refreshApps()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        refreshApps()
        registerPackageReceiver()

        setContent {
            HomeScreen(
                apps = appsState,
                onAppClick = { app -> launchApp(app) },
                onOpenLockScreenTest = {
                    startActivity(Intent(this, LockScreenActivity::class.java))
                }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        refreshApps()
    }

    override fun onDestroy() {
        unregisterReceiver(packageReceiver)
        super.onDestroy()
    }

    private fun refreshApps() {
        appsState = AppRepository.loadApps(this)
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
