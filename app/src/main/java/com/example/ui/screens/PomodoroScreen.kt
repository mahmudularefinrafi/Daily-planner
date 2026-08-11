package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppStrings
import com.example.viewmodel.PlannerViewModel

@Composable
fun PomodoroScreen(viewModel: PlannerViewModel) {
    val mode by viewModel.pomodoroMode.collectAsState()
    val totalSeconds by viewModel.pomodoroTotalSeconds.collectAsState()
    val remainingSeconds by viewModel.pomodoroRemainingSeconds.collectAsState()
    val isRunning by viewModel.isPomodoroRunning.collectAsState()
    val sessions by viewModel.pomodoroSessions.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()

    val progress = remember(remainingSeconds, totalSeconds) {
        if (totalSeconds > 0) remainingSeconds.toFloat() / totalSeconds.toFloat() else 1f
    }
    val animatedProgress by animateFloatAsState(targetValue = progress, label = "TimerProgress")

    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    val timeFormatted = String.format("%02d:%02d", minutes, seconds)

    val localizedMode = when (mode) {
        "Focus" -> AppStrings.get("focus", appLanguage)
        "Short Break" -> AppStrings.get("short_break", appLanguage)
        "Long Break" -> AppStrings.get("long_break", appLanguage)
        else -> mode
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(AppStrings.get("pomodoro_timer", appLanguage), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(AppStrings.get("stay_locked_in", appLanguage), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Spacer(modifier = Modifier.height(20.dp))

            // Mode Selector Segmented Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = mode == "Focus",
                    onClick = { viewModel.setPomodoroMode("Focus", 25) },
                    label = { Text("${AppStrings.get("focus", appLanguage)} 25m") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = mode == "Short Break",
                    onClick = { viewModel.setPomodoroMode("Short Break", 5) },
                    label = { Text("${AppStrings.get("short_break", appLanguage)} 5m") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = mode == "Long Break",
                    onClick = { viewModel.setPomodoroMode("Long Break", 15) },
                    label = { Text("${AppStrings.get("long_break", appLanguage)} 15m") },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Circular Progress Timer View
        Box(
            modifier = Modifier.size(260.dp),
            contentAlignment = Alignment.Center
        ) {
            val strokeWidth = 16.dp
            val primaryColor = MaterialTheme.colorScheme.primary
            val trackColor = MaterialTheme.colorScheme.surfaceVariant

            Canvas(modifier = Modifier.fillMaxSize()) {
                // Background Track Arc
                drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
                )
                // Progress Arc
                drawArc(
                    color = primaryColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(timeFormatted, fontSize = 48.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        localizedMode,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        // Timer Control Buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Reset Button
            IconButton(
                onClick = { viewModel.resetPomodoroTimer() },
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Reset Timer")
            }

            // Play / Pause Primary Button
            FloatingActionButton(
                onClick = { viewModel.togglePomodoroTimer() },
                modifier = Modifier.size(72.dp),
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isRunning) "Pause" else "Start",
                    modifier = Modifier.size(36.dp)
                )
            }

            // Skip Button
            IconButton(
                onClick = { viewModel.resetPomodoroTimer() },
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Icon(Icons.Default.SkipNext, contentDescription = "Skip")
            }
        }

        // Sessions Completed Stats Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 80.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${sessions.size}", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text(AppStrings.get("total_sessions", appLanguage), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Divider(modifier = Modifier.height(30.dp).width(1.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val totalMins = sessions.sumOf { it.durationMinutes }
                    Text("${totalMins}m", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text(AppStrings.get("focused_time", appLanguage), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
