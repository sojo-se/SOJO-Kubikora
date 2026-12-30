# Kubikora – by SOJO / av SOJO

A complete, neon-arcade falling-block puzzle built with **Kotlin Multiplatform** and **Compose Multiplatform**. One shared game engine and UI run on **Android, iOS, JVM desktop, Kotlin/JS and Kotlin/Wasm**.

The game is called **Kubikora** and is presented as **Kubikora – av SOJO** in Swedish and **Kubikora – by SOJO** in English. The interface follows the system language automatically: Swedish system locales (`sv`, `sv-SE`, `sv-FI`, …) get the Swedish translation, and every other locale falls back to English.

Kubikora is an original puzzle game and is not affiliated with any other game publisher.

## Design differences

Kubikora is a falling-block puzzle with its own visual identity, piece shapes and rules. This is not legal advice; do a proper trademark and legal review before publishing.

- **Selectable arenas:** classic 9 × 18, compact 8 × 16, wide 12 × 22, a hexagon-shaped board and a circular board. Every level can be played on every arena, and best scores are tracked per arena + level.
- **Five original 3–5 gem constellations** with a five-piece bag: `Dash` (3-gem bar), `Wedge` (3-gem corner), `Cross` (5-gem plus), `Cup` (5-gem U/arch) and `Hook` (5-gem hook). No piece uses four cells.
- **Five new piece colours** with a different colour-to-shape mapping.
- **Round glass gem tokens** drawn with radial gradients, glints and soft halos instead of beveled square blocks.
- **Dot-grid board** and a new aubergine/dark-violet theme instead of the classic square grid.
- **No ghost piece** showing the landing position.
- **Custom rotation kick set** rather than a standardised rotation system.
- **Different scoring:** 100 / 300 / 600 / 1000 for one to four cleared rows, with combo and drop bonuses.
- **Level targets tuned to Kubikora:** 4–32 rows rather than a single fixed target.
- **New original name and branding** (`Kubikora`) used consistently in the game UI, package identifiers, window title and web page title.

## Arenas

Pick the board shape on the level-select screen. Shaped arenas use an active-cell mask: inactive cells are never occupied, and a row only counts as full when all of its active cells are filled.

| Arena | Grid | Shape |
| --- | --- | --- |
| Classic | 9 × 18 | rectangle (default) |
| Compact | 8 × 16 | rectangle |
| Wide | 12 × 22 | rectangle |
| Hexagon | 11 × 18 | centred hexagon mask |
| Circle | 9 × 18 | centred circular/oval mask |

## Visual style check: Columns and Puyo Puyo

The glass-orb look is intentionally closer to the general “falling coloured objects” family than to classic square blocks, so it is worth noting the differences from the games mentioned:

- **Columns (Sega):** uses tall vertical bars of three faceted, jewel-cut gems on a 6 × 13 grid; the core mechanic is matching three or more same-coloured jewels horizontally, vertically or diagonally, and matched jewels disappear. Kubikora uses smooth round glass spheres with a radial gradient, rim and glint; pieces are 3–5 gem polyomino constellations that rotate and stack; there is no colour-matching mechanic and no faceted jewel-cut rendering.
- **Puyo Puyo (Compile/Sega):** uses cartoon blob characters with eyes and faces, falling in pairs on a 6 × 12 board; the core mechanic is connecting four or more same-coloured blobs. Kubikora's tokens have no faces, eyes or character features and are not paired blobs.
- **Shared genre ideas vs expression:** round or coloured falling objects and row clearing are generic puzzle-game ideas. Kubikora's protectable-looking expression is its own combination of 3–5 gem constellation shapes, palette, 3/5-cell piece roster, 9×18 default arena plus hexagon/circle options, glass-sphere drawing style, UI layout, typography, copy and Kubikora branding.

This is an engineering comparison, not a legal opinion; have IP counsel review final art and branding before release.

## Stack

| Component | Version |
| --- | --- |
| Kotlin | 2.2.21 |
| Android Gradle Plugin | 8.10.1 |
| Compose Multiplatform | 1.9.3 |
| Gradle | 8.14 |
| Android compile / target SDK | 35 |
| Android min SDK | 24 |
| Java / JVM target | 17 |
| Android Studio | Meerkat Feature Drop 2024.3.2 Patch 1 |
| Xcode | 15.2 |
| iOS deployment target | 15.0 |

Targets: `androidTarget()`, `iosX64()`, `iosArm64()`, `iosSimulatorArm64()`, `jvm()`, `js()` and `wasmJs()`.

## Screenshots

Portrait captures of the redesigned Kubikora interface:

| Menu | Level select | Gameplay |
| :---: | :---: | :---: |
| <img src="docs/menu.png" width="240" alt="Kubikora menu"> | <img src="docs/levels.png" width="240" alt="Kubikora level select"> | <img src="docs/game.png" width="240" alt="Kubikora gameplay"> |

## Quick guide

- **Goal:** clear the target number of lines for your chosen level without letting the stack reach the top of the board.
- **Controls:** move with A / D or the arrow keys, soft drop with S, rotate with W / X / Z, hard drop with Space, hold with C, and pause with P or Esc.
- **Detailed guide:** Swedish – [Markdown](docs/USER_GUIDE.md) · [PDF](docs/USER_GUIDE.pdf); English – [Markdown](docs/USER_GUIDE_EN.md) · [PDF](docs/USER_GUIDE_EN.pdf)

## Web Demo

**Play in the browser:** <https://sojo-se.github.io/SOJO-Kubikora/>

The web demo is the JavaScript build, published to GitHub Pages by the [Web demo](.github/workflows/pages.yml) workflow. It runs in every browser, including Safari versions without stable WasmGC support. The WasmJS target can still be built locally with `:composeApp:wasmJsBrowserDevelopmentRun`.

The GitHub Pages site is intentionally kept as a standalone demo without a PWA manifest or service worker, so it can later be replaced by a limited demo without affecting the full app.

### PWA on sojo.se

The installable PWA is hosted on sojo.se together with Applioteket at <https://sojo.se/pwa/kubikora/>. Its overlay (manifest, service worker, icons and `.htaccess`) lives in `pwa/` and is kept out of the GitHub Pages demo build. Build the complete PWA distribution from the JavaScript build with:

```bash
./gradlew :composeApp:pwaDistribution
```

The task writes the static site to `composeApp/build/dist/pwa/`, generates `precache-manifest.js` for every built file (excluding source maps and hidden files) and stamps the service-worker cache version with a SHA-256 hash of the build. Copy the contents of that folder to `public/pwa/kubikora/` in the SojoCMS repository so it is deployed with the Applioteket store, then register a **Webb/PWA** / **PWA** release with the URL `https://sojo.se/pwa/kubikora/`. Regenerate the PWA icons with `python tools/generate_icon.py` after changing the artwork.

## Features

- Rules engine tuned for Kubikora: 5-piece bag randomiser using 3–5 gem constellations, custom rotation kicks, hold, soft/hard drop, lock delay, line-clear flash, combos and level scoring.
- Ten levels with distinct speed, lock delay, starting garbage and target line counts.
- Five selectable arenas: classic 9 × 18, compact 8 × 16, wide 12 × 22, hexagon and circle, with per-arena best score tracking.
- Responsive layouts: a large three-column desktop/tablet HUD and a compact phone layout with a touch control pad.
- Keyboard support on Android, desktop and the web.
- Pause, restart, game-over and level-cleared flows, plus a "next level" shortcut.
- Best score tracking for the current session.
- English and Swedish UI selected automatically from the system language:
  - Android / JVM: `Locale.getDefault().language`
  - iOS: `NSLocale.preferredLanguages`
  - JS / Wasm: `window.navigator.language`
- Localised level names, taglines, ranks, HUD labels, control-pad captions, overlays, clear toasts and Android launcher label.
- Custom app icon, adaptive Android icon, dark edge-to-edge presentation and safe-area handling.
- Shared unit tests for the rules engine and localisation.

## Ten levels

| # | Level (EN) | Level (SV) | Drop interval | Lock delay | Junk rows | Target |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | First Drop | Första släppet | 1000 ms | 650 ms | 0 | 4 lines |
| 2 | Steady Steps | Stadiga steg | 850 ms | 620 ms | 0 | 7 lines |
| 3 | Picking Up | Tar fart | 720 ms | 600 ms | 0 | 9 lines |
| 4 | Pressure | Press | 600 ms | 560 ms | 0 | 12 lines |
| 5 | Overdrive | Övervarv | 500 ms | 520 ms | 1 | 14 lines |
| 6 | Blitz | Blixt | 400 ms | 480 ms | 1 | 17 lines |
| 7 | Frenzy | Uppjagad | 320 ms | 440 ms | 2 | 19 lines |
| 8 | Insanity | Vansinne | 250 ms | 400 ms | 2 | 22 lines |
| 9 | Nightmare | Mardröm | 190 ms | 360 ms | 3 | 27 lines |
| 10 | Grandmaster | Stormästare | 130 ms | 320 ms | 4 | 32 lines |

All levels are unlocked from the start. Clear the target number of lines without topping out to finish a level. Best scores are kept for the running session and tracked separately for each arena.

## Controls

| Action | Keyboard | Touch |
| --- | --- | --- |
| Move | A / D or Left / Right | LEFT / RIGHT (hold to repeat) |
| Soft drop | S or Down | SOFT (hold to repeat) |
| Rotate clockwise | W / X or Up | X |
| Rotate counter-clockwise | Z | Z |
| Hard drop | Space | DROP |
| Hold | C or Left Shift | HOLD |
| Pause / resume | P or Esc | II |

## Run it

### Android

Open the project root in Android Studio Meerkat, wait for the Gradle sync, select the `composeApp` run configuration and run on an API 24+ device or emulator.

From the command line:

```bash
./gradlew :composeApp:installDebug
```

The debug APK is written to `composeApp/build/outputs/apk/debug/composeApp-debug.apk`.

### iOS

1. Open `iosApp/iosApp.xcodeproj` in Xcode 15.2.
2. Select the `Kubikora` target, open **Signing & Capabilities** and choose your development team.
3. Pick an iOS 15+ simulator or device and run.

The Xcode build phase calls `./gradlew :composeApp:embedAndSignAppleFrameworkForXcode`, so the shared Kotlin framework is rebuilt automatically.

Command-line simulator build (no signing):

```bash
xcodebuild -project iosApp/iosApp.xcodeproj \
  -scheme Kubikora \
  -configuration Debug \
  -sdk iphonesimulator \
  -arch x86_64 \
  -derivedDataPath /tmp/kubikora-derived \
  CODE_SIGNING_ALLOWED=NO build
```

### JVM desktop

```bash
./gradlew :composeApp:run
```

Native installer packages are configured with `TargetFormat.Dmg`, `TargetFormat.Msi`, `TargetFormat.Exe` and `TargetFormat.Deb`; for example, a `.dmg` can be produced with:

```bash
./gradlew :composeApp:packageDmg
```

For a portable app image with no installer, use `createDistributable`:

```bash
./gradlew :composeApp:createDistributable
```

The standalone folder is written to `composeApp/build/compose/binaries/main/app/Kubikora`. On Windows, zip that folder and run `Kubikora/Kubikora.exe`; on Linux, run `Kubikora/bin/Kubikora`. Compose Desktop builds for the current host OS, so build Windows packages on Windows, macOS packages on macOS and Linux packages on Linux.

See [docs/SIGNING.md](docs/SIGNING.md) for Windows Authenticode signing and macOS Developer ID signing/notarization setup.

### Kotlin/JS

```bash
./gradlew :composeApp:jsBrowserDevelopmentRun
```

Then open the printed `http://localhost:8080` URL. A production bundle is available through `:composeApp:jsBrowserDistribution`.

### Kotlin/Wasm

```bash
./gradlew :composeApp:wasmJsBrowserDevelopmentRun
```

A production bundle is available through `:composeApp:wasmJsBrowserDistribution`. Both web targets render into the page body with `ComposeViewport`.

## Tests

```bash
./gradlew :composeApp:jvmTest
```

The shared test suite (19 tests) covers level ordering, the 9 × 18 default playfield, all five arenas (including spawn safety, hexagon/circle masks and row clearing on masked boards), the five-shape roster with no four-cell pieces, all piece rotations, spawn safety, garbage rows, hard drops, hold rules, line clearing, level completion, language selection and localised titles/toasts.

## Verified builds

- `:composeApp:jvmTest` — all 19 shared tests pass.
- `:composeApp:compileDebugKotlinAndroid` — Android debug Kotlin compiles.
- `:composeApp:compileKotlinJs` and `:composeApp:compileKotlinWasmJs` — both web targets compile.
- `:composeApp:assembleDebug`, iOS builds and desktop bundles were previously verified with the stack above; rebuild them after the Kubikora redesign before publishing.

## Project layout

```
composeApp/
  src/commonMain/kotlin/se/sojo/kubikora/
    App.kt                  # Shared navigation + language provider
    Platform.kt             # expect/actual back handling, touch and system language
    game/
      Arena.kt              # Five board shapes and active-cell masks
      Level.kt              # Ten level definitions
      PieceShapes.kt        # Five original 3–5 gem constellations, rotations and palette
      KubikoraGame.kt       # Rules engine and Compose state
    i18n/
      Strings.kt            # English/Swedish copy and locale selection
    ui/
      MenuScreen.kt
      LevelSelectScreen.kt
      GameScreen.kt
      BoardView.kt
      HowToPlayScreen.kt
      Components.kt
      Drawing.kt
      Theme.kt
  src/commonTest/           # Shared engine and localisation tests
  src/androidMain/          # Activity, manifest, adaptive icon, English/Swedish app label
  src/iosMain/              # ComposeUIViewController entry point
  src/jvmMain/              # Desktop window
  src/jsMain/               # ComposeViewport + index.html
  src/wasmJsMain/           # ComposeViewport + index.html
iosApp/                     # Xcode project and SwiftUI host
docs/                       # Portrait screenshots and Swedish/English quick guides (Markdown + PDF)
landing/                    # Static landing page for kubikora.se (ready for Loopia)
pwa/                        # Progressive web app hosted on sojo.se
tools/generate_icon.py      # Dependency-free PNG, ICO, ICNS and iconset generator (gem style)
LICENSE                     # MIT License
```

## Customising

All difficulty tuning lives in `composeApp/src/commonMain/kotlin/se/sojo/kubikora/game/Level.kt`. Change `dropIntervalMillis`, `lockDelayMillis`, `garbageRows`, `targetLines` or the accent colours and the menu, level cards, HUD and rules engine pick the values up automatically.

Arena dimensions and row masks live in `composeApp/src/commonMain/kotlin/se/sojo/kubikora/game/Arena.kt`. Add a new `Arena` to `Arenas` and a localized name in `Strings.kt` to offer another playfield shape.

All user-visible text lives in `composeApp/src/commonMain/kotlin/se/sojo/kubikora/i18n/Strings.kt`. Swedish level names, taglines, ranks and UI copy are defined there; add another language by extending `AppLanguage` and `languageForCode`.

Scoring uses `base × level` for 1–4 row clears (100/300/600/1000), plus `50 × combo × level` for consecutive clears, 1 point per soft-dropped row and 2 points per hard-dropped row.

## License

Released under the [MIT License](LICENSE). Copyright © 2026 Sören Johansson (SOJO).
