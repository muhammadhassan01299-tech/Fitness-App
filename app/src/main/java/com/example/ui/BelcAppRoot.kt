package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.core.designsystem.BelcAmbientBackground
import com.example.core.designsystem.BelcBottomTab
import com.example.core.designsystem.GlassBottomBar
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.FitnessScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JournalAndPlannerScreen
import com.example.ui.screens.NutritionScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.WellnessSubTab
import com.example.ui.theme.BelcFitnessTheme
import com.example.ui.theme.BelcTheme
import com.example.ui.viewmodel.AppViewModel
import com.example.ui.viewmodel.FitnessViewModel
import com.example.ui.viewmodel.NutritionViewModel
import com.example.ui.viewmodel.WellnessViewModel

object BelcRoutes {
    const val HOME = "home"
    const val FITNESS = "fitness"
    const val NUTRITION = "nutrition"
    const val JOURNAL = "journal"
    const val PROFILE = "profile"
    const val PLANNER = "planner"
    const val ANALYTICS = "analytics"
    const val ACHIEVEMENTS = "achievements"
}

@Composable
fun BelcAppRoot(
    appViewModel: AppViewModel,
    fitnessViewModel: FitnessViewModel,
    nutritionViewModel: NutritionViewModel,
    wellnessViewModel: WellnessViewModel
) {
    val appState by appViewModel.uiState.collectAsStateWithLifecycle()
    val fitnessState by fitnessViewModel.uiState.collectAsStateWithLifecycle()
    val nutritionState by nutritionViewModel.uiState.collectAsStateWithLifecycle()
    val wellnessState by wellnessViewModel.uiState.collectAsStateWithLifecycle()

    BelcFitnessTheme(darkTheme = appState.settings.darkThemeEnabled) {
        if (appState.isLoading) {
            BelcSplashLoadingScreen()
            return@BelcFitnessTheme
        }

        if (!appState.settings.onboardingCompleted) {
            OnboardingScreen(
                initialProfile = appState.profile,
                initialUnitSystem = appState.settings.unitSystem,
                onUnitSystemChange = { appViewModel.setUnitSystem(it) },
                onHideWeightChange = { appViewModel.setHideWeightAndBmi(it) },
                onComplete = { appViewModel.completeOnboarding(it) },
                onSkip = { appViewModel.skipOnboardingWithDefaults() }
            )
            return@BelcFitnessTheme
        }

        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route ?: BelcRoutes.HOME

        val tabs = listOf(
            BelcBottomTab(BelcRoutes.HOME, stringResource(R.string.nav_home), Icons.Filled.Home, Icons.Outlined.Home, "tab_home"),
            BelcBottomTab(BelcRoutes.FITNESS, stringResource(R.string.nav_fitness), Icons.Filled.FitnessCenter, Icons.Outlined.FitnessCenter, "tab_fitness"),
            BelcBottomTab(BelcRoutes.NUTRITION, stringResource(R.string.nav_nutrition), Icons.Filled.Restaurant, Icons.Outlined.Restaurant, "tab_nutrition"),
            BelcBottomTab(BelcRoutes.JOURNAL, stringResource(R.string.nav_journal), Icons.Filled.Book, Icons.Outlined.Book, "tab_journal"),
            BelcBottomTab(BelcRoutes.PROFILE, stringResource(R.string.nav_profile), Icons.Filled.Person, Icons.Outlined.Person, "tab_profile")
        )
        val isPrimaryTab = tabs.any { it.route == currentRoute }

        fun selectTab(route: String) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        BelcAmbientBackground {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 720.dp
                val palette = BelcTheme.palette

                Row(modifier = Modifier.fillMaxSize()) {
                    if (useRail && isPrimaryTab) {
                        NavigationRail(
                            containerColor = palette.bgSecondary.copy(alpha = 0.92f),
                            modifier = Modifier
                                .fillMaxHeight()
                                .statusBarsPadding()
                                .padding(top = 12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.belc_emblem),
                                contentDescription = stringResource(id = R.string.cd_belc_emblem),
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            tabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { selectTab(tab.route) },
                                    icon = {
                                        Icon(
                                            if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = palette.primaryEmerald,
                                        selectedTextColor = palette.accentMint,
                                        indicatorColor = palette.deepEmerald
                                    )
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        NavHost(
                            navController = navController,
                            startDestination = BelcRoutes.HOME,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            composable(BelcRoutes.HOME) {
                                HomeScreen(
                                    appState = appState,
                                    fitnessState = fitnessState,
                                    nutritionState = nutritionState,
                                    wellnessState = wellnessState,
                                    onShiftDate = { appViewModel.shiftSelectedDate(it) },
                                    onSelectToday = { appViewModel.selectToday() },
                                    onQuickAddWater = { ml -> nutritionViewModel.addWater(appState.selectedDateKey, ml, "Quick Glass") },
                                    onQuickLogWeight = { kg, note ->
                                        fitnessViewModel.logWeightAndSyncProfile(appState.selectedDateKey, kg, note, appState.profile)
                                    },
                                    onQuickLogSleep = { bed, wake, mins, q ->
                                        fitnessViewModel.logSleep(appState.selectedDateKey, bed, wake, mins, q, "")
                                    },
                                    onNavigateToTab = { selectTab(it) },
                                    onOpenPlanner = { navController.navigate(BelcRoutes.PLANNER) },
                                    onOpenAnalytics = { navController.navigate(BelcRoutes.ANALYTICS) },
                                    onOpenAchievements = { navController.navigate(BelcRoutes.ACHIEVEMENTS) }
                                )
                            }
                            composable(BelcRoutes.FITNESS) {
                                FitnessScreen(
                                    appState = appState,
                                    fitnessState = fitnessState,
                                    viewModel = fitnessViewModel
                                )
                            }
                            composable(BelcRoutes.NUTRITION) {
                                NutritionScreen(
                                    appState = appState,
                                    nutritionState = nutritionState,
                                    viewModel = nutritionViewModel,
                                    onUpdateWaterGoal = { newMl ->
                                        appViewModel.updateProfile(appState.profile.copy(dailyWaterGoalMl = newMl))
                                    }
                                )
                            }
                            composable(BelcRoutes.JOURNAL) {
                                JournalAndPlannerScreen(
                                    appState = appState,
                                    wellnessState = wellnessState,
                                    viewModel = wellnessViewModel,
                                    initialSubTab = WellnessSubTab.JOURNAL
                                )
                            }
                            composable(BelcRoutes.PROFILE) {
                                ProfileScreen(
                                    appState = appState,
                                    wellnessState = wellnessState,
                                    appViewModel = appViewModel,
                                    wellnessViewModel = wellnessViewModel,
                                    onOpenAnalytics = { navController.navigate(BelcRoutes.ANALYTICS) },
                                    onOpenAchievements = { navController.navigate(BelcRoutes.ACHIEVEMENTS) }
                                )
                            }
                            composable(BelcRoutes.PLANNER) {
                                JournalAndPlannerScreen(
                                    appState = appState,
                                    wellnessState = wellnessState,
                                    viewModel = wellnessViewModel,
                                    initialSubTab = WellnessSubTab.PLANNER
                                )
                            }
                            composable(BelcRoutes.ANALYTICS) {
                                AnalyticsScreen(
                                    appState = appState,
                                    fitnessState = fitnessState,
                                    nutritionState = nutritionState,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable(BelcRoutes.ACHIEVEMENTS) {
                                AchievementsScreen(
                                    wellnessState = wellnessState,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }

                        if (!useRail && isPrimaryTab) {
                            GlassBottomBar(
                                tabs = tabs,
                                selectedRoute = currentRoute,
                                onSelectTab = { selectTab(it) },
                                modifier = Modifier.align(Alignment.BottomCenter)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BelcSplashLoadingScreen() {
    val palette = BelcTheme.palette
    BelcAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.bgPrimary.copy(alpha = 0.4f)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.belc_emblem),
                contentDescription = stringResource(id = R.string.cd_belc_emblem),
                modifier = Modifier
                    .size(112.dp)
                    .clip(RoundedCornerShape(28.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(id = R.string.app_name),
                style = MaterialTheme.typography.displaySmall,
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(id = R.string.brand_tagline),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.accentMint
            )
        }
    }
}
