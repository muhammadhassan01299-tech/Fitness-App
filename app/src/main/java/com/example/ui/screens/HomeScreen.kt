package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.designsystem.FormField
import com.example.core.designsystem.GlassBottomSheet
import com.example.core.designsystem.GlassButton
import com.example.core.designsystem.GlassCard
import com.example.core.designsystem.GlassIconButton
import com.example.core.designsystem.GlassTopBar
import com.example.core.designsystem.ProgressBar
import com.example.core.designsystem.ProgressRing
import com.example.core.designsystem.SleepAtmosphereCard
import com.example.domain.DateKeyUtils
import com.example.domain.FitnessCalculationEngine
import com.example.ui.theme.BelcTheme
import com.example.ui.viewmodel.AppUiState
import com.example.ui.viewmodel.FitnessUiState
import com.example.ui.viewmodel.NutritionUiState
import com.example.ui.viewmodel.WellnessUiState
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    appState: AppUiState,
    fitnessState: FitnessUiState,
    nutritionState: NutritionUiState,
    wellnessState: WellnessUiState,
    onShiftDate: (Int) -> Unit,
    onSelectToday: () -> Unit,
    onQuickAddWater: (Int) -> Unit,
    onQuickLogWeight: (Double, String) -> Unit,
    onQuickLogSleep: (String, String, Int, Int) -> Unit,
    onNavigateToTab: (String) -> Unit,
    onOpenPlanner: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenAchievements: () -> Unit
) {
    val palette = BelcTheme.palette
    val dateKey = appState.selectedDateKey
    val unitSystem = appState.settings.unitSystem
    val hideWeight = appState.settings.hideWeightAndBmi
    var isWeeklyView by remember { mutableStateOf(false) }

    var showWeightSheet by remember { mutableStateOf(false) }
    var showSleepSheet by remember { mutableStateOf(false) }

    val weekKeys = remember(dateKey) { DateKeyUtils.recentDateKeys(dateKey, 7).toSet() }
    val activeKeys = remember(dateKey, isWeeklyView, weekKeys) {
        if (isWeeklyView) weekKeys else setOf(dateKey)
    }

    val waterMl = nutritionState.waterLogs.filter { it.dateKey in activeKeys }.sumOf { it.amountMl }
    val waterTarget = appState.profile.dailyWaterGoalMl * if (isWeeklyView) 7 else 1
    val waterPct = ((waterMl.toFloat() / waterTarget.coerceAtLeast(1)) * 100f).roundToInt().coerceIn(0, 100)

    val mealCalories = nutritionState.mealLogs.filter { it.dateKey in activeKeys }.sumOf { it.calories }
    val workoutMinutes = fitnessState.sessions.filter { it.dateKey in activeKeys }.sumOf { it.durationMinutes }
    val workoutCount = fitnessState.sessions.count { it.dateKey in activeKeys }
    val stepsCount = fitnessState.activityLogs.filter { it.dateKey in activeKeys }.sumOf { it.steps }
    val sleepForDay = fitnessState.sleepLogs.firstOrNull { it.dateKey == dateKey }
    val latestWeight = fitnessState.weightLogs.firstOrNull()

    val habitsCompletedToday = wellnessState.habits.count { dateKey in it.completedDateKeys }
    val totalHabits = wellnessState.habits.size

    // Honest completion score calculated strictly from user-recorded check-ins
    val checkInSignals = listOf(
        (waterMl.toFloat() / waterTarget.coerceAtLeast(1)).coerceIn(0f, 1f),
        (stepsCount.toFloat() / (appState.profile.dailyStepGoal * if (isWeeklyView) 7 else 1).coerceAtLeast(1)).coerceIn(0f, 1f),
        if (workoutMinutes > 0) (workoutMinutes / 30f).coerceIn(0f, 1f) else 0f,
        if (sleepForDay != null) 1f else 0f
    )
    val readinessProgress = (checkInSignals.average()).toFloat().coerceIn(0f, 1f)
    val readinessPct = (readinessProgress * 100).roundToInt()

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                GlassTopBar(
                    title = "Hi, ${appState.profile.fullName}",
                    subtitle = appState.profile.dailyFocus,
                    navigationIcon = {
                        Image(
                            painter = painterResource(id = R.drawable.belc_emblem),
                            contentDescription = stringResource(id = R.string.cd_belc_emblem),
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                    },
                    actions = {
                        GlassIconButton(
                            icon = Icons.Outlined.EmojiEvents,
                            contentDescription = "Achievements",
                            onClick = onOpenAchievements,
                            tint = palette.accentMint
                        )
                    }
                )
            }

            // Date navigator & Daily/Weekly toggle
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GlassIconButton(
                            icon = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                            contentDescription = "Previous day",
                            onClick = { onShiftDate(-1) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        FilterChip(
                            selected = false,
                            onClick = onSelectToday,
                            label = {
                                Text(
                                    text = DateKeyUtils.formatDisplayDate(dateKey),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        GlassIconButton(
                            icon = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                            contentDescription = "Next day",
                            onClick = { onShiftDate(1) }
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = !isWeeklyView,
                            onClick = { isWeeklyView = false },
                            label = { Text("Daily") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.deepEmerald,
                                selectedLabelColor = palette.accentMint
                            )
                        )
                        FilterChip(
                            selected = isWeeklyView,
                            onClick = { isWeeklyView = true },
                            label = { Text("7D") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.deepEmerald,
                                selectedLabelColor = palette.accentMint
                            )
                        )
                    }
                }
            }

            // Hero Radial Progress Card (Screenshot Liquid-Glass Centerpiece)
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    glowEmerald = true,
                    elevated = true
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isWeeklyView) "7-Day Rhythm" else "Today's Rhythm",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textPrimary
                        )
                        Text(
                            text = stringResource(id = R.string.offline_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.accentMint
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        ProgressRing(
                            progress = readinessProgress,
                            centerTitle = "$readinessPct%",
                            centerSubtitle = if (readinessPct == 0) "Ready to log" else "Recorded progress",
                            size = 192.dp,
                            segmentedTicks = true
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (mealCalories > 0) {
                            "Nutrition logged: $mealCalories kcal (${stringResource(id = R.string.estimated_label)})"
                        } else {
                            "Only real logged entries appear here—no fabricated scores."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
            }

            // Quick Actions Strip
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionPill(
                        icon = Icons.Outlined.WaterDrop,
                        label = "+250ml Water",
                        onClick = { onQuickAddWater(250) },
                        testTag = "quick_water_button"
                    )
                    QuickActionPill(
                        icon = Icons.Outlined.Restaurant,
                        label = "Add Meal",
                        onClick = { onNavigateToTab("nutrition") },
                        testTag = "quick_meal_button"
                    )
                    QuickActionPill(
                        icon = Icons.Outlined.FitnessCenter,
                        label = "Workout",
                        onClick = { onNavigateToTab("fitness") },
                        testTag = "quick_workout_button"
                    )
                    if (!hideWeight) {
                        QuickActionPill(
                            icon = Icons.Outlined.MonitorWeight,
                            label = "Log Weight",
                            onClick = { showWeightSheet = true },
                            testTag = "quick_weight_button"
                        )
                    }
                    QuickActionPill(
                        icon = Icons.Outlined.EditNote,
                        label = "Add Note",
                        onClick = { onNavigateToTab("journal") },
                        testTag = "quick_note_button"
                    )
                }
            }

            // 2x2 Metric Tiles (Screenshot grid layout)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MetricTileCard(
                            icon = Icons.AutoMirrored.Outlined.DirectionsWalk,
                            value = if (stepsCount > 0) "$stepsCount" else "—",
                            label = "steps · Manual",
                            onClick = { onNavigateToTab("fitness") },
                            modifier = Modifier.weight(1f)
                        )
                        if (!hideWeight) {
                            MetricTileCard(
                                icon = Icons.Outlined.MonitorWeight,
                                value = latestWeight?.let {
                                    FitnessCalculationEngine.formatWeight(it.weightKg, unitSystem)
                                } ?: "—",
                                label = "latest weight",
                                onClick = { showWeightSheet = true },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            MetricTileCard(
                                icon = Icons.Outlined.LocalFireDepartment,
                                value = "$habitsCompletedToday / $totalHabits",
                                label = "habits done",
                                onClick = { onNavigateToTab("journal") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MetricTileCard(
                            icon = Icons.Outlined.FitnessCenter,
                            value = "${workoutMinutes}m",
                            label = "$workoutCount session(s)",
                            onClick = { onNavigateToTab("fitness") },
                            modifier = Modifier.weight(1f)
                        )
                        MetricTileCard(
                            icon = Icons.Outlined.WaterDrop,
                            value = "$waterPct%",
                            label = "${FitnessCalculationEngine.formatVolume(waterMl, unitSystem)} hydration",
                            onClick = { onNavigateToTab("nutrition") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Atmospheric Sleep Recovery Card (Screenshot Night/Cloud Card)
            item {
                val sleepDuration = sleepForDay?.let {
                    "${it.durationMinutes / 60}h ${it.durationMinutes % 60}m"
                } ?: "Tap to log"
                val qualityText = sleepForDay?.let {
                    when (it.qualityScore) {
                        5 -> "Great"
                        4 -> "Good"
                        3 -> "Fair"
                        else -> "Light"
                    }
                } ?: "Manual Sleep"
                val bedWake = sleepForDay?.let {
                    "Bed ${it.bedtimeLabel} · Wake ${it.wakeTimeLabel} (${it.sourceLabel})"
                } ?: "Record bedtime and wake time manually—no clinical claims."

                SleepAtmosphereCard(
                    durationLabel = sleepDuration,
                    qualityLabel = qualityText,
                    bedWakeLabel = bedWake,
                    onClick = { showSleepSheet = true },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            // Habits & Contextual Feature Shortcuts (Planner, Analytics, Achievements)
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
                        Text("Habits Today", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                        Text(
                            text = if (totalHabits == 0) "None yet" else "$habitsCompletedToday / $totalHabits",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.accentMint
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    ProgressBar(
                        progress = if (totalHabits == 0) 0f else habitsCompletedToday.toFloat() / totalHabits.toFloat()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (totalHabits == 0) {
                            "Create gentle daily or weekly routines in the Journal tab."
                        } else {
                            "Keep going at your own pace—missed days never reset your dignity."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_open_planner"),
                        onClick = onOpenPlanner
                    ) {
                        Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = palette.primaryEmerald)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Planner", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        Text("${wellnessState.tasks.count { !it.isCompleted }} open tasks", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                    }
                    GlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_open_analytics"),
                        onClick = onOpenAnalytics
                    ) {
                        Icon(Icons.Outlined.Analytics, contentDescription = null, tint = palette.accentMint)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Analytics", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        Text("Weekly trends", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                    }
                }
            }
        }
    }

    if (showWeightSheet) {
        var weightInput by remember { mutableStateOf("") }
        var noteInput by remember { mutableStateOf("") }
        GlassBottomSheet(
            onDismissRequest = { showWeightSheet = false },
            title = "Log Weight",
            subtitle = "Saved for ${DateKeyUtils.formatDisplayDate(dateKey)}"
        ) {
            FormField(
                value = weightInput,
                onValueChange = { weightInput = it },
                label = if (unitSystem == com.example.domain.UnitSystem.METRIC) "Weight (kg)" else "Weight (lb)",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
            Spacer(modifier = Modifier.height(10.dp))
            FormField(
                value = noteInput,
                onValueChange = { noteInput = it },
                label = "Note (Optional)",
                placeholder = "Morning check-in"
            )
            Spacer(modifier = Modifier.height(16.dp))
            GlassButton(
                text = "Save Weight",
                onClick = {
                    val raw = weightInput.toDoubleOrNull()
                    if (raw != null && raw > 0.0) {
                        val kg = if (unitSystem == com.example.domain.UnitSystem.METRIC) raw else FitnessCalculationEngine.lbsToKg(raw)
                        onQuickLogWeight(kg, noteInput.trim())
                        showWeightSheet = false
                    }
                },
                hapticOnClick = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showSleepSheet) {
        var bedtime by remember { mutableStateOf("23:15") }
        var wakeTime by remember { mutableStateOf("07:15") }
        var hoursText by remember { mutableStateOf("8.0") }
        var quality by remember { mutableStateOf(4) }
        GlassBottomSheet(
            onDismissRequest = { showSleepSheet = false },
            title = "Log Sleep",
            subtitle = "Manual sleep tracking—not a clinical sleep diagnosis."
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FormField(
                    value = bedtime,
                    onValueChange = { bedtime = it },
                    label = "Bedtime",
                    modifier = Modifier.weight(1f)
                )
                FormField(
                    value = wakeTime,
                    onValueChange = { wakeTime = it },
                    label = "Wake Time",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            FormField(
                value = hoursText,
                onValueChange = { hoursText = it },
                label = "Total Sleep (hours)",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text("Perceived Quality (1–5)", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (1..5).forEach { score ->
                    FilterChip(
                        selected = quality == score,
                        onClick = { quality = score },
                        label = { Text("$score") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.deepEmerald,
                            selectedLabelColor = palette.accentMint
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            GlassButton(
                text = "Save Sleep Log",
                onClick = {
                    val mins = ((hoursText.toDoubleOrNull() ?: 7.5) * 60).roundToInt()
                    onQuickLogSleep(bedtime.ifBlank { "23:00" }, wakeTime.ifBlank { "07:00" }, mins, quality)
                    showSleepSheet = false
                },
                hapticOnClick = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun QuickActionPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    val palette = BelcTheme.palette
    GlassCard(
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        onClick = onClick,
        modifier = Modifier.testTag(testTag)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = palette.primaryEmerald, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MetricTileCard(
    icon: ImageVector,
    value: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = BelcTheme.palette
    GlassCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = PaddingValues(16.dp)
    ) {
        Icon(icon, contentDescription = null, tint = palette.accentMint, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
