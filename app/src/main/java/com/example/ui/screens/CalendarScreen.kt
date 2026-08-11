package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TaskEntity
import com.example.ui.components.TaskCardItem
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppStrings
import com.example.viewmodel.PlannerViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CalendarScreen(
    viewModel: PlannerViewModel,
    onEditTask: (TaskEntity) -> Unit,
    onOpenNewTaskModal: () -> Unit
) {
    val allTasks by viewModel.allActiveTasks.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()

    var calendarViewMode by remember { mutableStateOf("Daily") } // Daily, Weekly, Monthly
    val currentCal = remember { mutableStateOf(Calendar.getInstance()) }

    val sdfFull = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    var selectedDateStr by remember { mutableStateOf(sdfFull.format(currentCal.value.time)) }

    val dateTasks = remember(allTasks, selectedDateStr) {
        allTasks.filter { it.dueDate == selectedDateStr }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // View Mode Tab Row
        TabRow(
            selectedTabIndex = when (calendarViewMode) {
                "Weekly" -> 1
                "Monthly" -> 2
                else -> 0
            }
        ) {
            Tab(selected = calendarViewMode == "Daily", onClick = { calendarViewMode = "Daily" }) {
                Text(AppStrings.get("daily_view", appLanguage), modifier = Modifier.padding(vertical = 10.dp), fontWeight = FontWeight.Bold)
            }
            Tab(selected = calendarViewMode == "Weekly", onClick = { calendarViewMode = "Weekly" }) {
                Text(AppStrings.get("weekly_view", appLanguage), modifier = Modifier.padding(vertical = 10.dp), fontWeight = FontWeight.Bold)
            }
            Tab(selected = calendarViewMode == "Monthly", onClick = { calendarViewMode = "Monthly" }) {
                Text(AppStrings.get("monthly_view", appLanguage), modifier = Modifier.padding(vertical = 10.dp), fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Calendar Header Navigation (Month/Year display + arrows)
        val monthYearFormat = remember { SimpleDateFormat("MMMM yyyy", Locale.getDefault()) }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                val cal = currentCal.value.clone() as Calendar
                if (calendarViewMode == "Monthly") cal.add(Calendar.MONTH, -1) else cal.add(Calendar.DAY_OF_YEAR, -7)
                currentCal.value = cal
                selectedDateStr = sdfFull.format(cal.time)
            }) {
                Icon(Icons.Default.ChevronLeft, contentDescription = "Previous")
            }

            Text(
                text = monthYearFormat.format(currentCal.value.time),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            IconButton(onClick = {
                val cal = currentCal.value.clone() as Calendar
                if (calendarViewMode == "Monthly") cal.add(Calendar.MONTH, 1) else cal.add(Calendar.DAY_OF_YEAR, 7)
                currentCal.value = cal
                selectedDateStr = sdfFull.format(cal.time)
            }) {
                Icon(Icons.Default.ChevronRight, contentDescription = "Next")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Calendar Date Grid / Strip
        if (calendarViewMode == "Monthly") {
            // Month Grid View
            val daysInMonth = remember(currentCal.value) {
                val cal = currentCal.value.clone() as Calendar
                cal.set(Calendar.DAY_OF_MONTH, 1)
                val totalDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                val list = mutableListOf<String>()
                for (i in 1..totalDays) {
                    list.add(sdfFull.format(cal.time))
                    cal.add(Calendar.DAY_OF_MONTH, 1)
                }
                list
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(7),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(daysInMonth) { dateStr ->
                    val dayNum = dateStr.takeLast(2)
                    val isSelected = dateStr == selectedDateStr
                    val hasTasks = allTasks.any { it.dueDate == dateStr }

                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isSelected -> MaterialTheme.colorScheme.primary
                                    hasTasks -> MaterialTheme.colorScheme.primaryContainer
                                    else -> Color.Transparent
                                }
                            )
                            .clickable { selectedDateStr = dateStr },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = dayNum,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (isSelected || hasTasks) FontWeight.Bold else FontWeight.Normal,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        } else {
            // 7-Day Row Horizontal Carousel (Daily / Weekly View)
            val weekDays = remember(currentCal.value) {
                val cal = currentCal.value.clone() as Calendar
                cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
                val list = mutableListOf<Date>()
                for (i in 0..6) {
                    list.add(cal.time)
                    cal.add(Calendar.DAY_OF_YEAR, 1)
                }
                list
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(weekDays) { date ->
                    val dateStr = sdfFull.format(date)
                    val isSelected = dateStr == selectedDateStr
                    val dayName = SimpleDateFormat("EEE", Locale.getDefault()).format(date)
                    val dayNum = SimpleDateFormat("d", Locale.getDefault()).format(date)
                    val taskCount = allTasks.count { it.dueDate == dateStr }

                    ElevatedCard(
                        onClick = { selectedDateStr = dateStr },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier.width(64.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                dayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                dayNum,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                            if (taskCount > 0) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) Color.White else MaterialTheme.colorScheme.primary)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Selected Date Header
        val selectedDisplayFormat = remember { SimpleDateFormat("MMMM d, yyyy", Locale.getDefault()) }
        val parsedSelectedDate = remember(selectedDateStr) {
            try { sdfFull.parse(selectedDateStr) } catch (_: Exception) { Date() }
        }

        Text(
            text = "${AppStrings.get("tasks_for", appLanguage)} ${selectedDisplayFormat.format(parsedSelectedDate ?: Date())}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Tasks Scheduled for Selected Date
        if (dateTasks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(AppStrings.get("no_tasks_scheduled_date", appLanguage), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = onOpenNewTaskModal) { Text(AppStrings.get("schedule_task", appLanguage)) }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(dateTasks) { task ->
                    TaskCardItem(
                        task = task,
                        appLanguage = appLanguage,
                        onToggleComplete = { viewModel.toggleTaskCompleted(task) },
                        onEdit = { onEditTask(task) },
                        onDuplicate = { viewModel.duplicateTask(task) },
                        onArchive = { viewModel.archiveTask(task) },
                        onDelete = { viewModel.deleteTask(task) }
                    )
                }
            }
        }
    }
}
