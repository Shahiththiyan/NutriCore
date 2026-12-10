package com.nutricore.app.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutricore.app.domain.engine.NutrientGapEngine
import com.nutricore.app.domain.engine.SmartSearchMatcher
import com.nutricore.app.domain.model.FoodItem
import com.nutricore.app.domain.model.MealLogEntry
import com.nutricore.app.domain.model.MealSlot
import com.nutricore.app.domain.model.NutrientSnapshot
import com.nutricore.app.domain.model.NutritionTargets
import com.nutricore.app.domain.model.UserProfile
import com.nutricore.app.domain.model.WeeklyAverageSummary
import com.nutricore.app.ui.components.NutriFoodImage
import com.nutricore.app.ui.theme.RosePink
import com.nutricore.app.ui.theme.RoyalBlue
import com.nutricore.app.ui.theme.SkyBlueAccent
import com.nutricore.app.ui.theme.VividRubyRed
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    profile: UserProfile,
    targets: NutritionTargets,
    selectedDateIso: String,
    isToday: Boolean,
    todayLogs: List<MealLogEntry>,
    weeklySummary: WeeklyAverageSummary,
    allowedFoods: List<FoodItem>,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onJumpToToday: () -> Unit,
    onSelectDate: (String) -> Unit,
    onLogFood: (FoodItem, MealSlot, Double, String?) -> Unit,
    onDeleteLog: (Long) -> Unit,
    onCreateCustomFood: (
        name: String,
        category: String,
        servingLabel: String,
        servingGrams: Double,
        calories: Double,
        proteinG: Double,
        carbsG: Double,
        fiberG: Double,
        fatG: Double,
        saturatedFatG: Double,
        ironMg: Double,
        calciumMg: Double,
        magnesiumMg: Double,
        zincMg: Double,
        potassiumMg: Double,
        vitaminCMg: Double,
        logImmediately: Boolean,
        slot: MealSlot
    ) -> Unit,
    onDeleteCustomFood: (String) -> Unit,
    onOpenGapFinder: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val totals = remember(todayLogs) {
        todayLogs.fold(NutrientSnapshot()) { acc, entry -> acc + entry.nutrients }
    }
    val logsByFoodId = remember(todayLogs) {
        todayLogs.groupBy { it.foodId }
    }
    val homeFoods = remember(allowedFoods) {
        val everydayOrder = listOf(
            "meal_white_rice", "meal_dhal", "sf_curd", "sf_potato",
            "meal_pittu", "meal_string_hoppers", "meal_idli", "meal_dosai",
            "meal_chapati", "meal_sambar", "meal_noodles", "meal_kottu", "meal_pizza"
        )
        val orderMap = everydayOrder.withIndex().associate { it.value to it.index }
        val hiddenFromHome = setOf(
            "sf_pirandai",
            "sf_sundakkai",
            "sf_kollu",
            "sf_mappillai_samba",
            "meal_pongal"
        )
        allowedFoods.filter {
            it.id !in hiddenFromHome &&
                (it.isCustom || NutrientGapEngine.isSingleIngredientFood(it) || NutrientGapEngine.isEverydayHomeMeal(it))
        }.sortedWith(
            compareBy<FoodItem> {
                when {
                    it.isCustom -> -1
                    orderMap[it.id] != null -> orderMap[it.id]!!
                    NutrientGapEngine.isEverydayHomeMeal(it) -> 50
                    else -> 100
                }
            }.thenBy { NutrientGapEngine.cleanSingleIngredientTitle(it) }
        )
    }
    val oilFood = remember(allowedFoods) { allowedFoods.firstOrNull { it.id == "quick_oil_tbsp" } }
    val sugarFood = remember(allowedFoods) { allowedFoods.firstOrNull { it.id == "quick_sugar_5g" } }
    val hasCustomFoods = remember(homeFoods) { homeFoods.any { it.isCustom } }

    val autoSlot = remember {
        when (LocalTime.now().hour) {
            in 4..10 -> MealSlot.BREAKFAST
            in 11..15 -> MealSlot.LUNCH
            in 16..18 -> MealSlot.SNACK
            else -> MealSlot.DINNER
        }
    }

    val dateDisplayLabel = remember(selectedDateIso) { formatFriendlyDate(selectedDateIso) }

    var activePane by remember { mutableIntStateOf(0) } // 0 = Add Foods, 1 = Eaten
    var selectedCategory by remember { mutableStateOf("All") }
    var showSearch by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var customDialogMode by remember { mutableStateOf<String?>(null) }
    var portionPickerFood by remember { mutableStateOf<FoodItem?>(null) }
    var showCustomFoodDialog by remember { mutableStateOf(false) }
    var showWeeklyDialog by remember { mutableStateOf(false) }

    val categoryChips = remember(hasCustomFoods) {
        buildList {
            add("All")
            if (hasCustomFoods) add("My Foods")
            addAll(listOf("Meals", "Fruits", "Vegetables", "Pulses & Grains", "Meats", "Seafood", "Dairy & Eggs", "Nuts & Seeds", "Oil & Sugar"))
        }
    }

    val filteredFoods = remember(homeFoods, selectedCategory, query) {
        val byCat = when (selectedCategory) {
            "My Foods" -> homeFoods.filter { it.isCustom }
            "Meals" -> homeFoods.filter { NutrientGapEngine.isEverydayHomeMeal(it) }
            "Fruits" -> homeFoods.filter {
                it.category.equals("Fruits", true) || "FRUIT" in it.tags ||
                    it.id in setOf("sf_avocado", "sf_berries", "sf_nellikai", "sf_strawberry", "sf_jackfruit", "sf_wood_apple")
            }
            "Vegetables" -> homeFoods.filter { it.category.equals("Vegetables", true) || "VEGETABLE" in it.tags || it.id in setOf("sf_spinach_kale", "sf_sweet_potato", "sf_murungai_keerai", "sf_potato") }
            "Pulses & Grains" -> homeFoods.filter {
                it.category.equals("Pulses & Grains", true) || it.category.equals("Grains & Pulses", true) ||
                    it.id in setOf("sf_soya", "sf_lentils_chickpeas", "sf_ulundhu", "sf_kurakkan_ragi", "sf_kambu", "sf_thinai", "sf_karuppu_kavuni")
            }
            "Meats" -> homeFoods.filter { it.category.equals("Meats", true) || "MEAT" in it.tags || it.id in setOf("sf_chicken_liver", "sf_goat_liver", "sf_beef_liver") }
            "Seafood" -> homeFoods.filter { it.category.equals("Seafood", true) || "SEAFOOD" in it.tags || it.id in setOf("sf_mathi_sardines", "sf_atlantic_salmon") }
            "Dairy & Eggs" -> homeFoods.filter { it.category.equals("Dairy & Eggs", true) || it.id in setOf("sf_whole_eggs", "sf_fortified_milk", "sf_curd", "sf_greek_yogurt", "sf_kefir", "sf_cottage_cheese_tofu", "sf_paneer") }
            "Nuts & Seeds" -> homeFoods.filter {
                it.category.equals("Seeds & Nuts", true) || it.category.equals("Nuts & Seeds", true) || "NUT_SEED" in it.tags ||
                    it.id in setOf("sf_pumpkin_seeds", "sf_flaxseeds", "sf_chia_seeds", "sf_karuppu_ellu", "sf_walnuts_almonds", "sf_vendhayam", "sf_dark_chocolate", "sf_olive_oil", "sf_karunjeeragam")
            }
            "Oil & Sugar" -> emptyList()
            else -> homeFoods
        }
        SmartSearchMatcher.filterFoods(byCat, query)
    }

    val rawCalProgress = (totals.calories / targets.caloriesKcal.coerceAtLeast(1)).toFloat().coerceIn(0f, 1f)
    val animatedCalProgress by animateFloatAsState(
        targetValue = rawCalProgress,
        animationSpec = tween(durationMillis = 280),
        label = "cal_progress"
    )
    val calPct = ((totals.calories / targets.caloriesKcal.coerceAtLeast(1)) * 100.0).roundToInt()
    val remainingKcal = (targets.caloriesKcal - totals.calories).coerceAtLeast(0.0).roundToInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // =========================================================================
        // ZONE 1: DATE SWITCHER + HERO CALORIE + ALL 12 LIVE NUTRIENTS
        // =========================================================================
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                // Hero Calorie Card with integrated < Today > switcher & 7d Avg button
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(RoyalBlue, RosePink, VividRubyRed)))
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Date switcher & quick actions row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.20f),
                                modifier = Modifier
                                    .size(26.dp)
                                    .clickable(onClick = onPreviousDay)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous day", tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.18f),
                                modifier = Modifier.clickable { if (!isToday) onJumpToToday() else showWeeklyDialog = true }
                            ) {
                                Text(
                                    text = dateDisplayLabel,
                                    fontSize = 12.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = if (isToday) 0.08f else 0.20f),
                                modifier = Modifier
                                    .size(26.dp)
                                    .clickable(enabled = !isToday, onClick = onNextDay)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Rounded.ChevronRight,
                                        contentDescription = "Next day",
                                        tint = Color.White.copy(alpha = if (isToday) 0.4f else 1f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.22f),
                                modifier = Modifier.clickable { showWeeklyDialog = true }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(Icons.Rounded.BarChart, contentDescription = "7-Day Average", tint = Color.White, modifier = Modifier.size(14.dp))
                                    Text("7d", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.22f),
                                modifier = Modifier.clickable(onClick = onOpenGapFinder)
                            ) {
                                Text(
                                    text = "Gaps →",
                                    fontSize = 11.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.24f),
                                modifier = Modifier
                                    .size(28.dp)
                                    .clickable(onClick = onOpenProfile)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Rounded.Person,
                                        contentDescription = "Profile",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Calorie headline + remaining + goal percentage badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${totals.calories.roundToInt()} / ${targets.caloriesKcal} kcal",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "$remainingKcal kcal left • ${profile.name}",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.9f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.22f)
                        ) {
                            Text(
                                text = "$calPct% goal",
                                fontSize = 12.sp,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { animatedCalProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.26f)
                    )
                }

                // ALL 12 NUTRIENTS ALWAYS VISIBLE — Bold Animated Bars (incl. Potassium & Vit C!)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        BigLiveNutrientBar("Protein", totals.proteinG, targets.proteinG, "g", RoyalBlue, Modifier.weight(1f))
                        BigLiveNutrientBar("Magnesium", totals.magnesiumMg, targets.magnesiumMg, "mg", RoyalBlue, Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        BigLiveNutrientBar("Zinc", totals.zincMg, targets.zincMg, "mg", RosePink, Modifier.weight(1f))
                        BigLiveNutrientBar("Iron", totals.ironMg, targets.ironMg, "mg", VividRubyRed, Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        BigLiveNutrientBar("Potassium", totals.potassiumMg, targets.potassiumMg, "mg", SkyBlueAccent, Modifier.weight(1f))
                        BigLiveNutrientBar("Vit C", totals.vitaminCMg, targets.vitaminCMg, "mg", RosePink, Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        BigLiveNutrientBar("Fiber", totals.fiberG, targets.fiberG, "g", RoyalBlue, Modifier.weight(1f))
                        BigLiveNutrientBar("Calcium", totals.calciumMg, targets.calciumMg, "mg", SkyBlueAccent, Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        BigLiveNutrientBar("Vit B12", totals.vitaminB12Mcg, targets.vitaminB12Mcg, "mcg", RosePink, Modifier.weight(1f))
                        BigLiveNutrientBar("Vit D", totals.vitaminDMcg, targets.vitaminDMcg, "mcg", SkyBlueAccent, Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        BigLiveNutrientBar("Carbs", totals.carbsG, targets.carbsG, "g", RoyalBlue, Modifier.weight(1f))
                        BigLiveNutrientBar(
                            name = "Sat. Fat",
                            current = totals.saturatedFatG,
                            target = targets.saturatedFatMaxG,
                            unit = "g",
                            color = VividRubyRed,
                            modifier = Modifier.weight(1f),
                            isMaxLimit = true
                        )
                    }
                }
            }
        }

        // =========================================================================
        // ZONE 2: STREAMLINED TOOLBAR + INSTANT 1-TAP FOOD LIST / EATEN LOG
        // =========================================================================
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 14.dp, top = 7.dp, bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(modifier = Modifier.padding(3.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        HomePanePill(
                            text = "+ Add Foods",
                            selected = activePane == 0,
                            onClick = { activePane = 0 },
                            modifier = Modifier.weight(1f)
                        )
                        HomePanePill(
                            text = "Eaten (${todayLogs.size})",
                            selected = activePane == 1,
                            onClick = { activePane = 1 },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (activePane == 0) {
                    // + Custom Food Creator Button
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .height(38.dp)
                            .clickable { showCustomFoodDialog = true }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 9.dp),
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Create custom food", tint = RoyalBlue, modifier = Modifier.size(16.dp))
                            Text("Custom", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (showSearch || query.isNotEmpty()) RoyalBlue else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (showSearch || query.isNotEmpty()) RoyalBlue else MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .size(38.dp)
                            .clickable {
                                if (showSearch && query.isNotEmpty()) {
                                    query = ""
                                } else {
                                    showSearch = !showSearch
                                }
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (showSearch) Icons.Rounded.Close else Icons.Rounded.Search,
                                contentDescription = "Search foods",
                                tint = if (showSearch || query.isNotEmpty()) Color.White else RoyalBlue,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = activePane == 0 && showSearch) {
                OutlinedTextField(
                    value = query,
                    onValueChange = {
                        query = it
                        if (selectedCategory == "Oil & Sugar" && it.isNotBlank()) selectedCategory = "All"
                    },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                            }
                        }
                    },
                    placeholder = { Text("Search rice, egg, guava, banana, chicken...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (activePane == 0) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(categoryChips) { chip ->
                        val selected = selectedCategory == chip
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) RoyalBlue else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (selected) RoyalBlue else MaterialTheme.colorScheme.outline),
                            modifier = Modifier.clickable { selectedCategory = chip }
                        ) {
                            Text(
                                text = chip,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }

        // Scrollable Food List or Eaten List
        if (activePane == 0) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 22.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                val showOilSugarCard = selectedCategory == "Oil & Sugar" ||
                    query.contains("oil", ignoreCase = true) ||
                    query.contains("sugar", ignoreCase = true)

                if (showOilSugarCard && (oilFood != null || sugarFood != null)) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("Tap to Add Cooking Oil or Sugar", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (oilFood != null) {
                                        QuickMeasureChip("+ 1 tbsp Oil (120 kcal)", RoyalBlue) {
                                            onLogFood(oilFood, autoSlot, 1.0, "1 tbsp oil")
                                        }
                                        QuickMeasureChip("+ ½ tbsp Oil (60 kcal)", RoyalBlue) {
                                            onLogFood(oilFood, autoSlot, 0.5, "½ tbsp oil")
                                        }
                                        QuickMeasureChip("Custom Oil tbsp", RoyalBlue) {
                                            customDialogMode = "oil"
                                        }
                                    }
                                    if (sugarFood != null) {
                                        QuickMeasureChip("+ 5g Sugar (20 kcal)", RosePink) {
                                            onLogFood(sugarFood, autoSlot, 1.0, "5g sugar (1 tsp)")
                                        }
                                        QuickMeasureChip("+ 10g Sugar (40 kcal)", RosePink) {
                                            onLogFood(sugarFood, autoSlot, 2.0, "10g sugar (2 tsp)")
                                        }
                                        QuickMeasureChip("Custom g Sugar", VividRubyRed) {
                                            customDialogMode = "sugar"
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                items(filteredFoods, key = { it.id }) { food ->
                    val title = NutrientGapEngine.cleanSingleIngredientTitle(food)
                    val matchingLogs = logsByFoodId[food.id].orEmpty()
                    val countToday = matchingLogs.size
                    val highlight = buildList {
                        add("${food.caloriesPerServing.roundToInt()} kcal")
                        if (food.proteinG >= 2.0) add("${food.proteinG.round1()}g P")
                        if (food.vitaminCMg >= 20.0) add("${food.vitaminCMg.roundToInt()}mg Vit C")
                        if (food.potassiumMg >= 250.0) add("${food.potassiumMg.roundToInt()}mg K")
                        if (food.magnesiumMg >= 20.0) add("${food.magnesiumMg.roundToInt()}mg Mg")
                        if (food.zincMg >= 0.8) add("${food.zincMg.round1()}mg Zn")
                    }.take(3).joinToString(" • ")

                    Card(
                        shape = RoundedCornerShape(15.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (countToday > 0) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
                            else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (countToday > 0) RoyalBlue.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Tapping photo or text opens Quick Portion Picker (½x, 1x, 1.5x, 2x, Custom g)
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { portionPickerFood = food },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                NutriFoodImage(
                                    imageAsset = food.imageAsset,
                                    contentDescription = title,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (food.isCustom) {
                                            Surface(
                                                shape = RoundedCornerShape(4.dp),
                                                color = RosePink.copy(alpha = 0.14f)
                                            ) {
                                                Text(
                                                    text = "Custom",
                                                    fontSize = 9.sp,
                                                    color = RosePink,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = "${food.servingLabel} • $highlight",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            // Instant 1-tap - / + buttons
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (countToday > 0) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clickable { onDeleteLog(matchingLogs.first().id) }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Rounded.Remove,
                                                contentDescription = "Remove one",
                                                tint = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "$countToday",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = RoyalBlue
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = RoyalBlue,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clickable { onLogFood(food, autoSlot, 1.0, food.servingLabel) }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Rounded.Add,
                                            contentDescription = "Add",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 22.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                if (todayLogs.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { activePane = 0 }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(32.dp))
                                Text("Nothing logged for $dateDisplayLabel", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Tap + Add Foods above to watch all 12 tracking bars fill up live!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(todayLogs, key = { it.id }) { entry ->
                        Card(
                            shape = RoundedCornerShape(15.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                NutriFoodImage(
                                    imageAsset = entry.imageAsset,
                                    contentDescription = entry.displayName,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.displayName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        text = "${entry.servingLabel} • ${entry.nutrients.calories.roundToInt()} kcal",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onDeleteLog(entry.id) }) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = "Remove",
                                        tint = VividRubyRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Quick Portion Picker Dialog (½x, 1x, 1.5x, 2x or Custom Grams)
    val activePortionFood = portionPickerFood
    if (activePortionFood != null) {
        QuickPortionDialog(
            food = activePortionFood,
            onLog = { mult, label ->
                onLogFood(activePortionFood, autoSlot, mult, label)
                portionPickerFood = null
            },
            onDeleteCustom = if (activePortionFood.isCustom) {
                {
                    onDeleteCustomFood(activePortionFood.id)
                    portionPickerFood = null
                }
            } else null,
            onDismiss = { portionPickerFood = null }
        )
    }

    // Custom Food Creator Dialog
    if (showCustomFoodDialog) {
        CustomFoodCreatorDialog(
            onCreate = { name, cat, servingLabel, grams, kcal, prot, carbs, fiber, fat, satFat, iron, calc, mag, zinc, pot, vitC, logNow ->
                onCreateCustomFood(
                    name, cat, servingLabel, grams, kcal, prot, carbs, fiber, fat, satFat,
                    iron, calc, mag, zinc, pot, vitC, logNow, autoSlot
                )
                showCustomFoodDialog = false
            },
            onDismiss = { showCustomFoodDialog = false }
        )
    }

    // 7-Day Average & History Dialog
    if (showWeeklyDialog) {
        WeeklyHistoryDialog(
            summary = weeklySummary,
            targets = targets,
            selectedDateIso = selectedDateIso,
            onSelectDate = { dateStr ->
                onSelectDate(dateStr)
                showWeeklyDialog = false
            },
            onDismiss = { showWeeklyDialog = false }
        )
    }

    // Custom Oil / Sugar Dialog
    val activeCustom = customDialogMode
    if (activeCustom != null) {
        var amountText by remember(activeCustom) { mutableStateOf(if (activeCustom == "oil") "2" else "15") }
        AlertDialog(
            onDismissRequest = { customDialogMode = null },
            title = { Text(if (activeCustom == "oil") "Add Cooking Oil (tbsp)" else "Add Sugar (grams)") },
            text = {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() || it == '.' }) amountText = input
                    },
                    label = { Text(if (activeCustom == "oil") "Tablespoons (e.g., 0.5, 1, 2)" else "Grams of sugar (e.g., 5, 10, 20)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    val value = amountText.toDoubleOrNull() ?: 0.0
                    if (value > 0.0) {
                        if (activeCustom == "oil" && oilFood != null) {
                            val label = "${if (value == value.toInt().toDouble()) value.toInt() else value} tbsp oil"
                            onLogFood(oilFood, autoSlot, value, label)
                        } else if (activeCustom == "sugar" && sugarFood != null) {
                            val label = "${if (value == value.toInt().toDouble()) value.toInt() else value}g sugar"
                            onLogFood(sugarFood, autoSlot, value / 5.0, label)
                        }
                        customDialogMode = null
                    }
                }) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { customDialogMode = null }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickPortionDialog(
    food: FoodItem,
    onLog: (Double, String) -> Unit,
    onDeleteCustom: (() -> Unit)?,
    onDismiss: () -> Unit
) {
    val title = NutrientGapEngine.cleanSingleIngredientTitle(food)
    var selectedMult by remember(food.id) { mutableDoubleStateOf(1.0) }
    var useCustomGrams by remember(food.id) { mutableStateOf(false) }
    var gramsText by remember(food.id) { mutableStateOf("${food.servingGrams.roundToInt()}") }

    val effectiveMult = if (useCustomGrams) {
        val g = gramsText.toDoubleOrNull() ?: 0.0
        if (food.servingGrams > 0.0 && g > 0.0) g / food.servingGrams else 0.0
    } else {
        selectedMult
    }
    val preview = food.scaledNutrients(effectiveMult)
    val resolvedLabel = if (useCustomGrams) {
        val g = gramsText.toDoubleOrNull()?.roundToInt() ?: 0
        "${g}g"
    } else if (selectedMult == 1.0) {
        food.servingLabel
    } else {
        val multStr = when (selectedMult) {
            0.5 -> "½"
            1.5 -> "1.5"
            2.0 -> "2"
            else -> "${selectedMult.round1()}"
        }
        "$multStr × ${food.servingLabel}"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NutriFoodImage(
                    imageAsset = food.imageAsset,
                    contentDescription = title,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(food.servingLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Choose Portion", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0.5 to "½×", 1.0 to "1×", 1.5 to "1.5×", 2.0 to "2×").forEach { (mult, label) ->
                        FilterChip(
                            selected = !useCustomGrams && selectedMult == mult,
                            onClick = {
                                useCustomGrams = false
                                selectedMult = mult
                                gramsText = "${(food.servingGrams * mult).roundToInt()}"
                            },
                            label = { Text(label, fontWeight = FontWeight.Bold) }
                        )
                    }
                }

                OutlinedTextField(
                    value = gramsText,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() || it == '.' }) {
                            gramsText = input
                            useCustomGrams = true
                        }
                    },
                    label = { Text("Or Custom Grams (1 serving = ${food.servingGrams.roundToInt()}g)") },
                    suffix = {
                        Text(
                            text = "g",
                            fontWeight = FontWeight.Bold,
                            color = RoyalBlue
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${preview.calories.roundToInt()} kcal • ${preview.proteinG.round1()}g Protein • ${preview.carbsG.round1()}g Carbs",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = RoyalBlue
                        )
                        Text(
                            text = "Mg ${preview.magnesiumMg.roundToInt()}mg • Zn ${preview.zincMg.round1()}mg • K ${preview.potassiumMg.roundToInt()}mg • Vit C ${preview.vitaminCMg.roundToInt()}mg",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (onDeleteCustom != null) {
                    TextButton(onClick = onDeleteCustom) {
                        Icon(Icons.Rounded.Delete, contentDescription = null, tint = VividRubyRed, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Delete Custom Food", color = VividRubyRed)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = effectiveMult > 0.0,
                onClick = { onLog(effectiveMult, resolvedLabel) }
            ) {
                Text("Log Portion")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomFoodCreatorDialog(
    onCreate: (
        name: String,
        category: String,
        servingLabel: String,
        servingGrams: Double,
        calories: Double,
        proteinG: Double,
        carbsG: Double,
        fiberG: Double,
        fatG: Double,
        saturatedFatG: Double,
        ironMg: Double,
        calciumMg: Double,
        magnesiumMg: Double,
        zincMg: Double,
        potassiumMg: Double,
        vitaminCMg: Double,
        logImmediately: Boolean
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Meals") }
    var servingLabel by remember { mutableStateOf("1 serving") }
    var grams by remember { mutableStateOf("100") }
    var calories by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fiber by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    var satFat by remember { mutableStateOf("") }
    var iron by remember { mutableStateOf("") }
    var calcium by remember { mutableStateOf("") }
    var magnesium by remember { mutableStateOf("") }
    var zinc by remember { mutableStateOf("") }
    var potassium by remember { mutableStateOf("") }
    var vitaminC by remember { mutableStateOf("") }
    var logImmediately by remember { mutableStateOf(true) }

    val cats = listOf("Meals", "Fruits", "Vegetables", "Meats", "Seafood", "Dairy & Eggs", "Nuts & Seeds")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Custom Food (Offline)") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Food Name (e.g., Whey Scoop, Amma's Adai)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    cats.forEach { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c, fontSize = 11.sp) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = servingLabel,
                        onValueChange = { servingLabel = it },
                        label = { Text("Serving") },
                        singleLine = true,
                        modifier = Modifier.weight(1.3f)
                    )
                    DecimalField("Grams", grams, { grams = it }, Modifier.weight(0.9f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DecimalField("Calories*", calories, { calories = it }, Modifier.weight(1f))
                    DecimalField("Protein (g)", protein, { protein = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DecimalField("Carbs (g)", carbs, { carbs = it }, Modifier.weight(1f))
                    DecimalField("Fiber (g)", fiber, { fiber = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DecimalField("Fat (g)", fat, { fat = it }, Modifier.weight(1f))
                    DecimalField("Sat Fat (g)", satFat, { satFat = it }, Modifier.weight(1f))
                }
                Text("Optional Micronutrients", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DecimalField("Magnesium mg", magnesium, { magnesium = it }, Modifier.weight(1f))
                    DecimalField("Zinc mg", zinc, { zinc = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DecimalField("Potassium mg", potassium, { potassium = it }, Modifier.weight(1f))
                    DecimalField("Vit C mg", vitaminC, { vitaminC = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DecimalField("Iron mg", iron, { iron = it }, Modifier.weight(1f))
                    DecimalField("Calcium mg", calcium, { calcium = it }, Modifier.weight(1f))
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { logImmediately = !logImmediately }
                ) {
                    Checkbox(checked = logImmediately, onCheckedChange = { logImmediately = it })
                    Text("Log 1 serving right now", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank() && (calories.toDoubleOrNull() ?: -1.0) >= 0.0,
                onClick = {
                    onCreate(
                        name,
                        category,
                        servingLabel.ifBlank { "1 serving" },
                        grams.toDoubleOrNull() ?: 100.0,
                        calories.toDoubleOrNull() ?: 0.0,
                        protein.toDoubleOrNull() ?: 0.0,
                        carbs.toDoubleOrNull() ?: 0.0,
                        fiber.toDoubleOrNull() ?: 0.0,
                        fat.toDoubleOrNull() ?: 0.0,
                        satFat.toDoubleOrNull() ?: 0.0,
                        iron.toDoubleOrNull() ?: 0.0,
                        calcium.toDoubleOrNull() ?: 0.0,
                        magnesium.toDoubleOrNull() ?: 0.0,
                        zinc.toDoubleOrNull() ?: 0.0,
                        potassium.toDoubleOrNull() ?: 0.0,
                        vitaminC.toDoubleOrNull() ?: 0.0,
                        logImmediately
                    )
                }
            ) {
                Text("Save Food")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun DecimalField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            if (input.all { it.isDigit() || it == '.' }) onValueChange(input)
        },
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier
    )
}

@Composable
private fun WeeklyHistoryDialog(
    summary: WeeklyAverageSummary,
    targets: NutritionTargets,
    selectedDateIso: String,
    onSelectDate: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val avg = summary.dailyAverage
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("7-Day Average & History", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = if (summary.daysLogged == 0) "No meals logged in the past 7 days yet"
                    else "Averaged across ${summary.daysLogged} logged ${if (summary.daysLogged == 1) "day" else "days"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (summary.daysLogged > 0) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Text("Daily Average vs Target", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            BigLiveNutrientBar("Calories", avg.calories, targets.caloriesKcal.toDouble(), "kcal", RoyalBlue)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                BigLiveNutrientBar("Protein", avg.proteinG, targets.proteinG, "g", RoyalBlue, Modifier.weight(1f))
                                BigLiveNutrientBar("Magnesium", avg.magnesiumMg, targets.magnesiumMg, "mg", RoyalBlue, Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                BigLiveNutrientBar("Zinc", avg.zincMg, targets.zincMg, "mg", RosePink, Modifier.weight(1f))
                                BigLiveNutrientBar("Iron", avg.ironMg, targets.ironMg, "mg", VividRubyRed, Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                BigLiveNutrientBar("Potassium", avg.potassiumMg, targets.potassiumMg, "mg", SkyBlueAccent, Modifier.weight(1f))
                                BigLiveNutrientBar("Vit C", avg.vitaminCMg, targets.vitaminCMg, "mg", RosePink, Modifier.weight(1f))
                            }
                        }
                    }
                }

                Text("Tap a day to view or log", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                summary.days.reversed().forEach { day ->
                    val isSelected = day.dateIso == selectedDateIso
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (isSelected) RoyalBlue else MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectDate(day.dateIso) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = formatFriendlyDate(day.dateIso),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                                )
                                Text(
                                    text = if (day.mealCount == 0) "No foods logged" else "${day.mealCount} items • ${day.nutrients.proteinG.roundToInt()}g protein",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "${day.nutrients.calories.roundToInt()} kcal",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (day.mealCount > 0) RoyalBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun BigLiveNutrientBar(
    name: String,
    current: Double,
    target: Double,
    unit: String,
    color: Color,
    modifier: Modifier = Modifier,
    isMaxLimit: Boolean = false
) {
    val rawProgress = if (target > 0) (current / target).toFloat().coerceIn(0f, 1f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 280),
        label = "bar_$name"
    )
    val overLimit = isMaxLimit && current > target && target > 0
    val barColor = if (overLimit) VividRubyRed else color
    val currentText = if (target >= 100) "${current.roundToInt()}" else "${current.round1()}"
    val targetText = if (target >= 100) "${target.roundToInt()}" else "${target.round1()}"

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = name,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$currentText/$targetText$unit",
                fontSize = 11.sp,
                color = barColor,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
        }
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(RoundedCornerShape(50)),
            color = barColor,
            trackColor = barColor.copy(alpha = 0.16f)
        )
    }
}

@Composable
private fun HomePanePill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) RoyalBlue else Color.Transparent,
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(vertical = 7.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun QuickMeasureChip(
    label: String,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = accent.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.30f)),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
        )
    }
}

private fun formatFriendlyDate(dateIso: String): String {
    val parsed = runCatching { LocalDate.parse(dateIso) }.getOrNull() ?: return dateIso
    val today = LocalDate.now()
    return when (parsed) {
        today -> "Today"
        today.minusDays(1) -> "Yesterday"
        else -> parsed.format(DateTimeFormatter.ofPattern("EEE, MMM d"))
    }
}

private fun Double.round1(): Double = (this * 10.0).roundToInt() / 10.0
