# Sensitive-word blocklist — 2026-12-05

Code change (Token Burner mission, pre-release checklist item). New
`core/SensitiveWords.kt` (sensitive-words-v1, AI-drafted, owner review pending)
is applied only when new puzzles are generated: tWordle never picks a blocked
answer (draws unchanged, so other seeds keep their answers) and new Bee boards
never accept, require or reveal blocked words. Saved puzzles keep their frozen
words, so old saves load unchanged. New `SensitiveWordsTest` scans ENABLE, the
Bee index and the tWordle bank. Not verified by the agent: Gradle could not run
in its sandbox; the burner runs `:app:testDebugUnitTest` before pushing. The Bee
seed-0 pin changed 205 -> 204 accepted words (COON removed).
Next action: owner skims the lists in `SensitiveWords.kt` and says what to add
or unblock.

# Privacy draft and credits review — 2026-12-05

Documentation-only task. No application code was authorized, changed or
verified. Added [PRIVACY.md](PRIVACY.md) (draft privacy statement, not
approved or published; contact and date are placeholders) and
[CREDITS-REVIEW.md](CREDITS-REVIEW.md) (credits screen checked against the
bundled notices). Main gap found: AndroidX/Compose/Material 3 are credited
but no Apache 2.0 licence text is bundled. Checks: source reading and a link
check of the new docs; no build or device check. Unresolved: owner approval of
the privacy text and of the suggested credits fixes; the licence and CC BY-SA
question below still stands. Exact next action: owner reviews both documents
and approves or rejects the credits fixes in CREDITS-REVIEW.md.

# Pre-release review — 2026-11-19

Documentation-only task. No application code was authorized or verified in this
pass. An outsider review of the working tree found 213 JVM tests and lint passing
(run offline on 2026-11-19); Android instrumented tests and devices were not run.
The owner approved turning the findings into a checklist: see
[Pre-release checklist](TODO.md#pre-release-checklist--2026-11-19). The items are
proposals and need owner approval before implementation. Unresolved: release
channel, final game names (R-007), licence and the CC BY-SA question for derived
word lists. The earlier uncommitted work was committed and pushed to origin/main
on 2026-11-19 (head 1ae84f2); the app shell and all six games are one commit
because they did not compile separately. Local backup branch backup-pre-squash
holds the pre-squash history; `gradle/gradle-daemon-jvm.properties` stays
untracked. Final tree: 213 JVM tests and lint pass; Android tests not rerun.
Exact next action: owner picks the release channel and names. Older checkpoints
below are unchanged.

# Shared design preferences captured — 2026-11-16

Owner requested a flexible account of aesthetic likes and dislikes in the parent
folder. Created [DESIGN-PREFERENCES.md](../../DESIGN-PREFERENCES.md), drawing on
Words feedback/product/decisions, Stretch palette feedback and Sensors trust goals.
It separates recorded examples from inferred dislikes and broader impressions;
it adds no suite-wide design rules or project feature scope. Parent-folder write
was approved through the scoped filesystem review. Existing changes were retained.
No application code was authorized or verified for this documentation-only task.
Checked the new document's relative source links and this handoff link locally;
no application build was needed. The synthesis has not yet received owner review.
Exact next action: use the note as design context and refine it with owner feedback;
Words device acceptance remains as recorded below.

# tWordle screen fit and loss reveal — 2026-11-15

Owner authorized a bounded fix for primary tWordle gameplay on shorter phones
and a visible solution after failure. The play area now gives tWordle finite
remaining height. The board adapts around keyboard/actions and feedback, with
side-by-side input in short landscape. Narrower action padding keeps the labels
on one line at tested larger text. Failed games show the frozen answer, including
reopened failures. Existing rules, guesses, locks and save formats are preserved.
No dependencies, permissions or services were added. Chrome was not accessed.

Offline app/test APK assembly, all 213 JVM tests and lint passed. Final focused
Android layout/loss checks passed (2 tests): compact/normal portrait, landscape,
1.5× text, rejection feedback and sixth-wrong-guess/reopened failure. Screenshots
were visually checked. The six-game navigation/recreation check also passed
before the final padding-only tweak. A version-23 in-place emulator reinstall
retained both save hashes; the initial version-22 update was not hash-qualified.
Cold-emulator System UI/launcher timeouts and test assertion fixes are documented
in [verification](VERIFICATION.md#twordle-screen-fit-and-loss-reveal--2026-11-15).

APK: `artifacts/CLEAN-Words-wordle-fit-debug.apk`, versionCode 23,
SHA-256 `29a52e3a536ef415e22580d4cfb8be17af07af05b4bfd59ffb1b9bfefcd8b996`.
The signing certificate matches version 22. Phone layout, TalkBack, dark-mode
appearance, extremely short windows and text scales beyond 1.5× remain unverified;
the full Android suite was not rerun. Existing broader phone checks remain open.
Exact next action: install this APK in place on both phones without clearing data
and run the [tWordle check](MANUAL-ACCEPTANCE.md#twordle-compact-phone-check--2026-11-15),
including loss, history reopen and original saved guesses/locks.

# Speling Bee menu polish — 2026-11-08

Speling Bee now uses the shared compact menu. Daily and Extra are the main
choices, with a dated shortcut for an older unfinished Daily and direct links
to Extra history, Calendar, Scores & trends, and Help. The play screen and
Help show scoring details. The menu uses the existing saved progress to decide
between Play, Continue, and View result.

Offline app and test APK assembly passed. The offline project emulator updated
from versionCode 21 to 22 with both save files matching their pre-update hashes.
The focused Android Bee history and score test passed. The menu, Help and a
resumed Daily were visually checked. See
[verification](VERIFICATION.md#speling-bee-menu-polish--2026-11-08).
APK `artifacts/CLEAN-Words-bee-menu-debug.apk`, versionCode 22, SHA-256
`b48ffadb8317f6622be242b8a6be1a3c55e8d9560f4c4eeb39825a33a1cc63d2`.
Exact next action is to install this APK in place on the S24 and run the
[Bee menu check](MANUAL-ACCEPTANCE.md#speling-bee-menu-phone-check).
The Home and broader puzzle polish phone checks also remain open.

# Home polish — 2026-11-08

The owner requested a quieter main screen and clever game descriptions. Home
keeps a short date and shows one playful line per game. Started dailies use
compact calendar marks with spoken labels. Calendar and Scores sit side by
side. Help and each game's menu carry the detailed rules and progress. The
saved Home order and visibility still control the list.

Offline debug APK assembly, 213 JVM tests and both focused Android tests
passed. The project emulator updated from versionCode 20 to 21 with both
save files matching their pre-update hashes. The default-size Home screenshot
fits all six cards and both shortcuts. See [verification](VERIFICATION.md#home-polish--2026-11-08).
APK
`artifacts/CLEAN-Words-home-polish-debug.apk`, versionCode 21, SHA-256
`9eca179038158f110fdec12f7190eebd177e11dfa956d331bf93dfeaf2cfaf0e`.
Exact next action is to install this APK in place on the S24 and run the
[Home phone check](MANUAL-ACCEPTANCE.md#home-polish-phone-check), then the
[puzzle polish checklist](MANUAL-ACCEPTANCE.md#puzzle-polish-phone-check).

# Puzzle polish — 2026-11-08

The owner asked to use Speling Bee as the reference for quieter play screens.
All play headers now include Daily or Extra on the title. tWordle, Connektions
and Stranded have large Daily and Extra choices and compact navigation.
tWordle letters and tiles are larger. Connektions tiles are taller and fit
their labels, with muted violet and rose hearts in dark mode. New Connektions
starts mix one or two wordplay groups with direct groups and retain two modeled
decoys. New Stranded starts are 8×6. New Crossita boards use 14 more open 7×7
masks with two or three six- or seven-letter slots. Its compact clues omit the
letter counts. Word Steps stacks the route in scrollable tile rows. Settings
includes CLEAN philosophy.

Scores now show tWordle's horizontal guess distribution, win rate and dated
average; Connektions outcomes, groups found and no-mistake solves; Crossita
outcomes and typing effort; and Word Steps route efficiency. Crossita's typing
ratio uses solves with complete counts and still includes older attempts in
the outcome totals. Existing frozen boards and progress keep their original
rules and contents. See [product requirements](PRODUCT.md#puzzle-polish--2026-11-08).

Offline app and test APK assembly, 213 JVM tests and lint passed. The offline
project emulator updated from versionCode 19 to 20 with both save files matching
their prior hashes. All four focused Android checks passed across the initial
run and a Settings retry after a cold System UI timeout.
See [verification](VERIFICATION.md#puzzle-polish--2026-11-08).
APK `artifacts/CLEAN-Words-puzzle-polish-debug.apk`, versionCode 20, SHA-256
`c5b4835fae7523706b15a3c39fb54629fa915b17461490e407ce0b4a3e3412e5`.
Pending owner checks are in the [polish checklist](MANUAL-ACCEPTANCE.md#puzzle-polish-phone-check).
The [follow-up queue](TODO.md#follow-ups-from-puzzle-polish--2026-11-08) holds
2x wordle, 6ordle, Stranded's optional listed-word mode and Crossita clue review.
Exact next action is to install this APK in place on the S24 and run the
polish checklist, including the Connektions fairness sample.

# Galaxy S24 update diagnosis — 2026-11-08

The owner reported a blocked update on the S24. Local APK inspection confirmed
that the score-guide artifact is `dev.clean.words` versionCode 19, matches its
recorded SHA-256, and shares the signing certificate of versions 17 and 18
and the generic `Words-debug.apk` (versionCode 10). The recorded emulator
update from 18 to 19 preserved both saves. This diagnostic changed no app code.

Android Studio showed the S24 as unavailable in the device selector. The owner
reconnected the phone and reported a successful push. The connection type,
installed build and on-phone save retention were not independently checked.
Exact next action: run the Speling Bee phone checklist below.

# Speling Bee score guide — 2026-11-08

The owner requested a quicker explanation of the opening and a tappable
word goal. The card separates the opening percent, progress and 100%
benchmark from the goal. The goal popup shows the size of the board's
familiar list and its rounded-up 70% target. Any accepted word counts.
The separate common list still sets the opening benchmark; no score,
target, saved board or scoring rule changed. Older boards explain their
original benchmarks and points goals where applicable.

Offline app and test APK assembly passed. Both focused Android tests
passed, including the board-specific goal popup. The offline in-place
update preserved both save files. See [verification](VERIFICATION.md).
APK
`artifacts/CLEAN-Words-bee-score-guide-debug.apk`, versionCode 19.
SHA-256 `bbe2ca2b79729c1ff3d8d9696c65a9c4822b6fea1090773e85a6aac914523d8d`.
Exact next action: install in place on the target phone, play the first ten
answers and tap the underlined Word goal. Use the
[Bee checklist](MANUAL-ACCEPTANCE.md#speling-bee-opening-and-hint-phone-check).
Phone appearance and accessibility remain open.

# Speling Bee play layout — 2026-11-08

The owner requested a simpler Bee play screen. The title includes Daily or
Extra without the previous brand and mode lines. One card shows the opening,
word goal and points. The word field sits above the hive, which grows from
292 dp to 321 dp when it fits. Clear, Enter and Delete sit immediately below
the hive; Shuffle and Show hint are lower. End remains below the controls.
The layout keeps the existing rules, drafts, scores and history.

Offline app and test APK assembly passed. The offline version 17 to 18
update preserved both save files. Both focused Android tests passed, and
Daily and Extra screenshots were checked. See [verification](VERIFICATION.md).
APK
`artifacts/CLEAN-Words-bee-layout-debug.apk`, versionCode 18.
SHA-256 `641dcd83ba119eafac02fa0c6d10bbbba7674f81ace915796a67c3edd1878304`.
Exact next action: install it in place and check the new order and keyboard
fit on the target phone using the [Bee checklist](MANUAL-ACCEPTANCE.md#speling-bee-opening-and-hint-phone-check).
Physical phone verification remains open.

# Speling Bee button colors — 2026-11-08

The owner requested a non-tile color for Shuffle letters and a color cue when
Show hint unlocks. Shuffle uses teal. Show hint uses a gray fill while locked
and purple after both milestones, with a spoken state description. It still
opens the explanation while locked. This is a presentation change only.

Offline app and test APK assembly passed. The version 16 to 17 emulator
update preserved both save files byte for byte. Both light-theme button
states and their hint popups were verified on the emulator. Dark-theme
appearance, TalkBack and the physical phone remain unverified. APK
`artifacts/CLEAN-Words-bee-buttons-debug.apk`, versionCode 17.
SHA-256 `ef52f018b29d9a0e2cb15da73dea70e2785f3a56acaa271e8e33ee433e309c95`.
Exact next action: install in place on the target phone and check the button
colors and hint in the [phone checklist](MANUAL-ACCEPTANCE.md#speling-bee-opening-and-hint-phone-check).

# Speling Bee feedback and three-letter hint — 2026-11-08

The owner requested concise clear-on-rejection feedback, removal of the center
caption and rule line, End below the word goal, and an on-tap hint popup. The
hint now saves the three-letter run shared by the most unfound accepted words
and shows its current count. It unlocks after the same two milestones. The
earlier full-word hint is retained in old saves, and those players can get
the new hint. Scoring, existing board content, and offline behavior are unchanged.
See D-033.

Offline build, lint and all 211 JVM tests passed. Installing version 16 over
version 15 on the offline project emulator kept both save files byte for byte.
All seven focused Android tests passed. See [verification](VERIFICATION.md).
APK `artifacts/CLEAN-Words-bee-hints-debug.apk`, versionCode 16.
SHA-256 `79a50af2ac44a579940e44e3562fe2306ee931bf71a932351cf3365904e1fdd7`.
Exact next action: install in place on the target phone and run the
[opening and hint check](MANUAL-ACCEPTANCE.md#speling-bee-opening-and-hint-phone-check).
Phone use remains unverified.

# Speling Bee opening corrected — 2026-11-08

The owner clarified that the first ten accepted answers should be scored
against the board's best ten common words. D-032 supersedes D-029's
common-only numerator. The score locks on the tenth distinct accepted word
and can exceed 100%. Live unrecorded v4 openings use their saved submission
order under v5. The original board, draft, goal and dates stay intact, as do
previously recorded scores and ended history. The hint still needs both
milestones. Offline operation and existing content banks are unchanged.

Offline build, lint and all 210 JVM tests passed. The offline emulator
accepted the version 14 to 15 update and both existing save files matched
byte for byte. Five Android session tests and both focused UI tests passed.
See [verification](VERIFICATION.md#speling-bee-opening-correction--2026-11-08).

APK `artifacts/CLEAN-Words-bee-opening-fix-debug.apk`, versionCode 15.
SHA-256 `8eef6460d0b6b7cf7a2bd60d230c1510ee25ba7a3e1432e6869402a587dc1a2c`.
Exact next action: install it in place on the target phone and run the
[opening and hint check](MANUAL-ACCEPTANCE.md#speling-bee-opening-and-hint-phone-check).
The target phone has not been updated or tested.

# Gemini tWordle word review benchmark — 2026-11-07

The owner authorized a blind word review pilot. Gemini returned valid
decisions for 48 borderline words with hidden owner labels. Its 11 flags
all matched exclusions, but it missed 13 of the 24 exclusions. It kept all
24 Includes and had 65% keep precision. Overall agreement was 35/48 versus
29/48 for the simple frequency rule. See [method and results](../tools/gemini-benchmark/WORD-REVIEW-RESULTS.md).

One isolated API request and zero tool calls. Only sampled words and evidence
bands were sent. No app implementation or bank change was authorized or
verified in this pilot. Exact next action if evaluating routine use is to
time a fresh flag-prioritized review against ordinary review on a representative
batch. Broad precision and actual savings remain unverified.

# Gemini tWordle difficulty benchmark — 2026-11-07

The owner asked whether Gemini could judge tWordle difficulty more reliably.
It picked the harder simulated answer in 14/24 pairs versus 15/24 for the
staged difficulty heuristic. All 24 picks were valid TSV. One submitted
prompt resulted in two API calls after an unavailable shell tool attempt.
An independent reference verified all 144 sampled solver outcomes and all
48 neighbor counts. See [method and results](../tools/gemini-benchmark/WORDLE-RESULTS.md).

This evaluated one solver and three similar openings. Human difficulty and
word-review accuracy remain unverified. No app implementation was authorized
or verified by this experiment. Exact next action for difficulty calibration
is to compare the staged scores with tWordle play on the target phone. The
separate held-out word triage results are above.

# Gemini authoring benchmark — 2026-11-07

The owner authorized a bounded Gemini trial and supplied the existing isolated
launcher. One Gemini 3.5 Flash-Lite request drafted 60 Crossita clues for 30
fixed answer/sense pairs. All 60 passed local mechanical checks; editorial
review kept 6/60 as written, with 0/30 complete pairs, below the 54/60 and
26/30 pilot targets. See the [benchmark and rubric](../tools/gemini-benchmark/README.md)
and [scored results](../tools/gemini-benchmark/RESULTS.md).

This was authoring evaluation only. No app implementation or APK was changed or
verified, and no clues were imported. Actual time/token savings, player fairness,
and Gemini's word-review accuracy remain unverified. Keep runtime and saves
offline. Do not send private source, the full dictionary, or the existing
puzzle catalog without owner approval.

The tWordle triage benchmark is recorded above. The phone checks below remain
open.

# Larger Words launcher tiles — 2026-11-06

The owner requested larger tiles. The grid now spans about 90% of the
transparent icon canvas in both directions, with the lower-right corner open.
Offline debug assembly passed and AAPT2 confirmed the smaller vector viewport.
APK `artifacts/Words-larger-icon-debug.apk`, versionCode 14.
SHA-256 `fc48a36cd9efd5486ab5ec95fb63b2490f376037886699613bed2f641d344250`.
Next, install in place and check the size on the target phone launcher.
Launcher masking and appearance on the phone remain unverified.

# Word Steps solve screen — 2026-11-06

Owner requested a highlight on the last correct letter and a comparison with
the fastest route. The solved screen highlights the letter changed on the final
move and shows the saved route beside a shortest route by step count. Both are
derived from the frozen puzzle and route, including when reopening a past solve.
Offline assembly and all 209 JVM tests passed. Emulator install preserved the
prior save file byte for byte. The focused Android flow passed in 90.148 seconds
and the solved screenshot confirmed the final-letter highlight and both routes.

APK `artifacts/CLEAN-Words-word-steps-results-debug.apk`, versionCode 14, SHA-256
`3e2028244534adf462bba53969935f3b474fb7a5f652a1076388e421e696a41a`.
Exact next action: install the APK in place and use the
[Word Steps phone check](MANUAL-ACCEPTANCE.md). Phone layout and TalkBack remain open.

# Home Settings — 2026-11-06

The owner requested a Settings button, theme choices, a configurable home
layout, app reset, and a place for dictionary licenses. D-031 records the
authorized scope. Theme and layout choices are saved separately from play.
Hidden home cards keep their history and scores. The Credits & licenses screen
uses the bundled notices. Confirmed reset uses Android's own-app data clear,
which closes Words and removes local progress, recovery copies, and settings.

Offline assembly, lint, and 209 JVM tests passed. A disposable Android emulator
verified the version 12 to 13 update retained both synthetic save files byte for
byte. The focused Settings and six-game navigation tests passed. Cancel
preserved the saves. Confirm closed Words and removed both saves and preferences
before reopening with defaults.
See [verification](VERIFICATION.md).

APK `artifacts/CLEAN-Words-settings-debug.apk`, 0.10.0-settings, versionCode 13.
SHA-256 `840aedf6d30f7823803cb7759083299f71ea6845d6ddaf34c78e2615ba0ca82b`.
Exact next action is to install it in place and run the
[Settings phone checks](MANUAL-ACCEPTANCE.md). Phone rendering, larger text,
TalkBack, and older Android versions remain unverified.

# Connektions compact rows and hearts — 2026-11-06

The owner requested solved rows the same height as the original tiles and one
heart per mistake left. Solved and revealed groups fit their heading and words
in one tile-height row. Movement and word explanation popups remain available.
TalkBack receives the number of mistakes left. The offline build and 208 JVM
tests passed. The emulator update preserved the existing save bytes. The focused
Android play test passed, and its screenshot shows the compact solved row with
three hearts after one distinct mistake.

APK `artifacts/CLEAN-Words-connektions-debug.apk`, versionCode 12. SHA-256
`e5b062ca7600d3ad1472069b11de2307aee86fcadcb53f6cea7e46b4bd755287`.
Exact next action: install in place and check solved rows and the heart counter
in the [phone checklist](MANUAL-ACCEPTANCE.md). Check large-text fit on the phone.

# tWordle draft color cues — 2026-11-06

Draft tiles use orange when prior feedback confirms a letter belongs in the
word and rules it out at the current position. Red marks a letter ruled out
entirely. Evidence comes from submitted guesses. A gray duplicate can rule out
its column while a green or yellow copy keeps the letter classified as present.
The cues are advisory and include screen-reader descriptions.

Offline assembly and the JVM suite passed, including two focused tests. The
version 11 APK `artifacts/CLEAN-Words-wordle-cues-debug.apk` uses the same signer
as version 10. SHA-256 `28e6a6d5a89ed360399be4b74b7dd32ec31917f4b1c39a7aeaf55bf5f565c300`.
Exact next action: install in place and check both colors and locks with the
[phone checklist](MANUAL-ACCEPTANCE.md). Color appearance and TalkBack on device
remain unverified for this build.

# Words launcher icon selected and built — 2026-11-06

The owner chose option A. The launcher uses a transparent vector with green,
yellow and blue tiles, a W in the green tile and an open lower-right corner.
Offline debug assembly passed. AAPT2 confirmed the Words label and the new
drawable in the version 10 APK. The earlier branding work below is historical.

APK `artifacts/Words-debug.apk`, 0.9.0-play-controls / versionCode 10.
SHA-256 `6424610fdfba3abd0d3b483c46071ba70502d42d77f13cdfa3459310884d7b6e`.
Next, install in place on the target phone and check the icon and name in the
launcher alongside the pending play-controls phone checks. Actual launcher
masking and rendering on the phone remain unverified.

# Words launcher name and icon options — 2026-11-06

The owner authorized the Android display name Words and requested icon concepts.
The manifest sets the new name. Three previews in the ignored local file
`artifacts/words-icon-options.png` include a pastel recolor of the existing Android
pencil. The launcher still uses the existing icon while the owner chooses.
The offline debug build passed against the version 9 baseline plus the manifest
edit, isolated from concurrent working-tree changes. The packaged manifest
reports Words. The APK is `artifacts/Words-label-v9-debug.apk`. Phone
verification is pending.
The owner chose the crossword corner for refinement and requested a transparent
background. Compared the open corner with a peach pencil in the lower right in
`artifacts/words-crossword-icon-options.png`, including small light and dark
previews. Inspected both mockups. This follow-up only changed previews and this
handoff. Next, choose the pencil treatment, then implement and verify the icon
and label on the target phone. The challenge review below remains open.

# Cleaner play and new controls — 2026-11-06

Owner authorized the six-game play update. Word Steps uses a built-in keyboard,
immediate letter attempts and exact dead-end detection over the frozen word graph.
Bee uses whole displayed percentages and puts scoring explanations in Help.
tWordle uses larger letters and color cues with accessible descriptions.
Connektions animates solved tiles, shows repeated guesses before Enter and puts
explanations behind solved or revealed words. Its content includes 24 categories
and caps compound groups at two per board. Stranded uses circular tiles and two
hint stages at ten points each. Crossita adds unfinished-clue arrows, a compact
clue list and eight layouts with longer entries. Preserve old saves and offline play.

The offline build and 206 JVM tests passed. The emulator updated from version 9
with exact save bytes preserved. APK `artifacts/CLEAN-Words-play-controls-debug.apk`,
0.9.0-play-controls / versionCode 10, SHA-256
`b7ed6c033164f13261b09c744a5742774f985209d8b7a5ad3bf304fd1ec2b359`.
Exact next action: install it in place on the target phone and run the gameplay
batch in [MANUAL-ACCEPTANCE](MANUAL-ACCEPTANCE.md). Check timing and touch comfort,
large text, the new hint flows, and clue fairness. Emulator checks are tracked
in [VERIFICATION](VERIFICATION.md).

# Next improvements scoped — 2026-11-06

Documentation review only. No new app implementation was authorized or verified
in this pass. The [ranked queue](TODO.md) prioritizes difficulty calibration,
small aids for stalls, Connektions variety, and long-history save measurements.
Exact next action: use the existing version 9 APK and run the challenge sample
in [MANUAL-ACCEPTANCE](MANUAL-ACCEPTANCE.md) on the target phone. Clue fairness,
the right additional-play levels, and any need for a Crossita reveal remain open.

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
