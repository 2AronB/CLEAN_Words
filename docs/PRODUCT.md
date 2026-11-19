## tWordle screen fit and loss reveal — 2026-11-15

Owner requirement: primary gameplay, including Enter, stays visible on shorter
phones. Size the six-row board from the actual remaining play area after safe
insets, header, notices and input controls. Use side-by-side board and input in
short landscape windows. Keep keyboard and Clear, Enter, Delete visible when
rejection feedback appears. Tile letters adapt to their available dimensions.
Show the frozen answer after six incorrect guesses, including reopened failures.
Existing guesses, locks, rules, results and save formats remain unchanged.

## Speling Bee menu polish — 2026-11-08

Speling Bee uses the same compact menu as tWordle, Connektions and Stranded.
Daily and Extra are the main choices, with a dated resume shortcut when an
older Daily is unfinished. Extra history, Calendar, Scores & trends, and
Help stay on the menu. The opening score and word goal are explained in Help
and shown on the board.

## Home polish — 2026-11-08

Home has one title, a short date, and six compact game cards. Each card pairs
the game name with a playful line about how it works. Started dailies show
the same status marks used by the calendar, with spoken status labels. Game
menus and Help hold the detailed rules and progress. Calendar and Scores sit
side by side. Settings still controls which cards appear and in what order.

## Puzzle polish — 2026-11-08

- Play titles put **Daily** or **Extra** beside the game name in one header.
  Help stays a tap away. The tWordle, Connektions and Stranded menus use large
  Daily and Extra cards with compact history, calendar and score links.
- tWordle uses taller rows and larger letters. Connektions has taller tiles,
  fits each label to its tile and uses muted violet tiles with rose hearts in
  dark mode. New Stranded boards use eight rows and six columns with larger
  letters. Previously started boards retain their saved layouts and answers.
- Crossita gives more space to long answers in new 7×7 boards. Blocked squares
  recede into the background. Clues are compact and omit the letter count.
  Word Steps stacks its route in scrollable letter rows and highlights each
  changed letter. A solve still compares the player's route with a shortest one.
- tWordle shows a horizontal solve histogram, win rate over finished puzzles,
  and a date plot averaging guesses across up to seven dates with solves.
  Connektions shows completed versus incomplete starts, group totals for
  finished puzzles, and no-mistake solves. Crossita shows solves with and without
  Check, plus unsolved starts. Its typing percentage divides recorded entries by
  total playable squares across fully tracked solves. Retyping counts, and older
  saves without complete input history still count in the outcome histogram.
  Word Steps shows shortest-route solves, average extra moves and unassisted solves.
- Settings includes **CLEAN philosophy**. It explains why Words is ad-free,
  keeps play private and offline, and includes hints and extras without paid unlocks.

## Home Settings — 2026-11-06

- The home header opens **Settings**. **System** follows the Android theme.
  **Light** and **Dark** override it for Words. The choice is saved on device.
- **Home layout** controls each game's card visibility and order. Hidden games
  remain in Calendar & history and Scores & trends with their saved play.
  **Restore default layout** shows every game in the original order.
- **Credits & licenses** contains the bundled dictionary and content notices.
  They can be read offline.
- **Reset app** requires a separate confirmation. Android clears all local Words
  data, including progress, history, scores, recovery copies, and preferences,
  then closes the app. Reopening starts with a blank history and default settings.

## App name and icon — 2026-11-06

The Android app display name is Words. The owner wants a simple, recognizable
launcher icon using pastels from the game palette. The owner chose the crossword
corner with three pastel tiles, a transparent background and an open lower-right
corner. The green tile carries a W.

## Speling Bee feedback and three-letter hint — 2026-11-08

- A rejected or repeated guess clears the draft and names the reason in one
  short line. The play screen relies on the hive to show its center letter.
  **End puzzle** sits below the play controls and keeps its confirmation.
- The Bee play title is **Speling Bee - Daily** or **Speling Bee - Extra**.
  One card above the word field shows the opening, word goal and points.
  The card says how many opening answers count and what earns 100%.
  Tapping the underlined word goal explains the target: 70% of the
  board's familiar word list, rounded up. Every accepted word counts.
  Older points-goal boards explain their original rule instead.
  The hive below the field can grow about 10% wider than before when the
  screen allows. Clear, Enter and Delete are directly below it, followed by
  Shuffle letters and Show hint.
- On common-word scoring puzzles, **Show hint** opens a popup. Before the
  opening score and word goal are both finished, it explains what unlocks the
  hint. After that, it shows the contiguous three letters shared by the most
  unfound accepted words. Count each word once; use alphabetical order on a
  tie. One run is saved per attempt, and its count falls as the player finds
  matching words. The hint does not reveal a full answer.
- **Shuffle letters** uses a teal fill distinct from the hive tiles. **Show
  hint** stays gray until both milestones, then changes to purple. The locked
  button still opens the explanation.

## Play controls, clue challenge and Word Steps — 2026-11-05

- Speling Bee's **Shuffle letters** rearranges the outer six tiles while retaining
  the center, current entry and score.
- tWordle lets the player tap a green tile to lock its letter into that column for
  later guesses. Input, Clear and Delete act on editable slots. Tapping a locked
  tile unlocks it. Locks and in-progress guesses survive reopening the attempt.
- New Crossita clues use familiar contexts, phrases and indirect descriptions so
  crossings can help resolve them. Started puzzles keep the clue text they saved.
- Word Steps asks the player to change one letter at a time between two five-letter
  words. Each step uses the selected vocabulary. A shortest-path search qualifies
  the generated pairs at four or five steps. The player may take longer, undo a
  step or request a next-step hint. The game tracks steps and hint use and works
  offline in daily and additional play.

## Scores and replayability update — 2026-11-05

- Speling Bee offers **End puzzle**. Confirmation closes the puzzle and shows all
  remaining words by length once the local save succeeds. The player can reopen
  the reveal from history. Ending short of the goal records an unfinished goal.
  Ending after the goal keeps its original achievement date. A first-ten score
  is recorded only when all ten opening words were accepted before ending.
- Bee scores the first ten distinct accepted words as a percentage of
  the best ten common words' points on that board. The common list intersects
  editorial candidates with wordfreq 3.1.1 English Zipf ≥3.50. Each board requires
  ten qualifying benchmark words. Beating the benchmark can score over 100%.
  Every accepted word earns points and advances the independent goal. The
  2026-11-08 correction also applies to live, unrecorded common openings using
  the original submission order. Existing boards, recorded scores, and ended
  history are preserved.
- Scores & trends shows local started/solved counts and up to ten recent values
  for each game. Daily and additional play are separate. Bee's trend includes
  recorded common-word scores. Crossita labels use of Check.
- New tWordle puzzles draw from the 2,406-answer reviewed selection with the same
  accepted guesses. Stranded generates full-cover layouts from a finite pilot of
  20 original themes and 201 answer sets. Both preserve started snapshots.

## Crossita generation X1 — implemented 2026-10-26

Owner requests a larger, more involved crossword and authorizes implementation
and integration with assumptions resolved locally. New daily/additional puzzles
use varied 7×7 layouts filled offline by crossing search from an original
clue/answer pilot. This increases solve scope; it does not establish calibrated
difficulty. No new dependency/service/network/permission is approved or needed.

Preserve exact legacy 5×5 snapshots, results, letters/cursor/Check assistance and
existing daily identity. Missing dimensions mean legacy 5×5 only; new snapshots
freeze dimensions/grid/clues plus source/generator/profile pins and answer/clue
IDs. Built-in keyboard remains default; phone keyboard/paste/delete/auto-clue
advance remain supported. Only explicit Check marks errors/assistance.

New starts use existing generation worker, deterministic history-independent
daily seed, save-before-open and cancel/error/retry behavior. Additional play
avoids recent fills and immediate exact clue repetition, with older answer/clue
reuse reduced where the finite pilot permits. Exhaustion stays explicit; do not
silently relax constraints or open a starter as successful generation.

Human clue accuracy/fairness/familiarity, final desired difficulty, phone comfort
and large-text acceptance remain unverified until feedback. Four games will be
generated after X1 integration; Stranded remains a disclosed starter cycle.
Actual pilot:394 answers/788 clues, 16 layouts per size; production7×7 has 10–12 clues.
Qualification and delivery facts are recorded in VERIFICATION/CONTINUE.

# CLEAN Words product discovery

## Generated Connektions C2 — authorized 2026-10-26

Owner authorized the remaining generator slices and Connections-only integration.
New Connektions daily/additional starts use the offline decoy-first composer with
the 20-category/five-decoy original AI draft bank; four solution groups and two
distinct cross-group three-member decoys are mandatory. Every recorded relation's
four-member subsets are checked for a second full partition. Unknown human
interpretations remain outside that model; no human review or calibrated challenge
is claimed. Actual qualification used nine categories/four decoy pairings, so
category variety is limited despite 198 distinct boards across 200 seeds.

The existing generation lane/save-before-open/cancel/retry behavior applies.
Pinned game/policy/local-6-a.m.-date daily seeds ignore extra history; an existing
daily snapshot always wins. Extras exclude canonical group/member partitions
from the latest 100 starts, including old starters. Ordering/labels/versions do
not make old content novel. Bounded search failure, source errors and genuine
recent exhaustion are distinct visible failures; no silent starter fallback or
quality relaxation. Full content, category senses/explanations, source/review
pins and decoy/alternative evidence are frozen. Old rules/results/saves remain.

This gives three generated games (tWordle, Speling Bee, Connektions). Stranded
and Crossita still disclose their ten-starter cycles. Five-game generation,
120-category expansion, difficulty calibration and human phone/ambiguity review
are not complete. No new dependency/SDK/service/permission/network/global setting.
Verified checks/artifact status: VERIFICATION and CONTINUE. Earlier C1/G1 notes
below describe their historical scope.

## Connections decoy-first pilot C1 — 2026-10-26

Owner reports insufficient overlap in current Connektions. Prefer choosing two
or three words from tempting relationships first, then completing four intended
solution groups around them. Initial engineering target remains two distinct
three-member decoys spanning intended groups, with exactly three visible members
under each recorded relationship. Do not silently lower that target for a small
bank. Check all recorded candidate quartets for competing full partitions;
mechanical uniqueness does not establish human fairness. Difficulty should come
from recognizable competing meanings/phrases rather than obscure vocabulary.
Only slice 1 pilot/contract/validation is authorized here (D-026); runtime remains
the existing starter flow. Pilot facts and unverified items: CONTINUE/VERIFICATION.

## Bee opening score B1 — activated 2026-10-26

Owner requested all approved Bee changes integrated, then explicitly selected
"Activate scoring now without an additional ratio filter". This supersedes the
side-task gate and rejected 60% floor. New daily/additional Bee puzzles use
bee-opening10-v3 with full ENABLE acceptance and existing base familiarity input.
No optional AI supplement is loaded. Original base board filters remain; there
is no additional ratio rejection or narrowed accepted-word list. Cross-board
score fairness and vocabulary familiarity remain provisional.

First ten distinct accepted words earn existing points (4 letters=1, longer=length,
pangram+7). Opening score = those points / points from that frozen board's best
ten accepted words * 100, half-up to two decimal places. Before ten it is labeled
provisional; after ten the choices/score cannot change. Invalid/duplicate guesses
consume no slot. Continued words add all-word points and equal word-goal credit.
The independent completion goal remains ceil(70% of frozen familiar count).

Opening recording and word-goal completion are independent. Both must finish for
a new scored daily to leave the prior unfinished-puzzle resume flow. Home, hub,
history and calendar distinguish them; calendar stays unfinished until both are
done. completedAt still records first word-goal achievement, never tenth-word
recording. No extra stored score/timestamp or save-schema change is introduced.
Ordered submissions/edit revisions persist; malformed/stale/reordered edits are
refused without overwriting old state/results. Old v1/v2 snapshots keep their
rules and cannot acquire an inferred opening. A saved older daily wins over new
generation; Another puzzle immediately tries the new scoring mode.

Generator/source/profile/benchmark/rounding, ratio 0 and explicit owner approval
owner-no-ratio-filter-2026-10-26-v1 are pinned in seed/snapshot identity. Existing
offline/cancel/save/error policies and privacy constraints remain. Verification
and APK: VERIFICATION. Human phone/fairness acceptance remains outstanding.

## Generated-play G1 — authorized 2026-10-25

Owner requested executing WORDISH.md, BEE.md, then INTEGRATION.md. New tWordle and
Speling Bee daily/additional starts now use offline generators. This is partial
five-game generation integration: no other generator handoffs exist, so Connektions,
Stranded and Crossita retain their disclosed ten-puzzle starter cycles under
INTEGRATION's explicit partial-delivery allowance. Other module prompts are not
automatically authorized. Full MVP acceptance remains open.

- tWordle: 1,387 original AI editorial answer candidates, separate from the
  unchanged 8,636 ENABLE guesses. One board, five letters, six valid guesses;
  duplicate-letter feedback and strongest keyboard evidence stay unchanged.
- Speling Bee: a vocabulary mask index derived from the existing public-domain
  ENABLE source holds 98,144 usable words. An original 3,636-word AI editorial
  familiarity shortlist supports 1,489 qualifying set/center identities across
  283 letter sets under standard provisional filters. Sets come from familiar
  seven-distinct-letter pangrams; each request enumerates every accepted matching
  word, including repeated letters. The index is not preset finished puzzles.
  Changing letter order does not create novelty.
- Bee freezes existing `bee-wordcount-v2` schema: complete accepted/familiar lists,
  source/profile hashes, pangrams and length totals. Goal is ceil(70% of matching
  familiar count), inventory range 9–47 words. All accepted words advance the goal
  equally. Old v1/v2 snapshots/results remain unchanged; no new polygon modes.
- Both banks have zero human reviews and zero empirical frequency evidence.
  AI editorial familiarity/quality filters and difficulty are provisional; counts
  do not establish fairness or medium-plus challenge. Broad ENABLE acceptance
  includes obscure/potentially sensitive vocabulary; those words are not required
  to reach the familiar-count goal. Offline credits/notice remain available.
- Existing daily identity wins before generation. New daily seed pins game,
  generator/source/profile policy and local 6 a.m. date, with no history inputs.
  Extra play cannot change today's daily. Dates may repeat content; future policy
  versions can change new outputs. Full snapshots preserve saved content/rules.
- Extra play has independent UUID/seed identity and excludes meaningful answer
  or sorted-letter-set/center signatures from the latest 100 starts for that game,
  including old starters. Banks are finite; no endless novelty claim.
- A separate worker prepares/generates content. Loading/cancel/retry and bounded
  search/source/exhaustion errors are visible. Taps coalesce; Back, navigation,
  backgrounding and daily rollover cancel pending starts. No silent quality
  relaxation or starter fallback as generated success; saved history stays usable.
- Full new snapshots persist on the ordered save lane before opening. Normal
  cancellation restores baseline to both current and last-good copies. Failed
  saves block new starts, retain baseline memory and require keep-open/retry;
  retry purges abandoned staged content from both copies. Process death/power loss
  during incomplete/failed rollback remains unguaranteed. No durable launch
  journal, device-loss/reinstall backup or new permissions/dependencies/services.

G1 human acceptance: install versionCode 3 as an update without clearing data;
review generated vocabulary/sets and Bee goal length, phone input, motion, calendar,
old-daily continuation, interruption and text size. Six-board play, selectable
calibrated difficulty and the remaining three generators remain future scope.
Automated checks and exact remaining gaps: VERIFICATION. S1 background follows.

Status: S1 implementation authorized 2026-10-25. Owner approved the proposed S1
baseline/tooling and increased starter content to TEN puzzles per game. Full MVP
acceptance remains pending, including abundant content, variants and difficulty.

## Purpose and user

A fun, attractive Android word-game suite for the owner's wife, who enjoys the
NYT games but avoids their subscription cost. Broader audience and distribution
are undecided. She typically plays each favorite game once before bed. A session
after midnight can consume the daily puzzle she wants the following evening;
she finds the current reset behavior frustrating.

## Owner requirements

Initial playtest adds R-017–R-023 and changes new Bee presentation/completion;
see FEEDBACK-01 for the active authorized baseline/acceptance. Old records remain
historical snapshots. This supersedes conflicting original S1 UI defaults.

- R-001: Support Android. Other platforms are not required.
- R-002: All games are free; no monthly fee or ads.
- R-003: No trackers or excess permissions. Specific necessary permissions, if
  any, require a proposal and approval.
- R-004: Feel polished, fun and native, like a stock phone app.
- R-005: Each included game offers near-infinite generated puzzles or a large
  known puzzle set if generation is impractical. Quality criteria, repetition
  limits and content sourcing remain unresolved.
- R-006: Target suite includes games corresponding to Wordle, Connections,
  Spelling Bee, Strands and the mini-crossword. Other common word games remain
  optional. Owner explicitly requires all five in the MVP; a one-game MVP was
  declined. Development may use smaller slices, but the MVP is the full five.
  Scope selection does not authorize implementation.
- R-007: Development names should be humorous and excessively similar to the
  reference names, as requested by the owner. TODO before final release: review
  and replace these names. Owner-selected display names (2026-10-25): tWordle, Connektions, Speling Bee, Stranded and Crossita. The lowercase t and spelling of Speling Bee are intentional. Internal game/save IDs stay unchanged.
- R-008: Provide a daily puzzle and additional puzzles on demand for each
  included game, so completing a daily puzzle does not prevent further play.
  Daily puzzles reset at 6 a.m., selected by the owner as the time she is least
  likely to be awake. Local device time is the proposed interpretation; travel,
  clock changes and separation of results remain open.
- R-009: Puzzles must feel fair. Concrete standards for accepted words, clues,
  difficulty and ambiguous answers remain to be defined per game. Free play
  without ads and fairness are the owner's stated success conditions.
- R-010: Preserve personal play history. Which results and statistics are kept,
  daily versus additional-play treatment, retention and recovery remain open.
- R-011: Each core game should offer variety beyond the standard daily format.
  Owner gave "6-wordle" as an example. Proposed interpretation: six simultaneous
  answer boards using shared guesses; this is not yet confirmed. Specific modes
  per game and minimum variant coverage for MVP remain to be agreed.
- R-012: Reuse and adapt useful third-party material when its terms permit the
  intended use. Attribution requirements are acceptable to the owner. This is
  standing permission to select suitable reusable content within implementation
  scope, not permission to copy material with unclear or incompatible rights.
- R-013: Once any dataset is included, provide an in-app attribution screen
  identifying used datasets and their sources, licenses and required credits.
  Preserve any additional notices required by the selected licenses.
- R-014: Provide a difficulty option. Its meaning and available levels may differ
  by game. Owner's daily target is medium-plus, about 3.5/5: difficult, but she
  expects to win with effort. This is a subjective playtesting target, not a
  measured score or guaranteed win. Daily override behavior remains open; the
  proposed default is a fixed daily challenge and selectable on-demand levels.
  Do not claim levels are calibrated before evaluation. Candidate on-demand
  levels: Easy, Standard, Hard.
- R-015: Nothing in the MVP requires internet access or an account to function.
  All five games, daily/additional puzzles, variants, difficulty, progress,
  history, help and dataset credits must operate offline, including first launch
  after installation. Bundle needed content and/or generate locally; no remote
  content fetch, sign-in or server response may gate play. Installation/update
  delivery is separate from runtime functionality.
- R-016: Preserve unfinished daily puzzles in a calendar under their original
  puzzle date. Show a "Finish previous puzzle?" option below the current daily
  when unfinished earlier play exists. New daily availability must not replace
  or erase old progress. Multiple unfinished days and late-completion statistics
  follow the proposed first-slice rules below unless changed by the owner.

The owner's view about protection of game rules/names is recorded as motivation,
not a verified legal conclusion. Content and naming review remain future work.

## Success, workflows and rules

Success example: she opens the app before bed, plays the daily puzzles available
for her favorite games, and can start another puzzle when a daily one is already
complete, including after the previous night's 1 a.m. session. Unfinished daily
puzzles survive the reset and can be resumed from the calendar or the option
below today's daily. Reset time-zone/clock behavior remains to be finalized.

Personal history is required. She enjoys passively seeing friends' activity,
although many friends drop off. She does not need or want active sharing.
An in-app friend system is exploratory, not an approved requirement; the owner
has asked about the effort to operate one.
Detailed scoring and persistence rules are proposed for S1 below, not approved.

## Boundaries and deferred ideas

No implementation, assets or prototypes during discovery. No other-platform
requirement. Technology is undecided. Offline/no-account operation is required.
Backup, accessibility, device support and release channel remain open.
The MVP includes all five core games. Variant scope and other feature deferrals
remain open. Active result sharing is excluded from current scope. Additional
game types are research candidates, not approved additions to the MVP.
Passive friend activity is outside the offline MVP. Any later optional online
feature needs separate scope agreement and must not gate offline functionality.

## Acceptance

R-001 through R-016 need concrete acceptance examples as discovery resolves the
first slice. Candidate example for R-008: after completing a daily puzzle,
requesting another starts a playable additional puzzle. Whether that changes
daily stats beyond S1 is unresolved. S1 behavior and automated results are
recorded in VERIFICATION; full MVP acceptance remains incomplete. Subjective fun,
puzzle fairness and visual quality need real user acceptance.
For R-014 daily acceptance, ask the wife whether representative puzzles feel
challenging but usually achievable with effort; no numeric win-rate target has
been agreed. Bee-style "win"/completion target especially needs definition.

R-013 acceptance: every bundled dataset has a matching attribution entry,
required credit/license notices and a recorded source/version. Recommended:
credits readable offline; external links supplement rather than replace required
notices. ENABLE is included with its source notice and offline credits; actual
checks/remaining manual coverage are in VERIFICATION.

R-014 candidate acceptance: difficulty is chosen before starting an on-demand
puzzle and is recorded with its result; changing the selection does not silently
replace an unfinished puzzle or rewrite historical results. These behavior rules
are recommendations awaiting workflow agreement.

R-015 acceptance: on a fresh installation with connectivity disabled before
first launch, open each game, start/finish daily and additional puzzles, select
available variants/difficulty, read help/credits and view saved history. Close
and reopen offline and confirm persisted progress/results under the agreed
persistence rules. At the next 6 a.m. boundary, new daily puzzles are available
without downloading content. S1 offline integration and date/state invariants
pass; full visual overnight/device acceptance and future variants are unverified.

## Next open questions

1. What variants are required per game for the MVP?
2. What must history show, and how should additional puzzles affect it?
3. Is passive friend activity worth a later online feature? No service approved.
4. Confirm local time and resolve reset during unfinished play, travel/clock
   changes and missed days before finalizing daily identity rules.
5. Can editorial games use a large bundled reviewed pool to protect fairness,
   while more mechanical games generate new puzzles? This fits the initial
   fallback allowance, but a concrete content plan is still unapproved.
6. Daily target is medium-plus, about 3.5/5. Resolve whether daily difficulty can
   be overridden and how assistance/completion are recorded, especially for Bee.
7. Complete offline/no-account MVP is agreed. Resolve content exhaustion and
   repetition policy for bundled pools, plus progress/history durability.

## Proposed S1 baseline — Five-game offline playable baseline

Prepared and APPROVED 2026-10-25 by "You're good to proceed," with TEN starter
puzzles per game, future-development/difficulty planning and meaningful boundary
checks. This is an internal playable milestone across all five games, not full
MVP completion. Named S1 and its standard dependencies/build downloads are
authorized. Larger future feature slices still need their own scope approval.

### Flow and common rules

- Open a five-game home list; choose a game and its daily or additional puzzle.
  Use consistent help, Back, result and history conventions with game-specific
  boards/input. Temporary development names: tWordle, Connektions, Speling Bee,
  Stranded and Crossita; R-007 release rename remains mandatory.
- Use local device date with a 6 a.m. boundary: before 6 a.m. belongs to the prior
  calendar date. Reopening the same game/date resumes the same puzzle. Changing
  the phone clock/time zone recalculates the current date but never deletes or
  replaces saved attempts. No anti-cheating clock service.
- Calendar shows saved daily attempts and their not-finished/completed/failed
  status. Missed dates have no attempt; S1 does not supply an unplayed archive.
  Below each current daily, the resume option opens the most recent unfinished
  prior daily; calendar reaches the others. Old completion keeps the original
  puzzle date and records its actual finish time. Streaks are deferred.
- Save game progress automatically, including guesses, selected/entered letters
  and found answers. Back and normal interruption preserve progress; reopen
  restores it. Completed/failed attempts are viewable without resubmitting or
  overwriting results. Additional attempts have separate identities/history.
- Requesting another puzzle creates an additional attempt. Preserve any previous
  unfinished attempt rather than silently replacing it. S1 history permits resume
  of unfinished additional attempts. No delete/reset feature in this slice.
- Daily content selection is stable by game/date. Bundle at least ten original,
  mechanically checked puzzle records per game; extra play cycles through this
  sample pool with a visible development-content/repetition notice. Daily and
  extra puzzles may repeat content but never share mutable progress. No claim
  of abundant unique content or calibrated 3.5/5 difficulty for S1.
- Rules explain accepted words and completion. Include offline credits for any
  reused material. Invalid input gives a reason without losing prior progress.
  No accounts, ads, tracking, internet permission, online features or paid SDKs.
- History records game, daily/additional mode, puzzle identity/version/date,
  start/finish times, current status and game-specific result. Preserve puzzle
  content and rules needed to resume or interpret old attempts after updates.
  No export/import, cloud/device backup promise or cross-device recovery in S1.

### Minimum playable game rules (approved S1 defaults)

| Game | S1 behavior |
| --- | --- |
| tWordle | One five-letter answer, six valid guesses, exact/present/absent feedback with duplicate letters counted correctly. Invalid/short guesses consume no turn; win on exact answer, fail and reveal after six incorrect valid guesses. Separate accepted-guess and answer lists. |
| Connektions | Sixteen words, four groups of four. Select/deselect words and submit exactly four. Correct groups lock with explanation; four distinct incorrect submissions end the attempt and reveal groups. Repeating an incorrect group gives feedback without another penalty. |
| Speling Bee | Seven distinct letters, required center, words of four or more letters; letters reusable. Four-letter word scores 1, longer word its length, pangram adds 7. Duplicate/invalid words score nothing. S1 completion at 70% of curated familiar goal points rounded up, with other valid ENABLE words earning separate bonus points; obscure words never inflate the completion target. Each sample has a goal pangram. Goal/bonus distinction is engineering refinement D-018; full MVP completion semantics need feedback. |
| Stranded | Themed board with adjacent horizontal/vertical/diagonal letter paths, no cell reused within a word. Accept bundled theme answers including a spanning answer; found theme paths stay marked and partition the whole board. Complete when all are found. Non-theme words do not consume attempts; no hint system or timer in S1. |
| Crossita | Valid 5x5 blocked/unblocked grid, Across/Down clues, editable crossing letters and clue selection. Complete only when every answer is correct. Optional explicit Check marks incorrect entries without deleting them; corrections remain possible. No timer/penalty in S1. |

### Observable S1 acceptance

- A-S1-01 (R-001/R-006/R-015): install/open offline and complete a sample of
  each of the five actual games. Buildable screens alone do not satisfy this.
- A-S1-02 (R-008/R-016): with a partially played daily dated Oct 24 at 5:59 a.m.
  Oct 25, crossing 6 a.m. offers Oct 25 daily. Resume option/calendar restores
  the Oct 24 inputs exactly; neither attempt overwrites the other.
- A-S1-03 (R-010/R-016): exit/reopen during each game; saved guesses/entries and
  status return. Completing an old daily retains its old date. Multiple unfinished
  dates are individually resumable; completed attempts cannot create duplicate
  result records by reopening them.
- A-S1-04 (R-005/R-008): additional play remains available after daily completion;
  cycling the small sample pool is clearly disclosed and progress is separate.
- A-S1-05 (R-009): duplicate-letter tWordle scoring, invalid words, repeated Bee
  words, incorrect/repeated Connections groups, illegal Strands paths and wrong
  crossword crossings obey the stated rules without corrupting progress.
- A-S1-06 (R-012/R-013/R-015): bundled external datasets, if used, have verified
  reuse terms and matching offline credits/notices. No network permission or
  runtime service required. Original samples have provenance recorded too.
- A-S1-07 (R-004): phone acceptance covers touch input, readable feedback beyond
  color alone, Back/resume and light/dark appearance. Larger-text layout reviewed
  on device; no assertion of polished/fair final quality until the wife tries it.

Automated checks cover rules, saved-state round trips, date boundary selection,
sample structural validity and duplicate completion. Manual Android acceptance
covers installation, interruption, input, calendar and visual usability. JVM
and Android tests have run as documented in VERIFICATION; no physical-device or
wife acceptance is claimed.

### S1 blockers versus later decisions

Starting approval received, including S1 scope and dependency/tooling proposal.
Missing build packages or incompatible tools must not trigger unapproved global
installs. Actual implementation/verification status is in CONTINUE.

Approved bounded S1 defaults: local 6 a.m. date, calendar of
started puzzles only, no streaks yet, small clearly labeled repeating content,
Bee target above (with D-018 goal/bonus refinement), and fixed standard rules per
game. Final difficulty, large corpus, selected variants,
backup/recovery and release/device coverage can wait beyond S1; they remain
required work or open scope before claiming the full MVP is complete.

## Additional game candidates (research only)

Dictionary generation appears suitable for Boggle-style adjacent-letter hunts,
Wordscapes-style anagram crosswords, ordinary word searches and word ladders.
Letter Boxed-style word chains are another candidate with solver validation.
Scrabble-style solo tile play is possible but adds board scoring and opponent
design; not recommended as an early addition. These are feasibility judgments,
not selected features or verified generators. Sources and detail: GAME-OPTIONS.
