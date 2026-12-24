# Hex Android Fork: Agent Guide

This fork exists to work on **Hex for Android** (`android/`, `ly.anoma.hex`). The rest of the repository (desktop Rust app, iOS, macOS, site, SDK) is upstream code kept for shared assets and reference; do not change it unless an Android task needs a shared file.

## Workflow

- `android-main` is the working branch, cut from upstream tag `android-preview-2675`. Branch from it for each task and merge back when it builds and its tests pass.
- Syncing upstream: `git fetch upstream`, then on a branch `git merge --no-commit upstream/dev`, restore everything outside `android/` and `tests/fixtures/hex-words` to HEAD (`git restore --source=HEAD --staged --worktree -- . ':!android' ':!tests/fixtures/hex-words'`), resolve conflicts keeping our fork's additions (the `languageswitch` package, `android/version.properties`), commit as a merge, build and test. Keep `AGENTS.md` ours.
- Upstream remote is `upstream` (`anomalyco/hex`). To send a change upstream, branch from upstream's `dev`, not from `android-main`.
- Bump `android/version.properties` (`versionCode` up by one, `versionName` as you see fit) in every change you ship; Android refuses an update whose `versionCode` is not higher.
- Commit only your own changes. Never commit `.tools/`, `local.properties`, keystores or `android/build/`.
- `mise run android:release` (`android/scripts/release-fork.sh`, as the meditation apps' `scripts/release.sh`) builds the release signed with the fork key in `~/.config/hex-android-fork/` and archives the AAB, APK, R8 `mapping.txt`, `commit.txt` and `SHA256SUMS` under `~/Releases/hex-android/v<versionName>-<versionCode>/`, then tags the commit `v<versionName>-<versionCode>`. It needs a clean tree and refuses an archived version, so bump `android/version.properties` first and commit.
- Never publish a Hex Preview build or edit `android/scripts/preview-release.sh` or the update channel (`previewChannel` in `android/app/build.gradle.kts`, which still points at upstream's `android-preview` channel). Never touch signing keys under `~/.config/hex-android*`.
- Keep private hostnames, devices, paths and accounts out of commits and fixtures. Leave `hexFeedbackKey` alone unless asked: it is upstream's publishable feedback key.

## Toolchain (project-local, via mise)

`mise.toml` pins JDK 21 and puts the Android SDK (`platform 36`, Build-Tools 36.0.0, NDK 27.2.12479018, CMake 3.22.1) in `.tools/android-sdk` and Gradle's home in `.tools/gradle-home`. Always run through mise from `android/`; the shell's own `ANDROID_HOME` and JDK 27 do not work:

```sh
mise run android:setup                  # (re)install the pinned SDK packages
cd android
mise exec -- ./gradlew assembleDebug
mise exec -- ./gradlew test             # JVM unit tests (app/src/test)
mise exec -- ./gradlew test --tests 'ly.anoma.hex.typing.*'   # a narrower run
```

- The app builds `arm64-v8a` only (`minSdk 31`, `targetSdk 36`). An x86_64 emulator image needs ARM translation and is slow for dictation; prefer an ARM64 AVD or a phone.
- Emulator work goes through the `android-emulator-dev` skill and `android-dev adb ...`; never Waydroid. Do not start the emulator unless asked.
- The first build fetches whisper.cpp and transcribe.cpp sources and the tiny Whisper model with pinned SHA-256 checks. A bump to any pin must update the hash, and the native patches under `app/src/main/cpp/` must still apply.

## Repo Map (Android)

- **App:** `android/app/src/main/java/ly/anoma/hex/` with `speech/` (recognition, cleanup, translation), `keyboard/` (IME), `typing/` (HXTM models, autocorrect, swipe decoder), `words/` (Hex words), `feedback/`, `diagnostics/`, plus `MainActivity.kt` and `HexSettings.kt`.
- **Native:** `android/app/src/main/cpp/` (`hexspeech.cpp`, `hexenglish.cpp`, CMake, patches, import check).
- **Resources:** `android/app/src/main/res/` (`values*/strings*.xml`, fonts, themes) and `assets/` (typing models, licenses, never-suggest list).
- **Tests:** `android/app/src/test/java/ly/anoma/hex/`. Shared Hex-words cases live in `tests/fixtures/hex-words/` and are read by path (`docs/specs/hex-words.md`); change them only with iOS parity in mind.
- **Benchmarks:** `android/benchmark/` (speech, typing, swipe).
- **Variants:** `src/play` (Play: no self-updater), `src/preview` (APK updater), `src/diagnostics` (speed-test clip). Diagnostics ship only in debug and preview builds, never the Play release.
- **Docs:** `android/README.md` is the product and behavior reference. Update it when user-visible behavior changes, in the same style (what the user sees, defaults, limits).

## Product and UI Rules

- **Labs gate:** new, unproven or user-requested features land in Labs, off by default; never add a master switch or ship them on by default. Gate the feature where its work starts (service, thread, model load), not only in its UI.
- **Copy and i18n:** sentence case, "Hex" in copy. Every user-visible string goes in `res/values*/strings*.xml`; never hardcode text in Kotlin. The interface is translated in `tr` and `zh-rCN` (every `strings*.xml`); `de`, `es`, `fr`, `it` and `nb` translate only `strings_emoji.xml`. Add a string to the base file and to every locale that already translates that file.
- **Design:** use the existing Compose theme and tokens (`HexType.kt`, `colors.xml`, `values-night`); no color literals or off-scale spacing. Support dark mode and font scaling.
- **Accessibility:** every control needs a content description or label and a usable touch target; announce state changes (dictating, transcribing, errors) to TalkBack.
- **Keyboard:** the IME must never lose dictation to the screen timing out (`FLAG_KEEP_SCREEN_ON` behavior in the README) and must stay responsive while models load or decode.

## Cross-Cutting Invariants

- **Privacy:** audio never leaves the device and is never persisted; dictated or typed text is never logged, stored in diagnostics or sent in feedback. Diagnostics reports hold no identifiers, no typed or spoken content and no app list; nothing is sent unless the user taps. Network use is limited to the documented model downloads (pinned URL, HTTPS, SHA-256 verified) and, in Preview builds, the updater. Ask before adding any permission or outbound request.
- **Models and memory:** one speech model is loaded at a time, freed after 2 minutes idle or under memory pressure. Decoding never runs on the main thread and capture must not drop audio. Keep native libraries exporting only JNI symbols, with ggml's debugger/fork code patched out (`check-imports.cmake` fails the build otherwise).
- **Settings resilience:** an unreadable or older setting must fall back to its default and never crash the app or keyboard. Keep saved settings backward-compatible when renaming or retiring a key.
- **Typing assets:** HXTM files and their licensed sources are pinned by checksum in `app/build.gradle.kts`; a changed model needs its benchmark rerun (`android/benchmark/typing/`) and its licence note updated.
- **Code shape:** keep source files under about 800 lines (1,500 hard cap; tests may run longer). Split by responsibility instead of growing a file past the limit. Follow the surrounding Kotlin style (`kotlin.code.style=official`); match existing patterns instead of adding a second convention.
- **Dependencies:** no new library for a few lines of code. Any new dependency needs a reason, a compatible licence and an entry under `app/src/main/assets/licenses/`.

## Verification

- A change that keeps behavior: `mise exec -- ./gradlew assembleDebug` (compiles Kotlin, resources and native code) plus the unit tests of the touched package.
- A behavior change: add or update a JVM unit test beside the code (`app/src/test`), and run `./gradlew test`. Tests must be deterministic and must not touch the network, the microphone or the clock without a seam.
- UI, keyboard and dictation changes: verify on the emulator or a phone through `android-dev adb` (install `app-debug.apk`, `am start -n ly.anoma.hex/.MainActivity`) and look at a screenshot; the unit tests do not cover them. Feed dictation audio through the emulator microphone (`android/benchmark/inject.py`), never by calling the app's internals.
- Never run `bundleRelease` or `assemblePreview` here: they need private signing keys.
