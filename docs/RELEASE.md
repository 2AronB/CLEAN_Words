# Release build

Added 2026-12-12 (Token Burner mission). Status: configured, **not yet built or
verified** — the mission sandbox could not run Gradle. See "Still to check".

## What the release build does

- `app/build.gradle.kts` has a `release` build type with R8 code shrinking and
  optimisation (`isMinifyEnabled`) and resource shrinking (`isShrinkResources`).
- Keep rules are in [`app/proguard-rules.pro`](../app/proguard-rules.pro). The
  content loaders open assets by file name and parse them with plain Kotlin, so
  they need no reflection keeps. App enums are saved to disk by name
  (`LibraryCodec`, `AppPreferences`, crossword state), so their constant names,
  `values()` and `valueOf()` are kept to keep saves readable.
- versionName stays on 0.x through testing (owner default, 12 Dec 2026); it
  becomes 1.0 only for the production Play release.

## Signing (keystore stays outside the repo)

Signing details are read from a properties file outside the repo. Gradle looks
in this order, first match wins:

1. Gradle property `cleanWordsSigning=<path>` (command line `-P...` or the
   personal `~/.gradle/gradle.properties`)
2. Environment variable `CLEAN_WORDS_SIGNING=<path>`
3. `<user home>/.clean-signing/clean-words.properties`

File contents (a relative `storeFile` is resolved next to the properties file):

```properties
storeFile=clean-words-upload.jks
storePassword=...
keyAlias=upload
keyPassword=...
```

Never commit this file or the keystore (`*.jks` and `*.keystore` are already
git-ignored). Back both up somewhere safe: losing the upload key means asking
Google Play for a key reset.

If no file is found, `assembleRelease` still builds a shrunk but **unsigned**
APK (`app/build/outputs/apk/release/app-release-unsigned.apk`), so the build can
be checked on machines without the key. A file with a missing field fails the
build with a message naming the field.

## Building

```bat
set "ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk"
set "JAVA_HOME=C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat :app:assembleRelease
.\gradlew.bat :app:bundleRelease   :: .aab for Google Play
```

## Still to check

- Run `:app:assembleRelease` once; fix any R8 "missing class" errors.
- Install the release APK on an **emulator** with existing saves and play each
  game once, to confirm shrinking did not break content loading or saves. A
  release-signed APK cannot install over a debug-signed one; use a fresh
  emulator, never clear a phone's app data.
- Check the merged release manifest for permissions added by libraries.
