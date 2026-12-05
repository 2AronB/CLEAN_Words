# Agent work queue

## Pre-release checklist — 2026-11-19

Source: an outsider review of the working tree on 2026-11-19. Verified then:
213 JVM tests and lint pass. Everything else below is read from docs, config and
content, or is inference, and is unverified. These are proposed items, not
authorization to implement; each needs owner approval first. Release channel
(private APK, closed test or public listing) is undecided and sets how much of
this applies. R-007 and the open items under "Future packages" still apply.

### Must fix before publishing

- [ ] **Decide the release channel.** PRODUCT frames the app as a personal gift;
  broader distribution is open. Choose private APK, closed Play test or public.
- [ ] **Commit and push the working tree.** 79 changed or untracked files
  (about 4,300 added lines) sit after commit 862c6f8: Settings, preferences, icon,
  Word Steps and more. Commit in logical chunks. Check line endings (CRLF warnings).
- [ ] **Replace the parody names (R-007).** Pick original names for all six games
  and the app. Review the "Wordle" and "Connections" marks, "Strands" and "Spelling
  Bee" naming, and rule or visual-style similarity. Keep internal IDs and saves.
- [ ] **Build a signed release.** `app/build.gradle.kts` has no release build type,
  signing, shrinking or proguard rules; every APK so far is debug. Keep the keystore
  outside the repo, test shrinking against the content loaders, use a clean
  versionName such as 1.0.0.
- [ ] **Licence and notices.** Add a LICENSE file. Get a legal read on whether
  wordfreq's CC BY-SA 4.0 reaches the derived tWordle and Bee lists. Human-check the
  credits screen text. Write a privacy statement ("offline, no data collected").
  2026-12-05: drafts ready for owner review in [PRIVACY.md](PRIVACY.md) and
  [CREDITS-REVIEW.md](CREDITS-REVIEW.md) (agent check, not a human or legal check).
- [ ] **Human content review.** All banks are AI drafts tagged
  `ai-draft-needs-human-review`: Crossita clues, Connections categories, Stranded
  themes, Bee and tWordle lists. Review a sample for errors, ambiguity and fairness.
- [ ] **Sensitive-word scan.** The tWordle answers include WENCH, WELCH, WELSH and
  GYPSY (spot check only). The Bee and guess lists are full ENABLE, so reveal
  screens can show slurs and profanity. Add a blocklist for answers and revealed
  words, then run a full scan.
  2026-12-05: `core/SensitiveWords.kt` (sensitive-words-v1, AI draft) is applied
  when new tWordle and Bee puzzles are generated; saved puzzles keep their frozen
  words. tWordle seeds keep their earlier answer unless it is blocked. Unit-test
  scans in `SensitiveWordsTest`. Owner review of the list is still needed.
- [ ] **Real-device acceptance.** Run the open batches in MANUAL-ACCEPTANCE on
  phones: TalkBack, dark mode, large text, small screens, a tablet or foldable, an
  Android 8 or 9 device and an overnight run. Everything so far is emulator-only.

### Should fix

- [ ] **Content supply.** Connections has 24 categories (about 12 seen in 200-board
  runs), Stranded 20 themes, Crossita 394 answers. Expand, or soften the
  "near-infinite" promise (R-005).
- [ ] **Difficulty (R-014).** Collect playtest data from several players; the
  Gemini benchmarks only roughly matched human judgement.
- [ ] **Backup.** Backup is excluded, so a lost phone loses history. Add
  export/import or say so on first run (see Durability policy below).
- [ ] **Accessibility.** Confirm semantics on a device with TalkBack, text above
  1.5x, and colour-blind use of tWordle colours and Connections hearts.
- [ ] **Extract UI strings** to `res/values/strings.xml`.
- [ ] **First-run intro** explaining the six games.
- [ ] **Time-zone change test** for the 6 a.m. rollover mid-session.
- [ ] **Save-speed benchmark** at 1,000 or more attempts (also item 4 above).

### Repo hygiene

- [ ] Move word lists out of `WordishDictionary.kt` and `BundledWordishAnswers.kt`
  into assets; check whether `enable1.txt` is duplicated.
- [ ] Replace string page names in `MainActivity.kt` navigation with typed routes
  and split the file.
- [ ] Shrink the local `.git` (about 193 MB). Correction to the first draft of this
  item: `main` does not contain the wordfreq/WordNet archives. They sit in local
  `refs/codex/turn-diffs/checkpoints/*` refs (tool snapshots of the untracked,
  181 MB `content-staging/`) plus a 46 MB stray temp object in `.git/objects`.
  Do not commit `content-staging/**/sources/` (157 MB); its pins are recorded.
  Clear old APKs under `artifacts/` (about 6.5 GB, ignored).
- [ ] Delete or move `emulator-error.log` and `emulator-output.log` at the root.
- [ ] Add CI running unit tests and lint on push.
- [ ] Condense CONTINUE.md to current state and next action.

### Store and launch assets (not started)

- [ ] Adaptive and monochrome icon check; store name, description, screenshots,
  feature graphic, content-rating form, privacy-policy URL, release notes.
- [ ] Check edge-to-edge and predictive back on API 36.

## Next improvements — 2026-11-06

These are proposed slices. Preserve saved boards, scores, and offline play.

1. **Tune puzzles to a challenge players want to finish.** Run the latest
   [phone batch](MANUAL-ACCEPTANCE.md) and log stalls and quits alongside solves.
   Start with Crossita's revised clues and Word Steps. For Crossita, record the
   clue and which crossing broke the stall. For Word Steps, compare four- and
   five-step puzzles and note where a plausible move leads to a dead end or a
   detour. Route length is an exact measure; word familiarity and branching also
   affect the experience. For Bee, record surprising common-word classifications
   and whether the opening or word goal held up play. Then pilot the difficulty
   option in additional tWordle play using the staged answer bands as a starting
   sample. Close the pilot by showing that players can tell the options apart and
   find a satisfying level. The daily difficulty override is still open.
2. **Give Crossita a small way through a stall.** If phone sessions show players
   quitting over one stubborn clue, prototype an explicit one-letter reveal for
   the selected blank square. It should help both crossing entries, preserve
   other letters and mark the attempt as assisted. Verify that it survives
   reopening and that ordinary typing still leaves Check optional. Keep Bee's
   common-word hint gated behind both scored milestones.
3. **Increase Connektions category variety.** Only nine of the 20 pilot categories
   appeared in the 200-seed run. Add compatible category and decoy pairs in a
   staging batch. Rerun both 200-start qualification passes. Compare used categories
   and the most frequent category, check that every board still has two distinct
   near-misses and one modeled solution, then play a sample for human ambiguity.
4. **Measure save performance as histories grow.** Each edit writes the full
   library. Benchmark typing, Bee End, and background/reopen with synthetic
   histories of 100, 1,000 and 5,000 attempts. Record write and drain times, then
   use the results to decide whether to change how drafts are saved. Any change
   should recover the latest acknowledged progress after interruption. Keep
   export/restore as a separate device-loss recovery decision.

Calendar return-to-date is deferred. The source suggests Back can reset the month
and date when it recreates the calendar. Reproduce it on the emulator before
selecting that slice.

## Connections slice checkpoints — 2026-10-26

- [x] Slice 1: inspect staging/live snapshot shape; 20 original category inputs,
  five decoy relations, two complete examples; validator/negative fixtures and
  documented API/snapshot/novelty contract. All provisional, zero human reviews.
- [x] Slice 2: standalone Kotlin composer and 15 focused tests; saved checkpoint.
- [x] Slice 3: 200 actual-bank seeds plus 200 rolling exclusions, independent
  modeled partition checks; variety/search/rejection/reuse results recorded.
- [ ] Separate content batches: more compatible categories/fixtures; wider prompt
  targets (120 categories/five pilot boards) remain unmet. Human ambiguity review.
- [x] Slice 4: Connections-only shared integration, preserving all prior saves.
- [x] Slice 5: offline build/lint, 171 JVM and 14 Android tests, update/signature/
  frozen-save checks, screenshot review, docs and versioned APK delivery.

Exact next action and paths: CONTINUE. Do not use pilot fixtures as runtime pool.

## Bee B1 — 2026-10-26

Owner explicitly approved activation without an additional familiarity-ratio
filter (D-025), superseding the original side-task gate.

- [x] Integrate new v3 daily/extra generation with pinned ratio 0/full acceptance,
  original familiar source and no automatic optional supplement.
- [x] Ordered opening score, immutable first ten, separate completion/exploration,
  independent milestone presentation and resume until both are complete.
- [x] Refuse stale/reordered/malformed persistence updates; keep legacy saved
  content/results. Core integration/rule/corpus tests pass; app checks recorded
  in VERIFICATION after execution.
- [ ] Human fairness, actual-phone input/layout/accessibility and goal comfort.
  No measured frequency or calibrated cross-board difficulty claim.

## G1 module/integration closure — authorized 2026-10-25

Owner requested Wordish -> Bee -> Integration. This supersedes the prompt-only
checkpoint below for those tasks. Both modules/shared runtime are implemented;
actual checks/counts and partial integration: PRODUCT G1 and VERIFICATION.

- [x] Wordish: original 1,387-answer bank/pipeline, real seeded selector, exclusions,
  cancellation, legacy policies/snapshots and 1,000-seed report in
  app/src/main/java/dev/clean/words/generators/wordish/REPORT.md.
- [x] Bee: licensed source-backed index/original familiarity shortlist, real
  seven-letter/center generator, independent exhaustive accepted-word tests,
  frozen v2 equal-credit goals and 1,000-seed report in
  app/src/main/java/dev/clean/words/generators/bee/REPORT.md.
- [x] Primary: generated daily/additional starts for both modules on separate
  worker; pinned seeds/recent signatures; tap coalescing/cancel/retry/errors;
  durable-before-open saves; old daily resume and recovery-copy cleanup tests.
- [ ] Full all-five INTEGRATION closure: Connections/Strands/Crossword generator
  handoffs absent; keep explicit starter flows. Do not claim generated conversion
  for those games or implement their prompts automatically.
- [ ] Human vocabulary/fairness/Bee goal-length/phone acceptance. Both banks have
  zero human/frequency reviews. Difficulty calibration/variants remain separate.
- [ ] If crash-proof interrupted-start cancellation is required, add a durable
  launch journal; present rollback follows the existing keep-open/retry policy.

Updated 2026-10-25. S1 authorized in D-017 with TEN puzzles per game. Shared
foundation, five game modules/content and rule tests implemented. Verification
and remaining manual acceptance: VERIFICATION. Future entries are not automatic
implementation authorization. PRODUCT and PLAN govern scope.

## Coordination and closure

Primary agent establishes a compiling shared foundation and documents the exact
game contract and file ownership before concurrent game implementation. Shared
attempt identity, repository, calendar/history, build files and dependency choices
remain primary-owned. Each game agent owns only its game rules/UI/content files;
report needed shared changes instead of racing edits. Rotate through available
agent slots. One assignment may cover a game; content can be separated later.

Every assignment receives relevant requirement/acceptance IDs, contract version,
assigned files and fixture policy. Close with actual code/content, meaningful
checks/results, limitations and integration notes. Primary reviews/integrates;
manual phone/fairness acceptance remains distinct. No new dependencies/services
or unapproved scope. Preserve unrelated work and never clear user data.

## S1 packages (authorized; delivery/manual closure tracked below)

- [x] T-001 Primary: foundation and contract. Entry: S1/product/tooling approval.
  Deliver native Android build, navigation/theme, help conventions, attempt
  identity/mode/rules/content snapshot contract and file ownership. Close: app
  builds, basic home/Back works, contract documented and game packages unblocked.
  R-001/R-003/R-004/R-006/R-015; A-S1-01/A-S1-07.
- [x] T-002 Primary: storage, daily rollover, history and calendar. Entry: T-001
  contract. Autosave, versioned records, independent daily/additional attempts,
  started-date calendar and most-recent prior unfinished resume link. Close:
  05:59:59 versus 06:00:00 tests, round-trip/restart checks, no duplicate result
  or overwritten prior puzzle; failed writes/invalid records preserve existing
  data and report recoverable errors. R-008/R-010/R-015/R-016; A-S1-02/03/04.
- [x] T-003 Game agent: Wordish. Entry: shared contract, approved S1 rules.
  Deliver playable single-board game plus at least ten original puzzle records
  and valid-guess policy. Close: rules/invalid-input tests, win/loss and save
  round-trip. Fixture example: APPLE versus ALLEY -> exact, present, absent,
  present, absent. Confirm dictionary rejection consumes no guess. R-006/R-009;
  A-S1-01/03/05. Multi-board and large dictionary are separate future tasks.
- [x] T-004 Game agent: Connektions. Entry: shared contract and S1 rules.
  Deliver 16-word board, four explanations, four-mistake handling, selection and
  at least ten original sample boards with documented ambiguity review. Close:
  correct groups lock, fewer than four cannot submit, repeated wrong set has no
  second penalty, save retains solved groups/mistakes. Structural checks do not
  prove unique fair interpretation. R-006/R-009; A-S1-01/03/05.
- [x] T-005 Game agent: Spelling Meh. Entry: contract/S1 scoring and completion.
  Deliver seven-letter play, accepted words, scores/target, found list and at
  least ten original sample records with pangrams. Close: invalid/missing-center
  and repeated words cannot score; pangram bonus and rounded target correct;
  score/found words restore and play continues after target. Test an explicit
  valid CHAIN fixture with A/C/E/H/I/N/T, reject HINT (no A) and TRAIN (R).
  R-006/R-009; A-S1-01/03/05. Vocabulary coverage and difficulty remain open.
- [x] T-006 Game agent: Strand-ish. Entry: contract/S1 path semantics.
  Deliver touch and tap-friendly path selection, themed answer detection and at
  least ten original full-cover boards with valid spanning answer paths.
  Close: fixture coverage/adjacency/no repeated cells checks; reject nonadjacent
  jumps, accept intended theme paths, preserve found words. Explicit cancel
  clears current selection only. R-004/R-006/R-009; A-S1-01/03/05/07.
- [x] T-007 Game agent: Minuscule Crossword. Entry: contract/S1 grid rules.
  Deliver clue/cell navigation, editable 5x5 grid and at least ten original
  fills/clue sets. Close: crossing entries share one cell, full incorrect grid
  stays unfinished, correct grid completes once, Check never erases entries,
  save restores edits. R-004/R-006/R-009; A-S1-01/03/05/07.
- [x] T-008 Primary/content reviewer: provenance and offline credits. Entry:
  content from game packages. Record sources/licenses/version/modifications,
  original authorship/review and dataset credits if any; reject unclear reuse.
  Close: all bundled material accounted for, required notices readable offline,
  sample/repetition limits explicit. R-005/R-012/R-013/R-015; A-S1-04/06.
- [ ] T-009 Primary: integration and delivery. Entry: T-001–008 integrated.
  Run available rule/state/content tests, build/lint and device checks; record
  exact commands/results. Package debug APK if successful, report unmet checks
  and manual checklist. No completion claim from screens alone. R-001–R-010,
  R-012/R-013/R-015/R-016; A-S1-01–07. Human closure: wife/device input, layout,
  interruption/calendar checks; fairness/polish reviewed separately.

## S1 closure status

T-001 through T-008 are implemented and mechanically checked; test outcomes and
scope limits are in VERIFICATION. T-009 automated build/54-unit/3-Android checks
pass; human phone/fairness closure remains pending. Ten records per game, not
three. No feature is considered finished merely because this list exists.

## Future packages — define/authorize after S1

Generator implementation prompt pack: agent-prompts/generation/README.md. Five
game tasks have disjoint ownership and shared constraints; INTEGRATION.md owns
the app's runtime selection/loading/cancellation/save wiring. Prompts prepared
only; requesting these documents did not authorize executing generator work.

Initial playtest F1 changes implemented; see FEEDBACK-01 and VERIFICATION for
results/manual gaps. Connections content may run concurrently using
agent-prompts/CONNECTIONS-CONTENT.md with staged ownership and validation before
production integration. Crossword layout/clue-bank proposal: CROSSWORD-EXPANSION.
Triangle/square Bee modes remain future content variants, despite reusable
polygon geometry now present. Generic difficulties/corpus scale remain open.

- [ ] Content sourcing and generators, per-game quality and repetition policy.
  R-005/R-009/R-012/R-013. Connections pilot: 20 original categories/five boards,
  explanation/provenance/overlap review; see GAME-OPTIONS. Close only against an
  agreed quality rubric, not merely a large generated file.
- [ ] Wordish six-board variant; then choose additional per-game variants.
  R-011. Entry: variant rules/guess budgets and history behavior agreed.
- [ ] Game-specific difficulty and medium-plus daily calibration. R-014/R-009.
  Entry: agreed completion and assistance policy; closure includes wife feedback.
- [ ] Rich history: selected stats, streak/late credit and calendar/archive rules.
  R-010/R-016. Never silently reclassify old results.
- [ ] Durability policy: updates/migrations, export/import/backup/recovery and
  deletion effects agreed before implementation or promises.
- [ ] Accessibility/visual polish: larger text, non-color feedback, screen reader,
  light/dark and comfortable bedtime interaction on target phone. R-004.
- [ ] Release: rename deliberately similar development names (R-007), verify all
  content notices, device/version coverage, distribution and full MVP acceptance.
- [ ] Before corpus/history scale: profile synchronous snapshot IO/input latency,
  define a tested durable IO queue if needed and preserve failure/retry behavior.
- [ ] Choose source/app license and complete transitive dependency notices before
  public release; public Git visibility alone does not grant content reuse rights.
- [ ] Optional later private friends activity only after separate scope/privacy/
  service approval; offline games must remain independent. Not part of MVP.
## Follow-ups from puzzle polish — 2026-11-08

- **tWordle variants.** Reserve room in the menu for 2x wordle, with two boards
  sharing each guess, and 6ordle, with six-letter answers and one to three more
  guesses. Set a guess budget and separate variant histories before implementation.
- **Stranded listed-word mode.** Prototype a full-screen word-search view with
  the target words listed below or beside the board. Decide how to count this
  mode separately from theme discovery before adding it to the menu.
- **Crossita clue quality.** Review by answer and intended sense. Give each
  answer distinct clue options using familiar contexts, with at least one
  precise foothold per clue. Avoid near-definitions that reveal the answer,
  broad descriptions with many equally likely answers and clues that rely on
  an unstated theme. Test with partial crossings and keep old saved clues.
- **Connektions challenge.** Play a small sample of fresh boards and mark
  obvious groups, satisfying false leads and plausible alternative full groups.
  Use those examples to tune the mix of direct categories, wordplay and decoys.
