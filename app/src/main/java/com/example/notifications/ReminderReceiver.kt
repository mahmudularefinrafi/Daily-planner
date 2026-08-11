package com.example.notifications

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra(EXTRA_TASK_ID, -1L)
        val title = intent.getStringExtra(EXTRA_TASK_TITLE) ?: "Task Reminder"
        val desc = intent.getStringExtra(EXTRA_TASK_DESC) ?: ""
        val dueDate = intent.getStringExtra(EXTRA_TASK_DUE_DATE) ?: ""
        val category = intent.getStringExtra(EXTRA_TASK_CATEGORY) ?: ""

        when (intent.action) {
            ACTION_TASK_REMINDER -> {
                if (taskId != -1L) {
                    val db = AppDatabase.getDatabase(context)
                    CoroutineScope(Dispatchers.IO).launch {
                        val task = db.taskDao().getTaskById(taskId)
                        if (task != null) {
                            NotificationHelper.triggerNotification(
                                context = context,
                                taskId = taskId,
                                title = task.title,
                                description = task.description,
                                dueDate = task.dueDate,
                                category = task.category
                            )
                        } else {
                            NotificationHelper.triggerNotification(
                                context = context,
                                taskId = taskId,
                                title = title,
                                description = desc,
                                dueDate = dueDate,
                                category = category
                            )
                        }
                    }
                }
            }
            ACTION_MARK_COMPLETE -> {
                if (taskId != -1L) {
                    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                    notificationManager.cancel(taskId.toInt())

                    // Update task status in database
                    val db = AppDatabase.getDatabase(context)
                    CoroutineScope(Dispatchers.IO).launch {
                        val task = db.taskDao().getTaskById(taskId)
                        if (task != null) {
                            db.taskDao().updateTask(
                                task.copy(
                                    isCompleted = true,
                                    completedAt = System.currentTimeMillis()
                                )
                            )
                        }
                    }
                }
            }
            ACTION_SNOOZE -> {
                if (taskId != -1L) {
                    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                    notificationManager.cancel(taskId.toInt())

                    // Schedule snooze for 10 minutes (600,000 ms)
                    val snoozeTime = System.currentTimeMillis() + 10 * 60 * 1000
                    NotificationHelper.scheduleAlarm(
                        context = context,
                        taskId = taskId,
                        title = title,
                        description = desc,
                        triggerAtMillis = snoozeTime,
                        dueDate = dueDate,
                        category = category
                    )
                }
            }
        }
    }

    companion object {
        const val ACTION_TASK_REMINDER = "com.example.planner.ACTION_TASK_REMINDER"
        const val ACTION_MARK_COMPLETE = "com.example.planner.ACTION_MARK_COMPLETE"
        const val ACTION_SNOOZE = "com.example.planner.ACTION_SNOOZE"

        const val EXTRA_TASK_ID = "extra_task_id"
        const val EXTRA_TASK_TITLE = "extra_task_title"
        const val EXTRA_TASK_DESC = "extra_task_desc"
        const val EXTRA_TASK_DUE_DATE = "extra_task_due_date"
        const val EXTRA_TASK_CATEGORY = "extra_task_category"
    }
}
