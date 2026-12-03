package com.nutricore.app.ui.learn

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nutricore.app.domain.engine.NutrientGapEngine
import com.nutricore.app.domain.model.EssentialNutrientsLibrary
import com.nutricore.app.domain.model.FoodItem
import com.nutricore.app.domain.model.GlycemicIndex
import com.nutricore.app.domain.model.HealthGoalFoodGuide
import com.nutricore.app.domain.model.HealthGoalFoodLibrary
import com.nutricore.app.domain.model.MealLogEntry
import com.nutricore.app.domain.model.MealSlot
import com.nutricore.app.domain.model.NutrientLesson
import com.nutricore.app.domain.model.NutrientSnapshot
import com.nutricore.app.domain.model.NutritionFoundationGuide
import com.nutricore.app.domain.model.NutritionFoundationsLibrary
import com.nutricore.app.domain.model.NutritionTargets
import com.nutricore.app.domain.model.UserProfile
import com.nutricore.app.ui.components.NutriFoodImage
import com.nutricore.app.ui.components.TagPill
import com.nutricore.app.ui.theme.CrimsonRed
import com.nutricore.app.ui.theme.RosePink
import com.nutricore.app.ui.theme.RoyalBlue
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LearnScreen(
    profile: UserProfile,
    targets: NutritionTargets,
    todayLogs: List<MealLogEntry>,
    allowedFoods: List<FoodItem>,
    onQuickLogFood: (FoodItem, MealSlot) -> Unit
) {
    var activeSection by remember { mutableIntStateOf(0) } // 0 = Basics, 1 = Nutrients, 2 = Health Goals, 3 = Pro Science
    var selectedLesson by remember { mutableStateOf<NutrientLesson?>(null) }
    var selectedFoundation by remember { mutableStateOf<NutritionFoundationGuide?>(null) }
    var selectedGoalGuide by remember { mutableStateOf<HealthGoalFoodGuide?>(null) }

    val intake = remember(todayLogs) {
        todayLogs.fold(NutrientSnapshot()) { acc, entry -> acc + entry.nutrients }
    }
    val wholeFoods = remember(allowedFoods) {
        val removedIds = setOf(
            "sf_kambu", "sf_kollu", "sf_kefir", "sf_thinai", "sf_hazelnuts",
            "sf_watermelon", "sf_pirandai", "sf_sundakkai", "sf_mappillai_samba"
        )
        allowedFoods.filter { NutrientGapEngine.isSingleIngredientFood(it) && it.id !in removedIds }
    }
    val wholeFoodsById = remember(wholeFoods) { wholeFoods.associateBy { it.id } }
    val allLessons = EssentialNutrientsLibrary.lessons
    val basics = NutritionFoundationsLibrary.basicGuides
    val proScience = NutritionFoundationsLibrary.proScienceGuides
    val healthGoals = HealthGoalFoodLibrary.guides
    val totalGuides = basics.size + allLessons.size + healthGoals.size + proScience.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column {
                Text("Learn Nutrition", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "$totalGuides offline guides: basics, nutrients, health goals & pro science.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LearnSegmentPill(
                    text = "Basics (${basics.size})",
                    selected = activeSection == 0,
                    onClick = { activeSection = 0 }
                )
                LearnSegmentPill(
                    text = "Nutrients (${allLessons.size})",
                    selected = activeSection == 1,
                    onClick = { activeSection = 1 }
                )
                LearnSegmentPill(
                    text = "Health Goals (${healthGoals.size})",
                    selected = activeSection == 2,
                    onClick = { activeSection = 2 }
                )
                LearnSegmentPill(
                    text = "Pro Science (${proScience.size})",
                    selected = activeSection == 3,
                    onClick = { activeSection = 3 }
                )
            }
        }

        when (activeSection) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(basics, key = { it.id }) { guide ->
                        val accent = Color(guide.accentHex)
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedFoundation = guide }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                NutriFoodImage(
                                    imageAsset = guide.imageAsset,
                                    contentDescription = guide.title,
                                    modifier = Modifier
                                        .size(66.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    TagPill(guide.badge, accent.copy(alpha = 0.12f), accent)
                                    Text(guide.title, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = guide.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(healthGoals, key = { it.id }) { goal ->
                        val accent = Color(goal.accentHex)
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedGoalGuide = goal }
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    NutriFoodImage(
                                        imageAsset = goal.imageAsset,
                                        contentDescription = goal.title,
                                        modifier = Modifier
                                            .size(66.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                    )
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        TagPill(goal.badge, accent.copy(alpha = 0.12f), accent)
                                        Text(goal.title, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            text = goal.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    goal.keyNutrients.take(3).forEach { nut ->
                                        TagPill(nut, accent.copy(alpha = 0.09f), accent)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            3 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(proScience, key = { it.id }) { guide ->
                        val accent = Color(guide.accentHex)
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedFoundation = guide }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                NutriFoodImage(
                                    imageAsset = guide.imageAsset,
                                    contentDescription = guide.title,
                                    modifier = Modifier
                                        .size(66.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    TagPill(guide.badge, accent.copy(alpha = 0.12f), accent)
                                    Text(guide.title, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = guide.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(allLessons, key = { it.id }) { lesson ->
                        val live = computeLiveProgress(lesson.metricKey, intake, targets)
                        val accent = Color(lesson.accentHex)

                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedLesson = lesson }
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    NutriFoodImage(
                                        imageAsset = lesson.imageAsset,
                                        contentDescription = lesson.name,
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                    )
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = lesson.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                modifier = Modifier.weight(1f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = lesson.dailyTargetHint,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = accent,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1
                                            )
                                        }
                                        Text(
                                            text = lesson.tagline,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                if (live != null) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        LinearProgressIndicator(
                                            progress = { live.progress },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(5.dp)
                                                .clip(RoundedCornerShape(50)),
                                            color = accent,
                                            trackColor = accent.copy(alpha = 0.14f)
                                        )
                                        Text(
                                            text = live.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = accent,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val activeFoundation = selectedFoundation
    if (activeFoundation != null) {
        FoundationDetailSheet(
            guide = activeFoundation,
            onDismiss = { selectedFoundation = null }
        )
    }

    val activeGoalGuide = selectedGoalGuide
    if (activeGoalGuide != null) {
        val goalFoods = remember(activeGoalGuide.id, wholeFoodsById) {
            activeGoalGuide.recommendedFoodIds.mapNotNull { wholeFoodsById[it] }
        }
        HealthGoalDetailSheet(
            guide = activeGoalGuide,
            recommendedFoods = goalFoods,
            onQuickLog = { food -> onQuickLogFood(food, MealSlot.SNACK) },
            onDismiss = { selectedGoalGuide = null }
        )
    }

    val activeLesson = selectedLesson
    if (activeLesson != null) {
        val topFoods = remember(activeLesson.id, wholeFoods) {
            pickTopFoods(activeLesson.id, wholeFoods)
        }
        val live = remember(activeLesson.metricKey, intake, targets) {
            computeLiveProgress(activeLesson.metricKey, intake, targets)
        }
        NutrientDetailSheet(
            lesson = activeLesson,
            liveProgress = live,
            topFoods = topFoods,
            onQuickLog = { food -> onQuickLogFood(food, MealSlot.SNACK) },
            onDismiss = { selectedLesson = null }
        )
    }
}

@Composable
private fun LearnSegmentPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) RoyalBlue else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (selected) RoyalBlue else MaterialTheme.colorScheme.outline),
        shadowElevation = if (selected) 2.dp else 0.dp,
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 13.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FoundationDetailSheet(
    guide: NutritionFoundationGuide,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accent = Color(guide.accentHex)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                NutriFoodImage(
                    imageAsset = guide.imageAsset,
                    contentDescription = guide.title,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    TagPill(guide.badge, accent.copy(alpha = 0.12f), accent)
                    Text(guide.title, style = MaterialTheme.typography.headlineSmall)
                    Text(guide.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Text(guide.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                        Text("Key Science Takeaways", style = MaterialTheme.typography.labelLarge, color = RoyalBlue, fontWeight = FontWeight.Bold)
                    }
                    guide.keyPoints.forEach { pt ->
                        Text("• $pt", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            if (guide.proMechanism.isNotBlank()) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.08f)),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Rounded.Biotech, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Pro Science Mechanism", style = MaterialTheme.typography.labelLarge, color = accent, fontWeight = FontWeight.Bold)
                            Text(guide.proMechanism, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
                border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Everyday Rule", style = MaterialTheme.typography.labelLarge, color = RoyalBlue, fontWeight = FontWeight.Bold)
                        Text(guide.practicalRule, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CrimsonRed.copy(alpha = 0.07f)),
                border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = CrimsonRed, modifier = Modifier.size(18.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Common Mistake to Avoid", style = MaterialTheme.typography.labelLarge, color = CrimsonRed, fontWeight = FontWeight.Bold)
                        Text(guide.commonMistake, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun HealthGoalDetailSheet(
    guide: HealthGoalFoodGuide,
    recommendedFoods: List<FoodItem>,
    onQuickLog: (FoodItem) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accent = Color(guide.accentHex)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                NutriFoodImage(
                    imageAsset = guide.imageAsset,
                    contentDescription = guide.title,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    TagPill(guide.badge, accent.copy(alpha = 0.12f), accent)
                    Text(guide.title, style = MaterialTheme.typography.headlineSmall)
                    Text(guide.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.08f)),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.Biotech, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Why These Foods Work", style = MaterialTheme.typography.labelLarge, color = accent, fontWeight = FontWeight.Bold)
                        Text(guide.whyItWorks, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Key Target Nutrients", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    guide.keyNutrients.forEach { nut ->
                        TagPill(nut, accent.copy(alpha = 0.12f), accent)
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                        Text("Daily Action Protocol", style = MaterialTheme.typography.labelLarge, color = RoyalBlue, fontWeight = FontWeight.Bold)
                    }
                    guide.dailyProtocol.forEach { step ->
                        Text("• $step", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CrimsonRed.copy(alpha = 0.07f)),
                border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = CrimsonRed, modifier = Modifier.size(18.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("What to Limit or Avoid", style = MaterialTheme.typography.labelLarge, color = CrimsonRed, fontWeight = FontWeight.Bold)
                        Text(guide.whatToLimit, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            if (guide.safetyNote.isNotBlank()) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                    border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.22f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                        Text(guide.safetyNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            }

            if (recommendedFoods.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Top Whole Foods (${recommendedFoods.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    recommendedFoods.forEach { food ->
                        val title = NutrientGapEngine.cleanSingleIngredientTitle(food)
                        val statLine = buildList {
                            add("${food.caloriesPerServing.roundToInt()} kcal")
                            if (food.proteinG >= 3.0) add("${food.proteinG.round1()}g P")
                            if (food.vitaminCMg >= 20.0) add("${food.vitaminCMg.roundToInt()}mg Vit C")
                            if (food.potassiumMg >= 300.0) add("${food.potassiumMg.roundToInt()}mg K")
                            if (food.magnesiumMg >= 30.0) add("${food.magnesiumMg.roundToInt()}mg Mg")
                            if (food.zincMg >= 1.2) add("${food.zincMg.round1()}mg Zn")
                            if (food.ironMg >= 2.0) add("${food.ironMg.round1()}mg Fe")
                        }.take(3).joinToString(" • ")

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NutriFoodImage(
                                imageAsset = food.imageAsset,
                                contentDescription = title,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(statLine, style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.Bold)
                                Text(food.servingLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = RoyalBlue,
                                modifier = Modifier.clickable { onQuickLog(food) }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("Ate", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

private data class SimpleProgress(val label: String, val progress: Float)

private fun computeLiveProgress(
    metricKey: String,
    intake: NutrientSnapshot,
    targets: NutritionTargets
): SimpleProgress? = when (metricKey) {
    "magnesium" -> SimpleProgress("${intake.magnesiumMg.roundToInt()}/${targets.magnesiumMg.roundToInt()}mg", (intake.magnesiumMg / targets.magnesiumMg).toFloat().coerceIn(0f, 1f))
    "zinc" -> SimpleProgress("${intake.zincMg.round1()}/${targets.zincMg.round1()}mg", (intake.zincMg / targets.zincMg).toFloat().coerceIn(0f, 1f))
    "protein" -> SimpleProgress("${intake.proteinG.roundToInt()}/${targets.proteinG.roundToInt()}g", (intake.proteinG / targets.proteinG).toFloat().coerceIn(0f, 1f))
    "iron" -> SimpleProgress("${intake.ironMg.round1()}/${targets.ironMg.roundToInt()}mg", (intake.ironMg / targets.ironMg).toFloat().coerceIn(0f, 1f))
    "b12" -> SimpleProgress("${intake.vitaminB12Mcg.round1()}/${targets.vitaminB12Mcg}mcg", (intake.vitaminB12Mcg / targets.vitaminB12Mcg).toFloat().coerceIn(0f, 1f))
    "vitd" -> SimpleProgress("${intake.vitaminDMcg.round1()}/${targets.vitaminDMcg.roundToInt()}mcg", (intake.vitaminDMcg / targets.vitaminDMcg).toFloat().coerceIn(0f, 1f))
    "calcium" -> SimpleProgress("${intake.calciumMg.roundToInt()}/${targets.calciumMg.roundToInt()}mg", (intake.calciumMg / targets.calciumMg).toFloat().coerceIn(0f, 1f))
    "fiber" -> SimpleProgress("${intake.fiberG.roundToInt()}/${targets.fiberG.roundToInt()}g", (intake.fiberG / targets.fiberG).toFloat().coerceIn(0f, 1f))
    "potassium" -> SimpleProgress("${intake.potassiumMg.roundToInt()}/${targets.potassiumMg.roundToInt()}mg", (intake.potassiumMg / targets.potassiumMg).toFloat().coerceIn(0f, 1f))
    "vitc" -> SimpleProgress("${intake.vitaminCMg.roundToInt()}/${targets.vitaminCMg.roundToInt()}mg", (intake.vitaminCMg / targets.vitaminCMg).toFloat().coerceIn(0f, 1f))
    else -> null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NutrientDetailSheet(
    lesson: NutrientLesson,
    liveProgress: SimpleProgress?,
    topFoods: List<FoodItem>,
    onQuickLog: (FoodItem) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accent = Color(lesson.accentHex)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                NutriFoodImage(
                    imageAsset = lesson.imageAsset,
                    contentDescription = lesson.name,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(lesson.name, style = MaterialTheme.typography.headlineSmall)
                    Text(lesson.tamilContext, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Daily goal: ${lesson.dailyTargetHint}", style = MaterialTheme.typography.labelMedium, color = accent, fontWeight = FontWeight.Bold)
                }
            }

            if (liveProgress != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = accent.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.22f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Your Intake Today", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(liveProgress.label, style = MaterialTheme.typography.labelMedium, color = accent, fontWeight = FontWeight.Bold)
                        }
                        LinearProgressIndicator(
                            progress = { liveProgress.progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = accent,
                            trackColor = accent.copy(alpha = 0.16f)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Why Your Body Needs It", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(lesson.whyItMatters, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            if (lesson.lowSigns.isNotEmpty()) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CrimsonRed.copy(alpha = 0.07f)),
                    border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = CrimsonRed, modifier = Modifier.size(18.dp))
                            Text("Signs You Might Be Low", style = MaterialTheme.typography.labelLarge, color = CrimsonRed, fontWeight = FontWeight.Bold)
                        }
                        lesson.lowSigns.forEach { sign ->
                            Text("• $sign", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }

            if (lesson.boostsAbsorption.isNotBlank() || lesson.blocksAbsorption.isNotBlank()) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Absorption Guide", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        if (lesson.boostsAbsorption.isNotBlank()) {
                            Text("✓ Boosts uptake: ${lesson.boostsAbsorption}", style = MaterialTheme.typography.bodySmall, color = RoyalBlue, fontWeight = FontWeight.Medium)
                        }
                        if (lesson.blocksAbsorption.isNotBlank()) {
                            Text("✕ Reduces uptake: ${lesson.blocksAbsorption}", style = MaterialTheme.typography.bodySmall, color = CrimsonRed)
                        }
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = RosePink.copy(alpha = 0.08f)),
                border = BorderStroke(1.dp, RosePink.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = RosePink, modifier = Modifier.size(18.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("How to Get More Daily", style = MaterialTheme.typography.labelLarge, color = RosePink, fontWeight = FontWeight.Bold)
                        Text(lesson.tamilKitchenTip, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
                border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Good to Know", style = MaterialTheme.typography.labelLarge, color = RoyalBlue, fontWeight = FontWeight.Bold)
                        Text(lesson.mythBuster, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            }

            if (topFoods.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Best Food Sources (${topFoods.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    topFoods.forEach { food ->
                        val title = NutrientGapEngine.cleanSingleIngredientTitle(food)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NutriFoodImage(
                                imageAsset = food.imageAsset,
                                contentDescription = title,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(highlightForLesson(lesson.id, food), style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.Bold)
                                Text(food.servingLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = RoyalBlue,
                                modifier = Modifier.clickable { onQuickLog(food) }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("Ate", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

private fun pickTopFoods(lessonId: String, foods: List<FoodItem>): List<FoodItem> {
    val sorted = when (lessonId) {
        "learn_magnesium" -> foods.filter { it.magnesiumMg >= 20.0 }.sortedByDescending { it.magnesiumMg }
        "learn_zinc" -> foods.filter { it.zincMg >= 0.5 }.sortedByDescending { it.zincMg }
        "learn_protein" -> foods.filter { it.proteinG >= 3.0 }.sortedByDescending { it.proteinG }
        "learn_iron" -> foods.filter { it.ironMg >= 0.8 }.sortedByDescending { it.ironMg }
        "learn_b12" -> foods.filter { it.vitaminB12Mcg > 0.1 }.sortedByDescending { it.vitaminB12Mcg }
        "learn_vit_d" -> foods.filter { it.vitaminDMcg > 0.1 }.sortedByDescending { it.vitaminDMcg }
        "learn_calcium" -> foods.filter { it.calciumMg >= 25.0 }.sortedByDescending { it.calciumMg }
        "learn_fiber" -> foods.filter { it.fiberG >= 2.5 }.sortedByDescending { it.fiberG }
        "learn_omega3" -> foods.filter {
            "OMEGA_3" in it.tags || it.id in setOf("sf_mackerel", "sf_mathi_sardines", "sf_atlantic_salmon", "sf_oyster", "sf_flaxseeds", "sf_chia_seeds", "sf_walnuts_almonds", "sf_avocado")
        }.sortedByDescending { it.fatG }
        "learn_gi_carbs" -> foods.filter { it.glycemicIndex == GlycemicIndex.LOW && it.fiberG >= 2.5 }.sortedByDescending { it.fiberG }
        "learn_sat_fat" -> foods.filter { it.saturatedFatG <= 1.2 && (it.fiberG >= 2.0 || "HEART_HEALTHY" in it.tags || "OMEGA_3" in it.tags) }.sortedByDescending { it.fiberG }
        "learn_vit_c" -> foods.filter {
            it.vitaminCMg >= 15.0 || "VITAMIN_C" in it.tags
        }.sortedByDescending { it.vitaminCMg }
        "learn_potassium" -> foods.filter {
            it.potassiumMg >= 240.0 || "POTASSIUM" in it.tags
        }.sortedByDescending { it.potassiumMg }
        "learn_vit_a" -> foods.filter {
            "VITAMIN_A" in it.tags || it.id in setOf("sf_beef_liver", "sf_chicken_liver", "sf_goat_liver", "sf_carrot", "sf_sweet_potato", "sf_spinach_kale", "sf_murungai_keerai", "sf_mango", "sf_papaya", "sf_tomato", "sf_whole_eggs")
        }
        "learn_folate" -> foods.filter {
            "FOLATE" in it.tags || it.id in setOf("sf_chicken_liver", "sf_soya", "sf_lentils_chickpeas", "sf_spinach_kale", "sf_beetroot", "sf_green_peas", "sf_broccoli", "sf_cauliflower", "sf_okra", "sf_peanuts", "sf_sunflower_seeds", "sf_mango", "sf_strawberry")
        }
        "learn_vit_e" -> foods.filter {
            it.id in setOf("sf_sunflower_seeds", "sf_almonds", "sf_hazelnuts", "sf_pumpkin_seeds", "sf_spinach_kale", "sf_avocado", "sf_olive_oil", "sf_peanuts")
        }
        "learn_vit_k" -> foods.filter {
            "VITAMIN_K" in it.tags || it.id in setOf("sf_spinach_kale", "sf_broccoli", "sf_green_peas", "sf_okra", "sf_cucumber", "sf_grapes", "sf_carrot", "sf_avocado")
        }
        "learn_probiotics" -> foods.filter {
            "PROBIOTIC" in it.tags || it.id in setOf("sf_curd", "sf_greek_yogurt", "sf_wood_apple", "sf_onion", "sf_garlic", "sf_banana", "sf_apple", "sf_chia_seeds", "sf_flaxseeds")
        }
        else -> foods.sortedByDescending { it.fiberG }
    }
    return sorted.ifEmpty { foods.sortedByDescending { it.proteinG + it.fiberG } }
        .distinctBy { it.id }
        .take(8)
}

private fun highlightForLesson(lessonId: String, food: FoodItem): String = when (lessonId) {
    "learn_magnesium" -> "${food.magnesiumMg.roundToInt()}mg Magnesium"
    "learn_zinc" -> "${food.zincMg.round1()}mg Zinc"
    "learn_protein" -> "${food.proteinG.round1()}g Protein"
    "learn_iron" -> "${food.ironMg.round1()}mg Iron"
    "learn_b12" -> "${food.vitaminB12Mcg.round1()}mcg Vitamin B12"
    "learn_vit_d" -> "${food.vitaminDMcg.round1()}mcg Vitamin D"
    "learn_calcium" -> "${food.calciumMg.roundToInt()}mg Calcium"
    "learn_fiber" -> "${food.fiberG.round1()}g Fiber"
    "learn_omega3" -> "Healthy Fats & Omega-3 • ${food.fatG.round1()}g fat"
    "learn_gi_carbs" -> "Low GI • ${food.fiberG.round1()}g Fiber"
    "learn_sat_fat" -> "Only ${food.saturatedFatG.round1()}g Sat. Fat • ${food.fiberG.round1()}g Fiber"
    "learn_vit_c" -> "${food.vitaminCMg.roundToInt()}mg Vitamin C"
    "learn_potassium" -> "${food.potassiumMg.roundToInt()}mg Potassium"
    "learn_vit_a" -> "Rich Beta-Carotene & Vitamin A"
    "learn_folate" -> "Rich Natural Folate (Vitamin B9)"
    "learn_vit_e" -> "Rich Antioxidant Vitamin E"
    "learn_vit_k" -> "Rich Bone-Supporting Vitamin K"
    "learn_probiotics" -> "Probiotic & Prebiotic Gut Fuel"
    else -> "${food.caloriesPerServing.roundToInt()} kcal"
}

private fun Double.round1(): Double = (this * 10.0).roundToInt() / 10.0
