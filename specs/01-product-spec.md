# Product Specification (MVP)

## 1. Overview

A personal Mandarin vocabulary app for Android where every word features pronunciation audio recorded by a familiar voice (the learner's wife). The app focuses on **Traditional Chinese (繁體中文)** and **Taiwanese Mandarin / Taiwanese** usage. The MVP uses **Direction A: Ink and Paper**—a warm, tactile flashcard aesthetic with cream backgrounds, ink typography, and vermilion accents.

## 2. User Persona & Core Goal

- **Learner:** Beginner learning Traditional Mandarin and Taiwanese vocabulary daily on Android.
- **Voice Contributor:** User's wife, whose recorded voice is the centerpiece of the app (referenced via a configurable display name placeholder, e.g., `[NAME]`, in strings).

## 3. Functional Requirements & Acceptance Criteria

### FR-1: Bundled Starter Vocabulary & First-Launch Seeding
- **Description:** The app ships with a starter set of 10–20 common Traditional Mandarin / Taiwanese words in `words.json` alongside matching `.m4a` audio clips (placeholder/TTS clips during development until real recordings are dropped in).
- **Acceptance Criteria:**
  - `AC-1.1`: On first launch, the local database is seeded from `words.json` without requiring network access.
  - `AC-1.2`: Subsequent launches preserve user progress (`isLearned`) and do not overwrite existing learned states, while keeping word text/pronunciation metadata in sync with `words.json`.
  - `AC-1.3`: All vocabulary entries use **Traditional Chinese characters (繁體中文)** and **Taiwanese Mandarin** pronunciation/tones (no Simplified Chinese characters).

### FR-2: Word List Screen
- **Description:** Home screen displaying all available words with their hanzi, pinyin, English meaning, and a clear learned / not-learned marker.
- **Acceptance Criteria:**
  - `AC-2.1`: All seeded words appear in a scrollable list.
  - `AC-2.2`: Each row clearly distinguishes learned vs. not-learned state (e.g., vermilion check/seal vs. subtle outline).
  - `AC-2.3`: Tapping any word navigates to the Word Detail screen for that word.
  - `AC-2.4`: Screen header shows overall progress (e.g., `X / N learned`).
  - `AC-2.5`: Word rows show an accessible speaker button when a recording is bundled, including in Word of the Day history. Tapping it plays the word at normal speed on the current screen. Tapping a speaker button restarts the selected recording or replaces the current recording.

### FR-3: Word Detail Screen (Ink & Paper)
- **Description:** Focused single-word card presenting hanzi, tone-marked & tone-colored pinyin, English meaning, audio playback controls, and a "Got it" learned toggle.
- **Acceptance Criteria:**
  - `AC-3.1`: Displays large hanzi, pinyin with tone marks and per-syllable tone colors, and English meaning.
  - `AC-3.2`: Tone colors are always paired with standard pinyin tone marks (never color alone).
  - `AC-3.3`: Tapping the primary play button ("Hear [NAME] say it") plays the bundled `.m4a` audio at normal speed (1.0x); tapping again while playing restarts from the beginning.
  - `AC-3.4`: A slow-speed control plays the same audio at reduced speed (e.g., 0.65x) without distorting pitch; tapping again while playing restarts from the beginning.
  - `AC-3.5`: When a recording is missing, the detail card shows "No recording yet" in place of playback controls. A recording that fails to play shows a snackbar error.
  - `AC-3.6`: Tapping "Got it" marks the word as learned (persisted to Room) and updates the UI state; tapping again allows unmarking if needed.

### FR-4: Word of the Day Notification & History
- **Description:** A daily local notification reminds the user to review one word per day and opens directly to that word's detail screen. The Word List links to a history of past picks.
- **Acceptance Criteria:**
  - `AC-4.1`: A daily periodic `WorkManager` job is scheduled (default morning time, e.g., 9:00 AM local).
  - `AC-4.2`: On Android 13+ (API 33+), the app requests `POST_NOTIFICATIONS` permission gracefully and continues functioning if denied.
  - `AC-4.3`: Notification shows the day's word (hanzi + pinyin or prompt) and tapping it opens the app directly to `WordDetail` for that word ID.
  - `AC-4.4`: WOTD selection is deterministic for a given calendar date and prioritizes unlearned words when available.
  - `AC-4.5` — The app saves one pick per local date when the daily job runs, including when notifications are disabled. Later changes to learned status preserve the saved pick.
  - `AC-4.6` — Word of the Day history shows the latest 30 saved picks, newest first, with their dates. Today's pick appears as soon as it is saved and counts toward the cap. Tapping a pick opens its word detail. History starts collecting after the feature is installed and explains an empty list.
