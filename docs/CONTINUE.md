# Speling Bee post-score hint — delivered 2026-11-05

Owner authorized a hint for a longer common word only after both scored milestones.
Use the frozen common list on common-word scoring boards. Reveal one longest
unfound word per attempt with alphabetical ties. Keep it in saved state without
submitting it. Offline build and lint passed. All 200 JVM tests and seven Bee
Android cases passed across the regression run and a focused rerun after a test
scroll correction. Existing emulator save bytes matched after the code 8 to 9
update. See [verification](VERIFICATION.md).

APK `artifacts/CLEAN-Words-bee-hint-debug.apk`, 0.8.1-bee-hint / versionCode 9.
SHA-256 `f6faa99e7b9d046572d75a842c1cdd9270e6dd2329185734f8d7475dfcba8b26`.
Exact next action: install in place and open a common-word scoring puzzle. Record
the opening and reach the word goal, then tap **Show hint** beside Shuffle. The
[phone check](MANUAL-ACCEPTANCE.md) remains open.

# Play controls, clue challenge and Word Steps — 2026-11-05

Owner prioritized challenge and play controls over calendar navigation. Authorized
Bee outer-letter shuffle, tWordle green-position locks, moderately indirect Crossita
clues and one offline algorithmically generated game. The new game is Word Steps,
a five-letter ladder with a shortest-path target and an optional next-step hint.
Bee shuffle rearranges the six outer tiles and keeps the draft. tWordle locks are
stored with each attempt and stay across guesses. New Crossita boards have 788
revised clues for the same 394 answers. Word Steps qualifies 9,499 pairs using a
graph of the existing tWordle answer list. Existing scores, puzzle snapshots and
offline requirements apply.

199 JVM tests and offline assembly/lint passed. Code 7 to 8 and final code 8
reinstall on offline project emulator 5556 both retained the exact save bytes.
APK `artifacts/CLEAN-Words-word-steps-debug.apk`, 0.8.0-word-steps / versionCode 8.
SHA-256 `0838f35743febd5f73116b4cf50deb3f2e8d1e9d2274f9993b7655e9c9058cde`.
See [verification](VERIFICATION.md) for Android checks. Exact next action: install
over the previous version, start **Another puzzle** in Crossita, and play Word
Steps and the two controls in the [phone batch](MANUAL-ACCEPTANCE.md). Difficulty,
device comfort and clue fairness need player feedback. Calendar work is deferred.

# Scores and replayability update — delivered 2026-11-05

Owner authorized implementation and integration, prioritized Speling Bee End,
common-word scoring and better score/trend presentation. Owner selected first ten
common words against the best ten common words on the same board. Every accepted
word still advances the existing goal and earns ordinary points. Confirming End
closes the attempt and reveals missed words after saving both local copies.
Prior rules, found words and achieved results survive. Scores & trends shows
game-specific recent results by play mode. All five games now generate offline.
tWordle has 2,406 selected answers. Stranded has 20 themes and 201 answer sets.

189 JVM and 16 Android tests passed. Offline builds/lint and bank checks passed.
Android tests used an in-place update from version code 6 on project emulator
5556 and verified the existing save hash before and after installation. See
[verification](VERIFICATION.md) for the tested scope. No physical phone targeted.

APK `artifacts/CLEAN-Words-scores-debug.apk`, 0.7.0-scores / versionCode 7.
SHA-256 `53fde1221fe23f88dce2fa02adb022b2c04a0d392cb9ebf0ba8403a09a9aca64`.
Exact next action: install the APK as an update and choose **Another puzzle** in
Speling Bee and Stranded. Batch the [phone checks](MANUAL-ACCEPTANCE.md). Actual
phone comfort, overnight use, and word/theme fairness still need feedback.
Follow-up scoping checked the calendar navigation, save lane and content reports.
The first proposed code slice is keeping the selected date/month when returning
from a saved daily. Reproduce it from a previous month on the project emulator
before changing navigation. The other slices cover long-history save timing,
Connektions category variety, and player calibration. See [TODO](TODO.md).
The follow-up was a source and documentation review. Preserve staged source
evidence and older test APKs.

# Prior improvement review — 2026-11-05 (historical)

Planning review only. No app code was authorized by this review or newly verified.
Checked the live generation adapters, product requirements, latest APK and staged
tWordle review. Four games generate offline. Stranded still cycles ten starters.
The staged tWordle bank applies the owner's review decisions and proposes 2,406
answers versus 1,387 live. See the [staging handoff](../content-staging/wordish-review/HANDOFF.md)
in the local workspace. Runtime integration and player difficulty calibration remain open.

Exact next action: update in place with artifacts/CLEAN-Words-crossword-debug.apk
and use Another puzzle to play fresh boards on the target phone. Batch the latest
[manual checks](MANUAL-ACCEPTANCE.md) against that single APK. Record unfair clues,
alternate groups, surprising word decisions, input issues and overnight resume.
The first proposed code slice is a versioned tWordle answer-bank update with the
existing guess list, old saves and offline credits preserved. The largest proposed
feature slice is a reviewed Stranded theme bank with a bounded full-cover generator.
Difficulty choices should follow player feedback, starting with tWordle additional
play. Daily difficulty overrides and variant rules are open decisions.

# Crossita X1 integrated and verified — 2026-10-26

Owner requested CROSSWORD.md coding AND integration, larger than fixed 5×5,
with assumptions resolved autonomously and feedback afterwards (D-028). Complete.
New Crossita daily/additional starts use varied 7×7 crossing search: 16 layouts,
10–12 clues instead of six, and an original 394-answer/788-clue finite AI pilot.
Internal 5×5 generation also qualified; no size/difficulty selector or calibrated
rating is claimed. No new dependencies, permissions, network/service, storage
schema or global settings. Four games now generate; Stranded still uses starters.

Primary adapted live dimensions, numbering, check indices and rendering, explicit
worker/policy/signature adapter, Help/credits/hub and versionCode 6 /
0.6.0-crossword. Bounded generator/content and independent-check agents closed.
Old dimensionless 25-cell snapshots remain 5×5; existing daily snapshots always
win. Rapid/paste input, backward Delete, auto-clue advance without Check and both
keyboards retain F1 semantics. Exact dimensions/clues/fill/source/profile pins
are frozen before durable opening. Latest 100 fills are excluded regardless of
changed clues; previous exact clues are forbidden; older answer/clue reuse is
softly reduced. Existing daily seeds ignore additional-play history.

Final 182 JVM tests pass; source --check and independent 32-mask fill smoke pass.
Three 100-seed qualification runs: 5×5 gives 81 distinct fills, 7×7 gives 90,
and rolling-history 7×7 gives 100, with no failures. Fifteen layouts per size
were sampled. Counts/rejections/timings: [generator report](../app/src/main/java/dev/clean/words/generators/crossword/REPORT.md)
and [raw qualification](../tools/generation/crossword/qualification.txt). Independent AI editorial reading
covered all 394 clue pairs; zero human reviews. Four-letter/long-answer coverage
and paraphrased variants remain corpus limits, not infinite novelty.
Offline builds and final lint pass (0 errors/1 prior SDK warning). Offline
emulator-5556 update from code 5 via install -r, no data clear: final Android
15/15 pass in 157.662 seconds. Covers four generated UI flows, actual typing/
paste/DEL/built-in Q, recreation, high-index checks/crossing edits, completed
generated save/restart and legacy daily/history. Initial suite 14/15 had an
offscreen generation-label test assertion; test now scrolls it into view.
Focused flow 1/1 and final full 15/15 pass. Both keyboard screenshots inspected:
artifacts/crossword-generated-board.png and artifacts/crossword-phone.png.

APK: artifacts/CLEAN-Words-crossword-debug.apk (12,772,546 bytes).
SHA256: 1dafbcaf847ed56fa8372f80c539b7bf15581bfb2bc877e2b1924669b7849130.
Same signing cert as prior updates; packaged JSON matches pinned source hash.
Delivered APK equals tested built bytes. No physical phone targeted or player
storage reset. Preserve unrelated content-staging/, tools/wordish-review/ and
untracked user gradle/gradle-daemon-jvm.properties. Source checkpoint is saved
with this handoff; project emulator is shut down after verification.

Exact next action: install APK as an update without clearing data, choose Crossita
→ Another puzzle for 7×7 immediately (existing daily can remain 5×5), then batch
MANUAL-ACCEPTANCE X1. Human clue fairness/desired challenge/familiarity, actual
phone/large-text/touch/input/motion and long-lived overnight use remain unverified.
No power-loss/incomplete-start-rollback/device-loss guarantee; separate clean-device
first installation was not rerun. Older checkpoints below are historical.

# Continue CLEAN Words

## Connektions C2 integrated and verified — 2026-10-26

Owner first authorized "Next slice", then "Work through the remaining slices
then integrate." This now authorizes qualification and Connections-only app
integration/delivery; do not repeat the scope approval question. Primary owns
module implementation, input conversion, shared integration and coordinated builds.
Slice 2 code is implemented: pure bounded decoy-first composer, canonical typed
bank/profile pins, all-recorded partition checks, complete snapshots and explicit
failure/cancel results. Standalone checkpoint 799ab22 used TEST-ONLY pilot Kotlin
without board fixtures and passed 169 JVM tests (15 new focused composer tests).
Independent test author supplied positive/negative tests; final independent code
review was unavailable when that agent reached its usage limit. Primary reviews.
Keep existing rules, runtime flows, saves, Wordish staging and user Gradle file.
Qualification complete: 200 seeds -> 198 semantic boards; rolling-100 sequence
of 200 -> 200 boards; zero failures, nine used categories/four decoy pairs, zero
human reviews. All 400 outputs independently checked against modeled partitions.
Runtime bank compiled without fixture boards; explicit worker/policy/signature
adapter, honest credits/home/hub disclosure and version 0.5.0-connections/code 5
implemented. All 171 JVM tests/builds/lint pass (0 errors/1 prior SDK warning).
Offline update from Bee code 4 installed on project emulator-5556; no data clear.
Final full Android suite passes 14/14 in 175.357 seconds on offline emulator-5556,
including all three generated games through real UI, repeated wrong-set behavior,
solved-group/recreation/disk retention, legacy daily precedence and save-failure
retry. Screenshot artifacts/connections-generated-board.png inspected. Earlier
emulator launcher ANR/test-harness failures and their fixes remain documented in
VERIFICATION; no production game rule was changed to satisfy tests.
APK artifacts/CLEAN-Words-connections-debug.apk
has SHA256 69cb6d6399fd1ac803ebfb4f83ada3cf75cc67c7e92177cf4f5e14d897e29f9c;
same signing cert as Bee code 4; exact built/delivered bytes verified equal.
No physical phone was targeted, and no player storage was cleared. Final source
checkpoint includes all completed slices; preserve unrelated Wordish staging/
tools and untracked user Gradle JVM file. Test emulator is shut down at handoff.
Exact next action: install this APK as an update without clearing data, choose
Another puzzle in Connektions (existing daily retains its old snapshot), then
batch MANUAL-ACCEPTANCE C2. Human ambiguity/fairness/difficulty/actual-phone/
large-text/input/motion review stays open. Separate clean-device first install
was not rerun; fresh test-library sessions and an actual code-4 update passed.
Stranded/Crossita generators remain unbuilt; do not claim all-five generation.

## Connections slice 1 complete — 2026-10-26

Owner authorized slice 1 only: inspect staging, prepare 20-category pilot inputs,
known board examples, validation and module contract. No Kotlin generator or app
integration code is authorized or verified by this slice. Development-only input
validation is within scope. Owner prefers decoy-first composition: choose two
tempting partial relationships, then complete four intended groups around them.
Target two distinct plausible three-of-four decoys; preserve four-mistake rules,
frozen snapshots and all saves. No Connections staging delivery was present.
Original AI-authored pilot is in tools/generation/connections/pilot.json, outside
runtime assets. 20 intended categories (121 member records), five decoy relations
(30 members), two complete board examples. Both have two three-member decoys and
one full partition under the recorded model; compound fixture enumerates eight
candidate quartets including FIREWORK overlap. Twelve categories are not yet used
in fixtures. The wider content prompt's five-board/120-category targets are NOT
met or claimed. No human reviews or calibrated difficulty; all content AI draft.
Bounded read-only agent reviewed snapshot mapping and examples; primary applied
safer KNEE/SAUCEPAN substitutions. Preserve unrelated Wordish staging/tools and
Gradle JVM file. No app code, runtime assets, saves or dependencies changed.

Checks: node tools/generation/connections/author-pilot.mjs and
node tools/generation/connections/validate.mjs --self-test pass. Eight validator
checks include competing partition rejection; report has zero errors. API/input/
novelty/snapshot contract: app/src/main/java/dev/clean/words/generators/connections/
README.md and INTEGRATION.md. Exact next action when slice 2 is authorized: read
those files, implement the pure bounded decoy-first Kotlin composer against the
pilot, focused reproduction/cancellation/rejection/exclusion tests, then stop at
the standalone module checkpoint. Slice 3 real-bank 200-seed qualification and
slices 4–5 Connections-only integration/delivery remain later scope. No Kotlin
generator, multi-seed evaluation, Android build or device checks in slice 1.

## Active Bee opening integration — 2026-10-26

Owner requests all approved Bee changes integrated. In this chat the owner now
explicitly chose: "Activate scoring now without an additional ratio filter".
This supersedes the previous scored-generation gate. Preserve full ENABLE
acceptance and existing familiar inputs; do not silently apply the optional AI
supplement or the rejected 60% floor. New daily/extra puzzles will use opening10
v3 with ratio 0 and a pinned owner-approval version; legacy v1/v2 snapshots stay.
Primary owns shared milestone/resume/history/validation/adapters/Android tests.
Bee module delivery is available; no other agent is editing Bee paths. Wordish
review staging and the untracked Gradle JVM file are unrelated: preserve them.
Integration is implemented: new daily/extra v3, both shared milestones on
home/hub/history/calendar, prior resume until both finish, ordered-state/revision
guards and recovery-only invalid saves. No schema, numeric-score overload or
extra timestamp. Old daily v1/v2 stays unchanged; Another puzzle starts v3 now.
154 JVM tests pass; 1,000 active v3 seeds give 719 identities/266 sets, zero failures.
Offline builds/lint pass (0 errors/1 prior warning); full 13-test Android run on
explicit offline project-local emulator-5556 passes in 143.351 seconds. Exact APK
smoke, screenshot and artifact details are recorded in VERIFICATION. Physical
phone was not targeted. Wordish review staging/Gradle user file remain untouched.
Earlier prompt preparation had no code authorized or verified; current B1 scope
and activation are explicitly approved in D-025. Human score fairness, phone input,
layout/accessibility and familiarity remain provisional/unverified. No new SDK,
dependency/permission/service/global setting or public release.
Exact next action: install the Bee-opening update as an update without clearing
data; try Another puzzle for scoring immediately, and batch B1 manual acceptance.
Optional familiarity supplement remains review-only; no extra ratio filter is
pending before activation. Older checkpoints below are historical.

B1 APK: artifacts/CLEAN-Words-bee-opening-debug.apk, 0.4.0-bee-opening/code 4.
SHA256 b7b955eb1bb0b7d41a22f2c8d22a5967c9becd7b570c1928560055c7bcc5978d.
Same signer verified; final compact-card UI smoke passes 1/1 in 30.218 seconds.
Install as update; no uninstall/clear. Human phone/fairness is still pending.
Project-local emulator-5556 was shut down after testing. Reports/screenshots and
AVD files are retained under ignored artifacts/. Personal phone was untouched.

Updated: 2026-10-25. Current checkpoint: G1 Wordish/Bee generation integrated and
verified; five-game generation conversion remains partial. Older checkpoints below
are historical; use this section and PRODUCT G1 for current scope.

## Active generated-play task — 2026-10-25

Owner explicitly requested WORDISH.md -> BEE.md -> INTEGRATION.md (D-023).
Those two module implementations and shared integration are authorized/completed.
Earlier prompt preparation had no generator code authorized or verified; at this
task's entry unfinished Wordish files had not been verified. Do not repeat that
approval question. Other module prompts are not automatically authorized.

tWordle: 1,387 original AI editorial answer candidates; unchanged 8,636 ENABLE
guesses/six-guess rules. Bee: 98,144-word source index and 3,636 AI familiarity
candidates; 1,489 qualifying set/center identities across 283 sets. Both banks have
zero human/frequency review; difficulty/goal comfort remain provisional. Bee v2
freezes all accepted words/goal count; old v1/v2 snapshots are unchanged.
Module APIs/provenance/results are in generators/wordish/ and generators/bee/.

New daily/extra starts use separate generation worker and ordered durable save
before UI opening. Daily seeds pin game, policy and local 6 a.m. puzzle date and ignore history;
extra UUID seeds exclude semantic content from latest 100 starts. Existing daily
snapshots always win. Loading/cancel/retry/exhaustion/source errors are honest;
normal cancellation/failed-save retry purge active/recovery copies. Incomplete
or failed rollback still requires keep-open/retry; process death at that point
is not guaranteed. No durable start journal, silent starter fallback, new variant,
dependency/permission/service/network/global-setting change or public app release.

Missing: Connections/Strands/Crossword generator handoffs. Their labeled 10-starter
cycles remain functional; do not claim all-five generated closure. Preserve all
old player snapshots and the owner's display names (D-022). Untracked user
gradle/gradle-daemon-jvm.properties remains unchanged/un-staged.

Checks: 114 JVM tests pass; build/test APK/lint pass (0 errors/1 prior target 36
warning). Two real-source 1,000-seed reports; both preprocessing --check pass.
Android 8/8 pass on offline emulator-5554 update install (64.115 seconds) and offline
fresh project-local emulator-5556 first install (69.8 seconds), without clearing data.
Final strengthened suite also passes 8/8 (67.246 seconds), including calendar
reopen/recreation; generated-board screenshots inspected. Details: VERIFICATION.
Final delivered APK smoke also passes (1/1, 19.126 seconds); packaged source bytes
and unchanged signing certificate verified after LF input normalization. Physical phone
not targeted. Human fairness/Bee goal-length/input/motion/text/accessibility and
actual overnight/clock-zone interruption acceptance remain open.

APK artifacts/CLEAN-Words-generation-debug.apk, 0.3.0-generation/code 3; same signer
verified against prior APK. SHA256 1834f5e87f8da21e6930f09e5cc8efd9516dec3e50448df8bde540043a0eade1.
Verified implementation commit 28d3f3f is pushed to origin/main. Only the
pre-existing untracked Gradle JVM file remains outside committed work. Fresh
project-local test emulator-5556 was shut down after the tests; screenshots/logs
and disposable AVD files are retained under ignored artifacts/. No physical
phone or its storage was used.
Exact next action: install this APK as an update without clearing data and batch
MANUAL-ACCEPTANCE for generated tWordle/Bee and old history. To complete all-five
generation later, obtain the other three module deliveries under their separate task scope, inspect
their real APIs/contracts, then extend the explicit adapters/tests/credits. Do
not implement undocumented variants or the whole backlog automatically.

## Prior checkpoints (historical)


## Display-name update — 2026-10-25

D-022: tWordle, Speling Bee, Stranded and Crossita are the exact owner-requested
names. Connektions unchanged. Module titles and offline credits updated; Android
UI selectors, PRODUCT and manual checklist aligned. Internal IDs, content and
saved snapshots unchanged. This small presentation change was handled locally.
Offline assembleDebug and compileDebugAndroidTestKotlin pass; git diff --check
passes. Device/emulator UI tests were not rerun for this rename.
APK: artifacts/CLEAN-Words-names-debug.apk (same versionCode 2; install as update).
SHA256: 6067a8e66451ec3ef0670ec43dd8ec0ca70f37c6961585a88cffe1e9b1f5fad6.
Next: install this APK as an update without clearing data; review names on home,
game headers, Help and calendar alongside the existing F1 manual acceptance.
Previous F1 artifact below predates this rename. No new dependencies or permissions.

## Authority and constraints

S1 approved in D-017; initial phone feedback authorizes F1 in D-019/FEEDBACK-01.
Routine bug fixes, standard approved Android/Compose build dependencies, bounded
agents and Git pushes to https://github.com/2AronB/CLEAN_Words until release are
authorized. Do not request that permission again. No ads/tracking/accounts/runtime
internet, new services/permissions/dependencies, personal/global settings changes
or public app release. Preserve player data, old puzzle snapshots and score policy.
Future corpus/variant/difficulty tasks do not authorize their own implementation.

## Current implementation

Five games, ten starter records each. Local 6 a.m. daily/extra play, save/history and
calendar with previous-puzzle resume persist. F1 adds strong pastel palettes,
entry/reveal/selection/result animation and ordered Clear/Enter/Delete controls.
Wordish tiles/keys use green/yellow/gray strongest evidence; keys remain selectable.
Bee has actual honeycomb, unified new word-count goal, all-word per-length bars
and a single found list. New v2 records dispatch bee-wordcount-v2; old v1 saved
puzzles/history keep original rules. Triangle/square other-letter modes are not
implemented, only reusable geometry. Strands draws paths, tests that alternate
routes leave a full remaining cover, and distinguishes impossible from bounded
search exhaustion. Undo remains for older accepted routes.
Crossword has immediate buffered input, auto next unfinished clue without Check,
Backspace navigation, default built-in keyboard and optional phone keyboard with
IME-aware board sizing. Ten boards still share one figure-eight-like template; multiple
patterns/sizes and clue-bank generation are proposed, not built.

Games are keyed by attempt ID for local buffers. AppSession updates UI immediately
and writes complete snapshots through an ordered background worker; failures stop
queued writes until retry and keep latest memory. onStop drains up to 1500 ms. Atomic
checksummed files/last-good copy/future-schema blocking remain. No data reset.
No promise of device-loss/reinstall backup or retaining an edit during power loss.

## Verified and artifact

85 JVM tests pass; four Android tests pass on explicitly selected emulator-5554
with Wi-Fi/data disabled (last run 46.038 seconds). Includes all 50 records solved/saved,
five actual boards/Help/recreation, permissions/credits and real crossword rapid
phone input/paste/DEL with disk retention and no implicit Check. Build succeeds;
lint zero errors/one target SDK 36 warning. Honeycomb and phone-keyboard screenshot
QA inspected locally. Full detail: VERIFICATION. Physical phone not automated.
Artifact: artifacts/CLEAN-Words-F1-debug.apk, 0.2.0-f1/versionCode 2. Install as update;
never uninstall/clear player data. Hash in VERIFICATION. Implementation commit
44994c2 pushed to origin/main; test emulator shut down at handoff. Physical phone
untouched. Only the pre-existing untracked Gradle JVM file remains outside Git.

Use tools/test-emulator.ps1 with explicit emulator serial, not unfiltered connected
Android tests: a physical phone may be connected. User's untracked
'gradle/gradle-daemon-jvm.properties' predates F1 and was not changed/staged.

## Parallel development and next action

Latest user request: prompts to convert each game into generated play. Prepared
docs/agent-prompts/generation/ with COMMON, five isolated module prompts and one
primary INTEGRATION prompt. This preparing chat changed Markdown only; no generator
code/build/data conversion was executed or authorized by requesting prompts.
When the user pastes a prompt as an implementation task, that authorizes its
bounded scope. Five pure module deliveries require primary runtime integration;
do not call them completed app conversion before daily/extra flows actually use
them. Existing F1 bug-fix authority remains; future generators are not automatic.

Primary owns core/shared UI/build/integration; game agents own isolated folders.
CONTRACT and FEEDBACK-01 apply. Ready-to-paste concurrent Connections task:
docs/agent-prompts/CONNECTIONS-CONTENT.md. It owns only content-staging/connections/
and tools/connections-staging/, starts 20 categories/5 boards then targets 120/30,
validates modeled decoys/unique partitions and never ingests drafts into production.
No Connections corpus expansion is claimed. CROSSWORD-EXPANSION proposes varied
patterns, answer/sense/multiple-clue records and separate clue/answer cooldowns.
FUTURE-DEVELOPMENT has updated versioned difficulty/calibration/generator proposals.

Next: user/wife reviews new phone APK for input comfort, motion/pastels, word-length
bars and route behavior; run MANUAL-ACCEPTANCE in one batch. Fix F1 regressions
within existing authority. Larger collections, six-board Wordish, selectable
calibrated difficulty and final release acceptance remain open.

Reusable starter templates were improved earlier only in development/
PROJECT-AGENTS-TEMPLATE.md (STARTER-IMPROVEMENTS); no global settings changed.
Original starter snapshots retained. App code/framework choices are project-local.
