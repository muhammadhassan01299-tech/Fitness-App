package com.example.ui.screens

import android.net.Uri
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.designsystem.BelcAmbientBackground
import com.example.core.designsystem.FormField
import com.example.core.designsystem.GlassButton
import com.example.core.designsystem.GlassCard
import com.example.core.designsystem.GlassOutlinedButton
import com.example.core.designsystem.ProgressBar
import com.example.core.designsystem.WellnessDisclaimerBanner
import com.example.data.local.UserProfileEntity
import com.example.domain.ActivityLevel
import com.example.domain.FitnessCalculationEngine
import com.example.domain.FitnessGoalType
import com.example.domain.GenderOption
import com.example.domain.UnitSystem
import com.example.domain.WorkoutExperience
import com.example.ui.theme.BelcTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    initialProfile: UserProfileEntity,
    initialUnitSystem: UnitSystem,
    onUnitSystemChange: (UnitSystem) -> Unit,
    onHideWeightChange: (Boolean) -> Unit,
    onComplete: (UserProfileEntity) -> Unit,
    onSkip: () -> Unit
) {
    val palette = BelcTheme.palette
    var step by remember { mutableIntStateOf(0) }
    var fullName by remember { mutableStateOf(if (initialProfile.fullName == "Athlete") "" else initialProfile.fullName) }
    var avatarUri by remember { mutableStateOf(initialProfile.avatarUri) }
    var birthYearText by remember { mutableStateOf(initialProfile.birthYear.toString()) }
    var gender by remember { mutableStateOf(GenderOption.PREFER_NOT_TO_SAY) }
    var isPregnantOrNursing by remember { mutableStateOf(false) }

    var unitSystem by remember { mutableStateOf(initialUnitSystem) }
    var heightText by remember { mutableStateOf("172") }
    var weightText by remember { mutableStateOf("70") }
    var activityLevel by remember { mutableStateOf(ActivityLevel.MODERATE) }
    var hideWeightBmi by remember { mutableStateOf(false) }

    var goalType by remember { mutableStateOf(FitnessGoalType.GENERAL_FITNESS) }
    var experience by remember { mutableStateOf(WorkoutExperience.BEGINNER) }
    var dietaryPref by remember { mutableStateOf("Balanced") }
    var allergies by remember { mutableStateOf("") }
    var dailyFocus by remember { mutableStateOf("Build a sustainable daily rhythm.") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            avatarUri = uri.toString()
        }
    }

    val birthYear = birthYearText.toIntOrNull()?.coerceIn(1920, 2020) ?: 1998
    val ageYears = FitnessCalculationEngine.calculateAgeYears(birthYear)

    BelcAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.belc_emblem),
                            contentDescription = stringResource(id = R.string.cd_belc_emblem),
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(id = R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                color = palette.textPrimary
                            )
                            Text(
                                text = stringResource(id = R.string.brand_tagline),
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.accentMint
                            )
                        }
                    }
                    TextButton(
                        onClick = onSkip,
                        modifier = Modifier.testTag("onboarding_skip_button")
                    ) {
                        Text("Skip", color = palette.textSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                ProgressBar(progress = (step + 1) / 3f)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Step ${step + 1} of 3",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary
                )
                Spacer(modifier = Modifier.height(16.dp))

                when (step) {
                    0 -> {
                        GlassCard(modifier = Modifier.fillMaxWidth(), glowEmerald = true) {
                            Text("Welcome to BELC Fitness", style = MaterialTheme.typography.headlineMedium, color = palette.textPrimary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Set up your private offline profile. Every field stays on your device and can be updated anytime.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                    .padding(vertical = 6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .border(1.5.dp, palette.primaryEmerald, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (avatarUri != null) {
                                        AsyncImage(
                                            model = avatarUri,
                                            contentDescription = "Selected profile image",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Icon(Icons.Outlined.AddAPhoto, contentDescription = "Pick profile photo", tint = palette.accentMint)
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Profile Photo (Optional)", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                    Text("Uses Android Photo Picker with zero storage permission", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            FormField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = "Display Name",
                                placeholder = "e.g. Alex",
                                modifier = Modifier.testTag("onboarding_name_input")
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            FormField(
                                value = birthYearText,
                                onValueChange = { if (it.length <= 4) birthYearText = it.filter(Char::isDigit) },
                                label = "Birth Year",
                                placeholder = "1998",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                supportingText = "Used only to apply youth safety protections accurately"
                            )

                            if (ageYears < 18) {
                                Spacer(modifier = Modifier.height(10.dp))
                                WellnessDisclaimerBanner(
                                    text = "Under 18 detected: adult BMI categories and weight-loss targets will automatically remain hidden.",
                                    isSafetyWarning = true
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Gender (Optional)", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                GenderOption.entries.forEach { option ->
                                    FilterChip(
                                        selected = gender == option,
                                        onClick = { gender = option },
                                        label = { Text(option.label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.deepEmerald,
                                            selectedLabelColor = palette.accentMint
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Pregnant or Breastfeeding", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                    Text("Disables weight-loss targets and emphasizes clinical care", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                                }
                                Switch(
                                    checked = isPregnantOrNursing,
                                    onCheckedChange = { isPregnantOrNursing = it },
                                    colors = SwitchDefaults.colors(checkedThumbColor = palette.bgPrimary, checkedTrackColor = palette.primaryEmerald)
                                )
                            }
                        }
                    }

                    1 -> {
                        GlassCard(modifier = Modifier.fillMaxWidth(), glowEmerald = true) {
                            Text("Units & Baseline", style = MaterialTheme.typography.headlineMedium, color = palette.textPrimary)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("We store metric values internally and format to your preferred system.", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                            Spacer(modifier = Modifier.height(14.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                UnitSystem.entries.forEach { sys ->
                                    FilterChip(
                                        selected = unitSystem == sys,
                                        onClick = {
                                            unitSystem = sys
                                            onUnitSystemChange(sys)
                                            heightText = if (sys == UnitSystem.METRIC) "172" else "68"
                                            weightText = if (sys == UnitSystem.METRIC) "70" else "154"
                                        },
                                        label = { Text(if (sys == UnitSystem.METRIC) "Metric (kg / cm)" else "Imperial (lb / in)") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.deepEmerald,
                                            selectedLabelColor = palette.accentMint
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            FormField(
                                value = heightText,
                                onValueChange = { heightText = it },
                                label = if (unitSystem == UnitSystem.METRIC) "Height (cm)" else "Height (inches)",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            FormField(
                                value = weightText,
                                onValueChange = { weightText = it },
                                label = if (unitSystem == UnitSystem.METRIC) "Current Weight (kg)" else "Current Weight (lb)",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Hide BMI & Weight Metrics", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                    Text("Focus purely on habits, strength, sleep, and hydration", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                                }
                                Switch(
                                    checked = hideWeightBmi,
                                    onCheckedChange = {
                                        hideWeightBmi = it
                                        onHideWeightChange(it)
                                    },
                                    colors = SwitchDefaults.colors(checkedThumbColor = palette.bgPrimary, checkedTrackColor = palette.primaryEmerald)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Typical Weekly Activity", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                ActivityLevel.entries.forEach { level ->
                                    FilterChip(
                                        selected = activityLevel == level,
                                        onClick = { activityLevel = level },
                                        label = { Text(level.label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.deepEmerald,
                                            selectedLabelColor = palette.accentMint
                                        )
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        GlassCard(modifier = Modifier.fillMaxWidth(), glowEmerald = true) {
                            Text("Goals & Preferences", style = MaterialTheme.typography.headlineMedium, color = palette.textPrimary)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Primary Focus", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                FitnessGoalType.entries
                                    .filter { option ->
                                        if (ageYears < 18 || isPregnantOrNursing) !option.isWeightFocused else true
                                    }
                                    .forEach { option ->
                                        FilterChip(
                                            selected = goalType == option,
                                            onClick = { goalType = option },
                                            label = { Text(option.label) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = palette.deepEmerald,
                                                selectedLabelColor = palette.accentMint
                                            )
                                        )
                                    }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Training Experience", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                WorkoutExperience.entries.forEach { exp ->
                                    FilterChip(
                                        selected = experience == exp,
                                        onClick = { experience = exp },
                                        label = { Text(exp.label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.deepEmerald,
                                            selectedLabelColor = palette.accentMint
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            FormField(
                                value = dietaryPref,
                                onValueChange = { dietaryPref = it },
                                label = "Dietary Preference",
                                placeholder = "Balanced, Vegetarian, Halal, High-Protein..."
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            FormField(
                                value = allergies,
                                onValueChange = { allergies = it },
                                label = "Allergies (Optional)",
                                placeholder = "e.g. Peanuts, Dairy, Gluten"
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            FormField(
                                value = dailyFocus,
                                onValueChange = { dailyFocus = it },
                                label = "Daily Intention",
                                placeholder = "Move gently and stay hydrated"
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            WellnessDisclaimerBanner(
                                text = stringResource(id = R.string.wellness_disclaimer)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (step > 0) {
                        GlassOutlinedButton(
                            text = "Back",
                            onClick = { step-- },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    GlassButton(
                        text = if (step < 2) "Continue" else "Start BELC Fitness",
                        onClick = {
                            if (step < 2) {
                                step++
                            } else {
                                val rawH = heightText.toDoubleOrNull() ?: if (unitSystem == UnitSystem.METRIC) 172.0 else 68.0
                                val rawW = weightText.toDoubleOrNull() ?: if (unitSystem == UnitSystem.METRIC) 70.0 else 154.0
                                val cm = if (unitSystem == UnitSystem.METRIC) rawH else FitnessCalculationEngine.inchesToCm(rawH)
                                val kg = if (unitSystem == UnitSystem.METRIC) rawW else FitnessCalculationEngine.lbsToKg(rawW)
                                onComplete(
                                    initialProfile.copy(
                                        fullName = fullName.trim().ifBlank { "Athlete" },
                                        avatarUri = avatarUri,
                                        birthYear = birthYear,
                                        gender = gender.name,
                                        heightCm = cm.coerceIn(100.0, 240.0),
                                        currentWeightKg = kg.coerceIn(30.0, 300.0),
                                        activityLevel = activityLevel.name,
                                        fitnessGoal = goalType.name,
                                        experience = experience.name,
                                        dietaryPreference = dietaryPref.ifBlank { "Balanced" },
                                        allergies = allergies.trim(),
                                        dailyFocus = dailyFocus.ifBlank { "Move consistently and hydrate well." },
                                        isPregnantOrBreastfeeding = isPregnantOrNursing
                                    )
                                )
                            }
                        },
                        icon = if (step == 2) Icons.Outlined.CheckCircle else null,
                        hapticOnClick = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("onboarding_next_button")
                    )
                }
            }
        }
    }
}
