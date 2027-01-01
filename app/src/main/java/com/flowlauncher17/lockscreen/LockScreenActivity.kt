package com.flowlauncher17.lockscreen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private data class LockPreset(
    val name: String,
    val gradient: List<Color>,
    val accent: Color
)

class LockScreenActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LockScreenContent(onUnlock = { finish() })
        }
    }
}

@Composable
private fun LockScreenContent(onUnlock: () -> Unit) {
    val presets = remember {
        listOf(
            LockPreset(
                name = "Flux Aurora",
                gradient = listOf(Color(0xFF0A1020), Color(0xFF16324F), Color(0xFF0B121D)),
                accent = Color(0xFF7DD3FC)
            ),
            LockPreset(
                name = "Obsidian Glass",
                gradient = listOf(Color(0xFF090A0D), Color(0xFF1F232D), Color(0xFF090A0D)),
                accent = Color(0xFFE2E8F0)
            ),
            LockPreset(
                name = "Amber Flow",
                gradient = listOf(Color(0xFF1B100D), Color(0xFF4A2518), Color(0xFF120C0A)),
                accent = Color(0xFFFBBF24)
            )
        )
    }

    var presetIndex by remember { mutableIntStateOf(0) }
    val currentPreset = presets[presetIndex]

    var clockText by remember { mutableStateOf(formatLockTime()) }
    var dateText by remember { mutableStateOf(formatLockDate()) }

    LaunchedEffect(Unit) {
        while (true) {
            clockText = formatLockTime()
            dateText = formatLockDate()
            delay(15_000L)
        }
    }

    val offsetY = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .offset { IntOffset(0, offsetY.value.roundToInt()) }
            .background(Brush.verticalGradient(currentPreset.gradient))
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onVerticalDrag = { _, dragAmount ->
                        val next = (offsetY.value + dragAmount).coerceAtMost(0f)
                        scope.launch { offsetY.snapTo(next) }
                    },
                    onDragEnd = {
                        scope.launch {
                            if (offsetY.value < -260f) {
                                offsetY.animateTo(-1400f)
                                onUnlock()
                            } else {
                                offsetY.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )
                            }
                        }
                    }
                )
            }
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(28.dp))
            Text(dateText, color = Color.White.copy(alpha = 0.82f), fontSize = 15.sp)
            Text(
                text = clockText,
                color = Color.White,
                fontSize = 84.sp,
                fontWeight = FontWeight.ExtraLight,
                letterSpacing = (-2).sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(
                        width = 1.dp,
                        color = currentPreset.accent.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Fluid Cloud · ${currentPreset.name}",
                        color = currentPreset.accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Свайпни вверх для разблокировки · выбери тему ниже",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                presets.forEachIndexed { index, item ->
                    val selected = index == presetIndex
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(
                                if (selected) currentPreset.accent.copy(alpha = 0.25f)
                                else Color.White.copy(alpha = 0.08f)
                            )
                            .border(
                                width = 1.dp,
                                color = if (selected) currentPreset.accent else Color.White.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(50.dp)
                            )
                            .clickable { presetIndex = index }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(item.name, color = Color.White, fontSize = 11.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Text("↑ Проведите вверх для разблокировки", color = Color.White.copy(alpha = 0.72f), fontSize = 13.sp)
        }
    }
}

private fun formatLockTime(): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

private fun formatLockDate(): String =
    SimpleDateFormat("d MMMM, EEEE", Locale("ru")).format(Date())
