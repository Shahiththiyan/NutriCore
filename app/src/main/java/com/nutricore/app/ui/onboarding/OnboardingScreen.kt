package com.nutricore.app.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.OfflineBolt
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nutricore.app.domain.engine.NutritionTargetCalculator
import com.nutricore.app.domain.model.ActivityLevel
import com.nutricore.app.domain.model.DietaryMode
import com.nutricore.app.domain.model.HealthGoal
import com.nutricore.app.domain.model.RegionPreference
import com.nutricore.app.domain.model.Sex
import com.nutricore.app.domain.model.UserProfile
import com.nutricore.app.ui.components.NutriFoodImage
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    initialProfile: UserProfile,
    onComplete: (UserProfile) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf(if (initialProfile.name == "Friend") "" else initialProfile.name) }
    var age by remember { mutableFloatStateOf(initialProfile.age.toFloat()) }
    var sex by remember { mutableStateOf(initialProfile.sex) }
    var heightCm by remember { mutableFloatStateOf(initialProfile.heightCm) }
    var weightKg by remember { mutableFloatStateOf(initialProfile.weightKg) }
    var activityLevel by remember { mutableStateOf(initialProfile.activityLevel) }
    var primaryGoal by remember { mutableStateOf(initialProfile.primaryGoal) }
    var selectedGoals by remember { mutableStateOf(initialProfile.selectedGoals) }
    var dietaryMode by remember { mutableStateOf(initialProfile.dietaryMode) }
    var region by remember { mutableStateOf(initialProfile.regionPreference) }

    val draftProfile = UserProfile(
        name = name.ifBlank { "Friend" },
        age = age.roundToInt(),
        sex = sex,
        heightCm = heightCm,
        weightKg = weightKg,
        activityLevel = activityLevel,
        primaryGoal = primaryGoal,
        selectedGoals = selectedGoals + primaryGoal,
        dietaryMode = dietaryMode,
        regionPreference = region,
        onboardingCompleted = true,
        abroadSubstitutionsEnabled = region == RegionPreference.DIASPORA
    )
    val previewTargets = remember(draftProfile) { NutritionTargetCalculator.calculate(draftProfile) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        // Editorial top hero banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
        ) {
            NutriFoodImage(
                imageAsset = "hero_dashboard.webp",
                contentDescription = "Balanced whole foods",
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.25f),
                                Color.Black.copy(alpha = 0.72f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF2563EB).copy(alpha = 0.94f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OfflineBolt,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "100% OFFLINE • SMART NUTRITION",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Welcome to NutriCore",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Text(
                    text = "Step ${step + 1} of 3 • Personalize your daily nutrition targets",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }

        LinearProgressIndicator(
            progress = { (step + 1) / 3f },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp),
            color = MaterialTheme.colorScheme.secondary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        AnimatedContent(
            targetState = step,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            label = "onboarding_step"
        ) { currentStep ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (currentStep) {
                    0 -> {
                        Text(
                            text = "1. Your Body & Activity",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "Calculated 100% locally on your phone to set personalized calories, protein, fiber, and micronutrient RDAs.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Your Name (Optional)") },
                            placeholder = { Text("e.g., Alex or Priya") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Sex.entries.forEach { option ->
                                FilterChip(
                                    selected = sex == option,
                                    onClick = { sex = option },
                                    label = { Text(option.label) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        MetricSliderCard(
                            label = "Age",
                            valueText = "${age.roundToInt()} yrs",
                            value = age,
                            range = 16f..85f,
                            onValueChange = { age = it }
                        )
                        MetricSliderCard(
                            label = "Height",
                            valueText = "${heightCm.roundToInt()} cm",
                            value = heightCm,
                            range = 135f..210f,
                            onValueChange = { heightCm = it }
                        )
                        MetricSliderCard(
                            label = "Weight",
                            valueText = "${weightKg.roundToInt()} kg",
                            value = weightKg,
                            range = 38f..150f,
                            onValueChange = { weightKg = it }
                        )

                        Text(
                            text = "Daily Activity Level",
                            style = MaterialTheme.typography.titleMedium
                        )
                        ActivityLevel.entries.forEach { level ->
                            SelectableOptionCard(
                                title = level.label,
                                subtitle = level.subtitle,
                                selected = activityLevel == level,
                                onClick = { activityLevel = level }
                            )
                        }
                    }

                    1 -> {
                        Text(
                            text = "2. Your Health Goals",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "Select one or more goals. Tap the star to choose your Primary Focus — we tailor GI alerts, saturated fat budgets, and protein targets accordingly.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        HealthGoal.entries.forEach { goal ->
                            val isSelected = goal in selectedGoals || goal == primaryGoal
                            val isPrimary = goal == primaryGoal
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (isSelected && !isPrimary) {
                                            selectedGoals = selectedGoals - goal
                                        } else {
                                            selectedGoals = selectedGoals + goal
                                        }
                                    },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                    else MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(
                                    width = if (isPrimary) 2.dp else 1.dp,
                                    color = if (isPrimary) MaterialTheme.colorScheme.primary
                                    else if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                    else MaterialTheme.colorScheme.outline
                                )
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = goal.label,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = goal.keyFocus,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (isPrimary) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                                            modifier = Modifier.clickable {
                                                primaryGoal = goal
                                                selectedGoals = selectedGoals + goal
                                            }
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Star,
                                                    contentDescription = "Set Primary",
                                                    tint = if (isPrimary) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = if (isPrimary) "Primary" else "Make Primary",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (isPrimary) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = goal.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    2 -> {
                        Text(
                            text = "3. Dietary Preference",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "Dietary Mode is strictly enforced across every food suggestion, superfood, and nutrient gap fix.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        DietaryMode.entries.forEach { mode ->
                            SelectableOptionCard(
                                title = mode.label,
                                subtitle = mode.subtitle,
                                selected = dietaryMode == mode,
                                onClick = { dietaryMode = mode }
                            )
                        }

                        // Live Personalized Daily Target Summary Preview
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.Eco, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text(
                                        text = "Your Daily NutriCore Targets",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    TargetBadge("${previewTargets.caloriesKcal} kcal")
                                    TargetBadge("${previewTargets.proteinG.roundToInt()}g Protein")
                                    TargetBadge("${previewTargets.fiberG.roundToInt()}g Fiber")
                                    TargetBadge("≤${previewTargets.saturatedFatMaxG.roundToInt()}g Sat Fat")
                                    TargetBadge("${previewTargets.magnesiumMg.roundToInt()}mg Magnesium")
                                    TargetBadge("${previewTargets.zincMg}mg Zinc")
                                    TargetBadge("${previewTargets.potassiumMg.roundToInt()}mg Potassium")
                                    TargetBadge("${previewTargets.vitaminCMg.roundToInt()}mg Vit C")
                                    TargetBadge("${previewTargets.ironMg.roundToInt()}mg Iron")
                                    TargetBadge("${previewTargets.vitaminB12Mcg}mcg B12")
                                    TargetBadge("${previewTargets.vitaminDMcg.roundToInt()}mcg Vit D")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom navigation actions
        Surface(
            tonalElevation = 3.dp,
            shadowElevation = 6.dp,
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step > 0) {
                    OutlinedButton(
                        onClick = { step-- },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Back")
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                Button(
                    onClick = {
                        if (step < 2) step++ else onComplete(draftProfile)
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(if (step < 2) "Continue" else "Start Tracking")
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = if (step < 2) Icons.AutoMirrored.Rounded.ArrowForward else Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricSliderCard(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(label, style = MaterialTheme.typography.titleSmall)
                Text(
                    valueText,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = range
            )
        }
    }
}

@Composable
private fun SelectableOptionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

@Composable
private fun TargetBadge(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
