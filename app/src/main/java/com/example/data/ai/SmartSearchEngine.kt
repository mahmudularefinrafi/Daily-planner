package com.example.data.ai

import com.example.BuildConfig
import com.example.data.model.CategoryEntity
import com.example.data.model.HabitEntity
import com.example.data.model.PomodoroSessionEntity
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

data class SmartSearchResult(
    val query: String,
    val matchedTasks: List<TaskEntity>,
    val matchedArchivedTasks: List<TaskEntity>,
    val matchedHabits: List<HabitEntity>,
    val matchedCategories: List<CategoryEntity>,
    val matchedPomodoroSessions: List<PomodoroSessionEntity>,
    val aiAnswer: String?,
    val totalCount: Int
)

object SmartSearchEngine {

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    suspend fun searchAll(
        query: String,
        allTasks: List<TaskEntity>,
        archivedTasks: List<TaskEntity>,
        habits: List<HabitEntity>,
        categories: List<CategoryEntity>,
        pomodoroSessions: List<PomodoroSessionEntity>,
        appLanguage: AppLanguage
    ): SmartSearchResult = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) {
            return@withContext SmartSearchResult(
                query = "",
                matchedTasks = emptyList(),
                matchedArchivedTasks = emptyList(),
                matchedHabits = emptyList(),
                matchedCategories = emptyList(),
                matchedPomodoroSessions = emptyList(),
                aiAnswer = null,
                totalCount = 0
            )
        }

        val q = trimmed.lowercase(Locale.getDefault())
        val isBn = appLanguage == AppLanguage.BANGLA
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        // 1. Filter Tasks
        val matchedTasks = allTasks.filter { task ->
            task.title.contains(q, ignoreCase = true) ||
                    task.description.contains(q, ignoreCase = true) ||
                    task.category.contains(q, ignoreCase = true) ||
                    task.priority.contains(q, ignoreCase = true) ||
                    (q.contains("high") && task.priority.equals("High", ignoreCase = true)) ||
                    (q.contains("medium") && task.priority.equals("Medium", ignoreCase = true)) ||
                    (q.contains("today") && task.dueDate == todayStr) ||
                    (q.contains("overdue") && !task.isCompleted && task.dueDate.isNotEmpty() && task.dueDate < todayStr) ||
                    (q.contains("completed") && task.isCompleted) ||
                    (q.contains("pending") && !task.isCompleted)
        }

        // 2. Filter Archived Tasks
        val matchedArchived = archivedTasks.filter { task ->
            task.title.contains(q, ignoreCase = true) ||
                    task.description.contains(q, ignoreCase = true) ||
                    task.category.contains(q, ignoreCase = true)
        }

        // 3. Filter Habits
        val matchedHabits = habits.filter { habit ->
            habit.title.contains(q, ignoreCase = true) ||
                    habit.description.contains(q, ignoreCase = true) ||
                    (q.contains("habit") || q.contains("streak"))
        }

        // 4. Filter Categories
        val matchedCategories = categories.filter { cat ->
            cat.name.contains(q, ignoreCase = true)
        }

        // 5. Filter Pomodoro Sessions
        val matchedSessions = pomodoroSessions.filter { session ->
            session.type.contains(q, ignoreCase = true) ||
                    (q.contains("focus") && session.type.equals("Focus", ignoreCase = true)) ||
                    (q.contains("break") && session.type.contains("Break", ignoreCase = true)) ||
                    q.contains("pomodoro") || q.contains("timer")
        }

        val totalCount = matchedTasks.size + matchedArchived.size + matchedHabits.size + matchedCategories.size + matchedSessions.size

        // 6. Generate Smart AI Answer
        var aiAnswer: String? = null

        // Try Online Gemini API first if configured
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isNotEmpty() && apiKey != "MY_GEMINI_API_KEY") {
            try {
                val prompt = """
                    User Query: "$trimmed".
                    Context Data:
                    - Tasks Found: ${matchedTasks.size} (${matchedTasks.take(3).joinToString { it.title }})
                    - Habits Found: ${matchedHabits.size} (${matchedHabits.take(3).joinToString { it.title }})
                    - Categories: ${matchedCategories.joinToString { it.name }}
                    Provide a single concise helpful answer or status summary in ${if (isBn) "Bangla" else "English"} under 2 sentences.
                """.trimIndent()

                val apiResponse = callGeminiSearchApi(apiKey, prompt)
                if (apiResponse.isNotBlank()) {
                    aiAnswer = apiResponse
                }
            } catch (_: Exception) {}
        }

        // Rule-Based Smart Fallback Answer if API unavailable
        if (aiAnswer == null) {
            aiAnswer = when {
                q.contains("physics") || q.contains("exam") || q.contains("study") -> {
                    val targetTask = (matchedTasks + matchedArchived).firstOrNull { it.title.contains("physics", ignoreCase = true) || it.title.contains("exam", ignoreCase = true) }
                    if (targetTask != null) {
                        if (isBn) "🔍 '${targetTask.title}' খুঁজে পাওয়া গেছে। মেয়াদ: ${targetTask.dueDate.ifEmpty { "আজ" }}। সময়মতো শুরু করতে স্মার্ট নোটিফিকেশন সেট রাখুন।"
                        else "🔍 Found '${targetTask.title}'. Due Date: ${targetTask.dueDate.ifEmpty { "Today" }}. Smart notification is active to keep you prepared."
                    } else {
                        if (isBn) "$totalCount টি প্রাসঙ্গিক আইটেম পাওয়া গেছে।" else "Found $totalCount relevant items for your search."
                    }
                }
                q.contains("overdue") || q.contains("pending") -> {
                    val count = matchedTasks.count { !it.isCompleted }
                    if (isBn) "আপনার মোট $count টি পেন্ডিং কাজ পাওয়া গেছে।" else "You have $count pending/overdue tasks matching your query."
                }
                q.contains("habit") -> {
                    if (isBn) "আপনার মোট ${matchedHabits.size} টি অ্যাক্টিভ হ্যাবিট পাওয়া গেছে।" else "Found ${matchedHabits.size} active habits tracking your daily routines."
                }
                q.contains("focus") || q.contains("pomodoro") -> {
                    val totalMins = pomodoroSessions.filter { it.type == "Focus" }.sumOf { it.durationMinutes }
                    if (isBn) "আপনি মোট $totalMins মিনিট ফোকাস টাইম সম্পন্ন করেছেন।" else "You have completed a total of $totalMins minutes of deep focus time."
                }
                else -> {
                    if (totalCount > 0) {
                        if (isBn) "অনুসন্ধানে $totalCount টি ফলাফলের সন্ধান পাওয়া গেছে (টাস্ক, হ্যাবিট, ক্যাটাগরি ও সেশন)।"
                        else "Found $totalCount matches across Tasks, Habits, Categories, and Focus Sessions."
                    } else {
                        if (isBn) "'$trimmed' এর জন্য কোনো ডেটা খুঁজে পাওয়া যায়নি।" else "No matching items found for '$trimmed'."
                    }
                }
            }
        }

        SmartSearchResult(
            query = trimmed,
            matchedTasks = matchedTasks,
            matchedArchivedTasks = matchedArchived,
            matchedHabits = matchedHabits,
            matchedCategories = matchedCategories,
            matchedPomodoroSessions = matchedSessions,
            aiAnswer = aiAnswer,
            totalCount = totalCount
        )
    }

    private fun callGeminiSearchApi(apiKey: String, prompt: String): String {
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
