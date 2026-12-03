# NutriCore

**NutriCore** is a **100% offline native Android nutrition app** built with Kotlin, Jetpack Compose, Material 3, Room, and DataStore. Every calculation, food database, photo asset, nutrition guide, and daily reminder runs completely locally on-device with **zero network permissions**.

## Key Features

- **Home (Live 12-Nutrient Tracking):**
  - Always-visible animated progress bars for Calories, Protein, Magnesium, Zinc, Iron, Potassium, Vitamin C, Fiber, Calcium, Vitamin B12, Vitamin D, Carbs, and Saturated Fat.
  - Instant 1-tap `- / +` food logging, Quick Portion Picker (`½×`, `1×`, `1.5×`, `2×`, or custom grams), Cooking Oil & Sugar quick measures, and an offline Custom Food Creator.
  - `< Today >` date switcher + 7-Day Average & History summary.
- **Gap Finder:**
  - Real-time nutrient deficit & limit analysis strictly respecting Dietary Mode (`Pure Veg`, `Eggetarian`, `Seafood`, `Non-Veg`) and Health Goals, with 1-tap whole-food fixes.
- **Learn (47 Offline Pro Nutrition Guides):**
  - **Basics (10):** Calories & energy balance, balanced plate method, macros vs. micros, glycemic index, protein timing, fat quality, cooking retention, food synergy, hydration/gut, and label reading.
  - **Nutrients (18):** Essential macro & micronutrient deep dives with live daily intake progress bars and absorption tips.
  - **Health Goals (12):** Evidence-based food playbooks for Gut Health, Glowing Skin, Strong Hair, Healthy Weight Gain, Cancer Prevention Support, Diabetes, Fatigue, Chronic Inflammation, Heart & Cholesterol, Brain Focus, Immunity, and Deep Sleep.
  - **Pro Science (7):** Fasting Science & Autophagy, Chronic Inflammation, Bioavailability & Anti-Nutrients, Circadian Nutrition, Muscle Protein Synthesis & Leucine, Metabolic Flexibility, and Thyroid/Hormone Cofactors.
- **Superfoods (82 Whole Foods):**
  - Ranked by nutrient density with verified studio WebP food photos, per-serving nutrition grids, daily-goal impact badges, health benefits, best timing, and smart pairings.
- **Profile, Privacy & Offline Motivation:**
  - Personalized BMR/TDEE & micronutrient RDAs, live BMI indicator, Light/Dark/System themes, offline JSON Backup & Restore, and local-only daily healthy-eating motivation notifications.

## Tech Stack

- **Language:** Kotlin 2.x
- **UI:** Jetpack Compose + Material 3 + Coil (local asset loading)
- **Persistence:** Room (SQLite) + Jetpack DataStore Preferences
- **Offline Guarantee:** `android.permission.INTERNET` and `android.permission.ACCESS_NETWORK_STATE` are explicitly stripped via `tools:node="remove"` in `AndroidManifest.xml`.

## Build Instructions

```bash
./gradlew testDebugUnitTest assembleRelease
```

The release APK is generated at `app/build/outputs/apk/release/app-release.apk`.
