# CLEAN Words

An offline Android word-game suite with six games, daily and additional puzzles,
local history, and per-game scores and trends.

## Run

Open this folder in Android Studio, let the approved Android/Compose dependencies
resolve, and run the `app` configuration. Minimum Android 8 (API 26), compile and
target API 36. No runtime Internet permission, accounts, ads or analytics.

Windows command-line example (process-local environment only):

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
$env:ANDROID_HOME = 'C:\Users\Kayli\AppData\Local\Android\Sdk'
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
```

Configure your own SDK path through Android Studio or ignored `local.properties`;
do not commit personal paths. The wrapper is Gradle 9.3.1, Android Gradle Plugin
9.1.1 with built-in Kotlin, Compose plugin 2.2.10 and Compose BOM 2026.02.01.
The installed Android Studio JBR 25 successfully builds this checkout. Build-time
dependencies may need downloading; the installed app works without a connection.

With a disposable emulator running, use `tools/test-emulator.ps1 -Serial emulator-5554`
for Android checks. It rejects physical-device serials and explicitly targets
the emulator, even with a phone connected. Tests use isolated cache files and
test app attempts; do not run against player data. Never clear player storage
to resolve a bug. Avoid unfiltered connectedAndroidTest with personal devices
connected. Actual checks/results: [VERIFICATION](docs/VERIFICATION.md).

## What is included

tWordle, Connektions, Speling Bee, Stranded, Crossita and Word Steps generate puzzles on the
device from finite content banks. Dailies change at 6 a.m. local phone time. Started
dailies remain in the calendar and additional attempts have their own history.

Speling Bee scores your first ten accepted words against the best ten common words
on the board. Every valid word helps reach the separate goal. End puzzle saves
the result and reveals the remaining words. Scores & trends shows each game's
recent results with daily and additional play in separate views. Personal history
preserves the original boards and recorded scores. Recovery is local to the app.

## License and content

CLEAN Words' own app code is licensed under the [MIT License](LICENSE).
Third-party content retains its existing terms. The tWordle answer list and
Speling Bee common-word list derived from wordfreq 3.1.1 remain under
[CC BY-SA 4.0](app/src/main/assets/credits/CC-BY-SA-4.0.txt).
See the bundled [wordfreq attribution](app/src/main/assets/credits/WORDFREQ-NOTICE.md).

ENABLE is public domain, compiled by Alan Beale, M. Cooper and contributors.
Exact file, source README and public-domain notice are bundled under
`app/src/main/assets/dictionaries/`; source SHA-256 is
`3f16130220645692ed49c7134e24a18504c2ca55b3c012f7290e3e77c63b1a89`.
Offline credits identify its use. See each game's `CONTENT.md` for transformations,
authorship and quality limits. Do not assume a license for third-party content
merely because it is downloadable or its surrounding code is open source.

Wordfreq and WordNet contributed evidence for the new tWordle selection and Bee
common-word scoring. Bundled notices and licenses are under
`app/src/main/assets/credits/`. Preparation and verification are documented with
the [tWordle bank](app/src/main/java/dev/clean/words/generators/wordish/README.md),
[Bee common words](app/src/main/java/dev/clean/words/generators/bee/COMMON-WORDS.md),
and [Stranded pilot](app/src/main/java/dev/clean/words/generators/strands/REPORT.md).

Start future work at [CONTINUE](docs/CONTINUE.md), [CONTRACT](docs/CONTRACT.md),
[TODO](docs/TODO.md) and [FUTURE-DEVELOPMENT](docs/FUTURE-DEVELOPMENT.md). Agent
packages have isolated ownership and closure checks; primary owns integration.
PRODUCT contains approved intent; future TODOs do not authorize their own scope.
