package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Loop
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.EmptyState
import com.example.core.designsystem.FormField
import com.example.core.designsystem.GlassBottomSheet
import com.example.core.designsystem.GlassButton
import com.example.core.designsystem.GlassCard
import com.example.core.designsystem.GlassTopBar
import com.example.domain.DateKeyUtils
import com.example.domain.TaskPriority
import com.example.ui.theme.BelcTheme
import com.example.ui.viewmodel.AppUiState
import com.example.ui.viewmodel.WellnessUiState
import com.example.ui.viewmodel.WellnessViewModel

enum class WellnessSubTab(val label: String) {
    JOURNAL("Journal"),
    HABITS("Habits"),
    PLANNER("Planner")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JournalAndPlannerScreen(
    appState: AppUiState,
    wellnessState: WellnessUiState,
    viewModel: WellnessViewModel,
    initialSubTab: WellnessSubTab = WellnessSubTab.JOURNAL
) {
    val palette = BelcTheme.palette
    var activeTab by remember(initialSubTab) { mutableStateOf(initialSubTab) }
    val dateKey = appState.selectedDateKey

    var showJournalSheet by remember { mutableStateOf(false) }
    var showHabitSheet by remember { mutableStateOf(false) }
    var showTaskSheet by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxSize()) {
            GlassTopBar(
                title = "Journal, Habits & Planner",
                subtitle = DateKeyUtils.formatDisplayDate(dateKey)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WellnessSubTab.entries.forEach { tab ->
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
                WellnessSubTab.JOURNAL -> {
                    var query by remember { mutableStateOf("") }
                    var favoritesOnly by remember { mutableStateOf(false) }
                    val filteredEntries = remember(wellnessState.journalEntries, query, favoritesOnly) {
                        wellnessState.journalEntries.filter { entry ->
                            val favOk = !favoritesOnly || entry.isFavorite
                            val qOk = query.isBlank() ||
                                entry.title.contains(query, ignoreCase = true) ||
                                entry.body.contains(query, ignoreCase = true) ||
                                entry.tags.contains(query, ignoreCase = true)
                            favOk && qOk
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 112.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            FormField(value = query, onValueChange = { query = it }, label = "Search reflections or tags")
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FilterChip(
                                    selected = favoritesOnly,
                                    onClick = { favoritesOnly = !favoritesOnly },
                                    label = { Text("Favorites") },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = palette.deepEmerald, selectedLabelColor = palette.accentMint)
                                )
                                GlassButton(
                                    text = "New Entry",
                                    onClick = { showJournalSheet = true },
                                    icon = Icons.Outlined.Add
                                )
                            }
                        }

                        if (filteredEntries.isEmpty()) {
                            item {
                                EmptyState(
                                    icon = Icons.Outlined.EditNote,
                                    title = "No journal entries yet",
                                    message = "Capture mood, energy, highlights, and gratitude privately on your device.",
                                    actionText = "Write Reflection",
                                    onAction = { showJournalSheet = true }
                                )
                            }
                        } else {
                            items(filteredEntries, key = { it.id }) { entry ->
                                GlassCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(entry.title, style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                                            Text(
                                                "${DateKeyUtils.formatDisplayDate(entry.dateKey)} · ${entry.mood} · Energy ${entry.energyLevel}/5",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = palette.accentMint
                                            )
                                        }
                                        Row {
                                            IconButton(onClick = { viewModel.toggleJournalFavorite(entry) }) {
                                                Icon(
                                                    if (entry.isFavorite) Icons.Outlined.Star else Icons.Outlined.StarBorder,
                                                    contentDescription = "Favorite entry",
                                                    tint = if (entry.isFavorite) palette.warning else palette.textSecondary
                                                )
                                            }
                                            IconButton(onClick = { viewModel.deleteJournalEntry(entry) }) {
                                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete entry", tint = palette.danger)
                                            }
                                        }
                                    }
                                    if (entry.body.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(entry.body, style = MaterialTheme.typography.bodyLarge, color = palette.textPrimary)
                                    }
                                    if (entry.gratitude.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text("Gratitude: ${entry.gratitude}", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                                    }
                                    if (entry.tags.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("#${entry.tags.replace(",", " #")}", style = MaterialTheme.typography.labelMedium, color = palette.primaryEmerald)
                                    }
                                }
                            }
                        }
                    }
                }

                WellnessSubTab.HABITS -> {
                    val recent7 = remember(dateKey) { DateKeyUtils.recentDateKeys(dateKey, 7) }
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
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Habit Routines", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                                        Text("Missed days never trigger guilt—simply pick back up today.", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                                    }
                                    GlassButton(
                                        text = "Add Habit",
                                        onClick = { showHabitSheet = true },
                                        icon = Icons.Outlined.Add
                                    )
                                }
                            }
                        }

                        if (wellnessState.habits.isEmpty()) {
                            item {
                                EmptyState(
                                    icon = Icons.Outlined.Loop,
                                    title = "No habits added yet",
                                    message = "Create small, realistic habits like a 10-minute walk, stretching, or evening screen-off.",
                                    actionText = "Create Habit",
                                    onAction = { showHabitSheet = true }
                                )
                            }
                        } else {
                            items(wellnessState.habits, key = { it.habit.id }) { item ->
                                val doneToday = dateKey in item.completedDateKeys
                                GlassCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.habit.name, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                            Text(
                                                "${item.habit.scheduleLabel} · Current ${item.currentStreak}d · Best ${item.bestStreak}d",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = palette.accentMint
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (doneToday) palette.primaryEmerald else palette.glassSurfaceElevated
                                                    )
                                                    .border(1.dp, palette.borderTop, CircleShape)
                                                    .clickable { viewModel.toggleHabitForDate(item.habit.id, dateKey) },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    Icons.Outlined.Check,
                                                    contentDescription = "Toggle habit for today",
                                                    tint = if (doneToday) palette.bgPrimary else palette.textSecondary
                                                )
                                            }
                                            IconButton(onClick = { viewModel.deleteHabit(item.habit) }) {
                                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete habit", tint = palette.danger)
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        recent7.forEach { k ->
                                            val completed = k in item.completedDateKeys
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(24.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (completed) palette.primaryEmerald.copy(alpha = 0.85f)
                                                            else palette.textSecondary.copy(alpha = 0.16f)
                                                        )
                                                        .clickable { viewModel.toggleHabitForDate(item.habit.id, k) }
                                                )
                                                Spacer(modifier = Modifier.height(3.dp))
                                                Text(DateKeyUtils.formatShortDay(k).take(1), style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                WellnessSubTab.PLANNER -> {
                    var scopeFilter by remember { mutableStateOf("All") }
                    val weekKeys = remember(dateKey) { DateKeyUtils.recentDateKeys(dateKey, 7).toSet() }
                    val filteredTasks = remember(wellnessState.tasks, scopeFilter, dateKey, weekKeys) {
                        when (scopeFilter) {
                            "Today" -> wellnessState.tasks.filter { it.dateKey == dateKey }
                            "Week" -> wellnessState.tasks.filter { it.dateKey in weekKeys }
                            else -> wellnessState.tasks
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 112.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("All", "Today", "Week").forEach { f ->
                                        FilterChip(
                                            selected = scopeFilter == f,
                                            onClick = { scopeFilter = f },
                                            label = { Text(f) },
                                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = palette.deepEmerald, selectedLabelColor = palette.accentMint)
                                        )
                                    }
                                }
                                GlassButton(
                                    text = "Add Task",
                                    onClick = { showTaskSheet = true },
                                    icon = Icons.Outlined.Add
                                )
                            }
                        }

                        if (filteredTasks.isEmpty()) {
                            item {
                                EmptyState(
                                    icon = Icons.Outlined.CalendarMonth,
                                    title = "No planner tasks yet",
                                    message = "Schedule workouts, meal prep, or personal recovery check-ins.",
                                    actionText = "Create Task",
                                    onAction = { showTaskSheet = true }
                                )
                            }
                        } else {
                            items(filteredTasks, key = { it.id }) { task ->
                                GlassCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = task.isCompleted,
                                            onCheckedChange = { viewModel.toggleTaskCompleted(task) },
                                            colors = CheckboxDefaults.colors(checkedColor = palette.primaryEmerald)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = task.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (task.isCompleted) palette.textSecondary else palette.textPrimary,
                                                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null
                                            )
                                            Text(
                                                text = "${DateKeyUtils.formatDisplayDate(task.dateKey)} · ${task.category} · ${task.priority}${if (task.isRecurring) " · Recurring" else ""}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = if (task.priority == "HIGH") palette.warning else palette.textSecondary
                                            )
                                            if (task.description.isNotBlank()) {
                                                Text(task.description, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                                            }
                                        }
                                        IconButton(onClick = { viewModel.deleteTask(task) }) {
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete task", tint = palette.danger)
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

    if (showJournalSheet) {
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        var mood by remember { mutableStateOf("Calm") }
        var energy by remember { mutableIntStateOf(4) }
        var gratitude by remember { mutableStateOf("") }
        var tags by remember { mutableStateOf("") }
        val moods = listOf("Calm", "Energized", "Grateful", "Focused", "Tired", "Stressed")

        GlassBottomSheet(onDismissRequest = { showJournalSheet = false }, title = "New Journal Reflection") {
            FormField(value = title, onValueChange = { title = it }, label = "Title", placeholder = "How today felt")
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                moods.forEach { m ->
                    FilterChip(
                        selected = mood == m,
                        onClick = { mood = m },
                        label = { Text(m) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = palette.deepEmerald, selectedLabelColor = palette.accentMint)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Energy Level ($energy/5)", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (1..5).forEach { e ->
                    FilterChip(
                        selected = energy == e,
                        onClick = { energy = e },
                        label = { Text("$e") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = palette.deepEmerald, selectedLabelColor = palette.accentMint)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            FormField(value = body, onValueChange = { body = it }, label = "Reflection", singleLine = false)
            Spacer(modifier = Modifier.height(8.dp))
            FormField(value = gratitude, onValueChange = { gratitude = it }, label = "Gratitude (Optional)")
            Spacer(modifier = Modifier.height(8.dp))
            FormField(value = tags, onValueChange = { tags = it }, label = "Tags (comma-separated)")
            Spacer(modifier = Modifier.height(14.dp))
            GlassButton(
                text = "Save Entry",
                onClick = {
                    viewModel.saveJournalEntry(dateKey, title, body, mood, energy, "", "", gratitude, tags)
                    showJournalSheet = false
                },
                hapticOnClick = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showHabitSheet) {
        var name by remember { mutableStateOf("") }
        var schedule by remember { mutableStateOf("Daily") }
        var category by remember { mutableStateOf("Wellness") }
        GlassBottomSheet(onDismissRequest = { showHabitSheet = false }, title = "New Habit") {
            FormField(value = name, onValueChange = { name = it }, label = "Habit Name", placeholder = "e.g. 15-min morning walk")
            Spacer(modifier = Modifier.height(8.dp))
            FormField(value = schedule, onValueChange = { schedule = it }, label = "Schedule", placeholder = "Daily, Mon/Wed/Fri...")
            Spacer(modifier = Modifier.height(8.dp))
            FormField(value = category, onValueChange = { category = it }, label = "Category")
            Spacer(modifier = Modifier.height(14.dp))
            GlassButton(
                text = "Save Habit",
                onClick = {
                    if (name.isNotBlank()) {
                        viewModel.addHabit(name, schedule, category)
                        showHabitSheet = false
                    }
                },
                hapticOnClick = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showTaskSheet) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Fitness") }
        var priority by remember { mutableStateOf(TaskPriority.MEDIUM) }
        var recurring by remember { mutableStateOf(false) }

        GlassBottomSheet(onDismissRequest = { showTaskSheet = false }, title = "New Planner Task") {
            FormField(value = title, onValueChange = { title = it }, label = "Task Title")
            Spacer(modifier = Modifier.height(8.dp))
            FormField(value = desc, onValueChange = { desc = it }, label = "Notes (Optional)")
            Spacer(modifier = Modifier.height(8.dp))
            FormField(value = category, onValueChange = { category = it }, label = "Category")
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TaskPriority.entries.forEach { p ->
                    FilterChip(
                        selected = priority == p,
                        onClick = { priority = p },
                        label = { Text(p.label) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = palette.deepEmerald, selectedLabelColor = palette.accentMint)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Recurring Routine", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                Switch(
                    checked = recurring,
                    onCheckedChange = { recurring = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = palette.bgPrimary, checkedTrackColor = palette.primaryEmerald)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            GlassButton(
                text = "Save Task",
                onClick = {
                    if (title.isNotBlank()) {
                        viewModel.addTask(dateKey, title, desc, category, priority.name, recurring)
                        showTaskSheet = false
                    }
                },
                hapticOnClick = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
