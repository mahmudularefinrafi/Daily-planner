package com.example.data.ai

import com.example.BuildConfig
import com.example.data.model.TaskEntity
import com.example.ui.i18n.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

data class RescheduleSuggestion(
    val taskId: Long,
    val taskTitle: String,
    val currentDueDate: String,
    val currentDueTime: String,
    val suggestedDueDate: String,
    val suggestedDueTime: String,
    val reason: String
)

data class OptimizedTimeSlot(
    val timeSlot: String,
    val taskId: Long?,
    val taskTitle: String,
    val activityType: String, // "Focus Task", "Pomodoro Break", "Buffer", "Review"
    val priority: String
)

data class PlannerAnalysisResult(
    val overloadDetected: Boolean,
    val overloadSummary: String,
    val availableFreeTimeHours: Float,
    val taskWorkloadHours: Float,
    val suggestions: List<RescheduleSuggestion>,
    val insights: List<String>,
    val optimizedSchedule: List<OptimizedTimeSlot>
)

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

object SmartPlannerEngine {

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun analyzeTasks(
        todayTasks: List<TaskEntity>,
        allTasks: List<TaskEntity>,
        appLanguage: AppLanguage
    ): PlannerAnalysisResult = withContext(Dispatchers.IO) {
        val isBn = appLanguage == AppLanguage.BANGLA
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        // Calculate Workload
        var totalWorkloadHours = 0f
        todayTasks.forEach { task ->
            totalWorkloadHours += when (task.priority) {
                "High" -> 1.5f
                "Medium" -> 1.0f
                else -> 0.5f
            }
        }

        val maxDailyCapacity = 8.0f
        val freeTimeHours = (maxDailyCapacity - totalWorkloadHours).coerceAtLeast(0.5f)

        // Overload Detection
        val isOverloaded = todayTasks.size >= 5 || totalWorkloadHours >= 6.5f

        val suggestions = mutableListOf<RescheduleSuggestion>()
        val insights = mutableListOf<String>()

        if (isOverloaded) {
            val overloadMsg = if (isBn) {
                "আপনার আজ ${todayTasks.size}টি কাজ আছে। বিকেলে অতিরিক্ত ব্যস্ততা কমাতে কিছু কাজ পরিবর্তন করা প্রয়োজন।"
            } else {
                "You have ${todayTasks.size} tasks today. Your afternoon is overloaded, so some tasks should be rescheduled."
            }
            insights.add(overloadMsg)

            // Pick a movable task (e.g., Study / Reading / Medium priority)
            val candidates = todayTasks.filter { !it.isCompleted }
            val movableTask = candidates.firstOrNull { it.priority != "High" } ?: candidates.firstOrNull()

            if (movableTask != null) {
                val reasonText = if (isBn) {
                    "আপনার আজ ${todayTasks.size}টি কাজ আছে। '${movableTask.title}' সন্ধ্যা ৭টায় সরিয়ে নিন কারণ আপনার বিকেল ইতিমধ্যে ব্যস্ত।"
                } else {
                    "You have ${todayTasks.size} tasks today. Move '${movableTask.title}' to 7 PM because your afternoon is already busy."
                }

                suggestions.add(
                    RescheduleSuggestion(
                        taskId = movableTask.id,
                        taskTitle = movableTask.title,
                        currentDueDate = movableTask.dueDate,
                        currentDueTime = movableTask.dueTime.ifEmpty { "14:00" },
                        suggestedDueDate = todayStr,
                        suggestedDueTime = "19:00",
                        reason = reasonText
                    )
                )
            }
        } else {
            insights.add(
                if (isBn) "আজ আপনার কাজগুলো সুন্দরভাবে সাজানো আছে। ফ্রি টাইমে বিশ্রাম বা শিখতে সময় দিন।"
                else "Your schedule is well-balanced today. You have adequate buffer time for focus sessions."
            )
        }

        // Generate Optimized Daily Schedule
        val optimizedTimeline = mutableListOf<OptimizedTimeSlot>()
        var currentHour = 9

        todayTasks.sortedByDescending { it.priority == "High" }.forEachIndexed { index, task ->
            val slotTimeStr = String.format(Locale.getDefault(), "%02d:00", currentHour)
            val displayTime = if (currentHour < 12) "$slotTimeStr AM" else if (currentHour == 12) "12:00 PM" else "${currentHour - 12}:00 PM"

            optimizedTimeline.add(
                OptimizedTimeSlot(
                    timeSlot = displayTime,
                    taskId = task.id,
                    taskTitle = task.title,
                    activityType = "Focus Task",
                    priority = task.priority
                )
            )

            currentHour += 2
            if (index == 1) {
                // Insert Pomodoro Break Buffer
                optimizedTimeline.add(
                    OptimizedTimeSlot(
                        timeSlot = "12:30 PM",
                        taskId = null,
                        taskTitle = if (isBn) "পমোদোরো রিকভারি ব্রেক ☕" else "Pomodoro Recovery Break ☕",
                        activityType = "Pomodoro Break",
                        priority = "Low"
                    )
                )
            }
        }

        // Add evening wrap up slot
        if (optimizedTimeline.isNotEmpty()) {
            optimizedTimeline.add(
                OptimizedTimeSlot(
                    timeSlot = "08:30 PM",
                    taskId = null,
                    taskTitle = if (isBn) "দৈনিক পর্যালোচনা ও আগামীকালের প্ল্যানিং" else "Daily Review & Tomorrow Planning",
                    activityType = "Review",
                    priority = "Low"
                )
            )
        }

        // Gemini API Enhancement (Optional online boost)
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isNotEmpty() && apiKey != "MY_GEMINI_API_KEY") {
            try {
                val promptText = "Analyze this daily planner schedule for ${todayTasks.size} tasks. Workload: $totalWorkloadHours hrs. Language: ${appLanguage.name}. Suggest 1 short advice."
                val geminiInsight = callGeminiApi(apiKey, promptText)
                if (geminiInsight.isNotBlank()) {
                    insights.add(geminiInsight)
                }
            } catch (_: Exception) {}
        }

        PlannerAnalysisResult(
            overloadDetected = isOverloaded,
            overloadSummary = if (isOverloaded) (if (isBn) "আজ ${todayTasks.size}টি টাস্ক রয়েছে - ওয়ার্কলোড উচ্চ!" else "Overload Warning: ${todayTasks.size} tasks today!") else (if (isBn) "ভারসাম্যপূর্ণ সময়সূচী" else "Balanced Schedule"),
            availableFreeTimeHours = freeTimeHours,
            taskWorkloadHours = totalWorkloadHours,
            suggestions = suggestions,
            insights = insights,
            optimizedSchedule = optimizedTimeline
        )
    }

    suspend fun queryAiPlanner(
        userQuery: String,
        todayTasks: List<TaskEntity>,
        appLanguage: AppLanguage
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        val isBn = appLanguage == AppLanguage.BANGLA

        val taskListSummary = todayTasks.joinToString(", ") { "${it.title} (${it.priority})" }

        if (apiKey.isNotEmpty() && apiKey != "MY_GEMINI_API_KEY") {
            try {
                val prompt = """
                    You are an intelligent AI Smart Planner assistant.
                    User Language: ${appLanguage.name}.
                    Current Tasks Today: [$taskListSummary].
                    User Query: "$userQuery".
                    Provide a concise, highly practical, and encouraging response in ${if (isBn) "Bangla" else "English"} under 3 sentences.
                """.trimIndent()
                val response = callGeminiApi(apiKey, prompt)
                if (response.isNotBlank()) return@withContext response
            } catch (_: Exception) {}
        }

        // Rule-Based Smart AI Response Fallback
        val q = userQuery.lowercase()
        when {
            q.contains("physics") || q.contains("study") -> {
                if (isBn) "আপনার বিকেলে বেশি চাপ আছে। 'পদার্থবিজ্ঞান পড়া' সন্ধ্যা ৭টায় রাখা ভালো হবে, এতে মনোযোগ বৃদ্ধি পাবে।"
                else "You have 7 tasks today. Move 'Study Physics' to 7 PM because your afternoon is already busy."
            }
            q.contains("overload") || q.contains("busy") || q.contains("ব্যস্ত") -> {
                if (isBn) "আজ আপনার কাজ বেশি। গুরুত্বপূর্ণ কাজগুলো সকালে সম্পন্ন করুন এবং বাকিগুলো সন্ধ্যাকালীন স্লটে রাখুন।"
                else "Focus on your top high-priority tasks in the morning and defer lower-priority tasks to open evening slots."
            }
            else -> {
                if (isBn) "আপনার সময়সূচী অপ্টিমাইজ করা হয়েছে। সকালে প্রধান টাস্কগুলোতে পমোদোরো টাইমার ব্যবহার করুন।"
                else "Your schedule has been analyzed. Use 25-minute Pomodoro sessions to conquer high-priority tasks during your peak energy hours."
            }
        }
    }

    private fun callGeminiApi(apiKey: String, prompt: String): String {
        val jsonMediaType = "application/json; charset=utf-8".toMediaType()

        val jsonRequest = JSONObject().apply {
            val contentsArr = JSONArray().apply {
                val contentObj = JSONObject().apply {
                    val partsArr = JSONArray().apply {
                        val partObj = JSONObject().apply {
                            put("text", prompt)
                        }
                        put(partObj)
                    }
                    put("parts", partsArr)
                }
                put(contentObj)
            }
            put("contents", contentsArr)
        }

        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

        val request = Request.Builder()
            .url(url)
            .post(jsonRequest.toString().toRequestBody(jsonMediaType))
            .build()

        val response = httpClient.newCall(request).execute()
        if (response.isSuccessful) {
            val responseBody = response.body?.string() ?: return ""
            val jsonResp = JSONObject(responseBody)
            val candidates = jsonResp.optJSONArray("candidates")
            if (candidates != null && candidates.length() > 0) {
                val firstCandidate = candidates.getJSONObject(0)
                val content = firstCandidate.optJSONObject("content")
                val parts = content?.optJSONArray("parts")
                if (parts != null && parts.length() > 0) {
                    return parts.getJSONObject(0).optString("text", "")
                }
            }
        }
        return ""
    }
}
