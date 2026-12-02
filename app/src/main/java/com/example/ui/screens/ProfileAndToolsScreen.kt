package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.R
import com.example.core.designsystem.ChartCard
import com.example.core.designsystem.ChartEntry
import com.example.core.designsystem.EmptyState
import com.example.core.designsystem.FormField
import com.example.core.designsystem.GlassBottomSheet
import com.example.core.designsystem.GlassButton
import com.example.core.designsystem.GlassCard
import com.example.core.designsystem.GlassDialog
import com.example.core.designsystem.GlassOutlinedButton
import com.example.core.designsystem.GlassTopBar
import com.example.core.designsystem.ProgressBar
import com.example.core.designsystem.WellnessDisclaimerBanner
import com.example.data.local.UserProfileEntity
import com.example.domain.ActivityLevel
import com.example.domain.BmiAssessment
import com.example.domain.DateKeyUtils
import com.example.domain.FitnessCalculationEngine
import com.example.domain.FitnessGoalType
import com.example.domain.UnitSystem
import com.example.ui.theme.BelcTheme
import com.example.ui.viewmodel.AppUiState
import com.example.ui.viewmodel.AppViewModel
import com.example.ui.viewmodel.FitnessUiState
import com.example.ui.viewmodel.NutritionUiState
import com.example.ui.viewmodel.WellnessUiState
import com.example.ui.viewmodel.WellnessViewModel
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    appState: AppUiState,
    wellnessState: WellnessUiState,
    appViewModel: AppViewModel,
    wellnessViewModel: WellnessViewModel,
    onOpenAnalytics: () -> Unit,
    onOpenAchievements: () -> Unit
) {
    val palette = BelcTheme.palette
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val profile = appState.profile
    val settings = appState.settings
    val snapshot = appState.snapshot

    var showEditProfileSheet by remember { mutableStateOf(false) }
    var showGoalSheet by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }
    var exportStatus by remember { mutableStateOf<String?>(null) }

    var hasNotifPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }
    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            appViewModel.updateProfile(profile.copy(avatarUri = uri.toString()))
        }
    }

    fun shareExport(filename: String, mimeType: String, content: String) {
        runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(exportDir, filename)
            file.writeText(content)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Export BELC Fitness Data"))
            exportStatus = "Share sheet opened for $filename. Choose where to save or send it."
        }.onFailure {
            exportStatus = "Unable to open share dialog: ${it.localizedMessage}"
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassTopBar(
                    title = "Profile & Controls",
                    subtitle = stringResource(id = R.string.brand_tagline)
                )
            }

            // Profile Header Card
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    glowEmerald = true
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, palette.primaryEmerald, CircleShape)
                                .clickable {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (profile.avatarUri != null) {
                                AsyncImage(
                                    model = profile.avatarUri,
                                    contentDescription = "Profile photo",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Image(
                                    painter = painterResource(id = R.drawable.belc_emblem),
                                    contentDescription = stringResource(id = R.string.cd_belc_emblem),
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(profile.fullName, style = MaterialTheme.typography.headlineMedium, color = palette.textPrimary)
                            val goalEnum = runCatching { FitnessGoalType.valueOf(profile.fitnessGoal) }.getOrDefault(FitnessGoalType.GENERAL_FITNESS)
                            Text(goalEnum.label, style = MaterialTheme.typography.bodyMedium, color = palette.accentMint)
                            Text(
                                "${FitnessCalculationEngine.formatLength(profile.heightCm, settings.unitSystem)} · ${
                                    if (settings.hideWeightAndBmi) "Weight hidden"
                                    else FitnessCalculationEngine.formatWeight(profile.currentWeightKg, settings.unitSystem)
                                }",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                        }
                        GlassOutlinedButton(
                            text = "Edit",
                            onClick = { showEditProfileSheet = true }
                        )
                    }
                }
            }

            // Analytics & Achievements Entry Cards
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassCard(modifier = Modifier.weight(1f), onClick = onOpenAnalytics) {
                        Icon(Icons.Outlined.Analytics, contentDescription = null, tint = palette.primaryEmerald)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Analytics", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        Text("Weekly summaries", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                    }
                    GlassCard(modifier = Modifier.weight(1f), onClick = onOpenAchievements) {
                        Icon(Icons.Outlined.EmojiEvents, contentDescription = null, tint = palette.accentMint)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Achievements", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        Text("${wellnessState.achievements.count { it.unlocked }} / ${wellnessState.achievements.size} unlocked", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                    }
                }
            }

            // Fitness Calculation Engine Card
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Calculate, contentDescription = null, tint = palette.primaryEmerald)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Calculation Engine (${stringResource(id = R.string.estimated_label)})", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    when (val bmi = snapshot?.bmi) {
                        is BmiAssessment.AdultScreening -> {
                            Text("BMI Screening Indicator: ${bmi.value} (${bmi.category})", style = MaterialTheme.typography.titleMedium, color = palette.accentMint)
                            Text(bmi.note, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                        }
                        is BmiAssessment.YouthOrHidden -> {
                            Text(bmi.reason, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                        }
                        null -> Unit
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    val plan = snapshot?.caloriePlan
                    if (plan != null) {
                        if (plan.isSafeToCalculate) {
                            Text(
                                "Estimated BMR: ${plan.estimatedBmrKcal} kcal · TDEE: ${plan.estimatedTdeeKcal} kcal",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            Text(
                                "Suggested Daily Energy: ${plan.targetCaloriesKcal} kcal · Protein: ${plan.proteinMinGrams}–${plan.proteinMaxGrams} g",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.accentMint
                            )
                            if (plan.aggressiveRateWarning != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                WellnessDisclaimerBanner(text = plan.aggressiveRateWarning, isSafetyWarning = true)
                            }
                        } else if (plan.safetyMessage != null) {
                            WellnessDisclaimerBanner(text = plan.safetyMessage, isSafetyWarning = true)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(plan.formulaNote, style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
                    }
                }
            }

            // Goals & Milestones
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Goals & Milestones", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                        GlassOutlinedButton(
                            text = "Add Goal",
                            onClick = { showGoalSheet = true },
                            icon = Icons.Outlined.Add
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    if (wellnessState.goals.isEmpty()) {
                        Text(
                            "Create weight or non-weight goals (e.g., 12 workouts this month, daily mobility, walking consistency).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            wellnessState.goals.forEach { goal ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(goal.title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                        Text(
                                            "${goal.category} · ${goal.currentValue} / ${goal.targetValue} ${goal.unitLabel}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = palette.accentMint
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        ProgressBar(progress = (goal.currentValue / goal.targetValue.coerceAtLeast(0.1)).toFloat())
                                    }
                                    Row {
                                        GlassOutlinedButton(
                                            text = "+1",
                                            onClick = { wellnessViewModel.updateGoalProgress(goal, goal.currentValue + 1.0) }
                                        )
                                        IconButton(onClick = { wellnessViewModel.deleteGoal(goal) }) {
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete goal", tint = palette.danger)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Offline AI Coach Transparency Notice
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = palette.accentMint)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AI Fitness Coach (Offline Mode)", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "You selected local offline mode for this release. No data leaves your device and AI chat is disabled until a cloud AI backend is connected.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
            }

            // Settings & Preferences
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Text("Preferences & Privacy", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                    Spacer(modifier = Modifier.height(10.dp))

                    SettingSwitchRow(
                        title = "Dark Liquid-Glass Theme",
                        subtitle = "Default emerald night aesthetic",
                        checked = settings.darkThemeEnabled,
                        onCheckedChange = { appViewModel.setDarkTheme(it) },
                        testTag = "toggle_dark_theme"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SettingSwitchRow(
                        title = "Use Imperial Units (lb / in / fl oz)",
                        subtitle = "Internally stored in metric and formatted cleanly",
                        checked = settings.unitSystem == UnitSystem.IMPERIAL,
                        onCheckedChange = { appViewModel.setUnitSystem(if (it) UnitSystem.IMPERIAL else UnitSystem.METRIC) },
                        testTag = "toggle_imperial_units"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SettingSwitchRow(
                        title = "Hide Weight & BMI Metrics",
                        subtitle = "Focus on movement, nutrition, hydration, and habits",
                        checked = settings.hideWeightAndBmi,
                        onCheckedChange = { appViewModel.setHideWeightAndBmi(it) },
                        testTag = "toggle_hide_bmi"
                    )
                }
            }

            // Permissions & Reminders Center
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Notifications, contentDescription = null, tint = palette.primaryEmerald)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Notifications & Permissions", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        if (hasNotifPermission) "Notification permission: Granted" else "Notification permission: Not granted",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (hasNotifPermission) palette.accentMint else palette.warning
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (!hasNotifPermission) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                GlassButton(
                                    text = "Allow Notifications",
                                    onClick = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            GlassOutlinedButton(
                                text = "System Settings",
                                onClick = {
                                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                        data = Uri.fromParts("package", context.packageName, null)
                                    }
                                    context.startActivity(intent)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        SettingSwitchRow(
                            title = "Water Reminder Preferences",
                            subtitle = "Saves your preference only. Scheduled alerts are not active in this version.",
                            checked = settings.waterRemindersEnabled,
                            onCheckedChange = { appViewModel.updateReminder(water = it) }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SettingSwitchRow(
                            title = "Workout Reminder Preferences",
                            subtitle = "Saves your preference only. Scheduled alerts are not active in this version.",
                            checked = settings.workoutRemindersEnabled,
                            onCheckedChange = { appViewModel.updateReminder(workout = it) }
                        )
                    }
                }
            }

            // Data Export & Deletion
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Text("Your Data Control", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Export your local history anytime (JSON has all logs; CSV is a summary), or erase all records from this device.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GlassButton(
                            text = "Export JSON",
                            onClick = {
                                scope.launch {
                                    val json = wellnessViewModel.exportJson()
                                    shareExport("belc_fitness_export.json", "application/json", json)
                                }
                            },
                            icon = Icons.Outlined.Download,
                            modifier = Modifier.weight(1f)
                        )
                        GlassOutlinedButton(
                            text = "Export CSV",
                            onClick = {
                                scope.launch {
                                    val csv = wellnessViewModel.exportCsv()
                                    shareExport("belc_fitness_summary.csv", "text/csv", csv)
                                }
                            },
                            icon = Icons.Outlined.Download,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (exportStatus != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(exportStatus!!, style = MaterialTheme.typography.bodyMedium, color = palette.accentMint)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    GlassOutlinedButton(
                        text = "Delete All Local Data",
                        onClick = { showClearDialog = true },
                        icon = Icons.Outlined.DeleteForever,
                        isDanger = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    WellnessDisclaimerBanner(text = stringResource(id = R.string.wellness_disclaimer))
                }
            }
        }
    }

    if (showClearDialog) {
        GlassDialog(
            title = "Delete all local records?",
            message = "This permanently removes your logs, journal entries, habits, tasks, goals, and profile settings from this device.",
            confirmText = "Delete Everything",
            isDanger = true,
            onConfirm = {
                appViewModel.clearAllData()
                showClearDialog = false
            },
            onDismiss = { showClearDialog = false }
        )
    }

    if (showEditProfileSheet) {
        var name by remember { mutableStateOf(profile.fullName) }
        var focus by remember { mutableStateOf(profile.dailyFocus) }
        var allergies by remember { mutableStateOf(profile.allergies) }
        var activity by remember {
            mutableStateOf(runCatching { ActivityLevel.valueOf(profile.activityLevel) }.getOrDefault(ActivityLevel.MODERATE))
        }
        var goal by remember {
            mutableStateOf(runCatching { FitnessGoalType.valueOf(profile.fitnessGoal) }.getOrDefault(FitnessGoalType.GENERAL_FITNESS))
        }
        var weeklyRate by remember { mutableStateOf(profile.weeklyRateKg.toString()) }

        GlassBottomSheet(onDismissRequest = { showEditProfileSheet = false }, title = "Edit Profile") {
            FormField(value = name, onValueChange = { name = it }, label = "Display Name")
            Spacer(modifier = Modifier.height(8.dp))
            FormField(value = focus, onValueChange = { focus = it }, label = "Daily Focus")
            Spacer(modifier = Modifier.height(8.dp))
            FormField(value = allergies, onValueChange = { allergies = it }, label = "Allergies (comma-separated)")
            Spacer(modifier = Modifier.height(8.dp))
            Text("Activity Level", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ActivityLevel.entries.forEach { lvl ->
                    FilterChip(
                        selected = activity == lvl,
                        onClick = { activity = lvl },
                        label = { Text(lvl.label) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = palette.deepEmerald, selectedLabelColor = palette.accentMint)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Primary Goal", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FitnessGoalType.entries.forEach { g ->
                    FilterChip(
                        selected = goal == g,
                        onClick = { goal = g },
                        label = { Text(g.label) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = palette.deepEmerald, selectedLabelColor = palette.accentMint)
                    )
                }
            }
            if (goal.isWeightFocused) {
                Spacer(modifier = Modifier.height(8.dp))
                FormField(
                    value = weeklyRate,
                    onValueChange = { weeklyRate = it },
                    label = "Target Weekly Pace (kg/week)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    supportingText = "Safer pace is 0.25–0.5 kg/week"
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            GlassButton(
                text = "Save Profile",
                onClick = {
                    appViewModel.updateProfile(
                        profile.copy(
                            fullName = name.ifBlank { "Athlete" },
                            dailyFocus = focus,
                            allergies = allergies,
                            activityLevel = activity.name,
                            fitnessGoal = goal.name,
                            weeklyRateKg = weeklyRate.toDoubleOrNull() ?: 0.4
                        )
                    )
                    showEditProfileSheet = false
                },
                hapticOnClick = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showGoalSheet) {
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Consistency") }
        var target by remember { mutableStateOf("12") }
        var unit by remember { mutableStateOf("workouts") }
        GlassBottomSheet(onDismissRequest = { showGoalSheet = false }, title = "New Personal Goal") {
            FormField(value = title, onValueChange = { title = it }, label = "Goal Title", placeholder = "e.g. 12 strength sessions")
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Consistency", "Strength", "Mobility", "Walking", "Hydration").forEach { c ->
                    FilterChip(
                        selected = category == c,
                        onClick = { category = c },
                        label = { Text(c) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = palette.deepEmerald, selectedLabelColor = palette.accentMint)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FormField(value = target, onValueChange = { target = it }, label = "Target", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                FormField(value = unit, onValueChange = { unit = it }, label = "Unit", modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(14.dp))
            GlassButton(
                text = "Save Goal",
                onClick = {
                    val t = target.toDoubleOrNull() ?: 1.0
                    if (title.isNotBlank() && t > 0.0) {
                        wellnessViewModel.saveGoal(title, category, 0.0, t, unit.ifBlank { "units" }, "")
                        showGoalSheet = false
                    }
                },
                hapticOnClick = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun AnalyticsScreen(
    appState: AppUiState,
    fitnessState: FitnessUiState,
    nutritionState: NutritionUiState,
    onBack: () -> Unit
) {
    val palette = BelcTheme.palette
    val dateKey = appState.selectedDateKey
    val recent7 = remember(dateKey) { DateKeyUtils.recentDateKeys(dateKey, 7) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassTopBar(
                    title = "Analytics & Insights",
                    subtitle = "7-day recorded trends (gaps shown honestly)",
                    navigationIcon = {
                        GlassOutlinedButton(text = "Back", onClick = onBack)
                    }
                )
            }

            item {
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    ChartCard(
                        title = "Workouts (Minutes)",
                        subtitle = "Last 7 days",
                        entries = recent7.map { k ->
                            val mins = fitnessState.sessions.filter { it.dateKey == k }.sumOf { it.durationMinutes }
                            ChartEntry(DateKeyUtils.formatShortDay(k), if (mins > 0) mins.toFloat() else null, k == dateKey)
                        },
                        unitLabel = "min"
                    )
                }
            }

            item {
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    ChartCard(
                        title = "Hydration Intake",
                        subtitle = "Last 7 days",
                        entries = recent7.map { k ->
                            val ml = nutritionState.waterLogs.filter { it.dateKey == k }.sumOf { it.amountMl }
                            ChartEntry(DateKeyUtils.formatShortDay(k), if (ml > 0) ml.toFloat() else null, k == dateKey)
                        },
                        unitLabel = "ml"
                    )
                }
            }

            item {
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    ChartCard(
                        title = "Nutrition Calories",
                        subtitle = "Estimated intake across logged meals",
                        entries = recent7.map { k ->
                            val kcal = nutritionState.mealLogs.filter { it.dateKey == k }.sumOf { it.calories }
                            ChartEntry(DateKeyUtils.formatShortDay(k), if (kcal > 0) kcal.toFloat() else null, k == dateKey)
                        },
                        unitLabel = "kcal"
                    )
                }
            }

            item {
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    ChartCard(
                        title = "Sleep Duration",
                        subtitle = "Manual sleep logs",
                        entries = recent7.map { k ->
                            val hrs = fitnessState.sleepLogs.firstOrNull { it.dateKey == k }?.let { it.durationMinutes / 60f }
                            ChartEntry(DateKeyUtils.formatShortDay(k), hrs, k == dateKey)
                        },
                        unitLabel = "hrs"
                    )
                }
            }

            if (!appState.settings.hideWeightAndBmi) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        ChartCard(
                            title = "Weight Trend",
                            subtitle = "Last 7 days",
                            entries = recent7.map { k ->
                                val w = fitnessState.weightLogs.firstOrNull { it.dateKey == k }?.weightKg?.toFloat()
                                ChartEntry(DateKeyUtils.formatShortDay(k), w, k == dateKey)
                            },
                            unitLabel = "kg"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AchievementsScreen(
    wellnessState: WellnessUiState,
    onBack: () -> Unit
) {
    val palette = BelcTheme.palette
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassTopBar(
                    title = "Achievements",
                    subtitle = "Non-competitive personal milestones",
                    navigationIcon = {
                        GlassOutlinedButton(text = "Back", onClick = onBack)
                    }
                )
            }
            items(wellnessState.achievements, key = { it.id }) { ach ->
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    glowEmerald = ach.unlocked
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Outlined.EmojiEvents,
                            contentDescription = null,
                            tint = if (ach.unlocked) palette.primaryEmerald else palette.textSecondary,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ach.title, style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                            Text(ach.description, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                            Text(ach.progressLabel, style = MaterialTheme.typography.labelLarge, color = if (ach.unlocked) palette.accentMint else palette.textSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String = ""
) {
    val palette = BelcTheme.palette
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.bgPrimary,
                checkedTrackColor = palette.primaryEmerald
            ),
            modifier = if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier
        )
    }
}
