# Mancala Offline for Android

Build and open `Mancala-Offline.apk` on an Android 7.0 or newer device to install. If Android asks, allow installation from the app used to open the APK.

- Fully offline native Android app; no internet permission, ads, or accounts.
- Wooden tabletop home screen with a large board preview, Play solo, Two players, Continue game, rules, and Settings.
- Three selectable board finishes: Honey oak, American walnut, and Rosewood, each with a coordinated stone palette. Your choice is saved across launches.
- Immersive landscape play: the board fills the area below the toolbar, with tall recessed pits, readable counts, and player scores between the rows. New game is available in Settings.
- Oversized pebbles, hearts, or stars: each new game chooses a different random piece style, preserved when resuming a saved game. Pieces retain their proportions as the board adapts to the screen.
- Custom warm-toned dialogs for difficulty, rules, confirmations, settings, and rating availability.
- Bundled CC0 background music (Calm Track by pmiller) and Kenney effects for buttons, pickup, stone drops, captures, wins, losses, and draws. Music and effects have independent saved toggles. Audio pauses in the background and respects Android audio focus.
- Audio credits are available in Settings and AUDIO_CREDITS.md; source notices and hashes ship inside the APK. In two-player mode, either player’s victory uses the win jingle.
- Rate us explains that ratings are unavailable until a Google Play listing exists.
- Entire app stays in landscape, including the home screen and dialogs.
- Dedicated landscape game screen with a selectable textured wooden board, recessed pits, colored stones, and glowing legal moves.
- Animated hand picks up and sows each move, including bot moves, with a remaining-stone counter.
- Board and hand are drawn natively with Canvas; no downloaded images or runtime dependencies.
- Easy bot picks random legal moves.
- Expert bot uses time-bounded iterative-deepening minimax with alpha-beta pruning (up to 16 plies, about 700 ms per move). It is not guaranteed unbeatable.
- Two players share one device: Player 1 uses the bottom row/right store; Player 2 uses the upper row/left store.
- Standard Kalah, four stones per pit, captures, extra turns, and final sweep.
- Automatically saves the current game and mode, including across rotation.

## Google Play updates

After the game gains focus, Google Play checks for an eligible immediate update.
Players can dismiss the prompt for 24 hours per version. Gameplay remains
available offline. Accepted updates resume when the game regains focus.

## Build

Install JDK 17 or 21, Android platform 36 and build-tools 36.0.0. The Gradle wrapper resolves Google Play App Update and packages Android dependencies. The first build requires network access. Set ANDROID_SDK_ROOT if the SDK is outside the default macOS location.

Running `./build.sh` builds Mancala-Offline.apk in the repository root. Set LOCAL_APK_OUTPUT to choose another output path. The first run creates build/local.keystore for development installs and saves a private copy under .local-signing for use after cleanup. Production bundle signing uses a separately managed upload key.

For a release, provide an official bundletool all-in-one JAR (validated with 1.18.2), an existing upload keystore and a private password file. The signing key and keystore must use the same password. For each new AAB containing a fix, increment the app/build.gradle versionCode and the patch component of versionName before building. Verify both values in the signed bundle and update the release notes and ZIP filename to match.

```sh
export BUNDLETOOL_JAR=/path/to/bundletool-all.jar
export UPLOAD_KEYSTORE=/private/path/upload.p12
export UPLOAD_PASSWORD_FILE=/private/path/password
export UPLOAD_ALIAS=upload
./build.sh --bundle
```

The release build optimizes Java code with R8, embeds its matching deobfuscation map in the bundle, and copies mapping.txt to release/. The build verifies the JAR signature and runs bundletool validation before replacing release/Mancala-Offline.aab.

## Engine tests

```sh
mkdir -p build/test-classes
javac --release 8 -d build/test-classes app/src/main/java/com/offline/mancala/Game.java tests/GameTest.java
java -cp build/test-classes com.offline.mancala.GameTest
```

Tests cover extra turns, captures, skipping the opponent's store, final sweeping, stone conservation and termination across 200 full games, plus Expert bot legality and search timing.

Validation completed: APK signature verified; engine tests passed; Android API 36 emulator install and launch passed. UI smoke tests passed for extra turns, both bot difficulties, two-player turn handoff, and saved-game restoration after force-stop/restart. Physical-device testing has not been performed.

Audio validation: `bash tests/run_audio_test.sh` installs a separate instrumentation test APK on a connected emulator. All eight bundled files decoded successfully; background playback, mute, and pause passed; all seven effects loaded and played; win/loss/draw and local-player result mappings passed.

## November UI refresh

The home and game screens use a generated walnut tabletop with three board finishes. Preview captures are in `build/home-redesign.png`, `build/home-compact.png`, and `build/phone-board-v2.png`. The compact home layout keeps all play actions visible on a 640 × 360 dp landscape screen.

Validation: rebuilt and signature-verified APK; engine tests passed; emulator checks passed for extra turns, local-player handoff, saved-game resume, Expert animated response, all three board choices, and board preference persistence after force-stop. Home layouts were visually inspected at normal and compact sizes. Physical-device testing remains outstanding.

Phone UX refinement: removed the game footer, reduced game margins, applied visible system-bar/cutout insets, corrected difficulty-card baseline alignment, reduced dialog typography, and enlarged pieces. The board now adapts to both available width and height; hit testing uses the same transforms.

The full-board phone layout was verified on the Small Phone emulator at its native 720 × 1280 resolution (320 dpi, landscape). UI smoke checks passed for the new coordinate mapping, extra turns, two-player handoff, saved-game resume, and Expert animated replies.

Choose **Pebbles per pocket** on the home page to start new games with 1–8 pebbles in each pocket (default: 4). The choice is remembered; an existing saved game keeps its original count.
