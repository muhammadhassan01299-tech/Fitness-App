package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.BelcAppRoot
import com.example.ui.viewmodel.AppViewModel
import com.example.ui.viewmodel.FitnessViewModel
import com.example.ui.viewmodel.NutritionViewModel
import com.example.ui.viewmodel.WellnessViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as BelcApplication).container

        setContent {
            val appViewModel: AppViewModel = viewModel(
                factory = AppViewModel.Factory(container.repository, container.preferencesStore)
            )
            val fitnessViewModel: FitnessViewModel = viewModel(
                factory = FitnessViewModel.Factory(container.repository)
            )
            val nutritionViewModel: NutritionViewModel = viewModel(
                factory = NutritionViewModel.Factory(container.repository, container.preferencesStore)
            )
            val wellnessViewModel: WellnessViewModel = viewModel(
                factory = WellnessViewModel.Factory(container.repository)
            )

            BelcAppRoot(
                appViewModel = appViewModel,
                fitnessViewModel = fitnessViewModel,
                nutritionViewModel = nutritionViewModel,
                wellnessViewModel = wellnessViewModel
            )
        }
    }
}
