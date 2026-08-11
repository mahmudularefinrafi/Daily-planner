package com.example.data

import com.example.data.dao.CategoryDao
import com.example.data.dao.HabitDao
import com.example.data.dao.PomodoroDao
import com.example.data.dao.TaskDao
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

class AppRepository(
    private val taskDao: TaskDao,
    private val categoryDao: CategoryDao,
    private val habitDao: HabitDao,
    private val pomodoroDao: PomodoroDao
) {
    // Tasks
    val activeTasks: Flow<List<TaskEntity>> = taskDao.getAllActiveTasks()
    val archivedTasks: Flow<List<TaskEntity>> = taskDao.getArchivedTasks()

    suspend fun getTaskById(id: Long): TaskEntity? = taskDao.getTaskById(id)
    suspend fun insertTask(task: TaskEntity): Long = taskDao.insertTask(task)
    suspend fun updateTask(task: TaskEntity) = taskDao.updateTask(task)
    suspend fun deleteTask(task: TaskEntity) = taskDao.deleteTask(task)
    suspend fun deleteTaskById(id: Long) = taskDao.deleteTaskById(id)

    // Categories
    val categories: Flow<List<CategoryEntity>> = categoryDao.getAllCategories()
    suspend fun insertCategory(category: CategoryEntity) = categoryDao.insertCategory(category)
    suspend fun deleteCategory(category: CategoryEntity) = categoryDao.deleteCategory(category)

    // Habits
    val habits: Flow<List<HabitEntity>> = habitDao.getAllHabits()
    val allHabitEntries: Flow<List<HabitEntryEntity>> = habitDao.getAllHabitEntries()
    fun getHabitEntriesForDate(dateString: String): Flow<List<HabitEntryEntity>> =
        habitDao.getEntriesForDate(dateString)

    suspend fun insertHabit(habit: HabitEntity) = habitDao.insertHabit(habit)
    suspend fun updateHabit(habit: HabitEntity) = habitDao.updateHabit(habit)
    suspend fun deleteHabit(habit: HabitEntity) = habitDao.deleteHabit(habit)

    suspend fun toggleHabitEntry(habitId: Long, dateString: String, isCompleted: Boolean) {
        if (isCompleted) {
            habitDao.insertEntry(HabitEntryEntity(habitId = habitId, dateString = dateString, completed = true))
        } else {
            habitDao.deleteEntryForHabitAndDate(habitId, dateString)
        }
    }

    // Pomodoro
    val pomodoroSessions: Flow<List<PomodoroSessionEntity>> = pomodoroDao.getAllSessions()
    suspend fun insertPomodoroSession(session: PomodoroSessionEntity) = pomodoroDao.insertSession(session)

    // Clear Data / Reset
    suspend fun clearAllData() {
        taskDao.deleteAllTasks()
        categoryDao.deleteAllCategories()
        habitDao.deleteAllHabits()
        habitDao.deleteAllEntries()
        pomodoroDao.deleteAllSessions()
    }
}
