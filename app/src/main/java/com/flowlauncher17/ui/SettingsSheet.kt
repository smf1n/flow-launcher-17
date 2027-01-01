package com.flowlauncher17.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowlauncher17.data.GridConfig
import kotlin.math.roundToInt

@Composable
fun SettingsSheet(
    gridConfig: GridConfig,
    lockServiceEnabled: Boolean,
    hasOverlayPermission: Boolean,
    onGridConfigChange: (GridConfig) -> Unit,
    onToggleLockService: (Boolean) -> Unit,
    onRequestOverlay: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onOpenDefaultHomeSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .background(Color(0xF810131A))
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.14f),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            )
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Настройки Flow Launcher",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )

        Text("Колонок: ${gridConfig.columns}", color = Color.White, fontSize = 13.sp)
        Slider(
            value = gridConfig.columns.toFloat(),
            onValueChange = { onGridConfigChange(gridConfig.copy(columns = it.roundToInt())) },
            valueRange = 3f..6f,
            steps = 2
        )

        Text("Иконок на столе: ${gridConfig.homeAppLimit}", color = Color.White, fontSize = 13.sp)
        Slider(
            value = gridConfig.homeAppLimit.toFloat(),
            onValueChange = { onGridConfigChange(gridConfig.copy(homeAppLimit = it.roundToInt())) },
            valueRange = 8f..32f
        )

        Text("Размер иконки: ${gridConfig.iconSizeDp} dp", color = Color.White, fontSize = 13.sp)
        Slider(
            value = gridConfig.iconSizeDp.toFloat(),
            onValueChange = { onGridConfigChange(gridConfig.copy(iconSizeDp = it.roundToInt())) },
            valueRange = 44f..72f
        )

        Text("Скругление: ${gridConfig.cornerRadiusDp} dp", color = Color.White, fontSize = 13.sp)
        Slider(
            value = gridConfig.cornerRadiusDp.toFloat(),
            onValueChange = { onGridConfigChange(gridConfig.copy(cornerRadiusDp = it.roundToInt())) },
            valueRange = 10f..28f
        )

        Text("Плотность фона меню: ${gridConfig.drawerOpacityPercent}%", color = Color.White, fontSize = 13.sp)
        Slider(
            value = gridConfig.drawerOpacityPercent.toFloat(),
            onValueChange = { onGridConfigChange(gridConfig.copy(drawerOpacityPercent = it.roundToInt())) },
            valueRange = 70f..100f
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Подписи под иконками", color = Color.White, fontSize = 14.sp)
            Switch(
                checked = gridConfig.showLabels,
                onCheckedChange = { onGridConfigChange(gridConfig.copy(showLabels = it)) }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Сервис экрана блокировки", color = Color.White, fontSize = 14.sp)
                Text(
                    "Запускает LockScreenActivity при включении экрана",
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 12.sp
                )
            }
            Switch(checked = lockServiceEnabled, onCheckedChange = onToggleLockService)
        }

        Button(onClick = onRequestOverlay, modifier = Modifier.fillMaxWidth()) {
            Text(
                if (hasOverlayPermission) "Поверх других окон: выдано"
                else "Выдать разрешение поверх окон"
            )
        }

        Button(onClick = onOpenNotificationAccess, modifier = Modifier.fillMaxWidth()) {
            Text("Открыть доступ к уведомлениям")
        }

        Button(onClick = onOpenDefaultHomeSettings, modifier = Modifier.fillMaxWidth()) {
            Text("Выбрать лаунчер по умолчанию")
        }
    }
}
