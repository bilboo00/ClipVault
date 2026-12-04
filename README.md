<div align="center">

<img src="store_assets/icon_512.png" alt="ClipVault" width="120" height="120">

# ClipVault

**Your clipboard, remembered — on your device and nowhere else.**

A local-first clipboard manager for Android. Capture, search, organise and restore
everything you copy, with no account, no cloud and no tracking.

[![Release](https://img.shields.io/github/v/release/bilboo00/ClipVault?style=flat-square)](https://github.com/bilboo00/ClipVault/releases/latest)
[![License](https://img.shields.io/github/license/bilboo00/ClipVault?style=flat-square)](LICENSE)
[![Platform](https://img.shields.io/badge/platform-Android%208.0%2B-3DDC84?style=flat-square&logo=android)](https://github.com/bilboo00/ClipVault)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.20-7F52FF?style=flat-square&logo=kotlin)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose)](https://developer.android.com/jetpack/compose)
[![Tests](https://img.shields.io/badge/tests-118%20passing-2EA44F?style=flat-square)](https://github.com/bilboo00/ClipVault/actions)
[![Stars](https://img.shields.io/github/stars/bilboo00/ClipVault?style=flat-square)](https://github.com/bilboo00/ClipVault/stargazers)
[![Issues](https://img.shields.io/github/issues/bilboo00/ClipVault?style=flat-square)](https://github.com/bilboo00/ClipVault/issues)
[![Open Source](https://img.shields.io/badge/Open%20Source-MIT-2EA44F?style=flat-square)](LICENSE)

**[⬇ Download](https://github.com/bilboo00/ClipVault/releases/latest)** ·
[F-Droid](https://gitlab.com/fdroid/fdroiddata/-/merge_requests/46184) _(in review)_ ·
[Privacy policy](PRIVACY_POLICY.md) ·
[Discussions](https://github.com/bilboo00/ClipVault/discussions)

</div>

---

## Why ClipVault?

Most clipboard managers rent you your own data — a subscription, an account, and a
server that sees everything you copy. ClipVault keeps the whole thing on your phone:

- **Local-first.** Every clip lives in a private on-device SQLite database.
- **No account, no cloud, no telemetry.** Nothing is uploaded, ever.
- **No lock-in.** MIT licensed, with a one-tap export in four formats.
- **Actually pleasant to use.** Material 3, four accent palettes, AMOLED black,
  haptics and motion tuned per interaction.

## ✨ Features

### 📋 Capture & history

- **Automatic capture** via a lightweight foreground service, with an optional
  accessibility service for Android 10+ background restrictions
- **Full-text search** across your entire history, with highlighted matches
- **Favourites & pinned clips** in a dedicated tab — pinned clips are never auto-pruned
- **Smart detection** — URL, email, phone, code, JSON, colour hex, IBAN, UUID, IP,
  wallet address and one-time codes
- **Duplicate detection** with a guided merge that folds use counts and keeps notes
- **Link titles** resolved from a local cache, fetched only when you tap a URL

### 🗂️ Organise

- **Tags** — colour-coded labels from a 10-colour palette
- **Collections** — bundle related clips into named sets
- **Notes** — attach Markdown notes to any clip
- **Temporary clips** — auto-expire after a date or after *N* uses
- **Pinned reorder** — arrange the pinned tray explicitly, up/down and save

### ⚡ Productivity

- **13 text transformations** — case, trim, line breaks, URL/base64 encode & decode,
  JSON format & minify — all with live preview
- **Paste queue** — line up several clips and work through them in order
- **Snippets** — reusable text with token expansion (`{{date}}`, `{{time}}`,
  `{{clipboard}}`, …)
- **Import & export** — export to JSON, CSV, Markdown or plain text; import from JSON
- **Live stats** — counts, a 7-day activity chart, type breakdown and pruning

### 🔒 Privacy & security

- **Biometric app lock** that re-engages whenever you leave the app
- **Per-clip lock** for individual secrets
- **Sensitive-content masking** in the notification and widget
- **Password-manager aware** — clips marked `EXTRA_IS_SENSITIVE` are never saved
- **No backup, no device transfer** — history never leaves the app sandbox
- **Least-privilege accessibility** — the service reads the clicked label only

### 🎨 Design

- Material 3 with **four accent palettes** — Indigo Bloom, Slate, Clay, Lavender
- **AMOLED black** with a full tonal surface ladder
- Optional **dynamic colour** from your wallpaper (Android 12+)
- Smooth shared-axis transitions, animated FAB and copy hero, tuned haptics

### 🔗 Integration

- **Share to ClipVault** from any app via the Android share sheet
- **Deep links** — `clipvault://clip/{id}` and `https://clipvault.app/clip/{id}`
- **Floating bubble** overlay for quick access from any screen
- **Home-screen widget** and **Quick Settings tile**
- **Shake to clear** with a confirmation dialog

## 📱 Requirements

| | |
|---|---|
| **Android** | 8.0 (API 26) or higher |
| **Build** | JDK 21 · Gradle 8.9 · Android SDK 35 |

## ⬇️ Install

Grab the signed APK from the [**Releases**](https://github.com/bilboo00/ClipVault/releases/latest)
page, or wait for the [F-Droid](https://gitlab.com/fdroid/fdroiddata/-/merge_requests/46184)
build (currently in review).

## 🛠️ Build from source

```bash
git clone https://github.com/bilboo00/ClipVault.git
cd ClipVault

./gradlew :app:assembleDebug      # debug APK
./gradlew :app:assembleRelease    # release APK
./gradlew :app:bundleRelease      # release AAB (Play Store)
./gradlew :app:testDebugUnitTest  # 118 unit tests
```

> **Release signing.** `assembleRelease` / `bundleRelease` are signed with the
> project release key when `local.properties` defines `CLIPVAULT_STORE_FILE`,
> `CLIPVAULT_STORE_PASSWORD`, `CLIPVAULT_KEY_ALIAS` and `CLIPVAULT_KEY_PASSWORD`.
> With no keystore configured the build falls back to the debug key so the APK is
> still installable for testing; pass `-Pclipvault.debugSign=true` to force that
> fallback. APKs attached to GitHub Releases are always signed by CI with the
> project release key.

## 🏗️ Architecture

| Layer | Stack |
|---|---|
| Language | Kotlin 2.0.20 |
| UI | Jetpack Compose + Material 3 |
| Pattern | MVVM + Unidirectional Data Flow |
| DI | Hilt with KSP |
| Database | Room (SQLite, version 7, hand-written migrations) |
| Preferences | DataStore Preferences |
| Concurrency | Kotlin Coroutines + Flow |
| Services | Foreground, Accessibility, Tile, Bubble, Glance widget |

## 📁 Project structure

```
app/src/main/java/com/clipvault/manager/
├── app/              # Application and Activity entry points
├── data/             # Repository, DAO, entities, preferences, export
│   ├── export/       # JSON, CSV, Markdown, Plain Text exporters
│   ├── local/        # Room entities and DAOs
│   ├── preferences/  # DataStore-backed settings
│   ├── repository/   # Domain repositories
│   └── security/     # Biometric authentication wrapper
├── di/               # Hilt dependency injection modules
├── domain/           # Domain models and business logic
├── haptic/           # Haptic feedback utilities
├── sensor/           # Shake detection
├── service/          # Background services and receivers
├── ui/               # Compose screens, components, theme
└── widget/           # Glance home-screen widget
```

## 🔐 Privacy

Your clipboard never leaves your device. ClipVault:

- Stores every clip in a **private on-device SQLite database**
- Has **no analytics, tracking or telemetry**
- Declares **no network permission for syncing** — `INTERNET` exists only to fetch
  a page title when you tap a URL entry
- Requires **no account**
- Ships with `allowBackup="false"`, so history is never uploaded or device-transferred

The full permission list, with justifications, is in [PRIVACY_POLICY.md](PRIVACY_POLICY.md).

## 🤝 Contributing

Contributions are welcome! See the [open issues](https://github.com/bilboo00/ClipVault/issues)
for ideas, or open a [discussion](https://github.com/bilboo00/ClipVault/discussions)
to propose something new.

1. Fork the repo and create a feature branch
2. Keep changes focused — one feature per PR
3. Match the existing style (official Kotlin + Compose conventions)
4. Run `:app:testDebugUnitTest` and test on a device or emulator running Android 8.0+

## 📄 License

Released under the [MIT License](LICENSE).

## ⭐ Star history

If ClipVault is useful to you, a star helps others find it. ⭐
