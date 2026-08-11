package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.notifications.NotificationHelper
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppStrings
import com.example.viewmodel.PlannerViewModel

@Composable
fun SettingsScreen(viewModel: PlannerViewModel) {
    val context = LocalContext.current
    val themeMode by viewModel.themeMode.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()

    var showExportDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var showClearDataDialog by remember { mutableStateOf(false) }
    var jsonExportText by remember { mutableStateOf("") }
    var jsonImportText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    AppStrings.get("settings_title", appLanguage),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    if (appLanguage == AppLanguage.BANGLA) "ভাষা, থিম এবং ব্যাকআপ কাস্টমাইজ করুন" else "Customize language, themes, notifications, and data backup",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Language Switcher Card (English / বাংলা)
        item {
            ElevatedCard(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            AppStrings.get("language", appLanguage),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilterChip(
                            selected = appLanguage == AppLanguage.ENGLISH,
                            onClick = { viewModel.setAppLanguage(AppLanguage.ENGLISH) },
                            label = { Text("English 🇬🇧") },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = appLanguage == AppLanguage.BANGLA,
                            onClick = { viewModel.setAppLanguage(AppLanguage.BANGLA) },
                            label = { Text("বাংলা 🇧🇩") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Appearance / Multiple Themes Selector Card
        item {
            val accentColor by viewModel.accentColor.collectAsState()
            val fontFamilyStyle by viewModel.fontFamilyStyle.collectAsState()
            val cardStyle by viewModel.cardStyle.collectAsState()
            val navStyle by viewModel.navStyle.collectAsState()
            val dashboardLayout by viewModel.dashboardLayout.collectAsState()

            ElevatedCard(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                AppStrings.get("theme_mode", appLanguage),
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                if (appLanguage == AppLanguage.BANGLA) "আপনার পছন্দের থিমটি বেছে নিন" else "Choose your favorite theme style",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    val themesList = listOf(
                        Triple("Minimal White", Color(0xFF0F172A), Color(0xFFFAFAFA)),
                        Triple("Midnight Black", Color(0xFF38BDF8), Color(0xFF000000)),
                        Triple("Ocean Blue", Color(0xFF00A8E8), Color(0xFF0B132B)),
                        Triple("Forest Green", Color(0xFF10B981), Color(0xFF051C14)),
                        Triple("Purple Neon", Color(0xFFA855F7), Color(0xFF0D0714)),
                        Triple("Light", Color(0xFF4F46E5), Color(0xFFF8FAFC)),
                        Triple("Dark", Color(0xFF6366F1), Color(0xFF0F172A)),
                        Triple("System", Color(0xFF10B981), Color(0xFF1E293B))
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        themesList.chunked(2).forEach { rowThemes ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowThemes.forEach { (themeId, primaryCol, bgCol) ->
                                    val isSelected = themeMode == themeId
                                    val displayName = when (themeId) {
                                        "Minimal White" -> AppStrings.get("minimal_white", appLanguage)
                                        "Midnight Black" -> AppStrings.get("midnight_black", appLanguage)
                                        "Ocean Blue" -> AppStrings.get("ocean_blue", appLanguage)
                                        "Forest Green" -> AppStrings.get("forest_green", appLanguage)
                                        "Purple Neon" -> AppStrings.get("purple_neon", appLanguage)
                                        "Light" -> "Light ☀️"
                                        "Dark" -> "Dark 🌙"
                                        else -> "System 📱"
                                    }

                                    Surface(
                                        onClick = { viewModel.setThemeMode(themeId) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                // Dual Color Preview Dots
                                                Box(
                                                    modifier = Modifier
                                                        .size(20.dp)
                                                        .clip(CircleShape)
                                                        .background(bgCol)
                                                        .padding(2.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(10.dp)
                                                            .clip(CircleShape)
                                                            .background(primaryCol)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = displayName,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                    fontSize = 12.sp,
                                                    maxLines = 1
                                                )
                                            }

                                            if (isSelected) {
                                                Icon(
                                                    Icons.Default.CheckCircle,
                                                    contentDescription = "Selected",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Full UI Personalization Card (Accent Color, Font, Card Style, Sidebar, Dashboard Layout)
        item {
            val accentColor by viewModel.accentColor.collectAsState()
            val fontFamilyStyle by viewModel.fontFamilyStyle.collectAsState()
            val cardStyle by viewModel.cardStyle.collectAsState()
            val navStyle by viewModel.navStyle.collectAsState()
            val dashboardLayout by viewModel.dashboardLayout.collectAsState()

            ElevatedCard(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoFixHigh, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                AppStrings.get("ui_personalization", appLanguage),
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                if (appLanguage == AppLanguage.BANGLA) "অ্যাকসেন্ট কালার, ফন্ট, কার্ড, সাইডবার ও ড্যাশবোর্ড কাস্টমাইজ করুন" else "Customize accent color, typography, card style, navigation & dashboard layout",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 1. Accent Color Customization
                    Text(
                        text = AppStrings.get("accent_color", appLanguage),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = AppStrings.get("accent_color_desc", appLanguage),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val accentColorsList = listOf(
                        "Indigo" to Color(0xFF4F46E5),
                        "Emerald" to Color(0xFF10B981),
                        "Cyan" to Color(0xFF06B6D4),
                        "Purple" to Color(0xFFA855F7),
                        "Rose" to Color(0xFFF43F5E),
                        "Crimson" to Color(0xFFEF4444),
                        "Sunset" to Color(0xFFF59E0B),
                        "Amber" to Color(0xFFEAB308)
                    )

                    androidx.compose.foundation.lazy.LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(accentColorsList.size) { index ->
                            val (colorName, colorValue) = accentColorsList[index]
                            val isSelected = accentColor == colorName

                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(colorValue)
                                    .clickable { viewModel.setAccentColor(colorName) }
                                    .padding(3.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = colorName,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(14.dp))

                    // 2. Font Style Customization
                    Text(
                        text = AppStrings.get("font_style", appLanguage),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val fontOptions = listOf(
                        "Default" to if (appLanguage == AppLanguage.BANGLA) "ডিফল্ট সাঞ্জ (Sans)" else "Default Sans",
                        "Serif" to if (appLanguage == AppLanguage.BANGLA) "সেরিফ ক্লাসিক (Serif)" else "Editorial Serif",
                        "Monospace" to if (appLanguage == AppLanguage.BANGLA) "টেক মোনো (Monospace)" else "Tech Monospace",
                        "Cursive" to if (appLanguage == AppLanguage.BANGLA) "কার্সিভ ফ্রেন্ডলি (Rounded)" else "Friendly Causal"
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        fontOptions.chunked(2).forEach { rowFonts ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowFonts.forEach { (fontKey, fontLabel) ->
                                    val isSelected = fontFamilyStyle == fontKey
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { viewModel.setFontFamilyStyle(fontKey) },
                                        label = {
                                            Text(
                                                fontLabel,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(14.dp))

                    // 3. Card Style Customization
                    Text(
                        text = AppStrings.get("card_style", appLanguage),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val cardStyleOptions = listOf(
                        "Glassmorphic" to if (appLanguage == AppLanguage.BANGLA) "✨ গ্লাসফিসম (Glass)" else "✨ Glassmorphic",
                        "Minimal" to if (appLanguage == AppLanguage.BANGLA) "🟦 মডার্ন মিনিমাল" else "🟦 Modern Minimal",
                        "Outlined" to if (appLanguage == AppLanguage.BANGLA) "🖼️ আউটলাইন বর্ডার" else "🖼️ Outlined Border",
                        "Elevated" to if (appLanguage == AppLanguage.BANGLA) "🔳 এলেভেটেড শ্যাডো" else "🔳 Elevated Shadows",
                        "Neon" to if (appLanguage == AppLanguage.BANGLA) "⚡ নিয়ন গ্লো" else "⚡ Neon Glow"
                    )

                    androidx.compose.foundation.lazy.LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(cardStyleOptions.size) { idx ->
                            val (cardKey, cardLabel) = cardStyleOptions[idx]
                            val isSelected = cardStyle == cardKey
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.setCardStyle(cardKey) },
                                label = {
                                    Text(
                                        cardLabel,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(14.dp))

                    // 4. Sidebar / Navigation Style Customization
                    Text(
                        text = AppStrings.get("nav_style", appLanguage),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val navStyleOptions = listOf(
                        "BottomBar" to if (appLanguage == AppLanguage.BANGLA) "🧭 বটম নেভিগেশন বার" else "🧭 Bottom Bar",
                        "Drawer" to if (appLanguage == AppLanguage.BANGLA) "☰ নেভিগেশন ড্রয়ার / সাইডবার" else "☰ Side Drawer",
                        "FloatingDock" to if (appLanguage == AppLanguage.BANGLA) "💊 ভাসমান পিল ডক (Dock)" else "💊 Floating Dock"
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        navStyleOptions.forEach { (navKey, navLabel) ->
                            val isSelected = navStyle == navKey
                            Surface(
                                onClick = { viewModel.setNavStyle(navKey) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        navLabel,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    if (isSelected) {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(14.dp))

                    // 5. Dashboard View Layout Customization
                    Text(
                        text = AppStrings.get("dashboard_layout", appLanguage),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val dashboardOptions = listOf(
                        "Standard" to if (appLanguage == AppLanguage.BANGLA) "🥞 স্ট্যান্ডার্ড স্ট্যাক (Standard)" else "🥞 Standard Stack",
                        "Compact" to if (appLanguage == AppLanguage.BANGLA) "📱 সংক্ষিপ্ত ওভারভিউ (Compact)" else "📱 Compact Overview",
                        "Grid" to if (appLanguage == AppLanguage.BANGLA) "🔲 গ্রিড ফোকাস (Grid)" else "🔲 Grid Focus",
                        "AnalyticsFirst" to if (appLanguage == AppLanguage.BANGLA) "📊 অ্যানালিটিক্স ফার্স্ট (Analytics First)" else "📊 Analytics First"
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        dashboardOptions.chunked(2).forEach { rowDash ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowDash.forEach { (dashKey, dashLabel) ->
                                    val isSelected = dashboardLayout == dashKey
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { viewModel.setDashboardLayout(dashKey) },
                                        label = {
                                            Text(
                                                dashLabel,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                fontSize = 12.sp
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }


        // Reminders & Notifications Test Card
        item {
            ElevatedCard(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            AppStrings.get("notifications_alarms", appLanguage),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        AppStrings.get("test_notification", appLanguage),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            NotificationHelper.triggerNotification(
                                context,
                                System.currentTimeMillis(),
                                "পরীক্ষা নোটিফিকেশন",
                                "নির্ধারিত রিমাইন্ডার এবং নোটিফিকেশন সচল রয়েছে!"
                            )
                            Toast.makeText(
                                context,
                                if (appLanguage == AppLanguage.BANGLA) "বাংলা নোটিফিকেশন পাঠানো হয়েছে!" else "Bangla Notification sent!",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(AppStrings.get("send_test_notification", appLanguage))
                    }
                }
            }
        }

        // Backup & JSON Data Sync Card
        item {
            ElevatedCard(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CloudSync, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            AppStrings.get("data_backup", appLanguage),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        if (appLanguage == AppLanguage.BANGLA) "আপনার সকল টাস্ক ও অভ্যাস ব্যাকআপ হিসেবে ফাইল বা টেক্সটে সংরক্ষণ করুন।" else "Export your tasks, categories, and habits as JSON data or restore from a JSON backup.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                jsonExportText = viewModel.exportDataAsJson()
                                showExportDialog = true
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.IosShare, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(AppStrings.get("export_json", appLanguage))
                        }

                        OutlinedButton(
                            onClick = { showImportDialog = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(AppStrings.get("import_json", appLanguage))
                        }
                    }
                }
            }
        }

        // Reset / Clear Data Danger Zone
        item {
            ElevatedCard(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            AppStrings.get("danger_zone", appLanguage),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        if (appLanguage == AppLanguage.BANGLA) "অ্যাপের সমস্ত টাস্ক ও ডেটা স্থায়ীভাবে মুছে ফেলুন।" else "Permanently erase all tasks, habits, and app records.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { showClearDataDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(AppStrings.get("clear_data", appLanguage), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Export Dialog
    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text(if (appLanguage == AppLanguage.BANGLA) "JSON ডেটা এক্সপোর্ট" else "JSON Data Export") },
            text = {
                OutlinedTextField(
                    value = jsonExportText,
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth().height(200.dp)
                )
            },
            confirmButton = {
                Button(onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("DailyPlannerBackup", jsonExportText))
                    Toast.makeText(
                        context,
                        if (appLanguage == AppLanguage.BANGLA) "ক্লিপবোর্ডে কপি করা হয়েছে!" else "Copied JSON to clipboard!",
                        Toast.LENGTH_SHORT
                    ).show()
                    showExportDialog = false
                }) {
                    Text(if (appLanguage == AppLanguage.BANGLA) "কপি করুন" else "Copy to Clipboard")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) { Text(AppStrings.get("cancel", appLanguage)) }
            }
        )
    }

    // Import Dialog
    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text(if (appLanguage == AppLanguage.BANGLA) "JSON ব্যাকআপ ইমপোর্ট" else "Import JSON Backup") },
            text = {
                Column {
                    Text(if (appLanguage == AppLanguage.BANGLA) "সঠিক JSON ব্যাকআপ টেক্সট পেস্ট করুন:" else "Paste valid backup JSON text below:", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = jsonImportText,
                        onValueChange = { jsonImportText = it },
                        modifier = Modifier.fillMaxWidth().height(180.dp),
                        placeholder = { Text(if (appLanguage == AppLanguage.BANGLA) "এখানে পেস্ট করুন..." else "Paste JSON here...") }
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (jsonImportText.isNotBlank()) {
                        val success = viewModel.importDataFromJson(jsonImportText)
                        if (success) {
                            Toast.makeText(
                                context,
                                if (appLanguage == AppLanguage.BANGLA) "ডেটা সফলভাবে ইমপোর্ট হয়েছে!" else "Data imported successfully!",
                                Toast.LENGTH_SHORT
                            ).show()
                            showImportDialog = false
                            jsonImportText = ""
                        } else {
                            Toast.makeText(
                                context,
                                if (appLanguage == AppLanguage.BANGLA) "ভুল JSON ফরম্যাট!" else "Invalid JSON format!",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }) {
                    Text(if (appLanguage == AppLanguage.BANGLA) "রিস্টোর করুন" else "Restore Data")
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) { Text(AppStrings.get("cancel", appLanguage)) }
            }
        )
    }

    // Clear Data Confirmation Dialog
    if (showClearDataDialog) {
        AlertDialog(
            onDismissRequest = { showClearDataDialog = false },
            title = { Text(if (appLanguage == AppLanguage.BANGLA) "ডেটা মোছার নিশ্চিতকরণ" else "Confirm Clear All Data") },
            text = { Text(if (appLanguage == AppLanguage.BANGLA) "আপনি কি সমস্ত টাস্ক ও অভ্যাস মুছে ফেলতে চান? এটি আর ফেরানো যাবে না।" else "Are you sure you want to delete all tasks, categories, and habits? This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearAllData()
                        Toast.makeText(context, if (appLanguage == AppLanguage.BANGLA) "সকল ডেটা মোছা হয়েছে" else "All data cleared", Toast.LENGTH_SHORT).show()
                        showClearDataDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(if (appLanguage == AppLanguage.BANGLA) "হ্যাঁ, সব মুছুন" else "Yes, Delete All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDataDialog = false }) { Text(AppStrings.get("cancel", appLanguage)) }
            }
        )
    }
}
