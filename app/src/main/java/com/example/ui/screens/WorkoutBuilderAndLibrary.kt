package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.EmptyState
import com.example.core.designsystem.FormField
import com.example.core.designsystem.GlassBottomSheet
import com.example.core.designsystem.GlassButton
import com.example.core.designsystem.GlassCard
import com.example.core.designsystem.GlassOutlinedButton
import com.example.core.designsystem.WellnessDisclaimerBanner
import com.example.data.local.ExerciseEntity
import com.example.data.local.WorkoutTemplateEntity
import com.example.ui.theme.BelcTheme
import com.example.ui.viewmodel.BuilderExerciseItem

@Composable
fun ExerciseLibraryPane(
    exercises: List<ExerciseEntity>,
    onAddToBuilder: (ExerciseEntity) -> Unit,
    onCreateCustomExercise: (String, String, String, String, String) -> Unit
) {
    val palette = BelcTheme.palette
    var query by remember { mutableStateOf("") }
    var locationFilter by remember { mutableStateOf("All") }
    var difficultyFilter by remember { mutableStateOf("All") }
    var selectedExercise by remember { mutableStateOf<ExerciseEntity?>(null) }
    var showCustomSheet by remember { mutableStateOf(false) }

    val filtered = remember(exercises, query, locationFilter, difficultyFilter) {
        exercises.filter { ex ->
            val matchesQuery = query.isBlank() ||
                ex.name.contains(query, ignoreCase = true) ||
                ex.muscleGroup.contains(query, ignoreCase = true) ||
                ex.equipment.contains(query, ignoreCase = true)
            val matchesLocation = locationFilter == "All" || ex.location.contains(locationFilter, ignoreCase = true)
            val matchesDifficulty = difficultyFilter == "All" || ex.difficulty.equals(difficultyFilter, ignoreCase = true)
            matchesQuery && matchesLocation && matchesDifficulty
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            FormField(
                value = query,
                onValueChange = { query = it },
                label = "Search exercises, muscles, equipment"
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Home", "Gym").forEach { loc ->
                    FilterChip(
                        selected = locationFilter == loc,
                        onClick = { locationFilter = loc },
                        label = { Text(loc) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = palette.deepEmerald, selectedLabelColor = palette.accentMint)
                    )
                }
                listOf("Beginner", "Intermediate").forEach { diff ->
                    FilterChip(
                        selected = difficultyFilter == diff,
                        onClick = { difficultyFilter = if (difficultyFilter == diff) "All" else diff },
                        label = { Text(diff) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = palette.deepEmerald, selectedLabelColor = palette.accentMint)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            GlassOutlinedButton(
                text = "Create Custom Exercise",
                onClick = { showCustomSheet = true },
                icon = Icons.Outlined.Add,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (filtered.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Outlined.FitnessCenter,
                    title = "No matching exercises",
                    message = "Try clearing filters or create your own custom exercise."
                )
            }
        } else {
            items(filtered, key = { it.id }) { ex ->
                GlassCard(onClick = { selectedExercise = ex }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ex.name, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                            Text(
                                "${ex.muscleGroup} · ${ex.equipment} · ${ex.location}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                            Text(
                                "${ex.difficulty} · ${ex.defaultSets}×${ex.defaultReps}",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.accentMint
                            )
                        }
                        GlassOutlinedButton(
                            text = "Add",
                            onClick = { onAddToBuilder(ex) }
                        )
                    }
                }
            }
        }
    }

    selectedExercise?.let { ex ->
        GlassBottomSheet(
            onDismissRequest = { selectedExercise = null },
            title = ex.name,
            subtitle = "${ex.muscleGroup} · ${ex.movementType} · ${ex.difficulty}"
        ) {
            Text("Equipment & Location", style = MaterialTheme.typography.titleMedium, color = palette.accentMint)
            Text("${ex.equipment} (${ex.location})", style = MaterialTheme.typography.bodyLarge, color = palette.textPrimary)
            Spacer(modifier = Modifier.height(10.dp))

            Text("Step-by-Step Form", style = MaterialTheme.typography.titleMedium, color = palette.accentMint)
            Text(ex.instructions, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
            Spacer(modifier = Modifier.height(10.dp))

            Text("Common Form Mistakes", style = MaterialTheme.typography.titleMedium, color = palette.warning)
            Text(ex.commonMistakes, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
            Spacer(modifier = Modifier.height(10.dp))

            Text("Beginner / Low-Impact Alternative", style = MaterialTheme.typography.titleMedium, color = palette.accentMint)
            Text(ex.beginnerAlternative, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
            Spacer(modifier = Modifier.height(10.dp))

            WellnessDisclaimerBanner(text = ex.safetyNotes)
            Spacer(modifier = Modifier.height(14.dp))
            GlassButton(
                text = "Add to Workout Builder",
                onClick = {
                    onAddToBuilder(ex)
                    selectedExercise = null
                },
                icon = Icons.Outlined.Add,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showCustomSheet) {
        var name by remember { mutableStateOf("") }
        var muscle by remember { mutableStateOf("") }
        var equipment by remember { mutableStateOf("Bodyweight") }
        var instructions by remember { mutableStateOf("") }
        GlassBottomSheet(onDismissRequest = { showCustomSheet = false }, title = "New Custom Exercise") {
            FormField(value = name, onValueChange = { name = it }, label = "Exercise Name")
            Spacer(modifier = Modifier.height(10.dp))
            FormField(value = muscle, onValueChange = { muscle = it }, label = "Target Muscle Group")
            Spacer(modifier = Modifier.height(10.dp))
            FormField(value = equipment, onValueChange = { equipment = it }, label = "Equipment")
            Spacer(modifier = Modifier.height(10.dp))
            FormField(value = instructions, onValueChange = { instructions = it }, label = "Form Cues / Notes", singleLine = false)
            Spacer(modifier = Modifier.height(14.dp))
            GlassButton(
                text = "Save Custom Exercise",
                onClick = {
                    if (name.isNotBlank()) {
                        onCreateCustomExercise(name, muscle, equipment, "Beginner", instructions)
                        showCustomSheet = false
                    }
                },
                hapticOnClick = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun WorkoutBuilderPane(
    builderItems: List<BuilderExerciseItem>,
    templates: List<WorkoutTemplateEntity>,
    onMoveItem: (Int, Int) -> Unit,
    onRemoveItem: (Int) -> Unit,
    onSaveTemplate: (String, String) -> Unit,
    onStartTemplate: (WorkoutTemplateEntity) -> Unit,
    onDeleteTemplate: (WorkoutTemplateEntity) -> Unit,
    onBrowseLibrary: () -> Unit
) {
    val palette = BelcTheme.palette
    var showSaveSheet by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(glowEmerald = true) {
                Text("Routine Builder (${builderItems.size} exercises)", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Pick exercises from the Library, reorder them here, and save reusable templates.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassOutlinedButton(
                        text = "Browse Exercises",
                        onClick = onBrowseLibrary,
                        icon = Icons.Outlined.Add,
                        modifier = Modifier.weight(1f)
                    )
                    GlassButton(
                        text = "Save Template",
                        onClick = { showSaveSheet = true },
                        enabled = builderItems.isNotEmpty(),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        itemsIndexed(builderItems, key = { idx, item -> "${item.exercise.id}_$idx" }) { index, item ->
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${index + 1}. ${item.exercise.name}", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        Text("${item.sets} sets × ${item.reps} · Rest ${item.restSeconds}s", style = MaterialTheme.typography.bodyMedium, color = palette.accentMint)
                    }
                    IconButton(onClick = { onMoveItem(index, -1) }, enabled = index > 0) {
                        Icon(Icons.Outlined.ArrowUpward, contentDescription = "Move up", tint = palette.textPrimary)
                    }
                    IconButton(onClick = { onMoveItem(index, 1) }, enabled = index < builderItems.lastIndex) {
                        Icon(Icons.Outlined.ArrowDownward, contentDescription = "Move down", tint = palette.textPrimary)
                    }
                    IconButton(onClick = { onRemoveItem(index) }) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove exercise", tint = palette.danger)
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text("Saved Workout Templates", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
        }

        items(templates, key = { it.id }) { tpl ->
            GlassCard {
                Text(tpl.name, style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                Spacer(modifier = Modifier.height(2.dp))
                Text("${tpl.focusArea} · ~${tpl.estimatedMinutes} min", style = MaterialTheme.typography.labelLarge, color = palette.accentMint)
                Spacer(modifier = Modifier.height(6.dp))
                Text(tpl.exercisesSummary, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassButton(
                        text = "Start Session",
                        onClick = { onStartTemplate(tpl) },
                        icon = Icons.Outlined.PlayArrow,
                        modifier = Modifier.weight(1f)
                    )
                    GlassOutlinedButton(
                        text = "Delete",
                        onClick = { onDeleteTemplate(tpl) },
                        isDanger = true
                    )
                }
            }
        }
    }

    if (showSaveSheet) {
        var name by remember { mutableStateOf("") }
        var focus by remember { mutableStateOf("Strength & Conditioning") }
        GlassBottomSheet(onDismissRequest = { showSaveSheet = false }, title = "Save Workout Template") {
            FormField(value = name, onValueChange = { name = it }, label = "Template Name", placeholder = "e.g. Push Day A")
            Spacer(modifier = Modifier.height(10.dp))
            FormField(value = focus, onValueChange = { focus = it }, label = "Focus Area")
            Spacer(modifier = Modifier.height(14.dp))
            GlassButton(
                text = "Save Template",
                onClick = {
                    if (name.isNotBlank()) {
                        onSaveTemplate(name, focus)
                        showSaveSheet = false
                    }
                },
                hapticOnClick = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
