package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppStrings
import com.example.viewmodel.PlannerViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AnalyticsScreen(viewModel: PlannerViewModel) {
    val tasks by viewModel.allActiveTasks.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val habits by viewModel.habits.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()

    val todayStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, -7)
    val weekAgoStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time) }
    cal.add(Calendar.DAY_OF_YEAR, -23)
    val monthAgoStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time) }

    val completedToday = remember(tasks, todayStr) { tasks.count { it.isCompleted && it.dueDate == todayStr } }
    val completedThisWeek = remember(tasks, weekAgoStr) { tasks.count { it.isCompleted && it.dueDate >= weekAgoStr } }
    val completedThisMonth = remember(tasks, monthAgoStr) { tasks.count { it.isCompleted && it.dueDate >= monthAgoStr } }

    val totalActive = tasks.size
    val totalCompletedAll = tasks.count { it.isCompleted }
    val completionRate = if (totalActive > 0) (totalCompletedAll * 100) / totalActive else 0

    val longestStreak = remember(habits) { habits.maxOfOrNull { it.streakCount } ?: 0 }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(AppStrings.get("analytics_title", appLanguage), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(AppStrings.get("track_progress", appLanguage), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Completion Rate Hero Gauge Card
        item {
            ElevatedCard(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(AppStrings.get("overall_completion_rate", appLanguage), fontWeight = FontWeight.Bold)
                        Icon(Icons.Default.Analytics, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("$completionRate%", fontSize = 42.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))

                    LinearProgressIndicator(
                        progress = { completionRate.toFloat() / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        if (appLanguage == AppLanguage.BANGLA) "মোট $totalActive টি টাস্কের মধ্যে $totalCompletedAll টি সম্পন্ন" else "$totalCompletedAll of $totalActive total tasks completed",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Key Metric Grid Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricCard(
                    title = AppStrings.get("completed_today", appLanguage),
                    value = "$completedToday",
                    icon = Icons.Default.CheckCircle,
                    color = Color(0xFF10B981),
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = AppStrings.get("longest_streak", appLanguage),
                    value = "$longestStreak ${AppStrings.get("days", appLanguage)}",
                    icon = Icons.Default.LocalFireDepartment,
                    color = Color(0xFFF97316),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricCard(
                    title = AppStrings.get("this_week", appLanguage),
                    value = "$completedThisWeek ${AppStrings.get("tasks", appLanguage)}",
                    icon = Icons.Default.Analytics,
                    color = Color(0xFF6366F1),
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = AppStrings.get("this_month", appLanguage),
                    value = "$completedThisMonth ${AppStrings.get("tasks", appLanguage)}",
                    icon = Icons.Default.PieChart,
                    color = Color(0xFF3B82F6),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Category Breakdown Section
        item {
            ElevatedCard(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(AppStrings.get("tasks_by_category", appLanguage), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))

                    categories.forEach { category ->
                        val catTasks = tasks.filter { it.category.equals(category.name, ignoreCase = true) }
                        val catTotal = catTasks.size
                        val catCompleted = catTasks.count { it.isCompleted }
                        val catPercent = if (catTotal > 0) (catCompleted * 100) / catTotal else 0
                        val hexColor = try { Color(android.graphics.Color.parseColor(category.colorHex)) } catch (_: Exception) { MaterialTheme.colorScheme.primary }

                        if (catTotal > 0) {
                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(category.name, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                    Text("$catCompleted/$catTotal ($catPercent%)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { if (catTotal > 0) catCompleted.toFloat() / catTotal else 0f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = hexColor,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
