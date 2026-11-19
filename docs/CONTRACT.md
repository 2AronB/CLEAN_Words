## tWordle bounded play area — 2026-11-15

The shared play container gives tWordle bounded remaining height without page
scrolling. Its board consumes the space left by input and feedback. Short wide
windows place input beside the board. Terminal text derives from the existing
WordishRules result and frozen puzzle; no new state or save migration is needed.
GameActions accepts optional content padding; tWordle uses narrow horizontal
padding for larger text while other games retain the existing default.

## Puzzle polish and Crossita typing effort — 2026-11-08

The header derives Daily or Extra from the attempt mode. The shared menus
and score screens use the existing game IDs, date boundaries and save lanes.
Crossita stores an optional `lettersTyped` count in the same state snapshot as
its grid. Each applied A–Z entry counts, including overwrites and letters in
an IME paste. Erasing, Check and cursor moves add nothing. A preexisting
`cells` grid without a count keeps its unknown typing history. Stats include
those attempts in outcome counts and use fully tracked solves for the typing
percentage. Layout and selection pins apply only to new puzzles. All starts
continue to validate and save a full frozen puzzle before opening.

## Home Settings — 2026-11-06

Store theme, ordered game IDs and hidden game IDs separately from the play
library. Unknown IDs are ignored and newly registered games appear at the end.
Home visibility affects home cards only. Scores and calendar read the same
full library and registry. Credits and Settings remain accessible if saves
cannot load. Only the player's explicit Reset app confirmation invokes Android's
own-app data clear. Save, recovery, and generation errors continue to preserve
the existing library.

## Play controls, Crossita and Word Steps — 2026-11-05

Bee outer tile order is presentation state. Only the position of the six outer
tiles changes. tWordle saves optional column locks and supports drafts with
internal holes as well as legacy uppercase prefixes. A lock is valid only when
a submitted guess proves that column green. Both controls keep the original
game and puzzle IDs. Crossita changes the bank pin for new starts and retains
the saved clue text of every started board.

Word Steps uses the existing offline generation and save lanes, with recent
exclusion keyed by the unordered endpoint pair. Each snapshot pins endpoints,
par and the original vocabulary and suggestion policy. Future vocabulary changes
must preserve the pinned bank for existing attempts. In game history, the step
count measures the final route and the hint flag records whether a hint was used.

## Speling Bee input and hint extension — 2026-11-08

A rejected submission clears only the draft and writes a short message.
Common-word scoring attempts can append an optional `hintRun` after both
milestones. Select it from the frozen accepted vocabulary minus found words,
by descending number of distinct matching words and then alphabetical order.
Retain the run and derive the remaining match count from current found words.
Existing `hintWord` entries are read and retained, but the new popup does not
reveal the old answer. Players with an old hint can get one run. The save
format, puzzle revisions and scoring rules are unchanged.

## Speling Bee opening correction — 2026-11-08

`bee-common-opening10-v5` uses the same frozen benchmark and ordered state as
v4. The numerator is the points from the first ten accepted submissions; the
denominator is the best ten common words' points. Scores can exceed 100%.
On load, valid v4 attempts with neither a recorded opening nor an End
confirmation switch to v5 in memory. A normal save persists the revision.
Keep the word order, draft, board contents, goals and timestamps. Recorded v4
scores and ended attempts retain v4 semantics. Hints require both milestones
under the attempt's scoring revision. Older v1–v3 dispatch is unchanged.

## Scores and replayability extension — 2026-11-05

Bee `bee-common-opening10-v4` snapshots freeze accepted, goal and common word
sets separately, plus the best-ten benchmark and common-list version/hash. The
append-only state still stores all accepted submissions in order. The v4 opening
filters that order to the first ten common words. v3 still uses the first ten
accepted words. `ended=true` in the state map is terminal for every Bee revision.
End preserves accepted order and any achieved result, clears the draft, blocks
further edits and removes the puzzle from unfinished resume. The save lane writes
the ended snapshot to active and last-good copies before enabling the reveal.
No file format bump. The stats page derives its values from existing snapshots.

Stranded uses the same daily seed and extra exclusion/save lane as the other games.
Its semantic identity sorts the answers, so layout and route changes do not count
as new content. Old starters are still valid snapshots. New boards include theme,
grid, exact paths, and source and policy pins. tWordle's revised selection changes
future content pins. The `enable-five-v1` guess policy remains valid for old saves.

## Crossita X1 extension — 2026-10-26

Primary owns live crossword rules/UI/core adapter. Generator/content agent owns
only generators/crossword, associated assets/tools/tests; check agent owns new
crossword dimension tests and existing input/session Android regressions.
PuzzleRecord.data keeps grid and answer|clue lines. New width,height are explicit;
absent dimensions decode25 cells as 5×5. Both must parse/match supported5/7 sizes.
Cursor/cells/checked/assisted state and results keep their existing semantics.
New7×7 starts use the existing generation worker/save-before-open, preserving
legacy daily precedence and frozen saves. Never infer size by square root or
reinterpret saved answers from the current bank. API/version pins and actual
qualification live in generators/crossword. No concurrent live input owner exists
in this task; primary is authorized to adapt it by the owner request D-028.

# S1 game integration contract v1

## Connektions generation extension C2 — 2026-10-26

OfflinePuzzleGeneration now adapts the module-local ConnectionsGenerator from
its compiled pinned bank. Policy includes generator/selection/bank versions,
JSON and canonical typed hashes, two-decoy target and search limits. Preparation
and generation stay on the existing worker; no game/UI/storage schema changes.
Current PuzzleRecord group fields retain stable tile indices. Snapshots add
source/profile/review pins, intended senses, two exact-three decoy contexts and
tested quartets. Rules remain four distinct wrong sets. Existing daily snapshots
win; additional exclusions derive the same semantic group/member partition for
legacy and generated boards. Failure/cancellation uses existing coordinator/save
rollback behavior. No implicit starter fallback. Stranded/Crossita remain starters.
Module API/limits/qualification: generators/connections/README and REPORT.

## Bee opening integration — 2026-10-26

Owner approved activation without an additional familiarity-ratio filter. New
Bee snapshots use bee-opening10-v3, full accepted vocabulary, existing familiar
inputs and pinned ratio 0 / owner-no-ratio-filter-2026-10-26-v1. The optional AI
supplement stays review-only. Prior saved daily content always wins.

Shared AttemptPresentation derives opening progress and resume need from frozen
BeeOpening APIs. GameResult.status/completedAt mean word-goal completion only;
score/maxScore stay null for v3. No new timestamp/schema is required. Both opening
recorded and word goal reached are needed to remove v3 from prior-puzzle resume.
History/calendar/home/hub show the milestones separately. Invalid v3 content/state
is visible for recovery and cannot replace saved state/results. Legacy semantics
and snapshots are unchanged. Primary owns this adapter, shared UI and app tests.

## Generated-start extension G1 — 2026-10-25

Wordish/Bee profiles/results remain module-local. Core OfflinePuzzleGeneration
explicitly adapts GenerationRequest to Ready(full PuzzleRecord), Unavailable or
Cancelled. No universal dictionary/runtime plugin system. Module API/input pins:
generators/<game>/INTEGRATION.md. Primary owns core/shared UI; live game rules/UI
need no generator changes. Stranded/Crossita retain labeled ten-record starters;
Connections is extended by C2 above.

GenerationCoordinator prepares/generates on a separate worker and suppresses
canceled/superseded callbacks. AppSession owns existing-daily lookup, pinned
game/profile/source/date seed identity, extra UUIDs and latest 100 semantic-content
exclusions. Daily generation has no history inputs. Resume always uses snapshots.
Generated starts use AttemptRules.createSnapshot, bypassing create's legacy
starter selector (retained for fixtures/explicit starter use).

Staged starts block new starts/edits. OrderedLibraryWriter saves full content
before opening, rechecks token/date on acknowledgement and compensates canceled
writes with baseline twice (active/recovery copies). Failure retains baseline
memory and blocks starts until retry, also purging both copies. Never reset storage.
Incomplete/failed rollback follows keep-open/retry constraints; no process-death
or power-loss journal guarantee. Future versions can alter new outputs only;
never reinterpret old accepted lists, targets, answers, scores or completion.

Wordish remains single-five/six guesses/enable-five-v1. Bee remains frozen
bee-wordcount-v2, complete accepted/familiar sets and equal word-count credit.
No new difficulty/variant UI. Generation types do not replace GameModule below.

F1 refinement: parent wraps Play in key(attempt.id). Games with fast input keep an
immediate local reducer/buffer before emitting full replacement state, so stale
parent recomposition cannot drop key events. Never key such buffers only by the
reused puzzle record across attempts. Shared saving is ordered off-main; no game
may perform disk IO. New rule policies get new puzzle revisions and retain legacy
snapshot dispatch. See FEEDBACK-01 for active UI/control/compatibility requirements.

Implementation authorized 2026-10-25 with TEN distinct original puzzles per game.
All packages use Kotlin dev.clean.words. Shared code lives in core/ and ui/;
game agents own only games/<game>/ and corresponding test package. Primary owns
Gradle, manifest, core, app navigation/history/storage and docs integration.

Shared types are defined in core/GameModule.kt. Do not modify them without
coordination. PuzzleRecord contains stable id, revision, display title and a
game-specific Map<String,String> data snapshot. Each game owns how it encodes
its records; no shared universal dictionary. Persist the whole snapshot.

GameModule exposes id/title/description, puzzles, result(puzzle,state),
validate(puzzle), and composable Play(puzzle,state,enabled,onChange). Play receives
an immutable Map<String,String> and must emit a complete replacement map on
each meaningful edit. No file/network access inside games. Result is pure and
deterministic and returns IN_PROGRESS/COMPLETED/FAILED plus summary, optional
score/maxScore and assisted flag. COMPLETED must not revert just because Bee
continues earning points. App retains completion timestamp after first completion.
enabled=false is read-only history; do not emit mutations. App owns save failures,
history and common controls. Game input uses full-width responsive controls;
include text/symbol feedback beyond color. Import Compose RowScope/ColumnScope
layout extensions as required. Avoid dependencies beyond approved Compose set.

Each game has object <Name>Game : GameModule. Agent file naming must avoid shared
top-level helper conflicts (use private helpers). Public pure engine functions
and content validation should be unit-tested without an Android runtime. UI
can use Compose/Foundation/Material3; no Android JSON in pure engines.

Validation returns a list of errors, empty when valid. Validate all ten records
and provenance; fixtures may be original authored content, not licensed corpus
claims. Store content origins/review caveats in your game folder's CONTENT.md.
Expose no fake difficulty score or nonexistent hint action. S1 standard only;
future difficulty/variants documented in FUTURE-DEVELOPMENT.md.

Shared UI helpers in ui/GameUi.kt: GameMessage(text), LetterKey(label,onClick,
enabled=true,selected=false), GamePanel { ... }. Their use is optional. Agents
can create their own game-local controls. Core files exist before assignment.

Assignments close with ten actual structurally checked puzzles, playable board,
rules/invalid-input tests, map-state restore test and a report of tests actually
run. Primary integration validates whole app/build/repository and offline state.
No screen appearance, difficulty/fairness or process-death acceptance is claimed
from engine tests alone. Ask parent to change shared files rather than racing.
