<div align="center">

<img src="docs/banner.png" alt="Memo, an offline-first notes app for Android, shown on three phones"/>

<br/>

**A notes app that feels like ink on paper.**<br/>
Write, search, organize, and lock away notes that live entirely on your device.

![Kotlin 2.1.21](https://img.shields.io/badge/Kotlin-2.1.21-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Material 3](https://img.shields.io/badge/Material%203-7C4DFF?style=flat-square&logo=materialdesign&logoColor=white)
![Room](https://img.shields.io/badge/Room-2E7D32?style=flat-square&logo=sqlite&logoColor=white)
![Hilt](https://img.shields.io/badge/Hilt-026E9D?style=flat-square)
![minSdk 26](https://img.shields.io/badge/minSdk-26-EB732D?style=flat-square)
![targetSdk 35](https://img.shields.io/badge/targetSdk-35-1089D1?style=flat-square)

[Motion](#motion) &middot; [Screens](#screens) &middot; [Features](#features) &middot; [Engineering](#engineering-highlights) &middot; [Getting started](#getting-started) &middot; [Privacy](#privacy-and-data) &middot; [Limitations](#limitations)

</div>

## Motion

Every transition explains where something came from or where it went.

<table>
  <tr>
    <td width="50%" align="center"><img src="docs/motion/splash.gif" width="280" alt="Splash: the feather logo is drawn stroke by stroke, then the sign-in sheet slides up"/></td>
    <td width="50%" align="center"><img src="docs/motion/open-note.gif" width="280" alt="A note card expands into the editor, is pinned, and returns to the top of the list"/></td>
  </tr>
  <tr>
    <td align="center"><b>The feather writes itself</b><br/>Its outline is traced, then floods with ink.</td>
    <td align="center"><b>Cards become pages</b><br/>A note grows into the editor and keeps its colour.</td>
  </tr>
</table>

<table>
  <tr>
    <td width="50%" align="center"><img src="docs/motion/theme.gif" width="280" alt="Dark theme spreading in a circle over the light settings screen"/></td>
    <td width="50%" align="center"><img src="docs/motion/select-undo.gif" width="280" alt="A note is selected, deleted, and restored with undo while the grid rearranges"/></td>
  </tr>
  <tr>
    <td align="center"><b>Themes spill</b><br/>Dark mode spreads from the point you touched.</td>
    <td align="center"><b>The grid rearranges itself</b><br/>Select, delete, undo: neighbours glide into place.</td>
  </tr>
</table>

There is more in the details: the home header ripples as you scroll, buttons give under
your finger, and the vault's lock rattles on a wrong PIN. With Android's
**Remove animations** setting on, screens go straight to their finished state.

## Screens

### Write and organize

<table>
  <tr>
    <td width="33%" align="center"><img src="docs/screenshots/notes-light.png" width="250" alt="Notes list, light theme"/></td>
    <td width="33%" align="center"><img src="docs/screenshots/notes-dark.png" width="250" alt="Notes list, dark theme"/></td>
    <td width="33%" align="center"><img src="docs/screenshots/add-edit-note-light.png" width="250" alt="Note editor, light theme"/></td>
  </tr>
  <tr>
    <td align="center">Notes</td>
    <td align="center">Notes, dark</td>
    <td align="center">Editor</td>
  </tr>
</table>

<table>
  <tr>
    <td width="33%" align="center"><img src="docs/screenshots/search-light.png" width="250" alt="Search results, light theme"/></td>
    <td width="33%" align="center"><img src="docs/screenshots/selected-dark.png" width="250" alt="Two notes selected, dark theme"/></td>
    <td width="33%" align="center"><img src="docs/screenshots/no-notes-light.png" width="250" alt="Empty notes list"/></td>
  </tr>
  <tr>
    <td align="center">Instant search</td>
    <td align="center">Multi-select</td>
    <td align="center">Empty state</td>
  </tr>
</table>

### Arabic, right to left

The whole interface mirrors, with Arabic numerals and Arabic plural rules.

<table>
  <tr>
    <td width="33%" align="center"><img src="docs/screenshots/notes-arabic.png" width="250" alt="Notes list in Arabic"/></td>
    <td width="33%" align="center"><img src="docs/screenshots/settings-arabic.png" width="250" alt="Settings in Arabic, dark theme"/></td>
    <td width="33%" align="center"><img src="docs/screenshots/signup-arabic.png" width="250" alt="Sign-up screen in Arabic"/></td>
  </tr>
  <tr>
    <td align="center">Notes</td>
    <td align="center">Settings, dark</td>
    <td align="center">Sign up</td>
  </tr>
</table>

### The hidden vault

<table>
  <tr>
    <td width="33%" align="center"><img src="docs/screenshots/pin-setup-light.png" width="250" alt="PIN setup, light theme"/></td>
    <td width="33%" align="center"><img src="docs/screenshots/pin-verify-dark.png" width="250" alt="PIN verification, dark theme"/></td>
    <td width="33%" align="center"><img src="docs/screenshots/hidden-notes-list-dark.png" width="250" alt="Hidden notes list, dark theme"/></td>
  </tr>
  <tr>
    <td align="center">Create a PIN</td>
    <td align="center">Unlock</td>
    <td align="center">Hidden notes</td>
  </tr>
</table>

<details>
<summary><strong>More screens</strong>: sign-in, settings, and every state</summary>

<br/>

<table>
  <tr>
    <td width="33%" align="center"><img src="docs/screenshots/splash-light.png" width="250" alt="Splash screen"/></td>
    <td width="33%" align="center"><img src="docs/screenshots/login-light.png" width="250" alt="Login, light theme"/></td>
    <td width="33%" align="center"><img src="docs/screenshots/login-dark.png" width="250" alt="Login, dark theme"/></td>
  </tr>
  <tr>
    <td align="center">Splash</td>
    <td align="center">Log in</td>
    <td align="center">Log in, dark</td>
  </tr>
</table>

<table>
  <tr>
    <td width="33%" align="center"><img src="docs/screenshots/signup-light.png" width="250" alt="Sign up, light theme"/></td>
    <td width="33%" align="center"><img src="docs/screenshots/signup-dark.png" width="250" alt="Sign up, dark theme"/></td>
    <td width="33%" align="center"><img src="docs/screenshots/add-edit-note-dark.png" width="250" alt="Note editor, dark theme"/></td>
  </tr>
  <tr>
    <td align="center">Sign up</td>
    <td align="center">Sign up, dark</td>
    <td align="center">Editor, dark</td>
  </tr>
</table>

<table>
  <tr>
    <td width="33%" align="center"><img src="docs/screenshots/settings-light.png" width="250" alt="Settings, light theme"/></td>
    <td width="33%" align="center"><img src="docs/screenshots/settings-dark.png" width="250" alt="Settings, dark theme"/></td>
    <td width="33%" align="center"><img src="docs/screenshots/settings-logout-dialog-light.png" width="250" alt="Log-out dialog"/></td>
  </tr>
  <tr>
    <td align="center">Settings</td>
    <td align="center">Settings, dark</td>
    <td align="center">Log out</td>
  </tr>
</table>

<table>
  <tr>
    <td width="33%" align="center"><img src="docs/screenshots/pin-setup-mismatch.png" width="250" alt="PIN mismatch message"/></td>
    <td width="33%" align="center"><img src="docs/screenshots/pin-verify-locked.png" width="250" alt="Vault locked after too many attempts"/></td>
    <td width="33%" align="center"><img src="docs/screenshots/pin-verify-forget-dialog.png" width="250" alt="Reset privacy dialog"/></td>
  </tr>
  <tr>
    <td align="center">PIN mismatch</td>
    <td align="center">Vault locked</td>
    <td align="center">Forgot PIN</td>
  </tr>
</table>

<table>
  <tr>
    <td width="33%" align="center"><img src="docs/screenshots/hidden-notes-select-mode.png" width="250" alt="Hidden notes selection mode"/></td>
    <td width="33%" align="center"><img src="docs/screenshots/hidden-notes-empty.png" width="250" alt="Empty hidden notes list"/></td>
    <td width="33%" align="center"><img src="docs/screenshots/search-dark.png" width="250" alt="Search with no results, dark theme"/></td>
  </tr>
  <tr>
    <td align="center">Vault selection</td>
    <td align="center">Empty vault</td>
    <td align="center">No matches</td>
  </tr>
</table>

</details>

<sub>Images and animations are rendered from the app's real UI code in a JVM test environment, not filmed on a physical device.</sub>

## Features

| Area | What Memo does |
|------|----------------|
| **Accounts** | Local sign-up and login with a session-restore splash. Credentials are stored on the device and never sent anywhere. |
| **Notes & editor** | Create, edit, and delete notes. The editor shows live word and character counts and the note's absolute timestamp. |
| **Search** | Instant, case-insensitive filtering of titles and body text as you type. |
| **Categories & filters** | Filter chips for All, Pinned, Work, and Personal, plus a per-note category selector. |
| **Pin / unpin** | Pin important notes so they float above the rest of the list. |
| **Multi-select** | Select several notes at once to delete, pin/unpin, or hide them — including "Select all". |
| **Undo delete** | Deleted notes can be restored for a few seconds after the action. |
| **Hidden vault** | Private notes are hidden behind a 4-digit PIN and stored encrypted (see [Privacy](#privacy-and-data)). |
| **Themes** | System, Light, or Dark (Material 3); your choice is persisted across restarts. |
| **Languages** | English and Arabic with full RTL support, including an Arabic-Indic keypad for the PIN. |

## Engineering highlights

- **A small design system.** Colour, type, spacing, shape, and motion are tokens in
  [`ui/theme`](app/src/main/java/com/mohammed/notes/ui/theme), with shared ink
  components in [`ui/components`](app/src/main/java/com/mohammed/notes/ui/components).
- **The theme change is one captured frame.** The old screen is snapshotted into a
  graphics layer and a growing circle is cut out of it
  ([`ThemeReveal.kt`](app/src/main/java/com/mohammed/notes/ui/theme/ThemeReveal.kt)).
- **The logo animates from its own vector.** `PathMeasure` traces the existing
  drawable, so there is no animation file to keep in sync
  ([`MemoMark.kt`](app/src/main/java/com/mohammed/notes/ui/components/MemoMark.kt)).
- **Motion stays in the draw phase where it can.** Ripples and entrances animate
  layers and canvases instead of recomposing or relaying out the screen.
- **Stateless screens.** Each screen body takes state and callbacks, so it can be
  previewed and tested without Hilt.
- **No animation libraries.** Everything is Compose.

Type is [IBM Plex Sans Arabic](https://github.com/IBM/plex) (SIL Open Font
License 1.1), one family for both Arabic and English.

<div dir="rtl">

## بالعربية

**ميمو** تطبيق أندرويد لتدوين الملاحظات وتنظيمها، يعمل بالكامل دون إنترنت.
يدعم العربية والإنجليزية، والوضعين الفاتح والداكن، ويحفظ ملاحظاتك الخاصة
مشفّرة خلف رمز PIN. مبني بلغة Kotlin وواجهات Jetpack Compose.

</div>

## Getting started

### Prerequisites

- **JDK 17** — required by Android Gradle Plugin **8.9.2**. Android Studio's
  bundled JBR works out of the box.
- **Android SDK**: `compileSdk` 35, `targetSdk` 35, `minSdk` 26 (Android 8.0+).
- **Android Studio** (or a CLI with `ANDROID_HOME` set / `local.properties`
  present). The Gradle wrapper is pinned to **8.12.1**.

### Setup

1. Clone the repository.
2. Open it in Android Studio and let it sync (this creates `local.properties`
   with your `sdk.dir` automatically) — or set `ANDROID_HOME` yourself for
   command-line builds.
3. No API keys, secrets, or environment variables are required. The only
   network access involved is downloading Gradle/AGP dependencies on the first
   build.

### Build the debug APK

A build does **not** require a connected device.

```powershell
# Windows (PowerShell / cmd)
.\gradlew.bat :app:assembleDebug
```

```bash
# macOS / Linux
./gradlew :app:assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

### Install on a device (optional)

Installation needs an Android device or emulator with USB debugging enabled:

```powershell
.\gradlew.bat :app:installDebug   # Windows
```

```bash
./gradlew :app:installDebug       # macOS / Linux
```

Or press **Run** in Android Studio. Note that debug builds are signed with the
debug keystore, not intended for distribution.

## Architecture and development

Single-module Android app (`:app`), organized by feature:

| Technology | Version | Usage |
|------------|---------|-------|
| Kotlin | 2.1.21 | Language |
| Jetpack Compose | BOM 2025.05.00 | UI toolkit |
| Material 3 | BOM 2025.05.00 | Design system |
| Room | 2.7.1 | Local database (`notes_db`) |
| Hilt | 2.56.2 | Dependency injection |
| Navigation Compose | 2.9.0 | In-app navigation |
| kotlinx.serialization | 1.8.0 | Structured data |
| Android Gradle Plugin | 8.9.2 | Build tooling |

Project layout:

```
app/src/main/java/com/mohammed/notes/
├── MainActivity.kt          # Single activity; theme, locale, navigation root
├── NotesApp.kt              # Application (Hilt)
├── feature/auth/            # Sign up / login screens
├── feature/note/            # Notes list, search, selection, editor
├── feature/privacy/         # PIN setup/verify, hidden notes vault
├── feature/settings/        # Appearance, language, privacy, account
├── feature/core/            # Database, security, DI, shared UI/startup
└── ui/                      # Theme and motion tokens, ink components, locale
```

### Tests and checks

Unit tests cover the vault's PIN hashing, encryption, and lockout timing.

```powershell
.\gradlew.bat :app:testDebugUnitTest            # JVM unit tests
.\gradlew.bat :app:lintDebug                    # Android lint
.\gradlew.bat :app:connectedDebugAndroidTest    # instrumented tests (device required)
```

(applying the equivalent `./gradlew ...` forms on macOS/Linux).

## Privacy and data

### Where data lives

All data stays on the device — in a local Room database and Android shared
preferences. There is no backend, no cloud sync, and no analytics.

**Important:** account credentials are **not encrypted in storage.** Usernames
and passwords are stored and validated locally in plaintext, exactly like most
local-first apps. Do not reuse a password you use anywhere else.

### Ordinary notes vs. hidden notes

- **Ordinary notes** are stored as visible, plaintext rows in the local
  database and appear in the list, search, and pinned sections.
- **Hidden notes** never appear in the list, search, or pinned sections. Their
  content is encrypted before it is written:
  - **AES-256-GCM** encryption with a fresh random nonce per note.
  - The per-note data key is itself wrapped (encrypted) by an **AES-256-GCM
    master key held in the Android KeyStore** — a key that never leaves the
    device and dies with an uninstall.
  - The vault is protected by a **4-digit PIN** (with Arabic-Indic digit
    support). The PIN is **never stored**: only a salted **PBKDF2-HMAC-SHA256**
    verifier at **600,000 iterations** is kept, and digests are compared in
    constant time.

### Wrong-PIN protection

Five or more consecutive wrong PINs lock the vault for escalating periods:
30 seconds, 1 minute, 5 minutes, 15 minutes, 30 minutes, then 1 hour. The vault
also locks automatically whenever the app is backgrounded.

### "Forgot PIN?" — the recovery policy

If the PIN is forgotten, the app offers a reset that **permanently deletes all
hidden notes and the PIN itself.** This is Memo's chosen recovery policy: the
encryption key is unrecoverable without the PIN, so the app cannot restore the
content — and by design it destroys the hidden rows so nothing remains
indecipherable.

### Android backup behavior

`android:allowBackup` is enabled and the backup/device-transfer rules exclude
only the app's privacy prefs file (`privacy_prefs.xml`). In practice:

- Ordinary notes and account rows **can** be restored through Android Auto
  Backup / device transfer.
- The PIN verifier, wrapped data key, and throttle counters are **excluded**
  from backup. After a restore or a device migration, hidden notes may come
  back as rows that can no longer be decrypted; Memo surfaces those rows as
  "broken" so they can still be deleted.

### Startup flow

On launch the app shows a branded splash while it restores the saved session —
then routes to the **notes list** if the stored account is still valid, or to
**login/sign-up** when signed out.

## Limitations

- **Local only.** No sync, no backup to your own cloud, no export. Clearing
  app data or uninstalling erases everything on the device (an Android Auto
  Backup restore may bring ordinary data back — see
  [Android backup behavior](#android-backup-behavior)).
- **Plaintext credentials.** Local account passwords are stored and validated
  in plaintext — treat them as app-local secrets.
- **KeyStore dependency.** Hidden-note security relies on the Android KeyStore.
  A device that loses its KeyStore keys (some restores, certificate changes)
  cannot decrypt hidden content.
- **Escalating lockout.** Five or more wrong PIN attempts can lock you out for
  up to an hour.
- **Destructive PIN reset.** Choosing "Forgot PIN?" deletes hidden notes and
  the PIN permanently; there is no way to recover them.

## Developer

Developed by **Mohammed Amin Ghazal** — [GitHub](https://github.com/mohammed-amin20)