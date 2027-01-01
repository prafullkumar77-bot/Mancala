# Mancala Offline for Android

A native landscape Kalah game for Android 7.0 and newer. Play against Easy or Expert, or share a board with a second player. The game saves each completed move locally. Rules and Settings pause play, and Continue game restores the board. The app includes three wood finishes, adjustable starting stone counts, accessible pit buttons, music and sound controls.

## Google Play updates

After the game gains focus, Google Play checks for an eligible immediate update.
Players can dismiss the prompt for 24 hours per version. Gameplay remains
available offline. Accepted updates resume when the game regains focus.

## Release

The signed bundle, store artwork, listing, policy and release instructions are in [release](release/PLAY-CONSOLE.md). The public policy is available in Settings and on the [privacy website](https://trivia-and-tests.web.app/mancala/privacy/). See [audio credits](AUDIO_CREDITS.md) for bundled sound licenses.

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

## Tests

```sh
mkdir -p build/test-classes
javac --release 8 -d build/test-classes app/src/main/java/com/offline/mancala/Game.java tests/GameTest.java
java -cp build/test-classes com.offline.mancala.GameTest
```

Run the UI smoke tests against an installed release or development build. For the instrumentation suites, install the development APK signed with the same local key as the test APK; these suites access internal Java members by name. Start MainActivity on a dedicated English-language device with default preferences. The UI tests exercise local saves and start new games.

```sh
python3 tests/ui_smoke.py
python3 tests/settings_smoke.py
bash tests/run_audio_test.sh
```
