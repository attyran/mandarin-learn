# Implementation Tasks (MVP)

## Milestone 0: Environment & Project Scaffold
- [ ] **T-0.1** Open `android/` in Android Studio (or run `gradle wrapper`) so the Android SDK (`local.properties`) and Gradle wrapper execute locally.
- [x] **T-0.2** Initialize Android Gradle project under `android/` (`android/app/`, `android/build.gradle.kts`, `android/gradle/libs.versions.toml`) with Jetpack Compose, Material 3, Room, Navigation Compose, WorkManager, and Kotlinx Serialization, configured to bundle `../../content/` into app assets.
- [ ] **T-0.3** Verify `./gradlew test` and `./gradlew assembleDebug` succeed inside `android/`.

## Milestone 1: Starter Content & Audio Pipeline (`FR-1`)
- [x] **T-1.1** Create `content/words.json` with starter Traditional Chinese / Taiwanese Mandarin words (`id`, `hanzi`, `pinyin`, `tones`, `english`, `audio`).
- [x] **T-1.2** Implement Room database (`WordEntity`, `WordDao`, `AppDatabase`) and additive seeder (`WordRepository.seedIfNeeded`) from `words.json`.
- [x] **T-1.3** Write unit tests (`WordsContentValidationTest`) for `words.json` schema integrity and Traditional Chinese validation (`AC-1.1`–`AC-1.3`).

## Milestone 2: Ink & Paper Theme & Word List (`FR-2`)
- [x] **T-2.1** Implement Ink & Paper Material 3 theme tokens (`Color.kt`, `Type.kt`, `Theme.kt`) and tone color helper (`TonePinyinText`, `TonePinyinTest`).
- [x] **T-2.2** Implement MVI `WordListContract` (`UiState`, `Intent`), `WordListViewModel`, and `WordListScreen` showing progress header (`X / N learned`), word rows, and learned/not-learned seal (`AC-2.1`, `AC-2.2`, `AC-2.4`).
- [x] **T-2.3** Wire Navigation Compose in `MainActivity` from `WordListScreen` to `WordDetailScreen(wordId)` (`AC-2.3`).
- [x] **T-2.4** Show a speaker button in shared word rows and play the bundled recording in place (`AC-2.5`).

## Milestone 3: Word Detail & Audio Playback (`FR-3`)
- [x] **T-3.1** Implement `WordAudioPlayer` supporting asset `.m4a` playback at `1.0f` and `0.65f` speed with restart-from-beginning on re-tap and clean lifecycle release (`AC-3.3`–`AC-3.5`).
- [x] **T-3.2** Implement MVI `WordDetailContract` (`UiState`, `Intent`), `WordDetailViewModel`, and `WordDetailScreen` with large hanzi, tone-colored + tone-marked pinyin, English meaning, "Hear [NAME] say it" button, slow-speed button, and "Got it" toggle (`AC-3.1`–`AC-3.6`).
- [ ] **T-3.3** Add Compose UI / instrumented tests verifying "Got it" updates Room and UI state.
- [x] **T-3.4** Show recording availability on the detail card and offer playback for bundled clips (`AC-3.5`).

## Milestone 4: Word of the Day Notification (`FR-4`)
- [x] **T-4.1** Implement `WotdSelector` with unit tests (`WotdSelectorTest`) for deterministic date selection and unlearned-first priority (`AC-4.4`).
- [x] **T-4.2** Implement `WotdWorker`, `WotdScheduler`, notification channel, and `POST_NOTIFICATIONS` permission flow (`AC-4.1`, `AC-4.2`).
- [x] **T-4.3** Wire notification `PendingIntent` deep link (`mandarinlearn://word/{wordId}`) to open `WordDetailScreen` for the selected word (`AC-4.3`).
- [x] **T-4.4** Save daily picks with a Room migration and add a dated history screen linked from the Word List (`AC-4.5`, `AC-4.6`).

## Milestone 5: End-to-End MVP Verification
- [ ] **T-5.1** Run full unit test suite (`./gradlew test`) and debug APK build (`./gradlew assembleDebug`).
- [ ] **T-5.2** Verify all `AC-1.*` through `AC-4.*` criteria on an Android emulator or device.
