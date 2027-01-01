package com.flowlauncher17.data

import android.content.Context

data class GridConfig(
    val columns: Int = 4,
    val homeAppLimit: Int = 16,
    val iconSizeDp: Int = 56,
    val cornerRadiusDp: Int = 18,
    val verticalSpacingDp: Int = 12,
    val showLabels: Boolean = true,
    val drawerOpacityPercent: Int = 98
)

object GridPrefs {
    private const val PREFS_NAME = "flow_grid_prefs"

    fun load(context: Context): GridConfig {
        val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return GridConfig(
            columns = p.getInt("columns", 4).coerceIn(3, 6),
            homeAppLimit = p.getInt("home_limit", 16).coerceIn(8, 32),
            iconSizeDp = p.getInt("icon_size", 56).coerceIn(44, 72),
            cornerRadiusDp = p.getInt("corner_radius", 18).coerceIn(10, 28),
            verticalSpacingDp = p.getInt("v_spacing", 12).coerceIn(4, 24),
            showLabels = p.getBoolean("show_labels", true),
            drawerOpacityPercent = p.getInt("drawer_opacity", 98).coerceIn(70, 100)
        )
    }

    fun save(context: Context, config: GridConfig) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putInt("columns", config.columns)
            .putInt("home_limit", config.homeAppLimit)
            .putInt("icon_size", config.iconSizeDp)
            .putInt("corner_radius", config.cornerRadiusDp)
            .putInt("v_spacing", config.verticalSpacingDp)
            .putBoolean("show_labels", config.showLabels)
            .putInt("drawer_opacity", config.drawerOpacityPercent)
            .apply()
    }
}
