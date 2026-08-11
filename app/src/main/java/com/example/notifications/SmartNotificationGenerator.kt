package com.example.notifications

import com.example.data.model.TaskEntity
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

data class SmartNotificationContent(
    val title: String,
    val message: String
)

object SmartNotificationGenerator {

    fun generate(
        title: String,
        description: String = "",
        dueDate: String = "",
        category: String = "",
        priority: String = "Medium"
    ): SmartNotificationContent {
        val lowerTitle = title.lowercase(Locale.getDefault())
        val lowerDesc = description.lowercase(Locale.getDefault())
        val lowerCategory = category.lowercase(Locale.getDefault())
        val fullText = "$lowerTitle $lowerDesc $lowerCategory"

        // Calculate Days Remaining if dueDate is provided (YYYY-MM-DD)
        var daysRemaining: Long? = null
        if (dueDate.isNotBlank()) {
            try {
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val due = sdf.parse(dueDate)
                if (due != null) {
                    val todayCal = Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    val dueCal = Calendar.getInstance().apply {
                        time = due
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    val diffMillis = dueCal.timeInMillis - todayCal.timeInMillis
                    daysRemaining = TimeUnit.MILLISECONDS.toDays(diffMillis).coerceAtLeast(0)
                }
            } catch (_: Exception) {}
        }

        val isStudyOrExam = fullText.contains("study") || fullText.contains("exam") ||
                fullText.contains("test") || fullText.contains("quiz") ||
                fullText.contains("physics") || fullText.contains("math") ||
                fullText.contains("chemistry") || fullText.contains("biology") ||
                fullText.contains("course") || lowerCategory.contains("education")

        val isWorkOrProject = fullText.contains("meeting") || fullText.contains("project") ||
                fullText.contains("submission") || fullText.contains("presentation") ||
                fullText.contains("office") || lowerCategory.contains("work")

        val isFitness = fullText.contains("gym") || fullText.contains("workout") ||
                fullText.contains("run") || fullText.contains("exercise") ||
                lowerCategory.contains("health")

        val daysStr = when (daysRemaining) {
            0L -> "today"
            1L -> "in 1 day"
            null -> ""
            else -> "in $daysRemaining days"
        }

        // 1. Study / Exam case
        if (isStudyOrExam) {
            val subjectName = when {
                lowerTitle.contains("physics") -> "Physics exam"
                lowerTitle.contains("math") -> "Math exam"
                lowerTitle.contains("chemistry") -> "Chemistry exam"
                lowerTitle.contains("exam") -> title
                lowerTitle.contains("study") && !lowerTitle.contains("exam") -> "$title"
                else -> title
            }

            return when {
                daysRemaining != null && daysRemaining > 0 -> {
                    SmartNotificationContent(
                        title = "📚 $subjectName in $daysRemaining days. Start studying now.",
                        message = description.ifBlank { "Start studying now to stay ahead and ace your exam!" }
                    )
                }
                daysRemaining == 0L -> {
                    SmartNotificationContent(
                        title = "📝 $subjectName is TODAY!",
                        message = description.ifBlank { "Good luck! Review your key notes and stay confident." }
                    )
                }
                else -> {
                    SmartNotificationContent(
                        title = "📚 $title. Start studying now.",
                        message = description.ifBlank { "Consistency is key to mastering this subject!" }
                    )
                }
            }
        }

        // 2. Work / Project / Submission
        if (isWorkOrProject) {
            return when {
                daysRemaining != null && daysRemaining > 0 -> {
                    SmartNotificationContent(
                        title = "💼 $title $daysStr.",
                        message = description.ifBlank { "Prepare your slides and project deliverables early." }
                    )
                }
                daysRemaining == 0L -> {
                    SmartNotificationContent(
                        title = "🚀 $title is TODAY!",
                        message = description.ifBlank { "Stay focused and present your best work today!" }
                    )
                }
                else -> {
                    SmartNotificationContent(
                        title = "🎯 $title",
                        message = description.ifBlank { "Time to make progress on your project goals." }
                    )
                }
            }
        }

        // 3. Fitness
        if (isFitness) {
            return SmartNotificationContent(
                title = "💪 Time for $title!",
                message = description.ifBlank { "Stay active and boost your energy levels today!" }
            )
        }

        // 4. Default / Generic fallback
        return when {
            daysRemaining != null && daysRemaining > 0 -> {
                SmartNotificationContent(
                    title = "📌 $title $daysStr.",
                    message = description.ifBlank { "Start working on this early to avoid a last-minute rush." }
                )
            }
            daysRemaining == 0L -> {
                SmartNotificationContent(
                    title = "⏰ $title is scheduled for today!",
                    message = description.ifBlank { "You have this task planned for today. Focus and complete it now!" }
                )
            }
            else -> {
                SmartNotificationContent(
                    title = "📌 $title",
                    message = description.ifBlank { "Time to take action on your task." }
                )
            }
        }
    }

    fun fromTask(task: TaskEntity): SmartNotificationContent {
        return generate(
            title = task.title,
            description = task.description,
            dueDate = task.dueDate,
            category = task.category,
            priority = task.priority
        )
    }
}
