package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val category: String = "Personal",
    val priority: String = "Medium", // High, Medium, Low
    val dueDate: String = "", // YYYY-MM-DD
    val dueTime: String = "", // HH:mm
    val reminderTime: Long? = null, // epoch millis
    val repeatOption: String = "None", // None, Daily, Weekly, Monthly, Yearly
    val notes: String = "",
    val colorLabel: String = "#4F46E5",
    val isCompleted: Boolean = false,
    val completedAt: Long? = null,
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
