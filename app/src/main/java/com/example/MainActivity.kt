package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.TaskEntity
import com.example.ui.components.AddCategoryModal
import com.example.ui.components.AddHabitModal
import com.example.ui.components.AuroraBackground
import com.example.ui.components.SmartSearchDialog
import com.example.ui.components.TaskDetailModal
import com.example.ui.components.bounceClick
import com.example.ui.components.floatingMotion
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppStrings
import com.example.ui.screens.*
import com.example.ui.theme.DailyPlannerTheme
import com.example.viewmodel.PlannerViewModel
import kotlinx.coroutines.launch

sealed class Screen(val route: String, val titleKey: String, val icon: ImageVector) {
    object Dashboard : Screen("dashboard", "dashboard", Icons.Default.Dashboard)
    object SmartPlanner : Screen("smart_planner", "ai_planner", Icons.Default.AutoAwesome)
    object Tasks : Screen("tasks", "tasks", Icons.Default.CheckCircle)
    object Calendar : Screen("calendar", "calendar", Icons.Default.CalendarToday)
    object Habits : Screen("habits", "habits", Icons.Default.SelfImprovement)
    object Pomodoro : Screen("pomodoro", "focus", Icons.Default.Timer)
    object Analytics : Screen("analytics", "analytics", Icons.Default.Analytics)
    object Settings : Screen("settings", "settings", Icons.Default.Settings)
}

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _: Boolean -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            val plannerViewModel: PlannerViewModel = viewModel()
            val themeMode by plannerViewModel.themeMode.collectAsState()
            val accentColor by plannerViewModel.accentColor.collectAsState()
            val fontFamilyStyle by plannerViewModel.fontFamilyStyle.collectAsState()

            DailyPlannerTheme(
                themeMode = themeMode,
                accentColor = accentColor,
                fontFamilyStyle = fontFamilyStyle
            ) {
                MainAppContent(viewModel = plannerViewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContent(viewModel: PlannerViewModel) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Dashboard) }

    var showTaskModal by remember { mutableStateOf(false) }
    var taskToEdit by remember { mutableStateOf<TaskEntity?>(null) }

    var showAddCategoryModal by remember { mutableStateOf(false) }
    var showAddHabitModal by remember { mutableStateOf(false) }

    val categories by viewModel.categories.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()
    val showSmartSearchModal by viewModel.showSmartSearchModal.collectAsState()
    val navStyle by viewModel.navStyle.collectAsState()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    val allScreens = listOf(
        Screen.Dashboard,
        Screen.SmartPlanner,
        Screen.Tasks,
        Screen.Calendar,
        Screen.Habits,
        Screen.Pomodoro,
        Screen.Analytics,
        Screen.Settings
    )

    // Primary clean bottom bar items (4 items for clean, uncluttered layout)
    val bottomScreens = listOf(
        Screen.Dashboard,
        Screen.Tasks,
        Screen.SmartPlanner,
        Screen.Settings
    )

    val mainScaffold = @Composable {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(AppStrings.get(currentScreen.titleKey, appLanguage), fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = {
                            coroutineScope.launch {
                                if (drawerState.isClosed) drawerState.open() else drawerState.close()
                            }
                        }) {
                            Icon(Icons.Default.Menu, contentDescription = "Open Drawer")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    actions = {
                        IconButton(onClick = { viewModel.toggleSmartSearchModal(true) }) {
                            Icon(Icons.Default.Search, contentDescription = AppStrings.get("smart_search", appLanguage))
                        }
                        IconButton(onClick = {
                            taskToEdit = null
                            showTaskModal = true
                        }) {
                            Icon(Icons.Default.Add, contentDescription = AppStrings.get("new_task", appLanguage))
                        }
                    }
                )
            },
            bottomBar = {
                when (navStyle) {
                    "FloatingDock" -> {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 12.dp)
                                .shadow(12.dp, RoundedCornerShape(28.dp)),
                            shape = RoundedCornerShape(28.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                            tonalElevation = 8.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                bottomScreens.forEach { screen ->
                                    val isSelected = currentScreen.route == screen.route
                                    val label = AppStrings.get(screen.titleKey, appLanguage)

                                    Surface(
                                        onClick = { currentScreen = screen },
                                        shape = RoundedCornerShape(20.dp),
                                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else androidx.compose.ui.graphics.Color.Transparent,
                                        modifier = Modifier.padding(horizontal = 2.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                screen.icon,
                                                contentDescription = label,
                                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(22.dp)
                                            )
                                            if (isSelected) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> { // Default "BottomBar" (Sleek 4-item M3 bar)
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 6.dp
                        ) {
                            bottomScreens.forEach { screen ->
                                val isSelected = currentScreen.route == screen.route
                                val label = AppStrings.get(screen.titleKey, appLanguage)
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { currentScreen = screen },
                                    icon = { Icon(screen.icon, contentDescription = label) },
                                    label = {
                                        Text(
                                            label,
                                            maxLines = 1,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 12.sp
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        taskToEdit = null
                        showTaskModal = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .floatingMotion()
                        .bounceClick {
                            taskToEdit = null
                            showTaskModal = true
                        }
                ) {
                    Icon(Icons.Default.Add, contentDescription = AppStrings.get("new_task", appLanguage))
                }
            }
        ) { innerPadding ->
            AuroraBackground(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentScreen) {
                    Screen.Dashboard -> DashboardScreen(
                        viewModel = viewModel,
                        onNavigateToSmartPlanner = { currentScreen = Screen.SmartPlanner },
                        onNavigateToTasks = { currentScreen = Screen.Tasks },
                        onNavigateToPomodoro = { currentScreen = Screen.Pomodoro },
                        onNavigateToHabits = { currentScreen = Screen.Habits },
                        onEditTask = {
                            taskToEdit = it
                            showTaskModal = true
                        },
                        onOpenNewTaskModal = {
                            taskToEdit = null
                            showTaskModal = true
                        }
                    )
                    Screen.SmartPlanner -> SmartPlannerScreen(viewModel = viewModel)
                    Screen.Tasks -> TaskListScreen(
                        viewModel = viewModel,
                        onEditTask = {
                            taskToEdit = it
                            showTaskModal = true
                        },
                        onOpenNewTaskModal = {
                            taskToEdit = null
                            showTaskModal = true
                        },
                        onOpenAddCategoryModal = { showAddCategoryModal = true }
                    )
                    Screen.Calendar -> CalendarScreen(
                        viewModel = viewModel,
                        onEditTask = {
                            taskToEdit = it
                            showTaskModal = true
                        },
                        onOpenNewTaskModal = {
                            taskToEdit = null
                            showTaskModal = true
                        }
                    )
                    Screen.Habits -> HabitTrackerScreen(
                        viewModel = viewModel,
                        onOpenAddHabitModal = { showAddHabitModal = true }
                    )
                    Screen.Pomodoro -> PomodoroScreen(viewModel = viewModel)
                    Screen.Analytics -> AnalyticsScreen(viewModel = viewModel)
                    Screen.Settings -> SettingsScreen(viewModel = viewModel)
                }
            }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = "⚡ Smart Daily Planner",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (appLanguage == AppLanguage.BANGLA) "স্মার্ট ডে রুটিন ও প্ল্যানার হাবে স্বাগতম" else "AI-Powered Routine & Task Hub",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Divider(modifier = Modifier.padding(horizontal = 16.dp))
                Spacer(modifier = Modifier.height(12.dp))

                allScreens.forEach { screen ->
                    val isSelected = currentScreen.route == screen.route
                    val label = AppStrings.get(screen.titleKey, appLanguage)
                    NavigationDrawerItem(
                        label = { Text(label, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                        icon = { Icon(screen.icon, contentDescription = label) },
                        selected = isSelected,
                        onClick = {
                            currentScreen = screen
                            coroutineScope.launch { drawerState.close() }
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                    )
                }
            }
        }
    ) {
        mainScaffold()
    }

    // Modal BottomSheets
    if (showTaskModal) {
        TaskDetailModal(
            taskToEdit = taskToEdit,
            categories = categories,
            appLanguage = appLanguage,
            onDismiss = {
                showTaskModal = false
                taskToEdit = null
            },
            onSaveTask = { id, title, description, category, priority, dueDate, dueTime, reminderTime, repeatOption, notes, colorLabel ->
                viewModel.saveTask(
                    id = id,
                    title = title,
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
            }
        )
    }

    if (showAddCategoryModal) {
        AddCategoryModal(
            appLanguage = appLanguage,
            onDismiss = { showAddCategoryModal = false },
            onAddCategory = { name, iconName, colorHex ->
                viewModel.addCategory(name, iconName, colorHex)
            }
        )
    }

    if (showAddHabitModal) {
        AddHabitModal(
            appLanguage = appLanguage,
            onDismiss = { showAddHabitModal = false },
            onAddHabit = { title, description, colorHex, targetDays ->
                viewModel.addHabit(title, description, colorHex, targetDays)
            }
        )
    }

    if (showSmartSearchModal) {
        SmartSearchDialog(
            viewModel = viewModel,
            onDismiss = { viewModel.toggleSmartSearchModal(false) },
            onEditTask = {
                taskToEdit = it
                showTaskModal = true
            }
        )
    }
}
