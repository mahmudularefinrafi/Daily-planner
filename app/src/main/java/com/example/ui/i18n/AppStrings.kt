package com.example.ui.i18n

enum class AppLanguage {
    ENGLISH,
    BANGLA
}

object AppStrings {
    fun get(key: String, language: AppLanguage): String {
        val isBn = language == AppLanguage.BANGLA
        return when (key) {
            "app_name" -> if (isBn) "ডেইলি প্ল্যানার" else "Daily Planner"
            "dashboard" -> if (isBn) "ড্যাশবোর্ড" else "Dashboard"
            "tasks" -> if (isBn) "টাস্কসমূহ" else "Tasks"
            "calendar" -> if (isBn) "ক্যালেন্ডার" else "Calendar"
            "habits" -> if (isBn) "অভ্যাসবৃন্দ" else "Habits"
            "focus" -> if (isBn) "ফোকাস" else "Focus"
            "analytics" -> if (isBn) "অ্যানালিটিক্স" else "Analytics"
            "settings" -> if (isBn) "সেটিংস" else "Settings"

            // Dashboard
            "good_morning" -> if (isBn) "শুভ সকাল 🌅" else "Good Morning 🌅"
            "good_afternoon" -> if (isBn) "শুভ দুপুর ☀️" else "Good Afternoon ☀️"
            "good_evening" -> if (isBn) "শুভ সন্ধ্যা 🌙" else "Good Evening 🌙"
            "night_focus" -> if (isBn) "নৈশ ফোকাস 🌌" else "Night Focus 🌌"
            "productivity" -> if (isBn) "উৎপাদনশীলতা" else "Productivity"
            "tasks_completed_today" -> if (isBn) "টি টাস্ক আজ সম্পন্ন" else "of tasks completed today"
            "overdue_tasks" -> if (isBn) "টি সময়োত্তীর্ণ টাস্ক" else "Overdue Task(s)"
            "tap_to_review_overdue" -> if (isBn) "সময়োত্তীর্ণ টাস্ক পর্যালোচনা করুন" else "Tap to review pending overdue tasks"
            "categories" -> if (isBn) "বিভাগসমূহ" else "Categories"
            "see_all" -> if (isBn) "সব দেখুন" else "See All"
            "todays_tasks" -> if (isBn) "আজকের টাস্ক" else "Today's Tasks"
            "manage" -> if (isBn) "পরিচালনা" else "Manage"
            "no_tasks_today" -> if (isBn) "আজ কোনো নির্ধারিত টাস্ক নেই!" else "No Tasks Scheduled For Today!"
            "tap_plus_add_task" -> if (isBn) "+ এ চাপুন বা নতুন টাস্ক তৈরি করুন।" else "Tap + below to schedule a new task."
            "quick_focus_timer" -> if (isBn) "কুইক ফোকাস টাইমার" else "Quick Focus Timer"
            "start_25m_session" -> if (isBn) "২৫ মিনিটের ফোকাস সেশন শুরু করুন" else "Start a 25m productivity session"
            "start_focus" -> if (isBn) "ফোকাস শুরু করুন" else "Start Focus"

            // Tasks
            "search_tasks" -> if (isBn) "টাস্ক খুঁজুন..." else "Search tasks..."
            "all" -> if (isBn) "সব" else "All"
            "today" -> if (isBn) "আজ" else "Today"
            "tomorrow" -> if (isBn) "আগামীকাল" else "Tomorrow"
            "this_week" -> if (isBn) "এই সপ্তাহ" else "This Week"
            "overdue" -> if (isBn) "সময়োত্তীর্ণ" else "Overdue"
            "pending" -> if (isBn) "পেন্ডিং" else "Pending"
            "completed" -> if (isBn) "সম্পন্ন" else "Completed"
            "all_categories" -> if (isBn) "সব বিভাগ" else "All Categories"
            "no_tasks_found" -> if (isBn) "কোনো টাস্ক পাওয়া যায়নি" else "No tasks found"
            "tap_plus_clear_filters" -> if (isBn) "+ চাপুন বা ফিল্টার মুছে দিন।" else "Tap + to add a task or clear filters."
            "task_deleted" -> if (isBn) "টাস্ক মুছে ফেলা হয়েছে" else "Task deleted"
            "undo" -> if (isBn) "পূর্বাবস্থায় আনুন" else "UNDO"
            "edit" -> if (isBn) "সম্পাদনা" else "Edit"
            "duplicate" -> if (isBn) "অনুলিপি" else "Duplicate"
            "archive" -> if (isBn) "আর্কাইভ" else "Archive"
            "delete" -> if (isBn) "মুছুন" else "Delete"
            "new_task" -> if (isBn) "নতুন টাস্ক" else "New Task"
            "edit_task" -> if (isBn) "টাস্ক সম্পাদনা" else "Edit Task"
            "task_title" -> if (isBn) "টাস্কের শিরোনাম *" else "Task Title *"
            "description" -> if (isBn) "বিবরণ" else "Description"
            "priority" -> if (isBn) "অগ্রাধিকার" else "Priority"
            "high" -> if (isBn) "উচ্চ" else "High"
            "medium" -> if (isBn) "মাঝারি" else "Medium"
            "low" -> if (isBn) "নিম্ন" else "Low"
            "due_date" -> if (isBn) "নির্ধারিত তারিখ" else "Due Date"
            "due_time" -> if (isBn) "নির্ধারিত সময়" else "Due Time"
            "reminder" -> if (isBn) "অনুস্মারক" else "Reminder"
            "repeat" -> if (isBn) "পুনরাবৃত্তি" else "Repeat"
            "none" -> if (isBn) "না" else "None"
            "daily" -> if (isBn) "দৈনিক" else "Daily"
            "weekly" -> if (isBn) "সাপ্তাহিক" else "Weekly"
            "monthly" -> if (isBn) "মাসিক" else "Monthly"
            "yearly" -> if (isBn) "বার্ষিক" else "Yearly"
            "extra_notes" -> if (isBn) "অতিরিক্ত নোট" else "Extra Notes"
            "save_task" -> if (isBn) "টাস্ক সংরক্ষণ করুন" else "Save Task"
            "cancel" -> if (isBn) "বাতিল" else "Cancel"

            // Calendar
            "daily_view" -> if (isBn) "দৈনিক" else "Daily"
            "weekly_view" -> if (isBn) "সাপ্তাহিক" else "Weekly"
            "monthly_view" -> if (isBn) "মাসিক" else "Monthly"
            "tasks_for" -> if (isBn) "এর নির্ধারিত টাস্কসমূহ" else "Tasks for"
            "no_tasks_scheduled_date" -> if (isBn) "এই তারিখে কোনো টাস্ক নির্ধারিত নেই" else "No tasks scheduled for this date"
            "schedule_task" -> if (isBn) "টাস্ক সিডিউল করুন" else "Schedule Task"

            // Habits
            "habit_tracker" -> if (isBn) "অভ্যাস ট্র্যাকার" else "Habit Tracker"
            "build_consistency" -> if (isBn) "প্রতিদিন ধারাবাহিকতা বজায় রাখুন" else "Build consistency day by day"
            "new_habit" -> if (isBn) "নতুন অভ্যাস" else "New Habit"
            "no_habits_tracked" -> if (isBn) "এখনও কোনো অভ্যাস যুক্ত করা হয়নি" else "No Habits Tracked Yet"
            "start_building_habit" -> if (isBn) "নতুন অভ্যাস যুক্ত করতে উপরের বাটনে চাপুন।" else "Start building a daily habit by tapping New Habit above."
            "streak" -> if (isBn) "স্ট্রিক" else "streak"
            "habit_title" -> if (isBn) "অভ্যাসের নাম *" else "Habit Title *"
            "add_habit" -> if (isBn) "অভ্যাস যোগ করুন" else "Add Habit"

            // Pomodoro
            "pomodoro_timer" -> if (isBn) "পমোদোরো ফোকাস টাইমার" else "Pomodoro Focus Timer"
            "stay_locked_in" -> if (isBn) "উৎপাদনশীলতার জন্য মনোযোগ প্রদান করুন" else "Stay locked in for optimal productivity"
            "short_break" -> if (isBn) "ছোট বিরতি" else "Short Break"
            "long_break" -> if (isBn) "দীর্ঘ বিরতি" else "Long Break"
            "total_sessions" -> if (isBn) "মোট সেশন" else "Total Sessions"
            "focused_time" -> if (isBn) "ফোকাস সময়" else "Focused Time"

            // Analytics
            "analytics_title" -> if (isBn) "উৎপাদনশীলতার পরিসংখ্যান" else "Productivity Analytics"
            "track_progress" -> if (isBn) "আপনার অগ্রগতি সময় সাপেক্ষে ট্র্যাক করুন" else "Track your progress and output over time"
            "overall_completion_rate" -> if (isBn) "সার্বিক সম্পন্ন করার হার" else "Overall Completion Rate"
            "completed_today" -> if (isBn) "আজ সম্পন্ন" else "Completed Today"
            "longest_streak" -> if (isBn) "দীর্ঘতম স্ট্রিক" else "Longest Streak"
            "days" -> if (isBn) "দিন" else "Days"
            "tasks_by_category" -> if (isBn) "বিভাগ অনুসারে টাস্ক" else "Tasks by Category"

            // Settings
            "settings_title" -> if (isBn) "অ্যাপ সেটিংস ও পছন্দসমূহ" else "App Settings & Preferences"
            "language" -> if (isBn) "অ্যাপের ভাষা (Language)" else "App Language"
            "english" -> if (isBn) "English" else "English"
            "bangla" -> if (isBn) "বাংলা" else "Bangla"
            "theme_mode" -> if (isBn) "অ্যাপের থিম মোড" else "App Theme Mode"
            "system" -> if (isBn) "সিস্টেম" else "System"
            "light" -> if (isBn) "লাইট" else "Light"
            "dark" -> if (isBn) "ডার্ক" else "Dark"
            "notifications_alarms" -> if (isBn) "নোটিফিকেশন ও অ্যালার্ম" else "Notifications & Alarms"
            "test_notification" -> if (isBn) "নোটিফিকেশন অ্যালার্ম পরীক্ষা করুন।" else "Test system scheduled notification triggers."
            "send_test_notification" -> if (isBn) "টেস্ট নোটিফিকেশন পাঠান" else "Send Test Notification"
            "data_backup" -> if (isBn) "ডেটা ব্যাকআপ ও ইমপোর্ট (JSON)" else "Data Export & Import (JSON)"
            "export_json" -> if (isBn) "এক্সপোর্ট JSON" else "Export JSON"
            "import_json" -> if (isBn) "ইমপোর্ট JSON" else "Import JSON"
            "danger_zone" -> if (isBn) "বিপজ্জনক অঞ্চল" else "Danger Zone"
            "clear_data" -> if (isBn) "সকল ডেটা মুছুন" else "Clear All App Data"

            // Category Modal
            "add_category" -> if (isBn) "নতুন বিভাগ যোগ করুন" else "Add New Category"
            "category_name" -> if (isBn) "বিভাগের নাম" else "Category Name"

            // AI Smart Planner
            "ai_planner" -> if (isBn) "স্মার্ট প্ল্যানার" else "AI Planner"
            "ai_smart_planner" -> if (isBn) "এআই স্মার্ট প্ল্যানার 🤖" else "AI Smart Planner 🤖"
            "ai_planner_tagline" -> if (isBn) "ফ্রি টাইম বিশ্লেষণ, সময়সূচী অপ্টিমাইজেশান ও স্মার্ট রিসিকিউলিং" else "Analyze free time, optimize schedule & reschedule overload"
            "analyze_schedule" -> if (isBn) "আজকের সময়সূচী বিশ্লেষণ করুন" else "Analyze Today's Schedule"
            "analyzing" -> if (isBn) "এআই সময়সূচী বিশ্লেষণ করছে..." else "AI Analyzing Schedule..."
            "overload_warning" -> if (isBn) "টাস্ক ওভারলোড শনাক্ত হয়েছে!" else "Task Overload Detected!"
            "suggested_reschedule" -> if (isBn) "স্মার্ট সময় পুনর্নির্ধারণ প্রস্তাবনা" else "Suggested Smart Reschedule"
            "apply_reschedule" -> if (isBn) "পুনর্নির্ধারণ প্রয়োগ করুন" else "Apply Reschedule"
            "rescheduled_success" -> if (isBn) "টাস্ক সফলভাবে পুনর্নির্ধারিত হয়েছে!" else "Task rescheduled successfully!"
            "optimize_daily_schedule" -> if (isBn) "দৈনিক সিডিউল অপ্টিমাইজ করুন" else "Optimize Daily Schedule"
            "free_time_analysis" -> if (isBn) "ফ্রি টাইম ও ক্যাপাসিটি অ্যানালিসিস" else "Free Time & Capacity Analysis"
            "available_free_time" -> if (isBn) "উপলব্ধ ফ্রি সময়" else "Available Free Time"
            "total_task_workload" -> if (isBn) "মোট ওয়ার্কলোড" else "Total Workload"
            "ask_ai_planner" -> if (isBn) "এআই প্ল্যানারকে জিজ্ঞাসা করুন..." else "Ask AI Planner..."
            "send_query" -> if (isBn) "পাঠান" else "Send"
            "smart_insights" -> if (isBn) "এআই স্মার্ট ইনসাইট" else "AI Smart Insights"
            "optimized_timeline" -> if (isBn) "অপ্টিমাইজড দৈনিক টাইমলাইন" else "Optimized Daily Timeline"
            "smart_notifications" -> if (isBn) "স্মার্ট নোটিফিকেশন 🔔" else "Smart Notifications 🔔"
            "smart_notifications_desc" -> if (isBn) "সাধারণ নোটিফিকেশনের পরিবর্তে প্রাসঙ্গিক অ্যাকশন সহ তথ্যপূর্ণ নোটিফিকেশন" else "Contextual reminders with exact countdowns & action steps"
            "test_smart_notification" -> if (isBn) "স্মার্ট নোটিফিকেশন পরীক্ষা করুন" else "Test Smart Notification"

            // Smart Search
            "smart_search" -> if (isBn) "স্মার্ট সার্চ 🔍" else "Smart Search 🔍"
            "search_anything" -> if (isBn) "যেকোনো কিছু খুঁজুন (টাস্ক, হ্যাবিট, ফোকাস, ক্যাটাগরি)..." else "Search anything (tasks, habits, focus, categories)..."
            "universal_results" -> if (isBn) "সার্চ ফলাফল" else "Search Results"
            "ai_search_summary" -> if (isBn) "এআই ইনসাইট" else "AI Search Insight"

            // Theme Names
            "minimal_white" -> if (isBn) "মিনিমাল হোয়াইট ⚪" else "Minimal White ⚪"
            "midnight_black" -> if (isBn) "মিডনাইট ব্ল্যাক 🖤" else "Midnight Black 🖤"
            "ocean_blue" -> if (isBn) "ওশান ব্লু 🌊" else "Ocean Blue 🌊"
            "forest_green" -> if (isBn) "ফরেস্ট গ্রিন 🌲" else "Forest Green 🌲"
            "purple_neon" -> if (isBn) "পার্পল নিয়ন ⚡" else "Purple Neon ⚡"

            // 1-Click Smart Day Planning
            "one_click_day_planner" -> if (isBn) "এক ক্লিকে দিনের রুটিন" else "1-Click Day Routine"
            "generate_full_day_routine" -> if (isBn) "এক ক্লিকে পুরো দিনের রুটিন তৈরি করুন ⚡" else "Generate Full Day Routine in 1 Click ⚡"
            "select_routine_preset" -> if (isBn) "আপনার লাইফস্টাইল অনুযায়ী রুটিন প্রোফাইল নির্বাচন করুন:" else "Select routine profile for your lifestyle:"
            "student_preset" -> if (isBn) "🎓 শিক্ষার্থী / স্টুডেন্ট রুটিন" else "🎓 Student Routine"
            "professional_preset" -> if (isBn) "💼 প্রফেশনাল ওয়ার্ক রুটিন" else "💼 Professional Work Routine"
            "productivity_preset" -> if (isBn) "⚡ হাই প্রোডাক্টিভিটি রুটিন" else "⚡ High Productivity Routine"
            "wellness_preset" -> if (isBn) "🧘 স্বাস্থ্য ও ব্যালেন্সড রুটিন" else "🧘 Balanced Wellness Routine"
            "ai_auto_preset" -> if (isBn) "🤖 এআই অটো কাস্টম রুটিন" else "🤖 AI Auto Custom Routine"
            "apply_routine_to_today" -> if (isBn) "আজকের দিনে রুটিন যুক্ত করুন" else "Apply Routine to Today"
            "routine_applied_success" -> if (isBn) "আজকের পুরো দিনের রুটিন সফলভাবে তৈরি ও যুক্ত করা হয়েছে! 🎉" else "Today's full day routine generated and added successfully! 🎉"
            "routine_preview" -> if (isBn) "রুটিন প্রিভিউ (আজকের সময়সূচী)" else "Routine Preview (Today's Schedule)"

            // UI Personalization Strings
            "ui_personalization" -> if (isBn) "ইউআই পার্সোনালাইজেশন 🎨" else "UI Personalization 🎨"
            "accent_color" -> if (isBn) "অ্যাকসেন্ট কালার (প্রধান রঙ)" else "Accent Color"
            "accent_color_desc" -> if (isBn) "অ্যাপের হাইলাইট ও বোতামের রঙ কাস্টমাইজ করুন" else "Customize buttons and UI highlight colors"
            "font_style" -> if (isBn) "ফন্ট টাইপোগ্রাফি স্টাইল 🔤" else "Font Typography Style 🔤"
            "font_style_desc" -> if (isBn) "আপনার পছন্দসই ফন্ট ফ্যামিলি চয়ন করুন" else "Select your preferred font family"
            "card_style" -> if (isBn) "কার্ড ও কন্টেইনার ডিজাইন 🃏" else "Card Container Style 🃏"
            "card_style_desc" -> if (isBn) "গ্লাসফিসম, মিনিমাল বা আউটলাইন স্টাইল" else "Choose glassmorphism, minimal, or outlined cards"
            "nav_style" -> if (isBn) "ন্যাভিগেশন স্টাইল 🧭" else "Navigation Layout Style 🧭"
            "nav_style_desc" -> if (isBn) "বটম বার, নেভিগেশন ড্রয়ার বা ভাসমান ডক" else "Switch between Bottom Bar, Drawer Sidebar, or Floating Dock"
            "dashboard_layout" -> if (isBn) "ড্যাশবোর্ড লেআউট 📊" else "Dashboard View Layout 📊"
            "dashboard_layout_desc" -> if (isBn) "স্ট্যান্ডার্ড স্ট্যাক, সংক্ষিপ্ত বা গ্রিড ভিউ" else "Choose Compact, Grid, Analytics First, or Standard layout"

            // Dynamic Dashboard Grid Strings
            "grid_view" -> if (isBn) "গ্রিড ভিউ 🔲" else "Grid View 🔲"
            "list_view" -> if (isBn) "লিস্ট ভিউ 📜" else "List View 📜"
            "quick_launch_tools" -> if (isBn) "কুইক লাঞ্চ হাব 🚀" else "Quick Launch Hub 🚀"
            "smart_routine_launcher" -> if (isBn) "স্মার্ট ডে রুটিন" else "Smart Day Routine"
            "smart_routine_desc" -> if (isBn) "এক ক্লিকে আজকের পুরো শিডিউল তৈরি করুন" else "Auto-generate full day schedule in 1-click"
            "focus_session" -> if (isBn) "পোমোডোরো সেসন" else "Pomodoro Session"
            "focus_session_desc" -> if (isBn) "২৫ মিনিটের ডিপ ওয়ার্ক টাইমার" else "25-min deep work timer"
            "habit_checkin" -> if (isBn) "হ্যাবিট চেক-ইন" else "Habit Check-In"
            "habit_checkin_desc" -> if (isBn) "আজকের লক্ষ্য ও স্ট্রিক আপডেট করুন" else "Update daily streaks & goals"
            "smart_ai_insights" -> if (isBn) "এআই অ্যাসিস্ট্যান্ট" else "AI Assistant"
            "smart_ai_desc" -> if (isBn) "সময়সূচী বিশ্লেষণ ও ওভারলোড প্রতিরোধ" else "Analyze schedule & prevent overload"


            else -> key
        }
    }
}
