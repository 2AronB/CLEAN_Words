# Privacy statement (draft)

Status: draft written by an agent on 2026-12-05 for owner review. It is not
approved or published. The app and game names are still the working names
(R-007); replace them when the original names are chosen. The effective date
is a placeholder.

Each statement below is tied to what the code showed on 2026-12-05 (see
"Evidence" at the end). Re-check them before release if dependencies,
permissions or storage change.

---

## CLEAN Words privacy statement

Effective date: _to be set at release_

CLEAN Words is a set of offline word puzzles. It does not collect, send or
sell any information about you.

**What the app does not do**

- No accounts or sign-in.
- No ads, analytics, crash reporting or tracking of any kind.
- No internet access. The app does not request the Android internet
  permission, so it cannot send or receive data over the network. All puzzles,
  word lists and daily puzzles are built into the app.
- No access to your contacts, location, camera, microphone, photos or files.

**What stays on your device**

To let you continue games and see your history, the app saves these on your
phone only:

- your puzzles, guesses, progress, scores and play history;
- your settings, such as the Home layout and game order.

This information is stored in the app's private storage. Other apps cannot
read it. It is excluded from Android cloud backup and from device-to-device
transfer, so it is not copied to Google or to a new phone. Uninstalling the
app, or clearing its storage in Android settings, deletes it permanently.

**Children**

The app collects no personal information from anyone, including children.

**Changes**

If a future version changes any of this, this statement will be updated
before that version is released, and the change will be described in the
release notes.

**Contact**

For privacy questions, email Clean and Clear Apps at
[cleanandclearapps@gmail.com](mailto:cleanandclearapps@gmail.com).

---

## Evidence (for maintainers, not part of the published text)

Checked on 2026-12-05 by reading source; no device or merged-manifest check.

| Claim | Where it comes from |
| --- | --- |
| No network permission | `app/src/main/AndroidManifest.xml` declares no `uses-permission` |
| No ads/analytics/crash SDKs | `app/build.gradle.kts` runtime dependencies are only Compose BOM, activity-compose, Compose UI, foundation and Material 3 |
| Saved data | `MainActivity.kt`: `filesDir/play-library` (game saves) and SharedPreferences `app-settings` (`core/AppPreferences.kt`) |
| No cloud backup or transfer | Manifest `allowBackup="false"`, `fullBackupContent="false"`; `res/xml/data_extraction_rules.xml` excludes every domain for cloud backup and device transfer |
| Content is bundled | PRODUCT R-015; generators and word lists live in `app/src/main` |

Unverified: the merged release manifest (library manifests could add
permissions; AndroidX profileinstaller normally adds only a receiver guarded
by `android.permission.DUMP`, not a user permission). Check
`app/build/intermediates/merged_manifest` or the Play Console permission list
after the release build exists.

For a Play listing, the Data safety form answers would be: no data collected,
no data shared. The owner will publish the finalized statement on the shared
GitHub Pages site, `2AronB.github.io`, and use its public page URL in the
store listing.
