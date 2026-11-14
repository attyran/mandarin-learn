# Project Constitution

## Purpose

Build an Android-first Mandarin learning app centered on pronunciation audio recorded by the user's wife, focused specifically on **Traditional Chinese characters (繁體中文)** and **Taiwanese Mandarin (國語) / Taiwanese usage**, prioritizing a calm, focused flashcard experience ("Ink and Paper") over gamified clutter.

## Language & Script Standard

- **Traditional Chinese Only:** All characters across `content/words.json`, UI, notifications, and tests MUST use Traditional Chinese (繁體字), never Simplified Chinese (简体字).
- **Taiwanese Mandarin & Taiwanese Focus:** Vocabulary choices, phrasing, and pronunciation/tone markings follow Taiwanese Mandarin (臺灣國語) and Taiwanese everyday usage.

## Spec-Driven Development Workflow

1. **Specs are the source of truth.** Every feature, data schema, and UI behavior must be defined in `specs/` before implementation.
2. **Traceability.** Implementation tasks in `specs/03-tasks.md` map directly to Functional Requirements (`FR-*`) and Acceptance Criteria (`AC-*`) in `specs/01-product-spec.md`.
3. **Verify against acceptance criteria.** A task is only complete when its code builds, tests pass, and every linked `AC-*` is verified.
4. **Update specs on change.** If requirements or architecture change during implementation, update the relevant spec first.

## MVP Scope Boundaries

### In Scope (MVP)
- **Word List:** Browse bundled starter words with learned / not-learned status markers.
- **Word Detail (Direction A — Ink & Paper):** Large hanzi, pinyin with tone marks and tone colors, English meaning, primary play button for her recording, slow-speed playback option, and a "Got it" action to mark a word learned.
- **Word of the Day (WOTD):** Daily local notification scheduled via `WorkManager` that deep-links directly to that day's word.
- **Bundled Content:** `words.json` + mono M4A (AAC, ~64 kbps) audio clips bundled in app assets, seeded into Room on first launch.

### Out of Scope (Post-MVP)
- User voice recording and waveform comparison (Direction B)
- Pronunciation / speech scoring
- Spaced repetition (SRS) scheduling
- Streaks, XP, or lesson path maps (Direction C)
- Character writing / stroke order practice
- iOS app (MVP targets Android first; however, repository layout, `words.json`, `.m4a` audio assets, and design tokens must remain platform-agnostic so `ios/` can be added cleanly later)
