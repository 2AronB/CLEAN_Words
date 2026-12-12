# Continue CLEAN Words

Updated: 2026-12-12. This file holds only the current state and the next action.
The full checkpoint log up to 2026-12-05 is in Git history (this file at commit
7eec97b). Test and emulator detail is in [VERIFICATION](VERIFICATION.md);
decisions are in [DECISIONS](DECISIONS.md).

## Current scope

No new application code is authorized or verified by this handoff. The owner
approved the [MIT License](../LICENSE) for CLEAN Words' own app code and
retained CC BY-SA 4.0 for the wordfreq-derived tWordle and Bee lists on
2026-12-12. The draft [privacy statement](PRIVACY.md) includes the public
developer contact and planned GitHub Pages host. The
[credits review](CREDITS-REVIEW.md) remains open. Items in the
[pre-release checklist](TODO.md#pre-release-checklist--2026-11-19) are proposals;
each needs owner approval before it is implemented.

## Standing authority and rules

- S1 (D-017) and F1 (D-019, [FEEDBACK-01](FEEDBACK-01.md)) are approved. Routine
  bug fixes, approved Android/Compose build dependencies, bounded agents and pushes
  to https://github.com/2AronB/CLEAN_Words until release are authorized. Do not
  ask again.
- Not approved: ads, tracking, accounts, runtime internet, new services,
  permissions or dependencies, global settings changes, public release.
- Preserve player saves, old puzzle snapshots and score rules. Never uninstall or
  clear app data to pass a check.
- Run Android tests only through `tools/test-emulator.ps1` with an explicit
  emulator serial; a physical phone may be connected.
- Leave the owner's untracked `gradle/gradle-daemon-jvm.properties`, the
  `content-staging/` folder and any local backup branches alone.

## Current state

- Six games: tWordle, Speling Bee, Connektions, Stranded, Crossita and Word
  Steps. All generate daily and extra puzzles offline, with saves, history,
  calendar, scores, Settings (theme, Home layout, credits, reset) and Help.
- Build: versionName 0.11.3-wordle-fit, versionCode 23. Local checks covered the
  MIT text, license scope, documentation links and diff. The Token Burner runs
  the JVM gate for this documentation change. Publication is still pending.
- Last verified: 213 JVM tests and lint pass (2026-11-19). Focused Android tests
  passed on the emulator for each recent change; the full Android suite was last
  run at Crossita X1 (2026-10-26).
- Latest APK: `artifacts/CLEAN-Words-wordle-fit-debug.apk`, versionCode 23,
  SHA-256 `29a52e3a536ef415e22580d4cfb8be17af07af05b4bfd59ffb1b9bfefcd8b996`.
  Install it as an update; it replaces every earlier test APK.
- All content banks are AI drafts with no human review.

## Unverified

Everything so far is emulator-only. Not yet checked on a phone: layout and touch
comfort, TalkBack, dark mode, text above 1.5×, older Android (8/9), overnight
use and clock or time-zone changes. Clue, category and theme fairness and puzzle
difficulty also need player feedback. The open phone batches are in
[MANUAL-ACCEPTANCE](MANUAL-ACCEPTANCE.md).

## Sensitive words — 2026-12-12

Implemented under the owner's 2026-12-12 rule (v1 mission approval): tagged
never-innocent words stay accepted but do not count in new Bee boards or as
Stranded bonus words. Old saves keep their rules. Unit tests written
(`SensitiveWordsTest`) but not run locally in the mission sandbox; the Token
Burner gate runs them. Not checked on a device. Details and the owner review
items are in [SENSITIVE-WORDS](SENSITIVE-WORDS.md).

## Open owner decisions

The owner chose a public Google Play listing on 2026-12-12.

0. Review the sensitive-word tag list and approve or change the proposed short
   full-block list in [SENSITIVE-WORDS](SENSITIVE-WORDS.md).

1. Original names for the app and all six games (R-007).
2. Approval of the [privacy draft](PRIVACY.md) and the suggested
   [credits fixes](CREDITS-REVIEW.md) (main gap: no Apache 2.0 licence text is
   bundled for AndroidX, Compose and Material 3).

## Exact next action

The Token Burner runs `:app:testDebugUnitTest` before landing the documentation
edits. The owner can then review [PRIVACY.md](PRIVACY.md) and
[CREDITS-REVIEW.md](CREDITS-REVIEW.md) and choose the release names. Once the
privacy statement is final, publish it on `2AronB.github.io` and use the page
URL for Google Play. On a phone, install the versionCode 23
APK in place without clearing data and run the
[tWordle check](MANUAL-ACCEPTANCE.md#twordle-compact-phone-check--2026-11-15) and
the other open batches.
