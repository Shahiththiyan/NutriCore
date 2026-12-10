package com.nutricore.app.ui.profile

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nutricore.app.domain.engine.NutritionTargetCalculator
import com.nutricore.app.domain.model.ActivityLevel
import com.nutricore.app.domain.model.DietaryMode
import com.nutricore.app.domain.model.HealthGoal
import com.nutricore.app.domain.model.Sex
import com.nutricore.app.domain.model.ThemeMode
import com.nutricore.app.domain.model.UserProfile
import com.nutricore.app.notifications.HealthyMotivationScheduler
import com.nutricore.app.ui.components.TagPill
import com.nutricore.app.ui.theme.RosePink
import com.nutricore.app.ui.theme.RoyalBlue
import com.nutricore.app.ui.theme.VividRubyRed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: UserProfile,
    onSave: (UserProfile) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onExportBackupJson: suspend () -> String,
    onImportBackupJson: (String) -> Unit,
    onNotify: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf(profile.name) }
    var age by remember { mutableFloatStateOf(profile.age.toFloat()) }
    var sex by remember { mutableStateOf(profile.sex) }
    var heightCm by remember { mutableFloatStateOf(profile.heightCm) }
    var weightKg by remember { mutableFloatStateOf(profile.weightKg) }
    var activityLevel by remember { mutableStateOf(profile.activityLevel) }
    var primaryGoal by remember { mutableStateOf(profile.primaryGoal) }
    var selectedGoals by remember { mutableStateOf(profile.selectedGoals) }
    var dietaryMode by remember { mutableStateOf(profile.dietaryMode) }
    var region by remember { mutableStateOf(profile.regionPreference) }
    var themeMode by remember(profile.themeMode) { mutableStateOf(profile.themeMode) }
    var motivationEnabled by remember {
        mutableStateOf(
            HealthyMotivationScheduler.isEnabled(context) &&
                HealthyMotivationScheduler.hasNotificationPermission(context)
        )
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            HealthyMotivationScheduler.setEnabled(context, true)
            motivationEnabled = true
            HealthyMotivationScheduler.showWelcomeMotivation(context)
            onNotify("Daily healthy eating motivation enabled!")
        } else {
            motivationEnabled = false
            onNotify("Notification permission denied. Enable in Android Settings to get reminders.")
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val result = runCatching {
                    val json = onExportBackupJson()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                        } ?: error("Cannot open destination file")
                    }
                }
                if (result.isSuccess) {
                    onNotify("Offline backup saved successfully!")
                } else {
                    onNotify("Could not save backup file.")
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val raw = runCatching {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    }
                }.getOrNull()
                if (!raw.isNullOrBlank()) {
                    onImportBackupJson(raw)
                } else {
                    onNotify("Backup file was empty or unreadable.")
                }
            }
        }
    }

    val draft = UserProfile(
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
        themeMode = themeMode,
        abroadSubstitutionsEnabled = profile.abroadSubstitutionsEnabled
    )
    val targets = remember(draft) { NutritionTargetCalculator.calculate(draft) }
    val bmiInfo = remember(heightCm, weightKg) { NutritionTargetCalculator.calculateBmi(heightCm, weightKg) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text("Profile & Nutrition Settings", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Changes recalculate your daily nutrition targets offline",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Strict Offline Privacy Badge
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                    Column {
                        Text("100% Offline • Zero Network Permissions", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text(
                            "NutriCore works seamlessly in Airplane Mode. All health profiles, meal logs, custom foods, and images stay strictly on your device.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        // Appearance Theme Toggle (applies immediately on tap)
        item {
            Text("App Theme", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = themeMode == mode,
                        onClick = {
                            themeMode = mode
                            onThemeModeChange(mode)
                        },
                        label = { Text(mode.label) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Basic Metrics + Live BMI Indicator
        item {
            Text("Personal Metrics", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Display Name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Sex.entries.forEach { s ->
                    FilterChip(selected = sex == s, onClick = { sex = s }, label = { Text(s.label) }, modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            SliderRow("Age", "${age.roundToInt()} yrs", age, 16f..85f) { age = it }
            SliderRow("Height", "${heightCm.roundToInt()} cm", heightCm, 135f..210f) { heightCm = it }
            SliderRow("Weight", "${weightKg.roundToInt()} kg", weightKg, 38f..150f) { weightKg = it }

            Spacer(modifier = Modifier.height(6.dp))
            val bmiAccent = when {
                bmiInfo.bmi < 18.5 -> RosePink
                bmiInfo.bmi < 25.0 -> RoyalBlue
                else -> VividRubyRed
            }
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = bmiAccent.copy(alpha = 0.08f)),
                border = BorderStroke(1.dp, bmiAccent.copy(alpha = 0.28f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "BMI ${bmiInfo.bmi} • ${bmiInfo.category}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = bmiAccent
                        )
                        Text(
                            text = "Healthy range for ${heightCm.roundToInt()} cm: ${bmiInfo.healthyMinKg}–${bmiInfo.healthyMaxKg} kg",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Activity
        item {
            Text("Activity Level", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ActivityLevel.entries.forEach { lvl ->
                    FilterChip(
                        selected = activityLevel == lvl,
                        onClick = { activityLevel = lvl },
                        label = { Text(lvl.label) }
                    )
                }
            }
        }

        // Strict Dietary Mode
        item {
            Text("Strict Global Dietary Mode", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                DietaryMode.entries.forEach { mode ->
                    FilterChip(
                        selected = dietaryMode == mode,
                        onClick = { dietaryMode = mode },
                        label = { Text(mode.label) }
                    )
                }
            }
        }

        // Goals
        item {
            Text("Primary & Secondary Health Goals", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HealthGoal.entries.forEach { goal ->
                    val isPrimary = goal == primaryGoal
                    val isSelected = goal in selectedGoals || isPrimary
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            if (isPrimary) 2.dp else 1.dp,
                            if (isPrimary) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (isSelected && !isPrimary) selectedGoals = selectedGoals - goal
                                else selectedGoals = selectedGoals + goal
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(goal.label, style = MaterialTheme.typography.titleSmall)
                                Text(goal.keyFocus, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            FilterChip(
                                selected = isPrimary,
                                onClick = {
                                    primaryGoal = goal
                                    selectedGoals = selectedGoals + goal
                                },
                                leadingIcon = { Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(14.dp)) },
                                label = { Text(if (isPrimary) "Primary" else "Set Primary", style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            }
        }

        // Live Computed RDA Summary
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Calculated Daily Targets (BMR ${targets.dailyBmrKcal} • TDEE ${targets.dailyTdeeKcal})", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        TagPill("${targets.caloriesKcal} kcal", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                        TagPill("${targets.proteinG.roundToInt()}g Protein", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                        TagPill("${targets.carbsG.roundToInt()}g Carbs", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
                        TagPill("${targets.fiberG.roundToInt()}g Fiber", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
                        TagPill("≤${targets.saturatedFatMaxG}g Sat Fat", MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer)
                        TagPill("≤${targets.cholesterolMaxMg.roundToInt()}mg Chol", MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer)
                        TagPill("${targets.magnesiumMg.roundToInt()}mg Magnesium", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary)
                        TagPill("${targets.zincMg}mg Zinc", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.secondary)
                        TagPill("${targets.potassiumMg.roundToInt()}mg Potassium", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary)
                        TagPill("${targets.vitaminCMg.roundToInt()}mg Vit C", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.secondary)
                        TagPill("${targets.ironMg}mg Iron", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
                        TagPill("${targets.vitaminB12Mcg}mcg B12", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
                        TagPill("${targets.vitaminDMcg}mcg Vit D", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Daily Healthy Eating Motivation Reminders (100% Offline)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = RoyalBlue,
                                modifier = Modifier.size(22.dp)
                            )
                            Column {
                                Text("Daily Healthy Eating Motivation", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "8:30 AM • 12:45 PM • 6:45 PM (100% Offline)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = motivationEnabled,
                            onCheckedChange = { wantOn ->
                                if (wantOn) {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        !HealthyMotivationScheduler.hasNotificationPermission(context)
                                    ) {
                                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        HealthyMotivationScheduler.setEnabled(context, true)
                                        motivationEnabled = true
                                        HealthyMotivationScheduler.showWelcomeMotivation(context)
                                        onNotify("Daily healthy eating motivation enabled!")
                                    }
                                } else {
                                    HealthyMotivationScheduler.setEnabled(context, false)
                                    motivationEnabled = false
                                    onNotify("Daily reminders paused.")
                                }
                            }
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !HealthyMotivationScheduler.hasNotificationPermission(context)
                            ) {
                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                HealthyMotivationScheduler.showNotificationForSlot(context, HealthyMotivationScheduler.SLOT_TEST)
                                onNotify("Sent a healthy eating motivation notification!")
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Send Sample Motivation Now")
                    }
                }
            }
        }

        // Offline Local Backup & Restore
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Offline Backup & Restore", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        text = "Save a local JSON copy of your profile, meal history, and custom foods so you can move them safely if you switch phones.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { exportLauncher.launch("nutricore-backup-${LocalDate.now()}.json") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export")
                        }
                        OutlinedButton(
                            onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Restore")
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = { onSave(draft) },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Save Profile & Update Targets")
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SliderRow(label: String, valueText: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(valueText, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}
