package com.nutricore.app.domain.model

enum class Sex(val label: String) {
    FEMALE("Female"),
    MALE("Male")
}

enum class ActivityLevel(val label: String, val multiplier: Double, val subtitle: String) {
    SEDENTARY("Sedentary", 1.2, "Desk job, minimal exercise"),
    LIGHTLY_ACTIVE("Lightly Active", 1.375, "Light walks 1–3 days/week"),
    MODERATELY_ACTIVE("Moderately Active", 1.55, "Exercise 3–5 days/week"),
    VERY_ACTIVE("Very Active", 1.725, "Hard training 6–7 days/week")
}

enum class HealthGoal(
    val label: String,
    val shortLabel: String,
    val description: String,
    val keyFocus: String
) {
    DAILY_BALANCED(
        label = "Daily Balanced Nutrition",
        shortLabel = "Balanced",
        description = "Close daily nutrient gaps in Magnesium, Zinc, Protein, Iron, Vitamin B12, Vitamin D, Calcium & Fiber.",
        keyFocus = "Balanced Macros & Micros"
    ),
    DIABETES_CONTROL(
        label = "Diabetes & Blood Sugar Control",
        shortLabel = "Diabetes",
        description = "Prioritize Low-GI whole foods, vegetables, high fiber & steady post-meal blood glucose.",
        keyFocus = "Low-GI & Carb-Fiber Ratio"
    ),
    WEIGHT_LOSS(
        label = "Weight Loss & Portion Control",
        shortLabel = "Weight Loss",
        description = "Sustainable calorie deficit with smart carb portion balance, high protein & lasting fullness.",
        keyFocus = "Calorie Deficit & Portion Balance"
    ),
    MUSCLE_GAIN(
        label = "Muscle Gain & High-Protein Eating",
        shortLabel = "Muscle Gain",
        description = "Elevated protein (1.6–2.0g/kg) using lean meats, seafood, eggs, dairy, lentils, nuts & seeds.",
        keyFocus = "1.6–2.0g/kg Protein Target"
    ),
    HIGH_CHOLESTEROL(
        label = "Heart & Cholesterol Management",
        shortLabel = "Cholesterol",
        description = "Cap saturated fat, prioritize Omega-3 & unsaturated fats, and boost soluble fiber.",
        keyFocus = "Heart-Healthy Fats & Soluble Fiber"
    )
}

enum class DietaryMode(val label: String, val subtitle: String) {
    PURE_VEG("Pure Veg", "Plant-based & dairy — no eggs, fish, or meat"),
    EGGETARIAN("Eggetarian", "Vegetarian plus eggs"),
    SEAFOOD("Seafood (Pescatarian)", "Vegetarian, eggs & fish/seafood — no poultry/meat"),
    NON_VEG("Non-Veg", "All whole foods including poultry, meats, seafood, eggs & plants");

    /**
     * Strict global dietary compatibility check.
     * Every food, superfood, and gap recommendation obeys this rule.
     */
    fun allows(itemDiet: DietaryMode): Boolean = when (this) {
        PURE_VEG -> itemDiet == PURE_VEG
        EGGETARIAN -> itemDiet == PURE_VEG || itemDiet == EGGETARIAN
        SEAFOOD -> itemDiet == PURE_VEG || itemDiet == EGGETARIAN || itemDiet == SEAFOOD
        NON_VEG -> true
    }
}

enum class RegionPreference(val label: String, val shortLabel: String, val subtitle: String) {
    INDIAN_TAMIL("Indian Tamil (Tamil Nadu)", "Tamil Nadu", "Idli, Dosai, Sambar, Mappillai Samba, Millet Pongal"),
    SRILANKAN_TAMIL("Sri Lankan Tamil (Jaffna / Island)", "Sri Lankan", "Idiyappam, Kurakkan Pittu, Paruppu, Sothi, Jaffna Curries"),
    DIASPORA("Global / International", "Global", "Everyday whole foods & global favorites (Spinach, Sardines, Eggs, Greek Yogurt)")
}

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

data class UserProfile(
    val name: String = "Friend",
    val age: Int = 32,
    val sex: Sex = Sex.FEMALE,
    val heightCm: Float = 165f,
    val weightKg: Float = 66f,
    val activityLevel: ActivityLevel = ActivityLevel.LIGHTLY_ACTIVE,
    val primaryGoal: HealthGoal = HealthGoal.DAILY_BALANCED,
    val selectedGoals: Set<HealthGoal> = setOf(HealthGoal.DAILY_BALANCED),
    val dietaryMode: DietaryMode = DietaryMode.PURE_VEG,
    val regionPreference: RegionPreference = RegionPreference.INDIAN_TAMIL,
    val onboardingCompleted: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val abroadSubstitutionsEnabled: Boolean = false
) {
    val activeGoals: Set<HealthGoal>
        get() = selectedGoals + primaryGoal

    fun hasGoal(goal: HealthGoal): Boolean = goal in activeGoals
}
