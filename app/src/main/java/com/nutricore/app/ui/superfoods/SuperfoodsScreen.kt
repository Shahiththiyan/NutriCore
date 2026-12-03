package com.nutricore.app.ui.superfoods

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nutricore.app.domain.model.NutritionTargets
import com.nutricore.app.domain.model.Superfood
import com.nutricore.app.domain.model.SuperfoodBrowseGroup
import com.nutricore.app.domain.model.SuperfoodKnowledgeBank
import com.nutricore.app.domain.model.UserProfile
import com.nutricore.app.ui.components.NutriFoodImage
import com.nutricore.app.ui.components.TagPill
import com.nutricore.app.ui.theme.CrimsonRed
import com.nutricore.app.ui.theme.RosePink
import com.nutricore.app.ui.theme.RoyalBlue
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuperfoodsScreen(
    targets: NutritionTargets,
    allowedSuperfoods: List<Superfood>,
    onLogSuperfood: (Superfood) -> Unit,
    onOpenProfile: () -> Unit
) {
    var selectedGroup by remember { mutableStateOf(SuperfoodBrowseGroup.ALL) }
    var selectedDetail by remember { mutableStateOf<Superfood?>(null) }

    val displayed = remember(allowedSuperfoods, selectedGroup) {
        val base = if (selectedGroup == SuperfoodBrowseGroup.ALL) {
            allowedSuperfoods
        } else {
            allowedSuperfoods.filter { SuperfoodKnowledgeBank.groupFor(it) == selectedGroup }
        }
        base.sortedByDescending { SuperfoodKnowledgeBank.nutrientDensityScore(it) }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(2) }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Superfoods", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = "${displayed.size} whole foods • Ranked by nutrition value",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .size(42.dp)
                        .clickable(onClick = onOpenProfile)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.Person,
                            contentDescription = "Profile",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Clean single-row category pills (Fruits, Vegetables, Seeds & Nuts, etc.)
        item(span = { GridItemSpan(2) }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SuperfoodBrowseGroup.entries.forEach { group ->
                    val selected = selectedGroup == group
                    val count = remember(allowedSuperfoods, group) {
                        if (group == SuperfoodBrowseGroup.ALL) allowedSuperfoods.size
                        else allowedSuperfoods.count { SuperfoodKnowledgeBank.groupFor(it) == group }
                    }
                    if (count > 0) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) RoyalBlue else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (selected) RoyalBlue else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.clickable { selectedGroup = group }
                        ) {
                            Text(
                                text = "${group.label} ($count)",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        items(displayed, key = { it.id }) { sf ->
            val groupLabel = remember(sf.id) { SuperfoodKnowledgeBank.groupFor(sf).label }
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedDetail = sf }
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(126.dp)
                    ) {
                        NutriFoodImage(
                            imageAsset = sf.imageAsset,
                            contentDescription = sf.name,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.74f))))
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.Black.copy(alpha = 0.48f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                        ) {
                            Text(
                                text = groupLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = sf.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(10.dp)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = sf.keyNutrients.firstOrNull().orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${sf.calories.roundToInt()} kcal • ${sf.servingLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }

    val activeDetail = selectedDetail
    if (activeDetail != null) {
        SuperfoodDetailSheet(
            superfood = activeDetail,
            targets = targets,
            onAddToLog = {
                onLogSuperfood(activeDetail)
                selectedDetail = null
            },
            onDismiss = { selectedDetail = null }
        )
    }
}

private data class NutrientStatTile(
    val label: String,
    val value: String,
    val accent: Color
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun SuperfoodDetailSheet(
    superfood: Superfood,
    targets: NutritionTargets,
    onAddToLog: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scrollState = rememberScrollState()
    val richInfo = remember(superfood.id) { SuperfoodKnowledgeBank.infoFor(superfood) }

    val dailyImpactPills = remember(superfood, targets) {
        buildList {
            fun addIfNotable(name: String, value: Double, target: Double, color: Color) {
                if (target > 0.0 && value > 0.0) {
                    val pct = ((value / target) * 100.0).roundToInt()
                    if (pct >= 8) add(Triple("$pct% Daily $name", color, pct))
                }
            }
            addIfNotable("Magnesium", superfood.magnesiumMg, targets.magnesiumMg, RoyalBlue)
            addIfNotable("Zinc", superfood.zincMg, targets.zincMg, RosePink)
            addIfNotable("Protein", superfood.proteinG, targets.proteinG, RoyalBlue)
            addIfNotable("Iron", superfood.ironMg, targets.ironMg, CrimsonRed)
            addIfNotable("Potassium", superfood.potassiumMg, targets.potassiumMg, RoyalBlue)
            addIfNotable("Vit C", superfood.vitaminCMg, targets.vitaminCMg, RosePink)
            addIfNotable("Fiber", superfood.fiberG, targets.fiberG, RoyalBlue)
            addIfNotable("Calcium", superfood.calciumMg, targets.calciumMg, RoyalBlue)
            addIfNotable("Vit B12", superfood.vitaminB12Mcg, targets.vitaminB12Mcg, RosePink)
            addIfNotable("Vit D", superfood.vitaminDMcg, targets.vitaminDMcg, RoyalBlue)
        }.sortedByDescending { it.third }.take(4)
    }

    val statTiles = remember(superfood) {
        buildList {
            add(NutrientStatTile("Calories", "${superfood.calories.roundToInt()} kcal", RoyalBlue))
            add(NutrientStatTile("Protein", "${formatOneDecimal(superfood.proteinG)}g", RoyalBlue))
            add(NutrientStatTile("Magnesium", "${superfood.magnesiumMg.roundToInt()}mg", RoyalBlue))
            add(NutrientStatTile("Zinc", "${formatOneDecimal(superfood.zincMg)}mg", RosePink))
            add(NutrientStatTile("Iron", "${formatOneDecimal(superfood.ironMg)}mg", CrimsonRed))
            add(NutrientStatTile("Potassium", "${superfood.potassiumMg.roundToInt()}mg", RoyalBlue))
            if (superfood.vitaminCMg > 0.0) {
                add(NutrientStatTile("Vit C", "${superfood.vitaminCMg.roundToInt()}mg", RosePink))
            }
            add(NutrientStatTile("Fiber", "${formatOneDecimal(superfood.fiberG)}g", RoyalBlue))
            add(NutrientStatTile("Calcium", "${superfood.calciumMg.roundToInt()}mg", RoyalBlue))
            if (superfood.vitaminB12Mcg > 0.0) {
                add(NutrientStatTile("Vit B12", "${formatOneDecimal(superfood.vitaminB12Mcg)}mcg", RosePink))
            }
            if (superfood.vitaminDMcg > 0.0) {
                add(NutrientStatTile("Vit D", "${formatOneDecimal(superfood.vitaminDMcg)}mcg", RoyalBlue))
            }
            add(NutrientStatTile("Sat. Fat", "${formatOneDecimal(superfood.saturatedFatG)}g", CrimsonRed))
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Hero Photo with Badges
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                NutriFoodImage(
                    imageAsset = superfood.imageAsset,
                    contentDescription = superfood.name,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))))
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(shape = RoundedCornerShape(999.dp), color = RoyalBlue.copy(alpha = 0.88f)) {
                        Text(
                            text = richInfo.group.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Surface(shape = RoundedCornerShape(999.dp), color = Color.Black.copy(alpha = 0.58f)) {
                        Text(
                            text = superfood.dietType.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    Text(superfood.name, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text(
                        text = "${superfood.servingLabel} • ${superfood.calories.roundToInt()} kcal",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
            }

            // 2. Headline Summary
            if (superfood.tagline.isNotBlank()) {
                Text(
                    text = superfood.tagline,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // 3. Personalized % of Your Daily Goal Impact
            if (dailyImpactPills.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Your Daily Goal Impact (1 Serving)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        dailyImpactPills.forEach { (label, color, _) ->
                            TagPill(
                                text = label,
                                containerColor = color.copy(alpha = 0.12f),
                                contentColor = color
                            )
                        }
                    }
                }
            }

            // 4. Full Nutrition Per Serving Grid
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Nutrition Per Serving (${superfood.servingLabel})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                statTiles.chunked(3).forEach { rowTiles ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowTiles.forEach { tile ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = tile.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = tile.value,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = tile.accent,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        repeat(3 - rowTiles.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // 5. Key Vitamins, Minerals & Bioactives
            val microHighlights = (richInfo.extraMicronutrients + superfood.keyNutrients).distinct().take(6)
            if (microHighlights.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Key Vitamins & Bioactives",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        microHighlights.forEach { nut ->
                            TagPill(nut, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            // 6. Key Health Benefits (3 science-backed bullet points)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Health Benefits",
                            style = MaterialTheme.typography.labelLarge,
                            color = RoyalBlue,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    richInfo.benefits.forEach { benefit ->
                        Text(
                            text = "• $benefit",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // 7. Best Time to Eat & Smart Pairing Synergy
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = RosePink.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, RosePink.copy(alpha = 0.22f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = RosePink, modifier = Modifier.size(18.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Best Time to Eat", style = MaterialTheme.typography.labelLarge, color = RosePink, fontWeight = FontWeight.Bold)
                            Text(richInfo.bestTimeToEat, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = RosePink, modifier = Modifier.size(18.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Smart Pairing Tip", style = MaterialTheme.typography.labelLarge, color = RosePink, fontWeight = FontWeight.Bold)
                            Text(richInfo.smartPairing, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }

            // 8. How to Prepare & Portion Note
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                        Text(
                            text = "How to Eat & Portion Guide",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = superfood.howToUseTamil,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Tip: ${richInfo.portionTip}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // 9. Best For Health Goals
            if (superfood.goalTags.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Best For",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        superfood.goalTags.forEach { goal ->
                            TagPill(
                                text = goal.shortLabel,
                                containerColor = RosePink.copy(alpha = 0.12f),
                                contentColor = RosePink
                            )
                        }
                    }
                }
            }

            // 10. Action Button
            Button(
                onClick = onAddToLog,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Log Today", style = MaterialTheme.typography.titleSmall)
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

private fun formatOneDecimal(value: Double): String {
    val rounded = (value * 10.0).roundToInt() / 10.0
    return if (rounded == rounded.toInt().toDouble()) "${rounded.toInt()}" else "$rounded"
}
