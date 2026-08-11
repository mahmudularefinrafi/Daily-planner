package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.CategoryDao
import com.example.data.dao.HabitDao
import com.example.data.dao.PomodoroDao
import com.example.data.dao.TaskDao
import com.example.data.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        TaskEntity::class,
        CategoryEntity::class,
        HabitEntity::class,
        HabitEntryEntity::class,
        PomodoroSessionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao
    abstract fun categoryDao(): CategoryDao
    abstract fun habitDao(): HabitDao
    abstract fun pomodoroDao(): PomodoroDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "daily_planner_db"
                )
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Pre-populate default categories
                        INSTANCE?.let { database ->
                            CoroutineScope(Dispatchers.IO).launch {
                                populateDefaultCategories(database.categoryDao())
                                populateDefaultTasksAndHabits(database.taskDao(), database.habitDao())
                            }
                        }
                    }
                })
                .build()
                INSTANCE = instance
                instance
            }
        }

        private suspend fun populateDefaultCategories(categoryDao: CategoryDao) {
            val defaults = listOf(
                CategoryEntity(name = "Personal", iconName = "Person", colorHex = "#6366F1"),
                CategoryEntity(name = "Study", iconName = "School", colorHex = "#8B5CF6"),
                CategoryEntity(name = "Office", iconName = "Work", colorHex = "#3B82F6"),
                CategoryEntity(name = "Shopping", iconName = "ShoppingCart", colorHex = "#EC4899"),
                CategoryEntity(name = "Health", iconName = "Favorite", colorHex = "#10B981"),
                CategoryEntity(name = "Coding", iconName = "Code", colorHex = "#14B8A6"),
                CategoryEntity(name = "Reading", iconName = "Book", colorHex = "#F59E0B"),
                CategoryEntity(name = "Workout", iconName = "FitnessCenter", colorHex = "#EF4444")
            )
            defaults.forEach { categoryDao.insertCategory(it) }
        }

        private suspend fun populateDefaultTasksAndHabits(taskDao: TaskDao, habitDao: HabitDao) {
            val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
            
            taskDao.insertTask(
                TaskEntity(
                    title = "Review Weekly Goals & Priorities",
                    description = "Plan key milestones and structure daily tasks for peak productivity.",
                    category = "Office",
                    priority = "High",
                    dueDate = today,
                    dueTime = "09:00",
                    colorLabel = "#6366F1",
                    notes = "Inspired by Notion & Todoist priority matrices."
                )
            )
            taskDao.insertTask(
                TaskEntity(
                    title = "30-Minute Focus Session & Reading",
                    description = "Read 15 pages of productivity literature.",
                    category = "Reading",
                    priority = "Medium",
                    dueDate = today,
                    dueTime = "17:00",
                    colorLabel = "#F59E0B"
                )
            )

            habitDao.insertHabit(
                HabitEntity(
                    title = "Morning Meditation & Planning",
                    description = "10 minutes of quiet focus before starting work.",
                    colorHex = "#10B981",
                    streakCount = 3
                )
            )
            habitDao.insertHabit(
                HabitEntity(
                    title = "Drink 2L Water",
                    description = "Stay hydrated throughout the workday.",
                    colorHex = "#3B82F6",
                    streakCount = 5
                )
            )
        }
    }
}
