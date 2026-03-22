# Shikko Detector — Android Studio Project

**膝行 · AI-powered Aikido Knee Walking Trainer**

A real-time pose detection app that analyzes Shikko (samurai knee walking) technique using ML Kit,
logs every session to SQLite via Room, and presents a clean white/black/indigo UI.

---

## Features

| Feature | Details |
|---|---|
| **Real-time Pose Detection** | ML Kit Accurate Pose Detector via CameraX |
| **Shikko Analysis** | 4 criteria: kneeling position, upright posture, weight distribution, knee-lead step |
| **Skeleton Overlay** | Green (correct) / Red (incorrect) bones drawn over live preview |
| **Score HUD** | Live 0–100% score, progress bar, per-criteria indicators |
| **Rep Counter** | Debounced correct/incorrect rep detection with 1.5 s cooldown |
| **SQLite via Room** | `shikko_sessions` + `shikko_events` tables with full CRUD |
| **History Screen** | All-time stats strip + scrollable session list with delete |
| **Theme** | Dark background (#0D0D1A), Indigo (#3F51B5 family), White text |

---

## Project Structure

```
app/src/main/java/com/shikko/detector/
├── data/
│   ├── ShikkoSession.kt      ← Room entities + EventType enum
│   ├── ShikkoDao.kt          ← All DB queries
│   ├── ShikkoDatabase.kt     ← Room database singleton
│   └── ShikkoRepository.kt  ← Data access layer + AppStats
├── ml/
│   └── ShikkoAnalyzer.kt    ← Pose landmark → Shikko scoring logic
└── ui/
    ├── MainActivity.kt       ← Dashboard with stats
    ├── DetectionActivity.kt  ← Camera + live analysis
    ├── HistoryActivity.kt    ← Session log with RecyclerView
    ├── PoseOverlayView.kt    ← Custom Canvas skeleton renderer
    ├── DetectionViewModel.kt ← Session state + rep counting
    ├── HistoryViewModel.kt   ← History + stats
    └── ShikkoViewModelFactory.kt
```

---

## How to Build

### Requirements
- Android Studio Hedgehog (2023.1) or newer
- Android SDK 34
- Kotlin 1.9+
- Physical device or emulator with camera (physical device strongly recommended for pose accuracy)

### Steps

1. **Open project** — File > Open > select the `ShikkoDetector/` folder
2. **Sync Gradle** — Android Studio will prompt; click "Sync Now"
3. **Add MPAndroidChart** — in `settings.gradle`, add the JitPack repo:
   ```groovy
   dependencyResolutionManagement {
       repositories {
           google()
           mavenCentral()
           maven { url 'https://jitpack.io' }   // ← add this
       }
   }
   ```
4. **Generate launcher icon** — Right-click `res/` > New > Image Asset
   - Background: `#303F9F`  Foreground: text `膝` or custom SVG
5. **Run** on a physical device for best pose detection performance

### Permissions
The app requests `CAMERA` permission at runtime on first launch.

---

## Shikko Detection Logic (`ShikkoAnalyzer.kt`)

| Check | Weight | Method |
|---|---|---|
| Kneeling position | 30% | Hip Y ≥ 75% of knee Y (image coords) |
| Upright posture | 30% | Shoulder–hip horizontal offset < 30% of shoulder width |
| Weight on toes | 20% | Ankle–knee X alignment ratio < 0.5 |
| Knee-lead step | 20% | One knee raised + asymmetry detected |

**Correct threshold:** composite score ≥ 65%

---

## Database Schema

### `shikko_sessions`
| Column | Type | Notes |
|---|---|---|
| id | INTEGER PK | Auto-generated |
| timestamp | INTEGER | Unix ms |
| durationSeconds | INTEGER | Session length |
| correctReps | INTEGER | Debounced correct steps |
| incorrectReps | INTEGER | Debounced incorrect steps |
| averageScore | REAL | 0.0–1.0 |

### `shikko_events`
| Column | Type | Notes |
|---|---|---|
| id | INTEGER PK | |
| sessionId | INTEGER FK | References sessions |
| timestamp | INTEGER | Unix ms |
| eventType | TEXT | EventType enum name |
| score | REAL | Frame score at event time |
| feedback | TEXT | Human-readable feedback |

---

## Customisation Tips

- **Detection sensitivity** — adjust `CORRECT_THRESHOLD` in `ShikkoAnalyzer.kt` (default 0.65)
- **Rep cooldown** — change `1500L` in `DetectionViewModel.kt` (ms between rep counts)
- **Colours** — edit `res/values/colors.xml`; all indigo shades are named `indigo_XXX`
- **Camera** — switch to `DEFAULT_BACK_CAMERA` in `DetectionActivity.kt` if needed
- **Accuracy model** — swap `AccuratePoseDetectorOptions` for `PoseDetectorOptions` for faster (less accurate) detection on low-end devices
