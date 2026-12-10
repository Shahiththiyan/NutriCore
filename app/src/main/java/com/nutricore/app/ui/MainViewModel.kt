package com.nutricore.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nutricore.app.data.repository.NutriCoreRepository
import com.nutricore.app.domain.engine.NutrientGapEngine
import com.nutricore.app.domain.engine.NutritionTargetCalculator
import com.nutricore.app.domain.model.DayHistorySummary
import com.nutricore.app.domain.model.FoodItem
import com.nutricore.app.domain.model.GapRecommendation
import com.nutricore.app.domain.model.GlycemicIndex
import com.nutricore.app.domain.model.MealLogEntry
import com.nutricore.app.domain.model.MealSlot
import com.nutricore.app.domain.model.NutrientGap
import com.nutricore.app.domain.model.NutrientSnapshot
import com.nutricore.app.domain.model.NutritionTargets
import com.nutricore.app.domain.model.Superfood
import com.nutricore.app.domain.model.ThemeMode
import com.nutricore.app.domain.model.UserProfile
import com.nutricore.app.domain.model.WeeklyAverageSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class NutriCoreUiState(
    val isReady: Boolean = false,
    val selectedDateIso: String = LocalDate.now().toString(),
    val isToday: Boolean = true,
    val profile: UserProfile = UserProfile(),
    val targets: NutritionTargets = NutritionTargetCalculator.calculate(UserProfile()),
    val todayLogs: List<MealLogEntry> = emptyList(),
    val weeklySummary: WeeklyAverageSummary = WeeklyAverageSummary(0, NutrientSnapshot(), 0.0, emptyList()),
    val allowedFoods: List<FoodItem> = emptyList(),
    val allowedSuperfoods: List<Superfood> = emptyList(),
    val nutrientGaps: List<NutrientGap> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(private val repo: NutriCoreRepository) : ViewModel() {

    private val _selectedDate = MutableStateFlow(LocalDate.now())

    private val _toastMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessages = _toastMessages.asSharedFlow()

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
        }
    }

    private data class DayStateBundle(
        val selectedDate: LocalDate,
        val logs: List<MealLogEntry>,
        val weeklySummary: WeeklyAverageSummary
    )

    private val selectedLogsFlow = _selectedDate.flatMapLatest { date ->
        repo.observeMealLogs(date.toString())
    }

    private val weeklySummaryFlow = run {
        val today = LocalDate.now()
        val start = today.minusDays(6)
        repo.observeMealLogsBetween(start.toString(), today.toString()).map { logs ->
            val logsByDay = logs.groupBy { it.dateIso }
            val days = (0L..6L).map { offset ->
                val dateStr = start.plusDays(offset).toString()
                val dayLogs = logsByDay[dateStr].orEmpty()
                val total = dayLogs.fold(NutrientSnapshot()) { acc, e -> acc + e.nutrients }
                DayHistorySummary(
                    dateIso = dateStr,
                    nutrients = total,
                    mealCount = dayLogs.size,
                    waterGlasses = 0
                )
            }
            val loggedDays = days.filter { it.mealCount > 0 }
            val avgNutrients = if (loggedDays.isNotEmpty()) {
                loggedDays.fold(NutrientSnapshot()) { acc, d -> acc + d.nutrients }
                    .divideBy(loggedDays.size.toDouble())
            } else {
                NutrientSnapshot()
            }
            WeeklyAverageSummary(
                daysLogged = loggedDays.size,
                dailyAverage = avgNutrients,
                avgWaterGlasses = 0.0,
                days = days
            )
        }
    }

    private val dayBundleFlow = combine(
        _selectedDate,
        selectedLogsFlow,
        weeklySummaryFlow
    ) { date, logs, weekly ->
        DayStateBundle(date, logs, weekly)
    }

    private val catalogFlow = combine(
        repo.allFoodsFlow,
        repo.allSuperfoodsFlow
    ) { foods, superfoods ->
        foods to superfoods
    }

    val uiState: StateFlow<NutriCoreUiState> = combine(
        repo.profileFlow,
        dayBundleFlow,
        catalogFlow
    ) { profile, dayBundle, (foods, superfoods) ->
        val targets = NutritionTargetCalculator.calculate(profile)
        // Strict global Dietary Mode filtering (custom foods are always shown to the user who created them)
        val allowedFoods = foods.filter { it.isCustom || profile.dietaryMode.allows(it.dietType) }
        val allowedSuperfoods = superfoods.filter { profile.dietaryMode.allows(it.dietType) }

        val logs = dayBundle.logs
        val intake = logs.fold(NutrientSnapshot()) { acc, entry -> acc + entry.nutrients }
        val highGiCount = logs.count { it.glycemicIndex == GlycemicIndex.HIGH }
        val gaps = if (foods.isNotEmpty() && logs.isNotEmpty()) {
            NutrientGapEngine.analyze(
                profile = profile,
                targets = targets,
                intake = intake,
                allFoods = foods,
                allSuperfoods = superfoods,
                highGiLoggedCount = highGiCount
            )
        } else emptyList()

        val today = LocalDate.now()
        NutriCoreUiState(
            isReady = true,
            selectedDateIso = dayBundle.selectedDate.toString(),
            isToday = dayBundle.selectedDate == today,
            profile = profile,
            targets = targets,
            todayLogs = logs,
            weeklySummary = dayBundle.weeklySummary,
            allowedFoods = allowedFoods,
            allowedSuperfoods = allowedSuperfoods,
            nutrientGaps = gaps
        )
    }
        .flowOn(Dispatchers.Default)
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = NutriCoreUiState()
        )

    fun previousDay() {
        val current = _selectedDate.value
        val earliest = LocalDate.now().minusDays(30)
        if (current.isAfter(earliest)) {
            _selectedDate.value = current.minusDays(1)
        }
    }

    fun nextDay() {
        val current = _selectedDate.value
        val today = LocalDate.now()
        if (current.isBefore(today)) {
            _selectedDate.value = current.plusDays(1)
        }
    }

    fun jumpToToday() {
        _selectedDate.value = LocalDate.now()
    }

    fun selectDate(dateIso: String) {
        val parsed = runCatching { LocalDate.parse(dateIso) }.getOrNull() ?: return
        val today = LocalDate.now()
        if (!parsed.isAfter(today)) {
            _selectedDate.value = parsed
        }
    }

    fun completeOnboarding(profile: UserProfile) {
        viewModelScope.launch {
            repo.saveProfile(profile.copy(onboardingCompleted = true))
            _toastMessages.tryEmit("Welcome ${profile.name}! Your personalized nutrition targets are ready.")
        }
    }

    fun updateProfile(profile: UserProfile) {
        viewModelScope.launch {
            repo.saveProfile(profile)
            _toastMessages.tryEmit("Profile saved & daily targets updated offline!")
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repo.setThemeMode(mode)
        }
    }

    fun logFood(food: FoodItem, slot: MealSlot, multiplier: Double, customServingLabel: String?) {
        viewModelScope.launch {
            val targetDate = _selectedDate.value.toString()
            repo.logFood(food, slot, multiplier, customServingLabel, targetDate)
            val dateHint = if (targetDate == LocalDate.now().toString()) slot.label else targetDate
            _toastMessages.tryEmit("Logged ${NutrientGapEngine.cleanSingleIngredientTitle(food)} ($dateHint)")
        }
    }

    fun deleteMealLog(id: Long) {
        viewModelScope.launch {
            repo.deleteMealLog(id)
        }
    }

    fun createCustomFood(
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
    ) {
        viewModelScope.launch {
            val created = repo.createCustomFood(
                name = name,
                category = category,
                servingLabel = servingLabel,
                servingGrams = servingGrams,
                calories = calories,
                proteinG = proteinG,
                carbsG = carbsG,
                fiberG = fiberG,
                fatG = fatG,
                saturatedFatG = saturatedFatG,
                ironMg = ironMg,
                calciumMg = calciumMg,
                magnesiumMg = magnesiumMg,
                zincMg = zincMg,
                potassiumMg = potassiumMg,
                vitaminCMg = vitaminCMg,
                dietType = uiState.value.profile.dietaryMode
            )
            if (logImmediately) {
                repo.logFood(created, slot, 1.0, created.servingLabel, _selectedDate.value.toString())
                _toastMessages.tryEmit("Saved & logged ${created.name}!")
            } else {
                _toastMessages.tryEmit("Saved custom food: ${created.name}")
            }
        }
    }

    fun deleteCustomFood(id: String) {
        viewModelScope.launch {
            repo.deleteCustomFood(id)
            _toastMessages.tryEmit("Removed custom food")
        }
    }

    suspend fun exportBackupJson(): String = repo.exportBackupJson()

    fun importBackupJson(rawJson: String) {
        viewModelScope.launch {
            val result = repo.importBackupJson(rawJson)
            result.fold(
                onSuccess = { msg -> _toastMessages.tryEmit(msg) },
                onFailure = { _toastMessages.tryEmit("Could not read backup file — please choose a valid NutriCore backup JSON.") }
            )
        }
    }

    fun emitToast(message: String) {
        _toastMessages.tryEmit(message)
    }

    fun logGapRecommendation(rec: GapRecommendation) {
        viewModelScope.launch {
            val slot = if (rec.isSuperfood) MealSlot.SNACK else MealSlot.LUNCH
            repo.logFoodById(rec.foodId, slot, 1.0, _selectedDate.value.toString())
            _toastMessages.tryEmit("Logged ${rec.title}!")
        }
    }

    fun logSuperfood(sf: Superfood) {
        viewModelScope.launch {
            repo.logFoodById(sf.foodId, MealSlot.SNACK, 1.0, _selectedDate.value.toString())
            _toastMessages.tryEmit("Boosted with ${sf.name}!")
        }
    }

    class Factory(private val repo: NutriCoreRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = MainViewModel(repo) as T
    }
}
