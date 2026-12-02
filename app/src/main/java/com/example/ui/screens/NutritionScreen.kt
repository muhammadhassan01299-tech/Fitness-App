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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WaterDrop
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.designsystem.ChartCard
import com.example.core.designsystem.ChartEntry
import com.example.core.designsystem.EmptyState
import com.example.core.designsystem.FormField
import com.example.core.designsystem.GlassBottomSheet
import com.example.core.designsystem.GlassButton
import com.example.core.designsystem.GlassCard
import com.example.core.designsystem.GlassIconButton
import com.example.core.designsystem.GlassOutlinedButton
import com.example.core.designsystem.GlassTopBar
import com.example.core.designsystem.ProgressBar
import com.example.core.designsystem.WaterProgress
import com.example.core.designsystem.WellnessDisclaimerBanner
import com.example.data.local.FoodItemEntity
import com.example.domain.DateKeyUtils
import com.example.domain.FitnessCalculationEngine
import com.example.domain.MealCategory
import com.example.ui.theme.BelcTheme
import com.example.ui.viewmodel.AppUiState
import com.example.ui.viewmodel.NutritionUiState
import com.example.ui.viewmodel.NutritionViewModel
import kotlin.math.roundToInt

private enum class NutritionSubTab(val label: String) {
    HYDRATION("Hydration"),
    MEALS("Meals & Food Search")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NutritionScreen(
    appState: AppUiState,
    nutritionState: NutritionUiState,
    viewModel: NutritionViewModel,
    onUpdateWaterGoal: (Int) -> Unit
) {
    val palette = BelcTheme.palette
    var activeTab by remember { mutableStateOf(NutritionSubTab.HYDRATION) }
    val dateKey = appState.selectedDateKey
    val unitSystem = appState.settings.unitSystem

    var showWaterGoalSheet by remember { mutableStateOf(false) }
    var showCustomCupSheet by remember { mutableStateOf(false) }
    var showCustomMealSheet by remember { mutableStateOf(false) }
    var selectedFoodForLog by remember { mutableStateOf<FoodItemEntity?>(null) }

    val dayWaterLogs = remember(nutritionState.waterLogs, dateKey) {
        nutritionState.waterLogs.filter { it.dateKey == dateKey }
    }
    val totalWaterMl = dayWaterLogs.sumOf { it.amountMl }
    val waterGoalMl = appState.profile.dailyWaterGoalMl.coerceAtLeast(500)
    val remainingWaterMl = (waterGoalMl - totalWaterMl).coerceAtLeast(0)
    val waterPct = ((totalWaterMl.toFloat() / waterGoalMl) * 100f).roundToInt().coerceIn(0, 100)

    val dayMealLogs = remember(nutritionState.mealLogs, dateKey) {
        nutritionState.mealLogs.filter { it.dateKey == dateKey }
    }
    val totalKcal = dayMealLogs.sumOf { it.calories }
    val totalProtein = dayMealLogs.sumOf { it.proteinG }
    val totalCarbs = dayMealLogs.sumOf { it.carbsG }
    val totalFat = dayMealLogs.sumOf { it.fatG }
    val totalFiber = dayMealLogs.sumOf { it.fiberG }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxSize()) {
            GlassTopBar(
                title = "Nutrition & Water",
                subtitle = DateKeyUtils.formatDisplayDate(dateKey),
                actions = {
                    if (activeTab == NutritionSubTab.HYDRATION) {
                        GlassIconButton(
                            icon = Icons.Outlined.Tune,
                            contentDescription = "Adjust hydration goal",
                            onClick = { showWaterGoalSheet = true }
                        )
                    }
                }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NutritionSubTab.entries.forEach { tab ->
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
                NutritionSubTab.HYDRATION -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 112.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Screenshot-inspired Water Balance Hero Card
                        item {
                            GlassCard(glowEmerald = true, elevated = true) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("You're hydrated by", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                                        Text("$waterPct%", style = MaterialTheme.typography.displayLarge, color = palette.primaryEmerald)
                                        Spacer(modifier = Modifier.height(12.dp))

                                        Text("Today's intake", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                                        Text(
                                            FitnessCalculationEngine.formatVolume(totalWaterMl, unitSystem),
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = palette.textPrimary
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))

                                        Text("Remaining", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                                        Text(
                                            if (remainingWaterMl == 0) "Goal reached" else FitnessCalculationEngine.formatVolume(remainingWaterMl, unitSystem),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = palette.accentMint
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            "Adjustable estimate (${FitnessCalculationEngine.formatVolume(waterGoalMl, unitSystem)}). Not a medical prescription.",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.textSecondary
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    WaterProgress(consumedMl = totalWaterMl, goalMl = waterGoalMl)
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    nutritionState.cupSizesMl.forEach { cupMl ->
                                        GlassButton(
                                            text = "+${FitnessCalculationEngine.formatVolume(cupMl, unitSystem)}",
                                            onClick = { viewModel.addWater(dateKey, cupMl, "${cupMl}ml cup") },
                                            hapticOnClick = true,
                                            modifier = Modifier.testTag("add_water_${cupMl}")
                                        )
                                    }
                                    GlassOutlinedButton(
                                        text = "Custom Cup",
                                        onClick = { showCustomCupSheet = true },
                                        icon = Icons.Outlined.Add
                                    )
                                }
                            }
                        }

                        item {
                            val recentKeys = DateKeyUtils.recentDateKeys(dateKey, 7)
                            val chartData = recentKeys.map { k ->
                                val ml = nutritionState.waterLogs.filter { it.dateKey == k }.sumOf { it.amountMl }
                                ChartEntry(DateKeyUtils.formatShortDay(k), if (ml > 0) ml.toFloat() else null, k == dateKey)
                            }
                            ChartCard(
                                title = "7-Day Hydration Trend",
                                subtitle = "Daily total intake",
                                entries = chartData,
                                unitLabel = "ml",
                                emptyNote = "Add your first glass of water to see weekly trends."
                            )
                        }

                        item {
                            Text("Today's Water Entries", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                        }
                        if (dayWaterLogs.isEmpty()) {
                            item {
                                EmptyState(
                                    icon = Icons.Outlined.WaterDrop,
                                    title = "No hydration logged today",
                                    message = "Tap any quick-add cup size above to record your intake."
                                )
                            }
                        } else {
                            items(dayWaterLogs, key = { it.id }) { log ->
                                GlassCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                FitnessCalculationEngine.formatVolume(log.amountMl, unitSystem),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = palette.textPrimary
                                            )
                                            Text(
                                                "${log.cupLabel} · ${DateKeyUtils.formatTime(log.createdAt)}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = palette.textSecondary
                                            )
                                        }
                                        IconButton(onClick = { viewModel.deleteWaterLog(log) }) {
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete water entry", tint = palette.danger)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                NutritionSubTab.MEALS -> {
                    var foodQuery by remember { mutableStateOf("") }
                    var activeCategory by remember { mutableStateOf(MealCategory.BREAKFAST) }
                    val targetKcal = appState.snapshot?.caloriePlan?.targetCaloriesKcal

                    val filteredFoods = remember(nutritionState.foodCatalog, foodQuery) {
                        if (foodQuery.isBlank()) nutritionState.foodCatalog
                        else nutritionState.foodCatalog.filter {
                            it.name.contains(foodQuery, ignoreCase = true) ||
                                it.dietaryTags.contains(foodQuery, ignoreCase = true)
                        }
                    }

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
                                        Text("Daily Nutrition Summary", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                                        Text(
                                            if (targetKcal != null) "Estimated target: $targetKcal kcal" else "Safety mode: tracking without calorie target",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = palette.accentMint
                                        )
                                    }
                                    Text("$totalKcal kcal", style = MaterialTheme.typography.headlineMedium, color = palette.primaryEmerald)
                                }
                                if (targetKcal != null && targetKcal > 0) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    ProgressBar(progress = totalKcal.toFloat() / targetKcal.toFloat())
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "Remaining: ${(targetKcal - totalKcal).coerceAtLeast(0)} kcal (${stringResource(id = R.string.estimated_label)})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.textSecondary
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    MacroMini("Protein", "${totalProtein.roundToInt()}g")
                                    MacroMini("Carbs", "${totalCarbs.roundToInt()}g")
                                    MacroMini("Fat", "${totalFat.roundToInt()}g")
                                    MacroMini("Fiber", "${totalFiber.roundToInt()}g")
                                }
                            }
                        }

                        if (appState.profile.allergies.isNotBlank()) {
                            item {
                                WellnessDisclaimerBanner(
                                    text = "Allergy watch active: ${appState.profile.allergies}. Check allergen labels on catalog foods before logging.",
                                    isSafetyWarning = true
                                )
                            }
                        }

                        item {
                            Text("Meal Category", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MealCategory.entries.forEach { cat ->
                                    FilterChip(
                                        selected = activeCategory == cat,
                                        onClick = { activeCategory = cat },
                                        label = { Text(cat.label) },
                                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = palette.deepEmerald, selectedLabelColor = palette.accentMint)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            GlassButton(
                                text = "Create Custom Meal / Food",
                                onClick = { showCustomMealSheet = true },
                                icon = Icons.Outlined.Add,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        item {
                            Text("Logged Meals (${dayMealLogs.size})", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                        }

                        if (dayMealLogs.isEmpty()) {
                            item {
                                EmptyState(
                                    icon = Icons.Outlined.Restaurant,
                                    title = "No meals logged today",
                                    message = "Search the local food catalog below or create a custom meal entry."
                                )
                            }
                        } else {
                            items(dayMealLogs, key = { it.id }) { meal ->
                                GlassCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(meal.foodName, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                            Text(
                                                "${meal.category} · ${meal.portionLabel} × ${meal.quantity} · ${meal.calories} kcal",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = palette.accentMint
                                            )
                                            Text(
                                                "P ${meal.proteinG.roundToInt()}g · C ${meal.carbsG.roundToInt()}g · F ${meal.fatG.roundToInt()}g",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = palette.textSecondary
                                            )
                                        }
                                        IconButton(onClick = { viewModel.deleteMealLog(meal) }) {
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete meal", tint = palette.danger)
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Local Food Reference Catalog", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                            Spacer(modifier = Modifier.height(6.dp))
                            FormField(
                                value = foodQuery,
                                onValueChange = { foodQuery = it },
                                label = "Search foods or dietary tags"
                            )
                        }

                        items(filteredFoods, key = { it.id }) { food ->
                            val allergenAlert = appState.profile.allergies.isNotBlank() &&
                                food.allergens.isNotBlank() &&
                                appState.profile.allergies.split(",").any { a ->
                                    a.trim().isNotEmpty() && food.allergens.contains(a.trim(), ignoreCase = true)
                                }
                            GlassCard(onClick = { selectedFoodForLog = food }) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(food.name, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                        Text(
                                            "${food.servingLabel} · ${food.calories} kcal · P ${food.proteinG.roundToInt()}g",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = palette.textSecondary
                                        )
                                        Text(
                                            buildString {
                                                append(food.sourceLabel)
                                                if (food.allergens.isNotBlank()) append(" · Allergens: ${food.allergens}")
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (allergenAlert) palette.warning else palette.accentMint
                                        )
                                    }
                                    IconButton(onClick = { viewModel.toggleFavoriteFood(food) }) {
                                        Icon(
                                            imageVector = if (food.isFavorite) Icons.Outlined.Star else Icons.Outlined.StarBorder,
                                            contentDescription = "Favorite food",
                                            tint = if (food.isFavorite) palette.warning else palette.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    selectedFoodForLog?.let { food ->
                        var qtyText by remember { mutableStateOf("1.0") }
                        var notes by remember { mutableStateOf("") }
                        GlassBottomSheet(
                            onDismissRequest = { selectedFoodForLog = null },
                            title = food.name,
                            subtitle = "${food.servingLabel} · ${food.calories} kcal (${food.sourceLabel})"
                        ) {
                            FormField(
                                value = qtyText,
                                onValueChange = { qtyText = it },
                                label = "Quantity (servings)",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            FormField(value = notes, onValueChange = { notes = it }, label = "Notes (Optional)")
                            Spacer(modifier = Modifier.height(14.dp))
                            GlassButton(
                                text = "Add to ${activeCategory.label}",
                                onClick = {
                                    val qty = qtyText.toDoubleOrNull() ?: 1.0
                                    viewModel.logMealFromFood(dateKey, activeCategory.label, "", food, qty, notes)
                                    selectedFoodForLog = null
                                },
                                hapticOnClick = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    if (showCustomMealSheet) {
                        var name by remember { mutableStateOf("") }
                        var portion by remember { mutableStateOf("1 bowl") }
                        var kcal by remember { mutableStateOf("") }
                        var protein by remember { mutableStateOf("") }
                        var carbs by remember { mutableStateOf("") }
                        var fat by remember { mutableStateOf("") }
                        var fiber by remember { mutableStateOf("") }
                        var customCat by remember { mutableStateOf("") }

                        GlassBottomSheet(onDismissRequest = { showCustomMealSheet = false }, title = "Log Custom Food / Meal") {
                            if (activeCategory == MealCategory.CUSTOM) {
                                FormField(value = customCat, onValueChange = { customCat = it }, label = "Custom Category Name")
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                            FormField(value = name, onValueChange = { name = it }, label = "Food / Meal Name")
                            Spacer(modifier = Modifier.height(8.dp))
                            FormField(value = portion, onValueChange = { portion = it }, label = "Portion Size")
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FormField(value = kcal, onValueChange = { kcal = it.filter(Char::isDigit) }, label = "Calories", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                                FormField(value = protein, onValueChange = { protein = it }, label = "Protein (g)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FormField(value = carbs, onValueChange = { carbs = it }, label = "Carbs (g)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                                FormField(value = fat, onValueChange = { fat = it }, label = "Fat (g)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                                FormField(value = fiber, onValueChange = { fiber = it }, label = "Fiber (g)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            GlassButton(
                                text = "Save Meal & Add to Catalog",
                                onClick = {
                                    if (name.isNotBlank()) {
                                        viewModel.logCustomMeal(
                                            dateKey = dateKey,
                                            category = if (activeCategory == MealCategory.CUSTOM && customCat.isNotBlank()) customCat else activeCategory.label,
                                            customCategoryName = customCat,
                                            foodName = name,
                                            portionLabel = portion,
                                            calories = kcal.toIntOrNull() ?: 0,
                                            proteinG = protein.toDoubleOrNull() ?: 0.0,
                                            carbsG = carbs.toDoubleOrNull() ?: 0.0,
                                            fatG = fat.toDoubleOrNull() ?: 0.0,
                                            fiberG = fiber.toDoubleOrNull() ?: 0.0,
                                            notes = "",
                                            saveToCatalog = true
                                        )
                                        showCustomMealSheet = false
                                    }
                                },
                                hapticOnClick = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }

    if (showWaterGoalSheet) {
        var goalText by remember { mutableStateOf(waterGoalMl.toString()) }
        GlassBottomSheet(
            onDismissRequest = { showWaterGoalSheet = false },
            title = "Daily Hydration Goal",
            subtitle = "Adjustable comfort target—not a strict medical rule."
        ) {
            FormField(
                value = goalText,
                onValueChange = { goalText = it.filter(Char::isDigit) },
                label = "Goal (ml)",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Spacer(modifier = Modifier.height(14.dp))
            GlassButton(
                text = "Save Goal",
                onClick = {
                    val ml = goalText.toIntOrNull()?.coerceIn(500, 6000) ?: 2200
                    onUpdateWaterGoal(ml)
                    showWaterGoalSheet = false
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showCustomCupSheet) {
        var cupMlText by remember { mutableStateOf("400") }
        GlassBottomSheet(onDismissRequest = { showCustomCupSheet = false }, title = "Custom Cup Size") {
            FormField(
                value = cupMlText,
                onValueChange = { cupMlText = it.filter(Char::isDigit) },
                label = "Volume (ml)",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Spacer(modifier = Modifier.height(14.dp))
            GlassButton(
                text = "Add Cup & Log Now",
                onClick = {
                    val ml = cupMlText.toIntOrNull()?.coerceIn(50, 2000) ?: 350
                    viewModel.addCustomCupSize(ml)
                    viewModel.addWater(dateKey, ml, "Custom Cup")
                    showCustomCupSheet = false
                },
                hapticOnClick = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun MacroMini(label: String, value: String) {
    val palette = BelcTheme.palette
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
        Text(label, style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
    }
}
