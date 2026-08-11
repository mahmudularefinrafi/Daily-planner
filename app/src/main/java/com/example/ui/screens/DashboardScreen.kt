package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CategoryEntity
import com.example.data.model.HabitEntity
import com.example.data.model.TaskEntity
import com.example.ui.components.AnimatedCheckmark
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.DashboardTaskItem
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.QuickStatCard
import com.example.ui.components.bounceClick
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppStrings
import com.example.viewmodel.PlannerViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: PlannerViewModel,
    onNavigateToSmartPlanner: () -> Unit,
    onNavigateToTasks: () -> Unit,
    onNavigateToPomodoro: () -> Unit,
    onNavigateToHabits: () -> Unit,
    onEditTask: (TaskEntity) -> Unit,
    onOpenNewTaskModal: () -> Unit
) {
    val context = LocalContext.current
    val tasks by viewModel.allActiveTasks.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val habits by viewModel.habits.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()
    val smartPlannerResult by viewModel.smartPlannerResult.collectAsState()
    val cardStyle by viewModel.cardStyle.collectAsState()
    val dashboardLayout by viewModel.dashboardLayout.collectAsState()

    var viewModeOverride by remember { mutableStateOf<String?>(null) }
    val effectiveLayout = viewModeOverride ?: dashboardLayout

    val todayStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
    val displayDateStr = remember { SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault()).format(Date()) }

    // Time-based greeting
    val greeting = remember(appLanguage) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour in 5..11 -> AppStrings.get("good_morning", appLanguage)
            hour in 12..16 -> AppStrings.get("good_afternoon", appLanguage)
            hour in 17..21 -> AppStrings.get("good_evening", appLanguage)
            else -> AppStrings.get("night_focus", appLanguage)
        }
    }

    val todayTasks = remember(tasks, todayStr) { tasks.filter { it.dueDate == todayStr } }
    val overdueTasks = remember(tasks, todayStr) { tasks.filter { !it.isCompleted && it.dueDate.isNotEmpty() && it.dueDate < todayStr } }
    val completedTodayCount = remember(todayTasks) { todayTasks.count { it.isCompleted } }
    val totalTodayCount = todayTasks.size
    val productivityPercent = if (totalTodayCount > 0) (completedTodayCount * 100) / totalTodayCount else 100

    var triggerConfetti by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Layout View Switcher Chip Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (appLanguage == AppLanguage.BANGLA) "ড্যাশবোর্ড ভিউ" else "Dashboard View",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val modes = listOf(
                            "Standard" to "🥞",
                            "Grid" to "🔲",
                            "Compact" to "📱",
                            "AnalyticsFirst" to "📊"
                        )
                        modes.forEach { (modeKey, iconSymbol) ->
                            val isSelected = effectiveLayout == modeKey
                            Surface(
                                onClick = {
                                    viewModeOverride = modeKey
                                    viewModel.setDashboardLayout(modeKey)
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            ) {
                                Text(
                                    text = iconSymbol,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    fontSize = 12.sp,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // If AnalyticsFirst layout is selected, render stats up front
            if (effectiveLayout == "AnalyticsFirst") {
                item {
                    AnalyticsFirstHeaderCard(
                        productivityPercent = productivityPercent,
                        completedCount = completedTodayCount,
                        totalCount = totalTodayCount,
                        appLanguage = appLanguage,
                        cardStyle = cardStyle
                    )
                }
            }

            // Hero Greeting Banner Card (if not analytics first)
            if (effectiveLayout != "AnalyticsFirst") {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.secondary
                                        )
                                    ),
                                    shape = RoundedCornerShape(24.dp)
                                )
                                .padding(20.dp)
                        ) {
                            Column {
                                Text(
                                    text = displayDateStr,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = greeting,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(14.dp))

                                // Progress Score
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "$productivityPercent% ${AppStrings.get("productivity", appLanguage)}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "$completedTodayCount/$totalTodayCount ${AppStrings.get("tasks_completed_today", appLanguage)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.9f)
                                        )
                                    }
                                    Button(
                                        onClick = onOpenNewTaskModal,
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = MaterialTheme.colorScheme.primary),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(AppStrings.get("new_task", appLanguage), fontWeight = FontWeight.Bold)
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = { if (totalTodayCount > 0) completedTodayCount.toFloat() / totalTodayCount else 1f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = Color.White,
                                    trackColor = Color.White.copy(alpha = 0.3f)
                                )
                            }
                        }
                    }
                }
            }

            // Overdue Tasks Warning Banner
            if (overdueTasks.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "${overdueTasks.size} ${AppStrings.get("overdue_tasks", appLanguage)}",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                    Text(
                                        text = AppStrings.get("tap_to_review_overdue", appLanguage),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }
                            TextButton(onClick = {
                                viewModel.setStatusFilter("Overdue")
                                onNavigateToTasks()
                            }) {
                                Text(AppStrings.get("see_all", appLanguage), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Quick Stats Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickStatCard(
                        title = AppStrings.get("pending", appLanguage),
                        value = "${tasks.count { !it.isCompleted }}",
                        icon = Icons.Default.PendingActions,
                        color = Color(0xFFF59E0B),
                        modifier = Modifier.weight(1f),
                        onClick = {
                            viewModel.setStatusFilter("Pending")
                            onNavigateToTasks()
                        }
                    )
                    QuickStatCard(
                        title = AppStrings.get("focus", appLanguage),
                        value = "Pomodoro",
                        icon = Icons.Default.Timer,
                        color = Color(0xFF10B981),
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToPomodoro
                    )
                    QuickStatCard(
                        title = AppStrings.get("habits", appLanguage),
                        value = "${habits.size}",
                        icon = Icons.Default.SelfImprovement,
                        color = Color(0xFF3B82F6),
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToHabits
                    )
                }
            }

            // AI Smart Planner Banner Card
            item {
                Card(
                    onClick = onNavigateToSmartPlanner,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = AppStrings.get("ai_smart_planner", appLanguage),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    smartPlannerResult?.let { result ->
                                        if (result.overloadDetected) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Surface(
                                                color = MaterialTheme.colorScheme.error,
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = AppStrings.get("overload", appLanguage),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = smartPlannerResult?.suggestions?.firstOrNull()?.reason
                                        ?: AppStrings.get("ai_planner_tagline", appLanguage),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Dynamic Adaptive Task Section Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = AppStrings.get("todays_tasks", appLanguage),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = {
                        viewModel.setStatusFilter("Today")
                        onNavigateToTasks()
                    }) { Text(AppStrings.get("manage", appLanguage)) }
                }
            }

            // Dynamic Content Density Rendering:
            // Low Task Volume (0 tasks): Display 2x2 Interactive Quick Launcher Grid Hub
            if (todayTasks.isEmpty()) {
                item {
                    LowVolumeQuickHub(
                        appLanguage = appLanguage,
                        cardStyle = cardStyle,
                        onGenerate1ClickRoutine = {
                            viewModel.generate1ClickDayRoutine("Student")
                            Toast.makeText(
                                context,
                                AppStrings.get("routine_applied_success", appLanguage),
                                Toast.LENGTH_LONG
                            ).show()
                        },
                        onNavigateToSmartPlanner = onNavigateToSmartPlanner,
                        onNavigateToPomodoro = onNavigateToPomodoro,
                        onNavigateToHabits = onNavigateToHabits
                    )
                }
            } else if (effectiveLayout == "Grid" || (effectiveLayout == "Standard" && todayTasks.size >= 4)) {
                // Render Tasks in a clean 2-Column Responsive Grid Layout
                val taskPairs = todayTasks.chunked(2)
                items(taskPairs) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GridDashboardTaskCard(
                            task = pair[0],
                            cardStyle = cardStyle,
                            appLanguage = appLanguage,
                            onToggleComplete = {
                                if (!pair[0].isCompleted) triggerConfetti = true
                                viewModel.toggleTaskCompleted(pair[0])
                            },
                            onEdit = { onEditTask(pair[0]) },
                            modifier = Modifier.weight(1f)
                        )
                        if (pair.size > 1) {
                            GridDashboardTaskCard(
                                task = pair[1],
                                cardStyle = cardStyle,
                                appLanguage = appLanguage,
                                onToggleComplete = {
                                    if (!pair[1].isCompleted) triggerConfetti = true
                                    viewModel.toggleTaskCompleted(pair[1])
                                },
                                onEdit = { onEditTask(pair[1]) },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                // Standard Single Column List Layout
                items(todayTasks) { task ->
                    DashboardTaskItem(
                        task = task,
                        appLanguage = appLanguage,
                        onToggleComplete = {
                            if (!task.isCompleted) {
                                triggerConfetti = true
                            }
                            viewModel.toggleTaskCompleted(task)
                        },
                        onEdit = { onEditTask(task) }
                    )
                }
            }

            // Category Horizontal Row
            item {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(AppStrings.get("categories", appLanguage), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        TextButton(onClick = onNavigateToTasks) { Text(AppStrings.get("see_all", appLanguage)) }
                    }
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(categories) { category ->
                            val taskCount = tasks.count { it.category.equals(category.name, ignoreCase = true) && !it.isCompleted }
                            val hexColor = try { Color(android.graphics.Color.parseColor(category.colorHex)) } catch (e: Exception) { MaterialTheme.colorScheme.primary }

                            ElevatedCard(
                                onClick = {
                                    viewModel.setCategoryFilter(category.name)
                                    onNavigateToTasks()
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.width(130.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(hexColor.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Folder, contentDescription = null, tint = hexColor, modifier = Modifier.size(18.dp))
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(category.name, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("$taskCount ${AppStrings.get("tasks", appLanguage).lowercase()}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }

        ConfettiOverlay(
            trigger = triggerConfetti,
            onFinished = { triggerConfetti = false }
        )
    }
}

@Composable
fun GridDashboardTaskCard(
    task: TaskEntity,
    cardStyle: String,
    appLanguage: AppLanguage,
    onToggleComplete: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tagColor = try { Color(android.graphics.Color.parseColor(task.colorLabel)) } catch (e: Exception) { MaterialTheme.colorScheme.primary }

    GlassmorphicCard(
        onClick = onEdit,
        shape = RoundedCornerShape(16.dp),
        cardStyle = cardStyle,
        elevation = 3.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = tagColor.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = task.category.ifEmpty { "General" },
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = tagColor,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                AnimatedCheckmark(
                    checked = task.isCompleted,
                    onCheckedChange = { onToggleComplete() },
                    checkColor = tagColor
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = task.title,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.bodyMedium,
                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                color = if (task.isCompleted) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (task.dueTime.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = task.dueTime,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun LowVolumeQuickHub(
    appLanguage: AppLanguage,
    cardStyle: String,
    onGenerate1ClickRoutine: () -> Unit,
    onNavigateToSmartPlanner: () -> Unit,
    onNavigateToPomodoro: () -> Unit,
    onNavigateToHabits: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = AppStrings.get("quick_launch_tools", appLanguage),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "4 ${AppStrings.get("quick_actions", appLanguage)}",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 2x2 Grid of Quick Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Card 1: 1-Click Routine
            GlassmorphicCard(
                onClick = onGenerate1ClickRoutine,
                shape = RoundedCornerShape(18.dp),
                cardStyle = cardStyle,
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981).copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        AppStrings.get("smart_routine_launcher", appLanguage),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        AppStrings.get("smart_routine_desc", appLanguage),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Card 2: AI Assistant
            GlassmorphicCard(
                onClick = onNavigateToSmartPlanner,
                shape = RoundedCornerShape(18.dp),
                cardStyle = cardStyle,
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFA855F7).copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFFA855F7), modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        AppStrings.get("smart_ai_insights", appLanguage),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        AppStrings.get("smart_ai_desc", appLanguage),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Card 3: Pomodoro Focus
            GlassmorphicCard(
                onClick = onNavigateToPomodoro,
                shape = RoundedCornerShape(18.dp),
                cardStyle = cardStyle,
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF59E0B).copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        AppStrings.get("focus_session", appLanguage),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        AppStrings.get("focus_session_desc", appLanguage),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Card 4: Habit Check-In
            GlassmorphicCard(
                onClick = onNavigateToHabits,
                shape = RoundedCornerShape(18.dp),
                cardStyle = cardStyle,
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF3B82F6).copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.SelfImprovement, contentDescription = null, tint = Color(0xFF3B82F6), modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        AppStrings.get("habit_checkin", appLanguage),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        AppStrings.get("habit_checkin_desc", appLanguage),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun AnalyticsFirstHeaderCard(
    productivityPercent: Int,
    completedCount: Int,
    totalCount: Int,
    appLanguage: AppLanguage,
    cardStyle: String
) {
    GlassmorphicCard(
        shape = RoundedCornerShape(22.dp),
        cardStyle = cardStyle,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "📊 ${AppStrings.get("productivity", appLanguage)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$productivityPercent%",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "$completedCount/$totalCount ${AppStrings.get("tasks_completed_today", appLanguage)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(64.dp)
            ) {
                CircularProgressIndicator(
                    progress = { if (totalCount > 0) completedCount.toFloat() / totalCount else 1f },
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primaryContainer,
                    strokeWidth = 7.dp
                )
                Icon(
                    Icons.Default.TrendingUp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
