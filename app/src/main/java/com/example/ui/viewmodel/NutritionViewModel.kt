package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BelcRepository
import com.example.data.local.FoodItemEntity
import com.example.data.local.MealLogEntity
import com.example.data.local.UserPreferencesStore
import com.example.data.local.WaterLogEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NutritionUiState(
    val waterLogs: List<WaterLogEntity> = emptyList(),
    val mealLogs: List<MealLogEntity> = emptyList(),
    val foodCatalog: List<FoodItemEntity> = emptyList(),
    val cupSizesMl: List<Int> = listOf(250, 350, 500, 750)
)

class NutritionViewModel(
    private val repository: BelcRepository,
    private val prefs: UserPreferencesStore
) : ViewModel() {

    val uiState: StateFlow<NutritionUiState> = combine(
        repository.waterLogsFlow,
        repository.mealLogsFlow,
        repository.foodItemsFlow,
        repository.settingsFlow
    ) { water, meals, foods, settings ->
        NutritionUiState(
            waterLogs = water,
            mealLogs = meals,
            foodCatalog = foods,
            cupSizesMl = settings.customCupSizesMl
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NutritionUiState()
    )

    fun addWater(dateKey: String, amountMl: Int, cupLabel: String = "Cup") {
        viewModelScope.launch {
            repository.addWaterLog(
                WaterLogEntity(
                    dateKey = dateKey,
                    amountMl = amountMl.coerceIn(25, 3000),
                    cupLabel = cupLabel
                )
            )
        }
    }

    fun deleteWaterLog(log: WaterLogEntity) {
        viewModelScope.launch { repository.deleteWaterLog(log) }
    }

    fun addCustomCupSize(ml: Int) {
        viewModelScope.launch { prefs.addCustomCupSize(ml.coerceIn(50, 2000)) }
    }

    fun logMealFromFood(
        dateKey: String,
        category: String,
        customCategoryName: String,
        food: FoodItemEntity,
        quantity: Double,
        notes: String
    ) {
        val safeQty = quantity.coerceIn(0.1, 20.0)
        viewModelScope.launch {
            repository.addMealLog(
                MealLogEntity(
                    dateKey = dateKey,
                    category = category,
                    customCategoryName = customCategoryName,
                    foodName = food.name,
                    portionLabel = food.servingLabel,
                    quantity = safeQty,
                    calories = (food.calories * safeQty).toInt(),
                    proteinG = food.proteinG * safeQty,
                    carbsG = food.carbsG * safeQty,
                    fatG = food.fatG * safeQty,
                    fiberG = food.fiberG * safeQty,
                    notes = notes,
                    isEstimated = true
                )
            )
        }
    }

    fun logCustomMeal(
        dateKey: String,
        category: String,
        customCategoryName: String,
        foodName: String,
        portionLabel: String,
        calories: Int,
        proteinG: Double,
        carbsG: Double,
        fatG: Double,
        fiberG: Double,
        notes: String,
        saveToCatalog: Boolean
    ) {
        if (foodName.isBlank()) return
        viewModelScope.launch {
            if (saveToCatalog) {
                repository.addFoodItem(
                    FoodItemEntity(
                        name = foodName.trim(),
                        servingLabel = portionLabel.ifBlank { "1 serving" },
                        calories = calories.coerceAtLeast(0),
                        proteinG = proteinG.coerceAtLeast(0.0),
                        carbsG = carbsG.coerceAtLeast(0.0),
                        fatG = fatG.coerceAtLeast(0.0),
                        fiberG = fiberG.coerceAtLeast(0.0),
                        sourceLabel = "Custom User Entry",
                        isCustom = true
                    )
                )
            }
            repository.addMealLog(
                MealLogEntity(
                    dateKey = dateKey,
                    category = category,
                    customCategoryName = customCategoryName,
                    foodName = foodName.trim(),
                    portionLabel = portionLabel.ifBlank { "1 serving" },
                    quantity = 1.0,
                    calories = calories.coerceAtLeast(0),
                    proteinG = proteinG.coerceAtLeast(0.0),
                    carbsG = carbsG.coerceAtLeast(0.0),
                    fatG = fatG.coerceAtLeast(0.0),
                    fiberG = fiberG.coerceAtLeast(0.0),
                    notes = notes,
                    isEstimated = false
                )
            )
        }
    }

    fun toggleFavoriteFood(item: FoodItemEntity) {
        viewModelScope.launch { repository.toggleFavoriteFood(item) }
    }

    fun deleteMealLog(log: MealLogEntity) {
        viewModelScope.launch { repository.deleteMealLog(log) }
    }

    class Factory(
        private val repository: BelcRepository,
        private val prefs: UserPreferencesStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            NutritionViewModel(repository, prefs) as T
    }
}
