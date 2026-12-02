package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.ChartCard
import com.example.core.designsystem.ChartEntry
import com.example.core.designsystem.EmptyState
import com.example.core.designsystem.FormField
import com.example.core.designsystem.GlassBottomSheet
import com.example.core.designsystem.GlassButton
import com.example.core.designsystem.GlassCard
import com.example.core.designsystem.GlassOutlinedButton
import com.example.core.designsystem.GlassTopBar
import com.example.core.designsystem.ProgressBar
import com.example.core.designsystem.WellnessDisclaimerBanner
import com.example.domain.DateKeyUtils
import com.example.domain.FitnessCalculationEngine
import com.example.domain.UnitSystem
import com.example.ui.theme.BelcTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.AppUiState
import com.example.ui.viewmodel.FitnessUiState
import com.example.ui.viewmodel.FitnessViewModel

private enum class FitnessSubTab(val label: String) {
    WORKOUTS("Workouts"),
    LIBRARY("Exercises"),
    BUILDER("Builder"),
    ACTIVITY("Steps & Sleep"),
    BODY("Weight & Body")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FitnessScreen(
    appState: AppUiState,
    fitnessState: FitnessUiState,
    viewModel: FitnessViewModel
) {
    val palette = BelcTheme.palette
    var activeTab by remember { mutableStateOf(FitnessSubTab.WORKOUTS) }
    val dateKey = appState.selectedDateKey
    val unitSystem = appState.settings.unitSystem

    var showManualWorkoutSheet by remember { mutableStateOf(false) }
    var showFinishWorkoutSheet by remember { mutableStateOf(false) }
    var showStepsSheet by remember { mutableStateOf(false) }
    var showWeightSheet by remember { mutableStateOf(false) }
    var showMeasurementSheet by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxSize()) {
            GlassTopBar(
                title = "Fitness Studio",
                subtitle = "Workouts, exercises, activity & body tracking"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FitnessSubTab.entries.forEach { tab ->
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        label = { Text(tab.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.deepEmerald,
                            selectedLabelColor = palette.accentMint
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))

            when (activeTab) {
                FitnessSubTab.WORKOUTS -> {
                    val live = fitnessState.liveWorkout
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 112.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            if (live.isActive) {
                                GlassCard(glowEmerald = true, elevated = true) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(live.title, style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                                            Text("${live.activityType} · ${live.completedSets} sets logged", style = MaterialTheme.typography.bodyMedium, color = palette.accentMint)
                                        }
                                        Text(
                                            text = formatMmSs(live.elapsedSeconds),
                                            style = MaterialTheme.typography.displaySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                            color = palette.primaryEmerald
                                        )
                                    }
                                    if (live.restRemainingSeconds > 0) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                "Rest timer: ${live.restRemainingSeconds}s",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = palette.warning
                                            )
                                            GlassOutlinedButton(text = "Skip Rest", onClick = { viewModel.skipRestTimer() })
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        GlassOutlinedButton(
                                            text = if (live.isPaused) "Resume" else "Pause",
                                            onClick = { viewModel.togglePauseWorkout() },
                                            icon = if (live.isPaused) Icons.Outlined.PlayArrow else Icons.Outlined.Pause,
                                            modifier = Modifier.weight(1f)
                                        )
                                        GlassOutlinedButton(
                                            text = "+Set / 60s",
                                            onClick = { viewModel.triggerRestTimer(60) },
                                            icon = Icons.Outlined.Timer,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        GlassOutlinedButton(
                                            text = "Discard",
                                            onClick = { viewModel.cancelWorkout() },
                                            isDanger = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        GlassButton(
                                            text = "Finish & Save",
                                            onClick = { showFinishWorkoutSheet = true },
                                            icon = Icons.Outlined.Stop,
                                            hapticOnClick = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            } else {
                                GlassCard(glowEmerald = true) {
                                    Text("Start or Log a Session", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "Run a live timer with rest intervals or record a past workout. Energy burns are labeled Estimated.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.textSecondary
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        GlassButton(
                                            text = "Start Live",
                                            onClick = { viewModel.startWorkout("Live Training", "Gym / Home") },
                                            icon = Icons.Outlined.PlayArrow,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("start_live_workout_button")
                                        )
                                        GlassOutlinedButton(
                                            text = "Log Past",
                                            onClick = { showManualWorkoutSheet = true },
                                            icon = Icons.Outlined.Add,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("log_past_workout_button")
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            val recentKeys = DateKeyUtils.recentDateKeys(dateKey, 7)
                            val chartData = recentKeys.map { k ->
                                val mins = fitnessState.sessions.filter { it.dateKey == k }.sumOf { it.durationMinutes }
                                ChartEntry(DateKeyUtils.formatShortDay(k), if (mins > 0) mins.toFloat() else null, k == dateKey)
                            }
                            ChartCard(
                                title = "Weekly Training Minutes",
                                subtitle = "Last 7 days",
                                entries = chartData,
                                unitLabel = "min",
                                emptyNote = "Log your first workout to populate your weekly bar chart."
                            )
                        }

                        item {
                            Text("Session History", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                        }

                        if (fitnessState.sessions.isEmpty()) {
                            item {
                                EmptyState(
                                    icon = Icons.Outlined.FitnessCenter,
                                    title = "No workouts recorded yet",
                                    message = "Start a live timer or log a walk, run, gym, or mobility session.",
                                    actionText = "Log Workout",
                                    onAction = { showManualWorkoutSheet = true }
                                )
                            }
                        } else {
                            items(fitnessState.sessions, key = { it.id }) { session ->
                                GlassCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(session.title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                            Text(
                                                "${DateKeyUtils.formatDisplayDate(session.dateKey)} · ${session.activityType} · ${session.durationMinutes} min · RPE ${session.rpe}/10",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = palette.textSecondary
                                            )
                                            if (session.estimatedCalories != null) {
                                                Text(
                                                    "~${session.estimatedCalories} kcal (Estimated)",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = palette.accentMint
                                                )
                                            }
                                            if (session.notes.isNotBlank()) {
                                                Text(session.notes, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                                            }
                                        }
                                        IconButton(onClick = { viewModel.deleteWorkoutSession(session) }) {
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete workout", tint = palette.danger)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                FitnessSubTab.LIBRARY -> {
                    ExerciseLibraryPane(
                        exercises = fitnessState.exercises,
                        onAddToBuilder = {
                            viewModel.addExerciseToBuilder(it)
                            activeTab = FitnessSubTab.BUILDER
                        },
                        onCreateCustomExercise = { name, muscle, eq, diff, instr ->
                            viewModel.addCustomExercise(name, muscle, eq, diff, instr)
                        }
                    )
                }

                FitnessSubTab.BUILDER -> {
                    WorkoutBuilderPane(
                        builderItems = fitnessState.builderItems,
                        templates = fitnessState.templates,
                        onMoveItem = { idx, delta -> viewModel.moveBuilderItem(idx, delta) },
                        onRemoveItem = { idx -> viewModel.removeBuilderItem(idx) },
                        onSaveTemplate = { name, focus -> viewModel.saveBuilderAsTemplate(name, focus) },
                        onStartTemplate = { tpl ->
                            viewModel.startWorkout(tpl.name, tpl.focusArea)
                            activeTab = FitnessSubTab.WORKOUTS
                        },
                        onDeleteTemplate = { tpl -> viewModel.deleteTemplate(tpl) },
                        onBrowseLibrary = { activeTab = FitnessSubTab.LIBRARY }
                    )
                }

                FitnessSubTab.ACTIVITY -> {
                    val todaySteps = fitnessState.activityLogs.filter { it.dateKey == dateKey }.sumOf { it.steps }
                    val stepGoal = appState.profile.dailyStepGoal.coerceAtLeast(1000)
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 112.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            GlassCard(glowEmerald = true) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Daily Steps", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                                        Text("Source: Manual Entry (no sensor claims)", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                                    }
                                    Text("$todaySteps / $stepGoal", style = MaterialTheme.typography.titleMedium, color = palette.accentMint)
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                ProgressBar(progress = todaySteps.toFloat() / stepGoal.toFloat())
                                Spacer(modifier = Modifier.height(12.dp))
                                GlassButton(
                                    text = "Log Steps & Active Minutes",
                                    onClick = { showStepsSheet = true },
                                    icon = Icons.AutoMirrored.Outlined.DirectionsWalk,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        if (fitnessState.activityLogs.isNotEmpty()) {
                            items(fitnessState.activityLogs, key = { it.id }) { log ->
                                GlassCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("${log.steps} steps · ${log.activeMinutes} active min", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                            Text("${DateKeyUtils.formatDisplayDate(log.dateKey)} · ${log.sourceLabel}", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                                        }
                                        IconButton(onClick = { viewModel.deleteActivityLog(log) }) {
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete activity log", tint = palette.danger)
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Text("Sleep Logs", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                        }

                        if (fitnessState.sleepLogs.isEmpty()) {
                            item {
                                Text(
                                    "No sleep logs yet. Tap the Sleep Recovery card on Home to record bedtime & wake time.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textSecondary
                                )
                            }
                        } else {
                            items(fitnessState.sleepLogs, key = { it.id }) { sleep ->
                                GlassCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                "${sleep.durationMinutes / 60}h ${sleep.durationMinutes % 60}m · Quality ${sleep.qualityScore}/5",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = palette.textPrimary
                                            )
                                            Text(
                                                "${DateKeyUtils.formatDisplayDate(sleep.dateKey)} · ${sleep.bedtimeLabel} – ${sleep.wakeTimeLabel}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = palette.textSecondary
                                            )
                                        }
                                        IconButton(onClick = { viewModel.deleteSleepLog(sleep) }) {
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete sleep log", tint = palette.danger)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                FitnessSubTab.BODY -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 112.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (appState.settings.hideWeightAndBmi) {
                            item {
                                WellnessDisclaimerBanner(
                                    text = "Weight and BMI tracking visuals are hidden per your Profile preference. You can still log non-weight body milestones or re-enable in Settings.",
                                    isSafetyWarning = false
                                )
                            }
                        } else {
                            item {
                                val recentKeys = DateKeyUtils.recentDateKeys(dateKey, 7)
                                val chartEntries = recentKeys.map { k ->
                                    val entry = fitnessState.weightLogs.firstOrNull { it.dateKey == k }
                                    val displayVal = entry?.weightKg?.let {
                                        if (unitSystem == UnitSystem.METRIC) it.toFloat() else FitnessCalculationEngine.kgToLbs(it).toFloat()
                                    }
                                    ChartEntry(DateKeyUtils.formatShortDay(k), displayVal, k == dateKey)
                                }
                                ChartCard(
                                    title = "Weight Trend",
                                    subtitle = "Last 7 days",
                                    entries = chartEntries,
                                    unitLabel = if (unitSystem == UnitSystem.METRIC) "kg" else "lb",
                                    emptyNote = "No weight check-ins logged this week."
                                )
                            }

                            item {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    GlassButton(
                                        text = "Log Weight",
                                        onClick = { showWeightSheet = true },
                                        icon = Icons.Outlined.MonitorWeight,
                                        modifier = Modifier.weight(1f)
                                    )
                                    GlassOutlinedButton(
                                        text = "Measurements",
                                        onClick = { showMeasurementSheet = true },
                                        icon = Icons.Outlined.Add,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            items(fitnessState.weightLogs, key = { it.id }) { log ->
                                GlassCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                FitnessCalculationEngine.formatWeight(log.weightKg, unitSystem),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = palette.textPrimary
                                            )
                                            Text(
                                                "${DateKeyUtils.formatDisplayDate(log.dateKey)} ${if (log.note.isNotBlank()) "· ${log.note}" else ""}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = palette.textSecondary
                                            )
                                        }
                                        IconButton(onClick = { viewModel.deleteWeightLog(log) }) {
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete weight log", tint = palette.danger)
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Text("Body Measurements", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                        }
                        if (fitnessState.measurements.isEmpty()) {
                            item {
                                GlassOutlinedButton(
                                    text = "Add Waist / Hips / Chest / Arm Log",
                                    onClick = { showMeasurementSheet = true },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        } else {
                            items(fitnessState.measurements, key = { it.id }) { item ->
                                val parts = buildList {
                                    item.waistCm?.let { add("Waist ${FitnessCalculationEngine.formatLength(it, unitSystem)}") }
                                    item.hipsCm?.let { add("Hips ${FitnessCalculationEngine.formatLength(it, unitSystem)}") }
                                    item.chestCm?.let { add("Chest ${FitnessCalculationEngine.formatLength(it, unitSystem)}") }
                                    item.armCm?.let { add("Arm ${FitnessCalculationEngine.formatLength(it, unitSystem)}") }
                                    item.thighCm?.let { add("Thigh ${FitnessCalculationEngine.formatLength(it, unitSystem)}") }
                                    item.neckCm?.let { add("Neck ${FitnessCalculationEngine.formatLength(it, unitSystem)}") }
                                    if (item.customCm != null && item.customLabel.isNotBlank()) {
                                        add("${item.customLabel} ${FitnessCalculationEngine.formatLength(item.customCm, unitSystem)}")
                                    }
                                }.joinToString(" · ")
                                GlassCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(DateKeyUtils.formatDisplayDate(item.dateKey), style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                            Text(parts.ifEmpty { "Measurement recorded" }, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                                        }
                                        IconButton(onClick = { viewModel.deleteBodyMeasurement(item) }) {
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete measurement", tint = palette.danger)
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

    if (showManualWorkoutSheet) {
        var title by remember { mutableStateOf("") }
        var selectedType by remember { mutableStateOf("Gym") }
        var durationText by remember { mutableStateOf("35") }
        var distanceText by remember { mutableStateOf("") }
        var rpe by remember { mutableIntStateOf(6) }
        var notes by remember { mutableStateOf("") }
        val types = listOf("Walking", "Running", "Cycling", "Gym", "Home Workout", "Yoga", "Mobility", "Stretching", "Sports")

        GlassBottomSheet(onDismissRequest = { showManualWorkoutSheet = false }, title = "Log Workout") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                types.forEach { t ->
                    FilterChip(
                        selected = selectedType == t,
                        onClick = { selectedType = t },
                        label = { Text(t) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = palette.deepEmerald, selectedLabelColor = palette.accentMint)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            FormField(value = title, onValueChange = { title = it }, label = "Session Title", placeholder = selectedType)
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FormField(
                    value = durationText,
                    onValueChange = { durationText = it.filter(Char::isDigit) },
                    label = "Minutes",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                FormField(
                    value = distanceText,
                    onValueChange = { distanceText = it },
                    label = if (unitSystem == UnitSystem.METRIC) "Distance km (opt)" else "Distance mi (opt)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text("Perceived Effort (RPE $rpe/10)", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                (1..10).forEach { level ->
                    FilterChip(
                        selected = rpe == level,
                        onClick = { rpe = level },
                        label = { Text("$level") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = palette.deepEmerald, selectedLabelColor = palette.accentMint)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            FormField(value = notes, onValueChange = { notes = it }, label = "Notes (Optional)")
            Spacer(modifier = Modifier.height(14.dp))
            GlassButton(
                text = "Save Workout",
                onClick = {
                    val mins = durationText.toIntOrNull() ?: 30
                    val distRaw = distanceText.toDoubleOrNull()
                    val distKm = distRaw?.let { if (unitSystem == UnitSystem.METRIC) it else FitnessCalculationEngine.milesToKm(it) }
                    val intensity = when {
                        rpe >= 8 -> "Vigorous"
                        rpe >= 5 -> "Moderate"
                        else -> "Light"
                    }
                    viewModel.logManualWorkout(dateKey, title, selectedType, mins, distKm, intensity, rpe, notes, appState.profile.currentWeightKg)
                    showManualWorkoutSheet = false
                },
                hapticOnClick = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showFinishWorkoutSheet) {
        var rpe by remember { mutableIntStateOf(7) }
        var notes by remember { mutableStateOf("") }
        GlassBottomSheet(onDismissRequest = { showFinishWorkoutSheet = false }, title = "Finish Workout") {
            Text("Session Duration: ${formatMmSs(fitnessState.liveWorkout.elapsedSeconds)}", style = MaterialTheme.typography.titleMedium, color = palette.accentMint)
            Spacer(modifier = Modifier.height(10.dp))
            Text("How hard did it feel? (RPE $rpe/10)", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                (1..10).forEach { level ->
                    FilterChip(
                        selected = rpe == level,
                        onClick = { rpe = level },
                        label = { Text("$level") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = palette.deepEmerald, selectedLabelColor = palette.accentMint)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            FormField(value = notes, onValueChange = { notes = it }, label = "Session Notes (Optional)")
            Spacer(modifier = Modifier.height(14.dp))
            GlassButton(
                text = "Save Session",
                onClick = {
                    viewModel.finishAndSaveWorkout(rpe, notes, appState.profile.currentWeightKg)
                    showFinishWorkoutSheet = false
                },
                hapticOnClick = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showStepsSheet) {
        var stepsText by remember { mutableStateOf("") }
        var activeMinText by remember { mutableStateOf("20") }
        GlassBottomSheet(onDismissRequest = { showStepsSheet = false }, title = "Log Steps & Activity", subtitle = "Recorded as manual entry.") {
            FormField(value = stepsText, onValueChange = { stepsText = it.filter(Char::isDigit) }, label = "Steps", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            Spacer(modifier = Modifier.height(10.dp))
            FormField(value = activeMinText, onValueChange = { activeMinText = it.filter(Char::isDigit) }, label = "Active Minutes", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            Spacer(modifier = Modifier.height(14.dp))
            GlassButton(
                text = "Save Activity",
                onClick = {
                    val steps = stepsText.toIntOrNull() ?: 0
                    val mins = activeMinText.toIntOrNull() ?: 0
                    if (steps > 0 || mins > 0) {
                        viewModel.logActivitySteps(dateKey, steps, mins)
                        showStepsSheet = false
                    }
                },
                hapticOnClick = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showWeightSheet) {
        var weightText by remember { mutableStateOf("") }
        var noteText by remember { mutableStateOf("") }
        GlassBottomSheet(onDismissRequest = { showWeightSheet = false }, title = "Log Weight") {
            FormField(
                value = weightText,
                onValueChange = { weightText = it },
                label = if (unitSystem == UnitSystem.METRIC) "Weight (kg)" else "Weight (lb)",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
            Spacer(modifier = Modifier.height(10.dp))
            FormField(value = noteText, onValueChange = { noteText = it }, label = "Note (Optional)")
            Spacer(modifier = Modifier.height(14.dp))
            GlassButton(
                text = "Save Weight",
                onClick = {
                    val raw = weightText.toDoubleOrNull()
                    if (raw != null && raw > 0.0) {
                        val kg = if (unitSystem == UnitSystem.METRIC) raw else FitnessCalculationEngine.lbsToKg(raw)
                        viewModel.logWeightAndSyncProfile(dateKey, kg, noteText, appState.profile)
                        showWeightSheet = false
                    }
                },
                hapticOnClick = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showMeasurementSheet) {
        var waist by remember { mutableStateOf("") }
        var hips by remember { mutableStateOf("") }
        var chest by remember { mutableStateOf("") }
        var arm by remember { mutableStateOf("") }
        var thigh by remember { mutableStateOf("") }
        var neck by remember { mutableStateOf("") }
        val unitLabel = if (unitSystem == UnitSystem.METRIC) "cm" else "in"
        fun toCm(s: String): Double? = s.toDoubleOrNull()?.let {
            if (unitSystem == UnitSystem.METRIC) it else FitnessCalculationEngine.inchesToCm(it)
        }
        GlassBottomSheet(onDismissRequest = { showMeasurementSheet = false }, title = "Log Body Measurements ($unitLabel)") {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FormField(value = waist, onValueChange = { waist = it }, label = "Waist ($unitLabel)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                FormField(value = hips, onValueChange = { hips = it }, label = "Hips ($unitLabel)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FormField(value = chest, onValueChange = { chest = it }, label = "Chest ($unitLabel)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                FormField(value = arm, onValueChange = { arm = it }, label = "Arm ($unitLabel)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FormField(value = thigh, onValueChange = { thigh = it }, label = "Thigh ($unitLabel)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                FormField(value = neck, onValueChange = { neck = it }, label = "Neck ($unitLabel)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(14.dp))
            GlassButton(
                text = "Save Measurements",
                onClick = {
                    viewModel.logBodyMeasurement(dateKey, toCm(waist), toCm(hips), toCm(chest), toCm(arm), toCm(thigh), toCm(neck), "", null)
                    showMeasurementSheet = false
                },
                hapticOnClick = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private fun formatMmSs(totalSec: Int): String {
    val m = totalSec / 60
    val s = totalSec % 60
    return "%02d:%02d".format(m, s)
}
