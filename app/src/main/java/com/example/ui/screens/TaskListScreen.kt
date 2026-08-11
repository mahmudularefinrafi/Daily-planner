package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.TaskEntity
import com.example.ui.components.AnimatedCheckmark
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.TaskCardItem
import com.example.ui.components.bounceClick
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppStrings
import com.example.viewmodel.PlannerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(
    viewModel: PlannerViewModel,
    onEditTask: (TaskEntity) -> Unit,
    onOpenNewTaskModal: () -> Unit,
    onOpenAddCategoryModal: () -> Unit
) {
    val tasks by viewModel.filteredTasks.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategoryFilter by viewModel.selectedCategoryFilter.collectAsState()
    val selectedPriorityFilter by viewModel.selectedPriorityFilter.collectAsState()
    val selectedStatusFilter by viewModel.selectedStatusFilter.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val lastDeletedTask by viewModel.lastDeletedTask.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()

    val statusKeys = listOf("All", "Today", "Tomorrow", "This Week", "Overdue", "Pending", "Completed")
    var triggerConfetti by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Search Bar Input with Smart Search Trigger
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = { Text(AppStrings.get("search_anything", appLanguage)) },
                leadingIcon = {
                    IconButton(onClick = { viewModel.toggleSmartSearchModal(true) }) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "Smart Search", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = { viewModel.toggleSmartSearchModal(true) },
                modifier = Modifier
                    .size(52.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(16.dp))
            ) {
                Icon(
                    Icons.Default.Search,
                    contentDescription = AppStrings.get("smart_search", appLanguage),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Status Filter Horizontal Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(statusKeys) { statusKey ->
                val isSelected = selectedStatusFilter == statusKey
                val localizedLabel = when (statusKey) {
                    "All" -> AppStrings.get("all", appLanguage)
                    "Today" -> AppStrings.get("today", appLanguage)
                    "Tomorrow" -> AppStrings.get("tomorrow", appLanguage)
                    "This Week" -> AppStrings.get("this_week", appLanguage)
                    "Overdue" -> AppStrings.get("overdue", appLanguage)
                    "Pending" -> AppStrings.get("pending", appLanguage)
                    "Completed" -> AppStrings.get("completed", appLanguage)
                    else -> statusKey
                }
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.setStatusFilter(statusKey) },
                    label = { Text(localizedLabel) },
                    leadingIcon = if (isSelected) {
                        { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    } else null
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Category & Priority Filter Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                item {
                    AssistChip(
                        onClick = { viewModel.setCategoryFilter(null) },
                        label = { Text(AppStrings.get("all_categories", appLanguage)) },
                        leadingIcon = if (selectedCategoryFilter == null) {
                            { Icon(Icons.Default.FilterList, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null
                    )
                }
                items(categories) { cat ->
                    val isCatSelected = selectedCategoryFilter == cat.name
                    FilterChip(
                        selected = isCatSelected,
                        onClick = {
                            viewModel.setCategoryFilter(if (isCatSelected) null else cat.name)
                        },
                        label = { Text(cat.name) }
                    )
                }
            }
            IconButton(onClick = onOpenAddCategoryModal) {
                Icon(Icons.Default.CreateNewFolder, contentDescription = "Add Category", tint = MaterialTheme.colorScheme.primary)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Undo Deleted Task Notification Bar
        AnimatedVisibility(visible = lastDeletedTask != null) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.inverseSurface)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(AppStrings.get("task_deleted", appLanguage), color = MaterialTheme.colorScheme.inverseOnSurface)
                    TextButton(onClick = { viewModel.restoreLastDeletedTask() }) {
                        Text(AppStrings.get("undo", appLanguage), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.inversePrimary)
                    }
                }
            }
        }

        // Tasks List
        if (tasks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.FormatListBulleted, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(AppStrings.get("no_tasks_found", appLanguage), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(AppStrings.get("tap_plus_clear_filters", appLanguage), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(tasks, key = { it.id }) { task ->
                    TaskCardItem(
                        task = task,
                        appLanguage = appLanguage,
                        onToggleComplete = {
                            if (!task.isCompleted) {
                                triggerConfetti = true
                            }
                            viewModel.toggleTaskCompleted(task)
                        },
                        onEdit = { onEditTask(task) },
                        onDuplicate = { viewModel.duplicateTask(task) },
                        onArchive = { viewModel.archiveTask(task) },
                        onDelete = { viewModel.deleteTask(task) }
                    )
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
