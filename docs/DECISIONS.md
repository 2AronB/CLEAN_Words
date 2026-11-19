## D-034 — Extend the Speling Bee layout direction

2026-11-08 — The owner authorized a presentation and scoring pass across
tWordle, Connektions, Stranded, Crossita and Word Steps, and a Settings page
for the CLEAN philosophy. Larger playable surfaces, concise selection menus
and useful local score views are the defaults for this pass. Apply generator
tuning to future starts while retaining all saved boards. The named tWordle
variants are future choices. Defer the optional Stranded listed-word mode
and keep Crossita's editorial clue review separate from the layout work.

## D-033 — Short Bee feedback and hints without answers

2026-11-08 — The owner requested clear-on-rejection, concise reasons, a
simpler hive screen, End under the word goal, and a hint that gives a
three-letter run and count instead of an answer. Keep the two hint milestones
and one run per attempt. Rank runs by how many unfound accepted words
contain them, counting each word once, with alphabetical ties. The saved run
stays fixed; the count reflects current progress. Preserve previous saves.

## D-032 — Score the first ten accepted Bee words

2026-11-08 — The owner clarified the intended opening: compare the first ten
accepted answers with the highest score from ten common words on the same
board. This supersedes the common-only numerator in D-029. The score locks on
the tenth accepted answer, even if none are common. Use the true percentage
when the player beats the benchmark. Correct unfinished openings using saved
submission order and preserve already recorded scores, ended history, and
existing board content.

## D-031 — Settings and explicit local reset

2026-11-06 — The owner requested Home Settings with theme choices, an editable
puzzle layout, a reset action, and a place for dictionary licenses. Theme and
layout preferences are separate from puzzle saves. Home visibility changes the
card list only. Reset uses Android's own-app data clear after explicit in-app
confirmation. Installation and ordinary use preserve previous saves.

## D-030 — Play controls, more indirect clues and Word Steps

2026-11-05 — Owner prioritized the level of challenge over calendar navigation.
Authorized Bee outer-letter shuffle, locking tWordle green tiles, harder Crossita
clues and one new algorithmically generated offline game. Bee shuffle is a visual
control. tWordle locks are optional and persisted per attempt. Crossita new clue
wording targets recognizable senses through context and crossings. Preserve
started clue snapshots. The new game is Word Steps, a five-letter ladder through
the reviewed tWordle list. Generation checks a shortest route of four or five
steps. Longer routes are valid and an optional next-step hint marks assistance.
The difficulty of both games still needs phone playtesting.

## D-029 — Bee common words, reveal and score history

2026-11-05 — Owner authorized work on content, stability, ease of use and scoring.
Owner requested End for Speling Bee and chose the first ten distinct common words
against the best ten common words on that board. Other valid words keep earning
regular points and word-goal credit. New scoring uses a versioned frequency-backed
editorial list. Classification and score inputs freeze per new puzzle. Past Bee
boards keep their original score policy. Confirmed End closes all Bee revisions,
retains prior goal and opening achievements, and reveals missed words after save.
The stats page separates daily and additional play and uses comparable per-game
metrics. A partial or older Bee opening is excluded from the common-score trend.
This update also integrates the staged tWordle bank and a 20-theme Stranded pilot.
Preserve player files and all offline requirements. Player fairness remains open.

## D-028 — Larger generated Crossita and integration authorized

2026-10-26 — Owner requests coding and integration of generation/CROSSWORD.md,
explicitly more complicated than the current fixed5x5, with reasonable assumptions
and feedback afterwards. Authorizes crossword-only generator/content/live model/UI/
worker integration and coordinated qualification/build/emulator/update artifact.
Default: varied7x7 for new starts, standalone5x5 support, original familiar answer/
clue pilot, no difficulty selector or numerical calibration claim. Existing daily
snapshots and all legacy saves win. Preserve F1 input/IME and Check assistance.
Bounded separate generator/content and tests agents; primary owns live/shared
integration. No new dependencies, permissions, services or global settings.
Wordish staging/tools and user Gradle file remain outside this task. Content and
actual device fairness review follow implementation; do not ask scope again.

## D-027 — Connections remaining slices and integration authorized

2026-10-26 — Owner first requested the next standalone slice, then explicitly
requested "Work through the remaining slices then integrate." This authorizes
qualification, Connections-only shared integration and tested update delivery,
superseding earlier slice-only boundaries. Preserve existing histories and Bee/
Wordish behavior. No new runtime dependency/SDK/service/permission/network/global
setting or public release. Composer checkpoint 799ab22 passed 169 JVM tests.
The unchanged original pilot then passed 200 independent seeds and 200 rolling-
100 starts. Input expansion is still needed for editorial/category variety;
it is not claimed complete by those successful mechanical checks. All source/
policy/review pins and actual limitations must remain in the handoff and credits.
Human fairness and actual-phone acceptance remain separate from automated checks.

## D-026 — Connections bounded slice 1 and deliberate decoys

Current authorization is extended by D-027 above.

2026-10-26 — Owner requested decoy-first composition (two or three tempting
members, then fill the four real groups) and authorized "Start on slice 1" with
frequent saves due to limited remaining context. Slice 1 means inspect staging,
prepare 20-category pilot inputs/known examples, validate and document the module
contract. Development-only validation tooling is included; Kotlin composer,
200-seed qualification and Connections-only app integration/delivery are later
checkpoints, not authorized by this slice. Existing saves/rules remain unchanged.
No Connections staging handoff existed; original AI draft inputs were prepared.
Two defensible fixtures supplied; broader five-fixture/120-category targets remain
unmet. All content needs human review. Resume details are in CONTINUE.

# Decisions

## D-025 — Activate Bee ten-word score without extra ratio filter

2026-10-26 — Owner requests all approved Bee changes integrated. Asked explicitly
whether to keep the previous gate or activate now, owner chose "Activate scoring
now without an additional ratio filter". This supersedes the side-task gating
decision; it does not approve the rejected 60% floor. Full ENABLE acceptance and
original base familiar input/board filters stay; optional AI supplement remains
review-only. Active quality = ratio 0, pinned approval
owner-no-ratio-filter-2026-10-26-v1. No arbitrary threshold or hidden relaxation.

Implement first ten distinct accepted words / absolute best-ten points * 100;
freeze after ten, retain unrestricted exploration and separate equal-credit word
goal. Track both milestones in resume/home/hub/history/calendar. Keep v1/v2
snapshots/order/result semantics, existing daily identity and completion time.
Score fairness remains provisional; no frequency or human calibration is claimed.
No new dependencies, permissions, services or settings. Preserve unrelated
Wordish staging/user Gradle file. VersionCode 4 / 0.4.0-bee-opening is an update,
not a public release. Module/shared verification and remaining manual checks:
VERIFICATION and CONTINUE.

## D-001 — Discovery before implementation

2026-10-25 — Owner instructed. Maintain planning Markdown and inspect workspace;
do not code, scaffold, install or run implementation commands until explicit
baseline and named-slice authorization. No technology decision is settled.

## D-002 — Product direction

2026-10-25 — Owner requested. Android, wife as primary user, free word games,
no ads/trackers/excess permissions, polished native feel, abundant puzzles.
Exact game set, play model and first release remain open; see PRODUCT.

## D-003 — Repository and reusable starters

2026-10-25 — Owner authorized pushes as needed to
https://github.com/2AronB/CLEAN_Words until app release. Owner requested copies
of relevant development guidance and future reusable improvements returned to
the source library. Four Markdown source files copied to starter-reference;
project AGENTS adapted locally. No global configuration changes. No push needed
yet, and remote/local Git configuration has not been verified.

## D-004 — Temporary game names

2026-10-25 — Owner requested deliberately similar punny development names and
replacement before final release. Names and any release review are unresolved.

## Recommendations awaiting discussion

The original recommendation for a smaller game subset was declined in D-007.
Abundant puzzles must also be fair and fun;
generation feasibility and word/content sources need evaluation before coding.

## D-005 — Bedtime daily play plus additional puzzles

2026-10-25 — Owner stated favorite games: Wordle, Connections, Spelling Bee,
Strands and mini-crossword; typically one of each before bed. Owner requests
daily puzzles plus additional games on demand. Fairness and free play without
ads define success. Daily reset boundary is not chosen. Personal history and
friends' activity are valued, but neither a social system nor accounts have
been authorized or specified.

Initial proposals were a 4 a.m. local reset and history with result sharing.
The owner superseded both in D-006. Resolve scope before choosing technology.

## D-006 — 6 a.m. reset, required history, no active sharing

2026-10-25 — Owner selected 6 a.m. as the time she is least likely to be awake.
Local device time remains a proposed interpretation. Owner requires history and
explicitly says active sharing is neither needed nor wanted. Her social interest
is passive visibility of others' activity. Owner asked for an effort estimate
for a scoreboard/friend service; this is exploration, not approval to add
accounts, dependencies, connectivity or a server.

## D-007 — Five-game MVP and variations

2026-10-25 — Owner explicitly requires all five named core games for MVP and
variety per game, citing "6-wordle." Exact variants are unresolved. One-game MVP
recommendation is superseded. Other popular dictionary-driven games are being
researched, not added to MVP. Owner expects a relatively short day; this is a
hope, not a verified schedule or acceptance waiver. A playable prototype and
wife-accepted puzzle quality must be reported separately.

## D-008 — Bounded parallel work

2026-10-25 — Owner requests identifying parallel-agent opportunities with clear
entry and closure, including content work and isolated game development. During
discovery a research-only content-feasibility task was delegated. No code or
dataset construction was authorized. Recommended later workflow: define shared
contracts, then allocate isolated games/content packages; primary agent owns
integration. Skeleton-first implementation remains a proposal, not permission.

## D-009 — Content-source clarification

2026-10-25 — Owner asked whether proposed collections are free/open source.
Research has not verified a large suitable redistributable collection for the
editorial games. Prior bundled-pool suggestion was an approach, not an existing
source commitment. Open English WordNet is a CC BY 4.0 building-block candidate;
it is not a finished puzzle bank. Original reviewed content remains a proposal.
No third-party content or dependency is approved or added.

## D-010 — Reusable material and attribution

2026-10-25 — Owner authorizes using/modifying useful material when permitted,
including sources requiring attribution. An attribution screen is required once
any dataset is used. This supersedes the need to re-ask permission solely for
an acceptable dataset attribution requirement. Record source/license/version,
modifications and required notices. No specific dataset selected or imported;
implementation and SDK/service approvals remain separate.

## D-011 — Difficulty selection

2026-10-25 — Owner requests difficulty options and recognizes game-specific
feasibility. Proposed Easy/Standard/Hard levels, their actual rules, daily
coverage and history treatment are not yet agreed. Preserve fairness; obscure
vocabulary or arbitrary ambiguity is not an assumed definition of difficulty.

## D-012 — Daily challenge target

2026-10-25 — Owner's target is medium-plus, about 3.5/5: hard enough to be
difficult, with a win expected after effort. Record as qualitative acceptance
intent; no measured difficulty algorithm, win percentage or guarantee is agreed.
The daily-difficulty override policy and Bee completion target remain open.

## D-013 — Shared foundation and game ownership proposal

2026-10-25 — Owner asks whether a consistent interface, per-game agents and
unique dictionaries are best. Recommendation: shared player conventions and
small integration contract; separate game rules, controls and content profiles.
Share suitable base vocabulary/tools rather than duplicate data; use separate
curated resources for accepted guesses, answers, Bee words, relationship banks,
theme sets and clue/answer records. Agent ownership is an execution arrangement,
not a permanent app requirement. This approach remains proposed; no framework,
dependency, code interface or scaffolding has been selected or authorized.

## D-014 — Fully offline MVP

2026-10-25 — Owner answered yes to all five games/dailies/history working offline
without accounts and stated: "Nothing should require the internet to function."
All included runtime functionality must work offline; no sign-in, remote puzzle
fetch or server may gate play. Needed content must ship with the app or be
generated locally. Development-time tools/content creation do not imply a
runtime service. Passive friends remain outside MVP; any future optional online
scope must preserve offline operation. No network dependency/permission approved.

## D-015 — Calendar and old-daily continuation

2026-10-25 — Owner approves preserving prior unfinished daily puzzles in a
calendar with a "finish previous puzzle?" option below the daily. Current daily
remains separately available. Multi-attempt selection and late-completion stats
are proposed in S1, not individually approved yet.

## D-016 — First playable readiness proposal

2026-10-25 — Owner asks if ready to start minimal versions of all games and
prepare TODOs for future agents. This is a readiness question, not explicit
implementation authorization. PRODUCT now contains a proposed bounded S1
baseline; PLAN proposes native Kotlin/Compose and tooling/dependencies; TODO
defines agent packages. All five stay in MVP. S1 deliberately uses disclosed
small sample content and defers calibrated difficulty, variants and corpus scale.
This proposal was subsequently authorized in D-017.

## D-017 — Implementation authorization and ten starters

2026-10-25 — Owner: "You're good to proceed. Make the starting contain 10 games
each." Authorizes proposed S1 baseline, Kotlin/Compose tooling and standard
dependencies/build downloads, with ten distinct puzzles per game superseding
three. Owner also directs building/testing through consequential rework boundaries
and documenting generator/version/difficulty/parallel work. If a free dictionary
is inaccessible, structure assumptions are permitted and must be recorded.
Offline scope and constraints remain. No global settings, public app release or
automatic full future backlog authorization.

## D-018 — ENABLE and Bee goal/bonus refinement

2026-10-25 — Engineering within approved S1: acquired public-domain ENABLE
word list and author notice. Version/hash/provenance recorded; offline credits
included. Wordish accepted guesses derive from five-letter entries; answer
selections stay separate. Bee accepts matching dictionary words, but completion
uses 70% of explicitly labeled familiar goal points; other words earn bonus.
This avoids requiring obscure dictionary words to win. Goal/bonus distinction
is an implementation refinement, not an owner decision about final difficulty.
The curated sets still need wife fairness review.

## D-019 — Initial phone playtest / feedback slice F1

2026-10-25 — Owner requests stronger pastels, animations and ordered input actions;
Wordish board/keyboard colors; Bee hex layout and per-length progress; Strands
lines/alternate-route safety; reliable crossword typing, navigation, deletion and
keyboard fit. F1 scope/acceptance in FEEDBACK-01. These are authorized refinements,
not a reason to re-request S1 permission. Existing history protected. New Bee
policy has new snapshots; legacy results not rejudged. Connections expansion is
an isolated staging prompt requested by owner, not production corpus ingestion.

## D-020 — F1 input/persistence integration and version compatibility

2026-10-25 — Engineering within requested fixes: immediate local game input
reducers prevent dropped fast events; ordered background persistence replaces
per-keystroke UI-thread fsync. Save failures preserve latest memory and stop later
writes until retry; onStop drains with a bounded wait. New Bee v2 snapshots count
all words equally; legacy v1 rules/results remain. No new dependency/permission.
Untracked user gradle/gradle-daemon-jvm.properties was preserved, not adopted into
the commit. All physical-device testing stays with the owner; emulator targeted.

## D-021 — Generated-game prompt pack

2026-10-25 — Owner requested a prompt for changing each game into generated play.
Prepared five module-specific implementation prompts plus common constraints
and a single primary integration task. This turn authorizes prompt preparation,
not generator implementation. Pasting a prompt as a user implementation task
provides bounded scope. Distinguish on-request generation from a bigger preset
catalog, and algorithm validity from reviewed word/category/theme/clue quality.
No app source, dependencies, data sources or settings changed for this request.

## D-022 — Owner-selected display names

2026-10-25 — Owner requests Wordish -> tWordle (lowercase t intentional),
Spelling Meh -> Speling Bee (spelling intentional), Strand-ish -> Stranded,
and Minuscule Crossword -> Crossita. Connektions stays unchanged. Presentation
only: retain internal IDs, puzzle snapshots and saves. No new scope/dependencies.

## D-023 — Wordish, Bee and primary generation integration authorized

2026-10-25 — Owner requests executing WORDISH.md, then BEE.md, finishing
INTEGRATION.md. Authorizes those bounded implementations and shared worker,
lifecycle/save/credits/tests integration, superseding prompt-preparation-only
status for these tasks. Two bounded agents delivered Wordish bank tooling and
Bee generation; primary integrates. Other three module handoffs are absent;
keep honest starter cycles per INTEGRATION's partial-delivery rule. No new SDK,
dependency, permission, network service or global setting. Existing user Gradle
JVM configuration remains untouched. Git pushes remain authorized until release.

## D-024 — G1 pinned inputs, identity and finite content

Engineering within D-023: preserve rule versions/full snapshots; use SHA-256
game/pinned-policy/local-6-a.m.-date daily seeds independent of extra history. Extra
UUID seeds exclude meaningful signatures from the last 100 starts. Wordish has
1,387 AI editorial answers; Bee provisional filters admit 1,489 set/center
identities across 283 sets. Zero human/frequency reviews; no calibrated difficulty.
Existing daily snapshots win. Other three starter cycles stay disclosed. No
silent fallback or weakened criteria on exhaustion/source/search failure.

Generate on a separate worker and save before UI opening. Canceled writes restore
baseline twice to purge both active and last-good copies; failure preserves
baseline memory, blocks starts and requires retry (also purging both copies).
Process death while rollback is incomplete/failed remains unguaranteed; no durable
launch journal/power-loss promise. Version 0.3.0-generation/code 3 preserves the
signature/app ID and data; install as update. Full behavior: PRODUCT G1.
