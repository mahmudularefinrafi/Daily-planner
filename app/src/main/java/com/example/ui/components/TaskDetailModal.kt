package com.example.ui.components

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CategoryEntity
import com.example.data.model.TaskEntity
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppStrings
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailModal(
    taskToEdit: TaskEntity? = null,
    categories: List<CategoryEntity>,
    appLanguage: AppLanguage = AppLanguage.ENGLISH,
    onDismiss: () -> Unit,
    onSaveTask: (
        id: Long,
        title: String,
        description: String,
        category: String,
        priority: String,
        dueDate: String,
        dueTime: String,
        reminderTime: Long?,
        repeatOption: String,
        notes: String,
        colorLabel: String
    ) -> Unit
) {
    val context = LocalContext.current
    val calendar = Calendar.getInstance()

    var title by remember { mutableStateOf(taskToEdit?.title ?: "") }
    var description by remember { mutableStateOf(taskToEdit?.description ?: "") }
    var category by remember { mutableStateOf(taskToEdit?.category ?: (categories.firstOrNull()?.name ?: "Personal")) }
    var priority by remember { mutableStateOf(taskToEdit?.priority ?: "Medium") }
    var dueDate by remember { mutableStateOf(taskToEdit?.dueDate ?: SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())) }
    var dueTime by remember { mutableStateOf(taskToEdit?.dueTime ?: "09:00") }
    var reminderTime by remember { mutableStateOf<Long?>(taskToEdit?.reminderTime) }
    var repeatOption by remember { mutableStateOf(taskToEdit?.repeatOption ?: "None") }
    var notes by remember { mutableStateOf(taskToEdit?.notes ?: "") }
    var colorLabel by remember { mutableStateOf(taskToEdit?.colorLabel ?: "#4F46E5") }

    var categoryDropdownExpanded by remember { mutableStateOf(false) }
    var repeatDropdownExpanded by remember { mutableStateOf(false) }

    val colorOptions = listOf("#4F46E5", "#10B981", "#F59E0B", "#EF4444", "#8B5CF6", "#EC4899", "#14B8A6")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (taskToEdit == null) AppStrings.get("new_task", appLanguage) else AppStrings.get("edit_task", appLanguage),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            // Title Input
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(AppStrings.get("task_title", appLanguage)) },
                placeholder = { Text(if (appLanguage == AppLanguage.BANGLA) "যেমন: প্রোজেক্ট জমা দেওয়া" else "e.g., Complete project proposal") },
                leadingIcon = { Icon(Icons.Default.TaskAlt, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // Description Input
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(AppStrings.get("description", appLanguage)) },
                placeholder = { Text(if (appLanguage == AppLanguage.BANGLA) "বিস্তারিত নোট ও লিংক যুক্ত করুন..." else "Add details, links, or notes...") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(12.dp)
            )

            // Category & Repeat Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Category Picker
                ExposedDropdownMenuBox(
                    expanded = categoryDropdownExpanded,
                    onExpandedChange = { categoryDropdownExpanded = !categoryDropdownExpanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(AppStrings.get("categories", appLanguage)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryDropdownExpanded) },
                        modifier = Modifier.menuAnchor(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = categoryDropdownExpanded,
                        onDismissRequest = { categoryDropdownExpanded = false }
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.name) },
                                onClick = {
                                    category = cat.name
                                    categoryDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Repeat Picker
                ExposedDropdownMenuBox(
                    expanded = repeatDropdownExpanded,
                    onExpandedChange = { repeatDropdownExpanded = !repeatDropdownExpanded },
                    modifier = Modifier.weight(1f)
                ) {
                    val repeatLabel = when (repeatOption) {
                        "Daily" -> AppStrings.get("daily", appLanguage)
                        "Weekly" -> AppStrings.get("weekly", appLanguage)
                        "Monthly" -> AppStrings.get("monthly", appLanguage)
                        "Yearly" -> AppStrings.get("yearly", appLanguage)
                        else -> AppStrings.get("none", appLanguage)
                    }
                    OutlinedTextField(
                        value = repeatLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(AppStrings.get("repeat", appLanguage)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = repeatDropdownExpanded) },
                        modifier = Modifier.menuAnchor(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = repeatDropdownExpanded,
                        onDismissRequest = { repeatDropdownExpanded = false }
                    ) {
                        listOf("None", "Daily", "Weekly", "Monthly", "Yearly").forEach { rep ->
                            val repItemLabel = when (rep) {
                                "Daily" -> AppStrings.get("daily", appLanguage)
                                "Weekly" -> AppStrings.get("weekly", appLanguage)
                                "Monthly" -> AppStrings.get("monthly", appLanguage)
                                "Yearly" -> AppStrings.get("yearly", appLanguage)
                                else -> AppStrings.get("none", appLanguage)
                            }
                            DropdownMenuItem(
                                text = { Text(repItemLabel) },
                                onClick = {
                                    repeatOption = rep
                                    repeatDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Priority Selection
            Column {
                Text(AppStrings.get("priority", appLanguage), style = MaterialTheme.typography.labelMedium)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("High", "Medium", "Low").forEach { p ->
                        val isSelected = priority == p
                        val pColor = when (p) {
                            "High" -> Color(0xFFEF4444)
                            "Medium" -> Color(0xFFF59E0B)
                            else -> Color(0xFF3B82F6)
                        }
                        val pLabel = when (p) {
                            "High" -> AppStrings.get("high", appLanguage)
                            "Medium" -> AppStrings.get("medium", appLanguage)
                            else -> AppStrings.get("low", appLanguage)
                        }
                        FilterChip(
                            selected = isSelected,
                            onClick = { priority = p },
                            label = { Text(pLabel, color = if (isSelected) Color.White else pColor) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = pColor
                            )
                        )
                    }
                }
            }

            // Date & Time Picker Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Date Picker Button
                OutlinedButton(
                    onClick = {
                        val parts = dueDate.split("-")
                        val year = parts.getOrNull(0)?.toIntOrNull() ?: calendar.get(Calendar.YEAR)
                        val month = (parts.getOrNull(1)?.toIntOrNull() ?: (calendar.get(Calendar.MONTH) + 1)) - 1
                        val day = parts.getOrNull(2)?.toIntOrNull() ?: calendar.get(Calendar.DAY_OF_MONTH)

                        DatePickerDialog(context, { _, y, m, d ->
                            dueDate = String.format("%04d-%02d-%02d", y, m + 1, d)
                        }, year, month, day).show()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Event, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(dueDate.ifEmpty { AppStrings.get("due_date", appLanguage) })
                }

                // Time Picker Button
                OutlinedButton(
                    onClick = {
                        val parts = dueTime.split(":")
                        val hour = parts.getOrNull(0)?.toIntOrNull() ?: 9
                        val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0

                        TimePickerDialog(context, { _, h, m ->
                            dueTime = String.format("%02d:%02d", h, m)
                            // Auto setup reminderTime
                            try {
                                val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                                val reminderDate = sdf.parse("$dueDate $dueTime")
                                if (reminderDate != null) {
                                    reminderTime = reminderDate.time
                                }
                            } catch (_: Exception) {}
                        }, hour, minute, true).show()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(dueTime.ifEmpty { AppStrings.get("due_time", appLanguage) })
                }
            }

            // Notes Section
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(AppStrings.get("extra_notes", appLanguage)) },
                placeholder = { Text(if (appLanguage == AppLanguage.BANGLA) "অন্যান্য বিশেষ তথ্য..." else "Any extra instructions...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // Save Button
            Button(
                onClick = {
                    onSaveTask(
                        taskToEdit?.id ?: 0L,
                        title,
                        description,
                        category,
                        priority,
                        dueDate,
                        dueTime,
                        reminderTime,
                        repeatOption,
                        notes,
                        colorLabel
                    )
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(AppStrings.get("save_task", appLanguage), fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
