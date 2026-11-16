# mandarin-learn

A personal Mandarin learning app centered on pronunciation audio recorded by a familiar voice (my wife's), focused on **Traditional Chinese (繁體中文)** and **Taiwanese Mandarin / Taiwanese**. Built **Android-first** using **spec-driven development**, with shared content and audio structured for a future **iOS** app.

## MVP Scope

- **Word List:** Browse starter vocabulary with learned / not-learned markers and overall progress.
- **Word Detail (*Ink & Paper*):** Large hanzi, pinyin with paired tone marks and tone colors, English meaning, normal (1.0x) and slow-speed (0.65x) audio playback, and a **Got it** toggle.
- **Word of the Day:** Daily local notification (`WorkManager`) that deep-links directly to the day's word.

## Spec-Driven Development

All features, data contracts, and tasks are defined in [`specs/`](specs/) before implementation:

- [`specs/00-constitution.md`](specs/00-constitution.md) — Workflow rules and MVP scope boundaries
- [`specs/01-product-spec.md`](specs/01-product-spec.md) — Functional requirements (`FR-*`) and acceptance criteria (`AC-*`)
- [`specs/02-tech-spec.md`](specs/02-tech-spec.md) — Architecture, `words.json` schema, audio pipeline, and Ink & Paper tokens
- [`specs/03-tasks.md`](specs/03-tasks.md) — Milestone and task breakdown mapped to acceptance criteria
- [`specs/04-android-spec.md`](specs/04-android-spec.md) — Android MVI architecture and feature contracts (`UiState` & `Intent`)

## Repository Layout

```text
mandarin-learn/
├── specs/          # Product, technical, task, and Android MVI specifications
├── design/         # Shared brand & master app icon (app-icon.png)
├── content/        # Shared vocabulary (words.json) and mono AAC .m4a audio
├── android/        # Android app (Kotlin, Jetpack Compose, MVI, Room, WorkManager)
└── ios/            # Future iOS app (Post-MVP)
```

## Audio Format

All pronunciation clips use mono AAC `.m4a` (~64 kbps) for native playback on both Android and iOS:

```bash
ffmpeg -i word.wav -c:a aac -b:a 64k -ac 1 word.m4a
```
