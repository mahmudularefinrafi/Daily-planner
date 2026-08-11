package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AppRepository
import com.example.data.model.*
import com.example.notifications.NotificationHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

class PlannerViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository: AppRepository = AppRepository(
        taskDao = db.taskDao(),
        categoryDao = db.categoryDao(),
        habitDao = db.habitDao(),
        pomodoroDao = db.pomodoroDao()
    )

    // Search and Filter State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _smartSearchResult = MutableStateFlow<com.example.data.ai.SmartSearchResult?>(null)
    val smartSearchResult: StateFlow<com.example.data.ai.SmartSearchResult?> = _smartSearchResult.asStateFlow()

    private val _isSearchingUniversal = MutableStateFlow(false)
    val isSearchingUniversal: StateFlow<Boolean> = _isSearchingUniversal.asStateFlow()

    private val _showSmartSearchModal = MutableStateFlow(false)
    val showSmartSearchModal: StateFlow<Boolean> = _showSmartSearchModal.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow<String?>(null)
    val selectedCategoryFilter: StateFlow<String?> = _selectedCategoryFilter.asStateFlow()

    private val _selectedPriorityFilter = MutableStateFlow<String?>(null)
    val selectedPriorityFilter: StateFlow<String?> = _selectedPriorityFilter.asStateFlow()

    private val _selectedStatusFilter = MutableStateFlow("All") // All, Today, Tomorrow, This Week, Overdue, Completed, Pending
    val selectedStatusFilter: StateFlow<String> = _selectedStatusFilter.asStateFlow()

    private val prefs = application.getSharedPreferences("ui_personalization_prefs", Context.MODE_PRIVATE)

    // Theme Mode: "System", "Light", "Dark", "Minimal White", "Midnight Black", "Ocean Blue", "Forest Green", "Purple Neon"
    private val _themeMode = MutableStateFlow(prefs.getString("theme_mode", "System") ?: "System")
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    // 1. Accent Color: "Indigo", "Emerald", "Cyan", "Purple", "Rose", "Crimson", "Sunset", "Amber"
    private val _accentColor = MutableStateFlow(prefs.getString("accent_color", "Indigo") ?: "Indigo")
    val accentColor: StateFlow<String> = _accentColor.asStateFlow()

    // 2. Font Style: "Default", "Serif", "Monospace", "Rounded"
    private val _fontFamilyStyle = MutableStateFlow(prefs.getString("font_style", "Default") ?: "Default")
    val fontFamilyStyle: StateFlow<String> = _fontFamilyStyle.asStateFlow()

    // 3. Card Style: "Glassmorphic", "Minimal", "Outlined", "Elevated", "Neon"
    private val _cardStyle = MutableStateFlow(prefs.getString("card_style", "Glassmorphic") ?: "Glassmorphic")
    val cardStyle: StateFlow<String> = _cardStyle.asStateFlow()

    // 4. Navigation Style: "BottomBar", "Drawer", "FloatingDock"
    private val _navStyle = MutableStateFlow(prefs.getString("nav_style", "BottomBar") ?: "BottomBar")
    val navStyle: StateFlow<String> = _navStyle.asStateFlow()

    // 5. Dashboard Layout: "Standard", "Compact", "Grid", "AnalyticsFirst"
    private val _dashboardLayout = MutableStateFlow(prefs.getString("dashboard_layout", "Standard") ?: "Standard")
    val dashboardLayout: StateFlow<String> = _dashboardLayout.asStateFlow()

    fun setThemeMode(mode: String) {
        _themeMode.value = mode
        prefs.edit().putString("theme_mode", mode).apply()
    }

    fun setAccentColor(colorName: String) {
        _accentColor.value = colorName
        prefs.edit().putString("accent_color", colorName).apply()
    }

    fun setFontFamilyStyle(fontStyle: String) {
        _fontFamilyStyle.value = fontStyle
        prefs.edit().putString("font_style", fontStyle).apply()
    }

    fun setCardStyle(style: String) {
        _cardStyle.value = style
        prefs.edit().putString("card_style", style).apply()
    }

    fun setNavStyle(style: String) {
        _navStyle.value = style
        prefs.edit().putString("nav_style", style).apply()
    }

    fun setDashboardLayout(layout: String) {
        _dashboardLayout.value = layout
        prefs.edit().putString("dashboard_layout", layout).apply()
    }

    // Language State: AppLanguage.ENGLISH or AppLanguage.BANGLA
    private val _appLanguage = MutableStateFlow(com.example.ui.i18n.AppLanguage.ENGLISH)
    val appLanguage: StateFlow<com.example.ui.i18n.AppLanguage> = _appLanguage.asStateFlow()

    fun setAppLanguage(language: com.example.ui.i18n.AppLanguage) {
        _appLanguage.value = language
        runSmartPlannerAnalysis()
    }

    // AI Smart Planner State
    private val _smartPlannerResult = MutableStateFlow<com.example.data.ai.PlannerAnalysisResult?>(null)
    val smartPlannerResult: StateFlow<com.example.data.ai.PlannerAnalysisResult?> = _smartPlannerResult.asStateFlow()

    private val _isAnalyzingSchedule = MutableStateFlow(false)
    val isAnalyzingSchedule: StateFlow<Boolean> = _isAnalyzingSchedule.asStateFlow()

    private val _aiChatMessages = MutableStateFlow<List<com.example.data.ai.ChatMessage>>(emptyList())
    val aiChatMessages: StateFlow<List<com.example.data.ai.ChatMessage>> = _aiChatMessages.asStateFlow()

    // Raw Flows
    val allActiveTasks: StateFlow<List<TaskEntity>> = repository.activeTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            allActiveTasks.collect {
                runSmartPlannerAnalysis()
            }
        }
    }

    val archivedTasks: StateFlow<List<TaskEntity>> = repository.archivedTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categories: StateFlow<List<CategoryEntity>> = repository.categories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val habits: StateFlow<List<HabitEntity>> = repository.habits
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allHabitEntries: StateFlow<List<HabitEntryEntity>> = repository.allHabitEntries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pomodoroSessions: StateFlow<List<PomodoroSessionEntity>> = repository.pomodoroSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered Tasks
    val filteredTasks: StateFlow<List<TaskEntity>> = combine(
        allActiveTasks,
        searchQuery,
        selectedCategoryFilter,
        selectedPriorityFilter,
        selectedStatusFilter
    ) { tasks, query, category, priority, status ->
        val todayStr = getTodayDateString()
        val tomorrowStr = getTomorrowDateString()
        val endOfWeekStr = getEndOfWeekDateString()

        tasks.filter { task ->
            // Search Query
            val matchesQuery = query.isEmpty() ||
                    task.title.contains(query, ignoreCase = true) ||
                    task.description.contains(query, ignoreCase = true)

            // Category Filter
            val matchesCategory = category == null || task.category.equals(category, ignoreCase = true)

            // Priority Filter
            val matchesPriority = priority == null || task.priority.equals(priority, ignoreCase = true)

            // Status Filter
            val matchesStatus = when (status) {
                "Today" -> task.dueDate == todayStr
                "Tomorrow" -> task.dueDate == tomorrowStr
                "This Week" -> task.dueDate.isNotEmpty() && task.dueDate <= endOfWeekStr && task.dueDate >= todayStr
                "Overdue" -> !task.isCompleted && task.dueDate.isNotEmpty() && task.dueDate < todayStr
                "Completed" -> task.isCompleted
                "Pending" -> !task.isCompleted
                else -> true // "All"
            }

            matchesQuery && matchesCategory && matchesPriority && matchesStatus
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Pomodoro Timer State
    private val _pomodoroMode = MutableStateFlow("Focus") // Focus (25m), Short Break (5m), Long Break (15m)
    val pomodoroMode: StateFlow<String> = _pomodoroMode.asStateFlow()

    private val _pomodoroTotalSeconds = MutableStateFlow(25 * 60)
    val pomodoroTotalSeconds: StateFlow<Int> = _pomodoroTotalSeconds.asStateFlow()

    private val _pomodoroRemainingSeconds = MutableStateFlow(25 * 60)
    val pomodoroRemainingSeconds: StateFlow<Int> = _pomodoroRemainingSeconds.asStateFlow()

    private val _isPomodoroRunning = MutableStateFlow(false)
    val isPomodoroRunning: StateFlow<Boolean> = _isPomodoroRunning.asStateFlow()

    private var pomodoroJob: Job? = null

    // Undo Banner Last Action
    private val _lastDeletedTask = MutableStateFlow<TaskEntity?>(null)
    val lastDeletedTask: StateFlow<TaskEntity?> = _lastDeletedTask.asStateFlow()

    // Filter Actions
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        performUniversalSearch(query)
    }

    fun toggleSmartSearchModal(show: Boolean) {
        _showSmartSearchModal.value = show
    }

    fun performUniversalSearch(query: String) {
        viewModelScope.launch {
            _isSearchingUniversal.value = true
            val result = com.example.data.ai.SmartSearchEngine.searchAll(
                query = query,
                allTasks = allActiveTasks.value,
                archivedTasks = archivedTasks.value,
                habits = habits.value,
                categories = categories.value,
                pomodoroSessions = pomodoroSessions.value,
                appLanguage = _appLanguage.value
            )
            _smartSearchResult.value = result
            _isSearchingUniversal.value = false
        }
    }

    fun setCategoryFilter(category: String?) { _selectedCategoryFilter.value = category }
    fun setPriorityFilter(priority: String?) { _selectedPriorityFilter.value = priority }
    fun setStatusFilter(status: String) { _selectedStatusFilter.value = status }

    // Task Actions
    fun saveTask(
        id: Long = 0,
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
    ) {
        viewModelScope.launch {
            val task = TaskEntity(
                id = id,
                title = title.ifBlank { "Untitled Task" },
                description = description,
                category = category,
                priority = priority,
                dueDate = dueDate,
                dueTime = dueTime,
                reminderTime = reminderTime,
                repeatOption = repeatOption,
                notes = notes,
                colorLabel = colorLabel
            )
            val newId = if (id == 0L) {
                repository.insertTask(task)
            } else {
                repository.updateTask(task)
                id
            }

            // Schedule alarm if reminderTime set
            if (reminderTime != null && reminderTime > System.currentTimeMillis()) {
                NotificationHelper.scheduleAlarm(
                    context = getApplication(),
                    taskId = newId,
                    title = task.title,
                    description = task.description,
                    triggerAtMillis = reminderTime,
                    dueDate = task.dueDate,
                    category = task.category
                )
            }
        }
    }

    fun toggleTaskCompleted(task: TaskEntity) {
        viewModelScope.launch {
            val isNowCompleted = !task.isCompleted
            val updated = task.copy(
                isCompleted = isNowCompleted,
                completedAt = if (isNowCompleted) System.currentTimeMillis() else null
            )
            repository.updateTask(updated)

            // Auto-repeat task if recurring and just completed
            if (isNowCompleted && task.repeatOption != "None") {
                createRecurringTaskNextInstance(task)
            }
        }
    }

    private suspend fun createRecurringTaskNextInstance(task: TaskEntity) {
        if (task.dueDate.isEmpty()) return
        val sdf = SimpleDateFormat("yyyy-MM-DD", Locale.getDefault())
        try {
            val cal = Calendar.getInstance()
            val date = sdf.parse(task.dueDate)
            if (date != null) {
                cal.time = date
                when (task.repeatOption) {
                    "Daily" -> cal.add(Calendar.DAY_OF_YEAR, 1)
                    "Weekly" -> cal.add(Calendar.WEEK_OF_YEAR, 1)
                    "Monthly" -> cal.add(Calendar.MONTH, 1)
                    "Yearly" -> cal.add(Calendar.YEAR, 1)
                }
                val nextDueDate = sdf.format(cal.time)
                repository.insertTask(
                    task.copy(
                        id = 0,
                        dueDate = nextDueDate,
                        isCompleted = false,
                        completedAt = null,
                        createdAt = System.currentTimeMillis()
                    )
                )
            }
        } catch (_: Exception) {}
    }

    fun duplicateTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.insertTask(
                task.copy(
                    id = 0,
                    title = "${task.title} (Copy)",
                    isCompleted = false,
                    completedAt = null,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun archiveTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.updateTask(task.copy(isArchived = true))
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            _lastDeletedTask.value = task
            repository.deleteTask(task)
        }
    }

    fun restoreLastDeletedTask() {
        val last = _lastDeletedTask.value ?: return
        viewModelScope.launch {
            repository.insertTask(last)
            _lastDeletedTask.value = null
        }
    }

    // Category Actions
    fun addCategory(name: String, iconName: String, colorHex: String) {
        viewModelScope.launch {
            repository.insertCategory(CategoryEntity(name = name, iconName = iconName, colorHex = colorHex))
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            repository.deleteCategory(category)
        }
    }

    // Habit Actions
    fun addHabit(title: String, description: String, colorHex: String, targetDays: Int) {
        viewModelScope.launch {
            repository.insertHabit(
                HabitEntity(
                    title = title,
                    description = description,
                    colorHex = colorHex,
                    targetDaysPerWeek = targetDays
                )
            )
        }
    }

    fun toggleHabitCompletion(habit: HabitEntity, dateString: String) {
        viewModelScope.launch {
            val entries = repository.getHabitEntriesForDate(dateString).firstOrNull() ?: emptyList()
            val isCurrentlyDone = entries.any { it.habitId == habit.id }
            val newDone = !isCurrentlyDone

            repository.toggleHabitEntry(habit.id, dateString, newDone)

            // Update streak
            val newStreak = if (newDone) habit.streakCount + 1 else (habit.streakCount - 1).coerceAtLeast(0)
            repository.updateHabit(habit.copy(streakCount = newStreak))
        }
    }

    fun deleteHabit(habit: HabitEntity) {
        viewModelScope.launch {
            repository.deleteHabit(habit)
        }
    }

    // Pomodoro Timer Controls
    fun setPomodoroMode(mode: String, minutes: Int) {
        pomodoroJob?.cancel()
        _isPomodoroRunning.value = false
        _pomodoroMode.value = mode
        _pomodoroTotalSeconds.value = minutes * 60
        _pomodoroRemainingSeconds.value = minutes * 60
    }

    fun togglePomodoroTimer() {
        if (_isPomodoroRunning.value) {
            pausePomodoroTimer()
        } else {
            startPomodoroTimer()
        }
    }

    private fun startPomodoroTimer() {
        _isPomodoroRunning.value = true
        pomodoroJob = viewModelScope.launch {
            while (_pomodoroRemainingSeconds.value > 0) {
                delay(1000)
                _pomodoroRemainingSeconds.value -= 1
            }
            // Timer Finished
            _isPomodoroRunning.value = false
            repository.insertPomodoroSession(
                PomodoroSessionEntity(
                    durationMinutes = _pomodoroTotalSeconds.value / 60,
                    type = _pomodoroMode.value
                )
            )
            NotificationHelper.triggerNotification(
                getApplication(),
                System.currentTimeMillis(),
                "⏰ পমোদোরো সম্পন্ন হয়েছে!",
                "দারুণ ফোকাস! এবার একটি ছোট বিরতি নিন।"
            )
        }
    }

    fun pausePomodoroTimer() {
        _isPomodoroRunning.value = false
        pomodoroJob?.cancel()
    }

    fun resetPomodoroTimer() {
        pausePomodoroTimer()
        _pomodoroRemainingSeconds.value = _pomodoroTotalSeconds.value
    }

    // Export & Import Data JSON
    fun exportDataAsJson(): String {
        val root = JSONObject()

        val tasksArray = JSONArray()
        allActiveTasks.value.forEach { t ->
            val obj = JSONObject().apply {
                put("title", t.title)
                put("description", t.description)
                put("category", t.category)
                put("priority", t.priority)
                put("dueDate", t.dueDate)
                put("dueTime", t.dueTime)
                put("repeatOption", t.repeatOption)
                put("notes", t.notes)
                put("colorLabel", t.colorLabel)
                put("isCompleted", t.isCompleted)
            }
            tasksArray.put(obj)
        }
        root.put("tasks", tasksArray)

        val categoriesArray = JSONArray()
        categories.value.forEach { c ->
            val obj = JSONObject().apply {
                put("name", c.name)
                put("iconName", c.iconName)
                put("colorHex", c.colorHex)
            }
            categoriesArray.put(obj)
        }
        root.put("categories", categoriesArray)

        val habitsArray = JSONArray()
        habits.value.forEach { h ->
            val obj = JSONObject().apply {
                put("title", h.title)
                put("description", h.description)
                put("colorHex", h.colorHex)
                put("streakCount", h.streakCount)
            }
            habitsArray.put(obj)
        }
        root.put("habits", habitsArray)

        return root.toString(2)
    }

    fun importDataFromJson(jsonStr: String): Boolean {
        return try {
            val root = JSONObject(jsonStr)
            viewModelScope.launch {
                if (root.has("tasks")) {
                    val tasksArr = root.getJSONArray("tasks")
                    for (i in 0 until tasksArr.length()) {
                        val obj = tasksArr.getJSONObject(i)
                        repository.insertTask(
                            TaskEntity(
                                title = obj.optString("title", "Imported Task"),
                                description = obj.optString("description", ""),
                                category = obj.optString("category", "Personal"),
                                priority = obj.optString("priority", "Medium"),
                                dueDate = obj.optString("dueDate", ""),
                                dueTime = obj.optString("dueTime", ""),
                                repeatOption = obj.optString("repeatOption", "None"),
                                notes = obj.optString("notes", ""),
                                colorLabel = obj.optString("colorLabel", "#4F46E5"),
                                isCompleted = obj.optBoolean("isCompleted", false)
                            )
                        )
                    }
                }
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllData()
        }
    }

    // AI Smart Planner Actions
    fun generate1ClickDayRoutine(presetType: String) {
        viewModelScope.launch {
            val todayStr = getTodayDateString()
            val isBn = _appLanguage.value == com.example.ui.i18n.AppLanguage.BANGLA

            val routineTasks = when (presetType) {
                "Student" -> listOf(
                    TaskEntity(title = if (isBn) "🌅 সকালের প্রস্তুতি ও রিভিশন" else "🌅 Morning Routine & Quick Review", dueTime = "07:00", category = "Education", priority = "Medium", colorLabel = "#4F46E5"),
                    TaskEntity(title = if (isBn) "📚 প্রধান স্টাডি / ক্লাস সেশন" else "📚 Main Study / Class Session", dueTime = "09:00", category = "Education", priority = "High", colorLabel = "#EF4444"),
                    TaskEntity(title = if (isBn) "🍱 লাঞ্চ ও শর্ট ব্রেক" else "🍱 Lunch & Power Rest", dueTime = "13:00", category = "Personal", priority = "Low", colorLabel = "#10B981"),
                    TaskEntity(title = if (isBn) "✍️ অ্যাসাইনমেন্ট ও পমোদোরো প্র্যাকটিস" else "✍️ Homework & Pomodoro Practice", dueTime = "15:00", category = "Education", priority = "High", colorLabel = "#8B5CF6"),
                    TaskEntity(title = if (isBn) "🏃 বিকেল হাঁটা বা রিফ্রেশমেন্ট" else "🏃 Outdoor Walk / Refreshment", dueTime = "17:30", category = "Health", priority = "Low", colorLabel = "#F59E0B"),
                    TaskEntity(title = if (isBn) "📖 সান্ধ্যকালীন গভীর মনোযোগ শিক্ষা" else "📖 Evening Deep Study Session", dueTime = "19:00", category = "Education", priority = "High", colorLabel = "#4F46E5"),
                    TaskEntity(title = if (isBn) "🌙 নাইট রিভিউ ও পরের দিনের প্ল্যান" else "🌙 Night Review & Tomorrow Prep", dueTime = "22:00", category = "Personal", priority = "Medium", colorLabel = "#6366F1")
                )
                "Professional" -> listOf(
                    TaskEntity(title = if (isBn) "☕ মর্নিং প্ল্যানিং ও মেল চেক" else "☕ Morning Sync & Email Triage", dueTime = "08:30", category = "Work", priority = "Medium", colorLabel = "#3B82F6"),
                    TaskEntity(title = if (isBn) "🚀 গভীর কাজ / হাই প্রায়োরিটি প্রজেক্ট" else "🚀 Deep Work / High Priority Deliverable", dueTime = "10:00", category = "Work", priority = "High", colorLabel = "#EF4444"),
                    TaskEntity(title = if (isBn) "👥 টিম মিটিং ও কম্যুনিকেশন" else "👥 Team Standup & Communications", dueTime = "12:00", category = "Work", priority = "Medium", colorLabel = "#F59E0B"),
                    TaskEntity(title = if (isBn) "🥗 মধ্যাহ্নভোজ ও ওয়াক" else "🥗 Lunch & Mindful Recharge", dueTime = "13:00", category = "Personal", priority = "Low", colorLabel = "#10B981"),
                    TaskEntity(title = if (isBn) "💻 বিকেলের ওয়ার্ক ফোকাস ব্লক" else "💻 Afternoon Execution Block", dueTime = "14:30", category = "Work", priority = "High", colorLabel = "#8B5CF6"),
                    TaskEntity(title = if (isBn) "📊 ওয়ার্ক আউটপুট রিভিউ ও ডে স্কুপ" else "📊 Daily Work Wrap-Up & Notes", dueTime = "17:00", category = "Work", priority = "Medium", colorLabel = "#3B82F6"),
                    TaskEntity(title = if (isBn) "🧘 পরিবার ও ব্যক্তিগত সময়" else "🧘 Family Time & Relaxation", dueTime = "19:30", category = "Personal", priority = "Low", colorLabel = "#EC4899")
                )
                "Productivity" -> listOf(
                    TaskEntity(title = if (isBn) "🏃 সকালের রুটিন ও হালকা ব্যায়াম" else "🏃 Morning Exercise & Hydration", dueTime = "06:30", category = "Health", priority = "Medium", colorLabel = "#10B981"),
                    TaskEntity(title = if (isBn) "🎯 গোল ১: সবচেয়ে কঠিন কাজটি সম্পন্ন করা" else "🎯 Goal 1: Eat The Frog (Top Priority)", dueTime = "08:30", category = "Work", priority = "High", colorLabel = "#EF4444"),
                    TaskEntity(title = if (isBn) "⏱️ ২৫ মিনিটের পমোদোরো ডিপ সাইকেল" else "⏱️ 25-Min Pomodoro Sprint", dueTime = "11:00", category = "Focus", priority = "High", colorLabel = "#8B5CF6"),
                    TaskEntity(title = if (isBn) "🥗 নিউট্রিশিয়াস লাঞ্চ ও রিফ্রেশ" else "🥗 Healthy Lunch & Hydration", dueTime = "13:00", category = "Health", priority = "Low", colorLabel = "#10B981"),
                    TaskEntity(title = if (isBn) "🎯 গোল ২: গৌণ প্রজেক্ট ও কমিউনিকেশন" else "🎯 Goal 2: Secondary Projects Triage", dueTime = "15:00", category = "Work", priority = "Medium", colorLabel = "#3B82F6"),
                    TaskEntity(title = if (isBn) "📖 নতুন স্কিল শেখা / পডকাস্ট শুনুন" else "📖 Skill Building / Educational Reading", dueTime = "18:00", category = "Personal", priority = "Medium", colorLabel = "#F59E0B"),
                    TaskEntity(title = if (isBn) "📓 জার্নালিং ও প্রোডাক্টিভিটি স্কোর চেক" else "📓 Daily Reflection & Review", dueTime = "21:30", category = "Personal", priority = "Low", colorLabel = "#6366F1")
                )
                "Wellness" -> listOf(
                    TaskEntity(title = if (isBn) "🧘 ধ্যান, প্রাণায়াম ও পানি পান" else "🧘 Meditation & Water Hydration", dueTime = "07:00", category = "Health", priority = "High", colorLabel = "#10B981"),
                    TaskEntity(title = if (isBn) "🚶 সকালের ৩০ মিনিট হাঁটা" else "🚶 30-Minute Morning Nature Walk", dueTime = "08:00", category = "Health", priority = "Medium", colorLabel = "#10B981"),
                    TaskEntity(title = if (isBn) "💻 পরিমিত কাজের ব্লক" else "💻 Balanced Work Block", dueTime = "09:30", category = "Work", priority = "High", colorLabel = "#3B82F6"),
                    TaskEntity(title = if (isBn) "🥗 স্বাস্থ্যকর মধ্যাহ্নভোজ" else "🥗 Healthy Homemade Lunch", dueTime = "13:00", category = "Health", priority = "Medium", colorLabel = "#10B981"),
                    TaskEntity(title = if (isBn) "🎨 শখ বা বিনোদনমূলক সময়" else "🎨 Creative Hobby / Relaxation", dueTime = "16:00", category = "Personal", priority = "Low", colorLabel = "#EC4899"),
                    TaskEntity(title = if (isBn) "🍲 পুষ্টিকর নৈশভোজ" else "🍲 Light Nutritious Dinner", dueTime = "19:30", category = "Health", priority = "Low", colorLabel = "#F59E0B"),
                    TaskEntity(title = if (isBn) "💤 স্ক্রিন ফ্রি বেডটাইম প্রিপারেশন" else "💤 Screen-Free Wind Down & Sleep Prep", dueTime = "22:00", category = "Health", priority = "High", colorLabel = "#6366F1")
                )
                else -> listOf(
                    TaskEntity(title = if (isBn) "🌅 মর্নিং ওয়ার্মআপ ও প্ল্যানিং" else "🌅 Morning Warmup & Planning", dueTime = "08:00", category = "Personal", priority = "Medium", colorLabel = "#3B82F6"),
                    TaskEntity(title = if (isBn) "🔥 আজকের প্রধান ফোকাস কাজ" else "🔥 Top Priority Action Task", dueTime = "10:00", category = "Work", priority = "High", colorLabel = "#EF4444"),
                    TaskEntity(title = if (isBn) "🥗 বিরতি ও মধ্যাহ্নভোজ" else "🥗 Midday Rest & Lunch", dueTime = "13:00", category = "Personal", priority = "Low", colorLabel = "#10B981"),
                    TaskEntity(title = if (isBn) "⚡ বিকেলের প্রোডাক্টিভিটি স্প্রিন্ট" else "⚡ Afternoon Focus Session", dueTime = "15:00", category = "Work", priority = "Medium", colorLabel = "#8B5CF6"),
                    TaskEntity(title = if (isBn) "🌙 নাইট রিভিউ ও শিথিলকরণ" else "🌙 Evening Wrap-up & Reflection", dueTime = "20:00", category = "Personal", priority = "Low", colorLabel = "#6366F1")
                )
            }

            routineTasks.forEach { template ->
                repository.insertTask(
                    template.copy(
                        dueDate = todayStr,
                        createdAt = System.currentTimeMillis()
                    )
                )
            }

            NotificationHelper.triggerNotification(
                getApplication(),
                System.currentTimeMillis() + 500,
                if (isBn) "⚡ এক ক্লিকে পুরো দিনের রুটিন" else "⚡ 1-Click Day Routine Generated",
                if (isBn) "আজকের জন্য ${routineTasks.size}টি টাস্ক সুন্দরভাবে সেট করা হয়েছে!" else "${routineTasks.size} routine tasks added to today's schedule!"
            )

            delay(300)
            runSmartPlannerAnalysis()
        }
    }

    fun runSmartPlannerAnalysis() {
        viewModelScope.launch {
            _isAnalyzingSchedule.value = true
            val todayStr = getTodayDateString()
            val todayTasks = allActiveTasks.value.filter { it.dueDate == todayStr || it.dueDate.isEmpty() }
            val result = com.example.data.ai.SmartPlannerEngine.analyzeTasks(
                todayTasks = todayTasks,
                allTasks = allActiveTasks.value,
                appLanguage = _appLanguage.value
            )
            _smartPlannerResult.value = result
            _isAnalyzingSchedule.value = false
        }
    }

    fun applyRescheduleSuggestion(suggestion: com.example.data.ai.RescheduleSuggestion) {
        viewModelScope.launch {
            val task = allActiveTasks.value.find { it.id == suggestion.taskId }
            if (task != null) {
                val updatedTask = task.copy(
                    dueDate = suggestion.suggestedDueDate,
                    dueTime = suggestion.suggestedDueTime
                )
                repository.updateTask(updatedTask)
                // Schedule reminder notification if task has time
                if (suggestion.suggestedDueTime.isNotEmpty()) {
                    NotificationHelper.triggerNotification(
                        getApplication(),
                        System.currentTimeMillis() + 1000,
                        "🗓️ AI Smart Planner",
                        "${task.title} ${if (_appLanguage.value == com.example.ui.i18n.AppLanguage.BANGLA) "পুনর্নির্ধারিত করা হয়েছে" else "rescheduled to"} ${suggestion.suggestedDueTime}"
                    )
                }
                delay(300)
                runSmartPlannerAnalysis()
            }
        }
    }

    fun sendAiPlannerQuery(userQuery: String) {
        if (userQuery.isBlank()) return
        val userMsg = com.example.data.ai.ChatMessage(text = userQuery, isUser = true)
        _aiChatMessages.value = _aiChatMessages.value + userMsg

        viewModelScope.launch {
            val todayStr = getTodayDateString()
            val todayTasks = allActiveTasks.value.filter { it.dueDate == todayStr }
            val responseText = com.example.data.ai.SmartPlannerEngine.queryAiPlanner(
                userQuery = userQuery,
                todayTasks = todayTasks,
                appLanguage = _appLanguage.value
            )
            val aiMsg = com.example.data.ai.ChatMessage(text = responseText, isUser = false)
            _aiChatMessages.value = _aiChatMessages.value + aiMsg
        }
    }

    // Helper Date Strings
    private fun getTodayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    private fun getTomorrowDateString(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, 1)
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)
    }

    private fun getEndOfWeekDateString(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, 7)
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)
    }
}
