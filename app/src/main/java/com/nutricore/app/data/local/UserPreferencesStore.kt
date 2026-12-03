package com.nutricore.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.nutricore.app.domain.model.ActivityLevel
import com.nutricore.app.domain.model.DietaryMode
import com.nutricore.app.domain.model.HealthGoal
import com.nutricore.app.domain.model.RegionPreference
import com.nutricore.app.domain.model.Sex
import com.nutricore.app.domain.model.ThemeMode
import com.nutricore.app.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userPrefsDataStore: DataStore<Preferences> by preferencesDataStore(name = "nutricore_prefs")

class UserPreferencesStore(private val context: Context) {

    private object Keys {
        val NAME = stringPreferencesKey("name")
        val AGE = intPreferencesKey("age")
        val SEX = stringPreferencesKey("sex")
        val HEIGHT_CM = floatPreferencesKey("height_cm")
        val WEIGHT_KG = floatPreferencesKey("weight_kg")
        val ACTIVITY_LEVEL = stringPreferencesKey("activity_level")
        val PRIMARY_GOAL = stringPreferencesKey("primary_goal")
        val SELECTED_GOALS = stringSetPreferencesKey("selected_goals")
        val DIETARY_MODE = stringPreferencesKey("dietary_mode")
        val REGION_PREFERENCE = stringPreferencesKey("region_preference")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ABROAD_SUBSTITUTIONS = booleanPreferencesKey("abroad_substitutions")
        val SEED_VERSION = intPreferencesKey("seed_version")
    }

    val profileFlow: Flow<UserProfile> = context.userPrefsDataStore.data.map { prefs ->
        val primary = prefs[Keys.PRIMARY_GOAL]?.let { runCatching { HealthGoal.valueOf(it) }.getOrNull() }
            ?: HealthGoal.DAILY_BALANCED
        val selected = prefs[Keys.SELECTED_GOALS]
            ?.mapNotNull { runCatching { HealthGoal.valueOf(it) }.getOrNull() }
            ?.toSet()
            ?.ifEmpty { setOf(primary) }
            ?: setOf(primary)
        val region = prefs[Keys.REGION_PREFERENCE]?.let { runCatching { RegionPreference.valueOf(it) }.getOrNull() }
            ?: RegionPreference.INDIAN_TAMIL

        UserProfile(
            name = prefs[Keys.NAME] ?: "Friend",
            age = prefs[Keys.AGE] ?: 32,
            sex = prefs[Keys.SEX]?.let { runCatching { Sex.valueOf(it) }.getOrNull() } ?: Sex.FEMALE,
            heightCm = prefs[Keys.HEIGHT_CM] ?: 165f,
            weightKg = prefs[Keys.WEIGHT_KG] ?: 66f,
            activityLevel = prefs[Keys.ACTIVITY_LEVEL]?.let { runCatching { ActivityLevel.valueOf(it) }.getOrNull() }
                ?: ActivityLevel.LIGHTLY_ACTIVE,
            primaryGoal = primary,
            selectedGoals = selected + primary,
            dietaryMode = prefs[Keys.DIETARY_MODE]?.let { runCatching { DietaryMode.valueOf(it) }.getOrNull() }
                ?: DietaryMode.PURE_VEG,
            regionPreference = region,
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            themeMode = prefs[Keys.THEME_MODE]?.let { stored ->
                val parsed = runCatching { ThemeMode.valueOf(stored) }.getOrNull()
                if (parsed == ThemeMode.DARK) ThemeMode.DARK else ThemeMode.LIGHT
            } ?: ThemeMode.LIGHT,
            abroadSubstitutionsEnabled = prefs[Keys.ABROAD_SUBSTITUTIONS]
                ?: (region == RegionPreference.DIASPORA)
        )
    }

    suspend fun saveProfile(profile: UserProfile) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.NAME] = profile.name.ifBlank { "Friend" }
            prefs[Keys.AGE] = profile.age
            prefs[Keys.SEX] = profile.sex.name
            prefs[Keys.HEIGHT_CM] = profile.heightCm
            prefs[Keys.WEIGHT_KG] = profile.weightKg
            prefs[Keys.ACTIVITY_LEVEL] = profile.activityLevel.name
            prefs[Keys.PRIMARY_GOAL] = profile.primaryGoal.name
            prefs[Keys.SELECTED_GOALS] = (profile.selectedGoals + profile.primaryGoal).map { it.name }.toSet()
            prefs[Keys.DIETARY_MODE] = profile.dietaryMode.name
            prefs[Keys.REGION_PREFERENCE] = profile.regionPreference.name
            prefs[Keys.ONBOARDING_COMPLETED] = profile.onboardingCompleted
            prefs[Keys.THEME_MODE] = profile.themeMode.name
            prefs[Keys.ABROAD_SUBSTITUTIONS] = profile.abroadSubstitutionsEnabled
        }
    }

    suspend fun setAbroadSubstitutions(enabled: Boolean) {
        context.userPrefsDataStore.edit { it[Keys.ABROAD_SUBSTITUTIONS] = enabled }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.userPrefsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun getSeedVersion(): Int {
        var ver = 0
        context.userPrefsDataStore.edit { prefs ->
            ver = prefs[Keys.SEED_VERSION] ?: 0
        }
        return ver
    }

    suspend fun setSeedVersion(version: Int) {
        context.userPrefsDataStore.edit { it[Keys.SEED_VERSION] = version }
    }
}
