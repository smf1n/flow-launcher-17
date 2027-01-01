package com.flowlauncher17.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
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

@Composable
fun SettingsSheet(
    lockServiceEnabled: Boolean,
    hasOverlayPermission: Boolean,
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
            .background(Color(0xF010131A))
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.14f),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            )
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Настройки Flow Launcher",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )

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
