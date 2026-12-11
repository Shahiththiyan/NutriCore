<div align="center">
  <img src="docs/hero-banner.jpg" alt="NutriCore — 100% Offline Native Android Nutrition Tracker" width="100%" />

  <br /><br />

  <h1>NutriCore</h1>
  <p>
    <strong>A 100% offline, privacy-first native Android nutrition tracker</strong><br />
    built with Kotlin, Jetpack Compose, Material 3, Room &amp; DataStore — zero cloud accounts, zero ads, zero network permissions.
  </p>

  <p>
    <a href="https://github.com/Shahiththiyan/NutriCore/releases/latest">
      <img src="https://img.shields.io/badge/Download-APK%20v1.0.0-2563EB?style=for-the-badge&logo=android&logoColor=white" alt="Download APK" />
    </a>
    <img src="https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-0EA5E9?style=for-the-badge&logo=android&logoColor=white" alt="Android 8.0+" />
    <img src="https://img.shields.io/badge/Kotlin-2.x-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin 2.x" />
    <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-EC4899?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
    <img src="https://img.shields.io/badge/Offline-100%25%20Local-E11D48?style=for-the-badge&logo=shield&logoColor=white" alt="100% Offline" />
  </p>

  <p>
    <a href="#-highlights">Highlights</a> •
    <a href="#-privacy--offline-guarantee">Offline Guarantee</a> •
    <a href="#-architecture--tech-stack">Tech Stack</a> •
    <a href="#-download--install">Download</a> •
    <a href="#-build-from-source">Build</a>
  </p>
</div>

---

## ✨ Highlights

| Module | What You Get |
| :--- | :--- |
| **🏠 Home — Live 12-Nutrient Tracking** | Always-visible animated progress bars for **Calories, Protein, Magnesium, Zinc, Iron, Potassium, Vitamin C, Fiber, Calcium, Vitamin B12, Vitamin D, Carbs & Saturated Fat**. Instant 1-tap `- / +` logging, Quick Portion Picker (`½×`, `1×`, `1.5×`, `2×`, or custom grams), Cooking Oil & Sugar quick measures, offline Custom Food Creator, `< Today >` date switcher, and 7-Day Average & History. |
| **🎯 Smart Gap Finder** | Real-time nutrient deficit & upper-limit analysis strictly respecting your Dietary Mode (**Pure Veg**, **Eggetarian**, **Seafood**, **Non-Veg**) and active Health Goals, paired with 1-tap whole-food fixes. |
| **🥑 Superfoods (82 Whole Foods)** | Ranked by nutrient density with verified studio WebP food photography, per-serving nutrition grids, daily-goal impact badges, health benefits, optimal timing, and food-synergy pairings. |
| **📚 Learn (47 Offline Pro Guides)** | **Basics (10)**, **Nutrients (18)** with live daily intake progress bars & absorption tips, **Health Goals (12)** evidence-based playbooks (Gut Health, Skin, Hair, Weight Gain, Diabetes, Fatigue, Inflammation, Heart, Brain Focus, Immunity, Deep Sleep, Cancer Prevention Support), and **Pro Science (7)** (Autophagy, Bioavailability, Circadian Nutrition, Leucine/MPS, Metabolic Flexibility, Thyroid Cofactors). |
| **👤 Profile, Themes & Backup** | Personalized BMR/TDEE & micronutrient RDAs, live BMI indicator, instant **Light / Dark / System** theming, offline **JSON Backup & Restore**, and local-only daily motivation reminders. |

---

## 🔒 Privacy & Offline Guarantee

> [!IMPORTANT]
> **Zero Network Access by Construction.** Every food entry, photo asset, calculation, nutrition guide, and daily reminder runs 100% locally on your device. `android.permission.INTERNET` and `android.permission.ACCESS_NETWORK_STATE` are explicitly stripped at manifest-merge time via `tools:node="remove"` in [`AndroidManifest.xml`](app/src/main/AndroidManifest.xml).

---

## 🏗️ Architecture & Tech Stack

```mermaid
flowchart LR
    UI["UI Layer\nJetpack Compose · Material 3 · Coil"] --> Domain["Domain Layer\nBMR/TDEE · RDAs · Gap Finder"]
    Domain --> Data["Data Layer\nRoom SQLite · DataStore · Local JSON & WebP Assets"]
    Domain --> Notif["Local Reminders\nAlarm / Boot Receiver"]
```

| Layer | Technology |
| :--- | :--- |
| **Language** | Kotlin 2.x + Coroutines + Kotlinx Serialization |
| **UI & Design** | Jetpack Compose, Material 3, Adaptive & Material You Monochrome Icons, Coil (local assets) |
| **Persistence** | Room (SQLite) with KSP + Jetpack DataStore Preferences |
| **SDK Targets** | `minSdk 26` (Android 8.0) · `targetSdk 35` · `compileSdk 35` |

<details>
<summary><strong>📁 Project Structure</strong></summary>

```text
NutriCore/
├── app/
│   └── src/main/
│       ├── java/com/nutricore/app/
│       │   ├── data/            # Room DB, DAOs, DataStore & bundled food/guide datasets
│       │   ├── domain/          # BMR/TDEE calculators, nutrient RDA & Gap Finder logic
│       │   ├── notifications/   # Local-only offline daily motivation reminders
│       │   └── ui/              # Jetpack Compose screens, components & Material 3 theme
│       └── res/                 # Adaptive 3D launcher icons, monochrome & notification icons
├── docs/                        # README hero banner & app icon showcase assets
└── releases/                    # Signed release APK builds
```

</details>

---

## 📲 Download & Install

1. Download **`NutriCore-v1.0.0.apk`** from the [**Latest GitHub Release**](https://github.com/Shahiththiyan/NutriCore/releases/latest) (or directly from [`releases/NutriCore-v1.0.0.apk`](releases/NutriCore-v1.0.0.apk)).
2. Open the APK on your Android 8.0+ device and allow installation from your browser/file manager if prompted.
3. Start tracking immediately — no account or internet connection required.

---

## 🛠️ Build from Source

**Prerequisites:** JDK 17+, Android SDK (API 35)

```bash
git clone https://github.com/Shahiththiyan/NutriCore.git
cd NutriCore
./gradlew testDebugUnitTest assembleRelease
```

The generated release APK will be located at:
```text
app/build/outputs/apk/release/app-release.apk
```
