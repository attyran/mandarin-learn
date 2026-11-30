# Technical Specification (MVP)

## 1. Repository Layout & Multi-Platform Readiness

To support Android first and iOS later without duplicating content or specs:

```text
mandarin-learn/
├── specs/          # Platform-agnostic product & technical specs
├── design/         # Shared brand & icon assets (app-icon.png)
├── content/        # Single source of truth for vocabulary & audio
│   ├── words.json
│   └── audio/      # Mono AAC .m4a clips (native on Android & iOS)
├── android/        # Android app (MVP)
└── ios/            # Future iOS app (Post-MVP)
```

- **Shared Content:** `android/` copies `content/words.json` and `content/audio/` into its APK assets at build time; future `ios/` will bundle the same `content/` directory directly.
- **UI Separation:** Android uses Material 3 Expressive + Ink & Paper; future iOS will use SwiftUI (Liquid Glass on iOS 26+) + the same Ink & Paper palette and tone tokens.

## 2. Platform & Stack (Android MVP)

- **Target Platform:** Android (Min SDK 26 / Android 8.0, Target SDK 35)
- **Application ID / Package:** `com.mandarinlearn.app`
- **Language:** Kotlin
- **Presentation Architecture:** MVI with per-feature `Contract` objects (`sealed interface UiState` + `sealed interface Intent` — see [`specs/04-android-spec.md`](04-android-spec.md))
- **UI:** Jetpack Compose + Material 3 (Expressive tokens layered with custom Ink & Paper theme)
- **Navigation:** Navigation Compose with deep-link support (`mandarinlearn://word/{wordId}`)
- **Persistence:** Room (SQLite) + `kotlinx.serialization` for `words.json` seeding
- **Audio Playback:** Android `MediaPlayer` (or Media3 `ExoPlayer`) using `PlaybackParams.setSpeed(...)` for 1.0x and 0.65x playback
- **Background Scheduling:** `WorkManager` (`PeriodicWorkRequest`) for daily Word of the Day notifications

## 3. Data Model & Seeding

### `content/words.json` Contract
```json
[
  {
    "id": "xie-xie",
    "hanzi": "謝謝",
    "pinyin": "xiè xie",
    "tones": [4, 5],
    "english": "thank you",
    "audio": "xie-xie.m4a"
  }
]
```
- `id`: Stable kebab-case ASCII identifier (never the hanzi character).
- `hanzi`: **Traditional Chinese characters (繁體中文)** only; Simplified Chinese is prohibited (`AC-1.3`).
- `pinyin` & `tones`: Reflect **Taiwanese Mandarin** pronunciation; `tones` is an array of integer tone numbers per syllable (`1`, `2`, `3`, `4`, `5` for neutral) so UI can color each syllable accurately alongside the tone marks in `pinyin`.
- `audio`: Filename under `assets/audio/`.

### Room Entity (`WordEntity`)
| Column | Type | Notes |
|---|---|---|
| `id` | `String` (PK) | Matches `words.json` `id` |
| `hanzi` | `String` | |
| `pinyin` | `String` | Tone-marked pinyin |
| `tonesCsv` | `String` | Comma-separated tones, e.g. `"3,3"` |
| `english` | `String` | |
| `audioFile` | `String` | Filename in `assets/audio/` |
| `isLearned` | `Boolean` | Default `false` |
| `learnedAt` | `Long?` | Epoch millis when marked learned |
| `sortOrder` | `Int` | Preserves starter list order |

### Seeding Strategy
- On app startup (or `WordRepository` initialization), check if `word_table` is empty (or compare missing IDs from `words.json` to allow additive updates without clobbering `isLearned`).

## 4. Audio Pipeline

- **Production Format:** M4A (AAC), mono, 64 kbps, trimmed silence, normalized loudness.
- **Conversion Command:**
  ```bash
  ffmpeg -i input.wav -c:a aac -b:a 64k -ac 1 content/audio/<id>.m4a
  ```
- **Recording Availability:** Android uses the packaged audio asset to determine whether to show the speaker button in word rows and playback controls on the detail card. Each list screen shares a player across its rows. A missing clip shows an inline status on the detail card, and playback failures surface a snackbar (`AC-2.5`, `AC-3.5`).

## 5. Visual Design System (Ink & Paper)

- **Surface / Background:** Warm cream (`#FAF6F0`) with light-appearance system bars (`isAppearanceLightStatusBars = true` so the Android status bar clock and icons render in dark text/icons rather than white)
- **Card / Elevated Surface:** Soft paper (`#FFFDF9`) with subtle warm border (`#E8DFD3`)
- **Primary Ink:** Deep charcoal ink (`#1F1C18`)
- **Secondary Ink:** Muted ink (`#6B635B`)
- **Accent (Vermilion Seal):** `#C83E2B`
- **Tone Colors (paired with tone marks):**
  - Tone 1: `#C83E2B` (Red)
  - Tone 2: `#D97706` (Orange)
  - Tone 3: `#15803D` (Green)
  - Tone 4: `#1D4ED8` (Blue)
  - Neutral (5): `#6B7280` (Gray)
- **Typography & Spacing Defaults:**
  - Hanzi (Detail): `64.sp`, Bold; Hanzi (List): `24.sp`, SemiBold
  - Pinyin (Detail): `24.sp`, Medium; Pinyin (List): `15.sp`, Medium
  - English (Detail): `18.sp`, Regular; English (List): `14.sp`, Regular
  - Standard card padding: `24.dp`, screen horizontal padding: `20.dp`
- **String Configuration:** Store contributor display name in `res/values/strings.xml` as `voice_name` (default `"her"`, e.g. `"Hear %1$s say it"`).

## 6. Word of the Day (WOTD) Architecture

- `WotdScheduler`: Enqueues a unique periodic `WorkManager` task (`ExistingPeriodicWorkPolicy.KEEP`) targeting ~9:00 AM local time.
- `WotdWorker`:
  1. Seeds the vocabulary and asks `WordRepository` for the pick for `LocalDate.now()`.
  2. The repository reuses a saved pick or selects and records one in a Room transaction. It prefers unlearned words and falls back to the full list if all words are learned.
  3. Posts a notification on channel `wotd_channel` with a `PendingIntent` carrying `wordId` to open `WordDetailScreen`.
- Room version 2 adds `wotd_history`, keyed by epoch day with a reference to the word ID. The migration preserves existing vocabulary and learned progress. History begins with the first saved pick.
- The repository retains and observes the latest 30 picks, including today's once saved. The history screen updates as Room records picks and reuses the existing vocabulary row and word detail screen.

## 7. Verification & Testing Plan

- **Unit Tests (`test/`):**
  - `words.json` parsing & validation (matching `.m4a` asset existence).
  - `WotdSelector` deterministic date-based selection & unlearned priority.
  - Pinyin syllable + tone mapping helper.
- **Instrumented / Compose UI Tests (`androidTest/`):**
  - Room seeding & `isLearned` persistence.
  - Word List -> Word Detail navigation & "Got it" state update.
